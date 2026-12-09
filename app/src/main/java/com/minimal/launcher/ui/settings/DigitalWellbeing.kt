package com.minimal.launcher.ui.settings

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings

fun openDigitalWellbeing(context: Context) {
    startFirstAvailable(
        context,
        listOfNotNull(
            Intent().setComponent(ComponentName(GOOGLE_WELLBEING, GOOGLE_WELLBEING_SETTINGS)),
            context.packageManager.getLaunchIntentForPackage(SAMSUNG_WELLBEING),
            Intent(COLOR_CORRECTION_ACTION),
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
        ),
    )
}

private const val GOOGLE_WELLBEING = "com.google.android.apps.wellbeing"
private const val GOOGLE_WELLBEING_SETTINGS = "com.google.android.apps.wellbeing.settings.TopLevelSettingsActivity"
private const val SAMSUNG_WELLBEING = "com.samsung.android.forest"
private const val COLOR_CORRECTION_ACTION = "com.android.settings.ACCESSIBILITY_COLOR_SPACE_SETTINGS"
