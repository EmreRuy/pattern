package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.TimePeriod
import java.time.DayOfWeek

/**
 * The habit that needs attention most, its [rate] in the last 30 days between 0 and 1, and what
 * the advice on it is based on: the [weakDay] it is missed on most and the user's [bestTime].
 */
@Immutable
data class FocusUiState(
    val name: String,
    val iconCode: String,
    val colorHex: String,
    val rate: Float,
    val weakDay: DayOfWeek? = null,
    val bestTime: TimePeriod? = null
)

/** What the keystone habit section shows. */
@Immutable
sealed interface KeystoneUiState {

    /** Too little history to compare the days of any habit with the others. */
    data object TooEarly : KeystoneUiState

    /** The habits are done on nearly all of their days, too reliably to tell one apart. */
    data object RarelyMissed : KeystoneUiState

    /** Enough history, but the other habits go about as well on any habit's days. */
    data object NoneStandsOut : KeystoneUiState

    /**
     * The habit on whose days the other habits go best, with the share of them done on its days,
     * [rateWith], and on the others, [rateWithout], both between 0 and 1. [liftPoints] is the
     * difference in percentage points.
     */
    data class Found(
        val name: String,
        val iconCode: String,
        val colorHex: String,
        val liftPoints: Int,
        val rateWith: Float,
        val rateWithout: Float
    ) : KeystoneUiState
}
