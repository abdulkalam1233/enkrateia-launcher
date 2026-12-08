package com.minimal.launcher.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.domain.toShortText
import com.minimal.launcher.ui.InsightsState
import com.minimal.launcher.ui.components.Caption
import com.minimal.launcher.ui.components.SectionTitle
import com.minimal.launcher.ui.components.SettingRow
import java.time.Duration
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun InsightsScreen(state: InsightsState, onGrantAccess: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 32.dp, vertical = 24.dp),
    ) {
        item { SectionTitle(stringResource(R.string.screen_time)) }
        if (!state.hasAccess) {
            item { SettingRow(stringResource(R.string.grant_usage_access), onClick = onGrantAccess) }
            return@LazyColumn
        }
        item {
            Text(text = state.today.toShortText(), style = MaterialTheme.typography.displayLarge)
            Caption(stringResource(R.string.today))
        }
        item { SectionTitle(stringResource(R.string.last_7_days)) }
        val longest = state.week.maxOfOrNull { it.second }?.takeIf { !it.isZero } ?: Duration.ofMinutes(1)
        items(state.week, key = { it.first.toString() }) { (date, total) ->
            DayBar(
                label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                total = total,
                fraction = total.toMillis().toFloat() / longest.toMillis(),
            )
        }
        item { SectionTitle(stringResource(R.string.today)) }
        items(state.topApps, key = { it.first }) { (label, duration) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = label, style = MaterialTheme.typography.bodyLarge)
                Caption(duration.toShortText())
            }
        }
    }
}

@Composable
private fun DayBar(label: String, total: Duration, fraction: Float) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(40.dp))
        Box(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .height(8.dp)
                    .background(MaterialTheme.colorScheme.onBackground),
            )
        }
        Caption(total.toShortText(), modifier = Modifier.width(64.dp))
    }
}
