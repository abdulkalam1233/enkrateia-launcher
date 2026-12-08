package com.minimal.launcher.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import com.minimal.launcher.domain.FocusPolicy
import com.minimal.launcher.domain.LauncherSettings
import java.time.LocalDateTime

class GrayscaleController(private val context: Context) {

    private val prefs = context.getSharedPreferences("grayscale", Context.MODE_PRIVATE)

    fun canControl(): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    fun sync(settings: LauncherSettings, now: LocalDateTime = LocalDateTime.now()) {
        if (!canControl()) return
        val wanted = settings.grayscaleEnabled || FocusPolicy.wantsGrayscale(settings.focusSchedules, now)
        val appliedByUs = prefs.getBoolean(KEY_APPLIED, false)
        when {
            wanted && !isOn() -> write(true)
            !wanted && appliedByUs && isOn() -> write(false)
        }
    }

    private fun isOn(): Boolean = Settings.Secure.getInt(context.contentResolver, DALTONIZER_ENABLED, 0) == 1

    private fun write(enabled: Boolean) {
        runCatching {
            Settings.Secure.putInt(context.contentResolver, DALTONIZER_MODE, MONOCHROMACY)
            Settings.Secure.putInt(context.contentResolver, DALTONIZER_ENABLED, if (enabled) 1 else 0)
            prefs.edit().putBoolean(KEY_APPLIED, enabled).apply()
        }
    }

    companion object {
        const val ADB_COMMAND = "adb shell pm grant com.minimal.launcher android.permission.WRITE_SECURE_SETTINGS"
        private const val DALTONIZER_ENABLED = "accessibility_display_daltonizer_enabled"
        private const val DALTONIZER_MODE = "accessibility_display_daltonizer"
        private const val MONOCHROMACY = 0
        private const val KEY_APPLIED = "applied_by_us"
    }
}
