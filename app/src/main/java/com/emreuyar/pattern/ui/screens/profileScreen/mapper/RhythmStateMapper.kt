package com.emreuyar.pattern.ui.screens.profileScreen.mapper

import com.emreuyar.pattern.domain.model.Rhythm
import com.emreuyar.pattern.domain.model.TimeOfDayAnalysis
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.RhythmUiState
import java.time.DayOfWeek

object RhythmStateMapper {

    fun mapToUiState(rhythm: Rhythm): RhythmUiState {
        val timeOfDay = rhythm.timeOfDay
        val days = rhythm.days
        // Of days that did equally well, the first of the week is named.
        val bestDay = days.bestDays.minOrNull()
        val weakDay = days.worstDay.takeIf { days.worstDayGapPercent != null }

        return RhythmUiState(
            bestTime = timeOfDay.bestPeriod,
            bestTimeShare = timeOfDay.bestPeriod?.let(timeOfDay::shareOf) ?: 0f,
            timedCompletions = timeOfDay.total,
            requiredCompletions = TimeOfDayAnalysis.MinCompletions,
            bestDay = bestDay?.let(DayOfWeek::of),
            bestDayRate = days.dailyRates.firstOrNull { it.dayOfWeek == bestDay }?.rate ?: 0f,
            weakDay = weakDay?.let(DayOfWeek::of),
            weakDayGapPercent = days.worstDayGapPercent.takeIf { weakDay != null }
        )
    }
}
