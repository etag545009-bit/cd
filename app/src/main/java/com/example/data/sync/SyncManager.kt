package com.example.data.sync

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.auth.AuthManager
import com.example.data.local.AppDatabase
import com.example.data.local.dao.RecordDao
import com.example.data.local.dao.SyncQueueDao
import com.example.data.remote.FirestoreDataSource
import com.example.util.NetworkMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class SyncManager(
    private val context: Context,
    private val recordDao: RecordDao,
    private val syncQueueDao: SyncQueueDao,
    private val firestoreDataSource: FirestoreDataSource,
    private val networkMonitor: NetworkMonitor
) {
    suspend fun syncAll(userId: String): SyncResult = withContext(Dispatchers.IO) {
        if (!networkMonitor.isCurrentlyOnline()) {
            return@withContext SyncResult(false, 0, "Device is offline")
        }

        if (userId.isBlank() || userId == "local_demo") {
            return@withContext SyncResult(false, 0, "No authenticated cloud user")
        }

        var successCount = 0
        try {
            // 1. Process pending outgoing operations
            val pendingOps = syncQueueDao.getPendingOperations()
            for (op in pendingOps) {
                try {
                    when (op.operationType) {
                        "CREATE", "UPDATE" -> {
                            val record = recordDao.getRecordById(op.recordId)
                            if (record != null && !record.isDeleted) {
                                val saveResult = firestoreDataSource.saveRecord(record.copy(userId = userId), userId)
                                if (saveResult.isSuccess) {
                                    recordDao.updateSyncStatus(
                                        id = record.id,
                                        status = "SYNCED",
                                        cloudUrls = record.cloudImageUrls
                                    )
                                    syncQueueDao.deleteOperation(op.operationId)
                                    successCount++
                                } else {
                                    syncQueueDao.updateFailure(
                                        op.operationId,
                                        "PENDING",
                                        saveResult.exceptionOrNull()?.message
                                    )
                                }
                            } else if (record != null && record.isDeleted) {
                                // Record was deleted locally while pending
                                firestoreDataSource.deleteRecord(op.recordId, userId)
                                recordDao.hardDeleteRecord(op.recordId)
                                syncQueueDao.deleteOperation(op.operationId)
                                successCount++
                            } else {
                                // Record does not exist locally
                                syncQueueDao.deleteOperation(op.operationId)
                            }
                        }
                        "DELETE" -> {
                            val deleteResult = firestoreDataSource.deleteRecord(op.recordId, userId)
                            if (deleteResult.isSuccess) {
                                recordDao.hardDeleteRecord(op.recordId)
                                syncQueueDao.deleteOperation(op.operationId)
                                successCount++
                            } else {
                                syncQueueDao.updateFailure(
                                    op.operationId,
                                    "PENDING",
                                    deleteResult.exceptionOrNull()?.message
                                )
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("SyncManager", "Error processing operation ${op.operationId}: ${e.message}")
                    syncQueueDao.updateFailure(op.operationId, "PENDING", e.message)
                }
            }

            // 2. Pull remote records and merge
            val remoteResult = firestoreDataSource.fetchAllRecords(userId)
            if (remoteResult.isSuccess) {
                val remoteRecords = remoteResult.getOrDefault(emptyList())
                for (remote in remoteRecords) {
                    val local = recordDao.getRecordById(remote.id)
                    if (local == null) {
                        // Remote record does not exist locally, insert it
                        if (!remote.isDeleted) {
                            recordDao.insertRecord(remote.toEntity())
                        }
                    } else {
                        // Conflict resolution using updatedAt timestamp:
                        // If remote is newer and local is SYNCED, update local
                        if (remote.updatedAt > local.updatedAt && local.syncStatus == "SYNCED") {
                            if (remote.isDeleted) {
                                recordDao.hardDeleteRecord(remote.id)
                            } else {
                                recordDao.insertRecord(remote.toEntity(local.localImagePaths))
                            }
                        }
                    }
                }
            }

            SyncResult(true, successCount, null)
        } catch (e: Exception) {
            Log.e("SyncManager", "Sync error: ${e.message}", e)
            SyncResult(false, successCount, e.message)
        }
    }

    companion object {
        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncWorkRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "CropDoctorPeriodicSync",
                ExistingPeriodicWorkPolicy.KEEP,
                syncWorkRequest
            )
        }
    }
}

data class SyncResult(
    val isSuccess: Boolean,
    val syncedCount: Int,
    val errorMessage: String?
)

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = AppDatabase.getInstance(applicationContext)
            val authManager = AuthManager(applicationContext)
            val userId = authManager.currentUserId ?: return Result.success()
            val firestoreDataSource = FirestoreDataSource(applicationContext)
            val networkMonitor = NetworkMonitor(applicationContext)

            val syncManager = SyncManager(
                applicationContext,
                db.recordDao(),
                db.syncQueueDao(),
                firestoreDataSource,
                networkMonitor
            )

            val result = syncManager.syncAll(userId)
            if (result.isSuccess) Result.success() else Result.retry()
        } catch (e: Exception) {
            Log.e("SyncWorker", "WorkManager sync failed: ${e.message}", e)
            Result.retry()
        }
    }
}
