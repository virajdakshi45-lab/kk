package com.example.mylauncher.ui.drawer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylauncher.data.AppInfo
import com.example.mylauncher.data.AppRepository
import com.example.mylauncher.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AppDrawerUiState(
    val query: String = "",
    val allApps: List<AppInfo> = emptyList(),
    val filteredApps: List<AppInfo> = emptyList(),
    val gridColumns: Int = 4,
    val showSearch: Boolean = true
)

class AppDrawerViewModel(
    private val appRepository: AppRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<AppDrawerUiState> = combine(
        appRepository.apps,
        settingsRepository.settingsFlow,
        query
    ) { apps, settings, q ->
        val sorted = if (settings.drawerAlphabeticalSort) apps.sortedBy { it.label.lowercase() } else apps
        val filtered = if (q.isBlank()) {
            sorted
        } else {
            sorted.filter { it.label.contains(q, ignoreCase = true) }
        }
        AppDrawerUiState(
            query = q,
            allApps = sorted,
            filteredApps = filtered,
            gridColumns = settings.drawerGridColumns,
            showSearch = settings.drawerShowSearch
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppDrawerUiState())

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun launchApp(app: AppInfo) = appRepository.launch(app)

    fun openAppInfo(app: AppInfo) = appRepository.openAppInfo(app)

    fun requestUninstall(app: AppInfo) = appRepository.requestUninstall(app)
}
