package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.annotation.StringRes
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.ui.components.AppCard
import com.example.pattern.ui.theme.AccentTones
import com.example.pattern.ui.theme.AppTheme
import com.example.pattern.ui.theme.HabitPalette
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.habitColor
import com.example.pattern.ui.theme.rememberAccentTones
import com.example.pattern.ui.theme.supportingText
import kotlinx.collections.immutable.ImmutableList

private const val ELITE_STREAK_THRESHOLD = 30
private val TimelineNodeSize = 36.dp
private val TimelineConnectorThickness = 1.5.dp

/** Hero card of the habit details screen: current streak, motivation and upcoming days. */
@Composable
fun StreakCard(
    currentStreak: Int,
    timeline: ImmutableList<StreakDayUi>,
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

/** Soft overlapping circles bleeding out of the top-left and bottom-right card corners. */
private fun Modifier.streakCardBackdrop(color: Color): Modifier = drawWithCache {
    val topInnerCenter = Offset(18.dp.toPx(), (-12).dp.toPx())
    val topInnerRadius = 85.dp.toPx()
    val topOuterCenter = Offset(8.dp.toPx(), (-30).dp.toPx())
    val topOuterRadius = 120.dp.toPx()
    val bottomInnerCenter = Offset(size.width + 32.dp.toPx(), size.height + 10.dp.toPx())
    val bottomInnerRadius = 127.dp.toPx()
    val bottomOuterCenter = Offset(size.width + 24.dp.toPx(), size.height - 26.dp.toPx())
    val bottomOuterRadius = 118.dp.toPx()

    fun fade(alpha: Float, startY: Float, endY: Float) = Brush.verticalGradient(
        colors = listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
        startY = startY,
        endY = endY
    )

    val topInnerBrush = fade(0.2f, 0f, topInnerCenter.y + topInnerRadius)
    val topOuterBrush = fade(0.07f, 0f, topOuterCenter.y + topOuterRadius)
    val bottomInnerBrush = fade(0.08f, bottomInnerCenter.y - bottomInnerRadius, size.height)
    val bottomOuterBrush = fade(0.07f, bottomOuterCenter.y - bottomOuterRadius, size.height)
    val outline = Stroke(width = 1.dp.toPx())
    val outlineColor = color.copy(alpha = 0.08f)

    onDrawBehind {
        drawCircle(topOuterBrush, topOuterRadius, topOuterCenter)
        drawCircle(outlineColor, topOuterRadius, topOuterCenter, style = outline)
        drawCircle(topInnerBrush, topInnerRadius, topInnerCenter)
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
        text = "$currentStreak ${pluralStringResource(R.plurals.detail_day_streak, currentStreak)}",
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun StreakTimeline(
    timeline: ImmutableList<StreakDayUi>,
    tones: AccentTones
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.content)
    ) {
        timeline.forEachIndexed { index, day ->
            if (index > 0) {
                TimelineConnector(
                    color = if (day.status == StreakDayStatus.ACHIEVED) {
                        tones.base
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            TimelineNode(day = day, tones = tones)
        }
    }
}

@Composable
private fun TimelineConnector(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(TimelineNodeSize)
            .padding(horizontal = Spacing.small),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(TimelineConnectorThickness)
                .background(color, CircleShape)
        )
    }
}

@Composable
private fun TimelineNode(day: StreakDayUi, tones: AccentTones) {
    val colors = MaterialTheme.colorScheme
    val (containerColor, iconColor) = when (day.status) {
        StreakDayStatus.ACHIEVED -> tones.base to tones.onBase
        StreakDayStatus.NEXT -> tones.container to tones.content
        StreakDayStatus.UPCOMING ->
            colors.onSurface.copy(alpha = 0.07f) to colors.onSurface.copy(alpha = 0.35f)
    }
    val description = stringResource(day.status.descriptionRes, day.day)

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
                painter = timelineIcon(day),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = iconColor
            )
        }
        Text(
            text = stringResource(R.string.detail_timeline_day, day.day),
            style = MaterialTheme.typography.labelMedium,
            color = colors.supportingText
        )
    }
}

@Composable
private fun timelineIcon(day: StreakDayUi): Painter = when {
    day.status == StreakDayStatus.NEXT -> painterResource(R.drawable.ic_streak_next)
    day.status == StreakDayStatus.ACHIEVED && !day.isMilestone ->
        rememberVectorPainter(Icons.Rounded.LocalFireDepartment)
    else -> rememberVectorPainter(Icons.Rounded.EmojiEvents)
}

@get:StringRes
private val StreakDayStatus.descriptionRes: Int
    get() = when (this) {
        StreakDayStatus.ACHIEVED -> R.string.detail_timeline_day_achieved
        StreakDayStatus.NEXT -> R.string.detail_timeline_day_next
        StreakDayStatus.UPCOMING -> R.string.detail_timeline_day_upcoming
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
private fun StreakCardActiveDarkPreview() = StreakCardPreviewContent(streak = 7, darkTheme = true)

@Preview(name = "Elite streak")
@Composable
private fun StreakCardElitePreview() = StreakCardPreviewContent(streak = 365)
