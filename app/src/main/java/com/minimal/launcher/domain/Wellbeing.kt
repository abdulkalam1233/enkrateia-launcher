package com.minimal.launcher.domain

import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime

@Serializable
data class FocusSchedule(
    val id: String,
    val name: String,
    val days: Set<Int> = DayOfWeek.values().map { it.value }.toSet(),
    val startMinute: Int = 9 * 60,
    val endMinute: Int = 17 * 60,
    val blockedPackages: Set<String> = emptySet(),
    val silenceNotifications: Boolean = true,
    val grayscale: Boolean = false,
) {
    fun isActiveAt(time: LocalDateTime): Boolean {
        val minute = time.hour * 60 + time.minute
        val today = time.dayOfWeek.value
        val yesterday = time.dayOfWeek.minus(1).value
        return if (startMinute <= endMinute) {
            today in days && minute >= startMinute && minute < endMinute
        } else {
            (today in days && minute >= startMinute) || (yesterday in days && minute < endMinute)
        }
    }
}

object FocusPolicy {
    fun activeSchedules(schedules: List<FocusSchedule>, now: LocalDateTime) = schedules.filter { it.isActiveAt(now) }

    fun blockingSchedule(packageName: String, schedules: List<FocusSchedule>, now: LocalDateTime) =
        activeSchedules(schedules, now).firstOrNull { packageName in it.blockedPackages }

    fun silencesNotifications(schedules: List<FocusSchedule>, now: LocalDateTime) =
        activeSchedules(schedules, now).any { it.silenceNotifications }

    fun wantsGrayscale(schedules: List<FocusSchedule>, now: LocalDateTime) =
        activeSchedules(schedules, now).any { it.grayscale }
}

sealed interface LaunchDecision {
    data object Allow : LaunchDecision
    data class Pause(val seconds: Int, val askDuration: Boolean) : LaunchDecision
    data class LimitReached(val used: Duration, val limit: Duration) : LaunchDecision
    data class FocusBlocked(val scheduleName: String) : LaunchDecision
}

object LaunchGate {
    fun decide(packageName: String, settings: LauncherSettings, usedToday: Duration, now: LocalDateTime): LaunchDecision {
        FocusPolicy.blockingSchedule(packageName, settings.focusSchedules, now)?.let {
            return LaunchDecision.FocusBlocked(it.name)
        }
        settings.dailyLimitsMinutes[packageName]?.let { minutes ->
            val limit = Duration.ofMinutes(minutes.toLong())
            if (usedToday >= limit) return LaunchDecision.LimitReached(usedToday, limit)
        }
        val pauseSeconds = if (packageName in settings.mindfulDelayPackages) settings.mindfulDelaySeconds else 0
        val askDuration = packageName in settings.sessionTimerPackages
        if (pauseSeconds > 0 || askDuration) return LaunchDecision.Pause(pauseSeconds, askDuration)
        return LaunchDecision.Allow
    }

    fun blocksOutsideLauncher(decision: LaunchDecision) =
        decision is LaunchDecision.LimitReached || decision is LaunchDecision.FocusBlocked
}

object NotificationFilterPolicy {
    fun shouldSilence(packageName: String, settings: LauncherSettings, now: LocalDateTime): Boolean {
        if (packageName in settings.notificationAllowlist) return false
        return settings.notificationFilterEnabled || FocusPolicy.silencesNotifications(settings.focusSchedules, now)
    }
}

data class ForegroundEvent(
    val packageName: String,
    val className: String,
    val isForeground: Boolean,
    val timeMillis: Long,
)

object UsageCalculator {
    fun foregroundTime(events: List<ForegroundEvent>, startMillis: Long, endMillis: Long): Map<String, Duration> {
        val totals = mutableMapOf<String, Long>()
        val openedAt = mutableMapOf<String, Long>()
        val seen = mutableSetOf<String>()
        events.sortedBy { it.timeMillis }.forEach { event ->
            val activity = "${event.packageName}/${event.className}"
            if (event.isForeground) {
                openedAt[activity] = event.timeMillis
            } else {
                val from = openedAt.remove(activity) ?: startMillis.takeIf { activity !in seen }
                from?.let { totals.merge(event.packageName, event.timeMillis - it, Long::plus) }
            }
            seen += activity
        }
        openedAt.forEach { (activity, from) ->
            totals.merge(activity.substringBefore('/'), endMillis - from, Long::plus)
        }
        return totals.filterValues { it > 0 }.mapValues { Duration.ofMillis(it.value) }
    }
}

fun Duration.toShortText(): String {
    val hours = toHours()
    val minutes = toMinutes() % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

object WeatherDescription {
    fun of(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2, 3 -> "Cloudy"
        45, 48 -> "Fog"
        in 51..57 -> "Drizzle"
        in 61..67 -> "Rain"
        in 71..77 -> "Snow"
        in 80..82 -> "Showers"
        85, 86 -> "Snow showers"
        in 95..99 -> "Storm"
        else -> ""
    }
}
