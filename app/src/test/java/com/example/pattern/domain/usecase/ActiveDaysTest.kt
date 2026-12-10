package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

class ActiveDaysTest {

    /** A Sunday, so that the ten weeks since the first Monday are all full. */
    private val today = LocalDate.of(2026, 12, 6)
    private val firstMonday = today.minusWeeks(10).plusDays(1)

    private fun habit(id: Int, days: Set<DayOfWeek> = DayOfWeek.entries.toSet()) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = days.toImmutableSet(),
        iconCode = "📚",
        isCompleted = false,
        createdAt = firstMonday.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        accentColorHex = "#A6BFE8",
        reminderTime = null,
        motivation = null
    )

    /** Every day of the ten weeks, except the first [weeks] of them on the [missed] day. */
    private fun doneExcept(missed: DayOfWeek, weeks: Int): Set<LocalDate> =
        (0L until 70L).map { firstMonday.plusDays(it) }
            .filterTo(HashSet()) { it.dayOfWeek != missed || it >= firstMonday.plusWeeks(weeks.toLong()) }

    @Test
    fun `a day well below the week's average is the weakest, by rounded points`() {
        // Saturday 4 of 10 done; the week 64 of 70, about 91%: 51 points below.
        val analysis = calculateActiveDays(listOf(habit(1)), mapOf(1 to doneExcept(DayOfWeek.SATURDAY, weeks = 6)), today)

        assertEquals(DayOfWeek.SATURDAY.value, analysis.worstDay)
        assertEquals(51, analysis.worstDayGapPercent)
    }

    @Test
    fun `a day only a little below the average is not singled out`() {
        // Saturday 9 of 10 done; the week 69 of 70: 9 points below.
        val analysis = calculateActiveDays(listOf(habit(1)), mapOf(1 to doneExcept(DayOfWeek.SATURDAY, weeks = 1)), today)

        assertNull(analysis.worstDayGapPercent)
    }

    @Test
    fun `a completion on a day the habit is not scheduled for does not count`() {
        val weekdays = DayOfWeek.entries.take(5).toSet()
        val analysis = calculateActiveDays(listOf(habit(1, weekdays)), mapOf(1 to doneExcept(DayOfWeek.FRIDAY, weeks = 0)), today)

        assertEquals(listOf(1f, 1f, 1f, 1f, 1f, 0f, 0f), analysis.dailyRates.map { it.rate })
    }

    @Test
    fun `days without habits do not pull the average down`() {
        val weekdays = DayOfWeek.entries.take(5).toSet()
        // Friday 5 of 10 done; the weekdays 45 of 50, 90%: 40 points below. A plain mean of the seven
        // days, with the weekend at 0%, would put it near the average instead.
        val analysis = calculateActiveDays(listOf(habit(1, weekdays)), mapOf(1 to doneExcept(DayOfWeek.FRIDAY, weeks = 5)), today)

        assertEquals(DayOfWeek.FRIDAY.value, analysis.worstDay)
        assertEquals(40, analysis.worstDayGapPercent)
    }
}
