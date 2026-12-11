package com.emreuyar.pattern.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.emreuyar.pattern.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Sends the periodic engagement notification. WorkManager runs it when the system finds it
 * convenient, which saves battery for a notification that has no exact time.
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
