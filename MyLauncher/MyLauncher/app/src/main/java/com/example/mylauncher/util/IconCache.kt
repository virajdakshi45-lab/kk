package com.example.mylauncher.util

import android.graphics.drawable.Drawable
import android.util.LruCache

/**
 * Simple in-memory icon cache so we never re-decode / re-fetch an icon Drawable from
 * PackageManager more often than necessary. Sized relative to available runtime memory.
 */
class IconCache(maxEntries: Int = 400) {

    private val cache = object : LruCache<String, Drawable>(maxEntries) {}

    fun get(key: String): Drawable? = cache.get(key)

    fun put(key: String, drawable: Drawable) {
        cache.put(key, drawable)
    }

    fun getOrPut(key: String, produce: () -> Drawable): Drawable {
        return cache.get(key) ?: produce().also { cache.put(key, it) }
    }

    fun clear() = cache.evictAll()
}
