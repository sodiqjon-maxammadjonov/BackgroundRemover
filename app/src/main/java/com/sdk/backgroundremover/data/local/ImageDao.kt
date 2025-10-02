package com.sdk.backgroundremover.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.sdk.backgroundremover.data.model.ProcessedImage
import kotlinx.coroutines.flow.Flow

@Dao
interface ImageDao {
    @Query("SELECT * FROM processed_images ORDER BY timestamp DESC")
    fun getAllImages(): Flow<List<ProcessedImage>>

    @Query("SELECT * FROM processed_images ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentImages(limit: Int = 5): Flow<List<ProcessedImage>>

    @Query("SELECT * FROM processed_images WHERE id = :id")
    suspend fun getImageById(id: Long): ProcessedImage?

    @Insert
    suspend fun insertImage(image: ProcessedImage): Long

    @Delete
    suspend fun deleteImage(image: ProcessedImage)

    @Query("DELETE FROM processed_images")
    suspend fun clearAll()
}