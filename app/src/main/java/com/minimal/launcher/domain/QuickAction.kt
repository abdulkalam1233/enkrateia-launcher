package com.minimal.launcher.domain

enum class QuickAction {
    CAMERA,
    FLASHLIGHT,
    STOPWATCH,
    TIMER,
    PHONE,
    ALARMS,
}

val DEFAULT_QUICK_ACTIONS = listOf(QuickAction.CAMERA, QuickAction.FLASHLIGHT, QuickAction.STOPWATCH)

fun List<QuickAction>.toggle(action: QuickAction) = if (action in this) this - action else this + action

fun List<QuickAction>.move(action: QuickAction, offset: Int): List<QuickAction> {
    val from = indexOf(action)
    val to = from + offset
    if (from < 0 || to !in indices) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}
