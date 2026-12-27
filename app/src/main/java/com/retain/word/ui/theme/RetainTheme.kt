package com.retain.word.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Semantic colour tokens transcribed from the four 2026-12-27 layout drafts. */
object RetainColors {
    val Paper = Color(0xFFFFFFFF)
    val Wash = Color(0xFFF5F5F1)
    val Canvas = Color(0xFFE8E8E3)
    val Ink = Color(0xFF191917)
    val Muted = Color(0xFF62625A)
    val Faint = Color(0xFF8D8D83)
    val Line = Color(0xFFC8C8BC)
    val LineStrong = Color(0xFF74746A)

    /** The draft's hover colours are reused as pressed colours; no new hue is introduced. */
    val PressedSoft = Color(0xFFECECE4)
    val PressedInk = Color(0xFF2C2C28)
    val ReaderPicked = Color(0xFFE8E8DF)
    val Scrim = Color(0x7A191916)
    val SheetShadow = Color(0x40191916)
}

/** Five grammar tones of A4. Kept together so colour is never hard-coded in a page. */
data class GrammarToneColors(val foreground: Color, val background: Color, val swatchOutline: Color?)

object RetainGrammarColors {
    val Predicate = GrammarToneColors(Color(0xFF1F5C46), Color(0xFFE4F0E8), Color(0xFF1F5C46))
    val Relative1 = GrammarToneColors(Color(0xFF225B73), Color(0xFFE6F0F4), null)
    val Relative2 = GrammarToneColors(Color(0xFF5B4677), Color(0xFFF0E9F5), null)
    val Adverbial = GrammarToneColors(Color(0xFF874D1D), Color(0xFFF7ECD9), null)
    val Trunk = GrammarToneColors(Color(0xFF191917), Color(0xFFEFEEE6), Color(0xFF191917))
    val Plain = GrammarToneColors(Color(0xFF191917), Color.Transparent, null)
}

val RetainSans: FontFamily = FontFamily.SansSerif
val RetainSerif: FontFamily = FontFamily.Serif

/** CSS-style type helper: size in sp, line-height in sp, numeric weight, tracking in em. */
fun retainTextStyle(
    size: Float,
    lineHeight: Float,
    weight: Int = 400,
    letterSpacingEm: Float = 0f,
    fontFamily: FontFamily = RetainSans,
): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontWeight = FontWeight(weight),
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacingEm.em,
)

val RetainTypography = Typography(
    bodyLarge = retainTextStyle(16f, 24f),
    bodyMedium = retainTextStyle(14f, 21f),
    bodySmall = retainTextStyle(12f, 18f),
    labelLarge = retainTextStyle(14f, 20f, weight = 650),
    labelMedium = retainTextStyle(12f, 16f, weight = 650),
    titleLarge = retainTextStyle(22f, 28f, weight = 650, letterSpacingEm = -0.025f),
)

private val RetainColorScheme = lightColorScheme(
    primary = RetainColors.Ink,
    onPrimary = RetainColors.Paper,
    primaryContainer = RetainColors.Wash,
    onPrimaryContainer = RetainColors.Ink,
    secondary = RetainColors.Muted,
    onSecondary = RetainColors.Paper,
    background = RetainColors.Paper,
    onBackground = RetainColors.Ink,
    surface = RetainColors.Paper,
    onSurface = RetainColors.Ink,
    surfaceVariant = RetainColors.Wash,
    onSurfaceVariant = RetainColors.Muted,
    outline = RetainColors.LineStrong,
    outlineVariant = RetainColors.Line,
)

/** The first release is fixed to a light palette, matching the reviewed layouts. */
@Composable
fun RetainTheme(content: @Composable () -> Unit) {
    @Suppress("UNUSED_VARIABLE")
    val darkRequested = isSystemInDarkTheme()
    MaterialTheme(colorScheme = RetainColorScheme, typography = RetainTypography, content = content)
}
