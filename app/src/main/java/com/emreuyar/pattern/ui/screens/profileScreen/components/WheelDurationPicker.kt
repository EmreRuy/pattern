package com.emreuyar.pattern.ui.screens.profileScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.tabularNumbers

@Composable
fun WheelDurationPicker(
    durationHours: Int,
    durationMinutes: Int,
    onDurationChange: (Int, Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.large)
    ) {
        Row(
            modifier = Modifier
                .background(
                    color = AppTheme.extendedColors.card,
                    shape = MaterialTheme.shapes.medium
                )
                .padding(horizontal = Spacing.extraLarge, vertical = Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = durationHours.toString().padStart(2, '0'),
                style = MaterialTheme.typography.headlineSmall.tabularNumbers(),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.width(Spacing.extraSmall))
            Text(
                text = stringResource(R.string.duration_unit_hours),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.width(Spacing.medium))
            Text(
                text = durationMinutes.toString().padStart(2, '0'),
                style = MaterialTheme.typography.headlineSmall.tabularNumbers(),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.width(Spacing.extraSmall))
            Text(
                text = stringResource(R.string.duration_unit_minutes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val hourItems = remember { (0..23).map { it.toString().padStart(2, '0') } }
            val minuteItems = remember { (0..59).map { it.toString().padStart(2, '0') } }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                WheelPicker(
                    items = hourItems,
                    selectedIndex = durationHours,
                    onSelectedIndexChange = { onDurationChange(it, durationMinutes) }
                )
            }
            Spacer(modifier = Modifier.width(Spacing.extraLarge))
            HorizontalDivider(
                modifier = Modifier
                    .height(80.dp)
                    .width(1.dp),
                thickness = DividerDefaults.Thickness,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(modifier = Modifier.width(Spacing.extraLarge))
            // Minutes Picker
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                WheelPicker(
                    items = minuteItems,
                    selectedIndex = durationMinutes,
                    onSelectedIndexChange = { onDurationChange(durationHours, it) }
                )
            }
        }
    }
}
