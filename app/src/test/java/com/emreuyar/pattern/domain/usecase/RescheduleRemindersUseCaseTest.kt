package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.scheduler.ReminderScheduler
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.DayOfWeek

class RescheduleRemindersUseCaseTest {

    private val withReminder = habit(id = 1, reminderTime = "09:00")
    private val withoutReminder = habit(id = 2, reminderTime = null)
    private val repository = mockk<HabitRepository> {
        every { getAllHabitsStream() } returns flowOf(listOf(withReminder, withoutReminder))
    }
    private val scheduler = mockk<ReminderScheduler>(relaxUnitFun = true)

    @Test
    fun `sets the reminder of every habit that has one`() = runTest {
        RescheduleRemindersUseCase(repository, scheduler)()

        verify(exactly = 1) { scheduler.schedule(withReminder) }
        verify(exactly = 0) { scheduler.schedule(withoutReminder) }
    }

    private fun habit(id: Int, reminderTime: String?) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "📚",
        createdAt = 0L,
        accentColorHex = "#A6BFE8",
        reminderTime = reminderTime,
        motivation = null
    )
}
