package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitConsistency
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.model.TimePeriod
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

class FocusTest {

    /** A Wednesday. */
    private val today = LocalDate.of(2026, 12, 9)
    private val created = today.minusDays(PatternWindowDays)
    private val zone = ZoneId.of("Europe/Istanbul")

    private val habit = Habit(
        id = 1,
        name = "Journal",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "✍️",
        isCompleted = false,
        createdAt = created.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        accentColorHex = "#F2C6A0",
        reminderTime = null,
        motivation = null
    )

    private val needsAttention = listOf(HabitConsistency(1, "Journal", "✍️", "#F2C6A0", completed = 9, scheduled = 30))

    /** Every past day of the window, except those on [missed]. */
    private fun doneExcept(vararg missed: DayOfWeek): Set<LocalDate> =
        generateSequence(created) { it.plusDays(1) }
            .takeWhile { it.isBefore(today) }
            .filter { it.dayOfWeek !in missed }
            .toSet()

    @Test
    fun `the weak day is the day of the week the habit is missed on`() {
        assertEquals(DayOfWeek.SATURDAY, weakDayOf(habit, doneExcept(DayOfWeek.SATURDAY), today))
    }

    @Test
    fun `there is no weak day when the habit is missed evenly`() {
        assertNull(weakDayOf(habit, emptySet(), today))
        assertNull(weakDayOf(habit, doneExcept(), today))
    }

    @Test
    fun `a day of the week due too rarely is not called weak`() {
        val started = today.minusDays(14)
        val newHabit = habit.copy(
            createdAt = started.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            startDate = started
        )
        assertNull(weakDayOf(newHabit, doneExcept(DayOfWeek.SATURDAY), today))
    }

    @Test
    fun `focus advises on the habit that needs attention most`() {
        val focus = focusFor(doneExcept(DayOfWeek.SATURDAY), bestTime = TimePeriod.MORNING)

        assertEquals(1, focus?.habit?.habitId)
        assertEquals(DayOfWeek.SATURDAY, focus?.weakDay)
        assertEquals(TimePeriod.MORNING, focus?.bestTime)
    }

    @Test
    fun `focus is left out without a habit or a reason`() {
        assertNull(calculateFocus(emptyList(), listOf(habit), emptyList(), emptyMap(), today, zone, TimePeriod.MORNING))
        assertNull(focusFor(doneExcept(), bestTime = null))
    }

    @Test
    fun `the best time is not advised for a habit already done mostly then`() {
        val dates = doneExcept()
        val mornings = dates.map { date ->
            HabitDailyState(
                habitId = 1,
                date = date.toString(),
                isCompleted = true,
                completedAtMs = date.atTime(8, 0).atZone(zone).toInstant().toEpochMilli()
            )
        }

        assertNull(focusFor(dates, bestTime = TimePeriod.MORNING, history = mornings))
        assertEquals(TimePeriod.EVENING, focusFor(dates, bestTime = TimePeriod.EVENING, history = mornings)?.bestTime)
    }

    private fun focusFor(
        dates: Set<LocalDate>,
        bestTime: TimePeriod?,
        history: List<HabitDailyState> = emptyList()
    ) = calculateFocus(needsAttention, listOf(habit), history, mapOf(1 to dates), today, zone, bestTime)
}
