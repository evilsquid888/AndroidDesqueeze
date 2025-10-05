package com.desqueeze.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.desqueeze.domain.model.SqueezeRatio

@Composable
fun SqueezeRatioSelector(
    selectedRatio: SqueezeRatio,
    onRatioSelected: (SqueezeRatio) -> Unit,
    customRatio: Float,
    onCustomRatioChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Preset ratio buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SqueezeRatio.values().filter { it != SqueezeRatio.CUSTOM }.forEach { ratio ->
                FilterChip(
                    selected = selectedRatio == ratio,
                    onClick = { onRatioSelected(ratio) },
                    label = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(ratio.displayName)
                            Text(
                                ratio.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }

            // Custom ratio chip
            FilterChip(
                selected = selectedRatio == SqueezeRatio.CUSTOM,
                onClick = { onRatioSelected(SqueezeRatio.CUSTOM) },
                label = { Text("Custom") }
            )
        }

        // Custom ratio slider (shown when custom is selected)
        if (selectedRatio == SqueezeRatio.CUSTOM) {
            Spacer(modifier = Modifier.height(16.dp))

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Custom Ratio",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        String.format("%.2fx", customRatio),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = customRatio,
                    onValueChange = onCustomRatioChanged,
                    valueRange = 1.0f..3.0f,
                    steps = 39, // Creates 0.05 increments
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "1.0x",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "3.0x",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}