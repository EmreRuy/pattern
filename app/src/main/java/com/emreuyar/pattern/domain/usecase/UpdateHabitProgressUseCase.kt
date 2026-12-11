package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.time.AppClock
import com.emreuyar.pattern.domain.experience.ExperienceUtils
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Records progress on a habit's day: the timer of a Grow habit and the check or steps of a task.
 *
 * - A mutex keeps a double tap from applying an action twice.
 * - Each action runs in one transaction, and the XP a completion earns is written with it.
 * - A session's length is measured with clock.elapsedRealtimeMs() while the app runs, so it is
 *   not thrown off if the system clock changes.
 */
class UpdateHabitProgressUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val clock: AppClock
) {
    private val mutex = Mutex()
    
    /**
     * In-memory cache of session start times using elapsedRealtime().
     * This ensures timers are immune to system clock changes while the app is alive.
     */
    private val activeSessionElapsedStarts = ConcurrentHashMap<Int, Long>()

    suspend fun startTimer(habitId: Int, date: LocalDate) = mutex.withLock {
        habitRepository.withTransaction {
            val dateStr = date.toString()
            habitRepository.getHabitOnce(habitId) ?: return@withTransaction
            val currentDaily = dailyLogRepository.getDailyStateOnce(habitId, dateStr)
            
            // Safety: Don't start if already completed or already running
            if (currentDaily?.isCompleted == true || currentDaily?.activeSessionStartMs != null) return@withTransaction
            
            val updated = (currentDaily ?: HabitDailyState(habitId = habitId, date = dateStr)).copy(
                activeSessionStartMs = clock.nowMillis(),
                isCompleted = false
            )
            dailyLogRepository.upsertDailyState(updated)
            activeSessionElapsedStarts[habitId] = clock.elapsedRealtimeMs()
        }
    }

    suspend fun pauseTimer(habitId: Int, date: LocalDate) = mutex.withLock {
        habitRepository.withTransaction {
            val dateStr = date.toString()
            val currentDaily = dailyLogRepository.getDailyStateOnce(habitId, dateStr) ?: return@withTransaction
            
            // Safety check: can't pause if already completed or not running
            if (currentDaily.isCompleted || currentDaily.activeSessionStartMs == null) return@withTransaction
            
            val duration = calculateSessionDuration(habitId, currentDaily.activeSessionStartMs)
            
            dailyLogRepository.upsertDailyState(currentDaily.copy(
                accumulatedTimeMs = currentDaily.accumulatedTimeMs + duration,
                activeSessionStartMs = null
            ))
            activeSessionElapsedStarts.remove(habitId)
        }
    }

    suspend fun resumeTimer(habitId: Int, date: LocalDate) = mutex.withLock {
        habitRepository.withTransaction {
            val dateStr = date.toString()
            val currentDaily = dailyLogRepository.getDailyStateOnce(habitId, dateStr) ?: return@withTransaction
            
            // Safety check: can't resume if already completed or already running
            if (currentDaily.isCompleted || currentDaily.activeSessionStartMs != null) return@withTransaction
            
            dailyLogRepository.upsertDailyState(currentDaily.copy(
                activeSessionStartMs = clock.nowMillis()
            ))
            activeSessionElapsedStarts[habitId] = clock.elapsedRealtimeMs()
        }
    }

    suspend fun finishTimer(habitId: Int, date: LocalDate) = mutex.withLock {
        habitRepository.withTransaction {
            val dateStr = date.toString()
            val habit = habitRepository.getHabitOnce(habitId) ?: return@withTransaction
            val currentDaily = dailyLogRepository.getDailyStateOnce(habitId, dateStr) ?: HabitDailyState(habitId = habitId, date = dateStr)
            
            if (currentDaily.isCompleted) return@withTransaction
            
            val finalDuration = calculateSessionDuration(habitId, currentDaily.activeSessionStartMs)
            val finalAccumulated = currentDaily.accumulatedTimeMs + finalDuration

            val updated = currentDaily
                .copy(accumulatedTimeMs = finalAccumulated, activeSessionStartMs = null)
                .complete(ExperienceUtils.xpForCompletion(habit), completionMoment(date))
            dailyLogRepository.upsertDailyState(updated)
            activeSessionElapsedStarts.remove(habitId)
        }
    }

    suspend fun unfinishTimer(habitId: Int, date: LocalDate) = mutex.withLock {
        habitRepository.withTransaction {
            val currentDaily = dailyLogRepository.getDailyStateOnce(habitId, date.toString()) ?: return@withTransaction
            if (!currentDaily.isCompleted) return@withTransaction

            dailyLogRepository.upsertDailyState(currentDaily.uncomplete())
        }
    }

    suspend fun toggleTask(habitId: Int, date: LocalDate, completed: Boolean) = mutex.withLock {
        habitRepository.withTransaction {
            val dateStr = date.toString()
            val habit = habitRepository.getHabitOnce(habitId) ?: return@withTransaction
            val currentDaily = dailyLogRepository.getDailyStateOnce(habitId, dateStr)
            
            val wasCompleted = currentDaily?.isCompleted == true

            if (wasCompleted == completed) return@withTransaction

            val state = currentDaily ?: HabitDailyState(habitId = habitId, date = dateStr)
            val updatedState = if (completed) {
                state.copy(completedCount = habit.taskCount ?: 1)
                    .complete(ExperienceUtils.xpForCompletion(habit), completionMoment(date))
            } else {
                state.copy(completedCount = 0).uncomplete()
            }
            dailyLogRepository.upsertDailyState(updatedState)
        }
    }

    suspend fun incrementTask(habitId: Int, date: LocalDate) = mutex.withLock {
        habitRepository.withTransaction {
            val dateStr = date.toString()
            val habit = habitRepository.getHabitOnce(habitId) ?: return@withTransaction
            val currentDaily = dailyLogRepository.getDailyStateOnce(habitId, dateStr) ?: HabitDailyState(habitId = habitId, date = dateStr)

            val taskCount = habit.taskCount ?: 1
            if (currentDaily.completedCount >= taskCount) return@withTransaction

            val counted = currentDaily.copy(completedCount = currentDaily.completedCount + 1)
            val updatedState = if (counted.completedCount >= taskCount) {
                counted.complete(ExperienceUtils.xpForCompletion(habit), completionMoment(date))
            } else {
                counted.uncomplete()
            }
            dailyLogRepository.upsertDailyState(updatedState)
        }
    }

    /**
     * The moment a habit is completed. It is only known when the habit is completed on its own day:
     * a day completed later would otherwise seem to have been done at the time it was caught up on.
     */
    private fun completionMoment(date: LocalDate): Long? = clock.nowMillis().takeIf { date == clock.today() }

    /**
     * Anti-Cheat Duration Logic:
     * Calculates duration by preferring elapsedRealtime() to prevent clock jumps.
     * Falls back to clock.nowMillis() only if the session start is not in memory
     * (e.g. after an app restart).
     */
    private fun calculateSessionDuration(habitId: Int, persistedStartMs: Long?): Long {
        if (persistedStartMs == null) return 0L
        
        val elapsedStart = activeSessionElapsedStarts[habitId]
        val nowElapsed = clock.elapsedRealtimeMs()
        val nowWall = clock.nowMillis()
        
        return if (elapsedStart != null) {
            (nowElapsed - elapsedStart).coerceAtLeast(0L)
        } else {
            // Fallback for sessions resumed after app restart
            (nowWall - persistedStartMs).coerceAtLeast(0L)
        }
    }
}

