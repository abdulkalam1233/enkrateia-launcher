package com.minimal.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

data class MenuAction(
    val label: String,
    val detail: String? = null,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

val DestructiveRed = Color(0xFFFF6B6B)

@Composable
fun AppMenu(expanded: Boolean, title: String, groups: List<List<MenuAction>>, onDismiss: () -> Unit) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        offset = DpOffset(0.dp, 4.dp),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 0.dp,
        shadowElevation = 16.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.widthIn(min = 256.dp, max = 320.dp),
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
        )
        groups.filter { it.isNotEmpty() }.forEachIndexed { index, group ->
            if (index > 0) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 4.dp))
            }
            group.forEach { action -> MenuRow(action, onDismiss) }
        }
    }
}

@Composable
private fun MenuRow(action: MenuAction, onDismiss: () -> Unit) {
    val textColor = if (action.destructive) DestructiveRed else MaterialTheme.colorScheme.onSurface
    DropdownMenuItem(
        text = { Text(action.label, style = MaterialTheme.typography.bodyLarge) },
        trailingIcon = action.detail?.let { detail ->
            { Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        },
        onClick = { onDismiss(); action.onClick() },
        colors = MenuDefaults.itemColors(textColor = textColor),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = Modifier.heightIn(min = 48.dp),
    )
}
