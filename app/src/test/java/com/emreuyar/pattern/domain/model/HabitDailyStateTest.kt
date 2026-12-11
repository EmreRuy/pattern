package com.emreuyar.pattern.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HabitDailyStateTest {

    @Test
    fun `calculateTotalTimeMs should never return negative when now is before activeSessionStartMs`() {
        val activeStart = 1000L
        val now = 500L // 500ms before start
        
        val state = HabitDailyState(
            habitId = 1,
            date = "2025-01-01",
            accumulatedTimeMs = 2000L,
            activeSessionStartMs = activeStart
        )
        
        val totalTime = state.calculateTotalTimeMs(now)
        
        // Should be exactly accumulatedTimeMs since currentSession should be coerced to 0
        assertEquals(2000L, totalTime)
    }

    @Test
    fun `calculateTotalTimeMs should return accumulated plus elapsed when now is after activeSessionStartMs`() {
        val activeStart = 1000L
        val now = 1500L // 500ms after start
        
        val state = HabitDailyState(
            habitId = 1,
            date = "2025-01-01",
            accumulatedTimeMs = 2000L,
            activeSessionStartMs = activeStart
        )
        
        val totalTime = state.calculateTotalTimeMs(now)
        
        assertEquals(2500L, totalTime)
    }

    private val day = HabitDailyState(habitId = 1, date = "2026-01-05", accumulatedTimeMs = 60_000, completedCount = 2)

    @Test
    fun `completing records the XP and the moment, and keeps the rest`() {
        assertEquals(
            day.copy(isCompleted = true, xpEarned = 20, completedAtMs = 42),
            day.complete(xp = 20, atMs = 42)
        )
    }

    @Test
    fun `uncompleting takes back the XP and the moment, and keeps the rest`() {
        assertEquals(day, day.complete(xp = 20, atMs = 42).uncomplete())
    }
}
