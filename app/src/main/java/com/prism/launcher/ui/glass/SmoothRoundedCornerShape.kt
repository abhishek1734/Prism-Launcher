package com.prism.launcher.ui.glass

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Continuous rounded corner shape (squircle / superellipse approximation)
 * using cubic Bezier curves to eliminate curvature discontinuities
 * at straight-to-curve junctions.
 *
 * Use [androidx.compose.foundation.shape.CircleShape] for true circles.
 */
class SmoothRoundedCornerShape(
    private val cornerRadius: Dp,
    private val smoothing: Float = 0.6f
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val maxR = min(w, h) / 2f
        val r = with(density) { cornerRadius.toPx() }.coerceIn(0f, maxR)

        // Smoothing extends the curve entry along the straight edge (clamped to half-side)
        val s = (r * (1f + smoothing.coerceIn(0f, 1f))).coerceAtMost(maxR)
        val c = r * 0.55228475f // standard circular Bezier handle ratio
        val handle = c * (1f - smoothing * 0.35f)

        val path = Path().apply {
            // Top-left -> Top-right
            moveTo(s, 0f)
            lineTo(w - s, 0f)
            cubicTo(
                w - handle, 0f,
                w, handle,
                w, s
            )
            // Right edge -> Bottom-right
            lineTo(w, h - s)
            cubicTo(
                w, h - handle,
                w - handle, h,
                w - s, h
            )
            // Bottom edge -> Bottom-left
            lineTo(s, h)
            cubicTo(
                handle, h,
                0f, h - handle,
                0f, h - s
            )
            // Left edge -> Top-left
            lineTo(0f, s)
            cubicTo(
                0f, handle,
                handle, 0f,
                s, 0f
            )
            close()
        }
        return Outline.Generic(path)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SmoothRoundedCornerShape) return false
        return cornerRadius == other.cornerRadius && smoothing == other.smoothing
    }

    override fun hashCode(): Int {
        return 31 * cornerRadius.hashCode() + smoothing.hashCode()
    }
}

/**
 * Convenience helper for creating a [SmoothRoundedCornerShape] proportional to size.
 */
fun smoothCorner(radius: Dp, smoothing: Float = 0.6f): SmoothRoundedCornerShape =
    SmoothRoundedCornerShape(cornerRadius = radius, smoothing = smoothing)

/**
 * Reference-measured continuous corner defaults from DESIGN_SPEC.md.
 */
object GlassRadii {
    val Widget = 30.dp
    val MediaCard = 32.dp
    val ConnectivityCluster = 34.dp
    val Dock = 36.dp
    val Folder = 28.dp
    val SearchBar = 28.dp
    val IconSquircle = 15.dp
    val Artwork = 16.dp
}
