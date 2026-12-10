package com.example.pattern.data.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.pattern.data.receiver.AlarmReceiver
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.scheduler.ReminderScheduler
import com.example.pattern.utils.ReminderUtils
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException

class AndroidReminderScheduler(
    private val context: Context
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(habit: Habit) {
        val nextTrigger = nextTrigger(habit)
        if (nextTrigger == null) {
            cancel(habit.id)
            return
        }

        val triggerAtMillis = nextTrigger.toInstant().toEpochMilli()
        val pendingIntent = pendingIntent(habit.id)
        if (canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    override fun cancel(habitId: Int) = alarmManager.cancel(pendingIntent(habitId))

    private fun nextTrigger(habit: Habit): ZonedDateTime? {
        val reminderTime = try {
            LocalTime.parse(habit.reminderTime ?: return null)
        } catch (_: DateTimeParseException) {
            return null
        }
        return ReminderUtils.calculateNextTrigger(reminderTime, habit.scheduledDays, ZonedDateTime.now())
    }

    /** Intents that only differ in their extras are equal, so this also finds the one to cancel. */
    private fun pendingIntent(habitId: Int): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.pattern.ACTION_REMINDER"
            putExtra("HABIT_ID", habitId)
        }
        return PendingIntent.getBroadcast(
            context,
            habitId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun canScheduleExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
}
