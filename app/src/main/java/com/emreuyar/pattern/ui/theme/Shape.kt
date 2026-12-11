package com.emreuyar.pattern.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Corners follow from where an element is: the outside of a card is the roundest, blocks inside it
 * run parallel to that, and edges that face a neighbor are the least round. Buttons are pills.
 */
internal val AppShapes = Shapes(
    // Edges between the items of a group
    extraSmall = RoundedCornerShape(8.dp),
    // Tags
    small = RoundedCornerShape(8.dp),
    // Blocks and icon containers inside a card, chips
    medium = RoundedCornerShape(16.dp),
    // Cards, groups, dialogs and sheets
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Shape of the item at [index] in a list of [count] items that together form one rounded block. */
@Composable
fun groupItemShape(index: Int, count: Int): Shape {
    val inner = MaterialTheme.shapes.extraSmall
    val outer = MaterialTheme.shapes.extraLarge
    val top = if (index == 0) outer else inner
    val bottom = if (index == count - 1) outer else inner
    return inner.copy(
        topStart = top.topStart,
        topEnd = top.topEnd,
        bottomEnd = bottom.bottomEnd,
        bottomStart = bottom.bottomStart
    )
}
