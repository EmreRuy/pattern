package com.emreuyar.pattern.ui.screens.addHabitScreen.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.screens.profileScreen.components.WheelDurationPicker
import com.emreuyar.pattern.ui.screens.profileScreen.components.WheelPicker
import com.emreuyar.pattern.ui.screens.settings.components.SettingsItem
import com.emreuyar.pattern.ui.utils.durationText

private const val MaxTaskCount = 100

/** Chooses how long or how often to do a habit each day. There is no goal for habits to quit. */
@Composable
fun DailyGoalSelector(
    type: HabitType,
    durationHours: Int,
    durationMinutes: Int,
    onDurationChange: (hours: Int, minutes: Int) -> Unit,
    taskCount: Int,
    onTaskCountChange: (Int) -> Unit
) {
    AnimatedContent(
        targetState = type,
        modifier = Modifier.fillMaxWidth(),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "dailyGoal"
    ) { shownType ->
        when (shownType) {
            HabitType.BUILD -> DurationGoal(durationHours, durationMinutes, onDurationChange)
            HabitType.TASK -> TaskCountGoal(taskCount, onTaskCountChange)
            HabitType.QUIT -> Unit
        }
    }
}

@Composable
private fun DurationGoal(hours: Int, minutes: Int, onChange: (hours: Int, minutes: Int) -> Unit) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    CardGroup(title = stringResource(R.string.add_daily_goal)) {
        SettingsItem(
            title = stringResource(R.string.add_duration_label),
            onClick = { showPicker = true },
            icon = Icons.Outlined.Schedule,
            value = durationText(hours * 60 + minutes)
        )
    }

    if (showPicker) {
        var pickedHours by rememberSaveable { mutableIntStateOf(hours) }
        var pickedMinutes by rememberSaveable { mutableIntStateOf(minutes) }

        PickerSheet(
            title = stringResource(R.string.add_duration_title),
            onDismiss = { showPicker = false },
            onConfirm = {
                onChange(pickedHours, pickedMinutes)
                showPicker = false
            },
            isConfirmEnabled = pickedHours > 0 || pickedMinutes > 0
        ) {
            WheelDurationPicker(
                durationHours = pickedHours,
                durationMinutes = pickedMinutes,
                onDurationChange = { newHours, newMinutes ->
                    pickedHours = newHours
                    pickedMinutes = newMinutes
                }
            )
        }
    }
}

@Composable
private fun TaskCountGoal(count: Int, onChange: (Int) -> Unit) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    CardGroup(title = stringResource(R.string.add_daily_goal)) {
        SettingsItem(
            title = stringResource(R.string.add_times_label),
            onClick = { showPicker = true },
            icon = Icons.Outlined.Repeat,
            value = pluralStringResource(R.plurals.add_times_value, count, count)
        )
    }

    if (showPicker) {
        var pickedCount by rememberSaveable { mutableIntStateOf(count) }

        PickerSheet(
            title = stringResource(R.string.add_times_title),
            onDismiss = { showPicker = false },
            onConfirm = {
                onChange(pickedCount)
                showPicker = false
            }
        ) {
            WheelPicker(
                items = remember { (1..MaxTaskCount).map { it.toString() } },
                selectedIndex = pickedCount - 1,
                onSelectedIndexChange = { pickedCount = it + 1 }
            )
        }
    }
}
