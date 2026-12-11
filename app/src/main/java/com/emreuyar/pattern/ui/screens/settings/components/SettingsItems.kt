package com.emreuyar.pattern.ui.screens.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.ui.components.AppSwitch
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.IconContainer
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Sizes
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.listTitle
import com.emreuyar.pattern.ui.theme.tabularNumbers

private const val DisabledAlpha = 0.4f
internal val SettingsIconSize = 20.dp

/**
 * An item that opens something, with the current [value] of the setting, if any. Without an [icon], it reads
 * as a detail of the item above it. Without [onClick], it only informs.
 */
@Composable
fun SettingsItem(
    title: String,
    onClick: (() -> Unit)?,
    icon: ImageVector? = null,
    subtitle: String? = null,
    value: String? = null,
    enabled: Boolean = true
) {
    val content = @Composable {
        SettingsItemContent(
            title = title,
            subtitle = subtitle,
            leading = { if (icon != null) SettingsIcon(icon) else Spacer(Modifier.width(Sizes.iconContainer)) },
            modifier = Modifier.alpha(if (enabled) 1f else DisabledAlpha)
        ) {
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (onClick == null) {
        Surface(shape = MaterialTheme.shapes.extraSmall, color = AppTheme.extendedColors.card, content = content)
    } else {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = MaterialTheme.shapes.extraSmall,
            color = AppTheme.extendedColors.card,
            modifier = Modifier.semantics { role = Role.Button },
            content = content
        )
    }
}

/** An item that is switched on and off by tapping anywhere on it. */
@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shape = MaterialTheme.shapes.extraSmall,
        color = AppTheme.extendedColors.card,
        modifier = Modifier.semantics { role = Role.Switch }
    ) {
        SettingsItemContent(
            title = title,
            subtitle = subtitle,
            leading = { SettingsIcon(icon) }
        ) {
            AppSwitch(checked = checked, onCheckedChange = null)
        }
    }
}

/** One of several options, of which exactly one is selected. */
@Composable
fun SettingsOptionItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    subtitle: String? = null,
    leading: @Composable () -> Unit
) {
    Surface(
        selected = selected,
        onClick = onClick,
        shape = MaterialTheme.shapes.extraSmall,
        color = AppTheme.extendedColors.card,
        modifier = Modifier.semantics { role = Role.RadioButton }
    ) {
        SettingsItemContent(title = title, subtitle = subtitle, leading = leading) {
            RadioButton(selected = selected, onClick = null)
        }
    }
}

/**
 * The icon of a setting. It stays neutral: settings only navigate, and the app's accent is kept for
 * progress, so that it keeps its meaning.
 */
@Composable
fun SettingsIcon(imageVector: ImageVector) {
    IconContainer {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            modifier = Modifier.size(SettingsIconSize),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsItemContent(
    title: String,
    subtitle: String?,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.listItemMinHeight)
            .padding(start = Spacing.medium, end = Spacing.content)
            .padding(vertical = Spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(Spacing.large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.listTitle,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing()
    }
}

@Preview
@Composable
private fun SettingsItemsPreview() {
    AppTheme(darkTheme = false) {
        Surface {
            CardGroup(title = "Preferences", modifier = Modifier.padding(Spacing.large)) {
                SettingsItem(
                    title = "Theme",
                    onClick = {},
                    icon = Icons.Outlined.Palette,
                    value = "System default"
                )
                SettingsSwitchItem(
                    icon = Icons.Outlined.Bedtime,
                    title = "Quiet hours",
                    subtitle = "No habit reminders during this time",
                    checked = true,
                    onCheckedChange = {}
                )
                SettingsItem(title = "Starts at", onClick = {}, value = "22:00")
            }
        }
    }
}
