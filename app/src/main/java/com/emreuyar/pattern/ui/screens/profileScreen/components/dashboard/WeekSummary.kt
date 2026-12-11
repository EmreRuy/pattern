package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.utils.durationText
import com.emreuyar.pattern.ui.utils.percentText

/**
 * Items of a group that sum up a week: its rate set like the success score, with its change since
 * the week before and the [caption] below it, then the time and XP earned side by side.
 */
@Composable
internal fun WeekSummary(uiState: WeekSummaryUiState, caption: String) {
    CardGroupItem {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = percentText(uiState.rate),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (uiState.trendPoints != null) {
                InsightTrend(
                    change = uiState.trendPoints,
                    text = stringResource(R.string.insights_trend_points, uiState.trendPoints),
                    period = stringResource(R.string.insights_week_trend_period)
                )
            }
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.supportingText
        )
    }
    InsightRow {
        InsightFigure(
            label = stringResource(R.string.insights_week_time),
            value = durationText(uiState.minutes),
            modifier = Modifier.weight(1f)
        )
        InsightFigure(
            label = stringResource(R.string.insights_week_xp),
            value = stringResource(R.string.insights_week_xp_value, uiState.xp),
            modifier = Modifier.weight(1f)
        )
    }
}
