package com.prism.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prism.launcher.data.AppCategory
import com.prism.launcher.data.AppInfo
import com.prism.launcher.ui.components.AppIconItem
import com.prism.launcher.ui.dock.GlassDock
import com.prism.launcher.ui.glass.GlassRadii
import com.prism.launcher.ui.glass.GlassStyle
import com.prism.launcher.ui.glass.GlassSurface
import com.prism.launcher.ui.glass.SmoothRoundedCornerShape
import com.prism.launcher.ui.home.HomeGridMetrics
import com.prism.launcher.ui.theme.GlassColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DOCK_SIZE = 4

@Composable
fun LauncherScreen(
    apps: List<AppInfo>,
    isLoading: Boolean,
    blurredWallpaper: ImageBitmap? = null,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenGlassLab: (() -> Unit)? = null
) {
    val configuration = LocalConfiguration.current
    val metrics = remember(configuration.screenWidthDp) {
        HomeGridMetrics.forWidth(configuration.screenWidthDp.toFloat())
    }

    val scope = rememberCoroutineScope()
    var isSearchOpen by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }

    val dockApps = remember(apps) {
        if (apps.isEmpty()) emptyList()
        else {
            val preferred = listOf("phone", "dialer", "messages", "chrome", "browser", "camera", "whatsapp", "settings")
            val picked = mutableListOf<AppInfo>()
            for (keyword in preferred) {
                val match = apps.firstOrNull {
                    (it.label.lowercase().contains(keyword) || it.packageName.lowercase().contains(keyword)) &&
                        picked.none { p -> p.packageName == it.packageName }
                }
                if (match != null && picked.size < DOCK_SIZE) {
                    picked.add(match)
                }
            }
            for (app in apps) {
                if (picked.size >= DOCK_SIZE) break
                if (picked.none { it.packageName == app.packageName }) {
                    picked.add(app)
                }
            }
            picked
        }
    }

    val gridApps = remember(apps, dockApps) {
        val dockKeys = dockApps.map { "${it.packageName}/${it.activityName}" }.toSet()
        apps.filter { "${it.packageName}/${it.activityName}" !in dockKeys }
    }

    val homePages = remember(gridApps, metrics.appsPerPage0) {
        if (gridApps.isEmpty()) listOf(emptyList())
        else gridApps.chunked(metrics.appsPerPage0)
    }

    val totalPages = homePages.size + 1
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })

    BackHandler(enabled = isSearchOpen || isEditMode || pagerState.currentPage != 0) {
        when {
            isSearchOpen -> isSearchOpen = false
            isEditMode -> isEditMode = false
            pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle ambient backdrop from cached wallpaper so Liquid Glass surfaces read clearly
        if (blurredWallpaper != null) {
            Image(
                bitmap = blurredWallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.28f,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x24000000),
                            Color(0x10000000),
                            Color(0x32000000)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else {
                // Edit mode bar + quick Glass Lab shortcut
                AnimatedVisibility(visible = isEditMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = metrics.horizontalMargin, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onOpenGlassLab != null) {
                            GlassSurface(
                                shape = CircleShape,
                                style = GlassStyle.Dark,
                                onClick = onOpenGlassLab
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Tune, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Glass Lab", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }

                        GlassSurface(
                            shape = CircleShape,
                            style = GlassStyle.Light,
                            onClick = { isEditMode = false }
                        ) {
                            Text(
                                text = "Done",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { page ->
                    if (page < homePages.size) {
                        HomePageContent(
                            pageApps = homePages[page],
                            metrics = metrics,
                            showHeroWidget = page == 0,
                            isJiggling = isEditMode,
                            onLaunchApp = onLaunchApp,
                            onLongPressIcon = { isEditMode = true }
                        )
                    } else {
                        AppLibraryPage(
                            apps = apps,
                            metrics = metrics,
                            onLaunchApp = onLaunchApp,
                            onOpenSearch = { isSearchOpen = true }
                        )
                    }
                }

                val isOnAppLibrary = pagerState.currentPage == homePages.size
                if (!isOnAppLibrary) {
                    // Liquid Glass Search Pill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassSurface(
                            shape = CircleShape,
                            style = GlassStyle.Light,
                            onClick = { isSearchOpen = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Search",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Page indicator dots
                    if (totalPages > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(totalPages) { index ->
                                val selected = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.5.dp)
                                        .size(if (selected) 6.dp else 5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) Color.White
                                            else Color.White.copy(alpha = 0.42f)
                                        )
                                        .clickable {
                                            scope.launch { pagerState.animateScrollToPage(index) }
                                        }
                                )
                            }
                        }
                    }

                    GlassDock(
                        apps = dockApps,
                        iconSize = metrics.iconSize,
                        dockHeight = metrics.dockHeight,
                        isJiggling = isEditMode,
                        glassStyle = GlassStyle.Light,
                        onLaunchApp = onLaunchApp,
                        onLongPressIcon = { isEditMode = true },
                        modifier = Modifier.padding(
                            start = metrics.dockHorizontalMargin,
                            end = metrics.dockHorizontalMargin,
                            bottom = metrics.dockBottomInset
                        )
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isSearchOpen,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 })
        ) {
            SpotlightSearchOverlay(
                apps = apps,
                onDismiss = { isSearchOpen = false },
                onLaunchApp = { app ->
                    isSearchOpen = false
                    onLaunchApp(app)
                }
            )
        }
    }
}

@Composable
private fun HomePageContent(
    pageApps: List<AppInfo>,
    metrics: HomeGridMetrics,
    showHeroWidget: Boolean,
    isJiggling: Boolean,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressIcon: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = metrics.horizontalMargin, vertical = 10.dp)
    ) {
        if (showHeroWidget) {
            LiquidGlassWeatherWidget(
                modifier = Modifier.padding(top = 6.dp, bottom = 22.dp)
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(metrics.columns),
            verticalArrangement = Arrangement.spacedBy(metrics.rowGap),
            horizontalArrangement = Arrangement.spacedBy(metrics.columnGap),
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = false
        ) {
            items(
                items = pageApps,
                key = { "${it.packageName}/${it.activityName}" }
            ) { app ->
                AppIconItem(
                    app = app,
                    iconSize = metrics.iconSize,
                    onClick = { onLaunchApp(app) },
                    isJiggling = isJiggling,
                    onLongClick = onLongPressIcon
                )
            }
        }
    }
}

/**
 * Liquid Glass Weather + Day Forecast widget modeled after reference R2 (327f5a4e...jpg).
 */
@Composable
private fun LiquidGlassWeatherWidget(
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val dateLabel = remember(now) {
        SimpleDateFormat("EEEE d, MMM yyyy", Locale.getDefault()).format(Date(now))
    }
    val todayShort = remember(now) {
        SimpleDateFormat("EEE", Locale.getDefault()).format(Date(now)).uppercase(Locale.getDefault())
    }
    val days = remember { listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN") }

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(162.dp),
        shape = SmoothRoundedCornerShape(GlassRadii.Widget),
        style = GlassStyle.Light
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = dateLabel,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "28°C",
                        color = Color.White,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (-1.5).sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = "Sunny",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Feels like 26°",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TempChip("↑ 28°")
                        TempChip("↓ 23°")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                days.forEach { day ->
                    val isToday = day == todayShort
                    Box(
                        modifier = Modifier
                            .clip(SmoothRoundedCornerShape(10.dp))
                            .background(if (isToday) Color.White else Color.Transparent)
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day,
                            color = if (isToday) Color(0xFF1B241E) else Color.White.copy(alpha = 0.9f),
                            fontSize = 11.5.sp,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TempChip(label: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0x46000000))
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AppLibraryPage(
    apps: List<AppInfo>,
    metrics: HomeGridMetrics,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenSearch: () -> Unit
) {
    val grouped = remember(apps) {
        apps.groupBy { it.category }
            .filterValues { it.isNotEmpty() }
            .entries
            .sortedBy { it.key.ordinal }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = metrics.horizontalMargin, vertical = 12.dp)
    ) {
        GlassSurface(
            shape = SmoothRoundedCornerShape(GlassRadii.SearchBar),
            style = GlassStyle.Dark,
            onClick = onOpenSearch,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search App Library",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "App Library",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 16.sp
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(grouped, key = { it.key.name }) { (category, categoryApps) ->
                AppLibraryFolderCard(
                    category = category,
                    apps = categoryApps,
                    onLaunchApp = onLaunchApp
                )
            }
        }
    }
}

@Composable
private fun AppLibraryFolderCard(
    category: AppCategory,
    apps: List<AppInfo>,
    onLaunchApp: (AppInfo) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GlassSurface(
            shape = SmoothRoundedCornerShape(GlassRadii.Folder),
            style = GlassStyle.Light,
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                val preview = apps.take(4)
                val rows = preview.chunked(2)
                rows.forEach { rowApps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        rowApps.forEach { app ->
                            AppIconItem(
                                app = app,
                                onClick = { onLaunchApp(app) },
                                showLabel = false,
                                iconSize = 52.dp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowApps.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.title,
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SpotlightSearchOverlay(
    apps: List<AppInfo>,
    onDismiss: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val filteredApps = remember(query, apps) {
        if (query.isBlank()) apps.take(12)
        else apps.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC80B0D12))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GlassSurface(
                shape = SmoothRoundedCornerShape(GlassRadii.SearchBar),
                style = GlassStyle.Dark,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search apps...",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 16.sp
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(GlassColors.AccentBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = if (query.isBlank()) "Top Suggestions" else "Results (${filteredApps.size})",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    items = filteredApps,
                    key = { "search_${it.packageName}/${it.activityName}" }
                ) { app ->
                    AppIconItem(
                        app = app,
                        onClick = { onLaunchApp(app) }
                    )
                }
            }
        }
    }
}
