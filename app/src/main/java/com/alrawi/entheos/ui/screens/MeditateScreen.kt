package com.alrawi.entheos.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.Practice
import com.alrawi.entheos.data.traditions
import com.alrawi.entheos.ui.components.GoldDivider
import com.alrawi.entheos.ui.components.VerticalTactileStrip
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun MeditateScreen(
    onPracticeSelected: (traditionName: String, practiceId: String, duration: Int) -> Unit,
) {
    var selectedTraditionIndex by remember { mutableIntStateOf(0) }
    val selectedTradition = traditions[selectedTraditionIndex]

    // Track tradition change for stagger animation
    var animationKey by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp), // Top padding for the whole screen
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Section: Vertical Tactile Strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.30f)
        ) {
            VerticalTactileStrip(
                items = traditions,
                initialIndex = selectedTraditionIndex,
                itemTitle = { it.name },
                itemSubtitle = { it.description },
                onItemSelected = { index ->
                    if (index != selectedTraditionIndex) {
                        selectedTraditionIndex = index
                        animationKey++
                    }
                }
            )
        }

        Spacer(Modifier.height(16.dp))
        
        GoldDivider(modifier = Modifier.padding(horizontal = 32.dp))
        
        Spacer(Modifier.height(16.dp))

        // Bottom Section: Tradition Content & Practices
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.70f)
                .padding(horizontal = 32.dp)
        ) {
            // Tradition header
            Text(
                text = "CHOOSE A PRACTICE",
                style = Entheos.typography.labelUI.copy(
                    fontSize = 16.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = AccentGold,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = selectedTradition.guideText,
                style = Entheos.typography.headlineMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 22.sp
                ),
                color = SecondaryText,
            )

            Spacer(Modifier.height(24.dp))

            // Practice list with staggered fade
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                itemsIndexed(
                    items = selectedTradition.practices,
                    key = { _, p -> "${selectedTradition.id}_${p.id}" },
                ) { index, practice ->
                    StaggeredPracticeRow(
                        practice = practice,
                        traditionName = selectedTradition.name,
                        index = index,
                        animationKey = animationKey,
                        onPracticeSelected = onPracticeSelected,
                    )

                    if (index < selectedTradition.practices.lastIndex) {
                        GoldDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun StaggeredPracticeRow(
    practice: Practice,
    traditionName: String,
    index: Int,
    animationKey: Int,
    onPracticeSelected: (String, String, Int) -> Unit,
) {
    var visible by remember(animationKey) { mutableStateOf(false) }

    LaunchedEffect(animationKey) {
        visible = false
        delay(index * STAGGER_DELAY)
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(LIST_FADE_IN, easing = EntheosCurve),
        label = "rowAlpha_$index"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(150, easing = EntheosCurve),
        label = "rowScale_$index"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .alpha(alpha * if (isPressed) 0.8f else 1f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                // Navigate to SessionScreen with the first available duration as default
                val defaultDuration = practice.durations.firstOrNull() ?: 10
                onPracticeSelected(traditionName, practice.id, defaultDuration)
            }
            .padding(vertical = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = practice.name,
                style = Entheos.typography.headlineMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                ),
                color = PrimaryText,
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Begin Session",
                tint = AccentGold,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = practice.description,
            style = Entheos.typography.headlineMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                fontStyle = FontStyle.Italic,
            ),
            color = SecondaryText,
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "BEGIN SESSION",
            style = Entheos.typography.tabLabel,
            color = AccentGold,
        )
    }
}
