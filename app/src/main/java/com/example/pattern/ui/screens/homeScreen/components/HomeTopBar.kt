package com.example.pattern.ui.screens.homeScreen.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.ui.components.DebouncedIconButton
import com.example.pattern.ui.theme.Spacing

private val IconSize = 28.dp

/** Aligns the icons with the content below, which starts at [Spacing.content]. */
private val SidePadding = 6.dp

@Composable
fun HomeTopBar(
    onMenuClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPremiumClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = SidePadding, top = Spacing.extraSmall, end = SidePadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(end = Spacing.small),
            contentAlignment = Alignment.CenterStart
        ) {
            DebouncedIconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = stringResource(R.string.home_menu_desc),
                    modifier = Modifier.size(IconSize),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onPremiumClick() },
            color = MaterialTheme.colorScheme.onBackground
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = Spacing.small),
            contentAlignment = Alignment.CenterEnd
        ) {
            DebouncedIconButton(onClick = onSettingsClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings_sliders),
                    contentDescription = stringResource(R.string.home_settings_desc),
                    modifier = Modifier.size(IconSize),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}
