package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.HabitDailyState
import java.time.LocalDate

/** The days each habit was completed on, by habit id. */
internal fun List<HabitDailyState>.completedDatesByHabit(): Map<Int, Set<LocalDate>> = this
    .filter { it.isCompleted }
    .groupBy({ it.habitId }, { LocalDate.parse(it.date) })
    .mapValues { (_, dates) -> dates.toSet() }
