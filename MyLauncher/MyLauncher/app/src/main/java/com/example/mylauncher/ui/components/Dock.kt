package com.example.mylauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mylauncher.data.AppInfo

/**
 * Bottom dock: stays visible on every home page, holds a small set of frequently
 * used apps. Contents are provided by the caller (backed by [com.example.mylauncher.data.LayoutRepository]) -
 * nothing here is hard-coded to a specific package name.
 */
@Composable
fun Dock(
    apps: List<AppInfo>,
    iconSizeDp: Int,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White.copy(alpha = 0.18f)
) {
    if (apps.isEmpty()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .background(containerColor, RoundedCornerShape(32.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        apps.forEach { app ->
            AppIconTile(
                app = app,
                iconSizeDp = iconSizeDp,
                showLabel = false,
                onClick = { onAppClick(app) },
                onLongClick = { onAppLongClick(app) }
            )
        }
    }
}
