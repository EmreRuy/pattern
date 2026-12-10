package com.example.pattern.domain.usecase

import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.model.XPDistribution
import kotlinx.collections.immutable.toImmutableSet
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.DayOfWeek

class XPDistributionTest {

    private fun habit(id: Int, type: HabitType, durationInMinutes: Int? = null) = Habit(
        id = id,
        name = "Habit $id",
        type = type,
        durationInMinutes = durationInMinutes,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "⭐",
        isCompleted = false,
        createdAt = 0L,
        accentColorHex = "#264653",
        reminderTime = null,
        motivation = null
    )

    private fun earned(habitId: Int, date: String, xp: Int) =
        HabitDailyState(habitId = habitId, date = date, isCompleted = true, xpEarned = xp)

    @Test
    fun `XP is what the completions earned, by type`() {
        val habits = listOf(habit(1, HabitType.BUILD, 60), habit(2, HabitType.QUIT), habit(3, HabitType.TASK))
        val history = listOf(
            // Earned while the Grow habit lasted 30 minutes: it keeps 20, not the 30 it would earn now.
            earned(1, "2026-01-05", 20),
            earned(2, "2026-01-05", 20),
            earned(2, "2026-01-06", 20),
            earned(3, "2026-01-05", 15),
            HabitDailyState(habitId = 3, date = "2026-01-06")
        )

        assertEquals(
            XPDistribution(buildXP = 20, quitXP = 40, taskXP = 15, totalXP = 75),
            calculateXPDistribution(habits, history)
        )
    }

    @Test
    fun `XP of a habit that is gone is left out`() {
        val history = listOf(earned(1, "2026-01-05", 15), earned(9, "2026-01-05", 20))

        assertEquals(
            XPDistribution(taskXP = 15, totalXP = 15),
            calculateXPDistribution(listOf(habit(1, HabitType.TASK)), history)
        )
    }

    @Test
    fun `no completion earns no XP`() {
        assertEquals(XPDistribution(), calculateXPDistribution(listOf(habit(1, HabitType.TASK)), emptyList()))
    }
}
