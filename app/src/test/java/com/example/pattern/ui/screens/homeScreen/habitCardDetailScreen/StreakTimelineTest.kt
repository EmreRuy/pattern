package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen.StreakDayStatus.ACHIEVED
import com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen.StreakDayStatus.NEXT
import com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen.StreakDayStatus.UPCOMING
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class StreakTimelineTest {

    @Test
    fun `without a streak day one is next and the rest are upcoming`() {
        val timeline = buildStreakTimeline(currentStreak = 0)

        assertEquals(listOf(1, 2, 3, 4), timeline.map { it.day })
        assertEquals(listOf(NEXT, UPCOMING, UPCOMING, UPCOMING), timeline.map { it.status })
    }

    @Test
    fun `first achieved day keeps the window at day one`() {
        val timeline = buildStreakTimeline(currentStreak = 1)

        assertEquals(listOf(1, 2, 3, 4), timeline.map { it.day })
        assertEquals(listOf(ACHIEVED, NEXT, UPCOMING, UPCOMING), timeline.map { it.status })
    }

    @Test
    fun `longer streak shows the last two achieved days`() {
        val timeline = buildStreakTimeline(currentStreak = 7)

        assertEquals(listOf(6, 7, 8, 9), timeline.map { it.day })
        assertEquals(listOf(ACHIEVED, ACHIEVED, NEXT, UPCOMING), timeline.map { it.status })
    }

    @Test
    fun `key days and every fiftieth day are milestones`() {
        val milestones = (1..400).filter { day ->
            buildStreakTimeline(currentStreak = day).single { it.day == day }.isMilestone
        }

        assertEquals(listOf(2, 7, 14, 30, 50, 100, 150, 200, 250, 300, 350, 365, 400), milestones)
    }
}
