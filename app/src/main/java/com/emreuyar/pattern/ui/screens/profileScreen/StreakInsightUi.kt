package com.emreuyar.pattern.ui.screens.profileScreen

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.R

/** What the longest streak, that of the habit called [habitName], says about the habit. */
@Immutable
sealed interface StreakInsightUi {
    val habitName: String

    /** The longest streak has not reached the next [milestone] yet. */
    data class BeforeMilestone(
        override val habitName: String,
        val milestone: StreakMilestone
    ) : StreakInsightUi

    /** The longest streak reached the last milestone, where a daily habit tends to feel automatic. */
    data class Automatic(override val habitName: String) : StreakInsightUi
}

/**
 * The points a streak passes on the way to a habit, after research on habit formation in which a
 * daily habit takes about 66 days on average to feel automatic. Each [message] tells what the
 * milestone brings and takes the habit's name.
 */
enum class StreakMilestone(
    val days: Int,
    @param:StringRes val message: Int
) {
    ROUTINE(days = 7, message = R.string.insights_streak_to_routine),
    EASIER(days = 21, message = R.string.insights_streak_to_easier),
    AUTOMATIC(days = 66, message = R.string.insights_streak_to_automatic);

    companion object {
        /** The first milestone a streak of [days] has not reached, or null once it reached them all. */
        fun next(days: Int): StreakMilestone? = entries.firstOrNull { days < it.days }
    }
}
