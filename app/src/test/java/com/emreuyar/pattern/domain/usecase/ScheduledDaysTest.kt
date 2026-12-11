package com.emreuyar.pattern.domain.usecase

import java.time.DayOfWeek
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate

class ScheduledDaysTest {

    // Monday 2026-11-30.
    private val monday = LocalDate.of(2026, 11, 30)
    private val everyDay = DayOfWeek.entries.toSet()
    private val mondaysAndWednesdays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)

    private fun attendance(
        completionDates: Set<LocalDate>,
        today: LocalDate,
        scheduledDays: Set<DayOfWeek> = everyDay,
        createdAt: LocalDate = monday,
        period: ClosedRange<LocalDate> = monday.minusDays(30)..today
    ) = countAttendance(createdAt, scheduledDays, completionDates, period, today)

    @Test
    fun `scheduled days are counted in full and partial weeks`() {
        assertEquals(7, countScheduledDays(monday, monday.plusDays(6), everyDay))
        assertEquals(5, countScheduledDays(monday, monday.plusDays(15), mondaysAndWednesdays))
    }

    @Test
    fun `no days are scheduled when the range is empty`() {
        assertEquals(0, countScheduledDays(monday, monday.minusDays(1), everyDay))
    }

    @Test
    fun `past scheduled days count whether or not they were completed`() {
        val result = attendance(setOf(monday, monday.plusDays(1)), today = monday.plusDays(4))

        assertEquals(Attendance(scheduled = 4, completed = 2), result)
    }

    @Test
    fun `today only counts once it is completed`() {
        val today = monday.plusDays(2)

        assertEquals(Attendance(scheduled = 2, completed = 0), attendance(emptySet(), today))
        assertEquals(Attendance(scheduled = 3, completed = 1), attendance(setOf(today), today))
    }

    @Test
    fun `completions on unscheduled days do not count`() {
        val tuesday = monday.plusDays(1)
        val result = attendance(setOf(tuesday), today = monday.plusDays(3), scheduledDays = mondaysAndWednesdays)

        assertEquals(Attendance(scheduled = 2, completed = 0), result)
    }

    @Test
    fun `days before the habit was created do not count`() {
        val result = attendance(setOf(monday.minusDays(1)), today = monday.plusDays(2))

        assertEquals(Attendance(scheduled = 2, completed = 0), result)
    }

    @Test
    fun `only days within the period count`() {
        val result = attendance(
            completionDates = setOf(monday, monday.plusDays(5)),
            today = monday.plusDays(10),
            period = monday.plusDays(3)..monday.plusDays(6)
        )

        assertEquals(Attendance(scheduled = 4, completed = 1), result)
    }

    @Test
    fun `a period after today is empty`() {
        val result = attendance(emptySet(), today = monday, period = monday.plusDays(1)..monday.plusDays(5))

        assertEquals(Attendance.None, result)
    }
}
