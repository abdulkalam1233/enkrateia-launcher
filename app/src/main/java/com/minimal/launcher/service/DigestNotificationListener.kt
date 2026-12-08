package com.minimal.launcher.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.minimal.launcher.MinimalApp
import com.minimal.launcher.data.DigestEntry
import com.minimal.launcher.domain.LauncherSettings
import com.minimal.launcher.domain.NotificationFilterPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class DigestNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val container get() = (application as MinimalApp).container

    @Volatile
    private var settings = LauncherSettings()

    override fun onListenerConnected() {
        scope.launch { container.settingsRepository.settings.collect { settings = it } }
    }

    override fun onListenerDisconnected() {
        scope.coroutineContext.cancelChildren()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (isExempt(sbn)) return
        if (!NotificationFilterPolicy.shouldSilence(sbn.packageName, settings, LocalDateTime.now())) return
        cancelNotification(sbn.key)
        if (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val extras = sbn.notification.extras
        val entry = DigestEntry(
            packageName = sbn.packageName,
            appLabel = container.labelFor(sbn.packageName),
            title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty(),
            text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty(),
            postedAt = sbn.postTime,
        )
        scope.launch { container.digestRepository.add(entry) }
    }

    private fun isExempt(sbn: StatusBarNotification): Boolean =
        sbn.isOngoing ||
            !sbn.isClearable ||
            sbn.packageName == packageName ||
            sbn.notification.category in EXEMPT_CATEGORIES

    private companion object {
        val EXEMPT_CATEGORIES = setOf(
            Notification.CATEGORY_CALL,
            Notification.CATEGORY_ALARM,
            Notification.CATEGORY_NAVIGATION,
        )
    }
}
