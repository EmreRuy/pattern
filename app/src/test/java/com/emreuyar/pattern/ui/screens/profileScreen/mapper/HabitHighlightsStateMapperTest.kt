package com.emreuyar.pattern.ui.screens.profileScreen.mapper

import com.emreuyar.pattern.domain.model.KeystoneAnalysis
import com.emreuyar.pattern.domain.model.KeystoneHabit
import com.emreuyar.pattern.domain.model.StreakStat
import com.emreuyar.pattern.ui.screens.profileScreen.StreakInsightUi
import com.emreuyar.pattern.ui.screens.profileScreen.StreakMilestone
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.KeystoneUiState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HabitHighlightsStateMapperTest {

    private fun streak(name: String = "Read", longest: Int) = StreakStat(name, longest, "📚", "#264653")

    private fun insightFor(longest: Int) = HabitHighlightsStateMapper.streakInsight(listOf(streak(longest = longest)))

    private fun beforeMilestone(milestone: StreakMilestone) = StreakInsightUi.BeforeMilestone("Read", milestone)

    @Test
    fun `records keep their order and show the habit and its longest streak`() {
        val records = HabitHighlightsStateMapper.mapStreakRecords(
            listOf(streak("Water", longest = 800), streak("Walk", longest = 442))
        )

        assertEquals(listOf("Water", "Walk"), records.map { it.name })
        assertEquals(listOf(800, 442), records.map { it.recordDays })
        assertEquals("📚", records.first().iconCode)
        assertEquals("#264653", records.first().colorHex)
    }

    @Test
    fun `there are no records without streaks`() {
        assertTrue(HabitHighlightsStateMapper.mapStreakRecords(emptyList()).isEmpty())
    }

    @Test
    fun `there is no streak insight without a streak`() {
        assertNull(HabitHighlightsStateMapper.streakInsight(emptyList()))
        assertNull(insightFor(longest = 0))
    }

    @Test
    fun `a streak short of a milestone points to the next one it has not reached`() {
        assertEquals(beforeMilestone(StreakMilestone.ROUTINE), insightFor(1))
        assertEquals(beforeMilestone(StreakMilestone.ROUTINE), insightFor(6))
        assertEquals(beforeMilestone(StreakMilestone.EASIER), insightFor(7))
        assertEquals(beforeMilestone(StreakMilestone.EASIER), insightFor(20))
        assertEquals(beforeMilestone(StreakMilestone.AUTOMATIC), insightFor(21))
        assertEquals(beforeMilestone(StreakMilestone.AUTOMATIC), insightFor(65))
    }

    @Test
    fun `a streak that reached the last milestone is automatic, however long it is`() {
        assertEquals(StreakInsightUi.Automatic("Read"), insightFor(66))
        assertEquals(StreakInsightUi.Automatic("Read"), insightFor(1148))
    }

    @Test
    fun `streak insight is about the longest streak`() {
        val insight = HabitHighlightsStateMapper.streakInsight(
            listOf(
                streak("Read", longest = 30),
                streak("Walk", longest = 8)
            )
        )

        assertEquals(StreakInsightUi.BeforeMilestone("Read", StreakMilestone.AUTOMATIC), insight)
    }

    @Test
    fun `keystone lift is shown in percentage points`() {
        val habit = KeystoneHabit(1, "Walk", "🚶", "#A6BDA0", rateWith = 0.82f, rateWithout = 0.5f)
        val state = HabitHighlightsStateMapper.mapKeystone(KeystoneAnalysis.Found(habit)) as KeystoneUiState.Found

        assertEquals(32, state.liftPoints)
        assertEquals(0.82f, state.rateWith)
        assertEquals(0.5f, state.rateWithout)
    }

    @Test
    fun `a lift is rounded to whole percentage points`() {
        val habit = KeystoneHabit(1, "Walk", "🚶", "#A6BDA0", rateWith = 0.65f, rateWithout = 0.5f)
        val state = HabitHighlightsStateMapper.mapKeystone(KeystoneAnalysis.Found(habit)) as KeystoneUiState.Found

        assertEquals(15, state.liftPoints)
    }

    @Test
    fun `without a keystone, the state tells why`() {
        assertEquals(KeystoneUiState.TooEarly, HabitHighlightsStateMapper.mapKeystone(KeystoneAnalysis.TooEarly))
        assertEquals(KeystoneUiState.RarelyMissed, HabitHighlightsStateMapper.mapKeystone(KeystoneAnalysis.RarelyMissed))
        assertEquals(KeystoneUiState.NoneStandsOut, HabitHighlightsStateMapper.mapKeystone(KeystoneAnalysis.NoneStandsOut))
    }
}
