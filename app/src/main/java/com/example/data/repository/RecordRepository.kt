package com.example.data.repository

import com.example.data.local.dao.RecordDao
import com.example.data.local.dao.SyncQueueDao
import com.example.data.local.entity.RecordEntity
import com.example.data.local.entity.SyncOperationEntity
import com.example.data.sync.SyncManager
import com.example.data.sync.SyncResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class RecordRepository(
    private val recordDao: RecordDao,
    private val syncQueueDao: SyncQueueDao,
    private val syncManager: SyncManager
) {
    val allRecords: Flow<List<RecordEntity>> = recordDao.observeAllActiveRecords()
    val distinctCrops: Flow<List<String>> = recordDao.observeDistinctCropNames()
    val distinctDiseases: Flow<List<String>> = recordDao.observeDistinctDiseaseNames()
    val pendingSyncCount: Flow<Int> = syncQueueDao.observePendingCount()
    val totalActiveCount: Flow<Int> = recordDao.observeActiveRecordCount()

    fun observeRecord(id: String): Flow<RecordEntity?> = recordDao.observeRecordById(id)

    suspend fun getRecord(id: String): RecordEntity? = recordDao.getRecordById(id)

    suspend fun saveRecord(record: RecordEntity, userId: String?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = recordDao.getRecordById(record.id)
            val isNew = existing == null

            val targetUserId = if (!userId.isNullOrBlank()) userId else existing?.userId ?: "local_user"
            val recordToSave = record.copy(
                userId = targetUserId,
                updatedAt = System.currentTimeMillis(),
                syncStatus = if (isNew) "PENDING_UPLOAD" else "PENDING_UPDATE"
            )

            recordDao.insertRecord(recordToSave)

            // Enqueue sync operation
            val op = SyncOperationEntity(
                operationId = UUID.randomUUID().toString(),
                recordId = recordToSave.id,
                operationType = if (isNew) "CREATE" else "UPDATE",
                timestamp = System.currentTimeMillis(),
                retryCount = 0,
                operationStatus = "PENDING"
            )
            syncQueueDao.enqueueOperation(op)

            // Trigger non-blocking cloud sync attempt if user is authenticated
            if (!userId.isNullOrBlank() && userId != "local_demo") {
                CoroutineScope(Dispatchers.IO).launch {
                    syncManager.syncAll(userId)
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRecord(recordId: String, userId: String?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Soft delete locally first so that UI immediately hides it
            recordDao.softDeleteRecord(recordId, System.currentTimeMillis())

            // Enqueue DELETE operation for cloud sync
            val op = SyncOperationEntity(
                operationId = UUID.randomUUID().toString(),
                recordId = recordId,
                operationType = "DELETE",
                timestamp = System.currentTimeMillis(),
                retryCount = 0,
                operationStatus = "PENDING"
            )
            syncQueueDao.enqueueOperation(op)

            if (!userId.isNullOrBlank() && userId != "local_demo") {
                CoroutineScope(Dispatchers.IO).launch {
                    syncManager.syncAll(userId)
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncNow(userId: String?): SyncResult = withContext(Dispatchers.IO) {
        val effectiveUserId = userId ?: "local_demo"
        syncManager.syncAll(effectiveUserId)
    }

    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val records = recordDao.getAllActiveRecords()
        val jsonArray = JSONArray()
        for (r in records) {
            val obj = JSONObject().apply {
                put("id", r.id)
                put("cropName", r.cropName)
                put("diseaseName", r.diseaseName)
                put("title", r.title)
                put("description", r.description)
                put("results", r.results)
                put("symptoms", r.symptoms)
                put("experiment", r.experiment)
                put("treatment", r.treatment)
                put("createdAt", r.createdAt)
                put("updatedAt", r.updatedAt)
            }
            jsonArray.put(obj)
        }
        jsonArray.toString(2)
    }

    suspend fun exportToCsv(): String = withContext(Dispatchers.IO) {
        val records = recordDao.getAllActiveRecords()
        val sb = StringBuilder()
        sb.append("ID,Crop Name,Disease Name,Title,Description,Symptoms,Treatment,Results,Created At\n")
        for (r in records) {
            sb.append("\"${r.id}\",")
            sb.append("\"${r.cropName.replace("\"", "\"\"")}\",")
            sb.append("\"${r.diseaseName.replace("\"", "\"\"")}\",")
            sb.append("\"${r.title.replace("\"", "\"\"")}\",")
            sb.append("\"${r.description.replace("\"", "\"\"")}\",")
            sb.append("\"${r.symptoms.replace("\"", "\"\"")}\",")
            sb.append("\"${r.treatment.replace("\"", "\"\"")}\",")
            sb.append("\"${r.results.replace("\"", "\"\"")}\",")
            sb.append("${r.createdAt}\n")
        }
        sb.toString()
    }

    suspend fun importFromJson(jsonString: String, currentUserId: String?): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val jsonArray = JSONArray(jsonString)
            var count = 0
            val targetUserId = currentUserId ?: "local_user"
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val entity = RecordEntity(
                    id = if (obj.has("id")) obj.getString("id") else UUID.randomUUID().toString(),
                    userId = targetUserId,
                    cropName = obj.optString("cropName", "Unknown Crop"),
                    diseaseName = obj.optString("diseaseName", "Unknown Disease"),
                    title = obj.optString("title", "Imported Record"),
                    description = obj.optString("description", ""),
                    results = obj.optString("results", ""),
                    symptoms = obj.optString("symptoms", ""),
                    experiment = obj.optString("experiment", ""),
                    treatment = obj.optString("treatment", ""),
                    localImagePaths = emptyList(),
                    cloudImageUrls = emptyList(),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = "PENDING_UPLOAD",
                    isDeleted = false
                )
                recordDao.insertRecord(entity)
                count++
            }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
