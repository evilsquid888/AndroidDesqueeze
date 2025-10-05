package com.desqueeze.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ComparisonSlider(
    originalUri: Uri,
    processedUri: Uri,
    modifier: Modifier = Modifier
) {
    var sliderPosition by remember { mutableStateOf(0.5f) }
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .clipToBounds()
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, dragAmount ->
                    sliderPosition = (sliderPosition + dragAmount / size.width).coerceIn(0f, 1f)
                }
            }
    ) {
        // Original image (left side)
        AsyncImage(
            model = originalUri,
            contentDescription = "Original",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        // Processed image (right side) with clip
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(sliderPosition)
                .align(Alignment.CenterEnd)
        ) {
            AsyncImage(
                model = processedUri,
                contentDescription = "Processed",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                alignment = Alignment.CenterEnd
            )
        }

        // Slider line and handle
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val sliderX = size.width * sliderPosition

            // Draw vertical line
            drawLine(
                color = Color.White,
                start = Offset(sliderX, 0f),
                end = Offset(sliderX, size.height),
                strokeWidth = with(density) { 2.dp.toPx() },
                cap = StrokeCap.Round
            )

            // Draw handle circle
            drawCircle(
                color = Color.White,
                radius = with(density) { 12.dp.toPx() },
                center = Offset(sliderX, size.height / 2)
            )

            // Draw inner circle for better visibility
            drawCircle(
                color = Color.Black.copy(alpha = 0.3f),
                radius = with(density) { 10.dp.toPx() },
                center = Offset(sliderX, size.height / 2)
            )

            // Draw arrows
            val arrowSize = with(density) { 6.dp.toPx() }
            val arrowY = size.height / 2

            // Left arrow
            drawLine(
                color = Color.White,
                start = Offset(sliderX - arrowSize * 2, arrowY - arrowSize),
                end = Offset(sliderX - arrowSize, arrowY),
                strokeWidth = with(density) { 2.dp.toPx() },
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(sliderX - arrowSize * 2, arrowY + arrowSize),
                end = Offset(sliderX - arrowSize, arrowY),
                strokeWidth = with(density) { 2.dp.toPx() },
                cap = StrokeCap.Round
            )

            // Right arrow
            drawLine(
                color = Color.White,
                start = Offset(sliderX + arrowSize * 2, arrowY - arrowSize),
                end = Offset(sliderX + arrowSize, arrowY),
                strokeWidth = with(density) { 2.dp.toPx() },
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(sliderX + arrowSize * 2, arrowY + arrowSize),
                end = Offset(sliderX + arrowSize, arrowY),
                strokeWidth = with(density) { 2.dp.toPx() },
                cap = StrokeCap.Round
            )

            // Labels
            drawLabel(this, density, "Original", sliderX - with(density) { 60.dp.toPx() }, 30f)
            drawLabel(this, density, "Processed", sliderX + with(density) { 20.dp.toPx() }, 30f)
        }
    }
}

private fun drawLabel(
    drawScope: DrawScope,
    density: androidx.compose.ui.unit.Density,
    text: String,
    x: Float,
    y: Float
) {
    // Note: In a real implementation, you'd use drawText with a TextPainter
    // For simplicity, we're just drawing a background rect here
    // The actual text would be rendered using a separate Composable overlay
}