package com.emreuyar.pattern.ui.screens.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emreuyar.pattern.R
import com.emreuyar.pattern.debug.DeveloperSettingsViewModel
import com.emreuyar.pattern.debug.ProOverride
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.screens.settings.components.SettingsIcon
import com.emreuyar.pattern.ui.screens.settings.components.SettingsOptionItem

/** Settings for trying the app out, only in the debug build. */
@Composable
fun DeveloperSettings(viewModel: DeveloperSettingsViewModel = hiltViewModel()) {
    val selected by viewModel.proOverride.collectAsStateWithLifecycle()

    CardGroup(title = stringResource(R.string.developer_section)) {
        ProOverride.entries.forEach { override ->
            SettingsOptionItem(
                title = stringResource(override.labelRes),
                selected = override == selected,
                onClick = { viewModel.onProOverrideChange(override) },
                leading = { SettingsIcon(Icons.Outlined.BugReport) }
            )
        }
    }
}

private val ProOverride.labelRes: Int
    get() = when (this) {
        ProOverride.DEFAULT -> R.string.developer_pro_default
        ProOverride.FORCE_FREE -> R.string.developer_pro_force_free
        ProOverride.FORCE_SUBSCRIPTION -> R.string.developer_pro_force_subscription
        ProOverride.FORCE_PRO -> R.string.developer_pro_force_pro
    }
