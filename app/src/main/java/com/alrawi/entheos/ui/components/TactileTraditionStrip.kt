package com.alrawi.entheos.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.Tradition
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

private val ITEM_WIDTH = 160.dp
private const val FRICTION = 0.94f
private const val MIN_VELOCITY = 250f
private const val SNAP_DURATION = 300

@Composable
fun <T> TactileTraditionStrip(
    items: List<T>,
    initialIndex: Int,
    itemLabel: (T) -> String,
    onItemSelected: (Int) -> Unit,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val itemWidthPx = with(density) { ITEM_WIDTH.toPx() }
    
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        contentAlignment = Alignment.Center
    ) {
        val viewportWidth = with(density) { maxWidth.toPx() }
        val centerPoint = viewportWidth / 2
        
        // Offset that centers the initial index
        val initialOffset = centerPoint - (initialIndex * itemWidthPx) - (itemWidthPx / 2)
        
        val offset = remember { Animatable(initialOffset) }
        val velocityTracker = remember { VelocityTracker() }
        var isDragging by remember { mutableStateOf(false) }
        
        // Pulse animation state
        val pulseScale = remember { Animatable(1f) }
        
        val focusedIndex = remember(offset.value) {
            val centerOffset = centerPoint - offset.value
            val index = (centerOffset / itemWidthPx).toInt()
            index.coerceIn(0, items.size - 1)
        }
        
        // Trigger haptic on index change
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
                val centerOffset = centerPoint - offset.value
                val targetIndex = (centerOffset / itemWidthPx).roundToInt().coerceIn(0, items.size - 1)
                val targetOffset = centerPoint - (targetIndex * itemWidthPx) - (itemWidthPx / 2)
                
                offset.animateTo(
                    targetValue = targetOffset,
                    animationSpec = tween(SNAP_DURATION, easing = CubicBezierEasing(0.25f, 0.8f, 0.25f, 1f))
                )
                
                onItemSelected(targetIndex)
                
                // Visual Pulse
                pulseScale.animateTo(1.08f, tween(75))
                pulseScale.animateTo(1f, tween(75))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    coroutineScope {
                        detectHorizontalDragGestures(
                            onDragStart = { 
                                isDragging = true
                                scope.launch { offset.stop() }
                            },
                            onDragEnd = {
                                isDragging = false
                                val velocity = velocityTracker.calculateVelocity().x
                                if (velocity.absoluteValue > MIN_VELOCITY) {
                                    scope.launch {
                                        // Custom momentum loop matching the spec's FRICTION
                                        var currentVelocity = velocity / 60f // Rough per-frame velocity
                                        while (currentVelocity.absoluteValue > 1f && !isDragging) {
                                            offset.snapTo(offset.value + currentVelocity)
                                            currentVelocity *= FRICTION
                                            
                                            // Boundary logic (rubber banding)
                                            val minOffset = centerPoint - ((items.size - 1) * itemWidthPx) - (itemWidthPx / 2)
                                            val maxOffset = centerPoint - (itemWidthPx / 2)
                                            
                                            if (offset.value > maxOffset || offset.value < minOffset) {
                                                currentVelocity *= 0.5f // Higher friction at boundaries
                                            }
                                            
                                            withFrameNanos { it } // Wait for next frame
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
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                scope.launch {
                                    val newOffset = offset.value + dragAmount
                                    
                                    // Rubber banding at boundaries
                                    val minOffset = centerPoint - ((items.size - 1) * itemWidthPx) - (itemWidthPx / 2)
                                    val maxOffset = centerPoint - (itemWidthPx / 2)
                                    
                                    val finalOffset = when {
                                        newOffset > maxOffset -> maxOffset + (newOffset - maxOffset) * 0.3f
                                        newOffset < minOffset -> minOffset + (newOffset - minOffset) * 0.3f
                                        else -> newOffset
                                    }
                                    
                                    offset.snapTo(finalOffset)
                                }
                            }
                        )
                    }
                }
        ) {
            items.forEachIndexed { index, item ->
                val itemCenterOffset = offset.value + (index * itemWidthPx) + (itemWidthPx / 2)
                val distanceFromCenter = (centerPoint - itemCenterOffset).absoluteValue
                val normalizedDistance = (distanceFromCenter / itemWidthPx).coerceIn(0f, 1f)
                
                // Visual properties based on distance
                val isFocused = index == focusedIndex
                val scale = lerp(1.05f, 0.95f, normalizedDistance) * (if (isFocused) pulseScale.value else 1f)
                val alpha = lerp(1f, 0.65f, normalizedDistance)
                
                Box(
                    modifier = Modifier
                        .width(ITEM_WIDTH)
                        .fillMaxHeight()
                        .graphicsLayer {
                            translationX = offset.value + (index * itemWidthPx)
                            this.scaleX = scale
                            this.scaleY = scale
                            this.alpha = alpha
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = itemLabel(item).uppercase(),
                        style = Entheos.typography.tabLabel.copy(
                            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
                            letterSpacing = 1.sp
                        ),
                        color = if (isFocused) Color(0xFF5D4017) else Color(0xFF000000),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Glass Lens Slab - Border-only frame for transparency and depth
        Box(
            modifier = Modifier
                .size(width = 152.dp, height = 54.dp)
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
                    shape = RoundedCornerShape(16.dp)
                )
                // Inner "refraction" rim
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
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            // Top Edge Highlight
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
                                Color.White.copy(alpha = 0.6f),
                                Color.Transparent,
                            )
                        ),
                        shape = RoundedCornerShape(1.dp)
                    )
            )

            // Bottom Edge Highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .padding(bottom = 1.dp)
                    .align(Alignment.BottomCenter)
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                AccentGold.copy(alpha = 0.4f),
                                Color.Transparent,
                            )
                        ),
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + fraction * (stop - start)
