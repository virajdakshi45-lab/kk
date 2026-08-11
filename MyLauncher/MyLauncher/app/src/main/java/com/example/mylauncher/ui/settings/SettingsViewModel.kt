package com.example.mylauncher.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylauncher.data.LauncherSettings
import com.example.mylauncher.data.SettingsRepository
import com.example.mylauncher.data.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    val settings: StateFlow<LauncherSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LauncherSettings())

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setIconSize(dp: Int) = viewModelScope.launch { repository.setIconSize(dp) }
    fun setShowAppLabels(show: Boolean) = viewModelScope.launch { repository.setShowAppLabels(show) }
    fun setHomeGrid(columns: Int, rows: Int) = viewModelScope.launch { repository.setHomeGrid(columns, rows) }
    fun setDrawerColumns(columns: Int) = viewModelScope.launch { repository.setDrawerColumns(columns) }
    fun setShowClock(show: Boolean) = viewModelScope.launch { repository.setShowClock(show) }
    fun setShowDate(show: Boolean) = viewModelScope.launch { repository.setShowDate(show) }
    fun setShowPageIndicator(show: Boolean) = viewModelScope.launch { repository.setShowPageIndicator(show) }
    fun setDrawerAlphabeticalSort(sort: Boolean) =
        viewModelScope.launch { repository.setDrawerAlphabeticalSort(sort) }
    fun setDrawerShowSearch(show: Boolean) = viewModelScope.launch { repository.setDrawerShowSearch(show) }
    fun setUseSystemWallpaper(use: Boolean) = viewModelScope.launch { repository.setUseSystemWallpaper(use) }
    fun setCustomWallpaperUri(uri: String?) = viewModelScope.launch { repository.setCustomWallpaperUri(uri) }
}
