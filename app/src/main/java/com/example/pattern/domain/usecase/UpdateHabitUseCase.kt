package com.example.pattern.domain.usecase

import com.example.pattern.domain.experience.ExperienceUtils
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitDraft
import com.example.pattern.domain.repository.DailyLogRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.scheduler.ReminderScheduler
import com.example.pattern.domain.time.AppClock
import javax.inject.Inject

class UpdateHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val reminderScheduler: ReminderScheduler,
    private val clock: AppClock
) {
    /** Does nothing if the habit has been deleted in the meantime. */
    suspend operator fun invoke(habitId: Int, draft: HabitDraft) {
        val updated = habitRepository.withTransaction {
            val current = habitRepository.getHabitOnce(habitId) ?: return@withTransaction null
            val updated = draft.toHabit(current.id, current.createdAt, current.startDate, current.endDate)
            habitRepository.updateHabit(updated)
            if (updated.type != current.type) resetToday(current)
            updated
        }
        if (updated != null) reminderScheduler.schedule(updated)
    }

    /** Progress cannot be carried over to another type, and neither can the XP earned with it. */
    private suspend fun resetToday(habit: Habit) {
        val today = clock.today().toString()
        val state = dailyLogRepository.getDailyStateOnce(habit.id, today) ?: return
        dailyLogRepository.upsertDailyState(HabitDailyState(habitId = habit.id, date = today))
        if (state.isCompleted) dailyLogRepository.addXP(-ExperienceUtils.calculateHabitXP(habit, state))
    }
}
