package com.example.pattern.ui.screens.profileScreen.mapper

import com.example.pattern.R
import com.example.pattern.domain.model.ProfileStats
import com.example.pattern.domain.model.StreakStat
import com.example.pattern.ui.screens.profileScreen.StreakInsightUi
import com.example.pattern.domain.experience.ExperienceUtils
import kotlinx.collections.immutable.persistentListOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ProfileStateMapperTest {

    private fun stats(done: Int = 0, missed: Int = 0, longestStreak: Int? = null) = ProfileStats(
        levelInfo = ExperienceUtils.getLevelInfo(0),
        weeklyXpHistory = persistentListOf(),
        xpHistory = persistentListOf(),
        yearlyXpHistory = persistentListOf(),
        doneCount = done,
        missedCount = missed,
        successRate = 0f,
        totalXp = 0,
        totalHabits = 0,
        topDoneHabits = persistentListOf(),
        topMissedHabits = persistentListOf(),
        bestStreaks = longestStreak
            ?.let { persistentListOf(StreakStat("Read", it, "📚", "#264653")) }
            ?: persistentListOf()
    )

    private fun insightFor(streak: Int?) =
        ProfileStateMapper.mapToUiState(stats(longestStreak = streak)).streakInsight

    private fun statusFor(done: Int, missed: Int) =
        ProfileStateMapper.mapToUiState(stats(done, missed)).successDashboard.status

    @Test
    fun `streak insight changes at its thresholds`() {
        assertNull(insightFor(null))
        assertEquals(StreakInsightUi.SPARK, insightFor(1))
        assertEquals(StreakInsightUi.SPARK, insightFor(6))
        assertEquals(StreakInsightUi.MOMENTUM, insightFor(7))
        assertEquals(StreakInsightUi.FORMATION, insightFor(21))
        assertEquals(StreakInsightUi.AUTOMATICITY, insightFor(66))
    }

    @Test
    fun `status reflects the success rate`() {
        assertEquals(R.string.insights_status_starting, statusFor(done = 0, missed = 0))
        assertEquals(R.string.insights_status_stable, statusFor(done = 5, missed = 5))
        assertEquals(R.string.insights_status_elite, statusFor(done = 9, missed = 1))
    }
}
