package com.minimal.launcher.ui

import com.minimal.launcher.domain.TodayTasks
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.minimal.launcher.AppContainer
import com.minimal.launcher.R
import com.minimal.launcher.domain.WeatherCity
import com.minimal.launcher.domain.DnsProvider
import com.minimal.launcher.data.DigestEntry
import com.minimal.launcher.data.PermissionStatus
import com.minimal.launcher.domain.AppListPolicy
import com.minimal.launcher.domain.DisplayedApp
import com.minimal.launcher.domain.LauncherSettings
import com.minimal.launcher.work.WorkScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.LocalDate

data class TaskStats(
    val today: Int = 0,
    val streak: Int = 0,
    val week: List<Pair<LocalDate, Int>> = emptyList(),
)

data class InsightsState(
    val tasks: TaskStats? = null,
    val hasAccess: Boolean = false,
    val today: Duration = Duration.ZERO,
    val topApps: List<Pair<String, Duration>> = emptyList(),
    val week: List<Pair<LocalDate, Duration>> = emptyList(),
)

class SettingsViewModel(
    private val container: AppContainer,
    private val appContext: Context,
) : ViewModel() {

    private val permissionState = MutableStateFlow(PermissionStatus())
    private val insightsState = MutableStateFlow(InsightsState())
    private val messageChannel = Channel<Int>(Channel.BUFFERED)

    val permissions: StateFlow<PermissionStatus> = permissionState.asStateFlow()
    val insights: StateFlow<InsightsState> = insightsState.asStateFlow()
    val messages = messageChannel.receiveAsFlow()

    val settings: StateFlow<LauncherSettings> = container.settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    val visibleApps: StateFlow<List<DisplayedApp>> = combine(
        container.appRepository.apps,
        container.settingsRepository.settings,
    ) { apps, settings -> AppListPolicy.drawerApps(apps, settings, "") }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val everyApp: StateFlow<List<DisplayedApp>> = combine(
        container.appRepository.apps,
        container.settingsRepository.settings,
    ) { apps, settings -> AppListPolicy.drawerApps(apps, settings.copy(hidden = emptySet()), "") }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val hiddenApps: StateFlow<List<DisplayedApp>> = combine(
        container.appRepository.apps,
        container.settingsRepository.settings,
    ) { apps, settings -> AppListPolicy.hiddenApps(apps, settings) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val digest: StateFlow<List<DigestEntry>> = container.digestRepository.entries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun update(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            container.settingsRepository.update(transform)
        }
    }

    fun updateLockWallpaper(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            container.settingsRepository.update(transform)
            if (container.settingsRepository.settings.first().lockWallpaper.enabled) {
                WorkScheduler.refreshLockWallpaperNow(appContext)
            }
        }
    }

    fun applyLockWallpaperNow() {
        viewModelScope.launch {
            val ok = container.lockWallpaperApplier.apply(container.settingsRepository.settings.first().lockWallpaper)
            if (!ok) messageChannel.send(R.string.failed)
        }
    }

    fun refreshPermissions() {
        viewModelScope.launch { permissionState.value = withContext(Dispatchers.IO) { container.permissionChecker.status() } }
    }

    fun refreshInsights() {
        viewModelScope.launch {
            val settings = container.settingsRepository.settings.first()
            val tasks = if (settings.showTodayList) taskStats(settings.todayTasks) else null
            insightsState.value = withContext(Dispatchers.IO) { loadInsights() }.copy(tasks = tasks)
        }
    }

    private fun taskStats(tasks: TodayTasks): TaskStats {
        val today = LocalDate.now()
        val current = tasks.on(today)
        return TaskStats(
            today = current.doneOn(today),
            streak = current.streakUpTo(today),
            week = (6 downTo 0).map { daysAgo -> today.minusDays(daysAgo.toLong()).let { it to current.doneOn(it) } },
        )
    }

    private fun loadInsights(): InsightsState {
        val usage = container.usageRepository
        if (!usage.hasAccess()) return InsightsState(hasAccess = false)
        val todayDate = LocalDate.now()
        val today = usage.usageOn(todayDate)
        val week = (6 downTo 0).map { daysAgo ->
            val date = todayDate.minusDays(daysAgo.toLong())
            date to usage.usageOn(date).values.fold(Duration.ZERO, Duration::plus)
        }
        return InsightsState(
            hasAccess = true,
            today = today.values.fold(Duration.ZERO, Duration::plus),
            topApps = today.entries.sortedByDescending { it.value }.take(TOP_APPS)
                .map { container.labelFor(it.key) to it.value },
            week = week,
        )
    }

    suspend fun searchCities(query: String) = container.weatherRepository.searchCities(query)

    fun saveWeatherCity(city: WeatherCity?) {
        viewModelScope.launch { container.settingsRepository.update { it.copy(weatherCity = city) } }
    }

    fun clearDigest() {
        viewModelScope.launch { container.digestRepository.clear() }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            messageChannel.send(if (container.backupManager.export(uri)) R.string.backup_done else R.string.failed)
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch {
            messageChannel.send(if (container.backupManager.restore(uri)) R.string.restore_done else R.string.failed)
        }
    }

    fun openDefaultLauncherSettings() = container.systemActions.openDefaultLauncherSettings()

    fun openUsageAccessSettings() = container.permissionChecker.openUsageAccessSettings()

    fun openNotificationAccessSettings() = container.permissionChecker.openNotificationAccessSettings()

    fun openAccessibilitySettings() = container.permissionChecker.openAccessibilitySettings()

    fun canWriteSecureSettings() = container.privateDnsController.canControl()

    fun setAdBlock(enabled: Boolean) {
        viewModelScope.launch {
            val current = container.settingsRepository.settings.first()
            val host = current.adBlockHost()
            if (enabled && host == null) {
                messageChannel.send(R.string.dns_custom_missing)
                return@launch
            }
            val dns = container.privateDnsController
            val applied = withContext(Dispatchers.IO) { if (enabled) dns.enable(host!!) else dns.disable(host) }
            if (applied) container.settingsRepository.update { it.copy(adBlockEnabled = enabled) }
            else messageChannel.send(R.string.failed)
        }
    }

    fun selectDns(provider: DnsProvider, customHost: String) {
        viewModelScope.launch {
            val previous = container.settingsRepository.settings.first()
            container.settingsRepository.update { it.copy(dnsProvider = provider, customDnsHost = customHost.trim()) }
            val updated = container.settingsRepository.settings.first()
            val host = updated.adBlockHost()
            if (!updated.adBlockEnabled || host == previous.adBlockHost()) return@launch
            val dns = container.privateDnsController
            val applied = withContext(Dispatchers.IO) { if (host != null) dns.enable(host) else dns.disable(previous.adBlockHost()) }
            if (host == null) container.settingsRepository.update { it.copy(adBlockEnabled = false) }
            if (!applied) messageChannel.send(R.string.failed)
        }
    }

    class Factory(private val container: AppContainer, private val appContext: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = SettingsViewModel(container, appContext) as T
    }

    private companion object {
        const val TOP_APPS = 10
    }
}
