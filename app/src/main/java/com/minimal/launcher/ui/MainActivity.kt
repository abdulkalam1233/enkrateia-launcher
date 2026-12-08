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
import com.minimal.launcher.ui.drawer.DrawerScreen
import com.minimal.launcher.ui.home.HomeScreen
import com.minimal.launcher.ui.theme.MinimalTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels {
        LauncherViewModel.Factory((application as MinimalApp).container)
    }

    private var drawerOpen by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MinimalTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                BackHandler(enabled = drawerOpen) { closeDrawer() }

                if (drawerOpen) {
                    DrawerScreen(
                        apps = state.drawerApps,
                        query = state.query,
                        onQueryChange = viewModel::onQueryChange,
                        onLaunch = { viewModel.launch(it); closeDrawer() },
                        onToggleFavourite = viewModel::toggleFavourite,
                        onRename = viewModel::rename,
                        onHide = viewModel::hide,
                        onAppInfo = viewModel::openAppInfo,
                        onUninstall = viewModel::uninstall,
                    )
                } else {
                    HomeScreen(
                        favourites = state.favourites,
                        onLaunch = viewModel::launch,
                        onSwipeUp = { drawerOpen = true },
                        onSwipeDown = { viewModel.expandNotificationShade() },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN) closeDrawer()
    }

    private fun closeDrawer() {
        drawerOpen = false
        viewModel.clearQuery()
    }
}
