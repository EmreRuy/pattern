package com.emreuyar.pattern.ui.screens.profileScreen.components

import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.ActiveDaysAnalysis
import java.time.DayOfWeek

/** What the note under the active days says. */
@Immutable
sealed interface ActiveDaysNote {

    /** Nothing was completed yet, so no day can be told apart. */
    data object Collecting : ActiveDaysNote

    /** The [day] that falls [gapPoints] percentage points below the week's average. */
    data class WeakDay(val day: DayOfWeek, val gapPoints: Int) : ActiveDaysNote

    /** Every day keeps close to the week's average. */
    data object Balanced : ActiveDaysNote

    companion object {
        fun of(analysis: ActiveDaysAnalysis): ActiveDaysNote {
            val weakDay = analysis.worstDay
            val gapPoints = analysis.worstDayGapPercent
            return when {
                analysis.dailyRates.none { it.rate > 0f } -> Collecting
                weakDay != null && gapPoints != null -> WeakDay(DayOfWeek.of(weakDay), gapPoints)
                else -> Balanced
            }
        }
    }
}
