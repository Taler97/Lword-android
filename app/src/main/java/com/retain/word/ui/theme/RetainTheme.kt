package com.retain.word.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Shared light palette. Keep the action hue independent of body text and grammar roles. */
object RetainColors {
    val Canvas = Color(0xFFF6F5EE)
    val Paper = Color(0xFFFFFEFA)
    val Wash = Color(0xFFF0F0E8)
    val Ink = Color(0xFF1D2D28)
    val Muted = Color(0xFF586760)
    val Faint = Color(0xFF79867D)
    val Line = Color(0xFFD8DDD2)
    val LineStrong = Color(0xFF899C90)
    val Action = Color(0xFF105B49)
    val OnAction = Color.White
    val Tint = Color(0xFFE1F0E6)
    val Amber = Color(0xFF9C5B16)
    val Highlight = Color(0xFFFAE7B4)
    val ReaderPicked = Color(0xFFF6E3AF)
    val Scrim = Color(0x78142620)
    val SheetShadow = Color(0x38142620)
}

/** Five grammar tones of A4. Kept together so colour is never hard-coded in a page. */
data class GrammarToneColors(val foreground: Color, val background: Color, val swatchOutline: Color?)

object RetainGrammarColors {
    val Predicate = GrammarToneColors(Color(0xFF1F5C46), Color(0xFFE4F0E8), Color(0xFF1F5C46))
    val Relative1 = GrammarToneColors(Color(0xFF225B73), Color(0xFFE6F0F4), null)
    val Relative2 = GrammarToneColors(Color(0xFF5B4677), Color(0xFFF0E9F5), null)
    val Adverbial = GrammarToneColors(Color(0xFF874D1D), Color(0xFFF7ECD9), null)
    val Trunk = GrammarToneColors(RetainColors.Ink, RetainColors.Wash, RetainColors.Ink)
    val Plain = GrammarToneColors(RetainColors.Ink, Color.Transparent, null)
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
    primary = RetainColors.Action,
    onPrimary = RetainColors.OnAction,
    primaryContainer = RetainColors.Tint,
    onPrimaryContainer = RetainColors.Action,
    secondary = RetainColors.Muted,
    onSecondary = RetainColors.Paper,
    background = RetainColors.Canvas,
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
    MaterialTheme(colorScheme = RetainColorScheme, typography = RetainTypography, content = content)
}
