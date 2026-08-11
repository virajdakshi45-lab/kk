package com.example.mylauncher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointerInput
import androidx.compose.ui.unit.dp
import com.example.mylauncher.data.AppInfo
import com.example.mylauncher.ui.components.ClockWidget
import com.example.mylauncher.ui.components.Dock

/**
 * The launcher's home screen: wallpaper shows through (drawn behind this composable by
 * the caller), with clock/date up top, a horizontally-pageable icon grid in the middle,
 * page dots, and a persistent dock at the bottom.
 *
 * Gestures:
 *  - swipe up            -> [onOpenDrawer]
 *  - long-press empty area -> [onOpenCustomization]
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onEmptyAreaLongPress: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { state.pages.size.coerceAtLeast(1) })

    Column(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -12) onOpenDrawer()
                }
            }
    ) {
        ClockWidget(
            showClock = state.settings.showClock,
            showDate = state.settings.showDate,
            modifier = Modifier.fillMaxWidth(),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTapGestures(onLongPress = { onEmptyAreaLongPress() })
                }
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { pageIndex ->
                val page = state.pages.getOrNull(pageIndex)
                HomeGridPage(
                    icons = page?.icons.orEmpty(),
                    columns = state.settings.homeGridColumns,
                    rows = state.settings.homeGridRows,
                    iconSizeDp = state.settings.iconSizeDp,
                    showLabels = state.settings.showAppLabels,
                    onAppClick = onAppClick,
                    onAppLongClick = onAppLongClick
                )
            }
        }

        if (state.settings.showPageIndicator && state.pages.size > 1) {
            PageIndicator(
                pageCount = state.pages.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 8.dp)
            )
        }

        Dock(
            apps = state.dockApps,
            iconSizeDp = state.settings.iconSizeDp,
            onAppClick = onAppClick,
            onAppLongClick = onAppLongClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HomeGridPage(
    icons: List<PlacedIcon>,
    columns: Int,
    rows: Int,
    iconSizeDp: Int,
    showLabels: Boolean,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit
) {
    // Sort by row then column so tab/accessibility order and visual order line up.
    val sorted = remember(icons) { icons.sortedWith(compareBy({ it.row }, { it.column })) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)
    ) {
        items(sorted, key = { it.app.componentKey }) { placed ->
            com.example.mylauncher.ui.components.AppIconTile(
                app = placed.app,
                iconSizeDp = iconSizeDp,
                showLabel = showLabels,
                onClick = { onAppClick(placed.app) },
                onLongClick = { onAppLongClick(placed.app) },
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        // rows param currently informs grid density expectations for future drag/drop
        // placement snapping; the LazyVerticalGrid itself grows naturally with content.
    }
}

@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        repeat(pageCount) { index ->
            val active = index == currentPage
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (active) 8.dp else 6.dp)
                    .background(
                        color = if (active) Color.White else Color.White.copy(alpha = 0.4f),
                        shape = CircleShape
                    )
            )
        }
    }
}
