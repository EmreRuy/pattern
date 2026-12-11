package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.TimePeriod
import java.time.DayOfWeek

/**
 * When habits get done best: the part of the day most of them are done in and its [bestTimeShare],
 * the day of the week they are done most reliably on and its [bestDayRate], and the weakest day if
 * it stands out. [bestTime] is null until [timedCompletions] reach [requiredCompletions].
 */
@Immutable
data class RhythmUiState(
    val bestTime: TimePeriod? = null,
    val bestTimeShare: Float = 0f,
    val timedCompletions: Int = 0,
    val requiredCompletions: Int = 0,
    val bestDay: DayOfWeek? = null,
    val bestDayRate: Float = 0f,
    val weakDay: DayOfWeek? = null,
    val weakDayGapPercent: Int? = null
) {
    /** Whether neither the best time nor the best day is known yet. */
    val isEmpty: Boolean get() = bestTime == null && bestDay == null
}
