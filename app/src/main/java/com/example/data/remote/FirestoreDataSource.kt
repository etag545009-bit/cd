package com.example.data.remote

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.entity.RecordEntity
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Keep
@IgnoreExtraProperties
data class FirestoreRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cropName: String = "",
    val diseaseName: String = "",
    val title: String = "",
    val description: String = "",
    val results: String = "",
    val symptoms: String = "",
    val experiment: String = "",
    val treatment: String = "",
    val cloudImageUrls: List<String> = emptyList(),
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val isDeleted: Boolean = false
) {
    fun toEntity(localImages: List<String> = emptyList()): RecordEntity {
        return RecordEntity(
            id = id,
            userId = userId,
            cropName = cropName,
            diseaseName = diseaseName,
            title = title,
            description = description,
            results = results,
            symptoms = symptoms,
            experiment = experiment,
            treatment = treatment,
            localImagePaths = localImages,
            cloudImageUrls = cloudImageUrls,
            createdAt = if (createdAt > 0) createdAt else System.currentTimeMillis(),
            updatedAt = if (updatedAt > 0) updatedAt else System.currentTimeMillis(),
            syncStatus = "SYNCED",
            isDeleted = isDeleted
        )
    }
}

class FirestoreDataSource(private val context: Context) {

    private val firestore: FirebaseFirestore by lazy {
        val databaseId = context.getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(databaseId)
    }

    private fun getUserRecordsCollection(userId: String) =
        firestore.collection("users").document(userId).collection("records")

    suspend fun saveRecord(record: RecordEntity, userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val recordMap = hashMapOf(
                "userId" to userId,
                "cropName" to record.cropName,
                "diseaseName" to record.diseaseName,
                "title" to record.title,
                "description" to record.description,
                "results" to record.results,
                "symptoms" to record.symptoms,
                "experiment" to record.experiment,
                "treatment" to record.treatment,
                "cloudImageUrls" to record.cloudImageUrls,
                "createdAt" to record.createdAt,
                "updatedAt" to record.updatedAt,
                "isDeleted" to record.isDeleted
            )

            getUserRecordsCollection(userId)
                .document(record.id)
                .set(recordMap)
                .await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRecord(recordId: String, userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            getUserRecordsCollection(userId)
                .document(recordId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchAllRecords(userId: String): Result<List<FirestoreRecord>> = withContext(Dispatchers.IO) {
        try {
            val snapshot = getUserRecordsCollection(userId).get().await()
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(FirestoreRecord::class.java)
            }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeUserRecords(userId: String): Flow<List<FirestoreRecord>> {
        return getUserRecordsCollection(userId).snapshots().map { snapshot ->
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(FirestoreRecord::class.java)
            }
        }
    }
}
