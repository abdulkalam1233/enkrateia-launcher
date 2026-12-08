package com.minimal.launcher.domain

import kotlinx.serialization.Serializable
import java.time.Duration
import java.time.LocalDateTime

@Serializable
data class WaterReminderSettings(
    val enabled: Boolean = false,
    val intervalMinutes: Int = 60,
    val activeHours: ActiveHours = ActiveHours.DAYTIME,
) {
    fun isDue(now: LocalDateTime, lastReminder: LocalDateTime?): Boolean =
        enabled &&
            now.hour in activeHours.startHour until activeHours.endHour &&
            (lastReminder == null || Duration.between(lastReminder, now) >= Duration.ofMinutes(intervalMinutes.toLong() - GRACE_MINUTES))

    fun nextInterval() = copy(intervalMinutes = INTERVALS.firstOrNull { it > intervalMinutes } ?: INTERVALS.first())

    fun nextActiveHours() = copy(activeHours = ActiveHours.entries[(activeHours.ordinal + 1) % ActiveHours.entries.size])

    private companion object {
        val INTERVALS = listOf(30, 45, 60, 90, 120)
        const val GRACE_MINUTES = 5
    }
}

enum class ActiveHours(val startHour: Int, val endHour: Int) {
    DAYTIME(9, 21),
    EARLY(7, 20),
    LONG(8, 23),
}
