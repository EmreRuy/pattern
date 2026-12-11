package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.theme.emphasized

/** Checks off a habit, in several steps if its [taskCount] is greater than one. */
@Composable
fun TaskRing(
    checked: Boolean,
    onToggle: () -> Unit,
    taskCount: Int = 1,
    completedCount: Int = 0,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val description = stringResource(R.string.home_completed)
    val isMultiStep = taskCount > 1

    HabitRing(
        progress = if (isMultiStep) completedCount.toFloat() / taskCount else 0f,
        isCompleted = checked,
        isInProgress = completedCount > 0,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = Modifier
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onToggle() }
            )
            .semantics { contentDescription = description }
    ) {
        if (isMultiStep) {
            Text(
                text = completedCount.toString(),
                style = MaterialTheme.typography.labelMedium.emphasized()
            )
        }
    }
}
