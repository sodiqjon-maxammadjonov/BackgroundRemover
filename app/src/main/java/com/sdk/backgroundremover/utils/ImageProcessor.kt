package com.sdk.backgroundremover.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.graphics.createBitmap
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.scale

object ImageProcessor {

    fun applyBackground(
        foreground: Bitmap,
        backgroundColor: Int
    ): Bitmap {
        val result = createBitmap(foreground.width, foreground.height)

        val canvas = Canvas(result)

        // Draw background color
        canvas.drawColor(backgroundColor)

        // Draw foreground on top
        canvas.drawBitmap(foreground, 0f, 0f, null)

        return result
    }

    fun applyBackgroundImage(
        foreground: Bitmap,
        background: Bitmap
    ): Bitmap {
        val result = createBitmap(foreground.width, foreground.height)

        val canvas = Canvas(result)

        // Scale background to fit
        val scaledBg = background.scale(foreground.width, foreground.height)

        // Draw background
        canvas.drawBitmap(scaledBg, 0f, 0f, null)

        // Draw foreground on top
        canvas.drawBitmap(foreground, 0f, 0f, null)

        scaledBg.recycle()

        return result
    }

    suspend fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.PNG,
        quality: Int = 100,
        displayName: String = "BG_Removed_${System.currentTimeMillis()}"
    ): Uri? {
        val extension = when (format) {
            Bitmap.CompressFormat.PNG -> "png"
            Bitmap.CompressFormat.JPEG -> "jpg"
            else -> "png"
        }

        val mimeType = when (format) {
            Bitmap.CompressFormat.PNG -> "image/png"
            Bitmap.CompressFormat.JPEG -> "image/jpeg"
            else -> "image/png"
        }

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "$displayName.$extension")
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/BackgroundRemover")
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        uri?.let {
            resolver.openOutputStream(it)?.use { outputStream ->
                bitmap.compress(format, quality, outputStream)
            }
        }

        return uri
    }

    fun saveBitmapToCache(
        context: Context,
        bitmap: Bitmap,
        fileName: String = "temp_${System.currentTimeMillis()}.png"
    ): File {
        val cacheDir = File(context.cacheDir, "processed_images")
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }

        val file = File(cacheDir, fileName)
        FileOutputStream(file).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        }

        return file
    }

    fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }

        val ratio = minOf(
            maxWidth.toFloat() / width,
            maxHeight.toFloat() / height
        )

        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()

        return bitmap.scale(newWidth, newHeight)
    }

    fun clearCache(context: Context) {
        val cacheDir = File(context.cacheDir, "processed_images")
        if (cacheDir.exists()) {
            cacheDir.listFiles()?.forEach { it.delete() }
        }
    }
}