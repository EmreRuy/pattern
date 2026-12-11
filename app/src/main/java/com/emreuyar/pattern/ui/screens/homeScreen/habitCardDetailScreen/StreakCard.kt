package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.AppCard
import com.emreuyar.pattern.ui.theme.AccentTones
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.habitColor
import com.emreuyar.pattern.ui.theme.rememberAccentTones
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.utils.numberText

private const val ELITE_STREAK_THRESHOLD = 30
private val TimelineNodeSize = 36.dp
private val TimelineConnectorThickness = 3.dp

/** Hero card of the habit details screen: current streak, motivation and milestones. */
@Composable
fun StreakCard(
    currentStreak: Int,
    timeline: StreakTimelineUi,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val tones = rememberAccentTones(accentColor)

    AppCard(
        modifier = modifier,
        backdrop = Modifier.streakCardBackdrop(tones.base),
        contentPadding = PaddingValues(horizontal = Spacing.content, vertical = Spacing.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (currentStreak >= ELITE_STREAK_THRESHOLD) {
            EliteTrophy(tones)
        } else {
            StreakFlame(tones = tones, cardColor = AppTheme.extendedColors.card)
        }
        Spacer(Modifier.height(Spacing.medium))
        StreakCounter(currentStreak)
        Spacer(Modifier.height(Spacing.extraSmall))
        Text(
            text = stringResource(streakMotivationRes(currentStreak)),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.supportingText,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(Spacing.huge))
        StreakTimeline(timeline = timeline, tones = tones)
    }
}

/** Soft overlapping circles bleeding out of the bottom-right card corner. */
private fun Modifier.streakCardBackdrop(color: Color): Modifier = drawWithCache {
    val bottomInnerCenter = Offset(size.width + 32.dp.toPx(), size.height + 10.dp.toPx())
    val bottomInnerRadius = 127.dp.toPx()
    val bottomOuterCenter = Offset(size.width + 24.dp.toPx(), size.height - 26.dp.toPx())
    val bottomOuterRadius = 118.dp.toPx()

    fun fade(alpha: Float, startY: Float, endY: Float) = Brush.verticalGradient(
        colors = listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
        startY = startY,
        endY = endY
    )

    val bottomInnerBrush = fade(0.08f, bottomInnerCenter.y - bottomInnerRadius, size.height)
    val bottomOuterBrush = fade(0.07f, bottomOuterCenter.y - bottomOuterRadius, size.height)

    onDrawBehind {
        drawCircle(bottomOuterBrush, bottomOuterRadius, bottomOuterCenter)
        drawCircle(bottomInnerBrush, bottomInnerRadius, bottomInnerCenter)
    }
}

@Composable
private fun EliteTrophy(tones: AccentTones) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .background(tones.container, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = tones.deep
        )
    }
}

@Composable
private fun StreakCounter(currentStreak: Int) {
    Text(
        text = "${numberText(currentStreak)} ${pluralStringResource(R.plurals.detail_day_streak, currentStreak)}",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
    )
}

/** The way from one milestone to the next, which fills up as the streak grows. */
@Composable
private fun StreakTimeline(timeline: StreakTimelineUi, tones: AccentTones) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.large)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.content)
        ) {
            timeline.milestones.forEachIndexed { index, milestone ->
                if (index > 0) {
                    TimelineConnector(
                        progress = when (milestone.status) {
                            MilestoneStatus.ACHIEVED -> 1f
                            MilestoneStatus.NEXT -> timeline.progressToNext
                            MilestoneStatus.UPCOMING -> 0f
                        },
                        color = tones.deep,
                        modifier = Modifier.weight(1f)
                    )
                }
                TimelineNode(milestone = milestone, tones = tones)
            }
        }
        Text(
            text = pluralStringResource(
                R.plurals.detail_timeline_days_to_next,
                timeline.daysToNext,
                timeline.daysToNext
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.supportingText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TimelineConnector(progress: Float, color: Color, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "milestoneProgress")

    Box(
        modifier = modifier
            .height(TimelineNodeSize)
            .padding(horizontal = Spacing.small),
        contentAlignment = Alignment.CenterStart
    ) {
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(TimelineConnectorThickness)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape)
        )
        Spacer(
            Modifier
                .fillMaxWidth(animatedProgress)
                .height(TimelineConnectorThickness)
                .background(color, CircleShape)
        )
    }
}

@Composable
private fun TimelineNode(milestone: StreakMilestoneUi, tones: AccentTones) {
    val colors = MaterialTheme.colorScheme
    val (containerColor, iconColor) = when (milestone.status) {
        MilestoneStatus.ACHIEVED -> tones.base to tones.onBase
        MilestoneStatus.NEXT -> tones.container to tones.content
        MilestoneStatus.UPCOMING ->
            colors.onSurface.copy(alpha = 0.07f) to colors.onSurface.copy(alpha = 0.35f)
    }
    val description = stringResource(milestone.status.descriptionRes, milestone.day)

    Column(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Box(
            modifier = Modifier
                .size(TimelineNodeSize)
                .background(containerColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (milestone.status == MilestoneStatus.ACHIEVED) {
                    Icons.Rounded.Check
                } else {
                    Icons.Rounded.EmojiEvents
                },
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = iconColor
            )
        }
        Text(
            text = stringResource(R.string.detail_timeline_day, milestone.day),
            style = MaterialTheme.typography.labelMedium,
            color = if (milestone.status == MilestoneStatus.NEXT) colors.onSurface else colors.supportingText
        )
    }
}

@get:StringRes
private val MilestoneStatus.descriptionRes: Int
    get() = when (this) {
        MilestoneStatus.ACHIEVED -> R.string.detail_timeline_day_achieved
        MilestoneStatus.NEXT -> R.string.detail_timeline_day_next
        MilestoneStatus.UPCOMING -> R.string.detail_timeline_day_upcoming
    }

@StringRes
private fun streakMotivationRes(streak: Int): Int = when {
    streak <= 0 -> R.string.streak_motivation_0
    streak == 1 -> R.string.streak_motivation_1
    streak <= 3 -> R.string.streak_motivation_2_3
    streak <= 6 -> R.string.streak_motivation_4_6
    streak <= 13 -> R.string.streak_motivation_7_13
    streak <= 20 -> R.string.streak_motivation_14_20
    streak <= 29 -> R.string.streak_motivation_21_29
    streak <= 49 -> R.string.streak_motivation_30_49
    streak <= 99 -> R.string.streak_motivation_50_99
    else -> R.string.streak_motivation_100_plus
}

@Composable
private fun StreakCardPreviewContent(streak: Int, darkTheme: Boolean = false) {
    AppTheme(darkTheme = darkTheme) {
        StreakCard(
            currentStreak = streak,
            timeline = buildStreakTimeline(streak),
            accentColor = habitColor(HabitPalette.SAGE)
        )
    }
}

@Preview(name = "New habit")
@Composable
private fun StreakCardNewPreview() = StreakCardPreviewContent(streak = 0)

@Preview(name = "Active streak, dark")
@Composable
private fun StreakCardActiveDarkPreview() = StreakCardPreviewContent(streak = 5, darkTheme = true)

@Preview(name = "Elite streak")
@Composable
private fun StreakCardElitePreview() = StreakCardPreviewContent(streak = 365)
