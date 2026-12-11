package com.emreuyar.pattern.ui.screens.settings

import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.ThemeConfig
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.screens.settings.components.SettingsIcon
import com.emreuyar.pattern.ui.screens.settings.components.SettingsOptionItem
import com.emreuyar.pattern.ui.screens.settings.components.SettingsScaffold

@Composable
fun ThemeSelectionScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScaffold(title = stringResource(R.string.settings_item_theme), onBack = onBack) {
        // Waits for the stored theme, or the selection would visibly change after opening.
        if (!uiState.isLoading) {
            CardGroup(modifier = Modifier.selectableGroup()) {
                ThemeConfig.entries.forEach { theme ->
                    SettingsOptionItem(
                        title = stringResource(theme.labelRes),
                        selected = theme == uiState.themeConfig,
                        onClick = { viewModel.setThemeConfig(theme) },
                        leading = { SettingsIcon(theme.icon) }
                    )
                }
            }
        }
    }
}

private val ThemeConfig.icon: ImageVector
    get() = when (this) {
        ThemeConfig.FOLLOW_SYSTEM -> Icons.Outlined.BrightnessAuto
        ThemeConfig.LIGHT -> Icons.Outlined.LightMode
        ThemeConfig.DARK -> Icons.Outlined.DarkMode
    }
