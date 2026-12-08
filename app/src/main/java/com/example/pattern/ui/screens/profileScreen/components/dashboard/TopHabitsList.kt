package com.example.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.pattern.domain.model.HabitStat
import com.example.pattern.ui.components.CardHeader
import com.example.pattern.ui.components.HabitIcon
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.emphasized
import com.example.pattern.ui.theme.habitColor
import com.example.pattern.ui.theme.itemTitle
import com.example.pattern.ui.theme.supportingText
import com.example.pattern.ui.theme.tabularNumbers

/** The first three of the [habits], with how often each was completed or missed. */
@Composable
fun TopHabitsList(
    title: String,
    icon: ImageVector,
    color: Color,
    habits: List<HabitStat>,
    emptyMessage: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        CardHeader(icon = rememberVectorPainter(icon), title = title, iconTint = color)

        if (habits.isEmpty()) {
            Text(
                text = emptyMessage,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.huge * 2),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.supportingText,
                textAlign = TextAlign.Center
            )
        } else {
            Spacer(Modifier.height(Spacing.extraLarge))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
                habits.take(3).forEachIndexed { index, habit ->
                    RankedHabit(rank = index + 1, habit = habit, rankColor = color.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun RankedHabit(rank: Int, habit: HabitStat, rankColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#$rank",
            style = MaterialTheme.typography.labelMedium.emphasized().tabularNumbers(),
            color = rankColor
        )
        HabitIcon(
            iconCode = habit.iconCode,
            accentColor = remember(habit.colorHex) { habitColor(habit.colorHex) }
        )
        Text(
            text = habit.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.itemTitle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = habit.count.toString(),
            style = MaterialTheme.typography.titleSmall.emphasized(),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
