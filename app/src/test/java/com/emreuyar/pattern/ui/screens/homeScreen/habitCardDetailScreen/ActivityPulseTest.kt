package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen.ActivityDayStatus.COMPLETED
import com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen.ActivityDayStatus.EMPTY
import com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen.ActivityDayStatus.FUTURE
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.Month

class ActivityPulseTest {

    private val wednesday = LocalDate.of(2026, 12, 9)

    private fun pulse(
        vararg completed: String,
        createdOn: LocalDate = LocalDate.of(2026, 1, 1),
        today: LocalDate = wednesday
    ) = buildActivityPulse(completed.toSet(), createdOn, today)

    @Test
    fun `last week contains today and marks later days as future`() {
        val activity = pulse("2026-12-07", "2026-12-09")

        assertEquals(53, activity.weeks.size)
        assertEquals(
            listOf(COMPLETED, EMPTY, COMPLETED, FUTURE, FUTURE, FUTURE, FUTURE),
            activity.weeks.last().days
        )
    }

    @Test
    fun `week ends with today on a sunday`() {
        val activity = pulse("2026-12-13", today = LocalDate.of(2026, 12, 13))

        assertEquals(List(6) { EMPTY } + COMPLETED, activity.weeks.last().days)
    }

    @Test
    fun `completions before creation or outside the window are not counted`() {
        val activity = pulse(
            "2020-01-01", "2026-12-07", "2026-12-08",
            createdOn = LocalDate.of(2026, 12, 8)
        )

        assertEquals(1, activity.completedDays)
        assertEquals(listOf(EMPTY, COMPLETED, EMPTY), activity.weeks.last().days.take(3))
    }

    @Test
    fun `month is set only on the first week starting in it`() {
        // Mondays: Nov 2, 9, 16, 23, 30 and Dec 7.
        val months = pulse().weeks.takeLast(6).map { it.startingMonth }

        assertEquals(listOf(Month.NOVEMBER, null, null, null, null, Month.DECEMBER), months)
    }
}
