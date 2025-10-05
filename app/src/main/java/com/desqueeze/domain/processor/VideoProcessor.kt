package com.desqueeze.domain.processor

import android.content.Context
import android.net.Uri
import com.arthenica.mobileffmpeg.Config
import com.arthenica.mobileffmpeg.FFmpeg
import com.desqueeze.domain.model.ProcessingResult
import com.desqueeze.domain.model.SqueezeRatio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Singleton
class VideoProcessor @Inject constructor(
    private val context: Context
) {

    fun processVideo(
        inputUri: Uri,
        outputFile: File,
        squeezeRatio: SqueezeRatio,
        customRatio: Float? = null,
        quality: VideoQuality = VideoQuality.HIGH
    ): Flow<ProcessingResult> = flow {
        val inputPath = getPathFromUri(inputUri)
            ?: throw Exception("Cannot access input video")

        val ratio = customRatio ?: squeezeRatio.value
        val outputPath = outputFile.absolutePath

        // Build FFmpeg command
        val command = buildFFmpegCommand(
            inputPath = inputPath,
            outputPath = outputPath,
            ratio = ratio,
            quality = quality
        )

        // Set up progress callback
        Config.enableStatisticsCallback { statistics ->
            val timeMs = statistics.time
            // TODO: Calculate actual percentage based on video duration
            // For now, emit progress updates
        }

        // Execute FFmpeg command
        val result = suspendCoroutine<Int> { continuation ->
            FFmpeg.executeAsync(command) { executionId, returnCode ->
                continuation.resume(returnCode)
            }
        }

        when (result) {
            Config.RETURN_CODE_SUCCESS -> {
                emit(ProcessingResult.Success(
                    outputUri = Uri.fromFile(outputFile),
                    processingTimeMs = 0L // TODO: Track actual time
                ))
            }
            Config.RETURN_CODE_CANCEL -> {
                emit(ProcessingResult.Error("Processing cancelled"))
            }
            else -> {
                emit(ProcessingResult.Error("FFmpeg error: $result"))
            }
        }

        // Clean up
        Config.resetStatistics()
    }

    private fun buildFFmpegCommand(
        inputPath: String,
        outputPath: String,
        ratio: Float,
        quality: VideoQuality
    ): String {
        // Calculate scale filter
        val scaleFilter = "scale=iw*$ratio:ih"

        // Build command based on quality setting
        return when (quality) {
            VideoQuality.LOW -> {
                "-i \"$inputPath\" -vf $scaleFilter -c:v libx264 -preset faster -crf 28 -c:a copy \"$outputPath\""
            }
            VideoQuality.MEDIUM -> {
                "-i \"$inputPath\" -vf $scaleFilter -c:v libx264 -preset medium -crf 23 -c:a copy \"$outputPath\""
            }
            VideoQuality.HIGH -> {
                "-i \"$inputPath\" -vf $scaleFilter -c:v libx264 -preset slow -crf 18 -c:a copy \"$outputPath\""
            }
            VideoQuality.LOSSLESS -> {
                "-i \"$inputPath\" -vf $scaleFilter -c:v libx264 -preset veryslow -crf 0 -c:a copy \"$outputPath\""
            }
        }
    }

    private suspend fun getPathFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        when (uri.scheme) {
            "file" -> uri.path
            "content" -> {
                // For content URIs, we need to copy to a temp file
                // or use FFmpeg's protocol support
                val tempFile = File(context.cacheDir, "temp_video_${System.currentTimeMillis()}.mp4")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                tempFile.absolutePath
            }
            else -> null
        }
    }

    fun cancelProcessing() {
        FFmpeg.cancel()
    }

    enum class VideoQuality {
        LOW,      // CRF 28, faster preset
        MEDIUM,   // CRF 23, medium preset
        HIGH,     // CRF 18, slow preset
        LOSSLESS  // CRF 0, veryslow preset
    }
}