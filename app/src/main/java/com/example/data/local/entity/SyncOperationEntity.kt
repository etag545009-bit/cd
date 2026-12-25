package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sync_operations",
    indices = [
        Index(value = ["recordId"]),
        Index(value = ["operationStatus"]),
        Index(value = ["timestamp"])
    ]
)
data class SyncOperationEntity(
    @PrimaryKey
    val operationId: String,
    val recordId: String,
    val operationType: String, // CREATE, UPDATE, DELETE
    val timestamp: Long = System.currentTimeMillis(),
    val retryCount: Int = 0,
    val operationStatus: String = "PENDING", // PENDING, IN_PROGRESS, FAILED
    val errorMessage: String? = null
)
