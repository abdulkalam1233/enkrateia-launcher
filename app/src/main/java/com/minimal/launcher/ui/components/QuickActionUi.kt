package com.minimal.launcher.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.minimal.launcher.R
import com.minimal.launcher.domain.QuickAction

@DrawableRes
fun QuickAction.icon(): Int = when (this) {
    QuickAction.CAMERA -> R.drawable.ic_camera
    QuickAction.FLASHLIGHT -> R.drawable.ic_flashlight
    QuickAction.STOPWATCH -> R.drawable.ic_stopwatch
    QuickAction.TIMER -> R.drawable.ic_timer
    QuickAction.PHONE -> R.drawable.ic_phone
    QuickAction.ALARMS -> R.drawable.ic_alarm
}

@StringRes
fun QuickAction.label(): Int = when (this) {
    QuickAction.CAMERA -> R.string.camera
    QuickAction.FLASHLIGHT -> R.string.flashlight
    QuickAction.STOPWATCH -> R.string.stopwatch
    QuickAction.TIMER -> R.string.timer
    QuickAction.PHONE -> R.string.phone
    QuickAction.ALARMS -> R.string.alarms
}
