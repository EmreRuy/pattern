package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.IconContainer
import com.emreuyar.pattern.ui.theme.AccentTones
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.habitColor
import com.emreuyar.pattern.ui.theme.itemTitle
import com.emreuyar.pattern.ui.theme.rememberAccentTones
import com.emreuyar.pattern.ui.theme.supportingText

/** Read-only overview of how the habit is configured, each setting an item of the group. */
@Composable
fun ManagementCard(
    goal: String,
    frequency: String,
    reminderTime: String?,
    createdOn: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val tones = rememberAccentTones(accentColor)

    CardGroup(modifier = modifier, title = stringResource(R.string.detail_section_management)) {
        ManagementRow(
            icon = Icons.Rounded.StarOutline,
            label = stringResource(R.string.detail_label_goal),
            value = goal,
            tones = tones
        )
        ManagementRow(
            icon = Icons.Rounded.Repeat,
            label = stringResource(R.string.detail_label_frequency),
            value = frequency,
            tones = tones
        )
        ManagementRow(
            icon = Icons.Rounded.Notifications,
            label = stringResource(R.string.detail_label_reminder),
            value = reminderTime ?: stringResource(R.string.detail_no_reminder),
            tones = tones
        )
        ManagementRow(
            icon = Icons.Rounded.CalendarToday,
            label = stringResource(R.string.detail_label_created),
            value = createdOn,
            tones = tones
        )
    }
}

@Composable
private fun ManagementRow(
    icon: ImageVector,
    label: String,
    value: String,
    tones: AccentTones
) {
    CardGroupItem(contentPadding = PaddingValues(Spacing.medium)) {
        ManagementRowContent(icon = icon, label = label, value = value, tones = tones)
    }
}

@Composable
private fun ManagementRowContent(icon: ImageVector, label: String, value: String, tones: AccentTones) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.large)
    ) {
        IconContainer(color = tones.container) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = tones.content
            )
        }
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.supportingText
            )
            Text(
                text = value,
                style = MaterialTheme.typography.itemTitle,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ManagementCardPreviewContent(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        ManagementCard(
            goal = "30 m",
            frequency = "Weekdays",
            reminderTime = null,
            createdOn = "Aug 31, 2026",
            accentColor = habitColor(HabitPalette.SAGE)
        )
    }
}

@Preview(name = "Light")
@Composable
private fun ManagementCardPreview() = ManagementCardPreviewContent(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun ManagementCardDarkPreview() = ManagementCardPreviewContent(darkTheme = true)
