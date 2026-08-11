package com.example.mylauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import com.example.mylauncher.util.IconCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Single source of truth for "what apps are installed and launchable on this device".
 *
 * Uses [LauncherApps] (the API purpose-built for launcher apps) instead of querying
 * ACTION_MAIN/CATEGORY_LAUNCHER manually - it is faster, gives us app labels/icons
 * directly, and automatically respects work-profile / multi-user setups.
 *
 * The list is scanned once at startup and then kept up to date incrementally via
 * [LauncherApps.Callback], so we never do a full re-scan just because the user opened
 * the app drawer (see requirement: "Avoid constantly scanning installed applications").
 */
class AppRepository(private val context: Context) {

    private val launcherApps =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps

    private val iconCache = IconCache()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps.asStateFlow()

    private var isListening = false

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageAdded(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackageChanged(packageName: String?, user: UserHandle?) = refresh()
        override fun onPackagesAvailable(
            packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean
        ) = refresh()

        override fun onPackagesUnavailable(
            packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean
        ) = refresh()
    }

    /** Starts listening for install/uninstall/update events and performs the first scan. */
    fun start() {
        if (isListening) return
        isListening = true
        launcherApps.registerCallback(callback)
        refresh()
    }

    fun stop() {
        if (!isListening) return
        isListening = false
        launcherApps.unregisterCallback(callback)
    }

    /** Forces an immediate re-scan. Cheap: LauncherApps keeps its own cache internally. */
    fun refresh() {
        scope.launch { refreshSuspend() }
    }

    suspend fun refreshSuspend() = withContext(Dispatchers.Default) {
        val user = Process.myUserHandle()
        val activities = launcherApps.getActivityList(null, user)
        val density = context.resources.displayMetrics.densityDpi

        val result = activities.map { info ->
            val key = "${info.applicationInfo.packageName}/${info.componentName.className}"
            val icon = iconCache.getOrPut(key) {
                info.getIcon(density) ?: context.packageManager.defaultActivityIcon
            }
            AppInfo(
                packageName = info.applicationInfo.packageName,
                activityName = info.componentName.className,
                label = info.label?.toString()?.trim().orEmpty().ifEmpty {
                    info.applicationInfo.packageName
                },
                icon = icon,
                userHandleHash = user.hashCode()
            )
        }.sortedBy { it.label.lowercase() }

        _apps.value = result
    }

    fun findByComponentKey(key: String): AppInfo? = _apps.value.firstOrNull { it.componentKey == key }

    /** Launches an app the same way the system Home screen does. */
    fun launch(app: AppInfo, sourceBounds: Rect? = null) {
        val componentName = ComponentName(app.packageName, app.activityName)
        try {
            launcherApps.startMainActivity(componentName, Process.myUserHandle(), sourceBounds, null)
        } catch (e: SecurityException) {
            // Fall back to a normal launch intent if LauncherApps refuses (rare, e.g. suspended app).
            context.packageManager.getLaunchIntentForPackage(app.packageName)?.let { intent ->
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        }
    }

    fun openAppInfo(app: AppInfo) {
        launcherApps.startAppDetailsActivity(
            ComponentName(app.packageName, app.activityName),
            Process.myUserHandle(),
            null,
            null
        )
    }

    fun requestUninstall(app: AppInfo) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:${app.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
