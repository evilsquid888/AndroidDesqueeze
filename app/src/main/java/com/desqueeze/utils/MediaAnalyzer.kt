package com.desqueeze.utils

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import com.desqueeze.domain.model.ExifData
import com.desqueeze.domain.model.Media
import com.desqueeze.domain.model.MediaType
import com.desqueeze.domain.model.SqueezeRatio
import com.drew.imaging.ImageMetadataReader
import com.drew.metadata.exif.ExifIFD0Directory
import com.drew.metadata.exif.ExifSubIFDDirectory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaAnalyzer @Inject constructor(
    private val context: Context
) {

    suspend fun analyzeMedia(uri: Uri): Media? = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(uri)
            val isVideo = mimeType?.startsWith("video/") == true
            val isImage = mimeType?.startsWith("image/") == true

            when {
                isVideo -> analyzeVideo(uri)
                isImage -> analyzeImage(uri)
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun analyzeImage(uri: Uri): Media = withContext(Dispatchers.IO) {
        val cursor = context.contentResolver.query(
            uri,
            arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.DATE_ADDED,
                MediaStore.Images.Media.WIDTH,
                MediaStore.Images.Media.HEIGHT
            ),
            null,
            null,
            null
        )

        var media: Media? = null

        cursor?.use { c ->
            if (c.moveToFirst()) {
                val id = c.getLong(c.getColumnIndexOrThrow(MediaStore.Images.Media._ID))
                val name = c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)) ?: "image"
                val size = c.getLong(c.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE))
                val dateAdded = c.getLong(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED))
                val width = c.getInt(c.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH))
                val height = c.getInt(c.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT))

                val exifData = extractExifData(uri)

                media = Media(
                    id = id,
                    uri = uri,
                    name = name,
                    type = MediaType.IMAGE,
                    sizeBytes = size,
                    dateAdded = Date(dateAdded * 1000),
                    width = width,
                    height = height,
                    thumbnailUri = uri,
                    exifData = exifData
                )
            }
        }

        media ?: Media(
            id = System.currentTimeMillis(),
            uri = uri,
            name = uri.lastPathSegment ?: "image",
            type = MediaType.IMAGE,
            sizeBytes = 0,
            dateAdded = Date(),
            width = 0,
            height = 0,
            thumbnailUri = uri,
            exifData = extractExifData(uri)
        )
    }

    private suspend fun analyzeVideo(uri: Uri): Media = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()

        try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                retriever.setDataSource(pfd.fileDescriptor)
            }

            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0

            Media(
                id = System.currentTimeMillis(),
                uri = uri,
                name = uri.lastPathSegment ?: "video",
                type = MediaType.VIDEO,
                sizeBytes = 0,
                dateAdded = Date(),
                width = width,
                height = height,
                thumbnailUri = uri,
                exifData = null // Videos typically don't have EXIF, but may have metadata
            )
        } finally {
            retriever.release()
        }
    }

    private suspend fun extractExifData(uri: Uri): ExifData? = withContext(Dispatchers.IO) {
        try {
            // Try Android's ExifInterface first
            val androidExif = extractWithAndroidExif(uri)
            if (androidExif != null) return@withContext androidExif

            // Fallback to metadata-extractor for more comprehensive data
            extractWithMetadataExtractor(uri)
        } catch (e: Exception) {
            null
        }
    }

    private fun extractWithAndroidExif(uri: Uri): ExifData? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val exif = ExifInterface(inputStream)

                val make = exif.getAttribute(ExifInterface.TAG_MAKE)
                val model = exif.getAttribute(ExifInterface.TAG_MODEL)
                val lensModel = exif.getAttribute(ExifInterface.TAG_LENS_MODEL)
                    ?: exif.getAttribute("LensModel") // Sometimes stored differently
                val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)
                val dateTime = exif.getAttribute(ExifInterface.TAG_DATETIME)

                // Detect squeeze ratio from lens model
                val detectedRatio = SqueezeRatio.detectFromLensModel(lensModel)

                ExifData(
                    make = make,
                    model = model,
                    lensModel = lensModel,
                    orientation = orientation,
                    dateTime = dateTime,
                    detectedSqueezeRatio = detectedRatio
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun extractWithMetadataExtractor(uri: Uri): ExifData? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val metadata = ImageMetadataReader.readMetadata(inputStream)

                val ifd0Directory = metadata.getFirstDirectoryOfType(ExifIFD0Directory::class.java)
                val subIfdDirectory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory::class.java)

                val make = ifd0Directory?.getString(ExifIFD0Directory.TAG_MAKE)
                val model = ifd0Directory?.getString(ExifIFD0Directory.TAG_MODEL)

                // Try multiple tags for lens model
                val lensModel = subIfdDirectory?.getString(ExifSubIFDDirectory.TAG_LENS_MODEL)
                    ?: subIfdDirectory?.getString(0xA434) // Alternative lens model tag
                    ?: ifd0Directory?.getString(0xA434)

                val orientation = ifd0Directory?.getInteger(ExifIFD0Directory.TAG_ORIENTATION) ?: 1
                val dateTime = subIfdDirectory?.getString(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL)
                    ?: ifd0Directory?.getString(ExifIFD0Directory.TAG_DATETIME)

                // Detect squeeze ratio from lens model
                val detectedRatio = SqueezeRatio.detectFromLensModel(lensModel)

                ExifData(
                    make = make,
                    model = model,
                    lensModel = lensModel,
                    orientation = orientation,
                    dateTime = dateTime,
                    detectedSqueezeRatio = detectedRatio
                )
            }
        } catch (e: Exception) {
            null
        }
    }
}