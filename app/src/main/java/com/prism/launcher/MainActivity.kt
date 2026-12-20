package com.prism.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.prism.launcher.data.AppInfo
import com.prism.launcher.data.AppRepository
import com.prism.launcher.ui.LauncherScreen
import com.prism.launcher.ui.glass.GlassTestScreen
import com.prism.launcher.ui.theme.PrismLauncherTheme

class MainActivity : ComponentActivity() {

    private lateinit var appRepository: AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appRepository = AppRepository(applicationContext)

        setContent {
            PrismLauncherTheme {
                var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
                var isLoading by remember { mutableStateOf(true) }
                // Milestone 2: show GlassSurface Lab first for side-by-side comparison
                var showGlassLab by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    apps = appRepository.loadInstalledApps()
                    isLoading = false
                }

                if (showGlassLab) {
                    GlassTestScreen(onClose = { showGlassLab = false })
                } else {
                    LauncherScreen(
                        apps = apps,
                        isLoading = isLoading,
                        onLaunchApp = { app -> appRepository.launchApp(app) }
                    )
                }
            }
        }
    }
}
