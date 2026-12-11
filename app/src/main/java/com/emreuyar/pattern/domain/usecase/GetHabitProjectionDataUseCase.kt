package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.DayCompletion
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.StreakInfo
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.streak.StreakCalculator
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject

data class HabitProjectionData(
    val allHabits: List<Habit>,
    val streaks: Map<Int, StreakInfo>,
    val dailyStates: Map<LocalDate, Map<Int, HabitDailyState>>,
    /** Progress of every loaded day, including days without scheduled habits. */
    val completions: ImmutableMap<LocalDate, DayCompletion>
)

class GetHabitProjectionDataUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val streakCalculator: StreakCalculator
) {
    operator fun invoke(today: LocalDate): Flow<HabitProjectionData> {
        val rangeStart = today.minusMonths(3)
        val rangeEnd = today.plusMonths(1)

        return combine(
            habitRepository.getAllHabitsStream(),
            dailyLogRepository.getCompletedDatesStream(),
            dailyLogRepository.getDailyStatesInRangeStream(rangeStart.toString(), rangeEnd.toString())
        ) { allHabits, completedDatesMap, rangeDailyStates ->
            
            val streaks = allHabits.associate { habit ->
                val completionDates = completedDatesMap[habit.id] ?: emptySet()
                val history = completionDates.map { 
                    HabitDailyState(habitId = habit.id, date = it.toString(), isCompleted = true) 
                }
                habit.id to streakCalculator.calculate(habit, history, today)
            }

            val dailyStatesMap = rangeDailyStates
                .groupBy { LocalDate.parse(it.date) }
                .mapValues { entry -> entry.value.associateBy { it.habitId } }

            HabitProjectionData(
                allHabits = allHabits,
                streaks = streaks,
                dailyStates = dailyStatesMap,
                completions = completionsBetween(rangeStart, rangeEnd, allHabits, dailyStatesMap)
            )
        }
    }

    private fun completionsBetween(
        start: LocalDate,
        end: LocalDate,
        habits: List<Habit>,
        dailyStates: Map<LocalDate, Map<Int, HabitDailyState>>
    ): ImmutableMap<LocalDate, DayCompletion> =
        generateSequence(start) { it.plusDays(1) }
            .takeWhile { it <= end }
            .associateWith { date ->
                completionOf(habits.filter { it.isScheduledOn(date) }, dailyStates[date].orEmpty())
            }
            .toImmutableMap()

    private fun completionOf(scheduled: List<Habit>, states: Map<Int, HabitDailyState>) =
        DayCompletion(
            completed = scheduled.count { states[it.id]?.isCompleted == true },
            scheduled = scheduled.size
        )
}
