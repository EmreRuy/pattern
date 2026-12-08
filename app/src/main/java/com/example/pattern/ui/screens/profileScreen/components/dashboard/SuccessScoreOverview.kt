package com.example.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.ui.components.CardHeader
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.emphasized
import com.example.pattern.ui.theme.supportingText
import com.example.pattern.ui.theme.valueCaption
import com.example.pattern.ui.utils.formatXp
import com.example.pattern.ui.utils.percentText
import com.example.pattern.ui.utils.resourceLocale

@Composable
fun SuccessScoreOverview(
    percentage: Float,
    statusText: String,
    doneCount: Int,
    missedCount: Int,
    xpPoints: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CardHeader(
            icon = rememberVectorPainter(Icons.Rounded.Speed),
            title = stringResource(R.string.insights_success_score)
        )
        Spacer(modifier = Modifier.height(Spacing.large))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            SuccessInstrumentGauge(
                percentage = percentage,
                primaryColor = MaterialTheme.colorScheme.primary
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = Spacing.medium)
            ) {
                Text(
                    text = percentText(percentage),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.supportingText
                )
            }
        }

        Spacer(modifier = Modifier.height(Spacing.large))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatItem(
                label = stringResource(R.string.insights_done),
                value = doneCount.toString(),
                color = MaterialTheme.colorScheme.primary
            )
            VerticalDivider()
            StatItem(
                label = stringResource(R.string.insights_missed),
                value = missedCount.toString(),
                color = MaterialTheme.colorScheme.error
            )
            VerticalDivider()
            StatItem(
                label = stringResource(R.string.insights_total_xp),
                value = formatXp(xpPoints),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun VerticalDivider() {
    Box(
        modifier = Modifier
            .size(1.dp, 20.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    )
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.emphasized(),
            color = color
        )
        Text(
            text = label.uppercase(resourceLocale()),
            style = MaterialTheme.typography.valueCaption,
            color = MaterialTheme.colorScheme.supportingText
        )
    }
}
