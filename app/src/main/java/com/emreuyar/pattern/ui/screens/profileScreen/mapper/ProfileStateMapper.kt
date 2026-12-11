package com.emreuyar.pattern.ui.screens.profileScreen.mapper

import com.emreuyar.pattern.domain.model.ProfileStats
import com.emreuyar.pattern.domain.model.SuccessTrend
import com.emreuyar.pattern.domain.model.TimeInvestment
import com.emreuyar.pattern.ui.screens.profileScreen.ProfileUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.ConsistencyUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.HabitTimeUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.SuccessLevel
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.SuccessScoreUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.TimeInvestedUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.WeekSummaryUiState
import kotlin.math.roundToInt
import kotlinx.collections.immutable.toImmutableList

object ProfileStateMapper {

    private const val MillisPerMinute = 60_000L

    fun mapToUiState(stats: ProfileStats): ProfileUiState {
        return ProfileUiState(
            successScore = mapSuccessScore(stats.successTrend),
            consistency = ConsistencyUiState(topHabits = stats.mostConsistent),
            bestStreaks = HabitHighlightsStateMapper.mapStreakRecords(stats.bestStreaks),
            streakInsight = HabitHighlightsStateMapper.streakInsight(stats.bestStreaks),
            timeInvested = mapTimeInvested(stats.timeInvestment),
            xpDistribution = stats.xpDistribution,
            hasHabits = stats.totalHabits > 0,
            rhythm = RhythmStateMapper.mapToUiState(stats.rhythm),
            lastWeek = stats.lastWeek?.let(WeeklyReportStateMapper::mapToSummary) ?: WeekSummaryUiState(),
            isLoading = false
        )
    }

    private fun mapSuccessScore(trend: SuccessTrend) = SuccessScoreUiState(
        rate = trend.rate,
        level = SuccessLevel.of(trend.rate).takeIf { trend.scheduled >= SuccessLevel.MinScheduled },
        trendPoints = trend.previousRate?.let { previous -> ((trend.rate - previous) * 100).roundToInt() },
        completedCount = trend.completed,
        missedCount = trend.missed
    )

    private fun mapTimeInvested(time: TimeInvestment) = TimeInvestedUiState(
        totalMinutes = time.totalMs.toMinutes(),
        changePercent = time.previousTotalMs
            .takeIf { it > 0L }
            ?.let { previous -> ((time.totalMs - previous) * 100.0 / previous).roundToInt() },
        habits = time.topHabits.mapNotNull { habit ->
            HabitTimeUiState(
                habitId = habit.habitId,
                name = habit.name,
                iconCode = habit.iconCode,
                colorHex = habit.colorHex,
                minutes = habit.timeMs.toMinutes()
            ).takeIf { it.minutes > 0 }
        }.toImmutableList()
    )

    private fun Long.toMinutes(): Int = (this / MillisPerMinute).toInt()
}
