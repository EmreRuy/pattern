package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.CardEmptyMessage
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.utils.numberText
import com.emreuyar.pattern.ui.utils.percentText

private val LegendDotSize = 8.dp

/**
 * The share of scheduled habits completed in the last 30 days, led by one large figure, as in the
 * summaries of health apps. The trend tells whether it is improving, and the meter how far it is
 * into its level. Like the home page, the card is in ink: only the meter, a rising trend and the
 * mark of the days done are in the app's accent, and a decline is reported in gray, not judged.
 * Its last item gives the rate of the last full week, and opens the weekly reports.
 */
@Composable
fun SuccessScoreCard(
    uiState: SuccessScoreUiState,
    lastWeek: WeekSummaryUiState,
    onWeeklyReportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CardGroup(modifier = modifier) {
        // Without a scheduled day, a score of 0% would judge habits that could not be done yet.
        if (uiState.isEmpty) {
            CardGroupItem { CardEmptyMessage(stringResource(R.string.insights_success_empty)) }
        } else {
            CardGroupItem {
                Score(rate = uiState.rate, level = uiState.level, trendPoints = uiState.trendPoints)
                Spacer(Modifier.height(Spacing.large))
                SuccessLevelMeter(rate = uiState.rate)
            }
            Figures(completedCount = uiState.completedCount, missedCount = uiState.missedCount)
        }
        WeeklyReportLink(lastWeek = lastWeek, onClick = onWeeklyReportClick)
    }
}

/**
 * The same rate for the last full week, which opens the report of each week. Before the first
 * full week, it tells when the report arrives instead.
 */
@Composable
private fun WeeklyReportLink(lastWeek: WeekSummaryUiState, onClick: () -> Unit) {
    InsightLink(
        onClick = onClick,
        label = stringResource(R.string.insights_week_title),
        supporting = if (lastWeek.isEmpty) stringResource(R.string.insights_week_link_empty) else null,
        value = if (lastWeek.isEmpty) null else percentText(lastWeek.rate)
    )
}

@Composable
private fun Score(rate: Float, level: SuccessLevel?, trendPoints: Int?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = percentText(rate),
                // As large as the title of the home page, so that both pages speak at the same volume.
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (level != null) {
                Spacer(Modifier.width(Spacing.medium))
                LevelBadge(level)
            }
            Spacer(Modifier.weight(1f))
            if (trendPoints != null) {
                InsightTrend(change = trendPoints, text = stringResource(R.string.insights_trend_points, trendPoints))
            }
        }
        Text(
            text = stringResource(R.string.insights_success_caption),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.supportingText
        )
    }
}

/** The level in ink, as the app's accent is kept for the meter and the trend. */
@Composable
private fun LevelBadge(level: SuccessLevel) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = CircleShape, color = colors.secondaryContainer) {
        Text(
            text = stringResource(level.title),
            modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.extraSmall),
            style = MaterialTheme.typography.labelMedium.emphasized(),
            color = colors.onSecondaryContainer
        )
    }
}

/** The days the score is made of. Missed days are reported in ink like the rest, not judged. */
@Composable
private fun Figures(completedCount: Int, missedCount: Int) {
    InsightRow {
        Figure(
            value = completedCount,
            label = stringResource(R.string.insights_done),
            dotColor = AppTheme.extendedColors.accent.deep,
            modifier = Modifier.weight(1f)
        )
        Figure(
            value = missedCount,
            label = stringResource(R.string.insights_missed),
            dotColor = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

/** A count with its label, its number set like those of the streaks. */
@Composable
private fun Figure(value: Int, label: String, dotColor: Color, modifier: Modifier = Modifier) {
    CardGroupItem(modifier = modifier.fillMaxHeight().semantics(mergeDescendants = true) {}) {
        Text(
            text = numberText(value),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(Spacing.extraSmall))
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(LegendDotSize)
                    .background(dotColor, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
    }
}

private val PreviewWeek = WeekSummaryUiState(rate = 0.72f, completed = 27, scheduled = 37)

private val PreviewState = SuccessScoreUiState(
    rate = 0.68f,
    level = SuccessLevel.of(0.68f),
    trendPoints = 6,
    completedCount = 124,
    missedCount = 58
)

@Preview(name = "Success score")
@Composable
private fun SuccessScoreCardPreview() = AppTheme(darkTheme = false) {
    SuccessScoreCard(PreviewState, lastWeek = PreviewWeek, onWeeklyReportClick = {})
}

@Preview(name = "Success score, dark")
@Composable
private fun SuccessScoreCardDarkPreview() = AppTheme(darkTheme = true) {
    SuccessScoreCard(PreviewState.copy(trendPoints = -4), lastWeek = PreviewWeek, onWeeklyReportClick = {})
}

@Preview(name = "Success score, empty")
@Composable
private fun SuccessScoreCardEmptyPreview() = AppTheme(darkTheme = false) {
    SuccessScoreCard(SuccessScoreUiState(), lastWeek = WeekSummaryUiState(), onWeeklyReportClick = {})
}
