package com.emreuyar.pattern.ui.screens.profileScreen.mapper

import com.emreuyar.pattern.domain.model.ActiveDaysAnalysis
import com.emreuyar.pattern.domain.model.DayCompletionRate
import com.emreuyar.pattern.domain.model.Rhythm
import com.emreuyar.pattern.domain.model.TimeOfDayAnalysis
import com.emreuyar.pattern.domain.model.TimePeriod
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.DayOfWeek

class RhythmStateMapperTest {

    private fun days(vararg rates: Float, worstDay: Int? = null, gap: Int? = null) = ActiveDaysAnalysis(
        dailyRates = rates.mapIndexed { index, rate -> DayCompletionRate(index + 1, rate) }.toImmutableList(),
        worstDay = worstDay,
        worstDayGapPercent = gap
    )

    @Test
    fun `the best time and day are named with their share and rate`() {
        val state = RhythmStateMapper.mapToUiState(
            Rhythm(
                days = days(0.5f, 0.9f, 0.6f, 0.9f, 0.4f, 0.3f, 0.5f, worstDay = 6, gap = 25),
                timeOfDay = TimeOfDayAnalysis(persistentListOf(2, 3, 5, 0))
            )
        )

        assertEquals(TimePeriod.EVENING, state.bestTime)
        assertEquals(0.5f, state.bestTimeShare)
        // Of equally good days, the first of the week is named.
        assertEquals(DayOfWeek.TUESDAY, state.bestDay)
        assertEquals(0.9f, state.bestDayRate)
        assertEquals(DayOfWeek.SATURDAY, state.weakDay)
        assertEquals(25, state.weakDayGapPercent)
    }

    @Test
    fun `nothing is named without enough data`() {
        val state = RhythmStateMapper.mapToUiState(
            Rhythm(days = days(0f, 0f, 0f, 0f, 0f, 0f, 0f), timeOfDay = TimeOfDayAnalysis(persistentListOf(1, 1, 0, 0)))
        )

        assertNull(state.bestTime)
        assertEquals(2, state.timedCompletions)
        assertEquals(TimeOfDayAnalysis.MinCompletions, state.requiredCompletions)
        assertNull(state.bestDay)
        assertNull(state.weakDay)
    }

    @Test
    fun `a weak day is only named when it stands out`() {
        val state = RhythmStateMapper.mapToUiState(Rhythm(days = days(0.8f, 0.7f, 0.8f, 0.8f, 0.8f, 0.8f, 0.8f, worstDay = 2)))

        assertNull(state.weakDay)
        assertNull(state.weakDayGapPercent)
    }
}
