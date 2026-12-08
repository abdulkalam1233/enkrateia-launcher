package com.minimal.launcher.data

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import com.minimal.launcher.service.GuardAccessibilityService

class AccessibilityKeeper(private val context: Context) {

    private val component = ComponentName(context, GuardAccessibilityService::class.java).flattenToString()

    fun ensureEnabled(): Boolean {
        if (!canWriteSecureSettings()) return false
        val resolver = context.contentResolver
        val enabled = Settings.Secure.getString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        val services = enabled.split(':').filter { it.isNotBlank() }
        if (component in services) return true
        return runCatching {
            Settings.Secure.putString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, (services + component).joinToString(":"))
            Settings.Secure.putInt(resolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
        }.isSuccess
    }

    private fun canWriteSecureSettings() =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
}
