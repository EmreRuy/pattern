package com.emreuyar.pattern.ui.screens.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.domain.model.OpenSourceLibrary
import com.emreuyar.pattern.domain.repository.LicenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class LicensesUiState(
    val libraries: ImmutableList<OpenSourceLibrary> = persistentListOf(),
    val selectedLibrary: OpenSourceLibrary? = null
)

@HiltViewModel
class LicensesViewModel @Inject constructor(
    private val licenseRepository: LicenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LicensesUiState())
    val uiState: StateFlow<LicensesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val libraries = licenseRepository.getLibraries().toImmutableList()
            _uiState.update { it.copy(libraries = libraries) }
        }
    }

    fun onLibraryClick(library: OpenSourceLibrary) {
        _uiState.update { it.copy(selectedLibrary = library) }
    }

    fun onLicenseDismiss() {
        _uiState.update { it.copy(selectedLibrary = null) }
    }
}
