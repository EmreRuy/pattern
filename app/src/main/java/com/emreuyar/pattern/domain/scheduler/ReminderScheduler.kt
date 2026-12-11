package com.emreuyar.pattern.domain.scheduler

import com.emreuyar.pattern.domain.model.Habit

interface ReminderScheduler {
    /** Replaces the pending reminder of the [habit] by its next one, if it still has any. */
    fun schedule(habit: Habit)
    fun cancel(habitId: Int)
}
