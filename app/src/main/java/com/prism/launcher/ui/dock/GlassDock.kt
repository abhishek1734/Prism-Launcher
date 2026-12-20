package com.prism.launcher.ui.dock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prism.launcher.data.AppInfo
import com.prism.launcher.ui.components.AppIconItem
import com.prism.launcher.ui.glass.GlassRadii
import com.prism.launcher.ui.glass.GlassStyle
import com.prism.launcher.ui.glass.GlassSurface
import com.prism.launcher.ui.glass.SmoothRoundedCornerShape

/**
 * Floating Liquid Glass Dock matching DESIGN_SPEC.md:
 *   - 361 dp width (16 dp horizontal margin on 393 dp screen)
 *   - 94 dp height with concentric continuous squircle corners (36 dp radius)
 */
@Composable
fun GlassDock(
    apps: List<AppInfo>,
    iconSize: Dp = 60.dp,
    dockHeight: Dp = 94.dp,
    isJiggling: Boolean = false,
    glassStyle: GlassStyle = GlassStyle.Light,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressIcon: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(dockHeight),
        shape = SmoothRoundedCornerShape(GlassRadii.Dock),
        style = glassStyle
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(dockHeight)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            apps.forEach { app ->
                AppIconItem(
                    app = app,
                    onClick = { onLaunchApp(app) },
                    showLabel = false,
                    iconSize = iconSize,
                    isJiggling = isJiggling,
                    onLongClick = onLongPressIcon,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
