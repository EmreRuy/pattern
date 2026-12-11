package com.emreuyar.pattern.ui.screens.profileScreen.mapper

import com.emreuyar.pattern.domain.model.DayAttendance
import com.emreuyar.pattern.domain.model.Focus
import com.emreuyar.pattern.domain.model.HabitConsistency
import com.emreuyar.pattern.domain.model.KeystoneAnalysis
import com.emreuyar.pattern.domain.model.KeystoneHabit
import com.emreuyar.pattern.domain.model.TimePeriod
import com.emreuyar.pattern.domain.model.WeeklyReport
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.KeystoneUiState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.collections.immutable.toImmutableList

class WeeklyReportStateMapperTest {

    private val monday = LocalDate.of(2026, 11, 30)

    private fun report(vararg completedOfScheduled: Pair<Int, Int>, previousRate: Float? = null) = WeeklyReport(
        weekStart = monday,
        days = completedOfScheduled.mapIndexed { index, (completed, scheduled) ->
            DayAttendance(monday.plusDays(index.toLong()), completed, scheduled)
        }.toImmutableList(),
        previousRate = previousRate,
        timeMs = 185 * 60_000L + 59_000L,
        xp = 120,
        hasEarlierWeek = true
    )

    @Test
    fun `the summary tells the rate, its change in points, the minutes and the XP`() {
        val summary = WeeklyReportStateMapper.mapToSummary(report(3 to 4, 3 to 4, previousRate = 0.5f))

        assertEquals(0.75f, summary.rate)
        assertEquals(25, summary.trendPoints)
        assertEquals(6, summary.completed)
        assertEquals(8, summary.scheduled)
        assertEquals(185, summary.minutes)
        assertEquals(120, summary.xp)
    }

    @Test
    fun `without a week before there is no trend`() {
        assertNull(WeeklyReportStateMapper.mapToSummary(report(1 to 2)).trendPoints)
    }

    @Test
    fun `only the days that did better than the others are best`() {
        val state = WeeklyReportStateMapper.mapToUiState(report(2 to 2, 1 to 2, 2 to 2, 0 to 0), weeksAgo = 1)

        assertEquals(listOf(true, false, true, false), state.days.map { it.isBest })
        assertTrue(state.canGoBack)
        assertTrue(state.canGoForward)
    }

    @Test
    fun `no day is best when all did equally well`() {
        val state = WeeklyReportStateMapper.mapToUiState(report(1 to 2, 1 to 2), weeksAgo = 0)

        assertEquals(listOf(false, false), state.days.map { it.isBest })
        assertFalse(state.canGoForward)
    }

    private val focus = Focus(
        habit = HabitConsistency(4, "Journal", "✍️", "#F2C6A0", completed = 9, scheduled = 30),
        weakDay = DayOfWeek.FRIDAY,
        bestTime = TimePeriod.MORNING
    )

    @Test
    fun `the focus keeps the habit, its rate and the reasons for the advice`() {
        val state = WeeklyReportStateMapper.mapToUiState(report(1 to 1), weeksAgo = 1, focus = focus).focus

        assertEquals("Journal", state?.name)
        assertEquals(0.3f, state?.rate)
        assertEquals(DayOfWeek.FRIDAY, state?.weakDay)
        assertEquals(TimePeriod.MORNING, state?.bestTime)
    }

    @Test
    fun `the focus of this week is only given with the current and the last week`() {
        assertEquals("Journal", WeeklyReportStateMapper.mapToUiState(report(1 to 1), weeksAgo = 0, focus = focus).focus?.name)
        assertNull(WeeklyReportStateMapper.mapToUiState(report(1 to 1), weeksAgo = 2, focus = focus).focus)
    }

    private val keystone = KeystoneAnalysis.Found(
        KeystoneHabit(5, "Walk", "🚶", "#A6BDA0", rateWith = 0.82f, rateWithout = 0.5f)
    )

    @Test
    fun `the keystone keeps the habit and its rates on its days and on the others`() {
        val state = WeeklyReportStateMapper.mapToUiState(report(1 to 1), weeksAgo = 1, keystone = keystone).keystone

        assertEquals(
            KeystoneUiState.Found(
                name = "Walk",
                iconCode = "🚶",
                colorHex = "#A6BDA0",
                liftPoints = 32,
                rateWith = 0.82f,
                rateWithout = 0.5f
            ),
            state
        )
    }

    @Test
    fun `without a keystone, the state tells why`() {
        fun keystoneOf(analysis: KeystoneAnalysis) =
            WeeklyReportStateMapper.mapToUiState(report(1 to 1), weeksAgo = 1, keystone = analysis).keystone

        assertEquals(KeystoneUiState.TooEarly, keystoneOf(KeystoneAnalysis.TooEarly))
        assertEquals(KeystoneUiState.RarelyMissed, keystoneOf(KeystoneAnalysis.RarelyMissed))
        assertEquals(KeystoneUiState.NoneStandsOut, keystoneOf(KeystoneAnalysis.NoneStandsOut))
    }

    @Test
    fun `the keystone is only given with the current and the last week`() {
        assertEquals(
            KeystoneUiState.TooEarly,
            WeeklyReportStateMapper.mapToUiState(report(1 to 1), weeksAgo = 0, keystone = KeystoneAnalysis.TooEarly).keystone
        )
        assertNull(WeeklyReportStateMapper.mapToUiState(report(1 to 1), weeksAgo = 2, keystone = keystone).keystone)
    }

    @Test
    fun `an empty week before the first habit tells that the first report is still to come`() {
        val beforeFirst = WeeklyReportStateMapper.mapToUiState(WeeklyReport(weekStart = monday, hasEarlierWeek = false), weeksAgo = 1)
        val later = WeeklyReportStateMapper.mapToUiState(WeeklyReport(weekStart = monday, hasEarlierWeek = true), weeksAgo = 1)

        assertTrue(beforeFirst.isBeforeFirstWeek)
        assertFalse(later.isBeforeFirstWeek)
        assertFalse(WeeklyReportStateMapper.mapToUiState(report(1 to 1).copy(hasEarlierWeek = false), weeksAgo = 1).isBeforeFirstWeek)
    }
}
