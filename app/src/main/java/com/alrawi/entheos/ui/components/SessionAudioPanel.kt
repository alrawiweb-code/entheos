package com.alrawi.entheos.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.R
import com.alrawi.entheos.data.AmbientSound
import com.alrawi.entheos.data.ChimeConfig
import com.alrawi.entheos.data.TimerSound
import com.alrawi.entheos.ui.theme.Entheos
import com.alrawi.entheos.ui.theme.WarmMarble

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionAudioPanel(
    show: Boolean,
    onDismiss: () -> Unit,
    ambientEnabled: Boolean,
    onAmbientToggle: () -> Unit,
    selectedAmbient: AmbientSound,
    onAmbientConfigClick: () -> Unit,
    ambientVolume: Float,
    onAmbientVolumeChange: (Float) -> Unit,
    chimeConfig: ChimeConfig,
    selectedTimer: TimerSound,
    onTimerConfigClick: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                    text = "AUDIO SETTINGS",
                    style = Entheos.typography.headlineMedium,
                    color = Entheos.colors.primaryText,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Ambient Section
                AudioSettingRow(
                    title = "AMBIENT SOUND",
                    subtitle = selectedAmbient.displayName,
                    icon = selectedAmbient.icon,
                    isActive = ambientEnabled,
                    onClick = onAmbientConfigClick,
                    onToggle = onAmbientToggle
                )

                AnimatedVisibility(
                    visible = ambientEnabled,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.padding(top = 16.dp)) {
                        Text(
                            text = "AMBIENT VOLUME",
                            style = Entheos.typography.tabLabel,
                            color = Entheos.colors.secondaryText,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Slider(
                            value = ambientVolume,
                            onValueChange = onAmbientVolumeChange,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = Entheos.colors.accentGold,
                                activeTrackColor = Entheos.colors.accentGold,
                                inactiveTrackColor = Entheos.colors.secondarySurface
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = Entheos.colors.secondarySurface)
                Spacer(modifier = Modifier.height(24.dp))

                // Chime Section
                AudioSettingRow(
                    title = "INTERVAL CHIMES",
                    subtitle = "${chimeConfig.label} • ${selectedTimer.displayName}",
                    icon = selectedTimer.icon,
                    isActive = chimeConfig != ChimeConfig.OFF,
                    onClick = onTimerConfigClick,
                    onToggle = null // Chimes are toggled inside the config picker
                )
            }
        }
    }
}

@Composable
private fun AudioSettingRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit,
    onToggle: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) Entheos.colors.secondarySurface else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (isActive) Entheos.colors.goldSoft else Entheos.colors.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) Entheos.colors.primaryText else Entheos.colors.mutedText,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = Entheos.typography.tabLabel,
                color = if (isActive) Entheos.colors.accentGold else Entheos.colors.secondaryText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = Entheos.typography.bodyReading.copy(fontSize = 16.sp),
                color = Entheos.colors.primaryText
            )
        }

        if (onToggle != null) {
            Switch(
                checked = isActive,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = WarmMarble,
                    checkedTrackColor = Entheos.colors.accentGold,
                    uncheckedThumbColor = Entheos.colors.mutedText,
                    uncheckedTrackColor = Entheos.colors.secondarySurface
                )
            )
        } else {
            Icon(
                painter = painterResource(id = R.drawable.ic_tune), // Using ic_tune as a settings hint
                contentDescription = "Configure",
                tint = Entheos.colors.secondaryText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
