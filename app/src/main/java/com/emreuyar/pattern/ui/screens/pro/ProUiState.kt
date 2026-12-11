package com.emreuyar.pattern.ui.screens.pro

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.ProOffer
import com.emreuyar.pattern.domain.model.ProPlan
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class ProUiState(
    val offers: ImmutableList<ProOffer> = persistentListOf(),
    val selectedPlan: ProPlan = ProPlan.ANNUAL,
    val isLoading: Boolean = true,
    /** While the store's purchase screen is open, so that a second tap opens no second one. */
    val isPurchasing: Boolean = false,
    /** Set once Pro is unlocked, so that the page closes. */
    val isFinished: Boolean = false,
    /** Shown to the user once. */
    @param:StringRes val message: Int? = null
) {
    /** The store could not be reached, or sells nothing. */
    val isUnavailable: Boolean get() = !isLoading && offers.isEmpty()

    val canPurchase: Boolean get() = !isPurchasing && offers.any { it.plan == selectedPlan }
}
