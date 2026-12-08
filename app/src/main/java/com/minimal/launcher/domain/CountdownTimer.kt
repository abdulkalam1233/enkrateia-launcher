package com.minimal.launcher.domain

data class CountdownTimer(
    val durationMillis: Long = 5 * 60_000L,
    val remainingWhenPausedMillis: Long? = null,
    val endsAtMillis: Long? = null,
) {
    val isRunning get() = endsAtMillis != null
    val isIdle get() = !isRunning && remainingWhenPausedMillis == null

    fun remaining(now: Long): Long = when {
        endsAtMillis != null -> (endsAtMillis - now).coerceAtLeast(0)
        remainingWhenPausedMillis != null -> remainingWhenPausedMillis
        else -> durationMillis
    }

    fun start(now: Long) = if (isRunning) this else copy(endsAtMillis = now + remaining(now), remainingWhenPausedMillis = null)

    fun pause(now: Long) = if (!isRunning) this else copy(remainingWhenPausedMillis = remaining(now), endsAtMillis = null)

    fun reset() = CountdownTimer(durationMillis = durationMillis)

    fun withDuration(millis: Long) = CountdownTimer(durationMillis = millis.coerceIn(MIN_MILLIS, MAX_MILLIS))

    fun adjust(deltaMillis: Long) = if (isIdle) withDuration(durationMillis + deltaMillis) else this

    companion object {
        const val MIN_MILLIS = 60_000L
        const val MAX_MILLIS = 180 * 60_000L
    }
}

fun formatCountdown(millis: Long): String {
    val totalSeconds = (millis + 999) / 1_000
    val hours = totalSeconds / 3_600
    val minutes = (totalSeconds / 60) % 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%02d:%02d".format(minutes, seconds)
}
