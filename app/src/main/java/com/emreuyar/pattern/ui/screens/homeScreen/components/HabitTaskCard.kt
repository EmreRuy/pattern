package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.model.HabitCardModel

@Composable
fun HabitTaskCard(
    habit: HabitCardModel,
    shape: Shape,
    isToday: Boolean,
    onCardClick: (Int) -> Unit,
    onTaskCompleted: (habitId: Int, completed: Boolean) -> Unit,
    onTaskIncrement: (habitId: Int) -> Unit = {}
) {
    val taskCount = habit.taskCount ?: 1
    val isMultiStep = taskCount > 1
    val subtitle = if (isMultiStep) {
        pluralStringResource(R.plurals.habit_goal_times, taskCount, taskCount)
    } else {
        stringResource(R.string.habit_type_task)
    }

    BaseHabitCard(
        habit = habit,
        shape = shape,
        onCardClick = onCardClick,
        enabled = !habit.isReadOnly,
        subtitle = AnnotatedString(subtitle),
        action = {
            if (!habit.isReadOnly) {
                TaskRing(
                    checked = habit.isTaskChecked,
                    taskCount = taskCount,
                    completedCount = habit.completedCount,
                    enabled = isToday,
                    onToggle = {
                        if (isMultiStep && !habit.isTaskChecked) {
                            onTaskIncrement(habit.id)
                        } else {
                            onTaskCompleted(habit.id, !habit.isTaskChecked)
                        }
                    }
                )
            }
        }
    )
}
