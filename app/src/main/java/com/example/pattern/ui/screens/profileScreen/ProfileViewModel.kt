package com.example.pattern.ui.screens.profileScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pattern.di.DefaultDispatcher
import com.example.pattern.domain.repository.ProRepository
import com.example.pattern.domain.usecase.GetProfileStatsUseCase
import com.example.pattern.ui.screens.profileScreen.mapper.ProfileStateMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    getProfileStatsUseCase: GetProfileStatsUseCase,
    proRepository: ProRepository,
    @DefaultDispatcher defaultDispatcher: CoroutineDispatcher
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = getProfileStatsUseCase()
        .map { stats -> ProfileStateMapper.mapToUiState(stats) }
        .flowOn(defaultDispatcher)
        .combine(proRepository.access) { state, access -> state.copy(isLocked = !access.isPro) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileUiState(isLoading = true)
        )
}
