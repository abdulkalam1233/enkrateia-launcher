package com.minimal.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.domain.DisplayedApp

@Composable
fun SectionTitle(text: String) {
    if (isSearching()) return
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, top = 28.dp, bottom = 10.dp),
    )
}

@Composable
fun ScreenTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge,
        modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 8.dp),
    )
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

private val LocalInGroup = staticCompositionLocalOf { false }

val LocalSettingsQuery = compositionLocalOf { "" }

@Composable
private fun isSearching() = LocalSettingsQuery.current.isNotBlank()

private val LocalSection = staticCompositionLocalOf<String?> { null }

@Composable
private fun matchesQuery(vararg texts: String?): Boolean {
    val query = LocalSettingsQuery.current.trim()
    if (query.isEmpty()) return true
    return (texts.toList() + LocalSection.current).any { it != null && textMatches(it, query) }
}

private const val MIN_STEM = 4

private fun textMatches(text: String, query: String): Boolean {
    if (text.contains(query, ignoreCase = true)) return true
    val words = text.lowercase().split(Regex("[^a-z0-9]+")).filter { it.length >= MIN_STEM }
    return query.lowercase().split(Regex("\\s+")).all { term ->
        words.any { word -> word.startsWith(term) || (term.length >= MIN_STEM && term.startsWith(word)) }
    }
}

@Composable
fun SettingsGroup(modifier: Modifier = Modifier, section: String? = null, content: @Composable ColumnScope.() -> Unit) {
    if (isSearching()) {
        CompositionLocalProvider(LocalSection provides section) {
            Column(modifier = modifier.fillMaxWidth(), content = content)
        }
        return
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.outlineVariant),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        CompositionLocalProvider(LocalInGroup provides true) { content() }
    }
}

@Composable
fun Footnote(text: String) {
    if (isSearching()) return
    Caption(text, modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp))
}

@Composable
private fun RowCard(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val standalone = !LocalInGroup.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (standalone) Modifier.padding(vertical = 4.dp).clip(MaterialTheme.shapes.large) else Modifier)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun RowText(title: String, detail: String?, modifier: Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        detail?.let { Caption(it) }
    }
}

@Composable
fun SettingRow(title: String, value: String? = null, detail: String? = null, onClick: () -> Unit) {
    if (!matchesQuery(title, detail)) return
    RowCard(onClick) {
        RowText(title, detail, Modifier.weight(1f))
        value?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 160.dp),
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun ToggleRow(title: String, checked: Boolean, detail: String? = null, onChange: (Boolean) -> Unit) {
    if (!matchesQuery(title, detail)) return
    RowCard(onClick = { onChange(!checked) }) {
        RowText(title, detail, Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
fun AppPickerDialog(
    apps: List<DisplayedApp>,
    onPick: (DisplayedApp?) -> Unit,
    onDismiss: () -> Unit,
    title: String? = null,
    selectedKey: String? = null,
    allowNone: Boolean = false,
) {
    var query by remember { mutableStateOf("") }
    val shown = apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.large,
        title = title?.let { { Text(it, style = MaterialTheme.typography.titleLarge) } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PickerSearchField(query) { query = it }
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    if (allowNone && query.isBlank()) {
                        item(key = "none") {
                            PickerRow(stringResource(R.string.none_gesture_off), selected = selectedKey == null, muted = true) { onPick(null) }
                        }
                    }
                    items(shown, key = { it.key.value }) { app ->
                        PickerRow(app.label, selected = app.key.value == selectedKey) { onPick(app) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun SelectionBar(count: Int, allSelected: Boolean, onToggleAll: () -> Unit) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(start = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.selected_count, count),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onToggleAll) {
                Text(stringResource(if (allSelected) R.string.clear_all_apps else R.string.select_all_apps))
            }
        }
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
    }
}

@Composable
fun SettingsSearchField(query: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    TextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text(stringResource(R.string.search_settings), color = MaterialTheme.colorScheme.onSurfaceVariant) },
        singleLine = true,
        shape = CircleShape,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        trailingIcon = if (query.isEmpty()) null else {
            { TextButton(onClick = { onChange("") }) { Text(stringResource(R.string.clear)) } }
        },
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun PickerSearchField(query: String, onChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text(stringResource(R.string.search_apps)) },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PickerRow(label: String, selected: Boolean, muted: Boolean = false, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (muted && !selected) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) Text("✓", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun MultiAppPickerDialog(
    apps: List<DisplayedApp>,
    selectedPackages: Set<String>,
    onConfirm: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
    title: String? = null,
    message: String? = null,
) {
    var selected by remember { mutableStateOf(selectedPackages) }
    var query by remember { mutableStateOf("") }
    val shown = apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.large,
        title = title?.let { { Text(it, style = MaterialTheme.typography.titleLarge) } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                message?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                PickerSearchField(query) { query = it }
                val shownPackages = shown.map { it.app.packageName }.toSet()
                val allShownSelected = shownPackages.isNotEmpty() && selected.containsAll(shownPackages)
                SelectionBar(
                    count = selected.size,
                    allSelected = allShownSelected,
                    onToggleAll = { selected = if (allShownSelected) selected - shownPackages else selected + shownPackages },
                )
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(shown, key = { it.key.value }) { app ->
                        val packageName = app.app.packageName
                        PickerRow(app.label, selected = packageName in selected) { selected = selected.toggle(packageName) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(selected) }) { Text(stringResource(R.string.done)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun TextInputDialog(initial: String, label: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(label) }) },
        confirmButton = { TextButton(onClick = { onConfirm(text) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

private fun Set<String>.toggle(value: String) = if (value in this) this - value else this + value
