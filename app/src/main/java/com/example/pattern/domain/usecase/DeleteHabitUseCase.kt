package com.example.pattern.domain.usecase

import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.scheduler.ReminderScheduler
import javax.inject.Inject

class DeleteHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val reminderScheduler: ReminderScheduler
) {
    suspend operator fun invoke(habitId: Int) {
        val habit = habitRepository.getHabitOnce(habitId) ?: return
        habitRepository.deleteHabit(habit)
        reminderScheduler.cancel(habitId)
    }
}
