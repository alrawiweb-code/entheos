package com.alrawi.entheos.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.ui.theme.*

/**
 * Data for a single day in the weekly bar chart.
 */
data class DayBar(
    val label: String,   // e.g. "M", "T", "W"
    val minutes: Int,
)

/**
 * Custom Canvas bar chart showing 7 days of meditation activity.
 *
 * Gold-tinted bars on a warm background. Each bar is labeled with
 * the day initial and minute count. Animated reveal from bottom.
 *
 * @param days 7 [DayBar] entries (Mon–Sun).
 * @param height Height of the chart area (not including labels).
 * @param barWidth Width of each bar.
 */
@Composable
fun WeeklyBarChart(
    days: List<DayBar>,
    modifier: Modifier = Modifier,
    height: Dp = 120.dp,
    barWidth: Dp = 28.dp,
) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(days) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = EntheosCurve),
        )
    }

    val maxMinutes = (days.maxOfOrNull { it.minutes } ?: 1).coerceAtLeast(1)

    val colorDivider = Divider
    val colorAccentGold = AccentGold

    Column(modifier = modifier.fillMaxWidth()) {
        // Bar chart area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { day ->
                val fraction = (day.minutes.toFloat() / maxMinutes).coerceIn(0f, 1f)
                val animatedFraction = fraction * animationProgress.value

                Column(
                    modifier = Modifier.width(barWidth),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    // Minute label above bar
                    if (day.minutes > 0) {
                        Text(
                            text = "${day.minutes}",
                            style = Entheos.typography.labelUI.copy(fontSize = 8.sp),
                            color = MutedText,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(2.dp))
                    }

                    // The bar itself
                    Canvas(
                        modifier = Modifier
                            .width(barWidth)
                            .height(height * 0.85f) // Reserve space for minute label
                    ) {
                        val barHeight = size.height * animatedFraction
                        val bWidth = size.width * 0.6f
                        val xOffset = (size.width - bWidth) / 2f

                        if (barHeight > 0f) {
                            // Bar background track (subtle)
                            drawRoundRect(
                                color = colorDivider.copy(alpha = 0.3f),
                                topLeft = Offset(xOffset, 0f),
                                size = Size(bWidth, size.height),
                                cornerRadius = CornerRadius(4.dp.toPx()),
                            )

                            // Active bar
                            drawRoundRect(
                                color = colorAccentGold,
                                topLeft = Offset(xOffset, size.height - barHeight),
                                size = Size(bWidth, barHeight),
                                cornerRadius = CornerRadius(4.dp.toPx()),
                            )
                        } else {
                            // Empty day — just the track
                            drawRoundRect(
                                color = colorDivider.copy(alpha = 0.2f),
                                topLeft = Offset(xOffset, 0f),
                                size = Size(bWidth, size.height),
                                cornerRadius = CornerRadius(4.dp.toPx()),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Day labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            days.forEach { day ->
                Text(
                    text = day.label,
                    style = Entheos.typography.labelUI.copy(fontSize = 9.sp),
                    color = if (day.minutes > 0) PrimaryText else MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(barWidth),
                )
            }
        }
    }
}
