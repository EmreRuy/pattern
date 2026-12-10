package com.example.pattern.domain.model

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import java.time.LocalDate

/** What the user enters to create or edit a habit. */
data class HabitDraft(
    val name: String,
    val type: HabitType,
    val iconCode: String,
    val accentColorHex: String,
    val scheduledDays: Collection<DayOfWeek>,
    val durationInMinutes: Int,
    val taskCount: Int,
    val reminderTime: String?,
    val motivation: String
) {
    fun toHabit(id: Int, createdAt: Long, startDate: LocalDate) = Habit(
        id = id,
        name = name.trim(),
        type = type,
        durationInMinutes = durationInMinutes.coerceAtLeast(1).takeIf { type == HabitType.BUILD },
        taskCount = taskCount.takeIf { type == HabitType.TASK },
        iconCode = iconCode,
        accentColorHex = accentColorHex,
        reminderTime = reminderTime,
        motivation = motivation.trim().ifEmpty { null },
        isCompleted = false,
        createdAt = createdAt,
        startDate = startDate,
        scheduledDays = scheduledDays.toImmutableSet()
    )
}
