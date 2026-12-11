package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.usecase.HabitStatusModel
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Sizes
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.groupItemShape
import com.emreuyar.pattern.ui.theme.habitColor
import com.emreuyar.pattern.ui.theme.itemTitle
import com.emreuyar.pattern.ui.theme.rememberAccentTones
import com.emreuyar.pattern.ui.theme.subdued
import com.emreuyar.pattern.ui.theme.supportingText

private val ListPadding = PaddingValues(horizontal = Spacing.cardGap, vertical = Spacing.small)
private val AccentBarWidth = 4.dp

@Composable
fun HabitListBody(
    uiState: HabitListUiState,
    onHabitClick: (Int) -> Unit,
    contentPadding: PaddingValues
) {
    when {
        uiState.isLoading -> Unit
        uiState.hasError -> EmptyStateMessage(contentPadding, stringResource(R.string.error_generic))
        uiState.summary.total == 0 -> EmptyHabitMessage(Modifier.padding(contentPadding))
        uiState.habits.isEmpty() ->
            EmptyStateMessage(contentPadding, stringResource(R.string.habit_list_no_results))

        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = contentPadding + ListPadding,
            verticalArrangement = Arrangement.spacedBy(Spacing.groupGap)
        ) {
            itemsIndexed(uiState.habits, key = { _, model -> model.habit.id }) { index, model ->
                HabitListItem(
                    model = model,
                    shape = groupItemShape(index, uiState.habits.size),
                    onClick = { onHabitClick(model.habit.id) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun HabitListItem(
    model: HabitStatusModel,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val habit = model.habit
    val tones = rememberAccentTones(habitColor(habit.accentColorHex))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppTheme.extendedColors.card)
            .clickable(onClick = onClick)
            .accentBar(tones.base)
            .heightIn(min = Sizes.listItemMinHeight)
            .padding(horizontal = Spacing.large, vertical = Spacing.medium)
            .padding(start = AccentBarWidth + Spacing.large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = habit.name.trim(),
                style = MaterialTheme.typography.itemTitle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = habitDescription(habit),
                style = MaterialTheme.typography.labelSmall.subdued(),
                color = MaterialTheme.colorScheme.supportingText
            )
        }
        ExperienceValue(model, earnedColor = tones.content)
    }
}

/** Shows the XP earned today, or muted the XP that completing the habit is worth. */
@Composable
private fun ExperienceValue(model: HabitStatusModel, earnedColor: Color) {
    val outline = MaterialTheme.colorScheme.outline

    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = if (model.isCompleted) "+${model.currentXP}" else "${model.maxXP}",
            style = MaterialTheme.typography.titleSmall.emphasized(),
            color = if (model.isCompleted) earnedColor else outline.copy(alpha = 0.4f)
        )
        Text(
            text = stringResource(R.string.xp),
            style = MaterialTheme.typography.labelSmall.emphasized(),
            color = outline
        )
    }
}

@Composable
private fun habitDescription(habit: Habit): String = when (habit.type) {
    HabitType.BUILD -> stringResource(R.string.habit_list_session, habit.durationInMinutes ?: 0)
    HabitType.TASK -> stringResource(R.string.habit_label_daily_task)
    HabitType.QUIT -> stringResource(R.string.habit_goal_drop_habit)
}

/** Draws a vertical bar in the habit's [color] at the start of its card. */
private fun Modifier.accentBar(color: Color): Modifier = drawBehind {
    val barSize = Size(width = AccentBarWidth.toPx(), height = 36.dp.toPx())
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(color, color.copy(alpha = 0.5f))),
        topLeft = Offset(x = Spacing.large.toPx(), y = center.y - barSize.height / 2),
        size = barSize,
        cornerRadius = CornerRadius(barSize.width / 2)
    )
}
