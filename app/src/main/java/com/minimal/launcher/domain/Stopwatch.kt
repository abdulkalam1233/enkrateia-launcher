package com.minimal.launcher.domain

data class Stopwatch(
    val accumulatedMillis: Long = 0,
    val startedAtMillis: Long? = null,
    val laps: List<Long> = emptyList(),
) {
    val isRunning get() = startedAtMillis != null
    val isReset get() = !isRunning && accumulatedMillis == 0L

    fun elapsed(now: Long) = accumulatedMillis + (startedAtMillis?.let { now - it } ?: 0)

    fun start(now: Long) = if (isRunning) this else copy(startedAtMillis = now)

    fun pause(now: Long) = if (!isRunning) this else copy(accumulatedMillis = elapsed(now), startedAtMillis = null)

    fun lap(now: Long) = if (!isRunning) this else copy(laps = laps + elapsed(now))

    fun reset() = Stopwatch()
}

fun formatStopwatch(millis: Long): String {
    val hundredths = (millis / 10) % 100
    val seconds = (millis / 1_000) % 60
    val minutes = (millis / 60_000) % 60
    val hours = millis / 3_600_000
    return if (hours > 0) "%d:%02d:%02d.%02d".format(hours, minutes, seconds, hundredths)
    else "%02d:%02d.%02d".format(minutes, seconds, hundredths)
}
