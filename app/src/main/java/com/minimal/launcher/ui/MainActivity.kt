package com.minimal.launcher.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.minimal.launcher.ui.components.HubTab
import com.minimal.launcher.ui.components.HubTabs
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.minimal.launcher.MinimalApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.minimal.launcher.R
import com.minimal.launcher.domain.SwipeDirection
import com.minimal.launcher.domain.QuickAction
import com.minimal.launcher.ui.timer.TimerScreen
import com.minimal.launcher.ui.digest.DigestScreen
import com.minimal.launcher.ui.drawer.DrawerScreen
import com.minimal.launcher.ui.focus.FocusScreen
import com.minimal.launcher.ui.gate.GateScreen
import com.minimal.launcher.ui.home.HomeScreen
import com.minimal.launcher.ui.insights.InsightsScreen
import com.minimal.launcher.ui.onboarding.OnboardingScreen
import com.minimal.launcher.ui.onboarding.GuideScreen
import com.minimal.launcher.ui.settings.PermissionPrompt
import com.minimal.launcher.ui.settings.PermissionPromptDialog
import com.minimal.launcher.ui.settings.SettingsScreen
import com.minimal.launcher.ui.stopwatch.StopwatchScreen
import com.minimal.launcher.ui.theme.MinimalTheme
import java.time.LocalDate

enum class Screen { HOME, DRAWER, SETTINGS, INSIGHTS, FOCUS, DIGEST, STOPWATCH, TIMER, GUIDE }

class MainActivity : ComponentActivity() {

    private val container get() = (application as MinimalApp).container

    private val launcherViewModel: LauncherViewModel by viewModels { LauncherViewModel.Factory(container) }
    private val settingsViewModel: SettingsViewModel by viewModels { SettingsViewModel.Factory(container, applicationContext) }

    private var screen by mutableStateOf(Screen.HOME)
    private var showLockPrompt by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleBlockedIntent(intent)
        setContent {
            MinimalTheme {
                val state by launcherViewModel.state.collectAsStateWithLifecycle()
                val gate by launcherViewModel.gate.collectAsStateWithLifecycle()
                val widgets by launcherViewModel.widgets.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    settingsViewModel.messages.collect { Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show() }
                }
                BackHandler {
                    if (gate != null) launcherViewModel.dismissGate()
                    else if (screen != Screen.HOME) navigateBack()
                }

                if (showLockPrompt) {
                    PermissionPromptDialog(PermissionPrompt.Accessibility, onDismiss = { showLockPrompt = false })
                }
                val currentGate = gate
                when {
                    currentGate != null -> GateScreen(
                        request = currentGate,
                        onProceed = { minutes -> launcherViewModel.proceedFromGate(minutes); goHome() },
                        onDismiss = launcherViewModel::dismissGate,
                    )
                    !state.loaded -> Unit
                    !state.settings.onboardingDone -> OnboardingScreen(settingsViewModel)
                    !state.settings.guideSeen -> GuideScreen(onDone = { settingsViewModel.update { it.copy(guideSeen = true) } })
                    else -> CurrentScreen(state, widgets)
                }
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun CurrentScreen(state: LauncherUiState, widgets: HomeWidgets) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 20 }) togetherWith fadeOut(tween(120))
            },
            label = "screen",
        ) { target -> ScreenContent(target, state, widgets) }
    }

    @androidx.compose.runtime.Composable
    private fun ScreenContent(target: Screen, state: LauncherUiState, widgets: HomeWidgets) {
        when (target) {
            Screen.HOME -> HomeScreen(
                favourites = state.favourites,
                widgets = widgets,
                appearance = state.settings.homeAppearance(),
                onLaunch = launcherViewModel::requestLaunch,
                onSwipeUp = { screen = Screen.DRAWER },
                onSwipeDown = { launcherViewModel.expandNotificationShade() },
                onSwipeLeft = { launcherViewModel.launchSwipeApp(SwipeDirection.LEFT) },
                onSwipeRight = { launcherViewModel.launchSwipeApp(SwipeDirection.RIGHT) },
                onOpenSettings = { screen = Screen.SETTINGS },
                onQuickAction = ::onQuickAction,
                torchOn = launcherViewModel.torchOn.collectAsStateWithLifecycle().value,
                onRemoveFavourite = launcherViewModel::toggleFavourite,
                onMoveFavourite = launcherViewModel::moveFavourite,
                onDoubleTap = if (state.settings.doubleTapToLock) ::lockScreen else null,
                todayTasks = state.settings.todayTasks.on(LocalDate.now()),
                onAddTodayTask = launcherViewModel::addTodayTask,
                onEditTodayTask = launcherViewModel::editTodayTask,
                onDeleteTodayTask = launcherViewModel::deleteTodayTask,
                onToggleTodayTask = launcherViewModel::toggleTodayTask,
            )
            Screen.DRAWER -> DrawerScreen(
                apps = state.drawerApps,
                query = state.query,
                onQueryChange = launcherViewModel::onQueryChange,
                onLaunch = { launcherViewModel.requestLaunch(it); goHome() },
                onToggleFavourite = launcherViewModel::toggleFavourite,
                onRename = launcherViewModel::rename,
                onHide = launcherViewModel::hide,
                onAppInfo = launcherViewModel::openAppInfo,
                onUninstall = launcherViewModel::uninstall,
                dailyLimits = state.settings.dailyLimitsMinutes,
                mindfulDelayPackages = state.settings.mindfulDelayPackages,
                onSetDailyLimit = launcherViewModel::setDailyLimit,
                onToggleMindfulDelay = launcherViewModel::toggleMindfulDelay,
                openTimerPackages = state.settings.openTimerPackages,
                sessionTimerPackages = state.settings.sessionTimerPackages,
                onToggleOpenTimer = launcherViewModel::toggleOpenTimer,
                onToggleSessionTimer = launcherViewModel::toggleSessionTimer,
                onOpenSettings = { launcherViewModel.clearQuery(); screen = Screen.SETTINGS },
                onClose = ::goHome,
            )
            Screen.SETTINGS, Screen.INSIGHTS -> Column(modifier = Modifier.statusBarsPadding()) {
                HubTabs(
                    selected = if (target == Screen.INSIGHTS) HubTab.USAGE else HubTab.SETTINGS,
                    onSelect = ::openHubTab,
                )
                if (target == Screen.INSIGHTS) {
                    val insights by settingsViewModel.insights.collectAsStateWithLifecycle()
                    InsightsScreen(insights, onGrantAccess = settingsViewModel::openUsageAccessSettings)
                } else {
                    SettingsScreen(
                        viewModel = settingsViewModel,
                        onOpenInsights = { openHubTab(HubTab.USAGE) },
                        onOpenFocus = { screen = Screen.FOCUS },
                        onOpenDigest = { screen = Screen.DIGEST },
                        onOpenGuide = { screen = Screen.GUIDE },
                    )
                }
            }
            Screen.FOCUS -> {
                val apps by settingsViewModel.everyApp.collectAsStateWithLifecycle()
                FocusScreen(
                    schedules = state.settings.focusSchedules,
                    apps = apps,
                    onSave = { schedule -> settingsViewModel.update { it.upsertSchedule(schedule) } },
                    onDelete = { schedule -> settingsViewModel.update { it.removeSchedule(schedule.id) } },
                )
            }
            Screen.STOPWATCH -> {
                val stopwatchState = (application as MinimalApp).container.stopwatch
                val stopwatch by stopwatchState.collectAsStateWithLifecycle()
                StopwatchScreen(stopwatch, onChange = { stopwatchState.value = it })
            }
            Screen.TIMER -> {
                val container = (application as MinimalApp).container
                val timer by container.timer.collectAsStateWithLifecycle()
                TimerScreen(timer, onChange = { updated ->
                    container.timer.value = updated
                    updated.endsAtMillis?.let(container.timerAlarm::schedule) ?: container.timerAlarm.cancel()
                })
            }
            Screen.GUIDE -> GuideScreen(onDone = { screen = Screen.SETTINGS })
            Screen.DIGEST -> {
                val entries by settingsViewModel.digest.collectAsStateWithLifecycle()
                DigestScreen(entries, onClear = settingsViewModel::clearDigest)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        launcherViewModel.onResume()
        settingsViewModel.refreshPermissions()
        if (screen == Screen.INSIGHTS) settingsViewModel.refreshInsights()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN) {
            launcherViewModel.dismissGate()
            goHome()
        }
        handleBlockedIntent(intent)
    }

    private fun handleBlockedIntent(intent: Intent?) {
        if (intent?.action != ACTION_SHOW_BLOCKED) return
        intent.getStringExtra(EXTRA_PACKAGE)?.let(launcherViewModel::showBlocked)
        goHome()
    }

    companion object {
        const val ACTION_SHOW_BLOCKED = "com.minimal.launcher.SHOW_BLOCKED"
        const val EXTRA_PACKAGE = "package"
        private const val SERVICE_BIND_ATTEMPTS = 10
        private const val SERVICE_BIND_POLL_MS = 150L
    }

    private fun onQuickAction(action: QuickAction) {
        when (action) {
            QuickAction.STOPWATCH -> screen = Screen.STOPWATCH
            QuickAction.TIMER -> screen = Screen.TIMER
            QuickAction.FLASHLIGHT -> launcherViewModel.toggleTorch()
            QuickAction.CAMERA, QuickAction.PHONE, QuickAction.ALARMS -> launcherViewModel.openExternalQuickAction(action)
        }
    }

    private fun lockScreen() {
        if (launcherViewModel.lockScreen()) return
        val keeper = (application as MinimalApp).container.accessibilityKeeper
        if (!keeper.ensureEnabled()) {
            showLockPrompt = true
            return
        }
        lifecycleScope.launch {
            repeat(SERVICE_BIND_ATTEMPTS) {
                delay(SERVICE_BIND_POLL_MS)
                if (launcherViewModel.lockScreen()) return@launch
            }
            showLockPrompt = true
        }
    }

    private fun openHubTab(tab: HubTab) {
        if (tab == HubTab.USAGE) settingsViewModel.refreshInsights()
        screen = if (tab == HubTab.USAGE) Screen.INSIGHTS else Screen.SETTINGS
    }

    private fun navigateBack() {
        screen = when (screen) {
            Screen.FOCUS, Screen.DIGEST, Screen.GUIDE -> Screen.SETTINGS
            else -> Screen.HOME
        }
        if (screen == Screen.HOME) launcherViewModel.clearQuery()
    }

    private fun goHome() {
        screen = Screen.HOME
        launcherViewModel.clearQuery()
    }
}
