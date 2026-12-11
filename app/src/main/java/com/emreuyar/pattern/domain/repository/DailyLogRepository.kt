package com.emreuyar.pattern.domain.repository

import com.emreuyar.pattern.domain.model.HabitDailyState
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface DailyLogRepository {
    fun getDailyStatesForDate(date: String): Flow<List<HabitDailyState>>
    fun getDailyStatesForHabit(habitId: Int): Flow<List<HabitDailyState>>
    fun getAllDailyStatesStream(): Flow<List<HabitDailyState>>
    fun getDailyStatesInRangeStream(startDate: String, endDate: String): Flow<List<HabitDailyState>>
    fun getCompletedDatesStream(): Flow<Map<Int, Set<LocalDate>>>
    suspend fun getDailyStatesForHabitOnce(habitId: Int): List<HabitDailyState>
    suspend fun upsertDailyState(state: HabitDailyState)
    suspend fun getDailyStateOnce(habitId: Int, date: String): HabitDailyState?
}
