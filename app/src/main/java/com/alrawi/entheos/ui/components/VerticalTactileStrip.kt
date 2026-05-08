package com.alrawi.entheos.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

private val ITEM_HEIGHT = 100.dp
private const val V_FRICTION = 0.93f
private const val V_MIN_VELOCITY = 250f
private const val V_SNAP_DURATION = 320

/**
 * Vertical tactile tradition selector with glass lens effect.
 * Mirrors the physics and aesthetics of [TactileTraditionStrip] but scrolls vertically.
 *
 * Each item shows a title and a subtitle line, with the focused item framed by
 * the glass lens overlay and rendered in AccentGold.
 */
@Composable
fun <T> VerticalTactileStrip(
    items: List<T>,
    initialIndex: Int = 0,
    itemHeight: androidx.compose.ui.unit.Dp = 100.dp,
    lensHeight: androidx.compose.ui.unit.Dp = 96.dp,
    lensWidthFraction: Float = 0.85f,
    itemTitle: (T) -> String,
    itemSubtitle: ((T) -> String)? = null,
    onItemSelected: (Int) -> Unit,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val itemHeightPx = with(density) { itemHeight.toPx() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        val viewportHeight = with(density) { maxHeight.toPx() }
        val centerPoint = viewportHeight / 2

        // Offset that centres the initial index
        val initialOffset = centerPoint - (initialIndex * itemHeightPx) - (itemHeightPx / 2)

        val offset = remember { Animatable(initialOffset) }
        val velocityTracker = remember { VelocityTracker() }
        var isDragging by remember { mutableStateOf(false) }

        val isIdle by remember { derivedStateOf { !isDragging && !offset.isRunning } }
        val nonFocusedVisibility by animateFloatAsState(
            targetValue = if (isIdle) 0f else 1f,
            animationSpec = tween(300),
            label = "nonFocusedVisibility"
        )
        val arrowsAlpha by animateFloatAsState(
            targetValue = if (isIdle) 1f else 0f,
            animationSpec = tween(300),
            label = "arrowsAlpha"
        )

        // Pulse animation on snap
        val pulseScale = remember { Animatable(1f) }

        val focusedIndex = remember(offset.value) {
            val fractionalIndex = (centerPoint - offset.value - (itemHeightPx / 2f)) / itemHeightPx
            val index = fractionalIndex.roundToInt()
            index.coerceIn(0, items.size - 1)
        }

        // Haptic on index change
        var lastHapticIndex by remember { mutableIntStateOf(initialIndex) }
        LaunchedEffect(focusedIndex) {
            if (focusedIndex != lastHapticIndex) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                lastHapticIndex = focusedIndex
            }
        }

        val scope = rememberCoroutineScope()

        fun snapToNearest() {
            scope.launch {
                val fractionalIndex = (centerPoint - offset.value - (itemHeightPx / 2f)) / itemHeightPx
                val targetIndex = fractionalIndex.roundToInt()
                    .coerceIn(0, items.size - 1)
                val targetOffset =
                    centerPoint - (targetIndex * itemHeightPx) - (itemHeightPx / 2)

                offset.animateTo(
                    targetValue = targetOffset,
                    animationSpec = tween(
                        V_SNAP_DURATION,
                        easing = CubicBezierEasing(0.25f, 0.8f, 0.25f, 1f)
                    ),
                )

                onItemSelected(targetIndex)

                // Visual pulse
                pulseScale.animateTo(1.06f, tween(80))
                pulseScale.animateTo(1f, tween(80))
            }
        }

        // Gesture surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    coroutineScope {
                        detectVerticalDragGestures(
                            onDragStart = {
                                isDragging = true
                                scope.launch { offset.stop() }
                            },
                            onDragEnd = {
                                isDragging = false
                                val velocity = velocityTracker.calculateVelocity().y
                                if (velocity.absoluteValue > V_MIN_VELOCITY) {
                                    scope.launch {
                                        var currentVelocity = velocity / 60f
                                        while (currentVelocity.absoluteValue > 1f && !isDragging) {
                                            offset.snapTo(offset.value + currentVelocity)
                                            currentVelocity *= V_FRICTION

                                            val minOffset = centerPoint -
                                                    ((items.size - 1) * itemHeightPx) -
                                                    (itemHeightPx / 2)
                                            val maxOffset = centerPoint - (itemHeightPx / 2)

                                            if (offset.value > maxOffset || offset.value < minOffset) {
                                                currentVelocity *= 0.5f
                                            }

                                            withFrameNanos { it }
                                        }
                                        snapToNearest()
                                    }
                                } else {
                                    snapToNearest()
                                }
                                velocityTracker.resetTracking()
                            },
                            onDragCancel = {
                                isDragging = false
                                snapToNearest()
                                velocityTracker.resetTracking()
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                velocityTracker.addPosition(
                                    change.uptimeMillis,
                                    change.position,
                                )
                                scope.launch {
                                    val newOffset = offset.value + dragAmount

                                    val minOffset = centerPoint -
                                            ((items.size - 1) * itemHeightPx) -
                                            (itemHeightPx / 2)
                                    val maxOffset = centerPoint - (itemHeightPx / 2)

                                    val finalOffset = when {
                                        newOffset > maxOffset ->
                                            maxOffset + (newOffset - maxOffset) * 0.3f
                                        newOffset < minOffset ->
                                            minOffset + (newOffset - minOffset) * 0.3f
                                        else -> newOffset
                                    }

                                    offset.snapTo(finalOffset)
                                }
                            },
                        )
                    }
                },
        ) {
            // Render items
            items.forEachIndexed { index, item ->
                val itemCenterY =
                    offset.value + (index * itemHeightPx) + (itemHeightPx / 2)
                val distanceFromCenter =
                    (centerPoint - itemCenterY).absoluteValue
                val normalizedDistance =
                    (distanceFromCenter / itemHeightPx).coerceIn(0f, 1.5f) / 1.5f

                val isFocused = index == focusedIndex
                val scale = vLerp(1f, 0.88f, normalizedDistance) *
                        (if (isFocused) pulseScale.value else 1f)
                val baseAlpha = vLerp(1f, 0.4f, normalizedDistance)
                val alpha = if (isFocused) baseAlpha else baseAlpha * nonFocusedVisibility

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .graphicsLayer {
                            translationY = offset.value + (index * itemHeightPx)
                            this.scaleX = scale
                            this.scaleY = scale
                            this.alpha = alpha
                        },
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = itemTitle(item).uppercase(),
                        style = Entheos.typography.labelUI.copy(
                            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
                            letterSpacing = 2.sp,
                            fontSize = if (isFocused) 14.sp else 12.sp,
                        ),
                        color = if (isFocused) AccentGold else PrimaryText,
                        textAlign = TextAlign.Center,
                    )

                    if (itemSubtitle != null) {
                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = itemSubtitle(item),
                            style = Entheos.typography.headlineMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Light,
                                fontStyle = FontStyle.Italic,
                            ),
                            color = if (isFocused) SecondaryText else MutedText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 48.dp),
                        )
                    }
                }
            }
        }

        // ── Glass Lens Slab ── Thicker borders for a high-end "slab" feel
        Box(
            modifier = Modifier
                .fillMaxWidth(lensWidthFraction)
                .height(lensHeight)
                .align(Alignment.Center)
                .scale(pulseScale.value)
                // Outer structural rim
                .border(
                    width = 3.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.8f),
                            AccentGold.copy(alpha = 0.3f),
                            Color.White.copy(alpha = 0.5f),
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                // Inner "refraction" rim for thickness
                .padding(2.dp)
                .border(
                    width = 0.8.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.4f),
                            Color.Transparent,
                            AccentGold.copy(alpha = 0.2f)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                ),
        ) {
            // Top Edge "Light Catching" Highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .padding(top = 1.dp)
                    .align(Alignment.TopCenter)
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.7f),
                                Color.Transparent,
                            )
                        ),
                        shape = RoundedCornerShape(1.dp)
                    )
            )

            // Bottom "Prism" Refraction
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .padding(bottom = 2.dp)
                    .align(Alignment.BottomCenter)
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                AccentGold.copy(alpha = 0.5f),
                                Color.Transparent,
                            )
                        ),
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }

        // Up Arrow
        if (focusedIndex > 0 || arrowsAlpha > 0f) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = "Scroll Up",
                tint = MutedText.copy(alpha = arrowsAlpha * if (focusedIndex > 0) 1f else 0f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = -(lensHeight / 2) - 24.dp)
                    .size(24.dp)
            )
        }

        // Down Arrow
        if (focusedIndex < items.lastIndex || arrowsAlpha > 0f) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Scroll Down",
                tint = MutedText.copy(alpha = arrowsAlpha * if (focusedIndex < items.lastIndex) 1f else 0f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (lensHeight / 2) + 24.dp)
                    .size(24.dp)
            )
        }
    }
}

private fun vLerp(start: Float, stop: Float, fraction: Float): Float =
    start + fraction * (stop - start)
