package com.emreuyar.pattern.domain.model

import androidx.compose.runtime.Immutable

/**
 * A habit's progress on one day. Timer time is the sum of the finished sessions plus, while the
 * timer runs, the time since [activeSessionStartMs].
 */
@Immutable
data class HabitDailyState(
    val habitId: Int,
    val date: String,
    val accumulatedTimeMs: Long = 0L,
    val activeSessionStartMs: Long? = null,
    val isCompleted: Boolean = false,
    val completedCount: Int = 0,
    /**
     * When the habit was completed, in milliseconds since the epoch. Null while it is not completed,
     * and when it was completed on a later day, as the time of day it was done is then unknown.
     */
    val completedAtMs: Long? = null,
    /**
     * The XP the completion earned, fixed when the habit was completed so that later changes to the
     * habit do not rewrite it. 0 while the habit is not completed.
     */
    val xpEarned: Int = 0
) {
    /** Completed, earning [xp], at [atMs] if the moment is known. */
    fun complete(xp: Int, atMs: Long?): HabitDailyState =
        copy(isCompleted = true, xpEarned = xp, completedAtMs = atMs)

    /** No longer completed, which takes back the XP the completion earned. */
    fun uncomplete(): HabitDailyState = copy(isCompleted = false, xpEarned = 0, completedAtMs = null)

    /** 
     * Derived property to check if a timer is currently active.
     */
    val isTimerRunning: Boolean get() = activeSessionStartMs != null

    /**
     * Helper to calculate the current total time. 
     * Doing this in the domain model prevents UI-layer logic leaks.
     */
    fun calculateTotalTimeMs(now: Long = System.currentTimeMillis()): Long {
        val currentSession = if (activeSessionStartMs != null) (now - activeSessionStartMs).coerceAtLeast(0L) else 0L
        return (accumulatedTimeMs + currentSession).coerceAtLeast(0L)
    }
}
