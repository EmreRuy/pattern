package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen.MilestoneStatus.ACHIEVED
import com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen.MilestoneStatus.NEXT
import com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen.MilestoneStatus.UPCOMING
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StreakTimelineTest {

    @Test
    fun `without a streak the first milestone is next`() = assertTimeline(
        currentStreak = 0,
        days = listOf(1, 3, 7, 14),
        statuses = listOf(NEXT, UPCOMING, UPCOMING, UPCOMING),
        progressToNext = 0f,
        daysToNext = 1
    )

    @Test
    fun `first day achieves the first milestone`() = assertTimeline(
        currentStreak = 1,
        days = listOf(1, 3, 7, 14),
        statuses = listOf(ACHIEVED, NEXT, UPCOMING, UPCOMING),
        progressToNext = 0f,
        daysToNext = 2
    )

    @Test
    fun `days between milestones count towards the next one`() = assertTimeline(
        currentStreak = 5,
        days = listOf(1, 3, 7, 14),
        statuses = listOf(ACHIEVED, ACHIEVED, NEXT, UPCOMING),
        progressToNext = 0.5f,
        daysToNext = 2
    )

    @Test
    fun `reached milestone moves the window to the last two achieved ones`() = assertTimeline(
        currentStreak = 7,
        days = listOf(3, 7, 14, 21),
        statuses = listOf(ACHIEVED, ACHIEVED, NEXT, UPCOMING),
        progressToNext = 0f,
        daysToNext = 7
    )

    @Test
    fun `milestones continue after a year`() = assertTimeline(
        currentStreak = 450,
        days = listOf(365, 400, 500, 600),
        statuses = listOf(ACHIEVED, ACHIEVED, NEXT, UPCOMING),
        progressToNext = 0.5f,
        daysToNext = 50
    )

    @Test
    fun `every streak has exactly one next milestone ahead`() {
        (0..1000).forEach { streak ->
            val timeline = buildStreakTimeline(streak)

            assertEquals(4, timeline.milestones.size)
            assertEquals(streak + timeline.daysToNext, timeline.milestones.single { it.status == NEXT }.day)
            assertTrue(timeline.daysToNext > 0)
            assertTrue(timeline.progressToNext in 0f..<1f)
        }
    }

    private fun assertTimeline(
        currentStreak: Int,
        days: List<Int>,
        statuses: List<MilestoneStatus>,
        progressToNext: Float,
        daysToNext: Int
    ) {
        val timeline = buildStreakTimeline(currentStreak)

        assertEquals(days, timeline.milestones.map { it.day })
        assertEquals(statuses, timeline.milestones.map { it.status })
        assertEquals(progressToNext, timeline.progressToNext)
        assertEquals(daysToNext, timeline.daysToNext)
    }
}
