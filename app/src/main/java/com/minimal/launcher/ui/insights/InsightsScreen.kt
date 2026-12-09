package com.minimal.launcher.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import java.time.LocalDate
import com.minimal.launcher.ui.TaskStats
import androidx.compose.foundation.lazy.LazyListScope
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        state.tasks?.let { tasks -> taskSection(tasks) }
        item { SectionTitle(stringResource(R.string.screen_time)) }
        if (!state.hasAccess) {
            item { SettingRow(stringResource(R.string.grant_usage_access), onClick = onGrantAccess) }
            return@LazyColumn
        }
        item {
            SummaryCard(caption = stringResource(R.string.today), value = state.today.toShortText())
        }
        item { SectionTitle(stringResource(R.string.last_7_days)) }
        val longest = state.week.maxOfOrNull { it.second }?.takeIf { !it.isZero } ?: Duration.ofMinutes(1)
        items(state.week, key = { it.first.toString() }) { (date, total) ->
            DayBar(
                label = date.shortDayName(),
                value = total.toShortText(),
                fraction = total.toMillis().toFloat() / longest.toMillis(),
            )
        }
        item { SectionTitle(stringResource(R.string.today)) }
        items(state.topApps, key = { it.first }) { (label, duration) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = label, style = MaterialTheme.typography.bodyLarge)
                Caption(duration.toShortText())
            }
        }
    }
}

private fun LazyListScope.taskSection(tasks: TaskStats) {
    item { SectionTitle(stringResource(R.string.tasks_done)) }
    item {
        SummaryCard(
            caption = stringResource(R.string.today),
            value = tasks.today.toString(),
            detail = stringResource(R.string.task_streak, tasks.streak),
        )
    }
    val most = tasks.week.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    items(tasks.week, key = { "tasks-${it.first}" }) { (date, count) ->
        DayBar(label = date.shortDayName(), value = count.toString(), fraction = count.toFloat() / most, showEmpty = true)
    }
}

@Composable
private fun SummaryCard(caption: String, value: String, detail: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(24.dp),
    ) {
        Caption(caption)
        Text(text = value, style = MaterialTheme.typography.displayMedium)
        detail?.let { Caption(it) }
    }
}

private fun LocalDate.shortDayName() = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())

@Composable
private fun DayBar(label: String, value: String, fraction: Float, showEmpty: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(40.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (showEmpty && fraction == 0f) 0f else fraction.coerceIn(0.03f, 1f))
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Caption(value, modifier = Modifier.width(64.dp))
    }
}
