package com.alrawi.entheos.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.alrawi.entheos.ui.theme.*
import kotlin.math.roundToInt

data class TabItem(val label: String, val route: String)

/**
 * Text-only tab bar with animated gold underline that glides between tabs.
 * DM Mono, 8sp, uppercase. No icons.
 */
@Composable
fun EntheosTabBar(
    tabs: List<TabItem>,
    selectedRoute: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val tabPositions = remember { mutableStateMapOf<String, Pair<Float, Float>>() } // route -> (x, width)

    val selectedTabInfo = tabPositions[selectedRoute]

    val animatedX by animateFloatAsState(
        targetValue = selectedTabInfo?.first ?: 0f,
        animationSpec = tween(TAB_UNDERLINE_DURATION, easing = EntheosCurve),
        label = "tabX"
    )
    val animatedWidth by animateFloatAsState(
        targetValue = selectedTabInfo?.second ?: 0f,
        animationSpec = tween(TAB_UNDERLINE_DURATION, easing = EntheosCurve),
        label = "tabWidth"
    )

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val isSelected = tab.route == selectedRoute
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) PrimaryText else MutedText,
                    animationSpec = tween(TAB_UNDERLINE_DURATION, easing = EntheosCurve),
                    label = "tabColor_${tab.route}"
                )

                Box(
                    modifier = Modifier
                        .onGloballyPositioned { coordinates ->
                            tabPositions[tab.route] = Pair(
                                coordinates.positionInParent().x,
                                coordinates.size.width.toFloat()
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onTabSelected(tab.route) }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = tab.label.uppercase(),
                        style = Entheos.typography.tabLabel,
                        color = textColor,
                    )
                }
            }
        }

        // Animated gold underline
        if (animatedWidth > 0f) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = animatedX.roundToInt() + with(density) { 16.dp.roundToPx() },
                            y = 0,
                        )
                    }
                    .align(Alignment.BottomStart)
                    .width(with(density) { animatedWidth.toDp() })
                    .height(1.dp)
                    .background(AccentGold)
            )
        }
    }
}
