package com.emreuyar.pattern.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.emreuyar.pattern.BuildConfig
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.scheduler.ReminderScheduler
import com.emreuyar.pattern.notifications.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "AlarmReceiver"

/**
 * Shows a habit's reminder when its alarm goes off, and sets the next one. The work runs after
 * goAsync(), so the broadcast stays alive until it is done.
 */
@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: HabitRepository

    @Inject
    lateinit var scheduler: ReminderScheduler

    @Inject
    lateinit var notificationHelper: NotificationHelper

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMIND) return

        val habitId = intent.getIntExtra(EXTRA_HABIT_ID, -1)
        if (habitId == -1) return

        val pendingResult = goAsync()
        scope.launch {
            try {
                remind(habitId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to remind of habit $habitId", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        /** The action of a reminder's alarm; built from the application id, so it follows a rename. */
        val ACTION_REMIND = "${BuildConfig.APPLICATION_ID}.ACTION_REMINDER"

        /** The habit a reminder is for. */
        const val EXTRA_HABIT_ID = "HABIT_ID"
    }

    private suspend fun remind(habitId: Int) {
        val habit = repository.getHabitOnce(habitId) ?: return
        if (habit.reminderTime == null) return

        // The next reminder is set first, so that failing to show this one does not end them.
        scheduler.schedule(habit)

        val isQuietTime = repository.getSettingsOnce()?.isQuietTime() ?: false
        if (!isQuietTime) {
            notificationHelper.showHabitReminder(
                habitId = habit.id,
                habitName = habit.name,
                motivation = habit.motivation
            )
        }
    }
}
