package com.emreuyar.pattern.domain.repository

import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.model.ProOffer
import com.emreuyar.pattern.domain.model.ProPlan
import com.emreuyar.pattern.domain.model.PurchaseOutcome
import com.emreuyar.pattern.domain.model.RestoreOutcome
import kotlinx.coroutines.flow.Flow

/** What the user has bought, and the way to buy Pro. */
interface ProRepository {

    /**
     * What the user has bought, as last confirmed by the store. Known right away at launch and
     * offline, and updated whenever the store reports a change.
     */
    val access: Flow<ProAccess>

    /** The plans on sale, or an empty list if the store cannot be reached. */
    suspend fun getOffers(): List<ProOffer>

    /** Opens the store's purchase screen for the [plan] and waits until the user leaves it. */
    suspend fun purchase(plan: ProPlan): PurchaseOutcome

    /**
     * Asks the store for the purchases of the user's account, for example after reinstalling, and
     * also notices refunds and subscriptions that have ended.
     */
    suspend fun restorePurchases(): RestoreOutcome

    /**
     * Lets the store tell the user about a problem with a payment, such as a declined card, so
     * that they can fix it before the subscription ends. Asks for the purchases again if the user
     * fixed one there.
     */
    suspend fun showPaymentIssues()
}
