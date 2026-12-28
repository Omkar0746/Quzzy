package com.practice.quzzy.core.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.scale
import java.io.ByteArrayOutputStream

/**
 * Utility helpers for encoding a picked or captured profile image into a compact Base64 JPEG
 * stored in Firestore (works on the free Firebase Spark plan without Cloud Storage).
 */
object ImageUtils {
    private const val TARGET_SIZE_PX = 256
    private const val JPEG_QUALITY = 80
    private const val QUESTION_IMAGE_MAX_DIM = 640
    private const val QUESTION_IMAGE_QUALITY = 72
    const val MAX_QUESTION_IMAGE_BASE64_LENGTH = 260_000

    fun encodeUriToBase64(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null
            val result = encodeBitmapToBase64(original)
            original.recycle()
            result
        } catch (_: Exception) {
            null
        }
    }

    fun encodeBitmapToBase64(bitmap: Bitmap): String? {
        return try {
            val cropped = centerCropSquare(bitmap)
            val scaled = cropped.scale(TARGET_SIZE_PX, TARGET_SIZE_PX, filter = true)
            val outputStream = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
            if (cropped !== bitmap) cropped.recycle()
            if (scaled !== cropped && scaled !== bitmap) scaled.recycle()
            Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Preserves aspect ratio and compresses into a compact JPEG Base64 string so question images
     * work on the Free Firebase Spark plan (inline in Firestore without Cloud Storage).
     */
    fun encodeQuestionImageUriToBase64(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null
            val result = encodeQuestionImageBitmapToBase64(original)
            original.recycle()
            result
        } catch (_: Exception) {
            null
        }
    }

    fun encodeQuestionImageBitmapToBase64(bitmap: Bitmap): String? {
        return try {
            val maxSide = maxOf(bitmap.width, bitmap.height)
            val scaled = if (maxSide > QUESTION_IMAGE_MAX_DIM) {
                val ratio = QUESTION_IMAGE_MAX_DIM.toFloat() / maxSide.toFloat()
                val newW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
                val newH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
                bitmap.scale(newW, newH, filter = true)
            } else {
                bitmap
            }
            var quality = QUESTION_IMAGE_QUALITY
            var encoded: String
            do {
                val outputStream = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
                encoded = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                quality -= 12
            } while (encoded.length > MAX_QUESTION_IMAGE_BASE64_LENGTH && quality >= 30)

            if (scaled !== bitmap) scaled.recycle()
            if (encoded.length <= MAX_QUESTION_IMAGE_BASE64_LENGTH) encoded else null
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBase64ToImageBitmap(base64: String?): ImageBitmap? {
        if (base64.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    private fun centerCropSquare(bitmap: Bitmap): Bitmap {
        val size = minOf(bitmap.width, bitmap.height)
        val x = (bitmap.width - size) / 2
        val y = (bitmap.height - size) / 2
        return if (x == 0 && y == 0 && bitmap.width == bitmap.height) {
            bitmap
        } else {
            Bitmap.createBitmap(bitmap, x, y, size, size)
        }
    }
}
