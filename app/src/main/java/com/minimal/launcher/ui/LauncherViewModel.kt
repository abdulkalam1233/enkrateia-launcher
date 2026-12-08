package com.minimal.launcher.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.minimal.launcher.AppContainer
import com.minimal.launcher.data.AppRepository
import com.minimal.launcher.data.SettingsRepository
import com.minimal.launcher.data.SystemActions
import com.minimal.launcher.domain.AppListPolicy
import com.minimal.launcher.domain.DisplayedApp
import com.minimal.launcher.domain.LauncherSettings
import com.minimal.launcher.domain.SwipeDirection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LauncherUiState(
    val favourites: List<DisplayedApp> = emptyList(),
    val drawerApps: List<DisplayedApp> = emptyList(),
    val allApps: List<DisplayedApp> = emptyList(),
    val hiddenApps: List<DisplayedApp> = emptyList(),
    val swipeLeftApp: DisplayedApp? = null,
    val swipeRightApp: DisplayedApp? = null,
    val query: String = "",
)

class LauncherViewModel(
    appRepository: AppRepository,
    private val settingsRepository: SettingsRepository,
    private val systemActions: SystemActions,
) : ViewModel() {

    private val query = MutableStateFlow("")

    val state: StateFlow<LauncherUiState> = combine(
        appRepository.apps,
        settingsRepository.settings,
        query,
    ) { apps, settings, currentQuery ->
        LauncherUiState(
            favourites = AppListPolicy.favouriteApps(apps, settings),
            drawerApps = AppListPolicy.drawerApps(apps, settings, currentQuery),
            allApps = AppListPolicy.drawerApps(apps, settings, ""),
            hiddenApps = AppListPolicy.hiddenApps(apps, settings),
            swipeLeftApp = AppListPolicy.findApp(apps, settings, settings.swipeApp(SwipeDirection.LEFT)),
            swipeRightApp = AppListPolicy.findApp(apps, settings, settings.swipeApp(SwipeDirection.RIGHT)),
            query = currentQuery,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LauncherUiState())

    fun onQueryChange(value: String) = query.update { value }

    fun clearQuery() = query.update { "" }

    fun launch(app: DisplayedApp) = systemActions.launch(app.app)

    fun launchSwipeApp(direction: SwipeDirection) {
        val app = when (direction) {
            SwipeDirection.LEFT -> state.value.swipeLeftApp
            SwipeDirection.RIGHT -> state.value.swipeRightApp
        }
        app?.let(::launch)
    }

    fun openAppInfo(app: DisplayedApp) = systemActions.openAppInfo(app.app)

    fun uninstall(app: DisplayedApp) = systemActions.uninstall(app.app)

    fun expandNotificationShade() = systemActions.expandNotificationShade()

    fun openDefaultLauncherSettings() = systemActions.openDefaultLauncherSettings()

    fun toggleFavourite(app: DisplayedApp) = edit { it.toggleFavourite(app.key) }

    fun hide(app: DisplayedApp) = edit { it.hide(app.key) }

    fun unhide(app: DisplayedApp) = edit { it.unhide(app.key) }

    fun rename(app: DisplayedApp, label: String) = edit { it.rename(app.key, label) }

    fun setSwipeApp(direction: SwipeDirection, app: DisplayedApp?) = edit { it.withSwipeApp(direction, app?.key) }

    private fun edit(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch { settingsRepository.update(transform) }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LauncherViewModel(container.appRepository, container.settingsRepository, container.systemActions) as T
    }
}
