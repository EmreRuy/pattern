package com.emreuyar.pattern.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing

/**
 * A short group of items that form one rounded block, below an optional [title]. The items use the
 * shape for inner edges, see [com.emreuyar.pattern.ui.theme.groupItemShape] for lazy lists, and
 * [CardGroupItem] for most of them.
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

/**
 * An item of a [CardGroup], whose outer corners the group rounds. The [backdrop] can draw behind its
 * content, up to the edges. With [onClick], the item is a button, which [onClickLabel] describes to
 * screen readers; like the habit cards of the home page, it opens without a highlight.
 */
@Composable
fun CardGroupItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    backdrop: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(Spacing.content),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = MaterialTheme.shapes.extraSmall
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = null,
                        indication = null,
                        onClickLabel = onClickLabel,
                        role = Role.Button,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = AppTheme.extendedColors.card
    ) {
        Column(
            modifier = backdrop
                .fillMaxWidth()
                .padding(contentPadding),
            horizontalAlignment = horizontalAlignment,
            content = content
        )
    }
}

/** An item of a [CardGroup] that only holds a [text], such as a note on the items above it. */
@Composable
fun CardGroupText(text: String, modifier: Modifier = Modifier) {
    CardGroupItem(modifier = modifier) {
        CardNoteText(text)
    }
}
