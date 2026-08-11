package com.example.mylauncher.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.layoutDataStore by preferencesDataStore(name = "launcher_layout")

/** One app icon placed on a home screen page. */
data class HomeIconPlacement(
    val componentKey: String,
    val page: Int,
    val row: Int,
    val column: Int
)

/**
 * Persists the user's chosen home-screen layout and dock contents to local storage
 * (DataStore, backed by a private file on disk) so the arrangement survives app
 * restarts and phone reboots. No server, no account - purely on-device.
 *
 * Placements are serialized as simple delimited text to avoid pulling in a JSON
 * library for a handful of small records:
 *   "componentKey1::page::row::col|componentKey2::page::row::col|..."
 */
class LayoutRepository(private val context: Context) {

    private object Keys {
        val HOME_PLACEMENTS = stringPreferencesKey("home_placements")
        val DOCK_APPS = stringPreferencesKey("dock_apps")
    }

    val homePlacementsFlow: Flow<List<HomeIconPlacement>> = context.layoutDataStore.data.map { prefs ->
        decodePlacements(prefs[Keys.HOME_PLACEMENTS])
    }

    val dockAppsFlow: Flow<List<String>> = context.layoutDataStore.data.map { prefs ->
        prefs[Keys.DOCK_APPS]?.split("|")?.filter { it.isNotBlank() } ?: emptyList()
    }

    suspend fun saveHomePlacements(placements: List<HomeIconPlacement>) {
        context.layoutDataStore.edit { it[Keys.HOME_PLACEMENTS] = encodePlacements(placements) }
    }

    suspend fun saveDockApps(componentKeys: List<String>) {
        context.layoutDataStore.edit { it[Keys.DOCK_APPS] = componentKeys.joinToString("|") }
    }

    suspend fun addOrMoveHomeIcon(placement: HomeIconPlacement) {
        context.layoutDataStore.edit { prefs ->
            val current = decodePlacements(prefs[Keys.HOME_PLACEMENTS]).toMutableList()
            current.removeAll { it.componentKey == placement.componentKey }
            current.add(placement)
            prefs[Keys.HOME_PLACEMENTS] = encodePlacements(current)
        }
    }

    suspend fun removeHomeIcon(componentKey: String) {
        context.layoutDataStore.edit { prefs ->
            val current = decodePlacements(prefs[Keys.HOME_PLACEMENTS]).toMutableList()
            current.removeAll { it.componentKey == componentKey }
            prefs[Keys.HOME_PLACEMENTS] = encodePlacements(current)
        }
    }

    private fun encodePlacements(placements: List<HomeIconPlacement>): String =
        placements.joinToString("|") { "${it.componentKey}::${it.page}::${it.row}::${it.column}" }

    private fun decodePlacements(raw: String?): List<HomeIconPlacement> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").mapNotNull { entry ->
            val parts = entry.split("::")
            if (parts.size != 4) return@mapNotNull null
            runCatching {
                HomeIconPlacement(
                    componentKey = parts[0],
                    page = parts[1].toInt(),
                    row = parts[2].toInt(),
                    column = parts[3].toInt()
                )
            }.getOrNull()
        }
    }
}
