package com.minimal.launcher.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings

class PrivateDnsController(private val context: Context) {

    private val resolver get() = context.contentResolver

    fun canControl(): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    fun enable(host: String): Boolean = runCatching {
        Settings.Global.putString(resolver, SPECIFIER, host)
        Settings.Global.putString(resolver, MODE, MODE_HOSTNAME)
    }.isSuccess

    fun disable(host: String?): Boolean = runCatching {
        if (host != null && Settings.Global.getString(resolver, SPECIFIER) == host) {
            Settings.Global.putString(resolver, MODE, MODE_AUTOMATIC)
        }
    }.isSuccess

    private companion object {
        const val MODE = "private_dns_mode"
        const val SPECIFIER = "private_dns_specifier"
        const val MODE_HOSTNAME = "hostname"
        const val MODE_AUTOMATIC = "opportunistic"
    }
}
