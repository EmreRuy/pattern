package com.emreuyar.pattern.domain.streak

/**
 * The streaks worth celebrating. They are close together at first, when a habit is easiest to
 * lose, and never run out.
 */
object StreakMilestones {
    private const val LATER_INTERVAL = 100
    private val firstYear = listOf(1, 3, 7, 14, 21, 30, 50, 100, 150, 200, 250, 300, 365)

    /** All milestones in ascending order, without an end. */
    val all: Sequence<Int> = firstYear.asSequence() + generateSequence(400) { it + LATER_INTERVAL }
}
