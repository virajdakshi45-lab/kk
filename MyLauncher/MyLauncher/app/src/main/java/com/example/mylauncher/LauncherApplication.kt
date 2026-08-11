package com.example.mylauncher

import android.app.Application
import com.example.mylauncher.data.AppRepository
import com.example.mylauncher.data.LayoutRepository
import com.example.mylauncher.data.SettingsRepository

/**
 * Holds process-wide singletons. Deliberately simple (no DI framework) to keep the
 * project easy to read and build without extra plugin setup - appropriate for a
 * launcher this size.
 */
class LauncherApplication : Application() {

    lateinit var appRepository: AppRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var layoutRepository: LayoutRepository
        private set

    override fun onCreate() {
        super.onCreate()
        appRepository = AppRepository(this)
        settingsRepository = SettingsRepository(this)
        layoutRepository = LayoutRepository(this)
        appRepository.start()
    }
}
