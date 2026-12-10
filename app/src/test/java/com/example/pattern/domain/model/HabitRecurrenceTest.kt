package com.example.pattern.domain.model

import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableSet
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate

class HabitRecurrenceTest {

    private val baseHabit = Habit(
        id = 1,
        name = "Test",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "🚀",
        isCompleted = false,
        createdAt = 0,
        accentColorHex = "#000000",
        reminderTime = null,
        motivation = null,
        startDate = LocalDate.of(2024, 1, 1) // Monday
    )

    @Test
    fun `isScheduledOn returns false before startDate`() {
        val habit = baseHabit.copy(startDate = LocalDate.of(2024, 1, 10))
        assertFalse(habit.isScheduledOn(LocalDate.of(2024, 1, 9)))
        assertTrue(habit.isScheduledOn(LocalDate.of(2024, 1, 10)))
    }

    @Test
    fun `every day scheduled returns true for all dates from the start`() {
        assertTrue(baseHabit.isScheduledOn(LocalDate.of(2024, 1, 1)))
        assertTrue(baseHabit.isScheduledOn(LocalDate.of(2024, 1, 2)))
        assertTrue(baseHabit.isScheduledOn(LocalDate.of(2024, 5, 20)))
    }

    @Test
    fun `only the scheduled days of the week are due`() {
        val habit = baseHabit.copy(
            scheduledDays = persistentSetOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        )

        assertTrue(habit.isScheduledOn(LocalDate.of(2024, 1, 1)), "Monday")
        assertFalse(habit.isScheduledOn(LocalDate.of(2024, 1, 2)), "Tuesday")
        assertTrue(habit.isScheduledOn(LocalDate.of(2024, 1, 3)), "Wednesday")
        assertFalse(habit.isScheduledOn(LocalDate.of(2024, 1, 4)), "Thursday")
        assertTrue(habit.isScheduledOn(LocalDate.of(2024, 1, 5)), "Friday")
        assertFalse(habit.isScheduledOn(LocalDate.of(2024, 1, 6)), "Saturday")
        assertFalse(habit.isScheduledOn(LocalDate.of(2024, 1, 7)), "Sunday")
    }

    @Test
    fun `no scheduled day is never due`() {
        val habit = baseHabit.copy(scheduledDays = persistentSetOf())
        assertFalse(habit.isScheduledOn(LocalDate.of(2024, 1, 1)))
    }
}
