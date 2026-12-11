package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.model.HabitCardModel

@Composable
fun HabitQuitCard(
    habit: HabitCardModel,
    shape: Shape,
    isToday: Boolean,
    onCardClick: (Int) -> Unit,
    onTaskCompleted: (habitId: Int, completed: Boolean) -> Unit,
) {
    BaseHabitCard(
        habit = habit,
        shape = shape,
        onCardClick = onCardClick,
        enabled = !habit.isReadOnly,
        subtitle = AnnotatedString(stringResource(R.string.habit_type_quit)),
        action = {
            if (!habit.isReadOnly) {
                TaskRing(
                    checked = habit.isTaskChecked,
                    enabled = isToday,
                    onToggle = {
                        onTaskCompleted(habit.id, !habit.isTaskChecked)
                    }
                )
            }
        }
    )
}
