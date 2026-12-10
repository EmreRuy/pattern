package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.model.KeystoneAnalysis
import com.example.pattern.domain.model.KeystoneHabit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.ZoneId

class KeystoneHabitTest {

    /** A Wednesday. */
    private val today = LocalDate.of(2026, 12, 9)
    private val created = today.minusDays(28)
    private val days = generateSequence(created) { it.plusDays(1) }.takeWhile { it.isBefore(today) }.toList()

    private fun habit(id: Int, created: LocalDate = this.created, scheduledDays: Set<DayOfWeek> = DayOfWeek.entries.toSet()) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = scheduledDays.toImmutableSet(),
        iconCode = "📚",
        isCompleted = false,
        createdAt = created.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        accentColorHex = "#A6BFE8",
        reminderTime = null,
        motivation = null
    )

    private val evenDays = days.filterIndexed { index, _ -> index % 2 == 0 }.toSet()

    private val KeystoneAnalysis.keystone: KeystoneHabit? get() = (this as? KeystoneAnalysis.Found)?.habit

    @Test
    fun `the keystone is the habit on whose days the others are done`() {
        // Habits 1 and 2 are done on the same days, and habit 3 every day.
        val keystone = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2), habit(3)),
            completedDates = mapOf(1 to evenDays, 2 to evenDays, 3 to days.toSet()),
            today = today
        ).keystone

        assertEquals(1f, keystone?.rateWith)
        assertEquals(0.5f, keystone?.rateWithout)
        // Never missed, habit 3 has no days to compare with.
        assertNotEquals(3, keystone?.habitId)
    }

    @Test
    fun `no habit stands out when the others do as well without it`() {
        val analysis = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2)),
            completedDates = mapOf(1 to evenDays, 2 to days.toSet()),
            today = today
        )

        assertEquals(KeystoneAnalysis.NoneStandsOut, analysis)
    }

    @Test
    fun `a habit is not compared without enough days done and missed`() {
        val fewDays = evenDays.take(4).toSet()
        val analysis = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2)),
            completedDates = mapOf(1 to fewDays, 2 to fewDays),
            today = today
        )

        assertEquals(KeystoneAnalysis.TooEarly, analysis)
        assertEquals(KeystoneAnalysis.TooEarly, calculateKeystoneHabit(listOf(habit(1)), mapOf(1 to evenDays), today))
    }

    /**
     * Habit 1 is done on the first [daysWith] of the 28 days and missed on the others; habit 2 is
     * done on [doneWith] of the days with habit 1 and on [doneWithout] of the days without it.
     */
    private fun twoHabits(daysWith: Int, doneWith: Int, doneWithout: Int): KeystoneAnalysis {
        val with = days.take(daysWith)
        val without = days.drop(daysWith)
        return calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2)),
            completedDates = mapOf(
                1 to with.toSet(),
                2 to (with.take(doneWith) + without.take(doneWithout)).toSet()
            ),
            today = today
        )
    }

    @Test
    fun `a lift of exactly 15 points stands out`() {
        // 13 of 20 days (65%) with habit 1, 4 of 8 days (50%) without it.
        val keystone = twoHabits(daysWith = 20, doneWith = 13, doneWithout = 4).keystone

        assertEquals(1, keystone?.habitId)
        assertEquals(15, keystone?.liftPoints)
    }

    @Test
    fun `a lift below 15 points does not stand out`() {
        // 15 of 20 days (75%) with habit 1, 5 of 8 days (62.5%) without it: 12.5 points.
        assertEquals(KeystoneAnalysis.NoneStandsOut, twoHabits(daysWith = 20, doneWith = 15, doneWithout = 5))
    }

    @Test
    fun `five days done and five missed are enough to compare, four are not`() {
        val tenDays = days.takeLast(10)
        fun analysis(doneDays: Int) = calculateKeystoneHabit(
            habits = listOf(habit(1, created = tenDays.first()), habit(2, created = tenDays.first())),
            completedDates = mapOf(1 to tenDays.take(doneDays).toSet(), 2 to tenDays.take(doneDays).toSet()),
            today = today
        )

        // Done on the same days, each habit lifts the other by 100 points once the days can be compared.
        assertEquals(1, analysis(doneDays = 5).keystone?.habitId)
        assertEquals(KeystoneAnalysis.TooEarly, analysis(doneDays = 4))
        // Missed on four of ten days, the habits are too new to call kept up.
        assertEquals(KeystoneAnalysis.TooEarly, analysis(doneDays = 6))
    }

    @Test
    fun `habits that are never missed are told apart from too little history`() {
        val analysis = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2)),
            completedDates = mapOf(1 to days.toSet(), 2 to days.toSet()),
            today = today
        )

        assertEquals(KeystoneAnalysis.RarelyMissed, analysis)
    }

    @Test
    fun `habits missed on four days of 28 are still rarely missed`() {
        val nearlyAll = days.drop(4).toSet()
        val analysis = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2)),
            completedDates = mapOf(1 to nearlyAll, 2 to nearlyAll),
            today = today
        )

        assertEquals(KeystoneAnalysis.RarelyMissed, analysis)
    }

    @Test
    fun `habits are not rarely missed while too new to tell`() {
        // Done on all of 19 days: one day short of being kept up.
        val lastDays = days.takeLast(19)
        val analysis = calculateKeystoneHabit(
            habits = listOf(habit(1, created = lastDays.first()), habit(2, created = lastDays.first())),
            completedDates = mapOf(1 to lastDays.toSet(), 2 to lastDays.toSet()),
            today = today
        )

        assertEquals(KeystoneAnalysis.TooEarly, analysis)
    }

    @Test
    fun `a new habit next to one that is kept up is too early to tell`() {
        // Habit 2 was added three days ago, so habit 1 has only those days to be compared on.
        val analysis = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2, created = today.minusDays(3))),
            completedDates = mapOf(1 to days.toSet()),
            today = today
        )

        assertEquals(KeystoneAnalysis.TooEarly, analysis)
    }

    @Test
    fun `habits kept up are not rarely missed while another is missed often`() {
        // Habit 3 is never done, so the user does miss habits.
        val analysis = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2), habit(3)),
            completedDates = mapOf(1 to days.toSet(), 2 to days.toSet()),
            today = today
        )

        assertEquals(KeystoneAnalysis.TooEarly, analysis)
    }

    @Test
    fun `today is left out, as it is not over yet`() {
        val withToday = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2)),
            completedDates = mapOf(1 to evenDays + today, 2 to evenDays),
            today = today
        )
        val withoutToday = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2)),
            completedDates = mapOf(1 to evenDays, 2 to evenDays),
            today = today
        )

        assertEquals(withoutToday, withToday)
    }

    @Test
    fun `days before a habit was created are not counted as missed`() {
        // Habit 2 is only as old as the last 14 days and done on all of their even days.
        val lastTwoWeeks = days.takeLast(14)
        val analysis = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2, created = lastTwoWeeks.first())),
            completedDates = mapOf(1 to evenDays, 2 to evenDays.filter { it in lastTwoWeeks }.toSet()),
            today = today
        )

        assertEquals(1f, analysis.keystone?.rateWith)
        assertEquals(0f, analysis.keystone?.rateWithout)
    }

    @Test
    fun `only days the habits are scheduled on are compared`() {
        // Habit 2 is only due on weekdays, so weekends say nothing about how it goes with habit 1.
        val weekdays = DayOfWeek.entries.take(5).toSet()
        val weekdayDates = days.filter { it.dayOfWeek.value <= 5 }.toSet()
        val analysis = calculateKeystoneHabit(
            habits = listOf(habit(1), habit(2, scheduledDays = weekdays)),
            completedDates = mapOf(1 to evenDays, 2 to evenDays.filter { it in weekdayDates }.toSet()),
            today = today
        )

        assertEquals(1f, analysis.keystone?.rateWith)
        assertEquals(0f, analysis.keystone?.rateWithout)
    }
}
