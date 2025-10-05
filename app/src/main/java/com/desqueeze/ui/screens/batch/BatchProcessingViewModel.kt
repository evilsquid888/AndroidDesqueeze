package com.desqueeze.ui.screens.batch

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.desqueeze.domain.batch.BatchProcessor
import com.desqueeze.domain.model.BatchJob
import com.desqueeze.domain.model.SqueezeRatio
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class BatchProcessingViewModel @Inject constructor(
    application: Application,
    private val batchProcessor: BatchProcessor
) : AndroidViewModel(application) {

    private val _mediaUris = MutableStateFlow<List<Uri>>(emptyList())
    val mediaUris: StateFlow<List<Uri>> = _mediaUris

    private val _selectedRatio = MutableStateFlow(SqueezeRatio.RATIO_1_33)
    val selectedRatio: StateFlow<SqueezeRatio> = _selectedRatio

    private val _customRatio = MutableStateFlow(1.33f)
    val customRatio: StateFlow<Float> = _customRatio

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    private val _batchJobs = MutableStateFlow<List<BatchJob>>(emptyList())
    val batchJobs: StateFlow<List<BatchJob>> = _batchJobs

    private val _currentJob = MutableStateFlow<BatchJob?>(null)
    val currentJob: StateFlow<BatchJob?> = _currentJob

    private var currentJobId: UUID? = null

    init {
        // Observe active jobs from batch processor
        viewModelScope.launch {
            batchProcessor.activeJobs.collect { jobs ->
                _batchJobs.value = jobs
                _currentJob.value = jobs.firstOrNull { it.status == BatchJob.Status.PROCESSING }
                _isProcessing.value = jobs.any { it.status == BatchJob.Status.PROCESSING }
            }
        }
    }

    fun setMediaUris(uris: List<Uri>) {
        _mediaUris.value = uris
    }

    fun setSqueezeRatio(ratio: SqueezeRatio) {
        _selectedRatio.value = ratio
    }

    fun setCustomRatio(ratio: Float) {
        _customRatio.value = ratio
    }

    fun startBatchProcessing() {
        if (_mediaUris.value.isEmpty()) return

        viewModelScope.launch {
            _isProcessing.value = true

            val jobId = batchProcessor.processBatch(
                mediaUris = _mediaUris.value,
                squeezeRatio = _selectedRatio.value,
                customRatio = if (_selectedRatio.value == SqueezeRatio.CUSTOM) _customRatio.value else null,
                imageQuality = 95,
                videoQuality = "HIGH"
            )

            currentJobId = jobId

            // Observe job progress
            batchProcessor.observeBatchProgress(jobId).collect { workInfo ->
                when (workInfo.state) {
                    WorkInfo.State.RUNNING -> {
                        val progress = workInfo.progress
                        val currentItem = progress.getInt(BatchProcessingWorker.KEY_CURRENT_ITEM, 0)
                        val totalItems = progress.getInt(BatchProcessingWorker.KEY_TOTAL_ITEMS, 0)

                        batchProcessor.updateJobProgress(
                            jobId = jobId,
                            processedItems = currentItem,
                            status = BatchJob.Status.PROCESSING
                        )
                    }
                    WorkInfo.State.SUCCEEDED -> {
                        val outputData = workInfo.outputData
                        val successCount = outputData.getInt(BatchProcessingWorker.KEY_SUCCESS_COUNT, 0)
                        val totalItems = outputData.getInt(BatchProcessingWorker.KEY_TOTAL_ITEMS, 0)

                        batchProcessor.updateJobProgress(
                            jobId = jobId,
                            processedItems = totalItems,
                            status = BatchJob.Status.COMPLETED
                        )
                        _isProcessing.value = false
                    }
                    WorkInfo.State.FAILED -> {
                        batchProcessor.updateJobProgress(
                            jobId = jobId,
                            processedItems = 0,
                            status = BatchJob.Status.FAILED
                        )
                        _isProcessing.value = false
                    }
                    WorkInfo.State.CANCELLED -> {
                        batchProcessor.updateJobProgress(
                            jobId = jobId,
                            processedItems = 0,
                            status = BatchJob.Status.CANCELLED
                        )
                        _isProcessing.value = false
                    }
                    else -> { /* ENQUEUED, BLOCKED states */ }
                }
            }
        }
    }

    fun cancelCurrentJob() {
        currentJobId?.let {
            batchProcessor.cancelBatch(it)
        }
    }

    fun cancelJob(jobId: UUID) {
        batchProcessor.cancelBatch(jobId)
    }

    fun cancelAllJobs() {
        batchProcessor.cancelAllBatches()
    }
}