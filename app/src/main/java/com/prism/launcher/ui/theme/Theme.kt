package com.prism.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object GlassColors {
    val SurfaceLight = Color(0x38FFFFFF)
    val SurfaceMedium = Color(0x52FFFFFF)
    val SurfaceDark = Color(0x4512141A)
    val BorderHighlight = Color(0x70FFFFFF)
    val BorderSubtle = Color(0x2EFFFFFF)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xCCFFFFFF)
    val AccentBlue = Color(0xFF0A84FF)
    val AccentIndigo = Color(0xFF5E5CE6)
    val Scrim = Color(0x55000000)
}

/**
 * Spacing and corner-radius tokens mirroring modern iOS Liquid Glass proportions.
 */
object GlassTokens {
    val WidgetCornerRadius = 30.dp
    val DockCornerRadius = 34.dp
    val FolderCornerRadius = 28.dp
    val SearchCornerRadius = 24.dp
    val IconCornerFactor = 0.24f
    val GridHorizontalPadding = 18.dp
    val GridRowSpacing = 18.dp
}

/**
 * License-safe, SF Pro-inspired typography scale with tight display tracking.
 * To use a custom local font file (e.g. Inter.ttf), place it in app/src/main/res/font/
 * and replace FontFamily.SansSerif below.
 */
private val DisplayFont = FontFamily.SansSerif

val PrismTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Light,
        fontSize = 46.sp,
        lineHeight = 52.sp,
        letterSpacing = (-1.6).sp,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.1).sp
    ),
    labelMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.sp
    )
)

private val PrismColorScheme = darkColorScheme(
    primary = GlassColors.AccentBlue,
    secondary = GlassColors.AccentIndigo,
    background = Color.Transparent,
    surface = GlassColors.SurfaceDark,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun PrismLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PrismColorScheme,
        typography = PrismTypography,
        content = content
    )
}
