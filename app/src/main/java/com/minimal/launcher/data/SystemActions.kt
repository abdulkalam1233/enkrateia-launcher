package com.minimal.launcher.data

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Process
import android.provider.MediaStore
import android.provider.Settings
import com.minimal.launcher.domain.InstalledApp

class SystemActions(
    private val context: Context,
    private val launcherApps: LauncherApps,
) {

    fun launch(app: InstalledApp) {
        launcherApps.startMainActivity(app.component(), Process.myUserHandle(), null, null)
    }

    fun quickAppPackage(app: QuickApp): String? = app.intent().resolveActivity(context.packageManager)?.packageName

    fun openQuickApp(app: QuickApp): Boolean =
        runCatching { context.startActivity(app.intent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess

    fun openAppInfo(app: InstalledApp) {
        launcherApps.startAppDetailsActivity(app.component(), Process.myUserHandle(), null, null)
    }

    fun uninstall(app: InstalledApp) {
        val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openDefaultLauncherSettings() {
        context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    @SuppressLint("WrongConstant")
    fun expandNotificationShade(): Boolean = runCatching {
        val statusBarService = context.getSystemService("statusbar")
        Class.forName("android.app.StatusBarManager")
            .getMethod("expandNotificationsPanel")
            .invoke(statusBarService)
    }.isSuccess

    private fun InstalledApp.component() = ComponentName(packageName, activityName)
}

enum class QuickApp(val intent: () -> Intent) {
    CAMERA({ Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA) }),
    CALCULATOR({ Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR) }),
}
