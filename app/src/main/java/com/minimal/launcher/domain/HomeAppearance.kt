package com.minimal.launcher.domain

enum class ClockStyle { RING, PLAIN }

enum class ClockFormat { SYSTEM, TWELVE_HOUR, TWENTY_FOUR_HOUR }

enum class HomeTextSize(val scale: Float) { SMALL(0.8f), MEDIUM(1f), LARGE(1.25f) }

data class HomeAppearance(
    val showClock: Boolean,
    val showDate: Boolean,
    val clockFormat: ClockFormat,
    val clockStyle: ClockStyle,
    val textSize: HomeTextSize,
    val showSettingsButton: Boolean,
    val showCameraButton: Boolean = true,
    val showStopwatchButton: Boolean = true,
    val showCalculatorButton: Boolean = true,
)

fun <T : Enum<T>> T.next(values: Array<T>): T = values[(ordinal + 1) % values.size]
