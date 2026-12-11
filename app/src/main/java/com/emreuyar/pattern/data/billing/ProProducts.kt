package com.emreuyar.pattern.data.billing

import com.emreuyar.pattern.domain.model.ProAccess

/** The products as they are set up in the Play Console. Changing an id makes earlier purchases unknown. */
internal object ProProducts {
    /** The subscription, with a base plan for each billing period. */
    const val SUBSCRIPTION = "pattern_pro"
    const val MONTHLY_BASE_PLAN = "monthly"
    const val ANNUAL_BASE_PLAN = "annual"

    /** Bought once, kept forever. */
    const val LIFETIME = "pattern_pro_lifetime"

    fun accessOf(productId: String): ProAccess = when (productId) {
        LIFETIME -> ProAccess.LIFETIME
        SUBSCRIPTION -> ProAccess.SUBSCRIPTION
        else -> ProAccess.FREE
    }
}
