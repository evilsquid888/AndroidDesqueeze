package com.desqueeze.domain.processor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import com.desqueeze.domain.model.ProcessingResult
import com.desqueeze.domain.model.SqueezeRatio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageProcessor @Inject constructor(
    private val context: Context
) {

    suspend fun processImage(
        inputUri: Uri,
        outputFile: File,
        squeezeRatio: SqueezeRatio,
        customRatio: Float? = null,
        quality: Int = 95,
        preserveExif: Boolean = true
    ): ProcessingResult = withContext(Dispatchers.IO) {
        try {
            // Load the original image
            val inputStream = context.contentResolver.openInputStream(inputUri)
                ?: return@withContext ProcessingResult.Error("Cannot open input file")

            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            BitmapFactory.decodeStream(inputStream, null, options)
            inputStream.close()

            // Calculate sample size for memory efficiency
            val sampleSize = calculateInSampleSize(options, 4096, 4096)

            // Decode the actual bitmap
            val bitmap = context.contentResolver.openInputStream(inputUri)?.use { stream ->
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                }.let { opts ->
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            } ?: return@withContext ProcessingResult.Error("Failed to decode image")

            // Apply desqueeze transformation
            val ratio = customRatio ?: squeezeRatio.value
            val desqueezedBitmap = applyDesqueeze(bitmap, ratio)

            // Save the processed image
            FileOutputStream(outputFile).use { out ->
                val format = getCompressFormat(outputFile.extension.lowercase())
                desqueezedBitmap.compress(format, quality, out)
            }

            // Preserve EXIF data if requested
            if (preserveExif) {
                copyExifData(inputUri, outputFile, ratio)
            }

            // Clean up bitmaps
            if (bitmap != desqueezedBitmap) {
                bitmap.recycle()
            }
            desqueezedBitmap.recycle()

            ProcessingResult.Success(
                outputUri = Uri.fromFile(outputFile),
                processingTimeMs = 0L // TODO: Track actual time
            )

        } catch (e: Exception) {
            ProcessingResult.Error("Processing failed: ${e.message}")
        }
    }

    private fun getCompressFormat(extension: String): Bitmap.CompressFormat {
        return when (extension) {
            "png" -> Bitmap.CompressFormat.PNG
            "webp" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSLESS
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
            }
            "heic", "heif" -> {
                // HEIF support added in Android Q (API 29)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    try {
                        // Try to use HEIF if available
                        Bitmap.CompressFormat.valueOf("HEIF")
                    } catch (e: Exception) {
                        // Fallback to JPEG if HEIF enum not available
                        Bitmap.CompressFormat.JPEG
                    }
                } else {
                    // Pre-Android Q, use JPEG
                    Bitmap.CompressFormat.JPEG
                }
            }
            else -> Bitmap.CompressFormat.JPEG
        }
    }

    private fun applyDesqueeze(bitmap: Bitmap, ratio: Float): Bitmap {
        val matrix = Matrix().apply {
            postScale(ratio, 1f)
        }

        return Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2

            while ((halfHeight / inSampleSize) >= reqHeight &&
                   (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }

    private suspend fun copyExifData(
        sourceUri: Uri,
        destFile: File,
        appliedRatio: Float
    ) = withContext(Dispatchers.IO) {
        try {
            val sourceDescriptor = context.contentResolver.openFileDescriptor(sourceUri, "r")
            sourceDescriptor?.use { descriptor ->
                val sourceExif = ExifInterface(descriptor.fileDescriptor)
                val destExif = ExifInterface(destFile.absolutePath)

                // Copy all EXIF attributes
                val attributesToCopy = arrayOf(
                    ExifInterface.TAG_DATETIME,
                    ExifInterface.TAG_DATETIME_ORIGINAL,
                    ExifInterface.TAG_DATETIME_DIGITIZED,
                    ExifInterface.TAG_MAKE,
                    ExifInterface.TAG_MODEL,
                    ExifInterface.TAG_LENS_MAKE,
                    ExifInterface.TAG_LENS_MODEL,
                    ExifInterface.TAG_LENS_SPECIFICATION,
                    ExifInterface.TAG_F_NUMBER,
                    ExifInterface.TAG_EXPOSURE_TIME,
                    ExifInterface.TAG_ISO_SPEED,
                    ExifInterface.TAG_FOCAL_LENGTH,
                    ExifInterface.TAG_GPS_LATITUDE,
                    ExifInterface.TAG_GPS_LONGITUDE,
                    ExifInterface.TAG_GPS_LATITUDE_REF,
                    ExifInterface.TAG_GPS_LONGITUDE_REF,
                    ExifInterface.TAG_GPS_ALTITUDE,
                    ExifInterface.TAG_GPS_ALTITUDE_REF,
                    ExifInterface.TAG_GPS_TIMESTAMP,
                    ExifInterface.TAG_GPS_DATESTAMP
                )

                attributesToCopy.forEach { tag ->
                    sourceExif.getAttribute(tag)?.let { value ->
                        destExif.setAttribute(tag, value)
                    }
                }

                // Update dimensions if needed
                val originalWidth = sourceExif.getAttributeInt(ExifInterface.TAG_PIXEL_X_DIMENSION, 0)
                if (originalWidth > 0) {
                    val newWidth = (originalWidth * appliedRatio).toInt()
                    destExif.setAttribute(ExifInterface.TAG_PIXEL_X_DIMENSION, newWidth.toString())
                }

                // Add processing info
                destExif.setAttribute(ExifInterface.TAG_SOFTWARE, "Desqueeze Android App")
                destExif.setAttribute(ExifInterface.TAG_USER_COMMENT, "Desqueezed ${appliedRatio}x")

                destExif.saveAttributes()
            }
        } catch (e: Exception) {
            // Non-critical error, continue without EXIF
        }
    }
}

sealed class ProcessingResult {
    data class Success(
        val outputUri: Uri,
        val processingTimeMs: Long
    ) : ProcessingResult()

    data class Error(
        val message: String
    ) : ProcessingResult()

    data class Progress(
        val percentage: Int
    ) : ProcessingResult()
}