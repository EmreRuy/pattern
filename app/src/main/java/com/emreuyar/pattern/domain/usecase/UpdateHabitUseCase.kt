package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.HabitDraft
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.scheduler.ReminderScheduler
import com.emreuyar.pattern.domain.time.AppClock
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
            val updated = draft.toHabit(current.id, current.createdAt, current.startDate)
            habitRepository.updateHabit(updated)
            if (updated.type != current.type) resetToday(current)
            updated
        }
        if (updated != null) reminderScheduler.schedule(updated)
    }

    /**
     * Progress cannot be carried over to another type, and neither can the XP earned with it: today
     * starts over, which takes back today's XP. Earlier days keep theirs.
     */
    private suspend fun resetToday(habit: Habit) {
        val today = clock.today().toString()
        dailyLogRepository.getDailyStateOnce(habit.id, today) ?: return
        dailyLogRepository.upsertDailyState(HabitDailyState(habitId = habit.id, date = today))
    }
}
