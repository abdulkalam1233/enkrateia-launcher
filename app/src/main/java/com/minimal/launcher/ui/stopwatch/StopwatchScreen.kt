package com.minimal.launcher.ui.stopwatch

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import com.minimal.launcher.R
import com.minimal.launcher.domain.Stopwatch
import com.minimal.launcher.domain.formatStopwatch

@Composable
fun StopwatchScreen(stopwatch: Stopwatch, onChange: (Stopwatch) -> Unit) {
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(stopwatch.isRunning) {
        now = SystemClock.elapsedRealtime()
        while (stopwatch.isRunning) withFrameMillis { now = SystemClock.elapsedRealtime() }
    }
    val tabular = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Light)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.stopwatch).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ElapsedTime(formatStopwatch(stopwatch.elapsed(now)), tabular)
        LazyColumn(modifier = Modifier.weight(1f)) {
            itemsIndexed(stopwatch.laps.asReversed()) { index, total ->
                val number = stopwatch.laps.size - index
                val previous = stopwatch.laps.getOrNull(number - 2) ?: 0L
                LapRow(number, total - previous, total)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            val secondary = if (stopwatch.isRunning) R.string.lap else R.string.reset
            Pill(
                text = stringResource(secondary),
                container = MaterialTheme.colorScheme.surfaceContainer,
                content = MaterialTheme.colorScheme.onSurface,
                enabled = !stopwatch.isReset,
                modifier = Modifier.weight(1f),
            ) {
                val clock = SystemClock.elapsedRealtime()
                onChange(if (stopwatch.isRunning) stopwatch.lap(clock) else stopwatch.reset())
            }
            Pill(
                text = stringResource(if (stopwatch.isRunning) R.string.pause else R.string.start),
                container = MaterialTheme.colorScheme.primary,
                content = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.weight(1f),
            ) {
                val clock = SystemClock.elapsedRealtime()
                onChange(if (stopwatch.isRunning) stopwatch.pause(clock) else stopwatch.start(clock))
            }
        }
    }
}

@Composable
private fun LapRow(number: Int, split: Long, total: Long) {
    val style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum")
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(stringResource(R.string.lap_number, number), style = style, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(formatStopwatch(split), style = style, modifier = Modifier.weight(1f))
        Text(formatStopwatch(total), style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Pill(
    text: String,
    container: Color,
    content: Color,
    modifier: Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(56.dp)
            .clip(CircleShape)
            .background(if (enabled) container else container.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = if (enabled) content else content.copy(alpha = 0.4f))
    }
}

@Composable
private fun ElapsedTime(text: String, style: TextStyle) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
        val fitting = with(LocalDensity.current) { (maxWidth / (text.length * DIGIT_WIDTH_EM)).toSp() }
        Text(
            text = text,
            style = style.copy(fontSize = minOf(fitting.value, MAX_TIME_SP).sp, lineHeight = TextUnit.Unspecified),
            maxLines = 1,
            softWrap = false,
        )
    }
}

private const val DIGIT_WIDTH_EM = 0.62f
private const val MAX_TIME_SP = 88f
