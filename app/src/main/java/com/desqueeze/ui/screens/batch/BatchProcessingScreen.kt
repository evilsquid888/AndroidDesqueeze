package com.desqueeze.ui.screens.batch

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.desqueeze.domain.model.BatchJob
import com.desqueeze.domain.model.SqueezeRatio
import com.desqueeze.ui.components.SqueezeRatioSelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchProcessingScreen(
    mediaUris: List<Uri>,
    onNavigateBack: () -> Unit,
    viewModel: BatchProcessingViewModel = hiltViewModel()
) {
    val selectedRatio by viewModel.selectedRatio.collectAsState()
    val customRatio by viewModel.customRatio.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val batchJobs by viewModel.batchJobs.collectAsState()
    val currentJob by viewModel.currentJob.collectAsState()

    LaunchedEffect(mediaUris) {
        viewModel.setMediaUris(mediaUris)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Batch Processing") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Settings Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "Processing ${mediaUris.size} items",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text(
                        "Squeeze Ratio",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    SqueezeRatioSelector(
                        selectedRatio = selectedRatio,
                        onRatioSelected = { viewModel.setSqueezeRatio(it) },
                        customRatio = customRatio,
                        onCustomRatioChanged = { viewModel.setCustomRatio(it) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.startBatchProcessing() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isProcessing
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                        }
                        Text(
                            if (isProcessing) "Processing..." else "Start Processing",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }

            // Current Job Progress
            currentJob?.let { job ->
                BatchJobCard(
                    job = job,
                    isActive = true,
                    onCancel = { viewModel.cancelCurrentJob() }
                )
            }

            // Jobs List
            if (batchJobs.isNotEmpty()) {
                Text(
                    "Processing Queue",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(batchJobs) { job ->
                        BatchJobCard(
                            job = job,
                            isActive = false,
                            onCancel = { viewModel.cancelJob(job.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchJobCard(
    job: BatchJob,
    isActive: Boolean,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = if (isActive) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Batch Job",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        "${job.processedItems} / ${job.totalItems} items",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                AnimatedContent(targetState = job.status, label = "status") { status ->
                    when (status) {
                        BatchJob.Status.PENDING -> {
                            Chip(
                                onClick = { },
                                label = { Text("Pending") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                        BatchJob.Status.PROCESSING -> {
                            Chip(
                                onClick = { },
                                label = { Text("Processing") },
                                leadingIcon = {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                            )
                        }
                        BatchJob.Status.COMPLETED -> {
                            Chip(
                                onClick = { },
                                label = { Text("Completed") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                        BatchJob.Status.FAILED -> {
                            Chip(
                                onClick = { },
                                label = { Text("Failed") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Error,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                        BatchJob.Status.CANCELLED -> {
                            Chip(
                                onClick = { },
                                label = { Text("Cancelled") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Cancel,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }

                if (job.status == BatchJob.Status.PROCESSING || job.status == BatchJob.Status.PENDING) {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                }
            }

            if (job.status == BatchJob.Status.PROCESSING) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { job.progress },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "${job.progressPercentage}%",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}