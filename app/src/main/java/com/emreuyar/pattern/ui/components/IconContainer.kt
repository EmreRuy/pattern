package com.emreuyar.pattern.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.emreuyar.pattern.ui.theme.Sizes
import com.emreuyar.pattern.ui.theme.rememberAccentTones

/**
 * Neutral unless a [color] has a meaning. Its [shape] runs parallel to the rounded corners of a card.
 * Circles are left to progress and selection.
 */
@Composable
fun IconContainer(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .size(Sizes.iconContainer)
            .background(color, shape),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** A habit's icon on a soft shade of its [accentColor]. */
@Composable
fun HabitIcon(iconCode: String, accentColor: Color, modifier: Modifier = Modifier) {
    val tones = rememberAccentTones(accentColor)
    IconContainer(color = tones.container, modifier = modifier) {
        PatternIcon(iconCode = iconCode, size = Sizes.icon, color = tones.content)
    }
}
