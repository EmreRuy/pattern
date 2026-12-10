package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.model.StreakInfo
import com.example.pattern.domain.streak.StreakCalculator
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

class BestStreaksTest {

    private val today = LocalDate.of(2026, 12, 9)

    private fun habit(id: Int) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "📚",
        isCompleted = false,
        createdAt = 0L,
        accentColorHex = "#A6BFE8",
        reminderTime = null,
        motivation = null
    )

    /** A calculator that gives each habit the longest streak of [longestById]. */
    private fun calculator(longestById: Map<Int, Int>) =
        mockk<StreakCalculator> {
            every { calculate(any(), any(), any()) } answers {
                val id = firstArg<Habit>().id
                StreakInfo(
                    currentStreak = 0,
                    longestStreak = longestById.getValue(id),
                    totalCompletions = 0
                )
            }
        }

    @Test
    fun `the longest streaks come first and only as many as are listed`() {
        val longest = mapOf(1 to 4, 2 to 12, 3 to 7, 4 to 1)

        val streaks = calculateBestStreaks((1..4).map(::habit), emptyList(), today, calculator(longest))

        assertEquals(BestStreaksSize, streaks.size)
        assertEquals(listOf(12, 7, 4), streaks.map { it.streakCount })
        assertEquals(listOf("Habit 2", "Habit 3", "Habit 1"), streaks.map { it.name })
    }

    @Test
    fun `habits that were never kept up have no streak`() {
        val streaks = calculateBestStreaks(listOf(habit(1), habit(2)), emptyList(), today, calculator(mapOf(1 to 0, 2 to 3)))

        assertEquals(listOf("Habit 2"), streaks.map { it.name })
    }

    @Test
    fun `there are no streaks without habits`() {
        assertTrue(calculateBestStreaks(emptyList(), emptyList(), today, calculator(emptyMap())).isEmpty())
    }
}
