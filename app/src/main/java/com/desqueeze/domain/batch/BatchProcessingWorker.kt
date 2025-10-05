package com.desqueeze.domain.batch

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.desqueeze.domain.model.MediaType
import com.desqueeze.domain.model.ProcessingResult
import com.desqueeze.domain.model.SqueezeRatio
import com.desqueeze.domain.processor.ImageProcessor
import com.desqueeze.domain.processor.VideoProcessor
import com.desqueeze.utils.MediaAnalyzer
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@HiltWorker
class BatchProcessingWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val imageProcessor: ImageProcessor,
    private val videoProcessor: VideoProcessor,
    private val mediaAnalyzer: MediaAnalyzer
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Get input parameters
            val mediaUriStrings = inputData.getStringArray(KEY_MEDIA_URIS) ?: return@withContext Result.failure()
            val squeezeRatioName = inputData.getString(KEY_SQUEEZE_RATIO) ?: return@withContext Result.failure()
            val customRatio = inputData.getFloat(KEY_CUSTOM_RATIO, 0f).takeIf { it > 0 }
            val imageQuality = inputData.getInt(KEY_IMAGE_QUALITY, 95)
            val videoQualityName = inputData.getString(KEY_VIDEO_QUALITY) ?: "HIGH"

            val squeezeRatio = try {
                SqueezeRatio.valueOf(squeezeRatioName)
            } catch (e: Exception) {
                SqueezeRatio.RATIO_1_33
            }

            val videoQuality = try {
                VideoProcessor.VideoQuality.valueOf(videoQualityName)
            } catch (e: Exception) {
                VideoProcessor.VideoQuality.HIGH
            }

            val mediaUris = mediaUriStrings.map { Uri.parse(it) }
            val totalItems = mediaUris.size

            // Create notification channel
            createNotificationChannel()

            // Process each media item
            var successCount = 0
            var failedCount = 0

            mediaUris.forEachIndexed { index, uri ->
                // Update progress
                val progress = ((index + 1) * 100) / totalItems
                setProgress(workDataOf(
                    KEY_PROGRESS to progress,
                    KEY_CURRENT_ITEM to index + 1,
                    KEY_TOTAL_ITEMS to totalItems
                ))

                // Show foreground notification
                setForeground(createForegroundInfo(index + 1, totalItems, uri))

                // Analyze and process media
                val media = mediaAnalyzer.analyzeMedia(uri)
                if (media != null) {
                    val outputFile = createOutputFile(media.name, media.type)

                    val result = when (media.type) {
                        MediaType.IMAGE -> {
                            imageProcessor.processImage(
                                inputUri = uri,
                                outputFile = outputFile,
                                squeezeRatio = squeezeRatio,
                                customRatio = customRatio,
                                quality = imageQuality,
                                preserveExif = true
                            )
                        }
                        MediaType.VIDEO -> {
                            videoProcessor.processVideo(
                                inputUri = uri,
                                outputFile = outputFile,
                                squeezeRatio = squeezeRatio,
                                customRatio = customRatio,
                                quality = videoQuality
                            ).first { it !is ProcessingResult.Progress }
                        }
                    }

                    when (result) {
                        is ProcessingResult.Success -> successCount++
                        is ProcessingResult.Error -> failedCount++
                        else -> {}
                    }
                } else {
                    failedCount++
                }
            }

            // Show completion notification
            showCompletionNotification(successCount, failedCount, totalItems)

            // Return final result
            val outputData = workDataOf(
                KEY_SUCCESS_COUNT to successCount,
                KEY_FAILED_COUNT to failedCount,
                KEY_TOTAL_ITEMS to totalItems
            )

            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure(workDataOf(
                KEY_ERROR_MESSAGE to (e.message ?: "Unknown error")
            ))
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Batch Processing",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows progress of batch media processing"
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createForegroundInfo(current: Int, total: Int, currentUri: Uri): ForegroundInfo {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Processing Media")
            .setContentText("Processing item $current of $total")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setProgress(total, current, false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()

        return ForegroundInfo(NOTIFICATION_ID, notification)
    }

    private fun showCompletionNotification(success: Int, failed: Int, total: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val message = buildString {
            append("Processed $total items")
            if (success > 0) append("\n✓ $success successful")
            if (failed > 0) append("\n✗ $failed failed")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Batch Processing Complete")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_COMPLETE_ID, notification)
    }

    private fun createOutputFile(originalName: String, type: MediaType): File {
        val outputDir = File(context.getExternalFilesDir(null), "desqueezed")
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val extension = when (type) {
            MediaType.IMAGE -> "jpg"
            MediaType.VIDEO -> "mp4"
        }
        val fileName = "${originalName.substringBeforeLast(".")}_desqueezed_$timestamp.$extension"

        return File(outputDir, fileName)
    }

    companion object {
        const val KEY_MEDIA_URIS = "media_uris"
        const val KEY_SQUEEZE_RATIO = "squeeze_ratio"
        const val KEY_CUSTOM_RATIO = "custom_ratio"
        const val KEY_IMAGE_QUALITY = "image_quality"
        const val KEY_VIDEO_QUALITY = "video_quality"
        const val KEY_PROGRESS = "progress"
        const val KEY_CURRENT_ITEM = "current_item"
        const val KEY_TOTAL_ITEMS = "total_items"
        const val KEY_SUCCESS_COUNT = "success_count"
        const val KEY_FAILED_COUNT = "failed_count"
        const val KEY_ERROR_MESSAGE = "error_message"

        private const val CHANNEL_ID = "batch_processing_channel"
        private const val NOTIFICATION_ID = 1001
        private const val NOTIFICATION_COMPLETE_ID = 1002
    }
}