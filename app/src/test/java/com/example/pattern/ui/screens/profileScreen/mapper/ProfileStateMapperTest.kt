package com.example.pattern.ui.screens.profileScreen.mapper

import com.example.pattern.domain.experience.ExperienceUtils
import com.example.pattern.domain.model.HabitConsistency
import com.example.pattern.domain.model.HabitTime
import com.example.pattern.domain.model.ProfileStats
import com.example.pattern.domain.model.StreakStat
import com.example.pattern.domain.model.SuccessTrend
import com.example.pattern.domain.model.TimeInvestment
import com.example.pattern.ui.screens.profileScreen.StreakInsightUi
import com.example.pattern.ui.screens.profileScreen.StreakMilestone
import com.example.pattern.ui.screens.profileScreen.components.dashboard.SuccessLevel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

class ProfileStateMapperTest {

    private fun stats(
        trend: SuccessTrend = SuccessTrend(),
        time: TimeInvestment = TimeInvestment(),
        totalHabits: Int = 0,
        mostConsistent: List<HabitConsistency> = emptyList(),
        bestStreaks: List<StreakStat> = emptyList()
    ) = ProfileStats(
        levelInfo = ExperienceUtils.getLevelInfo(0),
        successTrend = trend,
        totalXp = 0,
        totalHabits = totalHabits,
        mostConsistent = mostConsistent.toPersistentList(),
        bestStreaks = bestStreaks.toPersistentList(),
        timeInvestment = time
    )

    @Test
    fun `consistency shows the most consistent habits in their order`() {
        val habits = listOf(
            HabitConsistency(1, "Read", "📚", "#A6BFE8", completed = 9, scheduled = 10),
            HabitConsistency(2, "Walk", "🚶", "#A6BDA0", completed = 6, scheduled = 10)
        )

        val state = ProfileStateMapper.mapToUiState(stats(mostConsistent = habits)).consistency

        assertEquals(listOf(1, 2), state.topHabits.map { it.habitId })
    }

    @Test
    fun `longest streaks come with what the longest one means`() {
        val streaks = listOf(
            StreakStat("Read", 8, "📚", "#A6BFE8"),
            StreakStat("Walk", 3, "🚶", "#A6BDA0")
        )

        val state = ProfileStateMapper.mapToUiState(stats(bestStreaks = streaks))

        assertEquals(listOf(8, 3), state.bestStreaks.map { it.recordDays })
        assertEquals(StreakInsightUi.BeforeMilestone("Read", StreakMilestone.EASIER), state.streakInsight)
    }

    @Test
    fun `there is nothing to say about streaks without one`() {
        val state = ProfileStateMapper.mapToUiState(stats())

        assertTrue(state.bestStreaks.isEmpty())
        assertNull(state.streakInsight)
    }

    private fun scoreFor(trend: SuccessTrend) = ProfileStateMapper.mapToUiState(stats(trend)).successScore

    @Test
    fun `success score shows the rate, level and days of the trend`() {
        val score = scoreFor(SuccessTrend(completed = 16, scheduled = 20))

        assertEquals(0.8f, score.rate)
        assertEquals(SuccessLevel.OPTIMAL, score.level)
        assertEquals(16, score.completedCount)
        assertEquals(4, score.missedCount)
    }

    @Test
    fun `trend is the change in percentage points since the previous period`() {
        assertEquals(6, scoreFor(SuccessTrend(completed = 68, scheduled = 100, previousRate = 0.62f)).trendPoints)
        assertEquals(-10, scoreFor(SuccessTrend(completed = 5, scheduled = 10, previousRate = 0.6f)).trendPoints)
    }

    @Test
    fun `success score is empty until a habit was scheduled`() {
        assertTrue(scoreFor(SuccessTrend()).isEmpty)
        assertFalse(scoreFor(SuccessTrend(completed = 0, scheduled = 3)).isEmpty)
    }

    @Test
    fun `success score ranks only once enough days were scheduled`() {
        assertNull(scoreFor(SuccessTrend(completed = 1, scheduled = 1)).level)
        assertNull(scoreFor(SuccessTrend(completed = 6, scheduled = SuccessLevel.MinScheduled - 1)).level)
        assertEquals(SuccessLevel.ELITE, scoreFor(SuccessTrend(completed = 7, scheduled = SuccessLevel.MinScheduled)).level)
    }

    @Test
    fun `page is empty only without habits once loaded`() {
        assertTrue(ProfileStateMapper.mapToUiState(stats(totalHabits = 0)).isEmpty)
        assertFalse(ProfileStateMapper.mapToUiState(stats(totalHabits = 1)).isEmpty)
    }

    @Test
    fun `there is no trend without a previous period`() {
        assertNull(scoreFor(SuccessTrend(completed = 5, scheduled = 10)).trendPoints)
    }

    @ParameterizedTest
    @CsvSource(
        "0.0, STARTING",
        "0.24, STARTING",
        "0.25, GAINING",
        "0.5, STABLE",
        "0.75, OPTIMAL",
        "0.9, ELITE",
        "1.0, ELITE"
    )
    fun `success rates rank by their level`(rate: Float, expected: SuccessLevel) {
        assertEquals(expected, SuccessLevel.of(rate))
    }

    @Test
    fun `an undefined rate ranks as starting`() {
        assertEquals(SuccessLevel.STARTING, SuccessLevel.of(Float.NaN))
    }

    private fun timeFor(time: TimeInvestment) = ProfileStateMapper.mapToUiState(stats(time = time)).timeInvested

    @Test
    fun `time invested is shown in minutes for the total and each habit`() {
        val minute = 60_000L
        val state = timeFor(
            TimeInvestment(
                totalMs = 80 * minute,
                topHabits = persistentListOf(
                    HabitTime(1, "Read", "📚", "#A6BFE8", 60 * minute),
                    HabitTime(2, "Walk", "🚶", "#A6BDA0", 20 * minute)
                )
            )
        )

        assertEquals(80, state.totalMinutes)
        assertEquals(listOf(60, 20), state.habits.map { it.minutes })
    }

    @Test
    fun `time invested leaves out what is less than a minute`() {
        val minute = 60_000L
        val state = timeFor(
            TimeInvestment(
                totalMs = 2 * minute,
                topHabits = persistentListOf(
                    HabitTime(1, "Read", "📚", "#A6BFE8", 90_000L),
                    HabitTime(2, "Walk", "🚶", "#A6BDA0", 30_000L)
                )
            )
        )

        assertFalse(state.isEmpty)
        assertEquals(listOf("Read"), state.habits.map { it.name })
        assertTrue(timeFor(TimeInvestment(totalMs = 20_000L)).isEmpty)
    }

    @Test
    fun `time invested changes by the percent of the previous period`() {
        assertEquals(50, timeFor(TimeInvestment(totalMs = 90, previousTotalMs = 60)).changePercent)
        assertEquals(-25, timeFor(TimeInvestment(totalMs = 45, previousTotalMs = 60)).changePercent)
    }

    @Test
    fun `there is no change of time invested without a previous period`() {
        assertNull(timeFor(TimeInvestment(totalMs = 90)).changePercent)
    }
}
