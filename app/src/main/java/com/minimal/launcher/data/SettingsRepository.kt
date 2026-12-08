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
        prefs[SETTINGS_KEY]?.let(::decode) ?: LauncherSettings()
    }

    suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        dataStore.edit { prefs ->
            val current = prefs[SETTINGS_KEY]?.let(::decode) ?: LauncherSettings()
            prefs[SETTINGS_KEY] = json.encodeToString(LauncherSettings.serializer(), transform(current))
        }
    }

    private fun decode(raw: String): LauncherSettings =
        runCatching { json.decodeFromString(LauncherSettings.serializer(), raw) }.getOrDefault(LauncherSettings())

    private companion object {
        val SETTINGS_KEY = stringPreferencesKey("launcher_settings")
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    }
}
