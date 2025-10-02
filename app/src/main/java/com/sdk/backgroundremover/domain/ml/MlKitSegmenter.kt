package com.sdk.backgroundremover.domain.ml


import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.Segmentation
import com.google.mlkit.vision.segmentation.SegmentationMask
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import androidx.core.graphics.createBitmap
import androidx.core.graphics.get
import androidx.core.graphics.set

class MLKitSegmenter(context: Context) {

    private val options = SelfieSegmenterOptions.Builder()
        .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
        .enableRawSizeMask()
        .build()

    private val segmenter = Segmentation.getClient(options)

    suspend fun removeBackground(bitmap: Bitmap): Bitmap = suspendCoroutine { continuation ->
        try {
            val image = InputImage.fromBitmap(bitmap, 0)

            segmenter.process(image)
                .addOnSuccessListener { segmentationMask ->
                    try {
                        val resultBitmap = applyMask(bitmap, segmentationMask)
                        continuation.resume(resultBitmap)
                    } catch (e: Exception) {
                        continuation.resumeWithException(e)
                    }
                }
                .addOnFailureListener { e ->
                    continuation.resumeWithException(e)
                }
        } catch (e: Exception) {
            continuation.resumeWithException(e)
        }
    }

    private fun applyMask(original: Bitmap, mask: SegmentationMask): Bitmap {
        val width = original.width
        val height = original.height
        val result = createBitmap(width, height)

        val maskBuffer = mask.buffer
        val maskWidth = mask.width
        val maskHeight = mask.height

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = original[x, y]

                // Calculate mask coordinates
                val maskX = (x * maskWidth / width).coerceIn(0, maskWidth - 1)
                val maskY = (y * maskHeight / height).coerceIn(0, maskHeight - 1)
                val maskIndex = maskY * maskWidth + maskX

                // Get confidence from mask (0.0 to 1.0)
                maskBuffer.position(maskIndex * 4) // Each float is 4 bytes
                val confidence = maskBuffer.float

                // Apply transparency based on confidence
                // confidence > 0.5 means foreground (person)
                val alpha = if (confidence > 0.5f) {
                    255 // Keep pixel (foreground)
                } else {
                    0 // Remove pixel (background)
                }

                val newPixel = Color.argb(
                    alpha,
                    Color.red(pixel),
                    Color.green(pixel),
                    Color.blue(pixel)
                )

                result[x, y] = newPixel
            }
        }

        maskBuffer.rewind()
        return result
    }

    fun close() {
        segmenter.close()
    }
}