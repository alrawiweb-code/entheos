package com.alrawi.entheos.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.ui.theme.*

/**
 * Borderless text field with only a bottom line.
 * On focus: bottom line warms slightly (not gold — just less faded).
 */
@Composable
fun EntheosTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) SecondaryText else MutedText,
        animationSpec = tween(JOURNAL_FOCUS_WARM, easing = EntheosCurve),
        label = "borderColor"
    )

    Column(modifier = modifier) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            textStyle = Entheos.typography.headlineMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Light,
                fontStyle = FontStyle.Italic,
                color = PrimaryText,
            ),
            cursorBrush = SolidColor(AccentGold),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = Entheos.typography.headlineMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Light,
                                fontStyle = FontStyle.Italic,
                                color = MutedText,
                            ),
                        )
                    }
                    innerTextField()
                }
            },
        )

        Spacer(Modifier.height(8.dp))

        // Bottom border line only
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.3.dp)
                .background(borderColor)
        )
    }
}
