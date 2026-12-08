package com.minimal.launcher

import android.content.Context
import android.content.pm.LauncherApps
import androidx.datastore.preferences.preferencesDataStore
import com.minimal.launcher.data.AppRepository
import com.minimal.launcher.data.SettingsRepository
import com.minimal.launcher.data.SystemActions

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

class AppContainer(context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    val appRepository = AppRepository(launcherApps, context.packageName)
    val settingsRepository = SettingsRepository(context.settingsDataStore)
    val systemActions = SystemActions(context, launcherApps)
}
