package com.minimal.launcher.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.minimal.launcher.R
import com.minimal.launcher.domain.LauncherSettings
import com.minimal.launcher.domain.toShortText
import java.time.Duration
import java.time.LocalDate

class LimitNotifier(
    private val context: Context,
    private val usageRepository: UsageRepository,
) {
    private val prefs = context.getSharedPreferences("limit_notices", Context.MODE_PRIVATE)

    fun notifyExceeded(settings: LauncherSettings, labelFor: (String) -> String) {
        val manager = NotificationManagerCompat.from(context)
        if (settings.dailyLimitsMinutes.isEmpty() || !manager.areNotificationsEnabled()) return
        ensureChannel()
        val usage = usageRepository.usageOn(LocalDate.now())
        val today = LocalDate.now().toString()
        settings.dailyLimitsMinutes.forEach { (packageName, minutes) ->
            val used = usage[packageName] ?: Duration.ZERO
            val noticeKey = "$today|$packageName"
            if (used >= Duration.ofMinutes(minutes.toLong()) && !prefs.getBoolean(noticeKey, false)) {
                post(manager, packageName.hashCode(), labelFor(packageName), Duration.ofMinutes(minutes.toLong()))
                prefs.edit().putBoolean(noticeKey, true).apply()
            }
        }
    }

    @Suppress("MissingPermission")
    fun notifySessionOver(label: String, minutes: Int) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        ensureChannel()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(context.getString(R.string.session_over_title, label))
            .setContentText(context.getString(R.string.session_over_text, minutes))
            .setAutoCancel(true)
            .build()
        manager.notify(SESSION_NOTIFICATION_ID, notification)
    }

    @Suppress("MissingPermission")
    private fun post(manager: NotificationManagerCompat, id: Int, label: String, limit: Duration) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(context.getString(R.string.limit_reached_title, label))
            .setContentText(context.getString(R.string.limit_reached_text, limit.toShortText()))
            .setAutoCancel(true)
            .build()
        manager.notify(id, notification)
    }

    private fun ensureChannel() {
        val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.limits_channel), NotificationManager.IMPORTANCE_DEFAULT)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private companion object {
        const val CHANNEL_ID = "limits"
        const val SESSION_NOTIFICATION_ID = 7_001
    }
}
