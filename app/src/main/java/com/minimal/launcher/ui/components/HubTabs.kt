package com.minimal.launcher.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R

enum class HubTab(@DrawableRes val icon: Int, @StringRes val label: Int) {
    USAGE(R.drawable.ic_usage, R.string.screen_time),
    SETTINGS(R.drawable.ic_settings, R.string.settings),
}

@Composable
fun HubTabs(selected: HubTab, onSelect: (HubTab) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HubTab.values().forEach { tab ->
            val tint = MaterialTheme.colorScheme.onBackground.copy(alpha = if (tab == selected) 1f else 0.45f)
            TextButton(onClick = { onSelect(tab) }) {
                Icon(painterResource(tab.icon), contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                Text(
                    text = stringResource(tab.label),
                    color = tint,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}
