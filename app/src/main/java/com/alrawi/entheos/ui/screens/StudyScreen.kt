package com.alrawi.entheos.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.studyCards
import com.alrawi.entheos.ui.components.StudyCardContent
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StudyScreen(
    onTraditionSelected: (String) -> Unit = {}
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Study", "Contrast")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 32.dp),
    ) {
        // ── Tabs ──
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = WarmMarble,
            contentColor = PrimaryText,
            indicator = { tabPositions ->
                if (selectedTabIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = AccentGold
                    )
                }
            },
            divider = {
                Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(MutedText.copy(alpha = 0.2f)))
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (index == 0) Icons.Default.MenuBook else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = title,
                                style = Entheos.typography.tabLabel,
                                color = if (selectedTabIndex == index) PrimaryText else MutedText
                            )
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Crossfade(
            targetState = selectedTabIndex,
            animationSpec = tween(CROSSFADE_DURATION, easing = EntheosCurve),
            label = "StudyContrastCrossfade"
        ) { tabIndex ->
            if (tabIndex == 0) {
                StudyContent(onTraditionSelected)
            } else {
                ContrastScreen()
            }
        }
    }
}

@Composable
private fun StudyContent(onTraditionSelected: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        // ── Header ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            Text(
                text = "STUDY",
                style = Entheos.typography.labelUI,
                color = MutedText,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Traditions",
                style = Entheos.typography.displayLarge,
                color = PrimaryText,
            )
        }

        Spacer(Modifier.height(12.dp))

        // ── 2-Column Grid ──
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f),
        ) {
            itemsIndexed(studyCards) { index, card ->
                // Staggered fade-in + slide-up on first appearance
                val animatedAlpha = remember { Animatable(0f) }
                val animatedOffsetY = remember { Animatable(30f) }

                LaunchedEffect(Unit) {
                    val staggerDelay = index * STAGGER_DELAY
                    delay(staggerDelay)
                    coroutineScope {
                        launch {
                            animatedAlpha.animateTo(
                                1f,
                                tween(350, easing = EntheosCurve)
                            )
                        }
                        launch {
                            animatedOffsetY.animateTo(
                                0f,
                                tween(400, easing = EntheosCurve)
                            )
                        }
                    }
                }

                StudyCardContent(
                    card = card,
                    isCenterCard = true, // All grid cards are interactive
                    modifier = Modifier.graphicsLayer {
                        alpha = animatedAlpha.value
                        translationY = animatedOffsetY.value * density
                    },
                    onClick = {
                        if (!card.isComingSoon) {
                            onTraditionSelected(card.id)
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Disclaimer ──
        Text(
            text = "These overviews are introductory and do not replace the guidance of a qualified teacher within each tradition.",
            style = Entheos.typography.headlineMedium.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Light,
                fontStyle = FontStyle.Italic,
                lineHeight = 16.sp,
            ),
            color = MutedText,
            modifier = Modifier.padding(horizontal = 40.dp),
        )

        Spacer(Modifier.height(24.dp))
    }
}
