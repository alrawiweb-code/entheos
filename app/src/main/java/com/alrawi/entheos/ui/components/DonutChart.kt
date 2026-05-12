package com.alrawi.entheos.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.ui.theme.*

/**
 * A single slice in the donut chart.
 */
data class DonutSlice(
    val label: String,
    val value: Float,
    val color: Color,
)

/** Curated palette for tradition breakdown — earthy, warm, premium. */
val TraditionColors = listOf(
    Color(0xFFC4A265), // Gold
    Color(0xFF8B7355), // Warm Brown
    Color(0xFF6B8E7B), // Sage Green
    Color(0xFF9B8AA0), // Muted Lavender
    Color(0xFFB07D62), // Terracotta
    Color(0xFF7A9EAF), // Dusty Blue
    Color(0xFFAA8866), // Amber
    Color(0xFF8A9A8A), // Moss
)

/**
 * Custom Canvas donut chart with animated reveal.
 *
 * @param slices The data slices to render.
 * @param centerLabel Text displayed in the center of the donut.
 * @param centerSubLabel Secondary text below the center label.
 * @param size Diameter of the donut.
 * @param strokeWidth Thickness of the donut ring.
 */
@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    centerLabel: String = "",
    centerSubLabel: String = "",
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    strokeWidth: Dp = 24.dp,
) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(slices) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = EntheosCurve)
        )
    }

    val total = slices.sumOf { it.value.toDouble() }.toFloat()

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (total == 0f) return@Canvas

            val stroke = strokeWidth.toPx()
            val diameter = this.size.minDimension - stroke
            val topLeft = Offset(
                (this.size.width - diameter) / 2f,
                (this.size.height - diameter) / 2f,
            )
            val arcSize = Size(diameter, diameter)

            var startAngle = -90f // Start from top
            val gapDegrees = if (slices.size > 1) 3f else 0f

            slices.forEach { slice ->
                val sweepAngle = (slice.value / total) * 360f - gapDegrees
                val animatedSweep = sweepAngle * animationProgress.value

                if (animatedSweep > 0f) {
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }

                startAngle += sweepAngle + gapDegrees
            }
        }

        // Center text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            if (centerLabel.isNotEmpty()) {
                Text(
                    text = centerLabel,
                    style = Entheos.typography.displayLarge.copy(
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                    ),
                    color = PrimaryText,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
            if (centerSubLabel.isNotEmpty()) {
                Text(
                    text = centerSubLabel,
                    style = Entheos.typography.labelUI.copy(fontSize = 9.sp),
                    color = MutedText,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * Legend row showing colored dot + label + value for a donut slice.
 */
@Composable
fun DonutLegendItem(
    slice: DonutSlice,
    total: Float,
    modifier: Modifier = Modifier,
) {
    val percentage = if (total > 0f) ((slice.value / total) * 100).toInt() else 0

    Row(
        modifier = modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Color dot
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(slice.color)
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = slice.label,
            style = Entheos.typography.headlineMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
            ),
            color = PrimaryText,
            modifier = Modifier.weight(1f),
        )

        Text(
            text = "${percentage}%",
            style = Entheos.typography.labelUI.copy(fontSize = 11.sp),
            color = MutedText,
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = "${slice.value.toInt()}",
            style = Entheos.typography.labelUI.copy(fontSize = 10.sp),
            color = MutedText,
        )
    }
}
