package com.prism.launcher.ui.home

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Responsive layout metrics derived from DESIGN_SPEC.md (393 x 852 dp reference).
 * Scales proportionally across 360-412 dp Android screens.
 */
data class HomeGridMetrics(
    val scale: Float,
    val horizontalMargin: Dp,
    val iconSize: Dp,
    val columnGap: Dp,
    val rowGap: Dp,
    val dockHorizontalMargin: Dp,
    val dockHeight: Dp,
    val dockBottomInset: Dp,
    val columns: Int = 4,
    val rowsPage0WithWidget: Int = 4,
    val rowsStandardPage: Int = 6
) {
    val appsPerPage0: Int get() = columns * rowsPage0WithWidget
    val appsPerStandardPage: Int get() = columns * rowsStandardPage

    companion object {
        const val REF_WIDTH_DP = 393f

        fun scaleFactor(screenWidthDp: Float): Float =
            (screenWidthDp / REF_WIDTH_DP).coerceIn(0.916f, 1.048f)

        fun forWidth(screenWidthDp: Float): HomeGridMetrics {
            val s = scaleFactor(screenWidthDp)
            val margin = 24f * s
            val icon = (if (screenWidthDp >= 408f) 62f else 60f * s)
            val activeWidth = screenWidthDp - margin * 2f
            val colGap = ((activeWidth - icon * 4f) / 3f).coerceAtLeast(12f)
            return HomeGridMetrics(
                scale = s,
                horizontalMargin = margin.dp,
                iconSize = icon.dp,
                columnGap = colGap.dp,
                rowGap = (24f * s).dp,
                dockHorizontalMargin = (16f * s).dp,
                dockHeight = (94f * s).dp,
                dockBottomInset = (14f * s).dp
            )
        }
    }
}
