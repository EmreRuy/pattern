package com.emreuyar.pattern.data.repository

import com.emreuyar.pattern.data.local.dao.HabitDao
import com.emreuyar.pattern.data.mapper.toDomain
import com.emreuyar.pattern.data.mapper.toLocal
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyLogRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao
) : DailyLogRepository {

    override fun getDailyStatesForDate(date: String): Flow<List<HabitDailyState>> =
        habitDao.getDailyStatesForDate(date)
            .distinctUntilChanged { old, new ->
                if (old.size != new.size) return@distinctUntilChanged false
                old.zip(new).all { (o, n) ->
                    // Structural equality for logging: ignore intermediate timer ticks
                    o.habitId == n.habitId && 
                    o.date == n.date && 
                    o.isCompleted == n.isCompleted && 
                    o.completedCount == n.completedCount &&
                    o.accumulatedTimeMs == n.accumulatedTimeMs &&
                    o.activeSessionStartMs == n.activeSessionStartMs &&
                    o.xpEarned == n.xpEarned
                }
            }
            .map { list -> list.map { it.toDomain() } }

    override fun getDailyStatesForHabit(habitId: Int): Flow<List<HabitDailyState>> =
        habitDao.getDailyStatesForHabit(habitId).map { list -> list.map { it.toDomain() } }

    override fun getAllDailyStatesStream(): Flow<List<HabitDailyState>> =
        habitDao.getAllDailyStates()
            .distinctUntilChanged { old, new ->
                if (old.size != new.size) return@distinctUntilChanged false
                old.zip(new).all { (o, n) ->
                    o.habitId == n.habitId && 
                    o.date == n.date && 
                    o.isCompleted == n.isCompleted && 
                    o.completedCount == n.completedCount &&
                    o.accumulatedTimeMs == n.accumulatedTimeMs &&
                    o.activeSessionStartMs == n.activeSessionStartMs &&
                    o.xpEarned == n.xpEarned
                }
            }
            .map { list -> list.map { it.toDomain() } }

    override fun getDailyStatesInRangeStream(startDate: String, endDate: String): Flow<List<HabitDailyState>> =
        habitDao.getDailyStatesInRange(startDate, endDate)
            .distinctUntilChanged { old, new ->
                if (old.size != new.size) return@distinctUntilChanged false
                old.zip(new).all { (o, n) ->
                    o.habitId == n.habitId && 
                    o.date == n.date && 
                    o.isCompleted == n.isCompleted && 
                    o.completedCount == n.completedCount &&
                    o.accumulatedTimeMs == n.accumulatedTimeMs &&
                    o.activeSessionStartMs == n.activeSessionStartMs &&
                    o.xpEarned == n.xpEarned
                }
            }
            .map { list -> list.map { it.toDomain() } }

    override fun getCompletedDatesStream(): Flow<Map<Int, Set<LocalDate>>> {
        return habitDao.getAllCompletedDates()
            .distinctUntilChanged()
            .map { list ->
                list.groupBy({ it.habitId }, { LocalDate.parse(it.date) })
                    .mapValues { it.value.toSet() }
            }
            .flowOn(Dispatchers.Default)
    }

    override suspend fun getDailyStatesForHabitOnce(habitId: Int): List<HabitDailyState> =
        habitDao.getDailyStatesForHabitOnce(habitId).map { it.toDomain() }

    /** Throws if the day cannot be saved, so that the caller can tell the user. */
    override suspend fun upsertDailyState(state: HabitDailyState) {
        habitDao.upsertDailyState(state.toLocal())
    }

    override suspend fun getDailyStateOnce(habitId: Int, date: String): HabitDailyState? =
        habitDao.getDailyStateOnce(habitId, date)?.toDomain()
}
