package com.emreuyar.pattern.domain.model

import androidx.compose.runtime.Immutable

/**
 * A [plan] as the store sells it to this user, with prices formatted in their currency.
 *
 * @property monthlyPrice what the plan costs per month, for a plan billed less often than monthly.
 */
@Immutable
data class ProOffer(
    val plan: ProPlan,
    val price: String,
    val monthlyPrice: String? = null
)
