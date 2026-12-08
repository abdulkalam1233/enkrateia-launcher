package com.minimal.launcher.data

import com.minimal.launcher.domain.AppSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

class SessionTracker(private val clock: () -> Long = System::currentTimeMillis) {
    private val sessionState = MutableStateFlow<AppSession?>(null)
    private val overrides = ConcurrentHashMap<String, Long>()

    val session: StateFlow<AppSession?> = sessionState.asStateFlow()

    fun start(packageName: String, minutes: Int) {
        sessionState.value = AppSession(packageName, minutes, clock() + minutes * MINUTE_MILLIS)
    }

    fun end() {
        sessionState.value = null
    }

    fun allowTemporarily(packageName: String) {
        overrides[packageName] = clock() + OVERRIDE_MILLIS
    }

    fun isAllowedTemporarily(packageName: String) = (overrides[packageName] ?: 0L) > clock()

    private companion object {
        const val MINUTE_MILLIS = 60_000L
        const val OVERRIDE_MILLIS = 15 * MINUTE_MILLIS
    }
}
