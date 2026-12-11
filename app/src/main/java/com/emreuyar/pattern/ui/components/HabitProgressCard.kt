package com.emreuyar.pattern.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.StarHalf
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.experience.ExperienceUtils
import com.emreuyar.pattern.domain.model.LevelInfo
import com.emreuyar.pattern.domain.model.LevelTitle
import com.emreuyar.pattern.domain.model.NextLevel
import com.emreuyar.pattern.ui.theme.AccentTones
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.theme.Sizes
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.habitColor
import com.emreuyar.pattern.ui.theme.rememberAccentTones
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.utils.labelRes
import com.emreuyar.pattern.ui.utils.numberText

private val ProgressBarHeight = 8.dp
private const val FillDurationMillis = 900

/** Shows which level a habit has reached, and how far it is from the next one. */
@Composable
fun HabitProgressCard(
    levelInfo: LevelInfo,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        CardHeader(
            icon = rememberVectorPainter(Icons.Rounded.SignalCellularAlt),
            title = stringResource(R.string.detail_mastery_progress)
        )
        Spacer(Modifier.height(Spacing.content))
        HabitProgress(levelInfo = levelInfo, accentColor = accentColor)
    }
}

/**
 * The level of a habit, its XP and the progress to the next level, laid out in the column it is
 * placed in, such as a card or an item of a group.
 */
@Composable
fun HabitProgress(levelInfo: LevelInfo, accentColor: Color) {
    val tones = rememberAccentTones(accentColor)
    LevelSummary(levelInfo = levelInfo, tones = tones)
    Spacer(Modifier.height(Spacing.content))
    LevelProgressBar(progress = levelInfo.progress, tones = tones)
    Spacer(Modifier.height(Spacing.small))
    LevelRange(level = levelInfo.level, hasNextLevel = levelInfo.nextLevel != null)
}

@Composable
private fun LevelSummary(levelInfo: LevelInfo, tones: AccentTones) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconContainer(color = tones.container) {
            Icon(
                imageVector = levelInfo.title.icon,
                contentDescription = null,
                modifier = Modifier.size(Sizes.icon),
                tint = tones.content
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(levelInfo.title.labelRes),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = nextLevelText(levelInfo.nextLevel),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = numberText(levelInfo.currentXP),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.xp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
    }
}

@Composable
private fun nextLevelText(nextLevel: NextLevel?): String =
    if (nextLevel == null) {
        stringResource(R.string.detail_highest_level)
    } else {
        stringResource(
            R.string.detail_xp_to_next_level,
            nextLevel.remainingXP,
            stringResource(nextLevel.title.labelRes)
        )
    }

/** Fills up when the card is first shown, but not again after a rotation. */
@Composable
private fun LevelProgressBar(progress: Float, tones: AccentTones) {
    var isFilled by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { isFilled = true }
    val animatedProgress by animateFloatAsState(
        targetValue = if (isFilled) progress else 0f,
        animationSpec = tween(FillDurationMillis, easing = FastOutSlowInEasing),
        label = "levelProgress"
    )

    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
            .fillMaxWidth()
            .height(ProgressBarHeight),
        color = tones.base,
        trackColor = tones.container
    )
}

/** Names the levels at both ends of the progress bar. */
@Composable
private fun LevelRange(level: Int, hasNextLevel: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        LevelLabel(level)
        if (hasNextLevel) LevelLabel(level + 1)
    }
}

@Composable
private fun LevelLabel(level: Int) {
    Text(
        text = stringResource(R.string.detail_level_only, level),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.supportingText
    )
}

/** Becomes more precious with every few levels. */
private val LevelTitle.icon: ImageVector
    get() = when (this) {
        LevelTitle.NOVICE, LevelTitle.BEGINNER -> Icons.Rounded.StarBorder
        LevelTitle.APPRENTICE, LevelTitle.LEARNER, LevelTitle.PRACTITIONER, LevelTitle.CONSISTENT ->
            Icons.AutoMirrored.Rounded.StarHalf
        LevelTitle.SKILLED, LevelTitle.ADVANCED, LevelTitle.EXPERT -> Icons.Rounded.Star
        LevelTitle.ELITE, LevelTitle.MASTER -> Icons.Rounded.WorkspacePremium
        LevelTitle.GRANDMASTER -> Icons.Rounded.Diamond
    }

@Composable
private fun HabitProgressCardPreviewContent(totalXp: Int, darkTheme: Boolean = false) {
    AppTheme(darkTheme = darkTheme) {
        HabitProgressCard(
            levelInfo = ExperienceUtils.getLevelInfo(totalXp),
            accentColor = habitColor(HabitPalette.SAGE)
        )
    }
}

@Preview(name = "New habit")
@Composable
private fun HabitProgressCardNewPreview() = HabitProgressCardPreviewContent(totalXp = 0)

@Preview(name = "In progress, dark")
@Composable
private fun HabitProgressCardDarkPreview() =
    HabitProgressCardPreviewContent(totalXp = 1250, darkTheme = true)

@Preview(name = "Highest level")
@Composable
private fun HabitProgressCardHighestPreview() = HabitProgressCardPreviewContent(totalXp = 204_700)
