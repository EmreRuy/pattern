package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.ui.theme.AppTheme

/** Marks a habit with a current streak, which is active once the habit is completed for the day. */
@Composable
fun StreakBadge(isActive: Boolean, modifier: Modifier = Modifier) {
    val cardColor = AppTheme.extendedColors.card

    Icon(
        imageVector = Icons.Rounded.Whatshot,
        contentDescription = null,
        modifier = modifier
            .size(16.dp)
            // Cuts the badge out of the habit icon behind it.
            .drawBehind { drawCircle(cardColor, radius = size.minDimension / 2 + 1.dp.toPx()) },
        tint = if (isActive) AppTheme.extendedColors.activeStreak else MaterialTheme.colorScheme.outline
    )
}
