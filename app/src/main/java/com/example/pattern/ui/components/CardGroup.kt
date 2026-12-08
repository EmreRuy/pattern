package com.example.pattern.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.example.pattern.ui.theme.Spacing

/**
 * A short group of items that form one rounded block, below an optional [title]. The items use the
 * shape for inner edges, see [com.example.pattern.ui.theme.groupItemShape] for lazy lists.
 */
@Composable
fun CardGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        if (title != null) SectionHeader(title)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.groupGap),
            content = content
        )
    }
}
