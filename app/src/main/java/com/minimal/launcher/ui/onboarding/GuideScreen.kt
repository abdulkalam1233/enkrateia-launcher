package com.minimal.launcher.ui.onboarding

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minimal.launcher.R
import kotlinx.coroutines.launch

private class GuideTip(@DrawableRes val icon: Int, @StringRes val action: Int, @StringRes val result: Int)

private class GuidePage(@DrawableRes val icon: Int, @StringRes val title: Int, @StringRes val subtitle: Int, val tips: List<GuideTip>)

private val GUIDE_PAGES = listOf(
    GuidePage(
        R.drawable.ic_touch, R.string.guide_home_title, R.string.guide_home_subtitle,
        listOf(
            GuideTip(R.drawable.ic_arrow_up, R.string.guide_swipe_up, R.string.guide_swipe_up_result),
            GuideTip(R.drawable.ic_arrow_down, R.string.guide_swipe_down, R.string.guide_swipe_down_result),
            GuideTip(R.drawable.ic_swap, R.string.guide_swipe_side, R.string.guide_swipe_side_result),
            GuideTip(R.drawable.ic_settings, R.string.guide_long_press, R.string.guide_long_press_result),
            GuideTip(R.drawable.ic_lock, R.string.guide_double_tap, R.string.guide_double_tap_result),
        ),
    ),
    GuidePage(
        R.drawable.ic_apps, R.string.guide_apps_title, R.string.guide_apps_subtitle,
        listOf(
            GuideTip(R.drawable.ic_search, R.string.guide_search, R.string.guide_search_result),
            GuideTip(R.drawable.ic_touch, R.string.guide_app_menu, R.string.guide_app_menu_result),
            GuideTip(R.drawable.ic_flashlight, R.string.guide_quick, R.string.guide_quick_result),
        ),
    ),
    GuidePage(
        R.drawable.ic_usage, R.string.guide_time_title, R.string.guide_time_subtitle,
        listOf(
            GuideTip(R.drawable.ic_usage, R.string.guide_usage, R.string.guide_usage_result),
            GuideTip(R.drawable.ic_timer, R.string.guide_limit, R.string.guide_limit_result),
            GuideTip(R.drawable.ic_stopwatch, R.string.guide_pause, R.string.guide_pause_result),
            GuideTip(R.drawable.ic_alarm, R.string.guide_how_long, R.string.guide_how_long_result),
        ),
    ),
    GuidePage(
        R.drawable.ic_moon, R.string.guide_focus_title, R.string.guide_focus_subtitle,
        listOf(
            GuideTip(R.drawable.ic_moon, R.string.guide_schedules, R.string.guide_schedules_result),
            GuideTip(R.drawable.ic_bell, R.string.guide_filter, R.string.guide_filter_result),
            GuideTip(R.drawable.ic_shield, R.string.guide_strict, R.string.guide_strict_result),
        ),
    ),
    GuidePage(
        R.drawable.ic_lock, R.string.guide_lock_title, R.string.guide_lock_subtitle,
        listOf(
            GuideTip(R.drawable.ic_lock, R.string.guide_wallpaper, R.string.guide_wallpaper_result),
            GuideTip(R.drawable.ic_quote, R.string.guide_quotes, R.string.guide_quotes_result),
            GuideTip(R.drawable.ic_water, R.string.guide_water, R.string.guide_water_result),
        ),
    ),
    GuidePage(
        R.drawable.ic_settings, R.string.guide_settings_title, R.string.guide_settings_subtitle,
        listOf(
            GuideTip(R.drawable.ic_search, R.string.guide_find, R.string.guide_find_result),
            GuideTip(R.drawable.ic_save, R.string.guide_backup, R.string.guide_backup_result),
            GuideTip(R.drawable.ic_touch, R.string.guide_again, R.string.guide_again_result),
        ),
    ),
)

@Composable
fun GuideScreen(onDone: () -> Unit) {
    val pagerState = rememberPagerState { GUIDE_PAGES.size }
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == GUIDE_PAGES.lastIndex
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.guide_step, pagerState.currentPage + 1, GUIDE_PAGES.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            TextButton(onClick = onDone, enabled = !isLast, modifier = Modifier.alpha(if (isLast) 0f else 1f)) {
                Text(stringResource(R.string.skip))
            }
        }
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            GuidePageContent(GUIDE_PAGES[index])
        }
        PageDots(count = GUIDE_PAGES.size, current = pagerState.currentPage)
        Button(
            onClick = {
                if (isLast) onDone() else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp).height(56.dp),
        ) {
            Text(stringResource(if (isLast) R.string.guide_finish else R.string.next), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun GuidePageContent(page: GuidePage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(start = 4.dp, top = 24.dp)
                .size(64.dp)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainer),
        ) {
            Icon(painterResource(page.icon), contentDescription = null, modifier = Modifier.size(30.dp))
        }
        Text(
            text = stringResource(page.title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(start = 4.dp, top = 20.dp),
        )
        Text(
            text = stringResource(page.subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 24.dp),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.outlineVariant),
        ) {
            page.tips.forEach { TipRow(it) }
        }
    }
}

@Composable
private fun TipRow(tip: GuideTip) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            Icon(painterResource(tip.icon), contentDescription = null, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(stringResource(tip.action), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(tip.result),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PageDots(count: Int, current: Int) {
    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        repeat(count) { index ->
            val selected = index == current
            val width by animateDpAsState(if (selected) 20.dp else 6.dp, label = "dotWidth")
            val color by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                label = "dotColor",
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}
