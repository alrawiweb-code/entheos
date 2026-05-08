package com.alrawi.entheos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class EntheosColors(
    val background: Color = WarmMarble,
    val surface: Color = Surface,
    val secondarySurface: Color = SecondarySurface,
    val primaryText: Color = PrimaryText,
    val secondaryText: Color = SecondaryText,
    val mutedText: Color = MutedText,
    val accentGold: Color = AccentGold,
    val goldSoft: Color = GoldSoft,
    val divider: Color = Divider,
)

@Immutable
data class EntheosTypography(
    val displayLarge: androidx.compose.ui.text.TextStyle = DisplayLarge,
    val headlineMedium: androidx.compose.ui.text.TextStyle = HeadlineMedium,
    val bodyReading: androidx.compose.ui.text.TextStyle = BodyReading,
    val labelUI: androidx.compose.ui.text.TextStyle = LabelUI,
    val tabLabel: androidx.compose.ui.text.TextStyle = TabLabel,
)

val LocalEntheosColors = staticCompositionLocalOf { EntheosColors() }
val LocalEntheosTypography = staticCompositionLocalOf { EntheosTypography() }

private val EntheosMaterialColors = lightColorScheme(
    primary = AccentGold,
    onPrimary = PrimaryText,
    background = WarmMarble,
    onBackground = PrimaryText,
    surface = Surface,
    onSurface = PrimaryText,
    surfaceVariant = SecondarySurface,
    onSurfaceVariant = SecondaryText,
    outline = Divider,
    outlineVariant = MutedText,
)

@Composable
fun EntheosTheme(content: @Composable () -> Unit) {
    val entheosColors = EntheosColors()
    val entheosTypography = EntheosTypography()

    CompositionLocalProvider(
        LocalEntheosColors provides entheosColors,
        LocalEntheosTypography provides entheosTypography,
    ) {
        MaterialTheme(
            colorScheme = EntheosMaterialColors,
            content = content,
        )
    }
}

/** Convenience accessor */
object Entheos {
    val colors: EntheosColors
        @Composable get() = LocalEntheosColors.current
    val typography: EntheosTypography
        @Composable get() = LocalEntheosTypography.current
}
