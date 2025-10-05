package com.desqueeze.domain.batch

import android.content.Context
import android.net.Uri
import androidx.work.*
import com.desqueeze.domain.model.BatchJob
import com.desqueeze.domain.model.SqueezeRatio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatchProcessor @Inject constructor(
    private val context: Context
) {
    private val _activeJobs = MutableStateFlow<List<BatchJob>>(emptyList())
    val activeJobs: Flow<List<BatchJob>> = _activeJobs

    fun processBatch(
        mediaUris: List<Uri>,
        squeezeRatio: SqueezeRatio,
        customRatio: Float? = null,
        imageQuality: Int = 95,
        videoQuality: String = "HIGH"
    ): UUID {
        val inputData = workDataOf(
            BatchProcessingWorker.KEY_MEDIA_URIS to mediaUris.map { it.toString() }.toTypedArray(),
            BatchProcessingWorker.KEY_SQUEEZE_RATIO to squeezeRatio.name,
            BatchProcessingWorker.KEY_CUSTOM_RATIO to customRatio,
            BatchProcessingWorker.KEY_IMAGE_QUALITY to imageQuality,
            BatchProcessingWorker.KEY_VIDEO_QUALITY to videoQuality
        )

        val batchWorkRequest = OneTimeWorkRequestBuilder<BatchProcessingWorker>()
            .setInputData(inputData)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresStorageNotLow(true)
                    .build()
            )
            .addTag(TAG_BATCH_PROCESSING)
            .build()

        WorkManager.getInstance(context).enqueue(batchWorkRequest)

        // Create batch job entry
        val batchJob = BatchJob(
            id = batchWorkRequest.id,
            totalItems = mediaUris.size,
            processedItems = 0,
            status = BatchJob.Status.PENDING,
            squeezeRatio = squeezeRatio
        )

        _activeJobs.value = _activeJobs.value + batchJob

        return batchWorkRequest.id
    }

    fun cancelBatch(jobId: UUID) {
        WorkManager.getInstance(context).cancelWorkById(jobId)
        updateJobStatus(jobId, BatchJob.Status.CANCELLED)
    }

    fun cancelAllBatches() {
        WorkManager.getInstance(context).cancelAllWorkByTag(TAG_BATCH_PROCESSING)
        _activeJobs.value = _activeJobs.value.map {
            it.copy(status = BatchJob.Status.CANCELLED)
        }
    }

    fun observeBatchProgress(jobId: UUID): Flow<WorkInfo> {
        return WorkManager.getInstance(context)
            .getWorkInfoByIdLiveData(jobId)
            .asFlow()
    }

    private fun updateJobStatus(jobId: UUID, status: BatchJob.Status) {
        _activeJobs.value = _activeJobs.value.map { job ->
            if (job.id == jobId) {
                job.copy(status = status)
            } else {
                job
            }
        }
    }

    fun updateJobProgress(jobId: UUID, processedItems: Int, status: BatchJob.Status) {
        _activeJobs.value = _activeJobs.value.map { job ->
            if (job.id == jobId) {
                job.copy(
                    processedItems = processedItems,
                    status = status
                )
            } else {
                job
            }
        }
    }

    companion object {
        const val TAG_BATCH_PROCESSING = "batch_processing"
    }
}

// Extension function to convert LiveData to Flow
private fun <T> androidx.lifecycle.LiveData<T>.asFlow(): Flow<T> = kotlinx.coroutines.flow.flow {
    val observer = androidx.lifecycle.Observer<T> { value ->
        kotlinx.coroutines.runBlocking {
            emit(value)
        }
    }
    observeForever(observer)
}