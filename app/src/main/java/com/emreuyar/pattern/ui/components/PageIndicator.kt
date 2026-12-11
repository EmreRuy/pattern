package com.emreuyar.pattern.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.progressTrack

private val DotSize = 6.dp
private val CurrentDotWidth = 20.dp

/** Shows which page of a pager is visible. */
@Composable
fun PageIndicator(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall)) {
        repeat(pageCount) { page ->
            val isCurrent = page == currentPage
            val width by animateDpAsState(
                targetValue = if (isCurrent) CurrentDotWidth else DotSize,
                label = "pageIndicator"
            )
            Spacer(
                Modifier
                    .width(width)
                    .height(DotSize)
                    .background(if (isCurrent) colors.primary else colors.progressTrack, CircleShape)
            )
        }
    }
}
