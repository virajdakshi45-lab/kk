package com.example.mylauncher.data

import android.graphics.drawable.Drawable

/**
 * Lightweight, immutable representation of a launchable application.
 * [icon] is resolved lazily/cached by [AppRepository] - never fetched from the network.
 */
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable,
    val userHandleHash: Int = 0
) {
    /** Stable identifier used for layout persistence (package + activity is unique per launchable). */
    val componentKey: String
        get() = "$packageName/$activityName"
}
