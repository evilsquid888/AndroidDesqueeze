package com.desqueeze.ui.screens.processing

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.desqueeze.domain.model.Media
import com.desqueeze.domain.model.MediaType
import com.desqueeze.domain.model.ProcessingResult
import com.desqueeze.domain.model.SqueezeRatio
import com.desqueeze.domain.processor.ImageProcessor
import com.desqueeze.domain.processor.VideoProcessor
import com.desqueeze.utils.MediaAnalyzer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ProcessingViewModel @Inject constructor(
    application: Application,
    private val imageProcessor: ImageProcessor,
    private val videoProcessor: VideoProcessor,
    private val mediaAnalyzer: MediaAnalyzer
) : AndroidViewModel(application) {

    private val _currentMedia = MutableStateFlow<Media?>(null)
    val currentMedia: StateFlow<Media?> = _currentMedia

    private val _selectedRatio = MutableStateFlow(SqueezeRatio.RATIO_1_33)
    val selectedRatio: StateFlow<SqueezeRatio> = _selectedRatio

    private val _customRatio = MutableStateFlow(1.33f)
    val customRatio: StateFlow<Float> = _customRatio

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    private val _processingResult = MutableStateFlow<ProcessingResult?>(null)
    val processingResult: StateFlow<ProcessingResult?> = _processingResult

    private val _processedUri = MutableStateFlow<Uri?>(null)
    val processedUri: StateFlow<Uri?> = _processedUri

    private val _showComparison = MutableStateFlow(false)
    val showComparison: StateFlow<Boolean> = _showComparison

    fun loadMedia(uri: Uri) {
        viewModelScope.launch {
            val media = mediaAnalyzer.analyzeMedia(uri)
            _currentMedia.value = media

            // Auto-detect squeeze ratio from EXIF
            media?.exifData?.detectedSqueezeRatio?.let { ratio ->
                _selectedRatio.value = ratio
            }
        }
    }

    fun setSqueezeRatio(ratio: SqueezeRatio) {
        _selectedRatio.value = ratio
    }

    fun setCustomRatio(ratio: Float) {
        _customRatio.value = ratio
    }

    fun setShowComparison(show: Boolean) {
        _showComparison.value = show
    }

    fun processMedia(context: Context) {
        viewModelScope.launch {
            val media = _currentMedia.value ?: return@launch
            _isProcessing.value = true
            _processingResult.value = null

            try {
                val outputFile = createOutputFile(media)
                val ratio = if (_selectedRatio.value == SqueezeRatio.CUSTOM) {
                    _customRatio.value
                } else {
                    _selectedRatio.value.value
                }

                when (media.type) {
                    MediaType.IMAGE -> {
                        val result = imageProcessor.processImage(
                            inputUri = media.uri,
                            outputFile = outputFile,
                            squeezeRatio = _selectedRatio.value,
                            customRatio = if (_selectedRatio.value == SqueezeRatio.CUSTOM) ratio else null
                        )
                        handleProcessingResult(result)
                    }
                    MediaType.VIDEO -> {
                        videoProcessor.processVideo(
                            inputUri = media.uri,
                            outputFile = outputFile,
                            squeezeRatio = _selectedRatio.value,
                            customRatio = if (_selectedRatio.value == SqueezeRatio.CUSTOM) ratio else null
                        ).collect { result ->
                            handleProcessingResult(result)
                        }
                    }
                }
            } catch (e: Exception) {
                _processingResult.value = ProcessingResult.Error(e.message ?: "Unknown error")
            } finally {
                _isProcessing.value = false
            }
        }
    }

    private fun handleProcessingResult(result: ProcessingResult) {
        _processingResult.value = result
        when (result) {
            is ProcessingResult.Success -> {
                _processedUri.value = result.outputUri
            }
            is ProcessingResult.Error -> {
                _processedUri.value = null
            }
            is ProcessingResult.Progress -> {
                // Progress updates handled by UI
            }
        }
    }

    private fun createOutputFile(media: Media): File {
        val app = getApplication<Application>()
        val outputDir = File(app.getExternalFilesDir(null), "desqueezed")
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val extension = when (media.type) {
            MediaType.IMAGE -> "jpg"
            MediaType.VIDEO -> "mp4"
        }
        val fileName = "${media.name.substringBeforeLast(".")}_desqueezed_$timestamp.$extension"

        return File(outputDir, fileName)
    }

    fun shareMedia(context: Context) {
        _processedUri.value?.let { uri ->
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = _currentMedia.value?.let { media ->
                    when (media.type) {
                        MediaType.IMAGE -> "image/*"
                        MediaType.VIDEO -> "video/*"
                    }
                } ?: "*/*"

                val shareUri = if (uri.scheme == "file") {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        File(uri.path!!)
                    )
                } else {
                    uri
                }

                putExtra(Intent.EXTRA_STREAM, shareUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Share desqueezed media"))
        }
    }
}