package com.sdk.backgroundremover.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "processed_images")
data class ProcessedImage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val originalPath: String,
    val processedPath: String,
    val timestamp: Long = System.currentTimeMillis(),
    val width: Int,
    val height: Int
)