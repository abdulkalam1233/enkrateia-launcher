package com.minimal.launcher.domain

enum class ClockStyle { RING, PLAIN }

enum class ClockFormat { SYSTEM, TWELVE_HOUR, TWENTY_FOUR_HOUR }

enum class HomeAlignment { START, CENTER, END }

enum class HomeTextSize(val scale: Float) { SMALL(0.8f), MEDIUM(1f), LARGE(1.25f) }

data class HomeAppearance(
    val showClock: Boolean,
    val showDate: Boolean,
    val clockFormat: ClockFormat,
    val clockStyle: ClockStyle,
    val alignment: HomeAlignment,
    val textSize: HomeTextSize,
    val showSettingsButton: Boolean,
)

fun <T : Enum<T>> T.next(values: Array<T>): T = values[(ordinal + 1) % values.size]
