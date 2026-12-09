package com.minimal.launcher

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.minimal.launcher.work.WorkScheduler

class MinimalApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        WorkScheduler.schedule(this)
        container.accessibilityKeeper.ensureEnabled()
        container.legacyGrayscaleCleanup.run()
        registerReceiver(ScreenOffReceiver(), IntentFilter(Intent.ACTION_SCREEN_OFF))
    }

    private class ScreenOffReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            WorkScheduler.rotateLockQuote(context)
        }
    }
}
