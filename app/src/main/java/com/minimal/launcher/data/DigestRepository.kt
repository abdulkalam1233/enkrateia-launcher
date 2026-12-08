package com.minimal.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class DigestEntry(
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val postedAt: Long,
)

class DigestRepository(private val file: File) {

    private val mutex = Mutex()
    private val state = MutableStateFlow<List<DigestEntry>>(emptyList())
    private var loaded = false

    val entries: Flow<List<DigestEntry>> = state.onStart { mutex.withLock { ensureLoaded() } }

    suspend fun add(entry: DigestEntry) = mutex.withLock {
        ensureLoaded()
        persist((listOf(entry) + state.value).take(MAX_ENTRIES))
    }

    suspend fun clear() = mutex.withLock {
        loaded = true
        persist(emptyList())
    }

    private suspend fun ensureLoaded() {
        if (loaded) return
        state.value = withContext(Dispatchers.IO) {
            runCatching { json.decodeFromString(serializer, file.readText()) }.getOrDefault(emptyList())
        }
        loaded = true
    }

    private suspend fun persist(entries: List<DigestEntry>) {
        state.value = entries
        withContext(Dispatchers.IO) { file.writeText(json.encodeToString(serializer, entries)) }
    }

    private companion object {
        const val MAX_ENTRIES = 500
        val serializer = ListSerializer(DigestEntry.serializer())
        val json = Json { ignoreUnknownKeys = true }
    }
}
