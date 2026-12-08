package com.example.pattern.ui.screens.addHabitScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.pattern.R
import com.example.pattern.ui.components.CardGroup
import com.example.pattern.ui.theme.AppTheme
import com.example.pattern.ui.theme.Sizes
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.emphasized
import com.example.pattern.ui.theme.itemTitle

/** Shows how long or how often to do a habit each day, and opens a picker to change it. */
@Composable
fun DailyGoalCard(title: String, icon: ImageVector, value: String, onClick: () -> Unit) {
    CardGroup(title = title) {
        Surface(
            onClick = onClick,
            shape = MaterialTheme.shapes.extraSmall,
            color = AppTheme.extendedColors.card
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Sizes.listItemMinHeight)
                    .padding(horizontal = Spacing.content, vertical = Spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(Spacing.large),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(Sizes.icon)
                )
                Text(
                    text = stringResource(R.string.add_daily_goal),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.itemTitle,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.emphasized(),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
