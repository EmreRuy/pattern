package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import com.example.pattern.domain.model.DayCompletion
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.repository.DailyLogRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.streak.StreakCalculatorImpl
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate

class GetHabitProjectionDataUseCaseTest {

    private val today = LocalDate.of(2026, 1, 5)

    private fun habit(id: Int, startDate: LocalDate = today) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "",
        isCompleted = false,
        createdAt = 0L,
        accentColorHex = "#264653",
        reminderTime = null,
        motivation = null,
        startDate = startDate
    )

    private fun state(habitId: Int, isCompleted: Boolean) =
        HabitDailyState(habitId = habitId, date = today.toString(), isCompleted = isCompleted)

    private suspend fun completions(
        habits: List<Habit>,
        states: List<HabitDailyState> = emptyList()
    ): Map<LocalDate, DayCompletion> {
        val habitRepository = mockk<HabitRepository> {
            every { getAllHabitsStream() } returns flowOf(habits)
        }
        val dailyLogRepository = mockk<DailyLogRepository> {
            every { getCompletedDatesStream() } returns flowOf(emptyMap())
            every { getDailyStatesInRangeStream(any(), any()) } returns flowOf(states)
        }
        val useCase = GetHabitProjectionDataUseCase(habitRepository, dailyLogRepository, StreakCalculatorImpl())
        return useCase(today).first().completions
    }

    @Test
    fun `completion counts only completed habits`() = runTest {
        val completions = completions(
            habits = listOf(habit(1), habit(2), habit(3)),
            states = listOf(state(1, true), state(2, false))
        )

        assertEquals(DayCompletion(completed = 1, scheduled = 3), completions[today])
    }

    @Test
    fun `completion ignores habits that are not scheduled or no longer exist`() = runTest {
        val completions = completions(
            habits = listOf(habit(1), habit(2, startDate = today.plusDays(1))),
            states = listOf(state(1, true), state(2, true), state(99, true))
        )

        assertEquals(DayCompletion(completed = 1, scheduled = 1), completions[today])
    }

    @Test
    fun `days without scheduled habits have an empty completion`() = runTest {
        val completion = completions(listOf(habit(1))).getValue(today.minusDays(1))

        assertEquals(DayCompletion(completed = 0, scheduled = 0), completion)
        assertEquals(0f, completion.fraction)
    }

    @Test
    fun `completion is empty if there are no habits at all`() = runTest {
        assertEquals(DayCompletion(completed = 0, scheduled = 0), completions(emptyList())[today])
    }

    @Test
    fun `completion covers exactly the loaded range`() = runTest {
        val completions = completions(listOf(habit(1, startDate = today.minusYears(1))))

        assertEquals(today.minusMonths(3), completions.keys.min())
        assertEquals(today.plusMonths(1), completions.keys.max())
    }
}
