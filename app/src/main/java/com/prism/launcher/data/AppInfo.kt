package com.prism.launcher.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

/**
 * Represents an installed launchable application on the device.
 * Marked @Immutable so Jetpack Compose skips unnecessary recompositions
 * during pager swipes and animations.
 */
@Immutable
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val category: AppCategory
)

/**
 * iOS-inspired App Library categories.
 */
enum class AppCategory(val title: String) {
    SUGGESTIONS("Suggestions"),
    SOCIAL("Social"),
    PRODUCTIVITY("Productivity & Finance"),
    ENTERTAINMENT("Entertainment"),
    CREATIVITY("Creativity & Media"),
    GAMES("Games"),
    UTILITIES("Utilities"),
    OTHER("Other")
}
