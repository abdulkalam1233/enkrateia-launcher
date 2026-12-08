package com.minimal.launcher.ui.drawer

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.ui.components.AppMenu
import com.minimal.launcher.ui.components.MenuAction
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
    dailyLimits: Map<String, Int>,
    mindfulDelayPackages: Set<String>,
    onSetDailyLimit: (DisplayedApp, Int?) -> Unit,
    onToggleMindfulDelay: (DisplayedApp) -> Unit,
    openTimerPackages: Set<String>,
    sessionTimerPackages: Set<String>,
    onToggleOpenTimer: (DisplayedApp) -> Unit,
    onToggleSessionTimer: (DisplayedApp) -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val closeThresholdPx = with(LocalDensity.current) { CLOSE_PULL_DISTANCE.toPx() }
    val pullToClose = remember(onClose, closeThresholdPx) { PullDownToClose(closeThresholdPx, onClose) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(pullToClose)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 16.dp),
        ) {
            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.search_apps), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                singleLine = true,
                shape = CircleShape,
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { apps.firstOrNull()?.let(onLaunch) }),
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onOpenSettings) {
                Icon(painterResource(R.drawable.ic_settings), contentDescription = stringResource(R.string.settings))
            }
        }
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
                    limitMinutes = dailyLimits[app.app.packageName],
                    isDelayed = app.app.packageName in mindfulDelayPackages,
                    onSetDailyLimit = onSetDailyLimit,
                    onToggleMindfulDelay = onToggleMindfulDelay,
                    showsTimer = app.app.packageName in openTimerPackages,
                    asksDuration = app.app.packageName in sessionTimerPackages,
                    onToggleOpenTimer = onToggleOpenTimer,
                    onToggleSessionTimer = onToggleSessionTimer,
                )
            }
        }
    }
}

private val CLOSE_PULL_DISTANCE = 96.dp

private class PullDownToClose(private val thresholdPx: Float, private val onClose: () -> Unit) : NestedScrollConnection {
    private var pulled = 0f

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput) return Offset.Zero
        pulled = if (available.y > 0f) pulled + available.y else 0f
        if (pulled >= thresholdPx) {
            pulled = 0f
            onClose()
        }
        return Offset.Zero
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        pulled = 0f
        return Velocity.Zero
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
    limitMinutes: Int?,
    isDelayed: Boolean,
    onSetDailyLimit: (DisplayedApp, Int?) -> Unit,
    onToggleMindfulDelay: (DisplayedApp) -> Unit,
    showsTimer: Boolean,
    asksDuration: Boolean,
    onToggleOpenTimer: (DisplayedApp) -> Unit,
    onToggleSessionTimer: (DisplayedApp) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var choosingLimit by remember { mutableStateOf(false) }

    val on = stringResource(R.string.on)
    val off = stringResource(R.string.off)
    fun state(enabled: Boolean) = if (enabled) on else off
    Box {
        Text(
            text = app.label,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = { onLaunch(app) }, onLongClick = { menuOpen = true })
                .padding(horizontal = 8.dp, vertical = 12.dp),
        )
        AppMenu(
            expanded = menuOpen,
            title = app.label,
            onDismiss = { menuOpen = false },
            groups = listOf(
                listOf(
                    MenuAction(stringResource(if (app.isFavourite) R.string.remove_favourite else R.string.add_favourite)) { onToggleFavourite(app) },
                    MenuAction(stringResource(R.string.rename)) { renaming = true },
                ),
                listOf(
                    MenuAction(
                        stringResource(R.string.daily_limit),
                        limitMinutes?.let { stringResource(R.string.minutes, it) } ?: stringResource(R.string.no_limit),
                    ) { choosingLimit = true },
                    MenuAction(stringResource(R.string.menu_pause_first), state(isDelayed)) { onToggleMindfulDelay(app) },
                    MenuAction(stringResource(R.string.menu_ask_how_long), state(asksDuration)) { onToggleSessionTimer(app) },
                    MenuAction(stringResource(R.string.menu_show_timer), state(showsTimer)) { onToggleOpenTimer(app) },
                ),
                listOf(
                    MenuAction(stringResource(R.string.app_info)) { onAppInfo(app) },
                    MenuAction(stringResource(R.string.hide)) { onHide(app) },
                    MenuAction(stringResource(R.string.uninstall), destructive = true) { onUninstall(app) },
                ),
            ),
        )
    }

    if (choosingLimit) {
        LimitDialog(
            current = limitMinutes,
            onPick = { choosingLimit = false; onSetDailyLimit(app, it) },
            onDismiss = { choosingLimit = false },
        )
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

private val LIMIT_CHOICES = listOf(15, 30, 45, 60, 90, 120)

@Composable
private fun LimitDialog(current: Int?, onPick: (Int?) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Column {
                LimitChoice(stringResource(R.string.no_limit), current == null) { onPick(null) }
                LIMIT_CHOICES.forEach { minutes ->
                    LimitChoice(stringResource(R.string.minutes, minutes), current == minutes) { onPick(minutes) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun LimitChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = if (selected) "✓  $label" else label,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
    )
}
