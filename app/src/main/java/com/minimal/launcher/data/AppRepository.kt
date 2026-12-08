package com.minimal.launcher.data

import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserHandle
import com.minimal.launcher.domain.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn

class AppRepository(
    private val launcherApps: LauncherApps,
    private val ownPackageName: String,
) {

    val apps: Flow<List<InstalledApp>> = callbackFlow {
        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: UserHandle) { trySend(loadApps()) }
            override fun onPackageAdded(packageName: String, user: UserHandle) { trySend(loadApps()) }
            override fun onPackageChanged(packageName: String, user: UserHandle) { trySend(loadApps()) }
            override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) { trySend(loadApps()) }
            override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) { trySend(loadApps()) }
        }
        trySend(loadApps())
        launcherApps.registerCallback(callback)
        awaitClose { launcherApps.unregisterCallback(callback) }
    }.flowOn(Dispatchers.IO)

    private fun loadApps(): List<InstalledApp> =
        launcherApps.getActivityList(null, Process.myUserHandle())
            .filterNot { it.applicationInfo.packageName == ownPackageName }
            .map {
                InstalledApp(
                    packageName = it.componentName.packageName,
                    activityName = it.componentName.className,
                    systemLabel = it.label.toString(),
                )
            }
}
