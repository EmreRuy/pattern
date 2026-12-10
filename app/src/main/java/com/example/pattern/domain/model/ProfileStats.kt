package com.example.pattern.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class ProfileStats(
    val levelInfo: LevelInfo,
    val successTrend: SuccessTrend,
    val totalXp: Int,
    val totalHabits: Int,
    /** The habits completed most reliably in the last 30 days, the most reliable first. */
    val mostConsistent: ImmutableList<HabitConsistency>,
    /** The habits with the longest streaks they ever had, the longest first. */
    val bestStreaks: ImmutableList<StreakStat> = persistentListOf(),
    val xpDistribution: XPDistribution = XPDistribution(),
    val rhythm: Rhythm = Rhythm(),
    val timeInvestment: TimeInvestment = TimeInvestment(),
    /** The report of the last full week, or null before it is calculated. */
    val lastWeek: WeeklyReport? = null
)

@Immutable
data class ActiveDaysAnalysis(
    val dailyRates: ImmutableList<DayCompletionRate>,
    val worstDay: Int? = null, // 1..7
    /** How many percentage points the worst day is below the week's average, if that is significant. */
    val worstDayGapPercent: Int? = null
) {
    /**
     * The days (1..7) with the highest completion rate. Empty if nothing was completed, or if all
     * scheduled days did equally well, since then no day stands out.
     */
    val bestDays: Set<Int> = run {
        val bestRate = dailyRates.maxOfOrNull { it.rate } ?: 0f
        val worstRate = dailyRates.firstOrNull { it.dayOfWeek == worstDay }?.rate ?: bestRate
        if (bestRate == 0f || bestRate == worstRate) {
            emptySet()
        } else {
            dailyRates.filter { it.rate == bestRate }.mapTo(mutableSetOf()) { it.dayOfWeek }
        }
    }
}


@Immutable
data class DayCompletionRate(
    val dayOfWeek: Int, // 1 (Mon) to 7 (Sun)
    val rate: Float
)

/** The longest streak a habit ever had, [streakCount] days. */
@Immutable
data class StreakStat(
    val name: String,
    val streakCount: Int,
    val iconCode: String,
    val colorHex: String
)

@Immutable
data class XPDistribution(
    val buildXP: Int = 0,
    val quitXP: Int = 0,
    val taskXP: Int = 0,
    val totalXP: Int = 0
) {
    val buildPercentage: Float get() = if (totalXP > 0) buildXP.toFloat() / totalXP else 0f
    val quitPercentage: Float get() = if (totalXP > 0) quitXP.toFloat() / totalXP else 0f
    val taskPercentage: Float get() = if (totalXP > 0) taskXP.toFloat() / totalXP else 0f
}

@Immutable
data class LevelInfo(
    val level: Int,
    val title: LevelTitle,
    val currentXP: Int,
    /** Progress from this level to the next one, between 0 and 1. */
    val progress: Float,
    /** Null at the highest level. */
    val nextLevel: NextLevel?
)

@Immutable
data class NextLevel(
    val title: LevelTitle,
    val remainingXP: Int
)

/**
 * How reliably habits were completed on the days they were scheduled in a recent period, and the
 * rate of the period before it, which is null if nothing was scheduled then.
 */
@Immutable
data class SuccessTrend(
    val completed: Int = 0,
    val scheduled: Int = 0,
    val previousRate: Float? = null
) {
    val missed: Int get() = scheduled - completed

    /** Between 0 and 1. */
    val rate: Float get() = if (scheduled > 0) completed.toFloat() / scheduled else 0f
}

/** How reliably a habit was completed on the days it was scheduled in a recent period. */
@Immutable
data class HabitConsistency(
    val habitId: Int,
    val name: String,
    val iconCode: String,
    val colorHex: String,
    val completed: Int,
    val scheduled: Int
) {
    val missed: Int get() = scheduled - completed

    /** Between 0 and 1. */
    val rate: Float get() = if (scheduled > 0) completed.toFloat() / scheduled else 0f
}

/**
 * The time spent with the timer in a recent period, the time of the period before it, and the
 * habits most of the recent time went to, longest first.
 */
@Immutable
data class TimeInvestment(
    val totalMs: Long = 0L,
    val previousTotalMs: Long = 0L,
    val topHabits: ImmutableList<HabitTime> = persistentListOf()
)

/** The time spent with the timer on a habit in a recent period. */
@Immutable
data class HabitTime(
    val habitId: Int,
    val name: String,
    val iconCode: String,
    val colorHex: String,
    val timeMs: Long
)

/** When habits get done: on which [days] of the week, and at which [timeOfDay]. */
@Immutable
data class Rhythm(
    val days: ActiveDaysAnalysis = ActiveDaysAnalysis(persistentListOf()),
    val timeOfDay: TimeOfDayAnalysis = TimeOfDayAnalysis()
)

/**
 * How many habits were completed in each part of the day, as [counts] in the order of
 * [TimePeriod.entries]. Only completions whose time is known are counted.
 */
@Immutable
data class TimeOfDayAnalysis(
    val counts: ImmutableList<Int> = persistentListOf(0, 0, 0, 0)
) {
    val total: Int get() = counts.sum()

    /** Whether enough completions were counted for the best time of day to mean something. */
    val isReliable: Boolean get() = total >= MinCompletions

    /** The part of the day with the most completions, or null until [isReliable]. */
    val bestPeriod: TimePeriod?
        get() = if (isReliable) TimePeriod.entries[counts.indices.maxBy { counts[it] }] else null

    /** The share of the completions done in [period], between 0 and 1. */
    fun shareOf(period: TimePeriod): Float = if (total > 0) counts[period.ordinal].toFloat() / total else 0f

    companion object {
        /** About two weeks of a few habits a day. */
        const val MinCompletions = 10
    }
}
