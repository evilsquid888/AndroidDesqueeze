package com.desqueeze.ui.screens.processing

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.desqueeze.domain.model.ProcessingResult
import com.desqueeze.domain.model.SqueezeRatio
import com.desqueeze.ui.components.ComparisonSlider
import com.desqueeze.ui.components.SqueezeRatioSelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessingScreen(
    mediaUri: String,
    onNavigateBack: () -> Unit,
    viewModel: ProcessingViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uri = Uri.parse(mediaUri)

    val selectedRatio by viewModel.selectedRatio.collectAsState()
    val customRatio by viewModel.customRatio.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val processingResult by viewModel.processingResult.collectAsState()
    val processedUri by viewModel.processedUri.collectAsState()
    val showComparison by viewModel.showComparison.collectAsState()

    LaunchedEffect(uri) {
        viewModel.loadMedia(uri)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Process Media") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    processedUri?.let {
                        IconButton(
                            onClick = { viewModel.shareMedia(context) }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Preview area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            ) {
                if (showComparison && processedUri != null) {
                    ComparisonSlider(
                        originalUri = uri,
                        processedUri = processedUri!!,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = processedUri ?: uri,
                        contentDescription = "Preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                // Processing overlay
                if (isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Processing...",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            processingResult?.let { result ->
                                if (result is ProcessingResult.Progress) {
                                    Text(
                                        "${result.percentage}%",
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    "Squeeze Ratio",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                SqueezeRatioSelector(
                    selectedRatio = selectedRatio,
                    onRatioSelected = { viewModel.setSqueezeRatio(it) },
                    customRatio = customRatio,
                    onCustomRatioChanged = { viewModel.setCustomRatio(it) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Comparison toggle
                if (processedUri != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Show Comparison",
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = showComparison,
                            onCheckedChange = { viewModel.setShowComparison(it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Process button
                Button(
                    onClick = { viewModel.processMedia(context) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isProcessing
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(if (processedUri != null) "Re-process" else "Process")
                }

                // Error message
                processingResult?.let { result ->
                    if (result is ProcessingResult.Error) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = result.message,
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Success message
                if (processedUri != null && processingResult is ProcessingResult.Success) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = "Processing complete!",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}