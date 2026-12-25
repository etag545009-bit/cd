package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "records",
    indices = [
        Index(value = ["cropName"]),
        Index(value = ["diseaseName"]),
        Index(value = ["title"]),
        Index(value = ["createdAt"]),
        Index(value = ["updatedAt"]),
        Index(value = ["userId"])
    ]
)
data class RecordEntity(
    @PrimaryKey
    val id: String,
    val userId: String = "",
    val cropName: String,
    val diseaseName: String,
    val title: String,
    val description: String = "",
    val results: String = "",
    val symptoms: String = "",
    val experiment: String = "",
    val treatment: String = "",
    val localImagePaths: List<String> = emptyList(),
    val cloudImageUrls: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "PENDING_UPLOAD",
    val isDeleted: Boolean = false
) {
    val primaryImageUrl: String?
        get() = localImagePaths.firstOrNull() ?: cloudImageUrls.firstOrNull()
}
