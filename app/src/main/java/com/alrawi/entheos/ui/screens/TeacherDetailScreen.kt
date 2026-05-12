package com.alrawi.entheos.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.LineageNode
import com.alrawi.entheos.data.lineageTrees
import com.alrawi.entheos.ui.components.GoldDivider
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Full-page teacher biography screen.
 * Reached by tapping "EXPLORE" on an expanded lineage node.
 */
@Composable
fun TeacherDetailScreen(
    teacherName: String,
    traditionId: String,
) {
    // Find the teacher node by name from the matching tradition tree
    val tree = lineageTrees.find { it.traditionId == traditionId }
    val teacher = tree?.let { findNode(it.nodes, teacherName) }

    if (teacher == null) {
        // Fallback — should not happen in practice
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Teacher not found",
                style = Entheos.typography.headlineMedium.copy(fontSize = 16.sp),
                color = MutedText,
            )
        }
        return
    }

    // Staggered entrance
    var headerVisible by remember { mutableStateOf(false) }
    var detailsVisible by remember { mutableStateOf(false) }
    var quoteVisible by remember { mutableStateOf(false) }
    var lineageVisible by remember { mutableStateOf(false) }

    LaunchedEffect(teacherName) {
        delay(100)
        headerVisible = true
        delay(SESSION_FADE_IN.toLong())
        detailsVisible = true
        delay(200)
        quoteVisible = true
        delay(200)
        lineageVisible = true
    }

    val headerAlpha by animateFloatAsState(
        targetValue = if (headerVisible) 1f else 0f,
        animationSpec = tween(SESSION_FADE_IN, easing = EntheosCurve),
        label = "headerAlpha"
    )

    val detailAlpha by animateFloatAsState(
        targetValue = if (detailsVisible) 1f else 0f,
        animationSpec = tween(SESSION_FADE_IN, easing = EntheosCurve),
        label = "detailAlpha"
    )

    val quoteAlpha by animateFloatAsState(
        targetValue = if (quoteVisible) 1f else 0f,
        animationSpec = tween(TREE_QUOTE_FADE, easing = EntheosCurve),
        label = "quoteAlpha"
    )

    val lineageAlpha by animateFloatAsState(
        targetValue = if (lineageVisible) 1f else 0f,
        animationSpec = tween(SESSION_FADE_IN, easing = EntheosCurve),
        label = "lineageAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Resolve composable color before DrawScope
        val colorAccentGold = AccentGold

        // Gold circle ornament
        Canvas(modifier = Modifier.size(12.dp).alpha(headerAlpha)) {
            drawCircle(
                color = colorAccentGold,
                radius = size.minDimension / 2f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
            )
        }

        Spacer(Modifier.height(24.dp))

        // Teacher name — large display
        Text(
            text = teacher.name,
            style = Entheos.typography.displayLarge.copy(
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 1.sp,
                lineHeight = 44.sp,
            ),
            color = PrimaryText.copy(alpha = headerAlpha),
            textAlign = TextAlign.Center,
            modifier = Modifier.alpha(headerAlpha),
        )

        Spacer(Modifier.height(8.dp))

        // Era and location
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.alpha(headerAlpha),
        ) {
            if (teacher.era.isNotEmpty()) {
                Text(
                    text = teacher.era.uppercase(),
                    style = Entheos.typography.labelUI.copy(fontSize = 10.sp),
                    color = MutedText,
                )
            }
            if (teacher.era.isNotEmpty() && teacher.location.isNotEmpty()) {
                Text(
                    text = "  ·  ",
                    style = Entheos.typography.labelUI.copy(fontSize = 10.sp),
                    color = MutedText.copy(alpha = 0.5f),
                )
            }
            if (teacher.location.isNotEmpty()) {
                Text(
                    text = teacher.location.uppercase(),
                    style = Entheos.typography.labelUI.copy(fontSize = 10.sp),
                    color = MutedText,
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // Gold divider
        GoldDivider(modifier = Modifier.alpha(headerAlpha))

        Spacer(Modifier.height(40.dp))

        // Biography / Description
        if (teacher.description.isNotEmpty()) {
            Text(
                text = teacher.description,
                style = Entheos.typography.bodyReading.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 30.sp,
                ),
                color = SecondaryText.copy(alpha = detailAlpha),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(detailAlpha)
                    .padding(horizontal = 8.dp),
            )

            Spacer(Modifier.height(32.dp))
        }

        // Core Teaching pill
        if (teacher.coreTeaching.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(2.dp),
                color = Color.Transparent,
                border = BorderStroke(0.3.dp, AccentGold.copy(alpha = detailAlpha)),
                modifier = Modifier.alpha(detailAlpha),
            ) {
                Text(
                    text = teacher.coreTeaching.uppercase(),
                    style = Entheos.typography.tabLabel.copy(fontSize = 9.sp),
                    color = AccentGold.copy(alpha = detailAlpha),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }

            Spacer(Modifier.height(40.dp))
        }

        // Quote block
        if (teacher.quote.isNotEmpty()) {
            // Top gold rule
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(0.5.dp)
                    .alpha(quoteAlpha)
                    .background(AccentGold.copy(alpha = quoteAlpha))
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = teacher.quote,
                style = Entheos.typography.headlineMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraLight,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 34.sp,
                ),
                color = PrimaryText.copy(alpha = quoteAlpha),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(quoteAlpha)
                    .padding(horizontal = 16.dp),
            )

            Spacer(Modifier.height(24.dp))

            // Bottom gold rule
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(0.5.dp)
                    .alpha(quoteAlpha)
                    .background(AccentGold.copy(alpha = quoteAlpha))
            )

            Spacer(Modifier.height(40.dp))
        }

        // Lineage context — show tradition name
        if (tree != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(lineageAlpha),
            ) {
                GoldDivider()

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "TRADITION",
                    style = Entheos.typography.tabLabel,
                    color = MutedText.copy(alpha = lineageAlpha),
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = tree.traditionName,
                    style = Entheos.typography.headlineMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light,
                    ),
                    color = PrimaryText.copy(alpha = lineageAlpha),
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = tree.era,
                    style = Entheos.typography.labelUI.copy(
                        fontSize = 9.sp,
                    ),
                    color = MutedText.copy(alpha = lineageAlpha),
                )

                // Show teacher's students if any
                if (teacher.children.isNotEmpty()) {
                    Spacer(Modifier.height(32.dp))

                    Text(
                        text = "STUDENTS",
                        style = Entheos.typography.tabLabel,
                        color = MutedText.copy(alpha = lineageAlpha),
                    )

                    Spacer(Modifier.height(12.dp))

                    teacher.children.forEach { student ->
                        Text(
                            text = student.name,
                            style = Entheos.typography.headlineMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Light,
                                fontStyle = FontStyle.Italic,
                            ),
                            color = SecondaryText.copy(alpha = lineageAlpha),
                        )

                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(64.dp))
    }
}

/** Recursively search for a node by name within a list of lineage nodes. */
private fun findNode(nodes: List<LineageNode>, name: String): LineageNode? {
    for (node in nodes) {
        if (node.name == name) return node
        findNode(node.children, name)?.let { return it }
    }
    return null
}
