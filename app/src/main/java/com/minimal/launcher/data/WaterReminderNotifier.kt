package com.minimal.launcher.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.minimal.launcher.R
import com.minimal.launcher.domain.WaterReminderSettings
import java.time.LocalDateTime

class WaterReminderNotifier(private val context: Context) {

    private val prefs = context.getSharedPreferences("water_reminder", Context.MODE_PRIVATE)

    fun remindIfDue(settings: WaterReminderSettings, now: LocalDateTime = LocalDateTime.now()) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled() || !settings.isDue(now, lastReminder())) return
        post(manager)
        prefs.edit().putString(LAST_KEY, now.toString()).apply()
    }

    private fun lastReminder(): LocalDateTime? =
        prefs.getString(LAST_KEY, null)?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }

    @Suppress("MissingPermission")
    private fun post(manager: NotificationManagerCompat) {
        val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.water_channel), NotificationManager.IMPORTANCE_DEFAULT)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water)
            .setContentTitle(context.getString(R.string.water_title))
            .setContentText(context.getString(R.string.water_text))
            .setAutoCancel(true)
            .setTimeoutAfter(TIMEOUT_MILLIS)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        const val CHANNEL_ID = "water"
        const val LAST_KEY = "last"
        const val NOTIFICATION_ID = 7_101
        const val TIMEOUT_MILLIS = 30 * 60 * 1000L
    }
}
