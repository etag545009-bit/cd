package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.RecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    @Query("SELECT * FROM records WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeAllActiveRecords(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE userId = :userId AND isDeleted = 0 ORDER BY createdAt DESC")
    fun observeUserActiveRecords(userId: String): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE id = :id LIMIT 1")
    fun observeRecordById(id: String): Flow<RecordEntity?>

    @Query("SELECT * FROM records WHERE id = :id LIMIT 1")
    suspend fun getRecordById(id: String): RecordEntity?

    @Query("SELECT * FROM records WHERE isDeleted = 0")
    suspend fun getAllActiveRecords(): List<RecordEntity>

    @Query("SELECT DISTINCT cropName FROM records WHERE isDeleted = 0 AND cropName != '' ORDER BY cropName ASC")
    fun observeDistinctCropNames(): Flow<List<String>>

    @Query("SELECT DISTINCT diseaseName FROM records WHERE isDeleted = 0 AND diseaseName != '' ORDER BY diseaseName ASC")
    fun observeDistinctDiseaseNames(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM records WHERE isDeleted = 0")
    fun observeActiveRecordCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: RecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<RecordEntity>)

    @Update
    suspend fun updateRecord(record: RecordEntity)

    @Query("UPDATE records SET syncStatus = :status, cloudImageUrls = :cloudUrls, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: String, cloudUrls: List<String>, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE records SET isDeleted = 1, syncStatus = 'PENDING_DELETE', updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteRecord(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM records WHERE id = :id")
    suspend fun hardDeleteRecord(id: String)

    @Query("DELETE FROM records")
    suspend fun clearAll()
}
