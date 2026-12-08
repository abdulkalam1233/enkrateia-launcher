package com.minimal.launcher.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import com.minimal.launcher.domain.UsageEvent
import com.minimal.launcher.domain.UsageEventKind
import com.minimal.launcher.domain.UsageCalculator
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

class UsageRepository(private val context: Context) {

    private val usageStats = context.getSystemService(UsageStatsManager::class.java)

    fun hasAccess(): Boolean {
        val appOps = context.getSystemService(AppOpsManager::class.java)
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun usageOn(date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Map<String, Duration> {
        if (!hasAccess()) return emptyMap()
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = minOf(date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli(), System.currentTimeMillis())
        return UsageCalculator.foregroundTime(readEvents(start, end), start, end)
            .filterKeys { it != context.packageName && isInstalled(it) }
    }

    private fun isInstalled(packageName: String): Boolean =
        runCatching { context.packageManager.getApplicationInfo(packageName, 0) }.isSuccess

    fun usedToday(packageName: String): Duration = usageOn(LocalDate.now())[packageName] ?: Duration.ZERO

    fun totalToday(): Duration = usageOn(LocalDate.now()).values.fold(Duration.ZERO, Duration::plus)

    @Suppress("DEPRECATION")
    private fun readEvents(start: Long, end: Long): List<UsageEvent> {
        val events = usageStats.queryEvents(start, end)
        val event = UsageEvents.Event()
        val result = mutableListOf<UsageEvent>()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val kind = when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> UsageEventKind.APP_RESUMED
                UsageEvents.Event.MOVE_TO_BACKGROUND -> UsageEventKind.APP_PAUSED
                UsageEvents.Event.SCREEN_NON_INTERACTIVE, UsageEvents.Event.KEYGUARD_SHOWN, DEVICE_SHUTDOWN -> UsageEventKind.SCREEN_OFF
                else -> null
            }
            kind?.let { result += UsageEvent(it, event.packageName, event.timeStamp) }
        }
        return result
    }

    private companion object {
        const val DEVICE_SHUTDOWN = 26
    }
}
