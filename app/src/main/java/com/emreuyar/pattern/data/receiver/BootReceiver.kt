package com.emreuyar.pattern.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.scheduler.ReminderScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "BootReceiver"

/** The events after which alarms are gone or set for the wrong time, and must be set again. */
private val RescheduleActions = setOf(
    Intent.ACTION_BOOT_COMPLETED,
    Intent.ACTION_TIMEZONE_CHANGED,
    Intent.ACTION_TIME_CHANGED,
    "android.intent.action.QUICKBOOT_POWERON"
)

/** Sets every habit's reminder again after a reboot or a change of time or time zone. */
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: HabitRepository

    @Inject
    lateinit var scheduler: ReminderScheduler

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in RescheduleActions) return

        val pendingResult = goAsync()
        scope.launch {
            try {
                repository.getAllHabitsStream().first()
                    .filter { it.reminderTime != null }
                    .forEach(scheduler::schedule)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to set the reminders again after ${intent.action}", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
