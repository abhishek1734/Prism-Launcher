package com.prism.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prism.launcher.data.AppCategory
import com.prism.launcher.data.AppInfo
import com.prism.launcher.ui.components.AppIconItem
import com.prism.launcher.ui.components.ClockHeroWidget
import com.prism.launcher.ui.components.GlassSurface
import com.prism.launcher.ui.theme.GlassColors
import kotlinx.coroutines.launch

private const val APPS_PER_HOME_PAGE = 16 // 4 columns x 4 rows (plus top clock widget on page 0)
private const val DOCK_SIZE = 4

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(
    apps: List<AppInfo>,
    isLoading: Boolean,
    onLaunchApp: (AppInfo) -> Unit
) {
    val scope = rememberCoroutineScope()
    var isSearchOpen by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }

    // Dock shows up to 4 apps (preferring common ones if installed)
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

    val homePages = remember(gridApps) {
        if (gridApps.isEmpty()) listOf(emptyList())
        else gridApps.chunked(APPS_PER_HOME_PAGE)
    }

    // Last page is the App Library
    val totalPages = homePages.size + 1
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })

    // Handle back press on home launcher
    BackHandler(enabled = isSearchOpen || isEditMode || pagerState.currentPage != 0) {
        when {
            isSearchOpen -> isSearchOpen = false
            isEditMode -> isEditMode = false
            pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x18000000)) // subtle readability scrim over system wallpaper
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Edit mode "Done" bar
                AnimatedVisibility(visible = isEditMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        GlassSurface(
                            shape = CircleShape,
                            tint = Color(0x55FFFFFF),
                            modifier = Modifier.clickable { isEditMode = false }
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

                // Horizontal pager for Home Screen pages + App Library
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { if (isEditMode) isEditMode = false },
                            onLongClick = { isEditMode = !isEditMode }
                        )
                ) { page ->
                    if (page < homePages.size) {
                        HomePageContent(
                            pageApps = homePages[page],
                            showClockWidget = page == 0,
                            isJiggling = isEditMode,
                            onLaunchApp = onLaunchApp,
                            onLongPressIcon = { isEditMode = true }
                        )
                    } else {
                        AppLibraryPage(
                            apps = apps,
                            onLaunchApp = onLaunchApp,
                            onOpenSearch = { isSearchOpen = true }
                        )
                    }
                }

                // Hide dock & search pill on App Library page for clean iOS look
                val isOnAppLibrary = pagerState.currentPage == homePages.size
                if (!isOnAppLibrary) {
                    // Search pill button (iOS-style above dock)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassSurface(
                            shape = CircleShape,
                            tint = Color(0x36FFFFFF),
                            borderAlpha = 0.42f,
                            modifier = Modifier.clickable { isSearchOpen = true }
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
                                        .size(if (selected) 7.dp else 5.5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) Color.White
                                            else Color.White.copy(alpha = 0.4f)
                                        )
                                        .clickable {
                                            scope.launch { pagerState.animateScrollToPage(index) }
                                        }
                                )
                            }
                        }
                    }

                    // Floating Liquid Glass Dock
                    FloatingDock(
                        apps = dockApps,
                        isJiggling = isEditMode,
                        onLaunchApp = onLaunchApp,
                        onLongPressIcon = { isEditMode = true },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Spotlight Search Overlay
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
    showClockWidget: Boolean,
    isJiggling: Boolean,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressIcon: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        if (showClockWidget) {
            ClockHeroWidget(
                modifier = Modifier.padding(top = 6.dp, bottom = 22.dp)
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = false
        ) {
            items(
                items = pageApps,
                key = { "${it.packageName}/${it.activityName}" }
            ) { app ->
                AppIconItem(
                    app = app,
                    onClick = { onLaunchApp(app) },
                    isJiggling = isJiggling,
                    onLongClick = onLongPressIcon
                )
            }
        }
    }
}

@Composable
private fun FloatingDock(
    apps: List<AppInfo>,
    isJiggling: Boolean,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressIcon: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        tint = Color(0x42FFFFFF),
        borderAlpha = 0.48f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            apps.forEach { app ->
                AppIconItem(
                    app = app,
                    onClick = { onLaunchApp(app) },
                    showLabel = false,
                    iconSize = 58.dp,
                    isJiggling = isJiggling,
                    onLongClick = onLongPressIcon,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AppLibraryPage(
    apps: List<AppInfo>,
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
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // App Library search bar
        GlassSurface(
            shape = RoundedCornerShape(22.dp),
            tint = Color(0x36FFFFFF),
            borderAlpha = 0.4f,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 18.dp)
                .clickable { onOpenSearch() }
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
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal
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
            shape = RoundedCornerShape(28.dp),
            tint = Color(0x2EFFFFFF),
            borderAlpha = 0.35f,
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
            .background(Color(0xC00B0D12))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GlassSurface(
                shape = RoundedCornerShape(24.dp),
                tint = Color(0x40FFFFFF),
                borderAlpha = 0.45f,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
