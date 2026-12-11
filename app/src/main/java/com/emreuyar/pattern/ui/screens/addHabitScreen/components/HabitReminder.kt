package com.emreuyar.pattern.ui.screens.addHabitScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.AppSwitch
import com.emreuyar.pattern.ui.theme.Spacing

@Composable
fun HabitReminderCard(
    reminderTime: String,
    isEnabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onOpenTimePicker: () -> Unit
) {
    HabitSelectionCard(
        label = stringResource(R.string.add_label_reminder),
        onClick = onOpenTimePicker
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            if (isEnabled) {
                Text(
                    text = reminderTime,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AppSwitch(checked = isEnabled, onCheckedChange = onEnabledChange)
        }
    }
}
