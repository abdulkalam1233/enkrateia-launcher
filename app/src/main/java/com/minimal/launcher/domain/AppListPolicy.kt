package com.minimal.launcher.domain

object AppListPolicy {

    fun drawerApps(apps: List<InstalledApp>, settings: LauncherSettings, query: String): List<DisplayedApp> =
        apps.asSequence()
            .filterNot { it.key.value in settings.hidden }
            .map { display(it, settings) }
            .filter { matches(it.label, query) }
            .sortedBy { it.label.lowercase() }
            .toList()

    fun favouriteApps(apps: List<InstalledApp>, settings: LauncherSettings): List<DisplayedApp> {
        val byKey = apps.associateBy { it.key.value }
        return settings.favourites.mapNotNull { byKey[it] }.map { display(it, settings) }
    }

    fun hiddenApps(apps: List<InstalledApp>, settings: LauncherSettings): List<DisplayedApp> =
        apps.filter { it.key.value in settings.hidden }
            .map { display(it, settings) }
            .sortedBy { it.label.lowercase() }

    fun findApp(apps: List<InstalledApp>, settings: LauncherSettings, key: AppKey?): DisplayedApp? =
        key?.let { wanted -> apps.firstOrNull { it.key == wanted } }?.let { display(it, settings) }

    private fun display(app: InstalledApp, settings: LauncherSettings) = DisplayedApp(
        app = app,
        label = settings.renames[app.key.value] ?: app.systemLabel,
        isFavourite = settings.isFavourite(app.key),
    )

    private fun matches(label: String, query: String): Boolean {
        val trimmed = query.trim()
        return trimmed.isEmpty() || label.contains(trimmed, ignoreCase = true)
    }
}
