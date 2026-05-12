package com.alrawi.entheos.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.LineageNode
import com.alrawi.entheos.data.LineageTree
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Renders a full lineage tree with animated ink-draw entrance and glowing revelation.
 * Root blooms in → glowing path draws downward → nodes ignite sequentially.
 */
@Composable
fun LineageTreeView(
    tree: LineageTree,
    modifier: Modifier = Modifier,
    onTeacherTap: ((LineageNode) -> Unit)? = null,
) {
    var isVisible by remember(tree.traditionId) { mutableStateOf(false) }
    var expandedNodeName by remember(tree.traditionId) { mutableStateOf<String?>(null) }

    LaunchedEffect(tree.traditionId) {
        isVisible = false
        expandedNodeName = null
        delay(50)
        isVisible = true
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Root node with bloom
        AnimatedTreeRoot(
            name = tree.traditionName,
            era = tree.era,
            visible = isVisible,
        )

        // Recursive branches
        tree.nodes.forEach { node ->
            AnimatedBranch(
                node = node,
                depth = 0,
                parentVisible = isVisible,
                baseDelay = TREE_ROOT_FADE.toLong() + TREE_INK_DRAW.toLong(),
                expandedNodeName = expandedNodeName,
                onNodeTap = { tappedNode ->
                    expandedNodeName = if (expandedNodeName == tappedNode.name) null else tappedNode.name
                },
                onTeacherTap = onTeacherTap,
            )
        }
    }
}

@Composable
private fun AnimatedTreeRoot(
    name: String,
    era: String,
    visible: Boolean,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(TREE_ROOT_FADE, easing = EntheosCurve),
        label = "rootAlpha"
    )

    // Root bloom — spike then settle
    val rootBloom = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        if (visible) {
            rootBloom.snapTo(0f)
            rootBloom.animateTo(1f, tween(120, easing = LinearEasing))
            rootBloom.animateTo(0f, tween(TREE_NODE_BLOOM, easing = EntheosCurve))
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(bottom = 8.dp),
    ) {
        // Resolve composable colors before DrawScope
        val colorAccentGold = AccentGold

        // Gold-bordered circle with bloom glow
        Canvas(modifier = Modifier.size(8.dp)) {
            // Bloom halo
            if (rootBloom.value > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colorAccentGold.copy(alpha = rootBloom.value * 0.35f),
                            Color.Transparent,
                        ),
                        radius = size.minDimension * 3f,
                    ),
                    radius = size.minDimension * 3f,
                )
            }
            drawCircle(
                color = colorAccentGold.copy(alpha = alpha),
                radius = size.minDimension / 2f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
            )
        }

        Spacer(Modifier.height(12.dp))

        // Name with brief illumination
        val rootNameColor = lerp(
            PrimaryText.copy(alpha = alpha),
            AccentGold.copy(alpha = alpha),
            rootBloom.value * 0.4f,
        )

        Text(
            text = name,
            style = Entheos.typography.headlineMedium.copy(
                fontSize = 15.sp,
                color = rootNameColor,
            ),
        )

        Text(
            text = era,
            style = Entheos.typography.labelUI.copy(
                fontSize = 9.sp,
                color = MutedText.copy(alpha = alpha),
            ),
        )
    }
}

@Composable
private fun AnimatedBranch(
    node: LineageNode,
    depth: Int,
    parentVisible: Boolean,
    baseDelay: Long,
    expandedNodeName: String?,
    onNodeTap: (LineageNode) -> Unit,
    onTeacherTap: ((LineageNode) -> Unit)?,
) {
    val nodeIndex = depth
    val myDelay = baseDelay + (nodeIndex * TREE_NODE_STAGGER)
    val isExpanded = expandedNodeName == node.name
    val hasDetails = node.description.isNotEmpty() || node.quote.isNotEmpty()

    var nodeVisible by remember(node.name) { mutableStateOf(false) }
    var lineVisible by remember(node.name) { mutableStateOf(false) }

    LaunchedEffect(parentVisible, node.name) {
        if (parentVisible) {
            delay(myDelay)
            lineVisible = true
            delay(TREE_INK_DRAW.toLong())
            nodeVisible = true
        } else {
            lineVisible = false
            nodeVisible = false
        }
    }

    // Branch line ink draw
    val lineProgress by animateFloatAsState(
        targetValue = if (lineVisible) 1f else 0f,
        animationSpec = tween(TREE_INK_DRAW, easing = EntheosCurve),
        label = "lineProgress"
    )

    val nodeAlpha by animateFloatAsState(
        targetValue = if (nodeVisible) 1f else 0f,
        animationSpec = tween(TREE_ROOT_FADE, easing = EntheosCurve),
        label = "nodeAlpha"
    )

    // Bloom: precise spike-and-decay via Animatable
    val bloom = remember { Animatable(0f) }
    LaunchedEffect(nodeVisible) {
        if (nodeVisible) {
            bloom.snapTo(0f)
            bloom.animateTo(1f, tween(100, easing = LinearEasing))
            bloom.animateTo(0f, tween(TREE_NODE_BLOOM, easing = EntheosCurve))
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Vertical branch line with traveling glow tip
        val lineHeight = 48.dp
        val isDashed = depth > 0

        // Resolve composable colors before DrawScope lambdas
        val colorAccentGold = AccentGold
        val colorGoldSoft = GoldSoft
        val colorMutedText = MutedText

        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(lineHeight),
        ) {
            // Glow layer — rendered behind, allowed to extend softly
            if (lineProgress > 0.01f && lineProgress < 0.99f) {
                Canvas(
                    modifier = Modifier
                        .width(24.dp)
                        .height(lineHeight)
                ) {
                    val centerX = size.width / 2
                    val tipY = size.height * lineProgress
                    val glowRadius = 6.dp.toPx()

                    // Soft halo at the leading edge
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colorAccentGold.copy(alpha = 0.3f),
                                colorAccentGold.copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                            center = Offset(centerX, tipY),
                            radius = glowRadius,
                        ),
                        radius = glowRadius,
                        center = Offset(centerX, tipY),
                    )

                    // Bright core dot
                    drawCircle(
                        color = colorGoldSoft.copy(alpha = 0.7f),
                        radius = 1.dp.toPx(),
                        center = Offset(centerX, tipY),
                    )
                }
            }

            // Line layer — precise 1dp wide, drawn on top
            Canvas(
                modifier = Modifier
                    .width(1.dp)
                    .height(lineHeight)
            ) {
                val lineEnd = size.height * lineProgress
                if (isDashed) {
                    drawLine(
                        color = colorMutedText.copy(alpha = 0.5f),
                        start = Offset(size.width / 2, 0f),
                        end = Offset(size.width / 2, lineEnd),
                        strokeWidth = 0.3.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(4.dp.toPx(), 4.dp.toPx())
                        ),
                    )
                } else {
                    drawLine(
                        color = colorMutedText.copy(alpha = 0.5f),
                        start = Offset(size.width / 2, 0f),
                        end = Offset(size.width / 2, lineEnd),
                        strokeWidth = 0.3.dp.toPx(),
                    )
                }
            }
        }

        // Node circle + name (tappable if has details)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(vertical = 4.dp)
                .then(
                    if (hasDetails) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onNodeTap(node) }
                    } else Modifier
                ),
        ) {
            // Animated circle with bloom and breathing pulse
            InteractiveNodeCircle(
                depth = depth,
                nodeAlpha = nodeAlpha,
                bloomValue = bloom.value,
                hasDetails = hasDetails,
                isExpanded = isExpanded,
            )

            Spacer(Modifier.height(8.dp))

            // Name with gentle illumination during bloom
            val restColor = if (depth == 0) PrimaryText else SecondaryText
            val nameColor = lerp(
                restColor.copy(alpha = nodeAlpha),
                AccentGold.copy(alpha = nodeAlpha),
                bloom.value * 0.35f,
            )

            Text(
                text = node.name,
                style = Entheos.typography.bodyReading.copy(
                    fontSize = if (depth == 0) 16.sp else 14.sp,
                    fontStyle = FontStyle.Normal,
                    fontWeight = FontWeight.Light,
                    color = nameColor,
                ),
            )

            if (node.era.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = node.era.uppercase(),
                        style = Entheos.typography.labelUI.copy(
                            fontSize = 9.sp,
                            color = MutedText.copy(alpha = nodeAlpha),
                        ),
                    )

                    if (node.location.isNotEmpty()) {
                        Text(
                            text = "  ·  ",
                            style = Entheos.typography.labelUI.copy(
                                fontSize = 9.sp,
                                color = MutedText.copy(alpha = nodeAlpha * 0.6f),
                            ),
                        )
                        Text(
                            text = node.location.uppercase(),
                            style = Entheos.typography.labelUI.copy(
                                fontSize = 9.sp,
                                color = MutedText.copy(alpha = nodeAlpha),
                            ),
                        )
                    }
                }
            }
        }

        // Expandable detail card
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(
                animationSpec = tween(TREE_NODE_EXPAND, easing = EntheosCurve),
                expandFrom = Alignment.Top,
            ) + fadeIn(
                animationSpec = tween(TREE_NODE_EXPAND, easing = EntheosCurve),
            ),
            exit = shrinkVertically(
                animationSpec = tween(TREE_NODE_EXPAND, easing = EntheosCurve),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(
                animationSpec = tween(TREE_NODE_EXPAND / 2, easing = EntheosCurve),
            ),
        ) {
            NodeDetailCard(
                node = node,
                onViewFull = onTeacherTap?.let { callback -> { callback(node) } },
            )
        }

        // Recurse children
        node.children.forEach { child ->
            AnimatedBranch(
                node = child,
                depth = depth + 1,
                parentVisible = nodeVisible,
                baseDelay = TREE_NODE_STAGGER,
                expandedNodeName = expandedNodeName,
                onNodeTap = onNodeTap,
                onTeacherTap = onTeacherTap,
            )
        }
    }
}

/**
 * Node circle with a soft bloom ignition and breathing pulse.
 */
@Composable
private fun InteractiveNodeCircle(
    depth: Int,
    nodeAlpha: Float,
    bloomValue: Float,
    hasDetails: Boolean,
    isExpanded: Boolean,
) {
    val baseSize = if (depth == 0) 5.dp else 3.dp
    val expandedSize = if (depth == 0) 7.dp else 5.dp

    val circleSize by animateDpAsState(
        targetValue = if (isExpanded) expandedSize else baseSize,
        animationSpec = tween(TREE_NODE_EXPAND, easing = EntheosCurve),
        label = "circleSize"
    )

    // Breathing pulse for interactive nodes
    val infiniteTransition = rememberInfiniteTransition(label = "nodePulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(TREE_NODE_PULSE, easing = EntheosCurve),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha"
    )

    val strokeAlpha = when {
        isExpanded -> nodeAlpha
        hasDetails -> nodeAlpha * pulseAlpha
        else -> nodeAlpha * 0.5f
    }

    // Resolve composable colors before DrawScope
    val colorAccentGold = AccentGold
    val colorGoldSoft = GoldSoft

    Canvas(modifier = Modifier.size(circleSize)) {
        // Bloom halo — soft radial glow behind the circle
        if (bloomValue > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colorAccentGold.copy(alpha = bloomValue * 0.4f),
                        colorAccentGold.copy(alpha = bloomValue * 0.1f),
                        Color.Transparent,
                    ),
                    radius = size.minDimension * 3.5f,
                ),
                radius = size.minDimension * 3.5f,
            )
        }

        // The circle itself
        if (depth == 0) {
            drawCircle(
                color = colorAccentGold.copy(alpha = strokeAlpha),
                radius = size.minDimension / 2f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.5.dp.toPx()),
            )
        } else {
            drawCircle(
                color = (if (hasDetails) colorAccentGold else colorGoldSoft).copy(alpha = strokeAlpha),
                radius = size.minDimension / 2f,
            )
        }
    }
}

/**
 * Expandable card showing description, core teaching, and quote with staggered entrance.
 */
@Composable
private fun NodeDetailCard(
    node: LineageNode,
    onViewFull: (() -> Unit)? = null,
) {
    // Staggered entrance for detail elements
    var descVisible by remember { mutableStateOf(false) }
    var teachingVisible by remember { mutableStateOf(false) }
    var quoteVisible by remember { mutableStateOf(false) }
    var linkVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(TREE_DETAIL_STAGGER)
        descVisible = true
        delay(TREE_DETAIL_STAGGER)
        teachingVisible = true
        delay(TREE_DETAIL_STAGGER)
        quoteVisible = true
        delay(TREE_DETAIL_STAGGER)
        linkVisible = true
    }

    val descAlpha by animateFloatAsState(
        targetValue = if (descVisible) 1f else 0f,
        animationSpec = tween(TREE_NODE_EXPAND, easing = EntheosCurve),
        label = "descAlpha"
    )

    val teachingAlpha by animateFloatAsState(
        targetValue = if (teachingVisible) 1f else 0f,
        animationSpec = tween(TREE_NODE_EXPAND, easing = EntheosCurve),
        label = "teachingAlpha"
    )

    val quoteAlpha by animateFloatAsState(
        targetValue = if (quoteVisible) 1f else 0f,
        animationSpec = tween(TREE_QUOTE_FADE, easing = EntheosCurve),
        label = "quoteAlpha"
    )

    val linkAlpha by animateFloatAsState(
        targetValue = if (linkVisible) 1f else 0f,
        animationSpec = tween(TREE_NODE_EXPAND, easing = EntheosCurve),
        label = "linkAlpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        // Description
        if (node.description.isNotEmpty()) {
            Text(
                text = node.description,
                style = Entheos.typography.bodyReading.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Light,
                    lineHeight = 22.sp,
                ),
                color = SecondaryText.copy(alpha = descAlpha),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(descAlpha),
            )

            Spacer(Modifier.height(12.dp))
        }

        // Core Teaching pill
        if (node.coreTeaching.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(2.dp),
                color = Color.Transparent,
                border = BorderStroke(0.3.dp, AccentGold.copy(alpha = teachingAlpha)),
                modifier = Modifier.alpha(teachingAlpha),
            ) {
                Text(
                    text = node.coreTeaching.uppercase(),
                    style = Entheos.typography.tabLabel.copy(fontSize = 9.sp),
                    color = AccentGold.copy(alpha = teachingAlpha),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }

            Spacer(Modifier.height(16.dp))
        }

        // Quote block with gold rules
        if (node.quote.isNotEmpty()) {
            // Top gold rule
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(0.5.dp)
                    .alpha(quoteAlpha)
                    .background(AccentGold.copy(alpha = quoteAlpha))
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = node.quote,
                style = Entheos.typography.headlineMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 24.sp,
                ),
                color = PrimaryText.copy(alpha = quoteAlpha),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(quoteAlpha),
            )

            Spacer(Modifier.height(12.dp))

            // Bottom gold rule
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(0.5.dp)
                    .alpha(quoteAlpha)
                    .background(AccentGold.copy(alpha = quoteAlpha))
            )
        }

        // "View Full" link
        if (onViewFull != null) {
            Spacer(Modifier.height(12.dp))

            Text(
                text = "EXPLORE",
                style = Entheos.typography.tabLabel.copy(
                    letterSpacing = 3.sp,
                ),
                color = AccentGold.copy(alpha = linkAlpha * 0.7f),
                modifier = Modifier
                    .alpha(linkAlpha)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onViewFull() },
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}
