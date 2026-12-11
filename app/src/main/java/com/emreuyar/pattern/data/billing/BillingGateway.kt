package com.emreuyar.pattern.data.billing

import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.model.ProOffer
import com.emreuyar.pattern.domain.model.ProPlan
import kotlinx.coroutines.flow.Flow

/**
 * The store, reduced to what Pattern needs from it, so that the rules around purchases can be
 * tested without Google Play. Calls that ask the store throw a [BillingException] when it cannot answer.
 */
interface BillingGateway {

    /** Every result of a purchase screen, and purchases the store reports on its own, such as a cleared pending payment. */
    val purchaseUpdates: Flow<PurchaseUpdate>

    /** The purchases of the user's account that are still valid. */
    suspend fun queryPurchases(): List<StorePurchase>

    suspend fun queryOffers(): List<ProOffer>

    /** Opens the purchase screen; its result arrives in [purchaseUpdates]. */
    suspend fun launchPurchase(plan: ProPlan): BillingResponse

    /**
     * Shows the store's messages about payment problems over the app in the foreground, if there
     * are any, and waits until the user has dismissed them.
     */
    suspend fun showPaymentMessages(): PaymentMessageResult

    /** Confirms the purchase to the store, which refunds a purchase that is not confirmed within three days. */
    suspend fun acknowledge(purchaseToken: String)
}

enum class PaymentMessageResult {
    NO_ACTION_NEEDED,

    /** The user fixed a payment problem in the message, so a subscription has changed. */
    SUBSCRIPTION_STATUS_UPDATED
}

data class PurchaseUpdate(
    val response: BillingResponse,
    val purchases: List<StorePurchase>
)

data class StorePurchase(
    val productIds: List<String>,
    val state: State,
    val purchaseToken: String,
    val isAcknowledged: Boolean
) {
    enum class State { PURCHASED, PENDING, UNKNOWN }

    val isPurchased: Boolean get() = state == State.PURCHASED
}

/** What the purchases give access to: the most that any of them gives. */
internal fun List<StorePurchase>.toAccess(): ProAccess = this
    .filter { it.isPurchased }
    .flatMap { it.productIds }
    .maxOfOrNull(ProProducts::accessOf)
    ?: ProAccess.FREE

enum class BillingResponse {
    OK,
    USER_CANCELED,
    ITEM_ALREADY_OWNED,

    /** The store cannot be reached for now, for example offline or without a Google account. */
    UNAVAILABLE,
    ERROR
}

class BillingException(val response: BillingResponse, message: String) : Exception(message)
