package com.example.pattern.ui.screens.homeScreen.components

import android.os.SystemClock
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.example.pattern.ui.model.HabitCardModel
import com.example.pattern.ui.theme.EmphasizedWeight
import com.example.pattern.ui.utils.durationText
import kotlinx.coroutines.delay

/**
 * Staff Engineer Optimized HabitBuildCard.
 *
 * Top 1% Refinements:
 * 1. Clock-Jump Protection: Uses SystemClock.elapsedRealtime() for the UI ticker.
 *    This ensures the countdown remains accurate even if the system clock shifts.
 */
@Composable
fun HabitBuildCard(
    habit: HabitCardModel,
    shape: Shape,
    isToday: Boolean,
    onStartTimer: (HabitCardModel) -> Unit,
    onPauseTimer: (HabitCardModel) -> Unit,
    onResumeTimer: (HabitCardModel) -> Unit,
    onTimerFinished: (HabitCardModel) -> Unit,
    onUnfinishTimer: (Int) -> Unit,
    onCardClick: (Int) -> Unit,
) {
    val totalMillis = remember(habit.durationInMinutes) {
        (habit.durationInMinutes ?: 0) * 60_000L
    }

    // Capture baseline values to make the ticker immune to wall-clock changes.
    val baseTimeState = remember(habit.id, habit.activeSessionStartMs, habit.accumulatedTimeMs, habit.durationInMinutes) {
        val nowWall = System.currentTimeMillis()
        val nowElapsed = SystemClock.elapsedRealtime()
        val initialElapsed = habit.calculateTotalTimeMs(nowWall)
        initialElapsed to nowElapsed
    }

    val currentElapsedMs = produceState(initialValue = baseTimeState.first, keys = arrayOf(baseTimeState, habit.isTimerRunning)) {
        if (habit.isTimerRunning) {
            while (true) {
                // Wakes up when the next second begins, so that the timer never skips one.
                delay(1000 - value % 1000)
                val nowElapsed = SystemClock.elapsedRealtime()
                val sessionIncrement = (nowElapsed - baseTimeState.second).coerceAtLeast(0L)
                value = baseTimeState.first + sessionIncrement
            }
        } else {
            value = baseTimeState.first
        }
    }

    // Derived states for UI
    val remainingMillis = remember(currentElapsedMs.value, totalMillis) {
        (totalMillis - currentElapsedMs.value).coerceAtLeast(0L)
    }

    val progress = remember(remainingMillis, totalMillis) {
        if (totalMillis == 0L) 0f
        else 1f - (remainingMillis.toFloat() / totalMillis.toFloat()).coerceIn(0f, 1f)
    }

    val isTimerFinished = remember(habit.isCompleted, habit.activeSessionStartMs, remainingMillis) {
        !habit.isCompleted && remainingMillis <= 0 && habit.activeSessionStartMs != null
    }

    LaunchedEffect(isTimerFinished) {
        if (isTimerFinished) {
            onTimerFinished(habit)
        }
    }

    val goal = durationText(habit.durationInMinutes ?: 0)
    val isInProgress = !habit.isCompleted && (habit.isTimerRunning || currentElapsedMs.value > 0)

    BaseHabitCard(
        habit = habit,
        shape = shape,
        onCardClick = onCardClick,
        enabled = !habit.isReadOnly,
        subtitle = when {
            totalMillis == 0L -> null
            isInProgress -> timerText(
                // Never exceeds the goal, even if the timer is finished a moment late.
                elapsedMillis = currentElapsedMs.value.coerceAtMost(totalMillis),
                goal = goal
            )
            else -> AnnotatedString(goal)
        },
        action = {
            if (!habit.isReadOnly) {
                TimerRing(
                    progress = progress,
                    isCompleted = habit.isCompleted,
                    isRunning = habit.isTimerRunning,
                    enabled = isToday,
                    onClick = {
                        if (habit.isCompleted) {
                            onUnfinishTimer(habit.id)
                            return@TimerRing
                        }

                        when {
                            habit.isTimerRunning -> onPauseTimer(habit)
                            habit.accumulatedTimeMs > 0 -> onResumeTimer(habit)
                            else -> onStartTimer(habit)
                        }
                    }
                )
            }
        }
    )
}

/** Emphasizes the elapsed time over the [goal], like the completed count in the date header. */
@Composable
private fun timerText(elapsedMillis: Long, goal: String): AnnotatedString {
    val elapsedStyle = SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = EmphasizedWeight)
    return buildAnnotatedString {
        withStyle(elapsedStyle) { append(formatDurationFast(elapsedMillis)) }
        append(" / $goal")
    }
}

/**
 * Staff-level manual formatter.
 * Avoids String.format which uses reflection and regex internally.
 */
private fun formatDurationFast(millis: Long): String {
    val totalSeconds = millis / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return buildString(8) {
        if (hours > 0) {
            append(hours)
            append(':')
            if (minutes < 10) append('0')
        }
        append(minutes)
        append(':')
        if (seconds < 10) append('0')
        append(seconds)
    }
}
