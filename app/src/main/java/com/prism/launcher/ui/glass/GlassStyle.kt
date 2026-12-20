package com.prism.launcher.ui.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Visual variants for [GlassSurface], matching DESIGN_SPEC.md section 2.6.
 */
@Immutable
data class GlassStyle(
    val name: String,
    val blurRadius: Dp,
    val saturation: Float,
    val tintColor: Color,
    val tintTopBoost: Float,
    val rimWidth: Dp,
    val rimTopLeftAlpha: Float,
    val rimMidAlpha: Float,
    val rimBottomRightAlpha: Float,
    val innerHighlightAlpha: Float,
    val refractionPx: Float,
    val chromaticAberration: Float,
    val shadowAlpha: Float,
    val shadowOffsetY: Dp,
    val pressScale: Float = 0.96f
) {
    companion object {
        val Light = GlassStyle(
            name = "Light",
            blurRadius = 24.dp,
            saturation = 1.65f,
            tintColor = Color(0x36FFFFFF),
            tintTopBoost = 0.14f,
            rimWidth = 1.2.dp,
            rimTopLeftAlpha = 0.78f,
            rimMidAlpha = 0.14f,
            rimBottomRightAlpha = 0.56f,
            innerHighlightAlpha = 0.28f,
            refractionPx = 14f,
            chromaticAberration = 0.012f,
            shadowAlpha = 0.16f,
            shadowOffsetY = 8.dp
        )

        val Dark = GlassStyle(
            name = "Dark",
            blurRadius = 26.dp,
            saturation = 1.55f,
            tintColor = Color(0x6E12141A),
            tintTopBoost = 0.08f,
            rimWidth = 1.0.dp,
            rimTopLeftAlpha = 0.54f,
            rimMidAlpha = 0.10f,
            rimBottomRightAlpha = 0.38f,
            innerHighlightAlpha = 0.18f,
            refractionPx = 12f,
            chromaticAberration = 0.009f,
            shadowAlpha = 0.28f,
            shadowOffsetY = 8.dp
        )

        fun Tinted(accent: Color = Color(0xFF0A84FF)) = GlassStyle(
            name = "Tinted",
            blurRadius = 18.dp,
            saturation = 1.75f,
            tintColor = accent.copy(alpha = 0.22f),
            tintTopBoost = 0.12f,
            rimWidth = 1.25.dp,
            rimTopLeftAlpha = 0.82f,
            rimMidAlpha = 0.12f,
            rimBottomRightAlpha = 0.64f,
            innerHighlightAlpha = 0.34f,
            refractionPx = 16f,
            chromaticAberration = 0.015f,
            shadowAlpha = 0.14f,
            shadowOffsetY = 6.dp
        )

        val Clear = GlassStyle(
            name = "Clear",
            blurRadius = 16.dp,
            saturation = 1.80f,
            tintColor = Color(0x18FFFFFF),
            tintTopBoost = 0.10f,
            rimWidth = 1.2.dp,
            rimTopLeftAlpha = 0.85f,
            rimMidAlpha = 0.10f,
            rimBottomRightAlpha = 0.60f,
            innerHighlightAlpha = 0.32f,
            refractionPx = 18f,
            chromaticAberration = 0.016f,
            shadowAlpha = 0.12f,
            shadowOffsetY = 6.dp
        )
    }
}
