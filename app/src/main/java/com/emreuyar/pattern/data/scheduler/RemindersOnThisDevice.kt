package com.emreuyar.pattern.data.scheduler

import android.content.Context
import android.util.Log
import com.emreuyar.pattern.di.ApplicationScope
import com.emreuyar.pattern.domain.usecase.RescheduleRemindersUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "RemindersOnThisDevice"

/**
 * Sets every reminder at the first launch on a device. Android's backup brings the habits to a new
 * device but not their alarms, which belong to the old one. A marker in the no-backup folder, which
 * a restore never brings back, tells that first launch apart.
 */
@Singleton
class RemindersOnThisDevice internal constructor(
    private val marker: File,
    private val rescheduleReminders: RescheduleRemindersUseCase,
    private val scope: CoroutineScope
) {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        rescheduleReminders: RescheduleRemindersUseCase,
        @ApplicationScope scope: CoroutineScope
    ) : this(File(context.noBackupFilesDir, "reminders_set"), rescheduleReminders, scope)

    /** Sets the reminders unless they were already set on this device. */
    fun setUpOnFirstLaunch() {
        scope.launch {
            if (marker.exists()) return@launch
            try {
                rescheduleReminders()
                // Only once they are set, so that a failure tries again at the next launch.
                marker.createNewFile()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to set the reminders on this device", e)
            }
        }
    }
}
