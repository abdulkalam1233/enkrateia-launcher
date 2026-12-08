package com.minimal.launcher.ui.focus

import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.domain.DisplayedApp
import com.minimal.launcher.domain.FocusSchedule
import com.minimal.launcher.ui.components.Caption
import com.minimal.launcher.ui.components.MultiAppPickerDialog
import com.minimal.launcher.ui.components.SectionTitle
import com.minimal.launcher.ui.components.SettingRow
import com.minimal.launcher.ui.components.Footnote
import com.minimal.launcher.ui.components.ScreenTitle
import com.minimal.launcher.ui.components.SettingsGroup
import com.minimal.launcher.ui.components.ToggleRow
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

@Composable
fun FocusScreen(
    schedules: List<FocusSchedule>,
    apps: List<DisplayedApp>,
    onSave: (FocusSchedule) -> Unit,
    onDelete: (FocusSchedule) -> Unit,
) {
    var editing by remember { mutableStateOf<FocusSchedule?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        item { ScreenTitle(stringResource(R.string.focus_schedules)) }
        if (schedules.isEmpty()) item { Footnote(stringResource(R.string.no_schedules)) }
        item {
            SettingsGroup(modifier = Modifier.padding(top = 16.dp)) {
                schedules.forEach { schedule ->
                    SettingRow(title = schedule.name, detail = summary(schedule)) { editing = schedule }
                }
                SettingRow(stringResource(R.string.add_schedule)) {
                    editing = FocusSchedule(id = UUID.randomUUID().toString(), name = "Focus")
                }
            }
        }
    }

    editing?.let { schedule ->
        ScheduleEditor(
            initial = schedule,
            apps = apps,
            isNew = schedules.none { it.id == schedule.id },
            onSave = { onSave(it); editing = null },
            onDelete = { onDelete(schedule); editing = null },
            onDismiss = { editing = null },
        )
    }
}

@Composable
private fun ScheduleEditor(
    initial: FocusSchedule,
    apps: List<DisplayedApp>,
    isNew: Boolean,
    onSave: (FocusSchedule) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf(initial) }
    var pickingApps by remember { mutableStateOf(false) }

    fun pickTime(minute: Int, onPicked: (Int) -> Unit) {
        TimePickerDialog(
            context,
            { _, hour, minuteOfHour -> onPicked(hour * 60 + minuteOfHour) },
            minute / 60,
            minute % 60,
            DateFormat.is24HourFormat(context),
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { draft = draft.copy(name = it) },
                    label = { Text(stringResource(R.string.schedule_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                DayChips(draft.days) { draft = draft.copy(days = it) }
                SettingRow(stringResource(R.string.start_time, formatMinute(draft.startMinute))) {
                    pickTime(draft.startMinute) { draft = draft.copy(startMinute = it) }
                }
                SettingRow(stringResource(R.string.end_time, formatMinute(draft.endMinute))) {
                    pickTime(draft.endMinute) { draft = draft.copy(endMinute = it) }
                }
                SettingRow(stringResource(R.string.blocked_apps, draft.blockedPackages.size)) { pickingApps = true }
                ToggleRow(stringResource(R.string.silence_notifications), draft.silenceNotifications) {
                    draft = draft.copy(silenceNotifications = it)
                }
                ToggleRow(stringResource(R.string.grayscale_during_focus), draft.grayscale) {
                    draft = draft.copy(grayscale = it)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(draft.copy(name = draft.name.ifBlank { "Focus" })) }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            Row {
                if (!isNew) TextButton(onClick = onDelete) { Text(stringResource(R.string.delete)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            }
        },
    )

    if (pickingApps) {
        MultiAppPickerDialog(
            apps = apps,
            selectedPackages = draft.blockedPackages,
            onConfirm = { draft = draft.copy(blockedPackages = it); pickingApps = false },
            onDismiss = { pickingApps = false },
        )
    }
}

@Composable
private fun DayChips(days: Set<Int>, onChange: (Set<Int>) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DayOfWeek.values().forEach { day ->
            val selected = day.value in days
            FilterChip(
                selected = selected,
                onClick = { onChange(if (selected) days - day.value else days + day.value) },
                label = { Text(day.getDisplayName(TextStyle.NARROW, Locale.getDefault())) },
            )
        }
    }
}

private fun summary(schedule: FocusSchedule): String {
    val days = DayOfWeek.values().filter { it.value in schedule.days }
        .joinToString(" ") { it.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
    return "$days · ${formatMinute(schedule.startMinute)}–${formatMinute(schedule.endMinute)}"
}

private fun formatMinute(minute: Int): String =
    LocalTime.of(minute / 60, minute % 60).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
