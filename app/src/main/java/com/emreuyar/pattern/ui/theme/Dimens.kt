package com.emreuyar.pattern.ui.theme

import androidx.compose.ui.unit.dp

/** The only distances used around and between elements, based on a grid of 4 dp. */
object Spacing {
    val extraSmall = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val large = 16.dp
    val extraLarge = 24.dp
    val huge = 32.dp

    /** Between the items of a group, which separates them without dividers. */
    val groupGap = extraSmall

    /** From a card to the edge of the screen, and to the next card. */
    val cardGap = small

    /** From text to the edge of its card, or of the screen if it is not on a card. */
    val content = 20.dp
}

/** Sizes shared by several components. */
object Sizes {
    val icon = 24.dp
    val iconContainer = 44.dp
    val listItemMinHeight = 68.dp

    /** The main action of a page or sheet. */
    val largeButton = 56.dp
}
