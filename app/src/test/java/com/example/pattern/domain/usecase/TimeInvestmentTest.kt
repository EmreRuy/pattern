package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

class TimeInvestmentTest {

    private val today = LocalDate.of(2026, 12, 9)
    private val minute = 60_000L

    private fun habit(id: Int) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.BUILD,
        durationInMinutes = 20,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "📚",
        isCompleted = false,
        createdAt = 0L,
        accentColorHex = "#A6BFE8",
        reminderTime = null,
        motivation = null
    )

    private fun spent(habitId: Int, daysAgo: Long, minutes: Long, completed: Boolean = true) = HabitDailyState(
        habitId = habitId,
        date = today.minusDays(daysAgo).toString(),
        accumulatedTimeMs = minutes * minute,
        isCompleted = completed
    )

    @Test
    fun `time of the last 30 days is summed and compared with the 30 days before`() {
        val result = calculateTimeInvestment(
            habits = listOf(habit(1)),
            history = listOf(spent(1, 0, 20), spent(1, 29, 10), spent(1, 30, 15), spent(1, 59, 5), spent(1, 60, 40)),
            today = today
        )

        assertEquals(30 * minute, result.totalMs)
        assertEquals(20 * minute, result.previousTotalMs)
    }

    @Test
    fun `time counts whether or not the habit was finished`() {
        val result = calculateTimeInvestment(listOf(habit(1)), listOf(spent(1, 1, 12, completed = false)), today)

        assertEquals(12 * minute, result.totalMs)
    }

    @Test
    fun `the habits with the most time come first, at most three`() {
        val result = calculateTimeInvestment(
            habits = (1..4).map(::habit),
            history = listOf(spent(1, 1, 10), spent(2, 1, 40), spent(3, 1, 25), spent(4, 1, 5), spent(2, 2, 5)),
            today = today
        )

        assertEquals(listOf(2, 3, 1), result.topHabits.map { it.habitId })
        assertEquals(45 * minute, result.topHabits.first().timeMs)
        assertEquals(85 * minute, result.totalMs)
    }

    @Test
    fun `habits without time and deleted habits are left out`() {
        val result = calculateTimeInvestment(
            habits = listOf(habit(1), habit(2)),
            history = listOf(spent(1, 1, 0), spent(3, 1, 30)),
            today = today
        )

        assertTrue(result.topHabits.isEmpty())
        assertEquals(0L, result.totalMs)
    }
}
