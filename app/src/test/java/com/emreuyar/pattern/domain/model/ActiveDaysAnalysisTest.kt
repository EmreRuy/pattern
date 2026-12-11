package com.emreuyar.pattern.domain.model

import kotlinx.collections.immutable.toImmutableList
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ActiveDaysAnalysisTest {

    @Test
    fun `the day with the highest rate is the best day`() {
        val analysis = analysisOf(0.5f, 0.9f, 0.2f, 0.5f, 0.5f, 0.5f, 0.5f, worstDay = 3)

        assertEquals(setOf(2), analysis.bestDays)
    }

    @Test
    fun `days that share the highest rate are all best days`() {
        val analysis = analysisOf(1f, 0.4f, 1f, 0.6f, 0.6f, 0.6f, 0.6f, worstDay = 2)

        assertEquals(setOf(1, 3), analysis.bestDays)
    }

    @Test
    fun `no day is best when all days did equally well`() {
        val analysis = analysisOf(0.8f, 0.8f, 0.8f, 0.8f, 0.8f, 0.8f, 0.8f, worstDay = 1)

        assertEquals(emptySet<Int>(), analysis.bestDays)
    }

    @Test
    fun `no day is best when nothing was completed`() {
        val analysis = analysisOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, worstDay = 1)

        assertEquals(emptySet<Int>(), analysis.bestDays)
    }

    @Test
    fun `no day is best without any rates`() {
        assertEquals(emptySet<Int>(), ActiveDaysAnalysis(emptyList<DayCompletionRate>().toImmutableList()).bestDays)
    }

    private fun analysisOf(vararg rates: Float, worstDay: Int) = ActiveDaysAnalysis(
        dailyRates = rates.mapIndexed { index, rate -> DayCompletionRate(index + 1, rate) }.toImmutableList(),
        worstDay = worstDay
    )
}
