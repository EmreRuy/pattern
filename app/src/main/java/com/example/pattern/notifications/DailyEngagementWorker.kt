package com.example.pattern.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.pattern.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Lead Expert Implementation:
 * DailyEngagementWorker handles periodic notifications using WorkManager.
 * This is the battery-efficient way to send "sometimes" notifications.
 */
@HiltWorker
class DailyEngagementWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val notificationHelper: NotificationHelper,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val tips = listOf(
            R.string.notification_tip_consistency_title to R.string.notification_tip_consistency_message,
            R.string.notification_tip_progress_title to R.string.notification_tip_progress_message,
            R.string.notification_tip_small_wins_title to R.string.notification_tip_small_wins_message,
            R.string.notification_tip_stacking_title to R.string.notification_tip_stacking_message
        )

        val randomTip = tips.random()
        
        notificationHelper.showGeneralNotification(
            title = randomTip.first,
            message = randomTip.second
        )

        return Result.success()
    }
}
