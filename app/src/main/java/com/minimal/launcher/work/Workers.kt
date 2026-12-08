package com.minimal.launcher.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.workDataOf
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.minimal.launcher.MinimalApp
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class WellbeingWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as MinimalApp).container
        val settings = container.settingsRepository.settings.first()
        container.grayscaleController.sync(settings)
        container.limitNotifier.notifyExceeded(settings, container::labelFor)
        container.waterReminder.remindIfDue(settings.waterReminder)
        return Result.success()
    }
}

class LockWallpaperWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as MinimalApp).container
        val settings = container.settingsRepository.settings.first().lockWallpaper
        val rotateOnly = inputData.getBoolean(KEY_ROTATE_QUOTE, false)
        if (!settings.enabled || (rotateOnly && (!settings.showQuote || settings.quotes.size < 2))) return Result.success()
        return if (container.lockWallpaperApplier.apply(settings)) Result.success() else Result.retry()
    }

    companion object {
        const val KEY_ROTATE_QUOTE = "rotate_quote"
    }
}

object WorkScheduler {
    fun schedule(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.enqueueUniquePeriodicWork(
            "wellbeing",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<WellbeingWorker>(15, TimeUnit.MINUTES).build(),
        )
        workManager.enqueueUniquePeriodicWork(
            "lock_wallpaper",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<LockWallpaperWorker>(1, TimeUnit.HOURS).build(),
        )
    }

    fun rotateLockQuote(context: Context) {
        val request = OneTimeWorkRequestBuilder<LockWallpaperWorker>()
            .setInputData(workDataOf(LockWallpaperWorker.KEY_ROTATE_QUOTE to true))
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork("rotate_lock_quote", ExistingWorkPolicy.REPLACE, request)
    }

    fun refreshLockWallpaperNow(context: Context) {
        WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<LockWallpaperWorker>().build())
    }
}
