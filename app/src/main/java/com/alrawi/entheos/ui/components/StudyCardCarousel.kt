package com.alrawi.entheos.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

// ─────────────────────────────────────────────────────────
//  Slot Positions — calibrated for cinematic depth feel
// ─────────────────────────────────────────────────────────

private data class SlotState(
    val translationX: Float,
    val translationZ: Float,
    val rotationY: Float,
    val scaleX: Float,
    val scaleY: Float,
    val alpha: Float,
    val zIndex: Float,
)

private fun leftSlot(density: Float) = SlotState(
    translationX = -90f * density,
    translationZ = -80f,
    rotationY = -10f,
    scaleX = 0.90f,
    scaleY = 0.90f,
    alpha = 1f,
    zIndex = 1f,
)

private fun centerSlot(density: Float) = SlotState(
    translationX = 0f,
    translationZ = 0f,
    rotationY = 0f,
    scaleX = 1f,
    scaleY = 1f,
    alpha = 1f,
    zIndex = 2f,
)

private fun rightSlot(density: Float) = SlotState(
    translationX = 90f * density,
    translationZ = -80f,
    rotationY = 10f,
    scaleX = 0.90f,
    scaleY = 0.90f,
    alpha = 1f,
    zIndex = 1f,
)

private fun exitLeftSlot(density: Float) = SlotState(
    translationX = -240f * density,
    translationZ = -160f,
    rotationY = -25f,
    scaleX = 0.80f,
    scaleY = 0.80f,
    alpha = 0f,
    zIndex = 0f,
)

private fun exitRightSlot(density: Float) = SlotState(
    translationX = 240f * density,
    translationZ = -160f,
    rotationY = 25f,
    scaleX = 0.80f,
    scaleY = 0.80f,
    alpha = 0f,
    zIndex = 0f,
)

private fun drawnOutRightSlot(density: Float) = SlotState(
    translationX = 110f * density,
    translationZ = -40f,
    rotationY = 15f,
    scaleX = 0.95f,
    scaleY = 0.95f,
    alpha = 1f,
    zIndex = 1f,
)

private fun drawnOutLeftSlot(density: Float) = SlotState(
    translationX = -110f * density,
    translationZ = -40f,
    rotationY = -15f,
    scaleX = 0.95f,
    scaleY = 0.95f,
    alpha = 1f,
    zIndex = 1f,
)

// ─────────────────────────────────────────────────────────
//  Differentiated Spring Specs
// ─────────────────────────────────────────────────────────

/** Hero card arriving at center — slightly bouncy, lively. */
private val heroSpring = spring<Float>(dampingRatio = 0.7f, stiffness = 800f)

/** Yielding card pushed aside — smooth recession. */
private val yieldSpring = spring<Float>(dampingRatio = 0.85f, stiffness = 600f)

/** Exiting card leaving viewport — graceful, no bounce. */
private val exitSpring = spring<Float>(dampingRatio = 1f, stiffness = 400f)

/** New card entering from edge — lively arrival. */
private val enterSpring = spring<Float>(dampingRatio = 0.75f, stiffness = 700f)

/** Snap-back when drag doesn't meet threshold. */
private val snapBackSpring = spring<Float>(dampingRatio = 0.6f, stiffness = 500f)

/** Quick draw-out phase. */
private val drawOutSpring = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 4000f)

// ─────────────────────────────────────────────────────────
//  AnimatedSlot — animatable properties for a card position
// ─────────────────────────────────────────────────────────

private class AnimatedSlot(initial: SlotState) {
    val translationX = Animatable(initial.translationX)
    val translationZ = Animatable(initial.translationZ)
    val rotationY = Animatable(initial.rotationY)
    val scaleX = Animatable(initial.scaleX)
    val scaleY = Animatable(initial.scaleY)
    val alpha = Animatable(initial.alpha)
    val zIndex = Animatable(initial.zIndex)

    suspend fun snapTo(state: SlotState) {
        translationX.snapTo(state.translationX)
        translationZ.snapTo(state.translationZ)
        rotationY.snapTo(state.rotationY)
        scaleX.snapTo(state.scaleX)
        scaleY.snapTo(state.scaleY)
        alpha.snapTo(state.alpha)
        zIndex.snapTo(state.zIndex)
    }

    suspend fun snapZIndex(z: Float) {
        zIndex.snapTo(z)
    }

    suspend fun animateTo(
        state: SlotState,
        springSpec: AnimationSpec<Float> = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        animateAlpha: Boolean = true,
    ) {
        kotlinx.coroutines.coroutineScope {
            launch { translationX.animateTo(state.translationX, springSpec) }
            launch { translationZ.animateTo(state.translationZ, springSpec) }
            launch { rotationY.animateTo(state.rotationY, springSpec) }
            launch { scaleX.animateTo(state.scaleX, springSpec) }
            launch { scaleY.animateTo(state.scaleY, springSpec) }
            if (animateAlpha) {
                launch { alpha.animateTo(state.alpha, springSpec) }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────
//  StudyCardCarousel
// ─────────────────────────────────────────────────────────

/**
 * Premium 3-card stacked carousel with cinematic depth transitions.
 *
 * Features:
 * - Live drag-follow: cards track the finger in real-time during a swipe
 * - Differentiated spring curves per card role (hero, yield, exit, enter)
 * - Press-scale micro-animation on the center card
 * - Staggered orchestration for natural motion
 *
 * @param items The full list of items to display
 * @param currentIndex The currently focused index (center card)
 * @param onIndexChanged Called when the center card changes
 * @param onDragProgress Emits normalized drag progress [-1..1] for parent UI parallax
 * @param cardContent Composable slot for rendering each card
 */
@Composable
fun <T> StudyCardCarousel(
    items: List<T>,
    currentIndex: Int,
    onIndexChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateCallbacks: ((next: () -> Unit, previous: () -> Unit) -> Unit)? = null,
    onDragProgress: ((Float) -> Unit)? = null,
    cardContent: @Composable (item: T, isCenterCard: Boolean) -> Unit,
) {
    val density = LocalDensity.current
    val dpPx = with(density) { 1.dp.toPx() }
    val cameraDist = 12f * density.density

    val scope = rememberCoroutineScope()
    var isAnimating by remember { mutableStateOf(false) }

    // Live drag offset tracked during finger movement
    var dragOffsetX by remember { mutableFloatStateOf(0f) }

    // Press-scale for center card
    var isCenterPressed by remember { mutableStateOf(false) }
    val centerPressScale by animateFloatAsState(
        targetValue = if (isCenterPressed) STUDY_PRESS_SCALE else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 1000f),
        label = "centerPressScale"
    )

    // Create an AnimatedSlot for each card
    val cardSlots = remember(items.size) {
        items.indices.map { idx ->
            val initialSlot = when (idx - currentIndex) {
                0 -> centerSlot(dpPx)
                -1 -> leftSlot(dpPx)
                1 -> rightSlot(dpPx)
                else -> if (idx < currentIndex) exitLeftSlot(dpPx) else exitRightSlot(dpPx)
            }
            AnimatedSlot(initialSlot)
        }
    }

    // Reset slots when currentIndex changes externally (snap, no animation)
    LaunchedEffect(currentIndex) {
        if (!isAnimating) {
            items.indices.forEach { idx ->
                launch {
                    val targetSlot = when (idx - currentIndex) {
                        0 -> centerSlot(dpPx)
                        -1 -> leftSlot(dpPx)
                        1 -> rightSlot(dpPx)
                        else -> if (idx < currentIndex) exitLeftSlot(dpPx) else exitRightSlot(dpPx)
                    }
                    cardSlots[idx].snapTo(targetSlot)
                }
            }
        }
    }

    // ── Navigation Animation Functions ──

    fun animateNext() {
        if (isAnimating || currentIndex >= items.lastIndex) return
        isAnimating = true
        dragOffsetX = 0f

        val centerIdx = currentIndex
        val rightIdx = currentIndex + 1
        val leftIdx = currentIndex - 1
        val newRightIdx = currentIndex + 2

        scope.launch {
            if (leftIdx >= 0) cardSlots[leftIdx].snapTo(leftSlot(dpPx))
            if (newRightIdx <= items.lastIndex) cardSlots[newRightIdx].snapTo(exitRightSlot(dpPx))

            kotlinx.coroutines.coroutineScope {
                // 1. Right card draws out, then settles as hero
                launch {
                    cardSlots[rightIdx].animateTo(drawnOutRightSlot(dpPx), drawOutSpring)
                    cardSlots[rightIdx].snapZIndex(2f)
                    cardSlots[rightIdx].animateTo(centerSlot(dpPx), heroSpring)
                }

                // 2. Center card yields to the left (slight stagger)
                launch {
                    kotlinx.coroutines.delay(30L)
                    cardSlots[centerIdx].snapZIndex(1.5f)
                    cardSlots[centerIdx].animateTo(leftSlot(dpPx), yieldSpring)
                    cardSlots[centerIdx].snapZIndex(1f)
                }

                // 3. Old left card exits (staggered)
                if (leftIdx >= 0) {
                    launch {
                        kotlinx.coroutines.delay(50L)
                        cardSlots[leftIdx].animateTo(exitLeftSlot(dpPx), exitSpring)
                    }
                }

                // 4. New right card enters (staggered)
                if (newRightIdx <= items.lastIndex) {
                    launch {
                        kotlinx.coroutines.delay(40L)
                        cardSlots[newRightIdx].animateTo(rightSlot(dpPx), enterSpring)
                    }
                }
            }

            onIndexChanged(currentIndex + 1)
            isAnimating = false
        }
    }

    fun animatePrevious() {
        if (isAnimating || currentIndex <= 0) return
        isAnimating = true
        dragOffsetX = 0f

        val centerIdx = currentIndex
        val leftIdx = currentIndex - 1
        val rightIdx = currentIndex + 1
        val newLeftIdx = currentIndex - 2

        scope.launch {
            if (rightIdx <= items.lastIndex) cardSlots[rightIdx].snapTo(rightSlot(dpPx))
            if (newLeftIdx >= 0) cardSlots[newLeftIdx].snapTo(exitLeftSlot(dpPx))

            kotlinx.coroutines.coroutineScope {
                // 1. Left card draws out, then settles as hero
                launch {
                    cardSlots[leftIdx].animateTo(drawnOutLeftSlot(dpPx), drawOutSpring)
                    cardSlots[leftIdx].snapZIndex(2f)
                    cardSlots[leftIdx].animateTo(centerSlot(dpPx), heroSpring)
                }

                // 2. Center card yields to the right (slight stagger)
                launch {
                    kotlinx.coroutines.delay(30L)
                    cardSlots[centerIdx].snapZIndex(1.5f)
                    cardSlots[centerIdx].animateTo(rightSlot(dpPx), yieldSpring)
                    cardSlots[centerIdx].snapZIndex(1f)
                }

                // 3. Old right card exits (staggered)
                if (rightIdx <= items.lastIndex) {
                    launch {
                        kotlinx.coroutines.delay(50L)
                        cardSlots[rightIdx].animateTo(exitRightSlot(dpPx), exitSpring)
                    }
                }

                // 4. New left card enters (staggered)
                if (newLeftIdx >= 0) {
                    launch {
                        kotlinx.coroutines.delay(40L)
                        cardSlots[newLeftIdx].animateTo(leftSlot(dpPx), enterSpring)
                    }
                }
            }

            onIndexChanged(currentIndex - 1)
            isAnimating = false
        }
    }

    // Snap-back drag offset with spring when drag is cancelled
    fun snapBackDragOffset() {
        scope.launch {
            val animatable = Animatable(dragOffsetX)
            animatable.animateTo(0f, snapBackSpring) { dragOffsetX = value }
            dragOffsetX = 0f
        }
    }

    val latestAnimateNext by rememberUpdatedState { animateNext() }
    val latestAnimatePrevious by rememberUpdatedState { animatePrevious() }

    // Expose navigation callbacks to parent
    LaunchedEffect(onNavigateCallbacks) {
        onNavigateCallbacks?.invoke(
            { latestAnimateNext() },
            { latestAnimatePrevious() }
        )
    }

    // Swipe detection with live drag tracking
    val velocityTracker = remember { VelocityTracker() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(currentIndex) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        velocityTracker.resetTracking()
                        isCenterPressed = true
                    },
                    onDragEnd = {
                        isCenterPressed = false
                        val velocity = velocityTracker.calculateVelocity().x
                        val absOffset = dragOffsetX.absoluteValue

                        if (!isAnimating) {
                            when {
                                // Fling left or drag past threshold → next
                                (velocity < -STUDY_DRAG_VELOCITY_THRESHOLD ||
                                        absOffset > STUDY_DRAG_COMMIT_THRESHOLD) &&
                                        dragOffsetX < 0 -> {
                                    animateNext()
                                }
                                // Fling right or drag past threshold → previous
                                (velocity > STUDY_DRAG_VELOCITY_THRESHOLD ||
                                        absOffset > STUDY_DRAG_COMMIT_THRESHOLD) &&
                                        dragOffsetX > 0 -> {
                                    animatePrevious()
                                }
                                // Didn't meet threshold — spring back
                                else -> snapBackDragOffset()
                            }
                        } else {
                            snapBackDragOffset()
                        }
                        velocityTracker.resetTracking()
                    },
                    onDragCancel = {
                        isCenterPressed = false
                        snapBackDragOffset()
                        velocityTracker.resetTracking()
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        velocityTracker.addPosition(
                            change.uptimeMillis,
                            change.position,
                        )
                        if (!isAnimating) {
                            // Elastic drag: dampen when at bounds
                            val elasticity = when {
                                dragAmount > 0 && currentIndex <= 0 -> 0.25f
                                dragAmount < 0 && currentIndex >= items.lastIndex -> 0.25f
                                else -> 0.7f
                            }
                            dragOffsetX += dragAmount * elasticity

                            // Emit normalized progress for parent parallax effects
                            val maxDrag = STUDY_DRAG_COMMIT_THRESHOLD * 2f
                            onDragProgress?.invoke(
                                (dragOffsetX / maxDrag).coerceIn(-1f, 1f)
                            )
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Render visible cards based on their alpha
        val visibleIndices = items.indices.filter { cardSlots[it].alpha.value > 0.01f }

        visibleIndices.forEach { idx ->
            val isCenter = cardSlots[idx].zIndex.value >= 1.8f

            // Parallax factor: center card follows drag 1:1, side cards at 0.6x
            val parallaxFactor = if (isCenter) 1f else 0.6f
            val liveDragOffset = dragOffsetX * parallaxFactor

            // Press-scale only applies to center card
            val pressScale = if (isCenter) centerPressScale else 1f

            CardSlot(
                anim = cardSlots[idx],
                cameraDistance = cameraDist,
                liveDragOffset = liveDragOffset,
                pressScale = pressScale,
            ) {
                cardContent(items[idx], isCenter)
            }
        }
    }
}

@Composable
private fun CardSlot(
    anim: AnimatedSlot,
    cameraDistance: Float,
    liveDragOffset: Float = 0f,
    pressScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .zIndex(anim.zIndex.value)
            .graphicsLayer {
                this.translationX = anim.translationX.value + liveDragOffset
                this.rotationY = anim.rotationY.value + (liveDragOffset * 0.015f)
                this.scaleX = anim.scaleX.value * pressScale
                this.scaleY = anim.scaleY.value * pressScale
                this.alpha = anim.alpha.value
                this.cameraDistance = cameraDistance
            },
    ) {
        content()
    }
}
