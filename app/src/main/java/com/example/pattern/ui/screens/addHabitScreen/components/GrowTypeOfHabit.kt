package com.example.pattern.ui.screens.addHabitScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.pattern.R
import com.example.pattern.ui.screens.profileScreen.components.WheelDurationPicker
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.utils.durationText
import java.time.DayOfWeek
import kotlinx.collections.immutable.ImmutableList

@Composable
fun GrowTypeOfHabit(
    selectedDays: ImmutableList<DayOfWeek>,
    onDaysChange: (List<DayOfWeek>) -> Unit,
    durationHours: Int,
    durationMinutes: Int,
    onDurationChange: (Int, Int) -> Unit
) {
    var showDurationPicker by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)) {
        DaySelector(selectedDays = selectedDays, onDaysChange = onDaysChange)
        DailyGoalCard(
            title = stringResource(R.string.add_duration_label),
            icon = Icons.Default.AccessTimeFilled,
            value = durationText(durationHours * 60 + durationMinutes),
            onClick = { showDurationPicker = true }
        )
    }

    if (showDurationPicker) {
        var hours by remember { mutableIntStateOf(durationHours) }
        var minutes by remember { mutableIntStateOf(durationMinutes) }

        PickerSheet(
            title = stringResource(R.string.add_duration_title),
            onDismiss = { showDurationPicker = false },
            onConfirm = {
                onDurationChange(hours, minutes)
                showDurationPicker = false
            }
        ) {
            WheelDurationPicker(
                durationHours = hours,
                durationMinutes = minutes,
                onDurationChange = { newHours, newMinutes ->
                    hours = newHours
                    minutes = newMinutes
                }
            )
        }
    }
}
