package com.example.mylauncher.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "launcher_settings")

enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val iconSizeDp: Int = 56,
    val showAppLabels: Boolean = true,
    val homeGridColumns: Int = 4,
    val homeGridRows: Int = 5,
    val drawerGridColumns: Int = 4,
    val showClock: Boolean = true,
    val showDate: Boolean = true,
    val showPageIndicator: Boolean = true,
    val drawerAlphabeticalSort: Boolean = true,
    val drawerShowSearch: Boolean = true,
    val useSystemWallpaper: Boolean = true,
    val customWallpaperUri: String? = null
)

/**
 * All user-configurable launcher preferences, persisted locally via Jetpack DataStore
 * (a small file under the app's private data directory - no network, no account required).
 * Survives reboot because it's ordinary persisted app storage.
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ICON_SIZE = intPreferencesKey("icon_size_dp")
        val SHOW_LABELS = booleanPreferencesKey("show_app_labels")
        val HOME_COLUMNS = intPreferencesKey("home_grid_columns")
        val HOME_ROWS = intPreferencesKey("home_grid_rows")
        val DRAWER_COLUMNS = intPreferencesKey("drawer_grid_columns")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val SHOW_PAGE_INDICATOR = booleanPreferencesKey("show_page_indicator")
        val DRAWER_SORT = booleanPreferencesKey("drawer_alpha_sort")
        val DRAWER_SEARCH = booleanPreferencesKey("drawer_show_search")
        val USE_SYSTEM_WALLPAPER = booleanPreferencesKey("use_system_wallpaper")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
    }

    val settingsFlow: Flow<LauncherSettings> = context.settingsDataStore.data.map { prefs ->
        LauncherSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            iconSizeDp = prefs[Keys.ICON_SIZE] ?: 56,
            showAppLabels = prefs[Keys.SHOW_LABELS] ?: true,
            homeGridColumns = prefs[Keys.HOME_COLUMNS] ?: 4,
            homeGridRows = prefs[Keys.HOME_ROWS] ?: 5,
            drawerGridColumns = prefs[Keys.DRAWER_COLUMNS] ?: 4,
            showClock = prefs[Keys.SHOW_CLOCK] ?: true,
            showDate = prefs[Keys.SHOW_DATE] ?: true,
            showPageIndicator = prefs[Keys.SHOW_PAGE_INDICATOR] ?: true,
            drawerAlphabeticalSort = prefs[Keys.DRAWER_SORT] ?: true,
            drawerShowSearch = prefs[Keys.DRAWER_SEARCH] ?: true,
            useSystemWallpaper = prefs[Keys.USE_SYSTEM_WALLPAPER] ?: true,
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI]
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) = context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    suspend fun setIconSize(dp: Int) = context.settingsDataStore.edit { it[Keys.ICON_SIZE] = dp }
    suspend fun setShowAppLabels(show: Boolean) = context.settingsDataStore.edit { it[Keys.SHOW_LABELS] = show }
    suspend fun setHomeGrid(columns: Int, rows: Int) = context.settingsDataStore.edit {
        it[Keys.HOME_COLUMNS] = columns
        it[Keys.HOME_ROWS] = rows
    }
    suspend fun setDrawerColumns(columns: Int) = context.settingsDataStore.edit { it[Keys.DRAWER_COLUMNS] = columns }
    suspend fun setShowClock(show: Boolean) = context.settingsDataStore.edit { it[Keys.SHOW_CLOCK] = show }
    suspend fun setShowDate(show: Boolean) = context.settingsDataStore.edit { it[Keys.SHOW_DATE] = show }
    suspend fun setShowPageIndicator(show: Boolean) =
        context.settingsDataStore.edit { it[Keys.SHOW_PAGE_INDICATOR] = show }
    suspend fun setDrawerAlphabeticalSort(sort: Boolean) =
        context.settingsDataStore.edit { it[Keys.DRAWER_SORT] = sort }
    suspend fun setDrawerShowSearch(show: Boolean) =
        context.settingsDataStore.edit { it[Keys.DRAWER_SEARCH] = show }
    suspend fun setUseSystemWallpaper(use: Boolean) =
        context.settingsDataStore.edit { it[Keys.USE_SYSTEM_WALLPAPER] = use }
    suspend fun setCustomWallpaperUri(uri: String?) = context.settingsDataStore.edit {
        if (uri == null) it.remove(Keys.CUSTOM_WALLPAPER_URI) else it[Keys.CUSTOM_WALLPAPER_URI] = uri
    }
}
