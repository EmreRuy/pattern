package com.emreuyar.pattern.domain.model

/** How an attempt to buy Pro ended. */
enum class PurchaseOutcome {
    /** Pro is unlocked. */
    PURCHASED,

    /** The payment has yet to clear, for example cash at a store; Pro unlocks once it does. */
    PENDING,

    /** The user left the purchase screen. */
    CANCELLED,

    /** The store could not be reached, or could not sell the plan. */
    FAILED
}

/** How restoring earlier purchases ended. */
enum class RestoreOutcome {
    RESTORED,
    NOTHING_TO_RESTORE,
    FAILED
}
