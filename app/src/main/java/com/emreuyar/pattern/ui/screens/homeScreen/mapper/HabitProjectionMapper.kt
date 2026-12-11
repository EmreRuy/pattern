package com.emreuyar.pattern.ui.screens.homeScreen.mapper

import com.emreuyar.pattern.domain.model.HabitWithStatus
import com.emreuyar.pattern.domain.usecase.HabitProjectionData
import com.emreuyar.pattern.ui.mapper.toCardModel
import com.emreuyar.pattern.ui.model.HabitCardModel
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitProjectionMapper @Inject constructor() {
    fun map(data: HabitProjectionData, date: LocalDate, today: LocalDate): List<HabitCardModel> {
        val dailyStatesForDate = data.dailyStates[date] ?: emptyMap()
        val isFuture = date.isAfter(today)

        return data.allHabits.mapNotNull { habit ->
            if (habit.isScheduledOn(date)) {
                val streak = if (!isFuture) {
                    data.streaks[habit.id]?.currentStreak ?: 0
                } else 0
                
                HabitWithStatus(
                    habit = habit,
                    dailyState = if (isFuture) null else dailyStatesForDate[habit.id],
                    currentStreak = streak,
                    isReadOnly = isFuture
                ).toCardModel()
            } else {
                null
            }
        }
    }
}
