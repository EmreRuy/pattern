package com.emreuyar.pattern.ui.screens.profileScreen.consistency

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.domain.model.InsightPeriod
import com.emreuyar.pattern.domain.usecase.GetConsistencyRankingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Finds the most consistent habits and those that need attention in the period the user picks,
 * which survives process death.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ConsistencyDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    getConsistencyRanking: GetConsistencyRankingUseCase
) : ViewModel() {

    val uiState: StateFlow<ConsistencyDetailUiState> = savedStateHandle
        .getStateFlow(PeriodKey, DefaultPeriod)
        .flatMapLatest { period ->
            getConsistencyRanking(period).map { ranking ->
                ConsistencyDetailUiState(
                    period = period,
                    mostConsistent = ranking.mostConsistent.toImmutableList(),
                    needsAttention = ranking.needsAttention.toImmutableList(),
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ConsistencyDetailUiState()
        )

    fun onPeriodSelected(period: InsightPeriod) {
        savedStateHandle[PeriodKey] = period
    }

    companion object {
        /** The period of the consistency card, so that the page first continues where it left off. */
        val DefaultPeriod = InsightPeriod.MONTH
        private const val PeriodKey = "period"
    }
}
