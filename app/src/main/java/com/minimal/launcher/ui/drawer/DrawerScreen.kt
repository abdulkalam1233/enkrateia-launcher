package com.minimal.launcher.ui.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.domain.DisplayedApp

@Composable
fun DrawerScreen(
    apps: List<DisplayedApp>,
    query: String,
    onQueryChange: (String) -> Unit,
    onLaunch: (DisplayedApp) -> Unit,
    onToggleFavourite: (DisplayedApp) -> Unit,
    onRename: (DisplayedApp, String) -> Unit,
    onHide: (DisplayedApp) -> Unit,
    onAppInfo: (DisplayedApp) -> Unit,
    onUninstall: (DisplayedApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 32.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text(stringResource(R.string.search_apps)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { apps.firstOrNull()?.let(onLaunch) }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
        )
        LazyColumn {
            items(apps, key = { it.key.value }) { app ->
                DrawerRow(
                    app = app,
                    onLaunch = onLaunch,
                    onToggleFavourite = onToggleFavourite,
                    onRename = onRename,
                    onHide = onHide,
                    onAppInfo = onAppInfo,
                    onUninstall = onUninstall,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerRow(
    app: DisplayedApp,
    onLaunch: (DisplayedApp) -> Unit,
    onToggleFavourite: (DisplayedApp) -> Unit,
    onRename: (DisplayedApp, String) -> Unit,
    onHide: (DisplayedApp) -> Unit,
    onAppInfo: (DisplayedApp) -> Unit,
    onUninstall: (DisplayedApp) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }

    Column {
        Text(
            text = app.label,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = { onLaunch(app) }, onLongClick = { menuOpen = true })
                .padding(vertical = 10.dp),
        )
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(if (app.isFavourite) R.string.remove_favourite else R.string.add_favourite)) },
                onClick = { menuOpen = false; onToggleFavourite(app) },
            )
            DropdownMenuItem(text = { Text(stringResource(R.string.rename)) }, onClick = { menuOpen = false; renaming = true })
            DropdownMenuItem(text = { Text(stringResource(R.string.hide)) }, onClick = { menuOpen = false; onHide(app) })
            DropdownMenuItem(text = { Text(stringResource(R.string.app_info)) }, onClick = { menuOpen = false; onAppInfo(app) })
            DropdownMenuItem(text = { Text(stringResource(R.string.uninstall)) }, onClick = { menuOpen = false; onUninstall(app) })
        }
    }

    if (renaming) {
        RenameDialog(
            initial = app.label,
            onConfirm = { renaming = false; onRename(app, it) },
            onDismiss = { renaming = false },
        )
    }
}

@Composable
private fun RenameDialog(initial: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onConfirm(text) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
