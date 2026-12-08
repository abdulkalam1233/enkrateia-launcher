package com.minimal.launcher.domain

@JvmInline
value class AppKey(val value: String) {
    companion object {
        fun of(packageName: String, activityName: String) = AppKey("$packageName/$activityName")
    }
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val systemLabel: String,
) {
    val key: AppKey get() = AppKey.of(packageName, activityName)
}

data class DisplayedApp(
    val app: InstalledApp,
    val label: String,
    val isFavourite: Boolean,
) {
    val key: AppKey get() = app.key
}
