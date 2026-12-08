package com.minimal.launcher.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import com.minimal.launcher.domain.DisplayedApp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import kotlin.math.abs
import java.time.format.DateTimeFormatter

private const val SWIPE_THRESHOLD_PX = 120f

@Composable
fun HomeScreen(
    favourites: List<DisplayedApp>,
    onLaunch: (DisplayedApp) -> Unit,
    onSwipeUp: () -> Unit,
    onSwipeDown: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var drag by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 32.dp, vertical = 48.dp)
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = { onLongPress() })
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { drag = Offset.Zero },
                    onDrag = { change, amount ->
                        change.consume()
                        drag += amount
                    },
                    onDragEnd = {
                        val vertical = abs(drag.y) >= abs(drag.x)
                        when {
                            vertical && drag.y <= -SWIPE_THRESHOLD_PX -> onSwipeUp()
                            vertical && drag.y >= SWIPE_THRESHOLD_PX -> onSwipeDown()
                            !vertical && drag.x <= -SWIPE_THRESHOLD_PX -> onSwipeLeft()
                            !vertical && drag.x >= SWIPE_THRESHOLD_PX -> onSwipeRight()
                        }
                    },
                )
            },
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        ClockHeader()
        if (favourites.isEmpty()) {
            Text(
                text = stringResource(R.string.no_favourites),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            )
        }
        favourites.forEach { app ->
            Text(
                text = app.label,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.clickable { onLaunch(app) },
            )
        }
    }
}

@Composable
private fun ClockHeader() {
    val now by produceState(LocalDateTime.now()) {
        while (true) {
            delay(1_000)
            value = LocalDateTime.now()
        }
    }
    Column {
        Text(text = now.format(DateTimeFormatter.ofPattern("HH:mm")), style = MaterialTheme.typography.displayLarge)
        Text(text = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), style = MaterialTheme.typography.bodyLarge)
    }
}
