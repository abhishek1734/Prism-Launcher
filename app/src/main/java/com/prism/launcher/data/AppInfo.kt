package com.prism.launcher.data

import android.graphics.Bitmap

/**
 * Represents an installed launchable application on the device.
 */
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Bitmap?,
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
