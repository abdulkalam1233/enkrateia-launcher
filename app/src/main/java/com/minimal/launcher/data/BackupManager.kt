package com.minimal.launcher.data

import android.content.Context
import android.net.Uri
import com.minimal.launcher.domain.LauncherSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(val schemaVersion: Int, val settings: LauncherSettings)

class BackupManager(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
) {
    suspend fun export(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val payload = BackupPayload(SCHEMA_VERSION, settingsRepository.settings.first())
            context.contentResolver.openOutputStream(uri, "wt")?.use {
                it.write(json.encodeToString(BackupPayload.serializer(), payload).toByteArray())
            } ?: error("Cannot open backup file")
        }.isSuccess
    }

    suspend fun restore(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() }
                ?: error("Cannot open backup file")
            val payload = json.decodeFromString(BackupPayload.serializer(), text)
            require(payload.schemaVersion <= SCHEMA_VERSION) { "Backup is from a newer version" }
            settingsRepository.update { payload.settings.copy(onboardingDone = true) }
        }.isSuccess
    }

    private companion object {
        const val SCHEMA_VERSION = 1
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }
    }
}
