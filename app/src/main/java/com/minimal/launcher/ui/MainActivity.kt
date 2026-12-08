package com.minimal.launcher.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minimal.launcher.MinimalApp
import com.minimal.launcher.domain.SwipeDirection
import com.minimal.launcher.ui.drawer.DrawerScreen
import com.minimal.launcher.ui.home.HomeScreen
import com.minimal.launcher.ui.settings.SettingsScreen
import com.minimal.launcher.ui.theme.MinimalTheme

enum class Screen { HOME, DRAWER, SETTINGS }

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels {
        LauncherViewModel.Factory((application as MinimalApp).container)
    }

    private var screen by mutableStateOf(Screen.HOME)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MinimalTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                BackHandler(enabled = screen != Screen.HOME) { goHome() }

                when (screen) {
                    Screen.HOME -> HomeScreen(
                        favourites = state.favourites,
                        onLaunch = viewModel::launch,
                        onSwipeUp = { screen = Screen.DRAWER },
                        onSwipeDown = { viewModel.expandNotificationShade() },
                        onSwipeLeft = { viewModel.launchSwipeApp(SwipeDirection.LEFT) },
                        onSwipeRight = { viewModel.launchSwipeApp(SwipeDirection.RIGHT) },
                        onLongPress = { screen = Screen.SETTINGS },
                    )
                    Screen.DRAWER -> DrawerScreen(
                        apps = state.drawerApps,
                        query = state.query,
                        onQueryChange = viewModel::onQueryChange,
                        onLaunch = { viewModel.launch(it); goHome() },
                        onToggleFavourite = viewModel::toggleFavourite,
                        onRename = viewModel::rename,
                        onHide = viewModel::hide,
                        onAppInfo = viewModel::openAppInfo,
                        onUninstall = viewModel::uninstall,
                    )
                    Screen.SETTINGS -> SettingsScreen(
                        allApps = state.allApps,
                        hiddenApps = state.hiddenApps,
                        swipeLeftApp = state.swipeLeftApp,
                        swipeRightApp = state.swipeRightApp,
                        onSetSwipeApp = viewModel::setSwipeApp,
                        onUnhide = viewModel::unhide,
                        onSetDefaultLauncher = viewModel::openDefaultLauncherSettings,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN) goHome()
    }

    private fun goHome() {
        screen = Screen.HOME
        viewModel.clearQuery()
    }
}
