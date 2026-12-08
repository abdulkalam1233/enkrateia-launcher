package com.minimal.launcher.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.minimal.launcher.domain.LauncherSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    val settings: Flow<LauncherSettings> = dataStore.data.map { prefs ->
        decode(prefs[SETTINGS_KEY])
    }

    suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        dataStore.edit { prefs ->
            val current = decode(prefs[SETTINGS_KEY])
            prefs[SETTINGS_KEY] = json.encodeToString(LauncherSettings.serializer(), transform(current))
        }
    }

    private fun decode(raw: String?): LauncherSettings {
        val stored = raw?.let { runCatching { json.decodeFromString(LauncherSettings.serializer(), it) }.getOrNull() }
        val settings = stored ?: LauncherSettings()
        return settings.copy(lockWallpaper = settings.lockWallpaper.withCurrentDefaultQuotes())
    }

    private companion object {
        val SETTINGS_KEY = stringPreferencesKey("launcher_settings")
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    }
}
