package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.model.TimeOfDayAnalysis
import com.example.pattern.domain.model.TimePeriod
import kotlinx.collections.immutable.persistentListOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class TimeOfDayTest {

    private val zone = ZoneId.of("Europe/Istanbul")
    private val day = LocalDate.of(2026, 12, 9)

    private fun habit(id: Int) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "📚",
        isCompleted = false,
        createdAt = 0L,
        accentColorHex = "#A6BFE8",
        reminderTime = null,
        motivation = null
    )

    private fun completedAt(time: String, habitId: Int = 1, completed: Boolean = true) = HabitDailyState(
        habitId = habitId,
        date = day.toString(),
        isCompleted = completed,
        completedAtMs = day.atTime(LocalTime.parse(time)).atZone(zone).toInstant().toEpochMilli()
    )

    @Test
    fun `completions count in the part of the day of the user's zone`() {
        val analysis = calculateTimeOfDay(
            habits = listOf(habit(1)),
            history = listOf(completedAt("07:00"), completedAt("08:30"), completedAt("13:00"), completedAt("22:00")),
            zone = zone
        )

        assertEquals(listOf(2, 1, 0, 1), analysis.counts)
    }

    @Test
    fun `only completed habits that still exist and have a time count`() {
        val analysis = calculateTimeOfDay(
            habits = listOf(habit(1)),
            history = listOf(
                completedAt("07:00", completed = false),
                completedAt("07:00", habitId = 2),
                HabitDailyState(habitId = 1, date = day.toString(), isCompleted = true)
            ),
            zone = zone
        )

        assertEquals(0, analysis.total)
    }

    @Test
    fun `the best time of day needs enough completions`() {
        val tooFew = TimeOfDayAnalysis(persistentListOf(5, 2, 1, 1))
        val enough = TimeOfDayAnalysis(persistentListOf(5, 2, 2, 1))

        assertFalse(tooFew.isReliable)
        assertNull(tooFew.bestPeriod)
        assertTrue(enough.isReliable)
        assertEquals(TimePeriod.MORNING, enough.bestPeriod)
        assertEquals(0.5f, enough.shareOf(TimePeriod.MORNING))
    }

    @Test
    fun `of equally busy parts of the day the earlier one is the best`() {
        assertEquals(TimePeriod.AFTERNOON, TimeOfDayAnalysis(persistentListOf(1, 6, 6, 0)).bestPeriod)
    }
}
