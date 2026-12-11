package com.emreuyar.pattern.ui.screens.profileScreen.mapper

import com.emreuyar.pattern.domain.model.Focus
import com.emreuyar.pattern.domain.model.KeystoneAnalysis
import com.emreuyar.pattern.domain.model.WeeklyReport
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.WeekSummaryUiState
import com.emreuyar.pattern.ui.screens.profileScreen.weeklyReport.WeekDayUiState
import com.emreuyar.pattern.ui.screens.profileScreen.weeklyReport.WeeklyReportUiState
import com.emreuyar.pattern.ui.screens.profileScreen.weeklyReport.WeeklyReportViewModel
import kotlin.math.roundToInt
import kotlinx.collections.immutable.toImmutableList

object WeeklyReportStateMapper {

    private const val MillisPerMinute = 60_000L

    fun mapToSummary(report: WeeklyReport) = WeekSummaryUiState(
        rate = report.rate,
        trendPoints = report.previousRate
            ?.takeIf { report.scheduled > 0 }
            ?.let { previous -> ((report.rate - previous) * 100).roundToInt() },
        completed = report.completed,
        scheduled = report.scheduled,
        minutes = (report.timeMs / MillisPerMinute).toInt(),
        xp = report.xp
    )

    /**
     * The report of the week [weeksAgo] weeks ago, with the advice for this week, the [focus] and
     * the [keystone] habit, if the week is recent.
     */
    fun mapToUiState(
        report: WeeklyReport,
        weeksAgo: Int,
        focus: Focus? = null,
        keystone: KeystoneAnalysis? = null
    ): WeeklyReportUiState {
        // Only days that did better than the others stand out, as in the active days.
        val scheduledRates = report.days.filter { it.scheduled > 0 }.map { it.rate }
        val bestRate = scheduledRates.maxOrNull()?.takeIf { it > 0f && it > scheduledRates.min() }
        // The advice looks ahead, so it would be out of place under older weeks.
        val showsAdvice = weeksAgo <= WeeklyReportViewModel.DefaultWeeksAgo

        return WeeklyReportUiState(
            weeksAgo = weeksAgo,
            weekStart = report.weekStart,
            summary = mapToSummary(report),
            days = report.days.map { day ->
                WeekDayUiState(
                    dayOfWeek = day.date.dayOfWeek,
                    rate = day.rate,
                    isBest = day.scheduled > 0 && day.rate == bestRate
                )
            }.toImmutableList(),
            bestHabits = report.bestHabits,
            habitToWatch = report.habitToWatch,
            focus = focus?.takeIf { showsAdvice }?.let(FocusStateMapper::mapToUiState),
            keystone = keystone?.takeIf { showsAdvice }?.let(HabitHighlightsStateMapper::mapKeystone),
            canGoBack = report.hasEarlierWeek,
            isLoading = false
        )
    }
}
