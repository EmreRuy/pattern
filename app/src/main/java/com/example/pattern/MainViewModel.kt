package com.example.pattern

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pattern.domain.repository.UserPreferencesRepository
import com.example.pattern.domain.model.ThemeConfig
import com.example.pattern.ui.navigation.Destination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class MainUiState(
    val startDestination: Destination,
    val themeConfig: ThemeConfig
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userPreferences: UserPreferencesRepository
) : ViewModel() {

    /** Decided once per launch: changing it later would rebuild the navigation and restart the page. */
    private val startDestination = userPreferences.isFirstRun
        .take(1)
        .map { isFirstRun -> if (isFirstRun) Destination.Onboarding else Destination.Home }

    /** Null until the preferences are loaded, so that the app never starts in the wrong theme. */
    val uiState: StateFlow<MainUiState?> =
        combine(startDestination, userPreferences.themeConfig, ::MainUiState)
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private var isHomeReady = false

    /** Whether there is something to show once the splash screen disappears. */
    val isContentReady: Boolean
        get() = when (uiState.value?.startDestination) {
            null -> false
            Destination.Home -> isHomeReady
            else -> true
        }

    fun onHomeReady() {
        isHomeReady = true
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            userPreferences.setFirstRunCompleted()
        }
    }
}
