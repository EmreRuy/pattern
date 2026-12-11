package com.emreuyar.pattern.ui.screens.settings

import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Immutable
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.model.RestoreOutcome
import com.emreuyar.pattern.domain.model.Settings
import com.emreuyar.pattern.domain.model.ThemeConfig
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.repository.ProRepository
import com.emreuyar.pattern.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class SettingsUiState(
    val settings: Settings = Settings(),
    val themeConfig: ThemeConfig = ThemeConfig.FOLLOW_SYSTEM,
    val proAccess: ProAccess = ProAccess.FREE,
    val restore: RestoreState = RestoreState(),
    val isLoading: Boolean = false
)

@Immutable
data class RestoreState(
    val isRestoring: Boolean = false,
    /** The result, shown to the user once. */
    @param:StringRes val message: Int? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val userPreferences: UserPreferencesRepository,
    private val proRepository: ProRepository
) : ViewModel() {

    private val restore = MutableStateFlow(RestoreState())

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.getSettingsStream(),
        userPreferences.themeConfig,
        proRepository.access,
        restore
    ) { settings, theme, proAccess, restore ->
        SettingsUiState(
            settings = settings ?: Settings(),
            themeConfig = theme,
            proAccess = proAccess,
            restore = restore,
            isLoading = false
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsUiState(isLoading = true)
        )

    fun updateQuietHours(enabled: Boolean, start: String, end: String) {
        viewModelScope.launch {
            repository.updateQuietHours(enabled, start, end)
        }
    }

    fun restorePurchases() {
        if (restore.value.isRestoring) return
        restore.value = RestoreState(isRestoring = true)
        viewModelScope.launch {
            val message = when (proRepository.restorePurchases()) {
                RestoreOutcome.RESTORED -> R.string.settings_restore_done
                RestoreOutcome.NOTHING_TO_RESTORE -> R.string.settings_restore_none
                RestoreOutcome.FAILED -> R.string.pro_store_unavailable
            }
            restore.value = RestoreState(message = message)
        }
    }

    fun onRestoreMessageShown() = restore.update { it.copy(message = null) }

    fun changeLanguage(languageCode: String) {
        // Stored by the system, or by AppCompat before Android 13 (see autoStoreLocales in the manifest).
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageCode))
    }

    fun setThemeConfig(themeConfig: ThemeConfig) {
        viewModelScope.launch {
            userPreferences.setThemeConfig(themeConfig)
        }
    }
}
