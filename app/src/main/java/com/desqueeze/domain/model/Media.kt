package com.desqueeze.domain.model

import android.net.Uri
import java.util.Date

data class Media(
    val id: Long,
    val uri: Uri,
    val name: String,
    val type: MediaType,
    val sizeBytes: Long,
    val dateAdded: Date,
    val width: Int,
    val height: Int,
    val thumbnailUri: Uri? = null,
    val exifData: ExifData? = null
)

enum class MediaType {
    IMAGE,
    VIDEO
}

data class ExifData(
    val make: String? = null,
    val model: String? = null,
    val lensModel: String? = null,
    val orientation: Int = 1,
    val dateTime: String? = null,
    val detectedSqueezeRatio: SqueezeRatio? = null
)