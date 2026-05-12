package com.alrawi.entheos.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import com.alrawi.entheos.data.AmbientSound
import com.alrawi.entheos.data.ChimeConfig
import com.alrawi.entheos.data.TimerSound
import com.alrawi.entheos.ui.theme.Entheos
import com.alrawi.entheos.ui.theme.PICKER_ITEM_STAGGER
import com.alrawi.entheos.ui.theme.PICKER_PREVIEW_FADE
import com.alrawi.entheos.ui.theme.PICKER_SELECT_TRANSITION
import com.alrawi.entheos.ui.theme.WarmMarble
import kotlinx.coroutines.delay
import androidx.compose.foundation.basicMarquee
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.ExperimentalFoundationApi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundPickerSheet(
    show: Boolean,
    onDismiss: () -> Unit,
    title: String,
    ambientSounds: List<AmbientSound>? = null,
    timerSounds: List<TimerSound>? = null,
    selectedAmbient: AmbientSound? = null,
    selectedTimer: TimerSound? = null,
    onAmbientSelected: (AmbientSound) -> Unit = {},
    onTimerSelected: (TimerSound) -> Unit = {},
    onPreviewAmbient: (AmbientSound) -> Unit = {},
    onPreviewTimer: (TimerSound) -> Unit = {},
    onStopPreview: () -> Unit = {},
    isPreviewPlaying: Boolean = false,
    chimeConfig: ChimeConfig? = null,
    onChimeConfigSelected: (ChimeConfig) -> Unit = {},
    chimeVolume: Float = 0.8f,
    onChimeVolumeChanged: (Float) -> Unit = {},
    ambientVolume: Float = 0.5f,
    onAmbientVolumeChanged: (Float) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    // Clean up preview when sheet dismisses
    LaunchedEffect(show) {
        if (!show) {
            onStopPreview()
        }
    }

    if (show) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = WarmMarble,
            dragHandle = { BottomSheetDefaults.DragHandle(color = Entheos.colors.mutedText) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = title,
                    style = Entheos.typography.headlineMedium,
                    color = Entheos.colors.primaryText,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (timerSounds != null && chimeConfig != null) {
                    ChimeConfigSection(
                        selectedConfig = chimeConfig,
                        onConfigSelected = onChimeConfigSelected,
                        volume = chimeVolume,
                        onVolumeChanged = onChimeVolumeChanged
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }

                if (ambientSounds != null) {
                    Text(
                        text = "AMBIENT VOLUME",
                        style = Entheos.typography.tabLabel,
                        color = Entheos.colors.secondaryText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Slider(
                        value = ambientVolume,
                        onValueChange = onAmbientVolumeChanged,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Entheos.colors.accentGold,
                            activeTrackColor = Entheos.colors.accentGold,
                            inactiveTrackColor = Entheos.colors.secondarySurface
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (ambientSounds != null) {
                        itemsIndexed(ambientSounds) { index, sound ->
                            var isVisible by remember { mutableStateOf(index > 8) }
                            LaunchedEffect(Unit) {
                                if (!isVisible) {
                                    delay(index * PICKER_ITEM_STAGGER)
                                    isVisible = true
                                }
                            }
                            
                            AnimatedVisibility(
                                visible = isVisible,
                                enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 2 }
                            ) {
                                 SoundRow(
                                    icon = sound.icon,
                                    name = sound.displayName,
                                    isSelected = sound == selectedAmbient,
                                    onSelect = { onAmbientSelected(sound) },
                                    onPreview = {
                                        if (isPreviewPlaying && sound == selectedAmbient) {
                                            onStopPreview()
                                        } else {
                                            onPreviewAmbient(sound)
                                        }
                                    }
                                )
                            }
                        }
                    } else if (timerSounds != null) {
                        itemsIndexed(timerSounds) { index, sound ->
                            var isVisible by remember { mutableStateOf(index > 8) }
                            LaunchedEffect(Unit) {
                                if (!isVisible) {
                                    delay(index * PICKER_ITEM_STAGGER)
                                    isVisible = true
                                }
                            }
                            
                            AnimatedVisibility(
                                visible = isVisible,
                                enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 2 }
                            ) {
                                 SoundRow(
                                    icon = sound.icon,
                                    name = sound.displayName,
                                    isSelected = sound == selectedTimer,
                                    onSelect = { onTimerSelected(sound) },
                                    onPreview = {
                                        if (isPreviewPlaying && sound == selectedTimer) {
                                            onStopPreview()
                                        } else {
                                            onPreviewTimer(sound)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Preview Controls
                AnimatedVisibility(
                    visible = isPreviewPlaying,
                    enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                    exit = fadeOut(tween(300)) + shrinkVertically(tween(300))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .background(Entheos.colors.surface, RoundedCornerShape(12.dp))
                            .clickable(onClick = onStopPreview)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "■ Stop Preview",
                            style = Entheos.typography.labelUI,
                            color = Entheos.colors.accentGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChimeConfigSection(
    selectedConfig: ChimeConfig,
    onConfigSelected: (ChimeConfig) -> Unit,
    volume: Float,
    onVolumeChanged: (Float) -> Unit
) {
    Column {
        Text(
            text = "BELL INTERVAL",
            style = Entheos.typography.tabLabel,
            color = Entheos.colors.secondaryText,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChimeConfig.entries.forEach { config ->
                val isSelected = config == selectedConfig
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) Entheos.colors.goldSoft else Entheos.colors.secondarySurface,
                    label = "chipBg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) Entheos.colors.primaryText else Entheos.colors.secondaryText,
                    label = "chipText"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .clickable { onConfigSelected(config) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = config.label.uppercase(),
                        style = Entheos.typography.labelUI,
                        color = textColor
                    )
                }
            }
        }

        Text(
            text = "BELL VOLUME",
            style = Entheos.typography.tabLabel,
            color = Entheos.colors.secondaryText,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Slider(
            value = volume,
            onValueChange = onVolumeChanged,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = Entheos.colors.accentGold,
                activeTrackColor = Entheos.colors.accentGold,
                inactiveTrackColor = Entheos.colors.secondarySurface
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SoundRow(
    name: String,
    icon: ImageVector,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) Entheos.colors.goldSoft else Entheos.colors.secondarySurface.copy(alpha = 0.5f),
        animationSpec = tween(PICKER_SELECT_TRANSITION),
        label = "soundRowBg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable { onPreview() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Entheos.colors.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = Entheos.colors.primaryText,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = name,
            style = Entheos.typography.bodyReading,
            color = Entheos.colors.primaryText,
            maxLines = 1,
            modifier = Modifier
                .weight(1f)
                .basicMarquee()
        )

        // Select Button
        Button(
            onClick = onSelect,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSelected) Entheos.colors.accentGold else Entheos.colors.surface,
                contentColor = if (isSelected) Entheos.colors.surface else Entheos.colors.primaryText
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier.height(36.dp)
        ) {
            Text(
                text = if (isSelected) "SELECTED" else "SELECT",
                style = Entheos.typography.labelUI.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
