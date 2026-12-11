package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.usecase.HabitProjectionData
import com.emreuyar.pattern.ui.model.HabitCardModel
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.groupItemShape
import com.emreuyar.pattern.utils.CalendarMathProvider
import java.time.LocalDate
import kotlinx.coroutines.flow.drop

@Immutable
data class HabitCardList(val items: List<HabitCardModel>)

/**
 * A pager that displays habit cards for different days.
 * Optimized for clean transitions and minimal recomposition.
 */
@Composable
fun HabitCardsPager(
    pagerState: PagerState,
    today: LocalDate,
    onProject: (LocalDate) -> List<HabitCardModel>,
    projectionData: HabitProjectionData?,
    hasAnyHabits: Boolean,
    isLoading: Boolean,
    paddingValues: PaddingValues,
    onTaskCompleted: (Int, LocalDate, Boolean) -> Unit,
    onTaskIncrement: (Int, LocalDate) -> Unit,
    onTimerFinished: (HabitCardModel, LocalDate) -> Unit,
    onUnfinishTimer: (Int, LocalDate) -> Unit,
    onHabitCardClick: (Int) -> Unit,
    onStartTimer: (HabitCardModel, LocalDate) -> Unit,
    onPauseTimer: (HabitCardModel, LocalDate) -> Unit,
    onResumeTimer: (HabitCardModel, LocalDate) -> Unit,
) {
    val haptic = LocalHapticFeedback.current

    // Haptic feedback when the user settles on a new page
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.drop(1).collect {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        key = { it },
        beyondViewportPageCount = 1
    ) { pageIndex ->
        val date = remember(pageIndex) {
            CalendarMathProvider.getDateFromDayIndex(pageIndex)
        }

        val habits = remember(pageIndex, projectionData) {
            onProject(date)
        }

        val isToday = date == today

        HabitListContent(
            habits = HabitCardList(habits),
            hasAnyHabits = hasAnyHabits,
            isLoading = isLoading,
            date = date,
            paddingValues = paddingValues,
            isToday = isToday,
            onTaskCompleted = onTaskCompleted,
            onTaskIncrement = onTaskIncrement,
            onTimerFinished = onTimerFinished,
            onUnfinishTimer = onUnfinishTimer,
            onHabitCardClick = onHabitCardClick,
            onStartTimer = onStartTimer,
            onPauseTimer = onPauseTimer,
            onResumeTimer = onResumeTimer
        )
    }
}

@Composable
private fun HabitListContent(
    habits: HabitCardList,
    hasAnyHabits: Boolean,
    isLoading: Boolean,
    date: LocalDate,
    paddingValues: PaddingValues,
    isToday: Boolean,
    onTaskCompleted: (Int, LocalDate, Boolean) -> Unit,
    onTaskIncrement: (Int, LocalDate) -> Unit,
    onTimerFinished: (HabitCardModel, LocalDate) -> Unit,
    onUnfinishTimer: (Int, LocalDate) -> Unit,
    onHabitCardClick: (Int) -> Unit,
    onStartTimer: (HabitCardModel, LocalDate) -> Unit,
    onPauseTimer: (HabitCardModel, LocalDate) -> Unit,
    onResumeTimer: (HabitCardModel, LocalDate) -> Unit,
) {
    if (habits.items.isEmpty()) {
        if (!isLoading) {
            val message = stringResource(
                if (hasAnyHabits) R.string.home_empty_scheduled else R.string.home_empty_no_habits
            )
            EmptyStateMessage(paddingValues, message)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Spacing.cardGap,
                top = paddingValues.calculateTopPadding(),
                end = Spacing.cardGap,
                bottom = paddingValues.calculateBottomPadding() + Spacing.large
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.groupGap)
        ) {
            itemsIndexed(
                items = habits.items,
                key = { _, habit ->
                    "${habit.id}_${habit.type}_${habit.durationInMinutes ?: 0}_${habit.taskCount ?: 0}"
                },
                contentType = { _, habit -> habit.type }
            ) { index, habit ->
                val shape = groupItemShape(index, habits.items.size)

                when (habit.type) {
                    HabitType.BUILD -> HabitBuildCard(
                        habit = habit,
                        shape = shape,
                        isToday = isToday,
                        onTimerFinished = { onTimerFinished(it, date) },
                        onUnfinishTimer = { onUnfinishTimer(it, date) },
                        onCardClick = onHabitCardClick,
                        onStartTimer = { onStartTimer(it, date) },
                        onPauseTimer = { onPauseTimer(it, date) },
                        onResumeTimer = { onResumeTimer(it, date) }
                    )

                    HabitType.TASK -> HabitTaskCard(
                        habit = habit,
                        shape = shape,
                        isToday = isToday,
                        onTaskCompleted = { id, completed -> onTaskCompleted(id, date, completed) },
                        onTaskIncrement = { id -> onTaskIncrement(id, date) },
                        onCardClick = onHabitCardClick
                    )

                    HabitType.QUIT -> HabitQuitCard(
                        habit = habit,
                        shape = shape,
                        isToday = isToday,
                        onTaskCompleted = { id, completed -> onTaskCompleted(id, date, completed) },
                        onCardClick = onHabitCardClick
                    )
                }
            }
        }
    }
}
