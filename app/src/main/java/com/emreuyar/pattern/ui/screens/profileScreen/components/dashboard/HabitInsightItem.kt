package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.HabitIcon
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.habitColor
import com.emreuyar.pattern.ui.theme.itemTitle
import com.emreuyar.pattern.ui.theme.supportingText

/**
 * A habit as an item of a group, built like the habit cards of the home page: its icon, its name
 * with [supporting] text below it if given, and a [value] at the end, in a softer gray than the
 * name so that the habit leads and its figure supports it.
 */
@Composable
internal fun HabitInsightItem(
    name: String,
    iconCode: String,
    colorHex: String,
    value: String,
    modifier: Modifier = Modifier,
    supporting: String? = null
) {
    CardGroupItem(modifier = modifier, contentPadding = PaddingValues(Spacing.medium)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(Spacing.large),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HabitIcon(
                iconCode = iconCode,
                accentColor = remember(colorHex) { habitColor(colorHex) }
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = name,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.itemTitle,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = value,
                        // As bold as the numbers of the streaks, but smaller, as a value only supports the name.
                        style = MaterialTheme.typography.titleMedium.emphasized(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (supporting != null) {
                    Text(
                        text = supporting,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.supportingText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
