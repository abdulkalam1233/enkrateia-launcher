package com.minimal.launcher.ui.gate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.domain.LaunchDecision
import com.minimal.launcher.domain.toShortText
import com.minimal.launcher.ui.GateRequest
import kotlinx.coroutines.delay

private val SESSION_MINUTES = listOf(5, 10, 15, 30)

@Composable
fun GateScreen(request: GateRequest, onProceed: (sessionMinutes: Int?) -> Unit, onDismiss: () -> Unit) {
    val label = request.app.label
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp),
    ) {
        Spacer(Modifier.weight(1f))
        when (val decision = request.decision) {
            is LaunchDecision.Pause -> PauseContent(label, decision, onProceed, onDismiss)
            is LaunchDecision.LimitReached -> {
                Header(label, stringResource(R.string.gate_limit_title))
                Body(stringResource(R.string.gate_limit, decision.used.toShortText(), decision.limit.toShortText(), label))
                Spacer(Modifier.weight(1f))
                PrimaryPill(stringResource(R.string.go_back), onDismiss)
                GhostPill(stringResource(R.string.open_anyway)) { onProceed(null) }
            }
            is LaunchDecision.FocusBlocked -> {
                Header(label, stringResource(R.string.gate_focus_title))
                Body(stringResource(R.string.gate_focus, label, decision.scheduleName))
                Spacer(Modifier.weight(1f))
                PrimaryPill(stringResource(R.string.go_back), onDismiss)
            }
            LaunchDecision.Allow -> LaunchedEffect(Unit) { onProceed(null) }
        }
    }
}

@Composable
private fun ColumnScope.PauseContent(
    label: String,
    pause: LaunchDecision.Pause,
    onProceed: (sessionMinutes: Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    var remaining by remember { mutableIntStateOf(pause.seconds) }
    LaunchedEffect(Unit) {
        while (remaining > 0) {
            delay(1_000)
            remaining -= 1
        }
    }
    when {
        remaining > 0 -> {
            Header(label, stringResource(R.string.gate_pause))
            Body(stringResource(R.string.gate_pause_detail, label))
            Text(
                text = "$remaining",
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.padding(top = 24.dp),
            )
            Spacer(Modifier.weight(1f))
        }
        pause.askDuration -> {
            Header(label, stringResource(R.string.how_long))
            Body(stringResource(R.string.how_long_detail))
            Spacer(Modifier.height(32.dp))
            DurationGrid(onPick = onProceed)
            Spacer(Modifier.weight(1f))
        }
        else -> {
            Header(label, stringResource(R.string.gate_ready))
            Spacer(Modifier.weight(1f))
            PrimaryPill(stringResource(R.string.open_app, label)) { onProceed(null) }
        }
    }
    GhostPill(stringResource(R.string.go_back), onDismiss)
}

@Composable
private fun Header(appLabel: String, title: String) {
    Text(
        text = appLabel.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = title,
        style = MaterialTheme.typography.displayMedium,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun Body(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp),
    )
}

@Composable
private fun DurationGrid(onPick: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SESSION_MINUTES.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { minutes -> DurationTile(minutes, Modifier.weight(1f)) { onPick(minutes) } }
            }
        }
    }
}

@Composable
private fun DurationTile(minutes: Int, modifier: Modifier, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier
            .height(88.dp)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(20.dp),
    ) {
        Text(text = "$minutes", style = MaterialTheme.typography.headlineLarge)
        Text(
            text = stringResource(R.string.min_short),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
        )
    }
}

@Composable
private fun PrimaryPill(text: String, onClick: () -> Unit) {
    Pill(text, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary, onClick)
}

@Composable
private fun GhostPill(text: String, onClick: () -> Unit) {
    Pill(text, Color.Transparent, MaterialTheme.colorScheme.onSurfaceVariant, onClick)
}

@Composable
private fun Pill(text: String, container: Color, content: Color, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .height(56.dp)
            .clip(CircleShape)
            .background(container)
            .clickable(onClick = onClick),
    ) {
        Text(text = text, style = MaterialTheme.typography.titleMedium, color = content)
    }
}
