package com.minimal.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import com.minimal.launcher.service.GuardAccessibilityService

data class PermissionStatus(
    val isDefaultLauncher: Boolean = false,
    val hasUsageAccess: Boolean = false,
    val hasNotificationAccess: Boolean = false,
    val canPostNotifications: Boolean = false,
    val canControlGrayscale: Boolean = false,
    val hasCalendar: Boolean = false,
    val hasAccessibility: Boolean = false,
)

class PermissionChecker(
    private val context: Context,
    private val usageRepository: UsageRepository,
    private val grayscaleController: GrayscaleController,
    private val calendarRepository: CalendarRepository,
) {
    fun status() = PermissionStatus(
        isDefaultLauncher = isDefaultLauncher(),
        hasUsageAccess = usageRepository.hasAccess(),
        hasNotificationAccess = context.packageName in NotificationManagerCompat.getEnabledListenerPackages(context),
        canPostNotifications = NotificationManagerCompat.from(context).areNotificationsEnabled(),
        canControlGrayscale = grayscaleController.canControl(),
        hasCalendar = calendarRepository.hasPermission(),
        hasAccessibility = isGuardServiceEnabled(),
    )

    fun openUsageAccessSettings() = open(Settings.ACTION_USAGE_ACCESS_SETTINGS)

    fun openNotificationAccessSettings() = open(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)

    fun openAccessibilitySettings() = open(Settings.ACTION_ACCESSIBILITY_SETTINGS)

    private fun isGuardServiceEnabled(): Boolean {
        val component = ComponentName(context, GuardAccessibilityService::class.java).flattenToString()
        val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        return enabled.split(':').any { it.equals(component, ignoreCase = true) }
    }

    private fun isDefaultLauncher(): Boolean {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return context.packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName == context.packageName
    }

    private fun open(action: String) {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
