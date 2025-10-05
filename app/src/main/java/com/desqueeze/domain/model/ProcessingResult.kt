package com.desqueeze.domain.model

import android.net.Uri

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