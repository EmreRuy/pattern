package com.example.pattern.ui.screens.addHabitScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.pattern.R
import com.example.pattern.ui.screens.profileScreen.components.WheelPicker
import com.example.pattern.ui.theme.Spacing
import java.time.DayOfWeek
import kotlinx.collections.immutable.ImmutableList

private const val MaxTaskCount = 100

@Composable
fun TaskTypeOfHabits(
    selectedDays: ImmutableList<DayOfWeek>,
    onDaysChange: (List<DayOfWeek>) -> Unit,
    taskCount: Int,
    onTaskCountChange: (Int) -> Unit
) {
    var showCountPicker by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)) {
        DaySelector(selectedDays = selectedDays, onDaysChange = onDaysChange)
        DailyGoalCard(
            title = stringResource(R.string.add_times_label),
            icon = Icons.Default.AddCircle,
            value = pluralStringResource(R.plurals.add_times_value, taskCount, taskCount),
            onClick = { showCountPicker = true }
        )
    }

    if (showCountPicker) {
        var count by remember { mutableIntStateOf(taskCount) }

        PickerSheet(
            title = stringResource(R.string.add_times_title),
            onDismiss = { showCountPicker = false },
            onConfirm = {
                onTaskCountChange(count)
                showCountPicker = false
            }
        ) {
            WheelPicker(
                items = remember { (1..MaxTaskCount).map { it.toString() } },
                selectedIndex = count - 1,
                onSelectedIndexChange = { count = it + 1 }
            )
        }
    }
}
