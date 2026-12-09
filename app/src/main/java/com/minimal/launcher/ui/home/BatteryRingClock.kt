package com.minimal.launcher.ui.home

import com.minimal.launcher.domain.Weather
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.minimal.launcher.R
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

data class BatteryState(val percent: Int, val charging: Boolean)

private val LowBattery = Color(0xFFFF6B6B)
private const val LOW_BATTERY_PERCENT = 15

@Composable
fun BatteryRingClock(time: String, timeStyle: TextStyle, scale: Float, weather: Weather?) {
    val battery = rememberBatteryState()
    val sweep by animateFloatAsState(battery.percent / 100f, animationSpec = tween(800), label = "battery")
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    val arc = if (battery.percent <= LOW_BATTERY_PERCENT && !battery.charging) LowBattery else MaterialTheme.colorScheme.primary
    val ringSize = (250 * scale).dp

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(ringSize)) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val stroke = 6.dp.toPx()
            val inset = stroke / 2
            val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(track, 0f, 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke))
            drawArc(arc, -90f, 360f * sweep, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = time, style = timeStyle)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (battery.charging) {
                    Icon(
                        painter = painterResource(R.drawable.ic_bolt),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
                weather?.let { RingWeather(it) }
            }
        }
    }
}

@Composable
private fun RingWeather(weather: Weather) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    weather.iconRes()?.let { icon ->
        Icon(
            painter = painterResource(icon),
            contentDescription = weather.condition.label,
            tint = muted,
            modifier = Modifier.padding(start = 4.dp, end = 6.dp).size(18.dp),
        )
    }
    Text(text = weather.temperatureText, style = MaterialTheme.typography.bodyMedium, color = muted)
}

@Composable
private fun rememberBatteryState(): BatteryState {
    val context = LocalContext.current
    var state by remember { mutableStateOf(BatteryState(percent = 0, charging = false)) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                state = intent.toBatteryState()
            }
        }
        val sticky = context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        sticky?.let { state = it.toBatteryState() }
        onDispose { context.unregisterReceiver(receiver) }
    }
    return state
}

private fun Intent.toBatteryState(): BatteryState {
    val level = getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
    val scale = getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
    val status = getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    return BatteryState(percent = level * 100 / scale, charging = charging)
}
