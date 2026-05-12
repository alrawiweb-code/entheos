package com.alrawi.entheos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class EntheosColors(
    val background: Color,
    val surface: Color,
    val secondarySurface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val accentGold: Color,
    val goldSoft: Color,
    val divider: Color,
    val cardSurface: Color,
)

@Immutable
data class EntheosTypography(
    val displayLarge: androidx.compose.ui.text.TextStyle = DisplayLarge,
    val headlineMedium: androidx.compose.ui.text.TextStyle = HeadlineMedium,
    val bodyReading: androidx.compose.ui.text.TextStyle = BodyReading,
    val labelUI: androidx.compose.ui.text.TextStyle = LabelUI,
    val tabLabel: androidx.compose.ui.text.TextStyle = TabLabel,
)

val LightEntheosColors = EntheosColors(
    background = LightBackground,
    surface = LightSurface,
    secondarySurface = LightSecondarySurf,
    primaryText = LightPrimaryText,
    secondaryText = LightSecondaryText,
    mutedText = LightMutedText,
    accentGold = LightAccentGold,
    goldSoft = LightGoldSoft,
    divider = LightDivider,
    cardSurface = LightCardSurface,
)

val DarkEntheosColors = EntheosColors(
    background = DarkBackground,
    surface = DarkSurface,
    secondarySurface = DarkSecondarySurf,
    primaryText = DarkPrimaryText,
    secondaryText = DarkSecondaryText,
    mutedText = DarkMutedText,
    accentGold = DarkAccentGold,
    goldSoft = DarkGoldSoft,
    divider = DarkDivider,
    cardSurface = DarkCardSurface,
)

val LocalEntheosColors = staticCompositionLocalOf { LightEntheosColors }
val LocalEntheosTypography = staticCompositionLocalOf { EntheosTypography() }

private val LightMaterialColors = lightColorScheme(
    primary = LightAccentGold,
    onPrimary = LightPrimaryText,
    background = LightBackground,
    onBackground = LightPrimaryText,
    surface = LightSurface,
    onSurface = LightPrimaryText,
    surfaceVariant = LightSecondarySurf,
    onSurfaceVariant = LightSecondaryText,
    outline = LightDivider,
    outlineVariant = LightMutedText,
)

private val DarkMaterialColors = darkColorScheme(
    primary = DarkAccentGold,
    onPrimary = DarkPrimaryText,
    background = DarkBackground,
    onBackground = DarkPrimaryText,
    surface = DarkSurface,
    onSurface = DarkPrimaryText,
    surfaceVariant = DarkSecondarySurf,
    onSurfaceVariant = DarkSecondaryText,
    outline = DarkDivider,
    outlineVariant = DarkMutedText,
)

@Composable
fun EntheosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val entheosColors = if (darkTheme) DarkEntheosColors else LightEntheosColors
    val materialColors = if (darkTheme) DarkMaterialColors else LightMaterialColors
    val entheosTypography = EntheosTypography()

    CompositionLocalProvider(
        LocalEntheosColors provides entheosColors,
        LocalEntheosTypography provides entheosTypography,
    ) {
        MaterialTheme(
            colorScheme = materialColors,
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
