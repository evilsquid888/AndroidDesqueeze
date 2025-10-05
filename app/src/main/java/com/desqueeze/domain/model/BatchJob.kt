package com.desqueeze.domain.model

import java.util.UUID

data class BatchJob(
    val id: UUID,
    val totalItems: Int,
    val processedItems: Int,
    val status: Status,
    val squeezeRatio: SqueezeRatio,
    val createdAt: Long = System.currentTimeMillis()
) {
    enum class Status {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED,
        CANCELLED
    }

    val progress: Float
        get() = if (totalItems > 0) {
            processedItems.toFloat() / totalItems.toFloat()
        } else {
            0f
        }

    val progressPercentage: Int
        get() = (progress * 100).toInt()
}