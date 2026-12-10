package com.example.pattern.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableSet
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Staff Engineer Refactoring:
 * Clean, immutable domain model for a Habit.
 * Optimized with pre-calculated LocalDate to avoid repeated parsing in performance-critical loops.
 */
@Immutable
data class Habit(
    val id: Int,
    val name: String,
    val type: HabitType,
    val durationInMinutes: Int?,
    /** The days of the week the habit is done on. */
    val scheduledDays: ImmutableSet<DayOfWeek>,
    val iconCode: String,
    val isCompleted: Boolean,
    val createdAt: Long,
    val accentColorHex: String,
    val reminderTime: String?,
    val motivation: String?,
    val taskCount: Int? = null,
    val startDate: LocalDate = Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
) {
    /** 
     * Pre-calculated LocalDate for streak calculations.
     * Prevents expensive Instant -> LocalDate conversions in lists.
     */
    val createdAtLocalDate: LocalDate by lazy {
        Instant.ofEpochMilli(createdAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    }

    /** Whether the habit is due on [date]: on or after its start and on one of its days of the week. */
    fun isScheduledOn(date: LocalDate): Boolean =
        !date.isBefore(startDate) && date.dayOfWeek in scheduledDays
}
