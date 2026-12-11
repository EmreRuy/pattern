package com.emreuyar.pattern.ui.mapper

import com.emreuyar.pattern.domain.model.HabitWithStatus
import com.emreuyar.pattern.ui.model.HabitCardModel

/** The card for a habit on a day, with that day's progress and timer state. */
fun HabitWithStatus.toCardModel(): HabitCardModel {
    return HabitCardModel(
        id = habit.id,
        name = habit.name,
        type = habit.type,
        iconEmoji = habit.iconCode,
        isTaskChecked = dailyState?.isCompleted ?: false,
        completedCount = dailyState?.completedCount ?: 0,
        accentColorHex = habit.accentColorHex,
        durationInMinutes = habit.durationInMinutes,
        taskCount = habit.taskCount,
        accumulatedTimeMs = dailyState?.accumulatedTimeMs ?: 0L,
        activeSessionStartMs = dailyState?.activeSessionStartMs,
        isCompleted = dailyState?.isCompleted ?: false,
        currentStreak = currentStreak,
        isReadOnly = isReadOnly
    )
}
