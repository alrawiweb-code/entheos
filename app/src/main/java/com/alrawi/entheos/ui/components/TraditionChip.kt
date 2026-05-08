package com.alrawi.entheos.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alrawi.entheos.ui.theme.*

@Composable
fun TraditionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) GoldSoft else Color.Transparent,
        animationSpec = tween(CHIP_TRANSITION, easing = EntheosCurve),
        label = "chipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) AccentGold else Divider,
        animationSpec = tween(CHIP_TRANSITION, easing = EntheosCurve),
        label = "chipBorder"
    )

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        border = BorderStroke(0.3.dp, borderColor),
    ) {
        Text(
            text = label.uppercase(),
            style = Entheos.typography.tabLabel,
            color = PrimaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}
