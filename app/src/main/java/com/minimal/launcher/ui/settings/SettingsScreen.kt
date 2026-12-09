package com.minimal.launcher.ui.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.imePadding
import com.minimal.launcher.ui.components.LocalSettingsQuery
import com.minimal.launcher.ui.components.SettingsSearchField
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import com.minimal.launcher.ui.components.label
import com.minimal.launcher.ui.components.icon
import com.minimal.launcher.domain.move
import com.minimal.launcher.domain.toggle
import com.minimal.launcher.domain.QuickAction
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.FilledTonalButton
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.material3.Checkbox
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.platform.LocalContext
import java.time.format.FormatStyle
import java.time.format.DateTimeFormatter
import java.time.LocalTime
import com.minimal.launcher.domain.ActiveHours
import androidx.core.content.ContextCompat
import android.os.Build
import android.content.pm.PackageManager
import android.content.Context
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minimal.launcher.R
import com.minimal.launcher.domain.ClockFormat
import com.minimal.launcher.domain.ClockStyle
import com.minimal.launcher.domain.DisplayedApp
import com.minimal.launcher.domain.DnsProvider
import com.minimal.launcher.domain.HomeTextSize
import com.minimal.launcher.domain.MAX_OPEN_TODAY_TASKS
import com.minimal.launcher.domain.next
import com.minimal.launcher.domain.SwipeDirection
import com.minimal.launcher.ui.SettingsViewModel
import com.minimal.launcher.ui.components.AppPickerDialog
import com.minimal.launcher.ui.components.Caption
import com.minimal.launcher.ui.components.MultiAppPickerDialog
import com.minimal.launcher.ui.components.SectionTitle
import com.minimal.launcher.ui.components.SettingRow
import com.minimal.launcher.ui.components.SettingsGroup
import com.minimal.launcher.ui.components.Footnote
import com.minimal.launcher.ui.components.TextInputDialog
import com.minimal.launcher.ui.components.ToggleRow

private enum class SettingsDialog { FAVOURITES, ADD_FAVOURITE, DNS_PROVIDER, OPEN_TIMER_APPS, SESSION_TIMER_APPS, PAUSE_APPS, SWIPE_LEFT, SWIPE_RIGHT, ALLOWLIST, CITY, INTENTION, QUOTES, QUICK_BUTTONS, RESTORE_CONFIRM }

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenInsights: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenDigest: () -> Unit,
    onOpenGuide: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val visibleApps by viewModel.visibleApps.collectAsStateWithLifecycle()
    val everyApp by viewModel.everyApp.collectAsStateWithLifecycle()
    val hiddenApps by viewModel.hiddenApps.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<SettingsDialog?>(null) }
    var restoreUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(viewModel::exportBackup)
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { restoreUri = it; dialog = SettingsDialog.RESTORE_CONFIRM }
    }
    val context = LocalContext.current
    var prompt by remember { mutableStateOf<PermissionPrompt?>(null) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.update { it.copy(waterReminder = it.waterReminder.copy(enabled = true)) }
    }
    val calendarPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.update { it.copy(showCalendar = granted) }
        viewModel.refreshPermissions()
    }

    val labelOf = { packageOrKey: String? -> everyApp.firstOrNull { it.key.value == packageOrKey }?.label }
    val none = stringResource(R.string.none)

    var query by rememberSaveable { mutableStateOf("") }
    CompositionLocalProvider(LocalSettingsQuery provides query) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        item(key = "search") { SettingsSearchField(query, { query = it }, Modifier.padding(top = 16.dp)) }
        item { SectionTitle(stringResource(R.string.home_screen)) }
        item {
            SettingsGroup(section = stringResource(R.string.home_screen)) {
                SettingRow(stringResource(R.string.favourite_apps_title), "${settings.favourites.size}") { dialog = SettingsDialog.FAVOURITES }
                SettingRow(stringResource(R.string.clock_style), stringResource(settings.clockStyle.label())) {
                    viewModel.update { it.copy(clockStyle = it.clockStyle.next(ClockStyle.values())) }
                }
                SettingRow(stringResource(R.string.clock_format), stringResource(settings.clockFormat.label())) {
                    viewModel.update { it.copy(clockFormat = it.clockFormat.next(ClockFormat.values())) }
                }
                ToggleRow(stringResource(R.string.show_clock), settings.homeShowClock) { show ->
                    viewModel.update { it.copy(homeShowClock = show) }
                }
                ToggleRow(stringResource(R.string.show_date), settings.homeShowDate) { show ->
                    viewModel.update { it.copy(homeShowDate = show) }
                }
                ToggleRow(stringResource(R.string.today_list), settings.showTodayList, stringResource(R.string.today_list_detail, MAX_OPEN_TODAY_TASKS)) { show ->
                    viewModel.update { it.copy(showTodayList = show) }
                }
            }
        }
        item { SectionTitle(stringResource(R.string.layout)) }
        item {
            SettingsGroup(section = stringResource(R.string.layout)) {
                SettingRow(stringResource(R.string.text_size), stringResource(settings.homeTextSize.label())) {
                    viewModel.update { it.copy(homeTextSize = it.homeTextSize.next(HomeTextSize.values())) }
                }
                ToggleRow(
                    stringResource(R.string.show_home_settings_button),
                    settings.showHomeSettingsButton,
                    stringResource(R.string.show_home_settings_button_detail),
                ) { show -> viewModel.update { it.copy(showHomeSettingsButton = show) } }
                SettingRow(
                    stringResource(R.string.quick_buttons),
                    "${settings.quickActions.size}",
                    detail = stringResource(R.string.quick_buttons_detail),
                ) { dialog = SettingsDialog.QUICK_BUTTONS }
            }
        }
        item { SectionTitle(stringResource(R.string.gestures)) }
        item {
            SettingsGroup(section = stringResource(R.string.gestures)) {
                SettingRow(stringResource(R.string.swipe_left), labelOf(settings.swipeLeftApp) ?: none) { dialog = SettingsDialog.SWIPE_LEFT }
                SettingRow(stringResource(R.string.swipe_right), labelOf(settings.swipeRightApp) ?: none) { dialog = SettingsDialog.SWIPE_RIGHT }
                ToggleRow(stringResource(R.string.double_tap_lock), settings.doubleTapToLock, stringResource(R.string.double_tap_lock_detail)) { on ->
                    if (on && !permissions.hasAccessibility) prompt = PermissionPrompt.Accessibility
                    viewModel.update { it.copy(doubleTapToLock = on) }
                }
            }
        }

        item { SectionTitle(stringResource(R.string.wellbeing)) }
        item {
            SettingsGroup(section = stringResource(R.string.wellbeing)) {
                SettingRow(stringResource(R.string.focus_schedules), "${settings.focusSchedules.size}", onClick = onOpenFocus)
                SettingRow(
                    title = stringResource(R.string.grayscale_and_bedtime),
                    detail = stringResource(R.string.grayscale_and_bedtime_detail),
                ) { openDigitalWellbeing(context) }
            }
        }

        item { SectionTitle(stringResource(R.string.notifications)) }
        item {
            SettingsGroup(section = stringResource(R.string.notifications)) {
                ToggleRow(
                    title = stringResource(R.string.notification_filter),
                    checked = settings.notificationFilterEnabled,
                    detail = if (permissions.hasNotificationAccess) stringResource(R.string.notification_filter_detail)
                    else stringResource(R.string.grant_notification_access),
                ) { enabled ->
                    if (enabled && !permissions.hasNotificationAccess) prompt = PermissionPrompt.NotificationAccess
                    viewModel.update { it.copy(notificationFilterEnabled = enabled) }
                }
                SettingRow(stringResource(R.string.allowed_apps_title), "${settings.notificationAllowlist.size}") { dialog = SettingsDialog.ALLOWLIST }
                SettingRow(stringResource(R.string.notification_digest), onClick = onOpenDigest)
            }
        }

        item { SectionTitle(stringResource(R.string.blocking)) }
        if (!permissions.hasAccessibility) {
            item {
                SettingsGroup(section = stringResource(R.string.blocking)) {
                    SettingRow(stringResource(R.string.turn_on_accessibility), detail = stringResource(R.string.accessibility_powers)) {
                        prompt = PermissionPrompt.Accessibility
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        item {
            SettingsGroup(section = stringResource(R.string.blocking)) {
                ToggleRow(stringResource(R.string.strict_mode), settings.strictMode, stringResource(R.string.strict_mode_detail)) { enabled ->
                    if (enabled && !permissions.hasAccessibility) prompt = PermissionPrompt.Accessibility
                    viewModel.update { it.copy(strictMode = enabled) }
                }
                ToggleRow(stringResource(R.string.block_short_videos), settings.blockShortVideos) { enabled ->
                    if (enabled && !permissions.hasAccessibility) prompt = PermissionPrompt.Accessibility
                    viewModel.update { it.copy(blockShortVideos = enabled) }
                }
            }
        }
        item { SectionTitle(stringResource(R.string.app_timer)) }
        item {
            SettingsGroup(section = stringResource(R.string.app_timer)) {
                ToggleRow(stringResource(R.string.show_open_timer), settings.showOpenTimer, stringResource(R.string.show_open_timer_detail)) { enabled ->
                    viewModel.update { it.copy(showOpenTimer = enabled) }
                }
                if (!settings.showOpenTimer) {
                    SettingRow(stringResource(R.string.open_timer_apps_title), "${settings.openTimerPackages.size}") {
                        dialog = SettingsDialog.OPEN_TIMER_APPS
                    }
                }
                SettingRow(
                    stringResource(R.string.pause_apps_title),
                    "${settings.mindfulDelayPackages.size}",
                    detail = stringResource(R.string.pause_apps_detail),
                ) { dialog = SettingsDialog.PAUSE_APPS }
                SettingRow(stringResource(R.string.pause_length), stringResource(R.string.seconds_value, settings.mindfulDelaySeconds)) {
                    viewModel.update { it.copy(mindfulDelaySeconds = nextPauseLength(it.mindfulDelaySeconds)) }
                }
                SettingRow(
                    stringResource(R.string.ask_duration_apps_title),
                    "${settings.sessionTimerPackages.size}",
                    detail = stringResource(R.string.ask_duration_detail),
                ) { dialog = SettingsDialog.SESSION_TIMER_APPS }
            }
        }
        item { SectionTitle(stringResource(R.string.water)) }
        item {
            val water = settings.waterReminder
            SettingsGroup(section = stringResource(R.string.water)) {
                ToggleRow(stringResource(R.string.water_reminder), water.enabled, stringResource(R.string.water_reminder_detail)) { enabled ->
                    if (enabled && needsNotificationPermission(context)) {
                        notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.update { it.copy(waterReminder = it.waterReminder.copy(enabled = enabled)) }
                    }
                }
                if (water.enabled) {
                    SettingRow(stringResource(R.string.water_every), stringResource(R.string.minutes_value, water.intervalMinutes)) {
                        viewModel.update { it.copy(waterReminder = it.waterReminder.nextInterval()) }
                    }
                    SettingRow(stringResource(R.string.water_hours), hoursLabel(water.activeHours)) {
                        viewModel.update { it.copy(waterReminder = it.waterReminder.nextActiveHours()) }
                    }
                }
            }
        }
        item { SectionTitle(stringResource(R.string.ad_blocking)) }
        item {
            SettingsGroup(section = stringResource(R.string.ad_blocking)) {
                ToggleRow(stringResource(R.string.block_ads), settings.adBlockEnabled, stringResource(R.string.block_ads_detail)) { enabled ->
                    if (!viewModel.canWriteSecureSettings()) prompt = PermissionPrompt.PrivateDns(settings.adBlockHost())
                    else viewModel.setAdBlock(enabled)
                }
                SettingRow(stringResource(R.string.dns_provider), dnsLabel(settings.dnsProvider, settings.customDnsHost)) {
                    dialog = SettingsDialog.DNS_PROVIDER
                }
            }
        }

        item { SectionTitle(stringResource(R.string.widgets)) }
        item {
            SettingsGroup(section = stringResource(R.string.widgets)) {
                SettingRow(stringResource(R.string.weather_city), settings.weatherCity?.name ?: none) { dialog = SettingsDialog.CITY }
                ToggleRow(stringResource(R.string.show_calendar), settings.showCalendar) { enabled ->
                    if (enabled && !permissions.hasCalendar) calendarPermission.launch(android.Manifest.permission.READ_CALENDAR)
                    else viewModel.update { it.copy(showCalendar = enabled) }
                }
            }
        }

        item { SectionTitle(stringResource(R.string.lock_wallpaper)) }
        item {
            SettingsGroup(section = stringResource(R.string.lock_wallpaper)) {
                ToggleRow(stringResource(R.string.lock_wallpaper_enabled), settings.lockWallpaper.enabled) { enabled ->
                    viewModel.updateLockWallpaper { it.copy(lockWallpaper = it.lockWallpaper.copy(enabled = enabled)) }
                }
                if (settings.lockWallpaper.enabled) {
                    SettingRow(stringResource(R.string.intention), settings.lockWallpaper.intention.ifBlank { none }) {
                        dialog = SettingsDialog.INTENTION
                    }
                    ToggleRow(stringResource(R.string.show_quote), settings.lockWallpaper.showQuote, stringResource(R.string.show_quote_detail)) { show ->
                        viewModel.updateLockWallpaper { it.copy(lockWallpaper = it.lockWallpaper.copy(showQuote = show)) }
                    }
                    if (settings.lockWallpaper.showQuote) {
                        SettingRow(stringResource(R.string.quotes), "${settings.lockWallpaper.quotes.size}") {
                            dialog = SettingsDialog.QUOTES
                        }
                    }
                    ToggleRow(stringResource(R.string.show_screen_time), settings.lockWallpaper.showScreenTime) { show ->
                        viewModel.updateLockWallpaper { it.copy(lockWallpaper = it.lockWallpaper.copy(showScreenTime = show)) }
                    }
                    ToggleRow(stringResource(R.string.dark_background), settings.lockWallpaper.darkBackground, stringResource(R.string.dark_background_detail)) { dark ->
                        viewModel.updateLockWallpaper { it.copy(lockWallpaper = it.lockWallpaper.copy(darkBackground = dark)) }
                    }
                    SettingRow(stringResource(R.string.apply_now), detail = stringResource(R.string.apply_now_detail), onClick = viewModel::applyLockWallpaperNow)
                }
            }
        }

        item { SectionTitle(stringResource(R.string.general)) }
        item {
            SettingsGroup(section = stringResource(R.string.general)) {
                SettingRow(stringResource(R.string.guide_open), onClick = onOpenGuide)
                SettingRow(stringResource(R.string.set_default_launcher), onClick = viewModel::openDefaultLauncherSettings)
                SettingRow(stringResource(R.string.backup)) { exportLauncher.launch("enkrateia-backup.json") }
                SettingRow(stringResource(R.string.restore)) { restoreLauncher.launch(arrayOf("application/json", "text/plain")) }
            }
        }

        item { SectionTitle(stringResource(R.string.hidden_apps)) }
        item {
            if (hiddenApps.isEmpty()) {
                Footnote(stringResource(R.string.no_hidden_apps))
            } else {
                SettingsGroup(section = stringResource(R.string.hidden_apps)) {
                    hiddenApps.forEach { app ->
                        SettingRow(app.label, stringResource(R.string.unhide)) { viewModel.update { it.unhide(app.key) } }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
    }

    prompt?.let { PermissionPromptDialog(it, onDismiss = { prompt = null }) }
    when (dialog) {
        SettingsDialog.SWIPE_LEFT, SettingsDialog.SWIPE_RIGHT -> {
            val direction = if (dialog == SettingsDialog.SWIPE_LEFT) SwipeDirection.LEFT else SwipeDirection.RIGHT
            AppPickerDialog(
                apps = visibleApps,
                title = stringResource(if (direction == SwipeDirection.LEFT) R.string.swipe_left else R.string.swipe_right),
                selectedKey = if (direction == SwipeDirection.LEFT) settings.swipeLeftApp else settings.swipeRightApp,
                allowNone = true,
                onPick = { app -> viewModel.update { it.withSwipeApp(direction, app?.key) }; dialog = null },
                onDismiss = { dialog = null },
            )
        }
        SettingsDialog.FAVOURITES -> FavouritesDialog(
            favourites = settings.favourites.mapNotNull { key -> everyApp.firstOrNull { it.key.value == key } },
            onMove = { app, offset -> viewModel.update { it.moveFavourite(app.key.value, offset) } },
            onRemove = { app -> viewModel.update { it.toggleFavourite(app.key) } },
            onAdd = { dialog = SettingsDialog.ADD_FAVOURITE },
            onDismiss = { dialog = null },
        )
        SettingsDialog.ADD_FAVOURITE -> AppPickerDialog(
            apps = visibleApps.filterNot { it.isFavourite },
            onPick = { app ->
                app?.let { picked -> viewModel.update { it.toggleFavourite(picked.key) } }
                dialog = SettingsDialog.FAVOURITES
            },
            onDismiss = { dialog = SettingsDialog.FAVOURITES },
        )
        SettingsDialog.DNS_PROVIDER -> DnsProviderDialog(
            current = settings.dnsProvider,
            customHost = settings.customDnsHost,
            onConfirm = { provider, host -> viewModel.selectDns(provider, host); dialog = null },
            onDismiss = { dialog = null },
        )
        SettingsDialog.OPEN_TIMER_APPS -> MultiAppPickerDialog(
            apps = everyApp,
            title = stringResource(R.string.open_timer_apps_title),
            selectedPackages = settings.openTimerPackages,
            onConfirm = { selected -> viewModel.update { it.copy(openTimerPackages = selected) }; dialog = null },
            onDismiss = { dialog = null },
        )
        SettingsDialog.PAUSE_APPS -> MultiAppPickerDialog(
            apps = everyApp,
            title = stringResource(R.string.pause_apps_title),
            message = stringResource(R.string.pause_apps_detail),
            selectedPackages = settings.mindfulDelayPackages,
            onConfirm = { selected -> viewModel.update { it.copy(mindfulDelayPackages = selected) }; dialog = null },
            onDismiss = { dialog = null },
        )
        SettingsDialog.SESSION_TIMER_APPS -> MultiAppPickerDialog(
            apps = everyApp,
            title = stringResource(R.string.ask_duration_apps_title),
            message = stringResource(R.string.ask_duration_detail),
            selectedPackages = settings.sessionTimerPackages,
            onConfirm = { selected -> viewModel.update { it.copy(sessionTimerPackages = selected) }; dialog = null },
            onDismiss = { dialog = null },
        )
        SettingsDialog.ALLOWLIST -> MultiAppPickerDialog(
            apps = everyApp,
            title = stringResource(R.string.allowed_apps, settings.notificationAllowlist.size),
            selectedPackages = settings.notificationAllowlist,
            onConfirm = { selected -> viewModel.update { it.copy(notificationAllowlist = selected) }; dialog = null },
            onDismiss = { dialog = null },
        )
        SettingsDialog.CITY -> CityPickerDialog(
            current = settings.weatherCity,
            search = viewModel::searchCities,
            onPick = { viewModel.saveWeatherCity(it); dialog = null },
            onDismiss = { dialog = null },
        )
        SettingsDialog.INTENTION -> TextInputDialog(
            initial = settings.lockWallpaper.intention,
            label = stringResource(R.string.intention),
            onConfirm = { text ->
                viewModel.updateLockWallpaper { it.copy(lockWallpaper = it.lockWallpaper.copy(intention = text)) }
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SettingsDialog.QUOTES -> QuotesDialog(
            quotes = settings.lockWallpaper.quotes,
            onAdd = { text, author -> viewModel.updateLockWallpaper { it.copy(lockWallpaper = it.lockWallpaper.addQuote(text, author)) } },
            onRemove = { text -> viewModel.updateLockWallpaper { it.copy(lockWallpaper = it.lockWallpaper.removeQuote(text)) } },
            onRemoveAll = { viewModel.updateLockWallpaper { it.copy(lockWallpaper = it.lockWallpaper.removeAllQuotes()) } },
            onRestoreDefaults = { viewModel.updateLockWallpaper { it.copy(lockWallpaper = it.lockWallpaper.restoreDefaultQuotes()) } },
            onDismiss = { dialog = null },
        )
        SettingsDialog.QUICK_BUTTONS -> QuickButtonsDialog(
            selected = settings.quickActions,
            onToggle = { action -> viewModel.update { it.copy(quickActions = it.quickActions.toggle(action)) } },
            onMove = { action, offset -> viewModel.update { it.copy(quickActions = it.quickActions.move(action, offset)) } },
            onDismiss = { dialog = null },
        )
        SettingsDialog.RESTORE_CONFIRM -> AlertDialog(
            onDismissRequest = { dialog = null },
            text = { Text(stringResource(R.string.restore_confirm)) },
            confirmButton = {
                TextButton(onClick = { restoreUri?.let(viewModel::restoreBackup); dialog = null }) {
                    Text(stringResource(R.string.restore))
                }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text(stringResource(R.string.cancel)) } },
        )
        null -> Unit
    }
}

@Composable
private fun dnsLabel(provider: DnsProvider, customHost: String): String = when (provider) {
    DnsProvider.ADGUARD -> stringResource(R.string.dns_adguard)
    DnsProvider.MULLVAD -> stringResource(R.string.dns_mullvad)
    DnsProvider.CUSTOM -> customHost.ifBlank { stringResource(R.string.dns_custom) }
}

@Composable
private fun DnsProviderDialog(
    current: DnsProvider,
    customHost: String,
    onConfirm: (DnsProvider, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var selected by remember { mutableStateOf(current) }
    var host by remember { mutableStateOf(customHost) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dns_provider)) },
        text = {
            androidx.compose.foundation.layout.Column {
                DnsProvider.values().forEach { provider ->
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = provider },
                    ) {
                        RadioButton(selected = selected == provider, onClick = { selected = provider })
                        Text(dnsLabel(provider, ""))
                    }
                }
                if (selected == DnsProvider.CUSTOM) {
                    OutlinedTextField(
                        value = host,
                        onValueChange = { host = it },
                        singleLine = true,
                        label = { Text(stringResource(R.string.dns_custom_hint)) },
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(selected, host) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

private fun ClockStyle.label() = when (this) {
    ClockStyle.RING -> R.string.clock_style_ring
    ClockStyle.PLAIN -> R.string.clock_style_plain
}

private fun ClockFormat.label() = when (this) {
    ClockFormat.SYSTEM -> R.string.follow_system
    ClockFormat.TWELVE_HOUR -> R.string.clock_12
    ClockFormat.TWENTY_FOUR_HOUR -> R.string.clock_24
}


private fun HomeTextSize.label() = when (this) {
    HomeTextSize.SMALL -> R.string.size_small
    HomeTextSize.MEDIUM -> R.string.size_medium
    HomeTextSize.LARGE -> R.string.size_large
}

@Composable
private fun FavouritesDialog(
    favourites: List<DisplayedApp>,
    onMove: (DisplayedApp, Int) -> Unit,
    onRemove: (DisplayedApp) -> Unit,
    onAdd: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.favourite_apps, favourites.size)) },
        text = {
            LazyColumn {
                items(favourites, key = { it.key.value }) { app ->
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(app.label, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onMove(app, -1) }) { Text("↑") }
                        TextButton(onClick = { onMove(app, 1) }) { Text("↓") }
                        TextButton(onClick = { onRemove(app) }) { Text("✕") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) } },
        dismissButton = { TextButton(onClick = onAdd) { Text(stringResource(R.string.add_app)) } },
    )
}

private val PAUSE_LENGTHS = listOf(5, 10, 15)

private fun nextPauseLength(current: Int) = PAUSE_LENGTHS.firstOrNull { it > current } ?: PAUSE_LENGTHS.first()

@Composable
private fun hoursLabel(hours: ActiveHours): String {
    val format = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
    return stringResource(R.string.hours_range, LocalTime.of(hours.startHour, 0).format(format), LocalTime.of(hours.endHour, 0).format(format))
}

private fun needsNotificationPermission(context: Context) =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuotesDialog(
    quotes: List<String>,
    onAdd: (text: String, author: String) -> Unit,
    onRemove: (String) -> Unit,
    onRemoveAll: () -> Unit,
    onRestoreDefaults: () -> Unit,
    onDismiss: () -> Unit,
) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var confirmingDeleteAll by rememberSaveable { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, bottom = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.quotes_title, quotes.size),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            FilledTonalButton(onClick = { adding = true }, shape = CircleShape) {
                Text(stringResource(R.string.add_quote))
            }
            QuotesMenu(
                hasQuotes = quotes.isNotEmpty(),
                onDeleteAll = { confirmingDeleteAll = true },
                onRestoreDefaults = onRestoreDefaults,
            )
        }
        if (quotes.isEmpty()) {
            Text(
                text = stringResource(R.string.quotes_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(start = 24.dp, end = 12.dp, bottom = 24.dp)) {
                items(quotes.asReversed(), key = { it }) { quote ->
                    QuoteRow(quote = quote, onRemove = { onRemove(quote) })
                }
            }
        }
    }
    if (adding) {
        AddQuoteDialog(
            onSave = { text, author -> onAdd(text, author); adding = false },
            onDismiss = { adding = false },
        )
    }
    if (confirmingDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmingDeleteAll = false },
            text = { Text(stringResource(R.string.delete_all_quotes_confirm, quotes.size)) },
            confirmButton = {
                TextButton(onClick = { onRemoveAll(); confirmingDeleteAll = false }) {
                    Text(stringResource(R.string.delete_all), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmingDeleteAll = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun QuotesMenu(hasQuotes: Boolean, onDeleteAll: () -> Unit, onRestoreDefaults: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Text("⋮", style = MaterialTheme.typography.titleLarge)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, shape = MaterialTheme.shapes.large) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.restore_default_quotes)) },
                onClick = { open = false; onRestoreDefaults() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.delete_all), color = MaterialTheme.colorScheme.error) },
                enabled = hasQuotes,
                onClick = { open = false; onDeleteAll() },
            )
        }
    }
}

@Composable
private fun QuoteRow(quote: String, onRemove: () -> Unit) {
    val text = quote.substringBefore("\n— ")
    val author = quote.substringAfter("\n— ", missingDelimiterValue = "")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            if (author.isNotEmpty()) {
                Text(
                    text = "— $author",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        IconButton(onClick = onRemove) {
            Text("✕", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AddQuoteDialog(onSave: (text: String, author: String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    var author by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_quote)) },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(stringResource(R.string.quote_text)) },
                    placeholder = { Text(stringResource(R.string.add_quote_hint)) },
                    minLines = 4,
                    maxLines = 8,
                    shape = MaterialTheme.shapes.large,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text(stringResource(R.string.quote_author)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                )
                Text(
                    text = stringResource(R.string.quote_preview_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            TextButton(enabled = text.isNotBlank(), onClick = { onSave(text, author) }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun QuickButtonsDialog(
    selected: List<QuickAction>,
    onToggle: (QuickAction) -> Unit,
    onMove: (QuickAction, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val ordered = selected + QuickAction.entries.filterNot { it in selected }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quick_buttons)) },
        text = {
            Column {
                ordered.forEach { action ->
                    val index = selected.indexOf(action)
                    val enabled = index >= 0
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { onToggle(action) },
                    ) {
                        Checkbox(checked = enabled, onCheckedChange = null, modifier = Modifier.padding(horizontal = 12.dp))
                        Icon(
                            painter = painterResource(action.icon()),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.5f),
                            modifier = Modifier.padding(end = 12.dp).size(20.dp),
                        )
                        Text(
                            text = stringResource(action.label()),
                            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        MoveButton("↑", enabled && index > 0) { onMove(action, -1) }
                        MoveButton("↓", enabled && index < selected.lastIndex) { onMove(action, 1) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) } },
    )
}

@Composable
private fun MoveButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.2f),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
