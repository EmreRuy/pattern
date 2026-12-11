package com.emreuyar.pattern.ui.screens.addHabitScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.ChangeCircle
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.IconContainer
import com.emreuyar.pattern.ui.screens.addHabitScreen.HabitFormUiState
import com.emreuyar.pattern.ui.screens.settings.components.SettingsIconSize
import com.emreuyar.pattern.ui.screens.settings.components.SettingsOptionItem
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.color
import com.emreuyar.pattern.ui.theme.rememberAccentTones
import com.emreuyar.pattern.ui.utils.descriptionRes
import com.emreuyar.pattern.ui.utils.labelRes
import java.time.DayOfWeek

internal val HabitType.icon: ImageVector
    get() = when (this) {
        HabitType.BUILD -> Icons.Default.AutoGraph
        HabitType.QUIT -> Icons.Default.RemoveCircleOutline
        HabitType.TASK -> Icons.Default.ChangeCircle
    }

/** Chooses the type of a habit, the days it is scheduled on and, depending on the type, its goal. */
@Composable
fun CategoryPickerView(
    uiState: HabitFormUiState,
    onTypeChange: (HabitType) -> Unit,
    onDayToggle: (DayOfWeek) -> Unit,
    onDurationChange: (hours: Int, minutes: Int) -> Unit,
    onTaskCountChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.cardGap, vertical = Spacing.small)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
    ) {
        HabitTypeSelector(selectedType = uiState.habitType, onTypeChange = onTypeChange)
        DaySelector(selectedDays = uiState.scheduledDays, onDayToggle = onDayToggle)
        DailyGoalSelector(
            type = uiState.habitType,
            durationHours = uiState.durationHours,
            durationMinutes = uiState.durationMinutes,
            onDurationChange = onDurationChange,
            taskCount = uiState.taskCount,
            onTaskCountChange = onTaskCountChange
        )
    }
}

@Composable
private fun HabitTypeSelector(selectedType: HabitType, onTypeChange: (HabitType) -> Unit) {
    CardGroup(modifier = Modifier.selectableGroup()) {
        HabitType.entries.forEach { type ->
            val isSelected = type == selectedType
            SettingsOptionItem(
                title = stringResource(type.labelRes),
                subtitle = stringResource(type.descriptionRes),
                selected = isSelected,
                onClick = { onTypeChange(type) },
                leading = { TypeIcon(type, isSelected) }
            )
        }
    }
}

/** Only the selected type shows its color, so that it stands out from the others. */
@Composable
private fun TypeIcon(type: HabitType, isSelected: Boolean) {
    if (isSelected) {
        val tones = rememberAccentTones(type.color)
        IconContainer(color = tones.container) { TypeSymbol(type, tint = tones.content) }
    } else {
        IconContainer { TypeSymbol(type, tint = MaterialTheme.colorScheme.onSurface) }
    }
}

@Composable
private fun TypeSymbol(type: HabitType, tint: Color) {
    Icon(
        imageVector = type.icon,
        contentDescription = null,
        modifier = Modifier.size(SettingsIconSize),
        tint = tint
    )
}

@Composable
private fun CategoryPickerPreviewContent(uiState: HabitFormUiState, darkTheme: Boolean = false) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            CategoryPickerView(
                uiState = uiState,
                onTypeChange = {},
                onDayToggle = {},
                onDurationChange = { _, _ -> },
                onTaskCountChange = {}
            )
        }
    }
}

@Preview(name = "Grow")
@Composable
private fun CategoryPickerGrowPreview() = CategoryPickerPreviewContent(HabitFormUiState())

@Preview(name = "Task, dark")
@Composable
private fun CategoryPickerTaskDarkPreview() =
    CategoryPickerPreviewContent(HabitFormUiState(habitType = HabitType.TASK), darkTheme = true)
