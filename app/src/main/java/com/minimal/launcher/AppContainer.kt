package com.minimal.launcher

import android.content.Context
import android.content.pm.LauncherApps
import androidx.datastore.preferences.preferencesDataStore
import com.minimal.launcher.data.AccessibilityKeeper
import com.minimal.launcher.data.AppRepository
import com.minimal.launcher.data.BackupManager
import com.minimal.launcher.data.CalendarRepository
import com.minimal.launcher.data.DigestRepository
import com.minimal.launcher.data.GrayscaleController
import com.minimal.launcher.data.LimitNotifier
import com.minimal.launcher.data.WaterReminderNotifier
import com.minimal.launcher.data.LockWallpaperApplier
import com.minimal.launcher.data.PermissionChecker
import com.minimal.launcher.data.PrivateDnsController
import com.minimal.launcher.data.SessionTracker
import com.minimal.launcher.data.SettingsRepository
import com.minimal.launcher.data.SystemActions
import com.minimal.launcher.data.UsageRepository
import com.minimal.launcher.data.WeatherRepository
import java.io.File
import com.minimal.launcher.domain.Stopwatch
import com.minimal.launcher.domain.CountdownTimer
import com.minimal.launcher.data.TimerAlarm
import com.minimal.launcher.data.TorchController
import kotlinx.coroutines.flow.MutableStateFlow

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

class AppContainer(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    val appRepository = AppRepository(launcherApps, context.packageName)
    val settingsRepository = SettingsRepository(context.settingsDataStore)
    val systemActions = SystemActions(context, launcherApps)
    val usageRepository = UsageRepository(context)
    val grayscaleController = GrayscaleController(context)
    val digestRepository = DigestRepository(File(context.filesDir, "notification_digest.json"))
    val weatherRepository = WeatherRepository()
    val calendarRepository = CalendarRepository(context)
    val lockWallpaperApplier = LockWallpaperApplier(context, usageRepository)
    val limitNotifier = LimitNotifier(context, usageRepository)
    val waterReminder = WaterReminderNotifier(context)
    val accessibilityKeeper = AccessibilityKeeper(context)
    val stopwatch = MutableStateFlow(Stopwatch())
    val timer = MutableStateFlow(CountdownTimer())
    val timerAlarm = TimerAlarm(context)
    val torch = TorchController(context)
    val backupManager = BackupManager(context, settingsRepository)
    val permissionChecker = PermissionChecker(context, usageRepository, grayscaleController, calendarRepository)
    val sessionTracker = SessionTracker()
    val privateDnsController = PrivateDnsController(context)

    @Suppress("DEPRECATION")
    fun labelFor(packageName: String): String = runCatching {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
    }.getOrDefault(packageName)
}
