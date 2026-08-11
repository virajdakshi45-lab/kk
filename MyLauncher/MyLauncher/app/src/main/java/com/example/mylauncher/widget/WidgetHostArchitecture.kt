package com.example.mylauncher.widget

import com.example.mylauncher.data.AppInfo

/**
 * Architecture placeholder for real Android AppWidget hosting (Version 2+).
 *
 * This intentionally does NOT implement fake/simulated widgets. A real implementation
 * would:
 *  1. Create an [android.appwidget.AppWidgetHost] with a stable, unique host ID.
 *  2. Call [android.appwidget.AppWidgetHost.startListening] in onResume /
 *     stopListening in onPause of the hosting Activity.
 *  3. Launch [android.appwidget.AppWidgetManager.ACTION_APPWIDGET_PICK] (or a custom
 *     picker UI) to let the user choose an installed widget provider.
 *  4. Inflate the returned [android.appwidget.AppWidgetHostView] via
 *     [android.appwidget.AppWidgetHost.createView] and place it in a dedicated
 *     widget area (see [WidgetAreaPlacement]) on the home screen, persisted the same
 *     way [com.example.mylauncher.data.LayoutRepository] persists app icon placement.
 *
 * None of step 1-4 is implemented yet; this file only defines the data shape so the
 * rest of the app (layout persistence, home screen composition) can be wired up
 * against a stable contract ahead of time.
 */
data class WidgetAreaPlacement(
    val appWidgetId: Int,
    val page: Int,
    val row: Int,
    val column: Int,
    val rowSpan: Int,
    val columnSpan: Int
)

/**
 * Marker interface a future `WidgetHostManager` would implement. Kept out of the
 * dependency graph until real widget hosting is built, so Version 1 has zero
 * widget-related runtime cost.
 */
interface WidgetHost {
    fun bindWidget(placement: WidgetAreaPlacement)
    fun unbindWidget(appWidgetId: Int)
    fun availableWidgetsFor(app: AppInfo): List<Int>
}
