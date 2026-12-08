package com.minimal.launcher.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract.Instances

data class CalendarEvent(val title: String, val beginMillis: Long)

class CalendarRepository(private val context: Context) {

    fun hasPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    fun nextEvent(now: Long = System.currentTimeMillis()): CalendarEvent? {
        if (!hasPermission()) return null
        val uri = Instances.CONTENT_URI.buildUpon().also {
            ContentUris.appendId(it, now)
            ContentUris.appendId(it, now + DAY_MILLIS)
        }.build()
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(Instances.TITLE, Instances.BEGIN),
                "${Instances.ALL_DAY} = 0 AND ${Instances.END} > ?",
                arrayOf(now.toString()),
                "${Instances.BEGIN} ASC",
            )?.use { cursor ->
                if (cursor.moveToFirst()) CalendarEvent(cursor.getString(0).orEmpty(), cursor.getLong(1)) else null
            }
        }.getOrNull()
    }

    private companion object {
        const val DAY_MILLIS = 24 * 60 * 60 * 1000L
    }
}
