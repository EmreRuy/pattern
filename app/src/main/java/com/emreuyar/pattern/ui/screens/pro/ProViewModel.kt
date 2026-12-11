package com.emreuyar.pattern.ui.screens.pro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.ProPlan
import com.emreuyar.pattern.domain.model.PurchaseOutcome
import com.emreuyar.pattern.domain.repository.ProRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Sells Pattern Pro at the prices of the store. */
@HiltViewModel
class ProViewModel @Inject constructor(
    private val proRepository: ProRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProUiState())
    val uiState: StateFlow<ProUiState> = _uiState.asStateFlow()

    init {
        loadOffers()
        closeOnceUnlocked()
    }

    fun loadOffers() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val offers = proRepository.getOffers()
            _uiState.update { state ->
                state.copy(
                    offers = offers.toImmutableList(),
                    // Keeps the suggested plan unless the store does not sell it.
                    selectedPlan = state.selectedPlan.takeIf { plan -> offers.any { it.plan == plan } }
                        ?: offers.firstOrNull()?.plan
                        ?: state.selectedPlan,
                    isLoading = false
                )
            }
        }
    }

    fun onPlanSelected(plan: ProPlan) = _uiState.update { it.copy(selectedPlan = plan) }

    fun onPurchaseClick() {
        val state = _uiState.value
        if (!state.canPurchase) return

        _uiState.update { it.copy(isPurchasing = true) }
        viewModelScope.launch {
            val outcome = proRepository.purchase(state.selectedPlan)
            _uiState.update {
                it.copy(
                    isPurchasing = false,
                    message = when (outcome) {
                        // The page closes once the access is updated, see closeOnceUnlocked.
                        PurchaseOutcome.PURCHASED, PurchaseOutcome.CANCELLED -> null
                        PurchaseOutcome.PENDING -> R.string.pro_purchase_pending
                        PurchaseOutcome.FAILED -> R.string.pro_purchase_failed
                    }
                )
            }
        }
    }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }

    /** Also when Pro is unlocked elsewhere while the page is open, such as by a cleared payment. */
    private fun closeOnceUnlocked() {
        viewModelScope.launch {
            proRepository.access.filter { it.isPro }.first()
            _uiState.update { it.copy(isFinished = true) }
        }
    }
}
