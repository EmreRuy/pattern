package com.emreuyar.pattern.ui.screens.addHabitScreen.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.ui.components.IconContainer
import com.emreuyar.pattern.ui.components.PatternIcon
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Sizes
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.color
import com.emreuyar.pattern.ui.theme.habitColor
import com.emreuyar.pattern.ui.theme.itemTitle
import com.emreuyar.pattern.ui.theme.rememberAccentTones
import com.emreuyar.pattern.ui.theme.supportingText

/** The current choice is as round as the options it was picked from. */
private val SelectionShape = CircleShape

/** An item of a [CardGroup] that opens a choice and shows the current one as its [content]. */
@Composable
fun HabitSelectionCard(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = AppTheme.extendedColors.card
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.listItemMinHeight)
                .padding(start = Spacing.content, end = Spacing.medium)
                .padding(vertical = Spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.itemTitle,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}

@Composable
fun ColorSelector(selectedColor: String, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val color = remember(selectedColor) { habitColor(selectedColor) }
    HabitSelectionCard(
        label = stringResource(R.string.add_label_color),
        modifier = modifier,
        onClick = onOpen
    ) {
        IconContainer(color = color, shape = SelectionShape)
    }
}

@Composable
fun EmojiSelector(selectedEmoji: String, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    HabitSelectionCard(
        label = stringResource(R.string.add_label_icon),
        modifier = modifier,
        onClick = onOpen
    ) {
        EmojiContainer(selectedEmoji)
    }
}

@Composable
fun MotivationCard(onOpen: () -> Unit) {
    HabitSelectionCard(
        label = stringResource(R.string.add_label_motivation),
        onClick = onOpen
    ) {
        EmojiContainer("🎯")
    }
}

@Composable
private fun EmojiContainer(emoji: String) {
    IconContainer(shape = SelectionShape) {
        PatternIcon(iconCode = emoji, size = Sizes.icon)
    }
}

@Composable
fun HabitNameCard(name: String, onNameChange: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraSmall,
        color = AppTheme.extendedColors.card
    ) {
        BasicTextField(
            value = name,
            onValueChange = onNameChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.itemTitle.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                // Part of the text field, so that tapping anywhere on the card starts typing.
                Box(
                    modifier = Modifier
                        .heightIn(min = Sizes.listItemMinHeight)
                        .padding(horizontal = Spacing.content, vertical = Spacing.medium),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (name.isEmpty()) {
                        Text(
                            text = stringResource(R.string.add_name_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.supportingText
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
fun HabitTypeSelectorCard(
    selectedType: HabitType,
    onOpen: () -> Unit
) {
    val tones = rememberAccentTones(selectedType.color)

    HabitSelectionCard(
        label = stringResource(R.string.add_label_category),
        onClick = onOpen
    ) {
        IconContainer(color = tones.container, shape = SelectionShape) {
            Icon(
                imageVector = selectedType.icon,
                contentDescription = null,
                tint = tones.content,
                modifier = Modifier.size(Sizes.icon)
            )
        }
    }
}
