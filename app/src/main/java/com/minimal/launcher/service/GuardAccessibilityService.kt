package com.minimal.launcher.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.minimal.launcher.MinimalApp
import com.minimal.launcher.R
import com.minimal.launcher.domain.LaunchDecision
import com.minimal.launcher.domain.LaunchGate
import com.minimal.launcher.domain.LauncherSettings
import com.minimal.launcher.domain.ShortFormVideo
import com.minimal.launcher.domain.formatClock
import com.minimal.launcher.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.LocalDateTime

class GuardAccessibilityService : AccessibilityService() {

    private val container get() = (application as MinimalApp).container
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val launchableCache = mutableMapOf<String, Boolean>()

    private lateinit var overlay: TimerOverlay
    private var settings = LauncherSettings()
    private var foregroundPackage: String? = null
    private var foregroundSinceMillis = 0L
    private var lastShortFormCheckMillis = 0L
    private var lastShortFormToastMillis = 0L

    override fun onServiceConnected() {
        running = this
        overlay = TimerOverlay(this)
        scope.launch { container.settingsRepository.settings.collect { settings = it } }
        scope.launch { tick() }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && isAppWindow(packageName)) {
            onForegroundChanged(packageName)
        }
        if (settings.blockShortVideos && packageName in ShortFormVideo.packages) {
            blockShortFormFeed(packageName)
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (running === this) running = null
        if (::overlay.isInitialized) overlay.hide()
        scope.cancel()
        super.onDestroy()
    }

    private fun isAppWindow(packageName: String): Boolean =
        packageName == this.packageName || launchableCache.getOrPut(packageName) {
            packageManager.getLaunchIntentForPackage(packageName) != null
        }

    private fun onForegroundChanged(packageName: String) {
        val previous = foregroundPackage
        if (packageName == previous) return
        foregroundPackage = packageName
        foregroundSinceMillis = System.currentTimeMillis()
        val session = container.sessionTracker.session.value
        if (session != null && previous == session.packageName && packageName == this.packageName) {
            container.sessionTracker.end()
        }
        renderOverlay()
        guardOpen(packageName, onlyStrict = false)
    }

    private suspend fun tick() {
        var seconds = 0
        while (scope.isActive) {
            delay(TICK_MILLIS)
            seconds += 1
            endSessionIfOver()
            renderOverlay()
            if (seconds % STRICT_RECHECK_SECONDS == 0) foregroundPackage?.let { guardOpen(it, onlyStrict = true) }
        }
    }

    private fun renderOverlay() {
        val packageName = foregroundPackage
        val now = System.currentTimeMillis()
        val session = container.sessionTracker.session.value
        val text = when {
            packageName == null || packageName == this.packageName -> null
            session?.packageName == packageName -> formatClock(session.remainingMillis(now))
            settings.showsOpenTimer(packageName) -> formatClock(now - foregroundSinceMillis)
            else -> null
        }
        if (text == null) overlay.hide() else overlay.show(text)
    }

    private fun endSessionIfOver() {
        val session = container.sessionTracker.session.value ?: return
        if (!session.isOver(System.currentTimeMillis())) return
        container.sessionTracker.end()
        if (foregroundPackage == session.packageName) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            container.limitNotifier.notifySessionOver(container.labelFor(session.packageName), session.minutes)
        }
    }

    private fun guardOpen(packageName: String, onlyStrict: Boolean) {
        if (packageName == this.packageName || container.sessionTracker.isAllowedTemporarily(packageName)) return
        val pausesHere = !onlyStrict && settings.pausesOutsideLauncher(packageName)
        if (!settings.strictMode && !pausesHere) return
        scope.launch {
            val used = withContext(Dispatchers.IO) {
                if (packageName in settings.dailyLimitsMinutes) container.usageRepository.usedToday(packageName)
                else Duration.ZERO
            }
            val decision = LaunchGate.decide(packageName, settings, used, LocalDateTime.now())
            val gated = (settings.strictMode && LaunchGate.blocksOutsideLauncher(decision)) ||
                (pausesHere && decision is LaunchDecision.Pause)
            if (gated && foregroundPackage == packageName) {
                showBlockedScreen(packageName)
            }
        }
    }

    private fun showBlockedScreen(packageName: String) {
        performGlobalAction(GLOBAL_ACTION_HOME)
        val intent = Intent(this, MainActivity::class.java)
            .setAction(MainActivity.ACTION_SHOW_BLOCKED)
            .putExtra(MainActivity.EXTRA_PACKAGE, packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun blockShortFormFeed(packageName: String) {
        val now = System.currentTimeMillis()
        if (now - lastShortFormCheckMillis < SHORT_FORM_THROTTLE_MILLIS) return
        lastShortFormCheckMillis = now
        val root = rootInActiveWindow ?: return
        val onFeed = ShortFormVideo.viewIdsFor(packageName).any { id ->
            root.findAccessibilityNodeInfosByViewId(id).any { it.isVisibleToUser }
        }
        if (!onFeed) return
        performGlobalAction(GLOBAL_ACTION_BACK)
        if (now - lastShortFormToastMillis > SHORT_FORM_TOAST_GAP_MILLIS) {
            lastShortFormToastMillis = now
            Toast.makeText(this, R.string.short_video_blocked, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        @Volatile
        private var running: GuardAccessibilityService? = null

        fun lockScreen(): Boolean =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                running?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN) == true

        private const val TICK_MILLIS = 1_000L
        private const val STRICT_RECHECK_SECONDS = 60
        private const val SHORT_FORM_THROTTLE_MILLIS = 400L
        private const val SHORT_FORM_TOAST_GAP_MILLIS = 3_000L
    }
}
