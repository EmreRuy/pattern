package com.emreuyar.pattern.utils

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZonedDateTime

object ReminderUtils {
    /**
     * The next time a reminder at [time] on the [scheduledDays] fires after [now]: today if [time]
     * is still ahead, otherwise on the next scheduled day. Null if no day is scheduled.
     */
    fun calculateNextTrigger(
        time: LocalTime,
        scheduledDays: Set<DayOfWeek>,
        now: ZonedDateTime
    ): ZonedDateTime? {
        val today = now.toLocalDate()
        return (0L..7L)
            .asSequence()
            .map { today.plusDays(it) }
            .filter { it.dayOfWeek in scheduledDays }
            .map { ZonedDateTime.of(it, time, now.zone) }
            .firstOrNull { it.isAfter(now) }
    }
}
