package com.example.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.InputStream

private const val TAG = "CropDoctorAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "quota",
    "rate limit",
    "too many requests"
)

data class AiDiagnosisResult(
    val cropName: String,
    val diseaseName: String,
    val confidence: String,
    val symptoms: String,
    val treatment: String,
    val experimentNotes: String,
    val preventionTips: String
)

class CropDoctorAiEngine(private val context: Context) {

    // 1. Structured JSON schema for Crop Diagnosis
    private val diagnosisSchema = Schema.obj(
        properties = mapOf(
            "cropName" to Schema.string(description = "Identified or suggested crop name, e.g. Tomato"),
            "diseaseName" to Schema.string(description = "Identified crop disease or pest, e.g. Early Blight (Alternaria solani)"),
            "confidence" to Schema.string(description = "Confidence level: High, Medium, or Low"),
            "symptoms" to Schema.string(description = "Observed pathology symptoms like chlorosis, leaf lesions, pustules"),
            "treatment" to Schema.string(description = "Recommended organic treatments, bio-fungicides, or agronomic actions"),
            "experimentNotes" to Schema.string(description = "Practical experiment setup suggestions for farm testing"),
            "preventionTips" to Schema.string(description = "Preventative measures like crop rotation, spacing, sanitation")
        )
    )

    private fun createDiagnosisModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are Crop Doctor AI, an expert agricultural scientist, plant pathologist, and agronomy advisor. " +
                    "Analyze crop photos and symptoms carefully to identify plant diseases, pests, fungal infections, " +
                    "and nutrient deficiencies. Provide safe, practical remedies, experimental test ideas, and preventative tips."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = diagnosisSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are Crop Doctor AI, a friendly, authoritative agriculture and crop health advisor. " +
                    "Provide clear, practical, science-backed guidance for farmers, gardeners, and agronomists."
                )
            },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryDiagnosisModel by lazy {
        createDiagnosisModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackDiagnosisModel by lazy {
        createDiagnosisModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                    TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms, attempting fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure, falling back: ${e.message}", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun diagnoseCrop(
        imageUriString: String?,
        cropHint: String,
        symptomsHint: String
    ): Result<AiDiagnosisResult> = withContext(Dispatchers.IO) {
        try {
            val bitmap = imageUriString?.let { loadBitmap(it) }

            val promptContent = content {
                if (bitmap != null) {
                    image(bitmap)
                }
                text(
                    buildString {
                        append("Analyze this crop health issue.\n")
                        if (cropHint.isNotBlank()) append("Crop hint: $cropHint\n")
                        if (symptomsHint.isNotBlank()) append("Observed symptoms: $symptomsHint\n")
                        append("Please provide a complete diagnostic assessment in structured JSON format.")
                    }
                )
            }

            val jsonString = runWithFallback(primaryDiagnosisModel, fallbackDiagnosisModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(promptContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return@withContext Result.failure(IllegalStateException("AI model returned an empty diagnostic response."))
            }

            val json = JSONObject(jsonString)
            val result = AiDiagnosisResult(
                cropName = json.optString("cropName", cropHint.ifBlank { "Crop" }),
                diseaseName = json.optString("diseaseName", "Unknown Pathology"),
                confidence = json.optString("confidence", "Medium"),
                symptoms = json.optString("symptoms", symptomsHint),
                treatment = json.optString("treatment", "Observe disease progression and apply organic fungicide/neem extract."),
                experimentNotes = json.optString("experimentNotes", "Conduct test application on isolated plants."),
                preventionTips = json.optString("preventionTips", "Ensure proper air circulation, avoid overhead watering, and disinfect tools.")
            )

            Result.success(result)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Diagnosis timed out", e)
            Result.failure(Exception("AI analysis timed out. Please check your internet connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Diagnosis failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    fun askConsultationStream(question: String, contextInfo: String = ""): Flow<String> = flow {
        val fullPrompt = if (contextInfo.isNotBlank()) {
            "Record Context:\n$contextInfo\n\nQuestion: $question"
        } else {
            question
        }

        try {
            runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                model.generateContentStream(fullPrompt).collect { chunk ->
                    val text = chunk.text
                    if (!text.isNullOrEmpty()) {
                        emit(text)
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit("\n[Error: ${e.localizedMessage ?: "Consultation request failed"}]")
        }
    }.flowOn(Dispatchers.IO)

    private fun loadBitmap(uriString: String): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            val inputStream: InputStream? = if (uri.scheme == "android.resource") {
                val resName = uri.lastPathSegment
                val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
                if (resId != 0) context.resources.openRawResource(resId) else null
            } else {
                context.contentResolver.openInputStream(uri)
            }

            inputStream?.use { stream ->
                val options = BitmapFactory.Options().apply {
                    inSampleSize = 2 // downsample for fast processing under 20MB
                }
                BitmapFactory.decodeStream(stream, null, options)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load bitmap from uri $uriString: ${e.message}")
            null
        }
    }
}
