package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.SyncOperationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncQueueDao {

    @Query("SELECT * FROM sync_operations WHERE operationStatus = 'PENDING' ORDER BY timestamp ASC")
    fun observePendingOperations(): Flow<List<SyncOperationEntity>>

    @Query("SELECT * FROM sync_operations WHERE operationStatus = 'PENDING' ORDER BY timestamp ASC")
    suspend fun getPendingOperations(): List<SyncOperationEntity>

    @Query("SELECT COUNT(*) FROM sync_operations WHERE operationStatus = 'PENDING'")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM sync_operations WHERE operationStatus = 'PENDING'")
    suspend fun getPendingCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueOperation(operation: SyncOperationEntity)

    @Update
    suspend fun updateOperation(operation: SyncOperationEntity)

    @Query("DELETE FROM sync_operations WHERE operationId = :operationId")
    suspend fun deleteOperation(operationId: String)

    @Query("DELETE FROM sync_operations WHERE recordId = :recordId")
    suspend fun deleteOperationsForRecord(recordId: String)

    @Query("UPDATE sync_operations SET retryCount = retryCount + 1, operationStatus = :status, errorMessage = :error WHERE operationId = :operationId")
    suspend fun updateFailure(operationId: String, status: String, error: String?)

    @Query("DELETE FROM sync_operations")
    suspend fun clearAll()
}
