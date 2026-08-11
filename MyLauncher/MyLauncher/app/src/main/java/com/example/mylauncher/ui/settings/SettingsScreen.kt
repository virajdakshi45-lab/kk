package com.example.mylauncher.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mylauncher.BuildConfig
import com.example.mylauncher.R
import com.example.mylauncher.data.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxWidth()) {
            item { SectionHeader("Appearance") }
            item {
                ThemeModeRow(current = settings.themeMode, onSelect = viewModel::setThemeMode)
            }
            item {
                SliderRow(
                    label = "Icon size",
                    value = settings.iconSizeDp.toFloat(),
                    range = 40f..80f,
                    onChange = { viewModel.setIconSize(it.toInt()) }
                )
            }
            item {
                SwitchRow(
                    label = "Show app labels",
                    checked = settings.showAppLabels,
                    onCheckedChange = viewModel::setShowAppLabels
                )
            }
            item { Divider() }

            item { SectionHeader("Home screen") }
            item {
                SwitchRow("Show clock", settings.showClock, viewModel::setShowClock)
            }
            item {
                SwitchRow("Show date", settings.showDate, viewModel::setShowDate)
            }
            item {
                SwitchRow("Show page indicator", settings.showPageIndicator, viewModel::setShowPageIndicator)
            }
            item {
                GridSizeRow(
                    label = "Home grid",
                    columns = settings.homeGridColumns,
                    rows = settings.homeGridRows,
                    options = listOf(4 to 5, 4 to 6, 5 to 5, 5 to 6),
                    onSelect = { c, r -> viewModel.setHomeGrid(c, r) }
                )
            }
            item { Divider() }

            item { SectionHeader("App drawer") }
            item {
                SwitchRow(
                    "Alphabetical sorting",
                    settings.drawerAlphabeticalSort,
                    viewModel::setDrawerAlphabeticalSort
                )
            }
            item {
                SwitchRow("Show search bar", settings.drawerShowSearch, viewModel::setDrawerShowSearch)
            }
            item {
                SliderRow(
                    label = "Drawer grid columns",
                    value = settings.drawerGridColumns.toFloat(),
                    range = 3f..6f,
                    steps = 2,
                    onChange = { viewModel.setDrawerColumns(it.toInt()) }
                )
            }
            item { Divider() }

            item { SectionHeader("Wallpaper") }
            item {
                SwitchRow(
                    "Use system wallpaper",
                    settings.useSystemWallpaper,
                    viewModel::setUseSystemWallpaper
                )
            }
            item {
                Text(
                    "To change your wallpaper, use \"Use system wallpaper\" together with Android's " +
                        "built-in wallpaper picker - long-press the home screen and choose Wallpaper.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            item { Divider() }

            item { SectionHeader("About") }
            item {
                Text(
                    "MyLauncher ${BuildConfig.VERSION_NAME}",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
        Text("$label: ${value.toInt()}")
        Slider(value = value, onValueChange = onChange, valueRange = range, steps = steps)
    }
}

@Composable
private fun ThemeModeRow(current: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThemeMode.values().forEach { mode ->
            FilterChip(
                selected = current == mode,
                onClick = { onSelect(mode) },
                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
            )
        }
    }
}

@Composable
private fun GridSizeRow(
    label: String,
    columns: Int,
    rows: Int,
    options: List<Pair<Int, Int>>,
    onSelect: (Int, Int) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
        Text(label)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
            options.forEach { (c, r) ->
                FilterChip(
                    selected = columns == c && rows == r,
                    onClick = { onSelect(c, r) },
                    label = { Text("${c}×${r}") }
                )
            }
        }
    }
}
