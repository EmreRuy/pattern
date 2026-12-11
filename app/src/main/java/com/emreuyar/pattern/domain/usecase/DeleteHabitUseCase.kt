package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.scheduler.ReminderScheduler
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DeleteHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val reminderScheduler: ReminderScheduler
) {
    /**
     * Deletes the habit with its days and cancels its reminder. Once started, it runs to the end even
     * if the caller is cancelled, so that a reminder never outlives its habit.
     */
    suspend operator fun invoke(habitId: Int) = withContext(NonCancellable) {
        val habit = habitRepository.getHabitOnce(habitId) ?: return@withContext
        habitRepository.deleteHabit(habit)
        reminderScheduler.cancel(habitId)
    }
}
