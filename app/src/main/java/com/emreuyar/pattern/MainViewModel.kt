package com.emreuyar.pattern

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.domain.repository.UserPreferencesRepository
import com.emreuyar.pattern.domain.model.ThemeConfig
import com.emreuyar.pattern.domain.usecase.ObserveCanAddHabitUseCase
import com.emreuyar.pattern.ui.navigation.Destination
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
    private val userPreferences: UserPreferencesRepository,
    observeCanAddHabit: ObserveCanAddHabitUseCase
) : ViewModel() {

    /** Decided once per launch: changing it later would rebuild the navigation and restart the page. */
    private val startDestination = userPreferences.isFirstRun
        .take(1)
        .map { isFirstRun -> if (isFirstRun) Destination.Onboarding else Destination.Home }

    /** Null until the preferences are loaded, so that the app never starts in the wrong theme. */
    val uiState: StateFlow<MainUiState?> =
        combine(startDestination, userPreferences.themeConfig, ::MainUiState)
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /**
     * Whether the add button opens the habit form or the Pro page. True until known, since adding
     * a habit is refused anyway once the free habits are used up.
     */
    val canAddHabit: StateFlow<Boolean> = observeCanAddHabit()
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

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
