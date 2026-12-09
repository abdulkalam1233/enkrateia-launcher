package com.minimal.launcher.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings

class LegacyGrayscaleCleanup(private val context: Context) {

    fun run() {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_APPLIED, false) && canWriteSecureSettings()) {
            runCatching { Settings.Secure.putInt(context.contentResolver, DALTONIZER_ENABLED, 0) }
        }
        context.deleteSharedPreferences(PREFS_NAME)
    }

    private fun canWriteSecureSettings() =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    private companion object {
        const val PREFS_NAME = "grayscale"
        const val KEY_APPLIED = "applied_by_us"
        const val DALTONIZER_ENABLED = "accessibility_display_daltonizer_enabled"
    }
}
