package com.minimal.launcher.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minimal.launcher.R
import com.minimal.launcher.ui.SettingsViewModel
import com.minimal.launcher.ui.components.Caption
import com.minimal.launcher.ui.components.SettingRow

@Composable
fun OnboardingScreen(viewModel: SettingsViewModel) {
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.refreshPermissions()
    }
    val done = stringResource(R.string.granted)
    val todo = stringResource(R.string.not_granted)
    fun status(granted: Boolean) = if (granted) done else todo

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(32.dp),
    ) {
        Text(text = stringResource(R.string.welcome), style = MaterialTheme.typography.displayLarge)
        Caption(stringResource(R.string.welcome_detail), modifier = Modifier.padding(vertical = 16.dp))
        SettingRow(stringResource(R.string.permission_default_launcher), status(permissions.isDefaultLauncher)) {
            viewModel.openDefaultLauncherSettings()
        }
        SettingRow(stringResource(R.string.permission_usage), status(permissions.hasUsageAccess)) {
            viewModel.openUsageAccessSettings()
        }
        SettingRow(stringResource(R.string.permission_notification_access), status(permissions.hasNotificationAccess)) {
            viewModel.openNotificationAccessSettings()
        }
        SettingRow(stringResource(R.string.permission_accessibility), status(permissions.hasAccessibility)) {
            viewModel.openAccessibilitySettings()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            SettingRow(stringResource(R.string.permission_post_notifications), status(permissions.canPostNotifications)) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        TextButton(onClick = { viewModel.update { it.copy(onboardingDone = true) } }, modifier = Modifier.padding(top = 24.dp)) {
            Text(stringResource(R.string.get_started))
        }
    }
}
