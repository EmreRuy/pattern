package com.example.pattern.ui.screens.profileScreen.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.domain.model.ActiveDaysAnalysis
import com.example.pattern.domain.model.DayCompletionRate
import com.example.pattern.ui.components.AppCard
import com.example.pattern.ui.components.CardHeader
import com.example.pattern.ui.components.CardNote
import com.example.pattern.ui.components.CardNoteText
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.emphasized
import com.example.pattern.ui.theme.supportingText
import com.example.pattern.ui.utils.currentLocale
import com.example.pattern.ui.utils.resourceLocale
import java.time.DayOfWeek
import java.time.format.TextStyle

/** How reliably habits are completed on each day of the week, with a note on the weakest day. */
@Composable
fun ActiveDaysAnalysisCard(
    analysis: ActiveDaysAnalysis,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        CardHeader(
            icon = rememberVectorPainter(Icons.Rounded.BarChart),
            title = stringResource(R.string.insights_active_days_title)
        )
        Spacer(Modifier.height(Spacing.extraLarge))
        ActiveDaysBarChart(dailyRates = analysis.dailyRates, worstDay = analysis.worstDay)

        if (analysis.worstDay != null && analysis.worstDayGapPercent != null) {
            val dayName = DayOfWeek.of(analysis.worstDay)
                .getDisplayName(TextStyle.FULL, resourceLocale())
            Spacer(Modifier.height(Spacing.extraLarge))
            CardNote {
                CardNoteText(
                    stringResource(
                        R.string.insights_active_days_message,
                        analysis.worstDayGapPercent,
                        dayName
                    )
                )
            }
        }
    }
}

@Composable
private fun ActiveDaysBarChart(
    dailyRates: List<DayCompletionRate>,
    worstDay: Int?
) {
    val locale = currentLocale()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        dailyRates.forEach { data ->
            val isWorst = data.dayOfWeek == worstDay

            BarItem(
                label = DayOfWeek.of(data.dayOfWeek).getDisplayName(TextStyle.NARROW, locale),
                rate = data.rate,
                isWorst = isWorst,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BarItem(
    label: String,
    rate: Float,
    isWorst: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = rate,
        animationSpec = tween(durationMillis = 1000),
        label = "BarHeight"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Background track
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            )

            // Progress Bar
            val barColor = if (isWorst && rate < 0.6f)
                MaterialTheme.colorScheme.error
            else
                MaterialTheme.colorScheme.primary

            val barBrush = remember(barColor) {
                Brush.verticalGradient(
                    colors = listOf(
                        barColor.copy(alpha = 0.7f),
                        barColor
                    )
                )
            }

            Box(
                modifier = Modifier
                    .width(10.dp)
                    .fillMaxHeight(animatedProgress.coerceIn(0.05f, 1f))
                    .clip(CircleShape)
                    .background(barBrush)
            )
        }

        Spacer(modifier = Modifier.height(Spacing.medium))

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.emphasized(isWorst),
            color = if (isWorst && rate < 0.6f)
                MaterialTheme.colorScheme.error
            else if (isWorst)
                MaterialTheme.colorScheme.onSurface
            else
                MaterialTheme.colorScheme.supportingText
        )
    }
}
