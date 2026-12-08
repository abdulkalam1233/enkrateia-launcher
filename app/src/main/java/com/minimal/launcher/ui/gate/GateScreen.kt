package com.minimal.launcher.ui.gate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.domain.LaunchDecision
import com.minimal.launcher.domain.toShortText
import com.minimal.launcher.ui.GateRequest
import kotlinx.coroutines.delay

@Composable
fun GateScreen(request: GateRequest, onProceed: (sessionMinutes: Int?) -> Unit, onDismiss: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, alignment = androidx.compose.ui.Alignment.CenterVertically),
        ) {
            when (val decision = request.decision) {
                is LaunchDecision.Pause -> PauseContent(request.app.label, decision, onProceed, onDismiss)
                is LaunchDecision.LimitReached -> {
                    Text(
                        text = stringResource(R.string.gate_limit, decision.used.toShortText(), decision.limit.toShortText(), request.app.label),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.go_back)) }
                    TextButton(onClick = { onProceed(null) }) { Text(stringResource(R.string.open_anyway)) }
                }
                is LaunchDecision.FocusBlocked -> {
                    Text(
                        text = stringResource(R.string.gate_focus, request.app.label, decision.scheduleName),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.go_back)) }
                }
                LaunchDecision.Allow -> LaunchedEffect(Unit) { onProceed(null) }
            }
        }
    }
}

@Composable
private fun PauseContent(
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
    if (pause.seconds > 0) {
        Text(text = stringResource(R.string.gate_pause), style = MaterialTheme.typography.displayLarge)
        Text(text = stringResource(R.string.gate_pause_detail, label), style = MaterialTheme.typography.bodyLarge)
    }
    when {
        remaining > 0 -> TextButton(onClick = {}, enabled = false) { Text(stringResource(R.string.wait_seconds, remaining)) }
        pause.askDuration -> DurationChoices(onPick = onProceed)
        else -> TextButton(onClick = { onProceed(null) }) { Text(stringResource(R.string.open_app, label)) }
    }
    TextButton(onClick = onDismiss) { Text(stringResource(R.string.go_back)) }
}

@Composable
private fun DurationChoices(onPick: (Int) -> Unit) {
    Text(text = stringResource(R.string.how_long), style = MaterialTheme.typography.headlineMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SESSION_MINUTES.forEach { minutes ->
            TextButton(onClick = { onPick(minutes) }) { Text(stringResource(R.string.minutes_option, minutes)) }
        }
    }
}

private val SESSION_MINUTES = listOf(5, 10, 15, 30)
