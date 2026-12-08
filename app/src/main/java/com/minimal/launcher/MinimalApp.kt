package com.minimal.launcher

import android.app.Application
import com.minimal.launcher.work.WorkScheduler

class MinimalApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        WorkScheduler.schedule(this)
    }
}
