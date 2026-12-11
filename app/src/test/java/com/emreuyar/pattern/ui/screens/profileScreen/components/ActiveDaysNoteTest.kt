package com.emreuyar.pattern.ui.screens.profileScreen.components

import com.emreuyar.pattern.domain.model.ActiveDaysAnalysis
import com.emreuyar.pattern.domain.model.DayCompletionRate
import kotlinx.collections.immutable.toImmutableList
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.DayOfWeek

class ActiveDaysNoteTest {

    private fun analysis(vararg rates: Float, worstDay: Int? = null, gap: Int? = null) = ActiveDaysAnalysis(
        dailyRates = rates.mapIndexed { index, rate -> DayCompletionRate(index + 1, rate) }.toImmutableList(),
        worstDay = worstDay,
        worstDayGapPercent = gap
    )

    @Test
    fun `without a completion the note says the days are still being collected`() {
        assertEquals(ActiveDaysNote.Collecting, ActiveDaysNote.of(analysis(0f, 0f, 0f, 0f, 0f, 0f, 0f, worstDay = 1)))
    }

    @Test
    fun `a day well below the average is named with its gap`() {
        val note = ActiveDaysNote.of(analysis(0.9f, 0.9f, 0.9f, 0.9f, 0.9f, 0.6f, 0.9f, worstDay = 6, gap = 26))

        assertEquals(ActiveDaysNote.WeakDay(DayOfWeek.SATURDAY, gapPoints = 26), note)
    }

    @Test
    fun `a week without a weak day is balanced, even when one day does best`() {
        assertEquals(ActiveDaysNote.Balanced, ActiveDaysNote.of(analysis(0.8f, 0.8f, 0.8f, 0.8f, 0.8f, 0.9f, 0.8f, worstDay = 1)))
        assertEquals(ActiveDaysNote.Balanced, ActiveDaysNote.of(analysis(1f, 1f, 1f, 1f, 1f, 1f, 1f, worstDay = 1)))
    }
}
