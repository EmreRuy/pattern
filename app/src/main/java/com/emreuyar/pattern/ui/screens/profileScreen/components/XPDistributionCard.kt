package com.emreuyar.pattern.ui.screens.profileScreen.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.model.XPDistribution
import com.emreuyar.pattern.ui.components.CardEmptyMessage
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.CardGroupText
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.color
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.theme.valueCaption
import com.emreuyar.pattern.ui.utils.numberText
import com.emreuyar.pattern.ui.utils.percentOf
import com.emreuyar.pattern.ui.utils.percentText

/** Which types of habits the XP come from, or what to do to earn some until there is any. */
@Composable
fun XPDistributionCard(
    distribution: XPDistribution,
    modifier: Modifier = Modifier
) {
    CardGroup(modifier = modifier, title = stringResource(R.string.insights_xp_distribution_title)) {
        if (distribution.totalXP == 0) {
            CardGroupItem { CardEmptyMessage(stringResource(R.string.insights_xp_distribution_empty)) }
        } else {
            Breakdown(distribution)
        }
    }
}

@Composable
private fun Breakdown(distribution: XPDistribution) {
    val buildColor = HabitType.BUILD.color
    val quitColor = HabitType.QUIT.color
    val taskColor = HabitType.TASK.color
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)

    // The segments grow one after the other, in the order of the legend.
    val buildProgress = remember { Animatable(0f) }
    val quitProgress = remember { Animatable(0f) }
    val taskProgress = remember { Animatable(0f) }

    LaunchedEffect(distribution) {
        buildProgress.snapTo(0f)
        quitProgress.snapTo(0f)
        taskProgress.snapTo(0f)

        buildProgress.animateTo(
            distribution.buildPercentage,
            tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
        quitProgress.animateTo(
            distribution.quitPercentage,
            tween(durationMillis = 500, easing = FastOutSlowInEasing)
        )
        taskProgress.animateTo(
            distribution.taskPercentage,
            tween(durationMillis = 500, easing = FastOutSlowInEasing)
        )
    }

    CardGroupItem {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .drawWithCache {
                        val strokeWidth = 14.dp.toPx()
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                        onDrawBehind {
                            drawCircle(
                                color = trackColor,
                                radius = (size.minDimension - strokeWidth) / 2,
                                center = center,
                                style = Stroke(width = strokeWidth)
                            )

                            var currentStartAngle = -90f

                            val buildSweep = 360f * buildProgress.value
                            if (buildSweep > 0) {
                                drawArc(
                                    color = buildColor,
                                    startAngle = currentStartAngle,
                                    sweepAngle = buildSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    size = arcSize,
                                    topLeft = topLeft
                                )
                            }
                            currentStartAngle += 360f * distribution.buildPercentage

                            val quitSweep = 360f * quitProgress.value
                            if (quitSweep > 0) {
                                drawArc(
                                    color = quitColor,
                                    startAngle = currentStartAngle,
                                    sweepAngle = quitSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    size = arcSize,
                                    topLeft = topLeft
                                )
                            }
                            currentStartAngle += 360f * distribution.quitPercentage

                            val taskSweep = 360f * taskProgress.value
                            if (taskSweep > 0) {
                                drawArc(
                                    color = taskColor,
                                    startAngle = currentStartAngle,
                                    sweepAngle = taskSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    size = arcSize,
                                    topLeft = topLeft
                                )
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RollingNumberTicker(
                        value = distribution.totalXP,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = stringResource(R.string.xp),
                        style = MaterialTheme.typography.valueCaption,
                        color = MaterialTheme.colorScheme.supportingText
                    )
                }
            }

            Spacer(modifier = Modifier.width(Spacing.extraLarge))

            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.large),
                modifier = Modifier.weight(1f)
            ) {
                LegendItem(color = buildColor, label = stringResource(R.string.insights_category_growth), percentage = distribution.buildPercentage)
                LegendItem(color = quitColor, label = stringResource(R.string.insights_category_quitting), percentage = distribution.quitPercentage)
                LegendItem(color = taskColor, label = stringResource(R.string.insights_category_tasks), percentage = distribution.taskPercentage)
            }
        }
    }
    CardGroupText(distributionText(distribution))
}

@Composable
private fun distributionText(distribution: XPDistribution): String {
    val (topCategory, topPercentage) = listOf(
        R.string.insights_category_growth to distribution.buildPercentage,
        R.string.insights_category_quitting to distribution.quitPercentage,
        R.string.insights_category_tasks to distribution.taskPercentage
    ).maxBy { (_, percentage) -> percentage }
    return stringResource(
        R.string.insights_xp_distribution_message,
        percentOf(topPercentage),
        stringResource(topCategory)
    )
}

@Composable
private fun RollingNumberTicker(value: Int, style: TextStyle) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            if (targetState > initialState) {
                (slideInVertically { height -> height } + fadeIn()).togetherWith(
                    slideOutVertically { height -> -height } + fadeOut())
            } else {
                (slideInVertically { height -> -height } + fadeIn()).togetherWith(
                    slideOutVertically { height -> height } + fadeOut())
            }.using(SizeTransform(clip = false))
        },
        label = "XP_Ticker"
    ) { targetValue ->
        Text(
            text = numberText(targetValue),
            style = style,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String, percentage: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(Spacing.medium))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = percentText(percentage),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
    }
}
