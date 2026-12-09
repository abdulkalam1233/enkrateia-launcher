package com.minimal.launcher.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.minimal.launcher.AppContainer
import com.minimal.launcher.domain.AppListPolicy
import com.minimal.launcher.domain.DisplayedApp
import com.minimal.launcher.domain.LaunchDecision
import com.minimal.launcher.domain.LaunchGate
import com.minimal.launcher.domain.LauncherSettings
import com.minimal.launcher.domain.SwipeDirection
import com.minimal.launcher.domain.QuickAction
import com.minimal.launcher.service.GuardAccessibilityService
import com.minimal.launcher.domain.TodayTasks
import com.minimal.launcher.domain.Weather
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

data class LauncherUiState(
    val favourites: List<DisplayedApp> = emptyList(),
    val drawerApps: List<DisplayedApp> = emptyList(),
    val query: String = "",
    val settings: LauncherSettings = LauncherSettings(),
    val loaded: Boolean = false,
)

data class HomeWidgets(val weather: Weather? = null, val nextEvent: String? = null)

data class GateRequest(val app: DisplayedApp, val decision: LaunchDecision)

class LauncherViewModel(private val container: AppContainer) : ViewModel() {

    private val query = MutableStateFlow("")
    private val gateState = MutableStateFlow<GateRequest?>(null)
    private val widgetState = MutableStateFlow(HomeWidgets())

    val gate: StateFlow<GateRequest?> = gateState.asStateFlow()
    val widgets: StateFlow<HomeWidgets> = widgetState.asStateFlow()

    val state: StateFlow<LauncherUiState> = combine(
        container.appRepository.apps,
        container.settingsRepository.settings,
        query,
    ) { apps, settings, currentQuery ->
        LauncherUiState(
            favourites = AppListPolicy.favouriteApps(apps, settings),
            drawerApps = AppListPolicy.drawerApps(apps, settings, currentQuery),
            query = currentQuery,
            settings = settings,
            loaded = true,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LauncherUiState())

    private val swipeApps: StateFlow<Map<SwipeDirection, DisplayedApp?>> = combine(
        container.appRepository.apps,
        container.settingsRepository.settings,
    ) { apps, settings ->
        SwipeDirection.values().associateWith { AppListPolicy.findApp(apps, settings, settings.swipeApp(it)) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    fun onQueryChange(value: String) = query.update { value }

    fun clearQuery() = query.update { "" }

    fun requestLaunch(app: DisplayedApp) {
        viewModelScope.launch {
            val settings = container.settingsRepository.settings.first()
            val packageName = app.app.packageName
            val used = withContext(Dispatchers.IO) {
                if (packageName in settings.dailyLimitsMinutes) container.usageRepository.usedToday(packageName)
                else java.time.Duration.ZERO
            }
            when (val decision = LaunchGate.decide(packageName, settings, used, LocalDateTime.now())) {
                LaunchDecision.Allow -> container.systemActions.launch(app.app)
                else -> gateState.value = GateRequest(app, decision)
            }
        }
    }

    fun proceedFromGate(sessionMinutes: Int? = null) {
        gateState.value?.let { request ->
            val packageName = request.app.app.packageName
            container.sessionTracker.allowTemporarily(packageName)
            sessionMinutes?.let { container.sessionTracker.start(packageName, it) }
            container.systemActions.launch(request.app.app)
        }
        gateState.value = null
    }

    fun showBlocked(packageName: String) {
        viewModelScope.launch {
            val apps = container.appRepository.apps.first()
            val settings = container.settingsRepository.settings.first()
            val app = apps.firstOrNull { it.packageName == packageName }
                ?.let { AppListPolicy.findApp(apps, settings, it.key) } ?: return@launch
            val used = withContext(Dispatchers.IO) { container.usageRepository.usedToday(packageName) }
            val decision = LaunchGate.decide(packageName, settings, used, LocalDateTime.now())
            if (decision != LaunchDecision.Allow) gateState.value = GateRequest(app, decision)
        }
    }

    fun dismissGate() {
        gateState.value = null
    }

    fun launchSwipeApp(direction: SwipeDirection) {
        swipeApps.value[direction]?.let(::requestLaunch)
    }

    val torchOn: StateFlow<Boolean> = container.torch.isOn

    fun openExternalQuickAction(action: QuickAction) {
        val intent = container.systemActions.externalIntent(action) ?: return
        container.systemActions.packageFor(intent)?.let(container.sessionTracker::allowTemporarily)
        container.systemActions.start(intent)
    }

    fun toggleTorch() = container.torch.toggle()

    fun openAppInfo(app: DisplayedApp) = container.systemActions.openAppInfo(app.app)

    fun uninstall(app: DisplayedApp) = container.systemActions.uninstall(app.app)

    fun lockScreen(): Boolean = GuardAccessibilityService.lockScreen()

    fun expandNotificationShade() = container.systemActions.expandNotificationShade()

    fun toggleFavourite(app: DisplayedApp) = edit { it.toggleFavourite(app.key) }

    fun moveFavourite(app: DisplayedApp, offset: Int) = edit { it.moveFavourite(app.key.value, offset) }

    fun addTodayTask(text: String) = editTodayTasks { it.add(text) }

    fun editTodayTask(index: Int, text: String) = editTodayTasks { it.edit(index, text) }

    fun deleteTodayTask(index: Int) = editTodayTasks { it.delete(index) }

    fun toggleTodayTask(index: Int) = editTodayTasks { it.toggle(index, LocalDate.now()) }

    private fun editTodayTasks(transform: (TodayTasks) -> TodayTasks) =
        edit { it.copy(todayTasks = transform(it.todayTasks.on(LocalDate.now()))) }

    fun hide(app: DisplayedApp) = edit { it.hide(app.key) }

    fun rename(app: DisplayedApp, label: String) = edit { it.rename(app.key, label) }

    fun setDailyLimit(app: DisplayedApp, minutes: Int?) = edit { it.withDailyLimit(app.app.packageName, minutes) }

    fun toggleMindfulDelay(app: DisplayedApp) = edit { it.toggleMindfulDelay(app.app.packageName) }

    fun toggleOpenTimer(app: DisplayedApp) = edit { it.toggleOpenTimer(app.app.packageName) }

    fun toggleSessionTimer(app: DisplayedApp) = edit { it.toggleSessionTimer(app.app.packageName) }

    fun onResume() {
        editTodayTasks { it }
        viewModelScope.launch {
            val settings = container.settingsRepository.settings.first()
            widgetState.value = HomeWidgets(
                weather = settings.weatherCity?.let { container.weatherRepository.current(it) },
                nextEvent = if (settings.showCalendar) withContext(Dispatchers.IO) { nextEventText() } else null,
            )
        }
    }

    private fun nextEventText(): String? = container.calendarRepository.nextEvent()?.let { event ->
        val time = Instant.ofEpochMilli(event.beginMillis).atZone(ZoneId.systemDefault()).toLocalTime()
        "${time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))}  ${event.title}"
    }

    private fun edit(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch { container.settingsRepository.update(transform) }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = LauncherViewModel(container) as T
    }
}
