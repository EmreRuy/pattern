package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.theme.tabularNumbers

private val TrendIconSize = 16.dp

/**
 * How a figure changed since the [period] before, described by [text]. Only a rise is in the app's
 * accent: a decline is reported in gray, not judged.
 */
@Composable
internal fun InsightTrend(
    change: Int,
    text: String,
    modifier: Modifier = Modifier,
    period: String = stringResource(R.string.insights_trend_period)
) {
    val colors = MaterialTheme.colorScheme
    val (icon, color) = when {
        change > 0 -> Icons.AutoMirrored.Rounded.TrendingUp to AppTheme.extendedColors.accent.content
        change < 0 -> Icons.AutoMirrored.Rounded.TrendingDown to colors.onSurfaceVariant
        else -> Icons.AutoMirrored.Rounded.TrendingFlat to colors.onSurfaceVariant
    }

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.End
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(TrendIconSize), tint = color)
            Text(
                text = if (change == 0) stringResource(R.string.insights_trend_none) else text,
                style = MaterialTheme.typography.labelLarge.emphasized().tabularNumbers(),
                color = color
            )
        }
        Text(
            text = period,
            style = MaterialTheme.typography.bodySmall,
            color = colors.supportingText
        )
    }
}
