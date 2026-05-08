package com.alrawi.entheos.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.R

val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

// --- Font Families ---

val CormorantGaramond = FontFamily(
    Font(
        googleFont = GoogleFont("Cormorant Garamond"),
        fontProvider = fontProvider,
        weight = FontWeight.ExtraLight
    ),
    Font(
        googleFont = GoogleFont("Cormorant Garamond"),
        fontProvider = fontProvider,
        weight = FontWeight.Light
    ),
    Font(
        googleFont = GoogleFont("Cormorant Garamond"),
        fontProvider = fontProvider,
        weight = FontWeight.Normal
    ),
    Font(
        googleFont = GoogleFont("Cormorant Garamond"),
        fontProvider = fontProvider,
        weight = FontWeight.Light,
        style = FontStyle.Italic
    ),
    Font(
        googleFont = GoogleFont("Cormorant Garamond"),
        fontProvider = fontProvider,
        weight = FontWeight.ExtraLight,
        style = FontStyle.Italic
    ),
    Font(
        googleFont = GoogleFont("Cormorant Garamond"),
        fontProvider = fontProvider,
        weight = FontWeight.Normal,
        style = FontStyle.Italic
    )
)

val Lora = FontFamily(
    Font(
        googleFont = GoogleFont("Lora"),
        fontProvider = fontProvider,
        weight = FontWeight.Light
    ),
    Font(
        googleFont = GoogleFont("Lora"),
        fontProvider = fontProvider,
        weight = FontWeight.Normal
    ),
    Font(
        googleFont = GoogleFont("Lora"),
        fontProvider = fontProvider,
        weight = FontWeight.Light,
        style = FontStyle.Italic
    ),
    Font(
        googleFont = GoogleFont("Lora"),
        fontProvider = fontProvider,
        weight = FontWeight.Normal,
        style = FontStyle.Italic
    )
)

val DMMono = FontFamily(
    Font(
        googleFont = GoogleFont("DM Mono"),
        fontProvider = fontProvider,
        weight = FontWeight.Light
    ),
    Font(
        googleFont = GoogleFont("DM Mono"),
        fontProvider = fontProvider,
        weight = FontWeight.Normal
    )
)

// --- Text Styles ---

/** Display headers — Cormorant Garamond, weight 300, large */
val DisplayLarge = TextStyle(
    fontFamily = CormorantGaramond,
    fontWeight = FontWeight.Normal,
    fontSize = 54.sp,
    lineHeight = 62.sp,
    letterSpacing = (-0.5).sp,
)

/** Headline — Cormorant Garamond, weight 400 */
val HeadlineMedium = TextStyle(
    fontFamily = CormorantGaramond,
    fontWeight = FontWeight.Normal,
    fontSize = 36.sp,
    lineHeight = 44.sp,
)

/** Body reading text — Lora italic, weight 400 */
val BodyReading = TextStyle(
    fontFamily = Lora,
    fontWeight = FontWeight.Normal,
    fontStyle = FontStyle.Normal,
    fontSize = 20.sp,
    lineHeight = 34.sp,
)

/** UI Labels — DM Mono, weight 400, uppercase, wide spacing */
val LabelUI = TextStyle(
    fontFamily = DMMono,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 18.sp,
    letterSpacing = 2.sp,
)

/** Tab labels — DM Mono, 10sp, uppercase */
val TabLabel = TextStyle(
    fontFamily = DMMono,
    fontWeight = FontWeight.Normal,
    fontSize = 10.sp,
    lineHeight = 14.sp,
    letterSpacing = 2.5.sp,
)
