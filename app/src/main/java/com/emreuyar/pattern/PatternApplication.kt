package com.emreuyar.pattern

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.emreuyar.pattern.data.billing.ProAccessRefresher
import com.emreuyar.pattern.data.scheduler.RemindersOnThisDevice
import com.emreuyar.pattern.notifications.DailyEngagementWorker
import com.emreuyar.pattern.notifications.NotificationHelper
import com.emreuyar.pattern.platform.ResumedActivityTracker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class PatternApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var resumedActivityTracker: ResumedActivityTracker

    @Inject
    lateinit var proAccessRefresher: ProAccessRefresher

    @Inject
    lateinit var remindersOnThisDevice: RemindersOnThisDevice

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        // Accessing notificationHelper ensures it's initialized and the channel is created.
        notificationHelper.javaClass

        registerActivityLifecycleCallbacks(resumedActivityTracker)
        ProcessLifecycleOwner.get().lifecycle.addObserver(proAccessRefresher)
        remindersOnThisDevice.setUpOnFirstLaunch()
        scheduleDailyEngagementWork()
    }

    private fun scheduleDailyEngagementWork() {
        val workRequest = PeriodicWorkRequestBuilder<DailyEngagementWorker>(
            24, TimeUnit.HOURS // Repeat every 24 hours
        )
            .setInitialDelay(12, TimeUnit.HOURS) // Start after some delay
            .addTag("daily_engagement")
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_engagement_work",
            ExistingPeriodicWorkPolicy.KEEP, // Keep existing work to avoid resetting the timer
            workRequest
        )
    }
}
