package com.emreuyar.pattern.ui.screens.settings

import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.Language
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.IconContainer
import com.emreuyar.pattern.ui.screens.settings.components.SettingsOptionItem
import com.emreuyar.pattern.ui.screens.settings.components.SettingsScaffold
import com.emreuyar.pattern.ui.utils.currentLanguage

@Composable
fun LanguageSelectionScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val currentLanguage = currentLanguage()

    SettingsScaffold(title = stringResource(R.string.settings_item_language), onBack = onBack) {
        CardGroup(modifier = Modifier.selectableGroup()) {
            Language.SUPPORTED_LANGUAGES.forEach { language ->
                SettingsOptionItem(
                    title = language.nativeName,
                    subtitle = language.name.takeIf { it != language.nativeName },
                    selected = language == currentLanguage,
                    onClick = { viewModel.changeLanguage(language.code) },
                    leading = { IconContainer { Flag(language.flagEmoji) } }
                )
            }
        }
    }
}

@Composable
private fun Flag(emoji: String) {
    // Sized in dp like the icons of the other items, so it does not outgrow its space with large text.
    val fontSize = with(LocalDensity.current) { 20.dp.toSp() }
    Text(
        text = emoji,
        fontSize = fontSize,
        lineHeight = fontSize,
        softWrap = false,
        modifier = Modifier.clearAndSetSemantics {}
    )
}
