package com.example.pattern.ui.screens.profileScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.domain.model.StreakStat
import com.example.pattern.ui.components.AppCard
import com.example.pattern.ui.components.CardHeader
import com.example.pattern.ui.components.CardNote
import com.example.pattern.ui.components.CardNoteText
import com.example.pattern.ui.components.HabitIcon
import com.example.pattern.ui.components.PatternIcon
import com.example.pattern.ui.screens.profileScreen.StreakInsightUi
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.habitColor
import com.example.pattern.ui.theme.itemTitle
import com.example.pattern.ui.theme.rememberAccentTones
import com.example.pattern.ui.theme.supportingText

/** The longest streaks, with a note on what the best one means. */
@Composable
fun StreakPerformanceCard(
    bestStreaks: List<StreakStat>,
    modifier: Modifier = Modifier,
    insight: StreakInsightUi? = null
) {
    AppCard(modifier = modifier) {
        CardHeader(
            icon = rememberVectorPainter(Icons.Rounded.LocalFireDepartment),
            title = stringResource(R.string.insights_streak_title)
        )
        Spacer(Modifier.height(Spacing.extraLarge))

        if (bestStreaks.isEmpty()) {
            EmptyStreakPlaceholder()
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.large)) {
                bestStreaks.forEach { StreakItem(it) }
            }
        }

        if (insight != null) {
            Spacer(Modifier.height(Spacing.extraLarge))
            StreakNote(insight = insight, habitName = bestStreaks.firstOrNull()?.name.orEmpty())
        }
    }
}

@Composable
private fun StreakItem(streak: StreakStat) {
    val color = remember(streak.colorHex) { habitColor(streak.colorHex) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HabitIcon(iconCode = streak.iconCode, accentColor = color)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = streak.name,
                style = MaterialTheme.typography.itemTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.insights_streak_best),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = streak.streakCount.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = rememberAccentTones(color).content
            )
            Text(
                text = pluralStringResource(R.plurals.insights_streak_days, streak.streakCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
    }
}

@Composable
private fun StreakNote(insight: StreakInsightUi, habitName: String) {
    CardNote {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PatternIcon(iconCode = insight.emoji, size = 20.dp)
            Text(
                text = stringResource(insight.title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(Spacing.small))
        CardNoteText(stringResource(insight.message, habitName))
        Spacer(Modifier.height(Spacing.small))
        CardNoteText(stringResource(insight.action))
    }
}

@Composable
private fun EmptyStreakPlaceholder() {
    Text(
        text = stringResource(R.string.insights_streak_empty),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.huge),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.supportingText,
        textAlign = TextAlign.Center
    )
}
