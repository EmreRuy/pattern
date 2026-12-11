package com.emreuyar.pattern.domain.model

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import kotlin.math.roundToInt

/**
 * The habit that most needs attention, with what the history tells about helping it: the [weakDay]
 * it is missed on most, and the [bestTime] when the user gets the most done, if the habit is not
 * already done mostly then. At least one of them is known, so that there is always a reason behind
 * the advice.
 */
@Immutable
data class Focus(
    val habit: HabitConsistency,
    val weakDay: DayOfWeek?,
    val bestTime: TimePeriod?
)

/** What the history tells about a keystone habit. */
@Immutable
sealed interface KeystoneAnalysis {

    /** Too little history: fewer than two habits, or none done and missed often enough yet. */
    data object TooEarly : KeystoneAnalysis

    /**
     * The habits are done on nearly all of their days, so there are too few missed days to tell
     * which one goes with the best days.
     */
    data object RarelyMissed : KeystoneAnalysis

    /** Enough history, but the other habits go about as well on any habit's days. */
    data object NoneStandsOut : KeystoneAnalysis

    /** The [habit] on whose days the other habits go clearly best. */
    data class Found(val habit: KeystoneHabit) : KeystoneAnalysis
}

/**
 * The habit whose days go best for the others: of the other habits due on the same days, the
 * share completed on days it was done, [rateWith], and on days it was not, [rateWithout].
 */
@Immutable
data class KeystoneHabit(
    val habitId: Int,
    val name: String,
    val iconCode: String,
    val colorHex: String,
    val rateWith: Float,
    val rateWithout: Float
) {
    /** How much higher the rate of the other habits is on its days, between 0 and 1. */
    val lift: Float get() = rateWith - rateWithout

    /** The [lift] in whole percentage points, as the user reads it. */
    val liftPoints: Int get() = (lift * 100).roundToInt()
}
