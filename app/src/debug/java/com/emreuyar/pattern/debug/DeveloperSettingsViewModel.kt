package com.emreuyar.pattern.debug

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeveloperSettingsViewModel @Inject constructor(
    private val overrideStore: ProOverrideStore
) : ViewModel() {

    /** Null until it has been read, so that no option is shown selected wrongly. */
    val proOverride: StateFlow<ProOverride?> = overrideStore.override
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun onProOverrideChange(override: ProOverride) {
        viewModelScope.launch { overrideStore.set(override) }
    }
}
