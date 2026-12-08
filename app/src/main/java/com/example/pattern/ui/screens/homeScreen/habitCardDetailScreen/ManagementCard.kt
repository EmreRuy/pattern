package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.ui.components.AppCard
import com.example.pattern.ui.components.CardHeader
import com.example.pattern.ui.components.IconContainer
import com.example.pattern.ui.theme.AccentTones
import com.example.pattern.ui.theme.AppTheme
import com.example.pattern.ui.theme.HabitPalette
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.habitColor
import com.example.pattern.ui.theme.itemTitle
import com.example.pattern.ui.theme.rememberAccentTones
import com.example.pattern.ui.theme.supportingText

/** Read-only overview of how the habit is configured. */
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

    AppCard(modifier = modifier) {
        CardHeader(
            icon = rememberVectorPainter(Icons.Rounded.Tune),
            title = stringResource(R.string.detail_section_management)
        )
        Spacer(Modifier.height(Spacing.extraLarge))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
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
}

@Composable
private fun ManagementRow(
    icon: ImageVector,
    label: String,
    value: String,
    tones: AccentTones
) {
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
