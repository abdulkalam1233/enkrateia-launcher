package com.minimal.launcher.ui.home

import android.text.format.DateFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.minimal.launcher.R
import com.minimal.launcher.domain.QuickAction
import com.minimal.launcher.ui.components.icon
import com.minimal.launcher.ui.components.label
import com.minimal.launcher.domain.ClockFormat
import com.minimal.launcher.domain.ClockStyle
import com.minimal.launcher.domain.DisplayedApp
import com.minimal.launcher.domain.HomeAppearance
import com.minimal.launcher.ui.HomeWidgets
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs

private const val SWIPE_THRESHOLD_PX = 120f

@Composable
fun HomeScreen(
    favourites: List<DisplayedApp>,
    widgets: HomeWidgets,
    appearance: HomeAppearance,
    onLaunch: (DisplayedApp) -> Unit,
    onSwipeUp: () -> Unit,
    onSwipeDown: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickAction: (QuickAction) -> Unit,
    torchOn: Boolean,
    onRemoveFavourite: (DisplayedApp) -> Unit,
    onMoveFavourite: (DisplayedApp, Int) -> Unit,
    onDoubleTap: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var drag by remember { mutableStateOf(Offset.Zero) }
    var editing by remember { mutableStateOf(false) }
    BackHandler(enabled = editing) { editing = false }
    val scale = appearance.textSize.scale

    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp)
            .pointerInput(onDoubleTap, editing) {
                detectTapGestures(
                    onTap = { if (editing) editing = false },
                    onLongPress = { if (!editing) onOpenSettings() },
                    onDoubleTap = onDoubleTap?.takeUnless { editing }?.let { action -> { action() } },
                )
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
    ) {
        val headerAlignment = if (appearance.clockStyle == ClockStyle.RING) Alignment.CenterHorizontally else Alignment.Start
        Column(
            horizontalAlignment = headerAlignment,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            ClockHeader(appearance, headerAlignment)
            val glance = listOfNotNull(widgets.weather, widgets.nextEvent)
            if (glance.isNotEmpty()) {
                Text(
                    text = glance.joinToString("  ·  "),
                    style = MaterialTheme.typography.bodyMedium.scaled(scale),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = if (headerAlignment == Alignment.CenterHorizontally) TextAlign.Center else TextAlign.Start,
                )
            }
        }
        Spacer(modifier = Modifier.height(48.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(if (editing) 8.dp else 4.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (favourites.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_favourites),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            favourites.forEachIndexed { index, app ->
                FavouriteRow(
                    app = app,
                    style = MaterialTheme.typography.headlineMedium.scaled(scale),
                    editing = editing,
                    canMoveUp = index > 0,
                    canMoveDown = index < favourites.lastIndex,
                    onLaunch = onLaunch,
                    onStartEditing = { editing = true },
                    onRemove = onRemoveFavourite,
                    onMove = onMoveFavourite,
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        if (appearance.quickActions.isNotEmpty() || appearance.showSettingsButton) {
            Row(modifier = Modifier.fillMaxWidth().bleedHorizontally(ICON_BUTTON_INSET)) {
                appearance.quickActions.forEach { action ->
                    val active = action == QuickAction.FLASHLIGHT && torchOn
                    HomeCornerButton(action.icon(), stringResource(action.label()), active) { onQuickAction(action) }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (appearance.showSettingsButton) {
                    HomeCornerButton(R.drawable.ic_settings, stringResource(R.string.settings), onClick = onOpenSettings)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavouriteRow(
    app: DisplayedApp,
    style: TextStyle,
    editing: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onLaunch: (DisplayedApp) -> Unit,
    onStartEditing: () -> Unit,
    onRemove: (DisplayedApp) -> Unit,
    onMove: (DisplayedApp, Int) -> Unit,
) {
    if (!editing) {
        Text(
            text = app.label,
            style = style,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .combinedClickable(onClick = { onLaunch(app) }, onLongClick = onStartEditing)
                .padding(vertical = 6.dp),
        )
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(start = 20.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = app.label, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        InlineAction("↑", enabled = canMoveUp) { onMove(app, -1) }
        InlineAction("↓", enabled = canMoveDown) { onMove(app, 1) }
        InlineAction("✕", enabled = true, tint = Color(0xFFFF6B6B)) { onRemove(app) }
    }
}

@Composable
private fun InlineAction(symbol: String, enabled: Boolean, tint: Color = Color.Unspecified, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleLarge,
            color = when {
                !enabled -> MaterialTheme.colorScheme.outline
                tint != Color.Unspecified -> tint
                else -> MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

@Composable
private fun ClockHeader(appearance: HomeAppearance, horizontal: Alignment.Horizontal) {
    if (!appearance.showClock && !appearance.showDate) return
    val now by produceState(LocalDateTime.now()) {
        while (true) {
            delay(1_000)
            value = LocalDateTime.now()
        }
    }
    val systemUses24Hour = DateFormat.is24HourFormat(LocalContext.current)
    val time = now.format(DateTimeFormatter.ofPattern(clockPattern(appearance.clockFormat, systemUses24Hour)))
    val scale = appearance.textSize.scale
    Column(
        horizontalAlignment = horizontal,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (appearance.showClock && appearance.clockStyle == ClockStyle.RING) {
            BatteryRingClock(time = time, timeStyle = MaterialTheme.typography.displayMedium.scaled(scale), scale = scale)
        } else if (appearance.showClock) {
            Text(text = time, style = MaterialTheme.typography.displayLarge.scaled(scale))
        }
        if (appearance.showDate) {
            Text(
                text = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                style = MaterialTheme.typography.bodyLarge.scaled(scale),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun clockPattern(format: ClockFormat, systemUses24Hour: Boolean) = when (format) {
    ClockFormat.TWELVE_HOUR -> "h:mm"
    ClockFormat.TWENTY_FOUR_HOUR -> "HH:mm"
    ClockFormat.SYSTEM -> if (systemUses24Hour) "HH:mm" else "h:mm"
}

private fun TextStyle.scaled(scale: Float) = copy(
    fontSize = if (fontSize.isSpecified) fontSize * scale else fontSize,
    lineHeight = if (lineHeight.isSpecified) lineHeight * scale else lineHeight,
)

@Composable
private fun HomeCornerButton(icon: Int, description: String, active: Boolean = false, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(icon),
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = if (active) 1f else 0.5f),
        )
    }
}

private val ICON_BUTTON_INSET = 12.dp

private fun Modifier.bleedHorizontally(inset: Dp) = layout { measurable, constraints ->
    val extra = (inset * 2).roundToPx()
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.minWidth + extra, maxWidth = constraints.maxWidth + extra),
    )
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}
