package com.example.mylauncher.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylauncher.data.AppInfo
import com.example.mylauncher.data.AppRepository
import com.example.mylauncher.data.HomeIconPlacement
import com.example.mylauncher.data.LauncherSettings
import com.example.mylauncher.data.LayoutRepository
import com.example.mylauncher.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomePage(val index: Int, val icons: List<PlacedIcon>)
data class PlacedIcon(val app: AppInfo, val row: Int, val column: Int)

data class HomeUiState(
    val pages: List<HomePage> = emptyList(),
    val dockApps: List<AppInfo> = emptyList(),
    val settings: LauncherSettings = LauncherSettings(),
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
    private val layoutRepository: LayoutRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        appRepository.apps,
        settingsRepository.settingsFlow,
        layoutRepository.homePlacementsFlow,
        layoutRepository.dockAppsFlow
    ) { apps, settings, placements, dockKeys ->
        val appsByKey = apps.associateBy { it.componentKey }

        val pages = placements
            .mapNotNull { placement -> appsByKey[placement.componentKey]?.let { placement to it } }
            .groupBy { it.first.page }
            .toSortedMap()
            .map { (pageIndex, entries) ->
                HomePage(
                    index = pageIndex,
                    icons = entries.map { (placement, app) -> PlacedIcon(app, placement.row, placement.column) }
                )
            }
            .ifEmpty { listOf(HomePage(0, emptyList())) }

        val dockApps = dockKeys.mapNotNull { appsByKey[it] }

        HomeUiState(pages = pages, dockApps = dockApps, settings = settings, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    init {
        // First-run convenience: if the user has never customized their layout yet
        // (no placements, no dock apps) and we now know what's installed, seed a
        // sensible starting layout so the home screen and dock aren't empty. This
        // only ever runs once - as soon as any placement/dock entry exists, it's skipped.
        viewModelScope.launch {
            combine(appRepository.apps, layoutRepository.homePlacementsFlow, layoutRepository.dockAppsFlow) {
                apps, placements, dock -> Triple(apps, placements, dock)
            }.collect { (apps, placements, dock) ->
                if (apps.isNotEmpty() && placements.isEmpty() && dock.isEmpty()) {
                    seedDefaultLayout(apps)
                }
            }
        }
    }

    private suspend fun seedDefaultLayout(apps: List<AppInfo>) {
        val dockCandidates = apps.take(4)
        layoutRepository.saveDockApps(dockCandidates.map { it.componentKey })

        val homeColumns = 4
        val gridCandidates = apps.drop(4).take(20)
        val placements = gridCandidates.mapIndexed { index, app ->
            HomeIconPlacement(
                componentKey = app.componentKey,
                page = 0,
                row = index / homeColumns,
                column = index % homeColumns
            )
        }
        layoutRepository.saveHomePlacements(placements)
    }

    fun launchApp(app: AppInfo) = appRepository.launch(app)

    fun openAppInfo(app: AppInfo) = appRepository.openAppInfo(app)

    fun removeFromHome(app: AppInfo) {
        viewModelScope.launch { layoutRepository.removeHomeIcon(app.componentKey) }
    }

    fun placeOnHome(app: AppInfo, page: Int, row: Int, column: Int) {
        viewModelScope.launch {
            layoutRepository.addOrMoveHomeIcon(HomeIconPlacement(app.componentKey, page, row, column))
        }
    }

    fun addToDock(app: AppInfo) {
        viewModelScope.launch {
            val current = uiState.value.dockApps.map { it.componentKey }
            if (app.componentKey !in current) {
                layoutRepository.saveDockApps(current + app.componentKey)
            }
        }
    }

    fun removeFromDock(app: AppInfo) {
        viewModelScope.launch {
            val current = uiState.value.dockApps.map { it.componentKey }
            layoutRepository.saveDockApps(current - app.componentKey)
        }
    }
}
