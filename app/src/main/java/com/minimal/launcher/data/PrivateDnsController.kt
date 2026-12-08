package com.minimal.launcher.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings

class PrivateDnsController(private val context: Context) {

    fun canControl(): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    fun apply(enabled: Boolean): Boolean = runCatching {
        val resolver = context.contentResolver
        if (enabled) {
            Settings.Global.putString(resolver, MODE, MODE_HOSTNAME)
            Settings.Global.putString(resolver, SPECIFIER, AD_BLOCK_HOST)
        } else if (Settings.Global.getString(resolver, SPECIFIER) == AD_BLOCK_HOST) {
            Settings.Global.putString(resolver, MODE, MODE_AUTOMATIC)
        }
    }.isSuccess

    companion object {
        const val AD_BLOCK_HOST = "dns.adguard-dns.com"
        private const val MODE = "private_dns_mode"
        private const val SPECIFIER = "private_dns_specifier"
        private const val MODE_HOSTNAME = "hostname"
        private const val MODE_AUTOMATIC = "opportunistic"
    }
}
