package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.emreuyar.pattern.R

/** Starts and pauses the timer of a habit until it is completed. */
@Composable
fun TimerRing(
    progress: Float,
    isCompleted: Boolean,
    isRunning: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val description = stringResource(
        when {
            isCompleted -> R.string.home_completed
            isRunning -> R.string.home_timer_pause
            else -> R.string.home_timer_start
        }
    )

    HabitRing(
        progress = progress,
        isCompleted = isCompleted,
        isInProgress = isRunning,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = Modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !isCompleted,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = description }
    ) {
        RingIcon(if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow)
    }
}
