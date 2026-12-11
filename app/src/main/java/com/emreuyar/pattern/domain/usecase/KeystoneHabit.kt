package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.KeystoneAnalysis
import com.emreuyar.pattern.domain.model.KeystoneHabit
import java.time.LocalDate

/** How many days a habit has to have been done, and missed, for the two to be compared. */
private const val MinDaysEachWay = 5

/**
 * How many days a habit missed too rarely to compare has to have been done to count as kept up:
 * with at most four misses, 20 days done are over 80% of its days.
 */
private const val MinDaysKeptUp = 20

/**
 * How many percentage points better the other habits have to do on a habit's days for it to stand
 * out. Compared in the whole points the user reads, so that a habit shown with this lift counts.
 */
private const val MinLiftPoints = 15

/**
 * Of the habits, the one on whose days the other habits were completed most often compared with
 * the days it was missed, over the last [PatternWindowDays] days, if one stands out clearly.
 */
internal fun calculateKeystoneHabit(
    habits: List<Habit>,
    completedDates: Map<Int, Set<LocalDate>>,
    today: LocalDate
): KeystoneAnalysis {
    if (habits.size < 2) return KeystoneAnalysis.TooEarly
    val comparisons = habits.map { habit -> compareDays(habit, habits, completedDates, today) }
    val keystones = comparisons.mapNotNull(DayComparison::keystone)

    if (keystones.isEmpty()) {
        return if (comparisons.areRarelyMissed()) KeystoneAnalysis.RarelyMissed else KeystoneAnalysis.TooEarly
    }
    return keystones
        .filter { it.liftPoints >= MinLiftPoints }
        .maxByOrNull { it.lift }
        ?.let(KeystoneAnalysis::Found)
        ?: KeystoneAnalysis.NoneStandsOut
}

/**
 * Whether at least two habits are kept up, done on most of their days and missed too rarely to
 * compare, and no habit was missed often: the history is long enough, the user just keeps up.
 */
private fun List<DayComparison>.areRarelyMissed(): Boolean =
    count { it.isKeptUp } >= 2 && none { it.daysWithout >= MinDaysEachWay }

/**
 * How the other habits went on the [daysWith] a habit was done and the [daysWithout] it was
 * missed, and the [keystone] they make of it if both are enough to compare.
 */
private class DayComparison(val daysWith: Int, val daysWithout: Int, val keystone: KeystoneHabit?) {
    val isKeptUp: Boolean get() = daysWith >= MinDaysKeptUp && daysWithout < MinDaysEachWay
}

/** How the other habits went on the days [habit] was done and on those it was missed. */
private fun compareDays(
    habit: Habit,
    habits: List<Habit>,
    completedDates: Map<Int, Set<LocalDate>>,
    today: LocalDate
): DayComparison {
    val others = habits.filter { it.id != habit.id }
    val ownDates = completedDates[habit.id].orEmpty()
    var withIt = Attendance.None
    var withoutIt = Attendance.None
    var daysWith = 0
    var daysWithout = 0

    habit.dueDaysBefore(today, PatternWindowDays).forEach { date ->
        val due = others.filter { it.isDueOn(date) }
        if (due.isEmpty()) return@forEach
        val attendance = Attendance(
            scheduled = due.size,
            completed = due.count { date in completedDates[it.id].orEmpty() }
        )
        if (date in ownDates) {
            withIt += attendance
            daysWith++
        } else {
            withoutIt += attendance
            daysWithout++
        }
    }
    val isComparable = daysWith >= MinDaysEachWay && daysWithout >= MinDaysEachWay

    return DayComparison(
        daysWith = daysWith,
        daysWithout = daysWithout,
        keystone = if (isComparable) {
            KeystoneHabit(
                habitId = habit.id,
                name = habit.name,
                iconCode = habit.iconCode,
                colorHex = habit.accentColorHex,
                rateWith = withIt.completed.toFloat() / withIt.scheduled,
                rateWithout = withoutIt.completed.toFloat() / withoutIt.scheduled
            )
        } else {
            null
        }
    )
}
