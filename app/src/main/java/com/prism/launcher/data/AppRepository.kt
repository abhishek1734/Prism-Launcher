package com.prism.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads installed launchable apps from Android's PackageManager,
 * downscales icons to a consistent crisp resolution, and maps apps
 * into iOS-style App Library categories.
 */
class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val ownPackage = context.packageName

        resolveInfos
            .filter { it.activityInfo.packageName != ownPackage }
            .map { info ->
                val label = info.loadLabel(pm)?.toString().orEmpty()
                    .ifBlank { info.activityInfo.packageName }
                val drawable = try {
                    info.loadIcon(pm)
                } catch (_: Exception) {
                    null
                }
                val appInfo = info.activityInfo.applicationInfo
                AppInfo(
                    packageName = info.activityInfo.packageName,
                    activityName = info.activityInfo.name,
                    label = label,
                    icon = drawable?.toScaledImageBitmap(targetPx = 144),
                    category = mapCategory(appInfo, label)
                )
            }
            .distinctBy { "${it.packageName}/${it.activityName}" }
            .sortedBy { it.label.lowercase() }
    }

    fun launchApp(app: AppInfo) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            pm.getLaunchIntentForPackage(app.packageName)?.let { fallback ->
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
            }
        }
    }

    private fun mapCategory(appInfo: ApplicationInfo, label: String): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO -> return AppCategory.ENTERTAINMENT
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.CREATIVITY
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY,
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_MAPS,
                ApplicationInfo.CATEGORY_ACCESSIBILITY -> return AppCategory.UTILITIES
            }
        }

        val lower = label.lowercase()
        val pkg = appInfo.packageName.lowercase()
        return when {
            listOf("whatsapp", "telegram", "instagram", "twitter", "x ", "discord", "snapchat", "messenger", "facebook", "reddit", "signal")
                .any { lower.contains(it) || pkg.contains(it) } -> AppCategory.SOCIAL
            listOf("youtube", "netflix", "spotify", "music", "prime", "disney", "hotstar", "vlc", "twitch", "podcast")
                .any { lower.contains(it) || pkg.contains(it) } -> AppCategory.ENTERTAINMENT
            listOf("camera", "photo", "gallery", "snapseed", "lightroom", "canva", "studio")
                .any { lower.contains(it) || pkg.contains(it) } -> AppCategory.CREATIVITY
            listOf("mail", "gmail", "drive", "docs", "sheets", "calendar", "notes", "keep", "notion", "pay", "bank", "office", "slack", "teams")
                .any { lower.contains(it) || pkg.contains(it) } -> AppCategory.PRODUCTIVITY
            listOf("game", "play", "chess", "minecraft", "pubg", "bgmi", "cod")
                .any { lower.contains(it) || pkg.contains(it) } -> AppCategory.GAMES
            listOf("setting", "calc", "clock", "files", "chrome", "browser", "maps", "phone", "dialer", "contacts", "weather", "compass")
                .any { lower.contains(it) || pkg.contains(it) } -> AppCategory.UTILITIES
            else -> AppCategory.OTHER
        }
    }

    /**
     * Renders any Drawable (including AdaptiveIconDrawable) into a uniform,
     * pre-scaled ImageBitmap so Compose renders smoothly at 60-120fps.
     */
    private fun Drawable.toScaledImageBitmap(targetPx: Int = 144): ImageBitmap? {
        return try {
            val bitmap = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            setBounds(0, 0, targetPx, targetPx)
            draw(canvas)
            bitmap.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}
