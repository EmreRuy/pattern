package com.emreuyar.pattern.ui.screens.profileScreen.rhythm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.domain.usecase.GetRhythmUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class RhythmDetailViewModel @Inject constructor(
    getRhythm: GetRhythmUseCase
) : ViewModel() {

    val uiState: StateFlow<RhythmDetailUiState> = getRhythm()
        .map { rhythm -> RhythmDetailUiState(rhythm = rhythm, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RhythmDetailUiState()
        )
}
