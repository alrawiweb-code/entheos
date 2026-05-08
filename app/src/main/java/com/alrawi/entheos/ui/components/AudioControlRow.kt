package com.alrawi.entheos.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alrawi.entheos.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.RecordVoiceOver
import com.alrawi.entheos.data.AmbientSound
import com.alrawi.entheos.data.ChimeConfig
import com.alrawi.entheos.data.TimerSound
import com.alrawi.entheos.ui.theme.AUDIO_TOGGLE_DURATION
import com.alrawi.entheos.ui.theme.Entheos

@Composable
fun AudioControlRow(
    ambientEnabled: Boolean,
    onAmbientToggle: () -> Unit,
    selectedAmbient: AmbientSound,
    onAmbientConfigClick: () -> Unit,
    chimeConfig: ChimeConfig,
    onChimeToggle: () -> Unit,
    selectedTimer: TimerSound,
    onTimerConfigClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            AudioControlColumn(
                heading = "Ambient",
                icon = selectedAmbient.icon,
                label = if (ambientEnabled) selectedAmbient.displayName else "Off",
                isActive = ambientEnabled,
                onToggle = onAmbientToggle,
                onConfigClick = onAmbientConfigClick,
                modifier = Modifier.weight(1f)
            )
            
            Spacer(modifier = Modifier.width(16.dp))

            // Timer / Chime Control
            AudioControlColumn(
                heading = "Bells",
                icon = selectedTimer.icon,
                label = if (chimeConfig != ChimeConfig.OFF) selectedTimer.displayName else "Off",
                isActive = chimeConfig != ChimeConfig.OFF,
                onToggle = onChimeToggle,
                onConfigClick = onTimerConfigClick,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.weight(0.5f))
            
            // Guided Voice (Placeholder)
            AudioControlColumn(
                heading = "Guided Voice",
                icon = Icons.Rounded.RecordVoiceOver,
                label = "Coming Soon",
                isActive = false,
                onToggle = { },
                onConfigClick = { },
                modifier = Modifier.weight(1f),
                enabled = false
            )
            
            Spacer(modifier = Modifier.weight(0.5f))
        }

    }
}

@Composable
private fun AudioControlColumn(
    heading: String,
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onToggle: () -> Unit,
    onConfigClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = heading.uppercase(),
                style = Entheos.typography.labelUI,
                color = if (isActive || !enabled) Entheos.colors.primaryText else Entheos.colors.mutedText
            )
            Switch(
                checked = isActive,
                onCheckedChange = { if (enabled) onToggle() },
                enabled = enabled,
                modifier = Modifier.scale(0.8f),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Entheos.colors.surface,
                    checkedTrackColor = Entheos.colors.accentGold
                )
            )
        }

        AudioSelectorPill(
            icon = icon,
            label = label,
            isActive = isActive,
            enabled = enabled,
            onClick = { if (enabled && isActive) onConfigClick() }
        )
    }
}

@Composable
private fun AudioSelectorPill(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive && enabled) Entheos.colors.accentGold.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = tween(300),
        label = "pillBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive && enabled) Entheos.colors.accentGold.copy(alpha = 0.5f) else Entheos.colors.divider,
        animationSpec = tween(300),
        label = "pillBorder"
    )
    val alpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.5f,
        animationSpec = tween(300),
        label = "pillAlpha"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isActive && enabled) Entheos.colors.primaryText else Entheos.colors.mutedText,
        animationSpec = tween(300),
        label = "pillContent"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .alpha(alpha)
            .clickable(enabled = isActive && enabled) { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Text(
            text = label,
            style = Entheos.typography.labelUI,
            color = contentColor,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Options",
            tint = contentColor.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
    }
}
