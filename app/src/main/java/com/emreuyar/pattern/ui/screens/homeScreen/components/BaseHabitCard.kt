package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import com.emreuyar.pattern.ui.components.HabitIcon
import com.emreuyar.pattern.ui.model.HabitCardModel
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.habitColor
import com.emreuyar.pattern.ui.theme.itemTitle
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.theme.tabularNumbers

internal const val DisabledAlpha = 0.4f
private const val CompletedContentAlpha = 0.5f

/** Shared frame of all habit cards. The [shape] and the spacing around it are up to the list. */
@Composable
fun BaseHabitCard(
    habit: HabitCardModel,
    shape: Shape,
    subtitle: AnnotatedString?,
    onCardClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    action: @Composable () -> Unit
) {
    val contentModifier = Modifier.alpha(if (enabled) 1f else DisabledAlpha)
    // Completed habits step back so that the remaining ones stand out, except for the streak they keep alive.
    val completedAlpha by animateFloatAsState(
        targetValue = if (habit.isCompleted) CompletedContentAlpha else 1f,
        label = "completedContent"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                enabled = enabled
            ) { onCardClick(habit.id) },
        shape = shape,
        color = AppTheme.extendedColors.card
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.large),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HabitIconWithStreak(
                habit = habit,
                iconAlpha = { completedAlpha },
                modifier = contentModifier
            )
            HabitText(
                name = habit.name,
                subtitle = subtitle,
                modifier = contentModifier
                    .weight(1f)
                    .graphicsLayer { alpha = completedAlpha }
            )
            action()
        }
    }
}

/** The icon of the habit drawn at [iconAlpha], which is read only while drawing, and its streak badge. */
@Composable
private fun HabitIconWithStreak(
    habit: HabitCardModel,
    iconAlpha: () -> Float,
    modifier: Modifier = Modifier
) {
    val accentColor = remember(habit.accentColorHex) { habitColor(habit.accentColorHex) }

    Box(modifier = modifier) {
        HabitIcon(
            iconCode = habit.iconEmoji.orEmpty(),
            accentColor = accentColor,
            modifier = Modifier.graphicsLayer { alpha = iconAlpha() }
        )
        if (habit.currentStreak > 0) {
            StreakBadge(
                isActive = habit.isCompleted,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}

@Composable
private fun HabitText(
    name: String,
    subtitle: AnnotatedString?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = modifier) {
        Text(
            text = name.trim(),
            style = MaterialTheme.typography.itemTitle,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                // Keeps a running timer from shifting the text.
                style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                color = colors.supportingText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
