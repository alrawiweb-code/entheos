package com.alrawi.entheos.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// ── Light Palette — warm marble manuscript ──
internal val LightBackground     = Color(0xFFFDFCFB)
internal val LightSurface        = Color(0xFFFFFFFF)
internal val LightSecondarySurf  = Color(0xFFEDE9E1)
internal val LightPrimaryText    = Color(0xFF1A1916)
internal val LightSecondaryText  = Color(0xFF6B655E)
internal val LightMutedText      = Color(0xFF9E978E)
internal val LightAccentGold     = Color(0xFFC4A46A)
internal val LightGoldSoft       = Color(0xFFEAE0CC)
internal val LightDivider        = Color(0xFFE2DDD8)
internal val LightCardSurface    = Color(0xFFFAF8F5)

// ── Dark Palette — parchment by candlelight ──
internal val DarkBackground      = Color(0xFF1A1918)
internal val DarkSurface         = Color(0xFF232220)
internal val DarkSecondarySurf   = Color(0xFF2E2C29)
internal val DarkPrimaryText     = Color(0xFFF0EDE8)
internal val DarkSecondaryText   = Color(0xFFA09A92)
internal val DarkMutedText       = Color(0xFF6B665E)
internal val DarkAccentGold      = Color(0xFFD4B87A)
internal val DarkGoldSoft        = Color(0xFF3A3428)
internal val DarkDivider         = Color(0xFF3A3735)
internal val DarkCardSurface     = Color(0xFF282624)

// ── Reactive public accessors ──
// Same names as the original top-level vals. Every existing usage site
// continues to compile; the values now resolve dynamically from the
// CompositionLocal provided by EntheosTheme.

val WarmMarble: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.background

val Surface: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.surface

val SecondarySurface: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.secondarySurface

val PrimaryText: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.primaryText

val SecondaryText: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.secondaryText

val MutedText: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.mutedText

val AccentGold: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.accentGold

val GoldSoft: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.goldSoft

val Divider: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.divider

val CardSurface: Color
    @Composable @ReadOnlyComposable get() = LocalEntheosColors.current.cardSurface
