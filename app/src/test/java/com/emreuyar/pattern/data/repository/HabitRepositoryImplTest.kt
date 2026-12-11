package com.emreuyar.pattern.data.repository

import com.emreuyar.pattern.data.local.dao.HabitDao
import com.emreuyar.pattern.data.local.entity.Habit
import com.emreuyar.pattern.data.local.entity.HabitType
import com.emreuyar.pattern.domain.model.Habit as DomainHabit
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate

class HabitRepositoryImplTest {

    private val habit = Habit(
        id = 1,
        name = "Read",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = 0b1111111,
        iconCode = "📖",
        startDate = "2026-01-05"
    )

    private fun emissionsOf(vararg lists: List<Habit>): List<List<DomainHabit>> = runBlocking {
        val dao = mockk<HabitDao> { every { getAllHabits() } returns flowOf(*lists) }
        HabitRepositoryImpl(mockk(), dao, mockk()).getAllHabitsStream().toList()
    }

    @Test
    fun `a change of scheduled days is emitted`() {
        val emissions = emissionsOf(listOf(habit), listOf(habit.copy(scheduledDays = 0b0000001)))

        assertEquals(2, emissions.size)
        assertEquals(setOf(DayOfWeek.MONDAY), emissions.last().single().scheduledDays)
    }

    @Test
    fun `a change of start date is emitted`() {
        val emissions = emissionsOf(listOf(habit), listOf(habit.copy(startDate = "2026-02-02")))

        assertEquals(2, emissions.size)
        assertEquals(LocalDate.of(2026, 2, 2), emissions.last().single().startDate)
    }

    @Test
    fun `an unchanged list is not emitted again`() {
        val emissions = emissionsOf(listOf(habit), listOf(habit.copy()))

        assertEquals(1, emissions.size)
    }
}
