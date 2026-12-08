package com.minimal.launcher.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.domain.DisplayedApp
import com.minimal.launcher.domain.SwipeDirection

@Composable
fun SettingsScreen(
    allApps: List<DisplayedApp>,
    hiddenApps: List<DisplayedApp>,
    swipeLeftApp: DisplayedApp?,
    swipeRightApp: DisplayedApp?,
    onSetSwipeApp: (SwipeDirection, DisplayedApp?) -> Unit,
    onUnhide: (DisplayedApp) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var picking by remember { mutableStateOf<SwipeDirection?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 32.dp, vertical = 24.dp),
    ) {
        item { SectionTitle(stringResource(R.string.settings)) }
        item { SettingRow(stringResource(R.string.set_default_launcher), null, onSetDefaultLauncher) }
        item {
            SettingRow(stringResource(R.string.swipe_left), swipeLeftApp?.label ?: stringResource(R.string.none)) {
                picking = SwipeDirection.LEFT
            }
        }
        item {
            SettingRow(stringResource(R.string.swipe_right), swipeRightApp?.label ?: stringResource(R.string.none)) {
                picking = SwipeDirection.RIGHT
            }
        }
        item { SectionTitle(stringResource(R.string.hidden_apps)) }
        if (hiddenApps.isEmpty()) {
            item { Caption(stringResource(R.string.no_hidden_apps)) }
        }
        items(hiddenApps, key = { it.key.value }) { app ->
            SettingRow(app.label, stringResource(R.string.tap_to_unhide)) { onUnhide(app) }
        }
    }

    picking?.let { direction ->
        AppPickerDialog(
            apps = allApps,
            onPick = { onSetSwipeApp(direction, it); picking = null },
            onDismiss = { picking = null },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 24.dp, bottom = 8.dp))
}

@Composable
private fun Caption(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
}

@Composable
private fun SettingRow(title: String, value: String?, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        value?.let { Caption(it) }
    }
}

@Composable
private fun AppPickerDialog(apps: List<DisplayedApp>, onPick: (DisplayedApp?) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                item { SettingRow(stringResource(R.string.none), null) { onPick(null) } }
                items(apps, key = { it.key.value }) { app -> SettingRow(app.label, null) { onPick(app) } }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
