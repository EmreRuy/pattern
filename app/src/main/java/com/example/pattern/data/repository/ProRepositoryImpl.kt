package com.example.pattern.data.repository

import android.util.Log
import com.example.pattern.data.billing.BillingException
import com.example.pattern.data.billing.BillingGateway
import com.example.pattern.data.billing.BillingResponse
import com.example.pattern.data.billing.PaymentMessageResult
import com.example.pattern.data.billing.ProAccessStore
import com.example.pattern.data.billing.PurchaseUpdate
import com.example.pattern.data.billing.StorePurchase
import com.example.pattern.data.billing.toAccess
import com.example.pattern.di.ApplicationScope
import com.example.pattern.domain.model.ProAccess
import com.example.pattern.domain.model.ProOffer
import com.example.pattern.domain.model.ProPlan
import com.example.pattern.domain.model.PurchaseOutcome
import com.example.pattern.domain.model.RestoreOutcome
import com.example.pattern.domain.repository.ProRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ProRepository"

/**
 * Keeps [ProAccessStore] in step with the store. Every purchase passes through
 * [onPurchasesUpdated], whether it was made on the purchase screen or reported later by the store.
 */
@Singleton
class ProRepositoryImpl @Inject constructor(
    private val billing: BillingGateway,
    private val accessStore: ProAccessStore,
    @param:ApplicationScope applicationScope: CoroutineScope
) : ProRepository {

    override val access: Flow<ProAccess> = accessStore.access

    private val purchaseLock = Mutex()

    /** Completed with the outcome of the purchase screen that is open, if one is. */
    @Volatile
    private var openPurchase: CompletableDeferred<PurchaseOutcome>? = null

    init {
        // Outlives the pages, so that a purchase that clears later is still unlocked and confirmed.
        applicationScope.launch { billing.purchaseUpdates.collect(::onPurchasesUpdated) }
    }

    override suspend fun getOffers(): List<ProOffer> = try {
        billing.queryOffers()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // Also a malformed answer, such as an unknown currency: the page offers to try again.
        Log.w(TAG, "Offers unavailable", e)
        emptyList()
    }

    override suspend fun purchase(plan: ProPlan): PurchaseOutcome = purchaseLock.withLock {
        val outcome = CompletableDeferred<PurchaseOutcome>()
        openPurchase = outcome
        try {
            when (billing.launchPurchase(plan)) {
                BillingResponse.OK -> outcome.await()
                BillingResponse.USER_CANCELED -> PurchaseOutcome.CANCELLED
                // Bought earlier, for example on another device: unlocks it here too.
                BillingResponse.ITEM_ALREADY_OWNED ->
                    if (restorePurchases() == RestoreOutcome.RESTORED) PurchaseOutcome.PURCHASED else PurchaseOutcome.FAILED
                BillingResponse.UNAVAILABLE, BillingResponse.ERROR -> PurchaseOutcome.FAILED
            }
        } finally {
            openPurchase = null
        }
    }

    override suspend fun restorePurchases(): RestoreOutcome = try {
        val purchases = billing.queryPurchases().filter { it.isPurchased }
        acknowledge(purchases)
        // The full list: a refunded purchase or an ended subscription is no longer in it.
        val access = purchases.toAccess()
        accessStore.save(access)
        if (access.isPro) RestoreOutcome.RESTORED else RestoreOutcome.NOTHING_TO_RESTORE
    } catch (e: BillingException) {
        Log.w(TAG, "Purchases could not be restored", e)
        RestoreOutcome.FAILED
    }

    override suspend fun showPaymentIssues() {
        try {
            if (billing.showPaymentMessages() == PaymentMessageResult.SUBSCRIPTION_STATUS_UPDATED) restorePurchases()
        } catch (e: BillingException) {
            Log.w(TAG, "Payment messages unavailable", e)
        }
    }

    private suspend fun onPurchasesUpdated(update: PurchaseUpdate) {
        val outcome = when (update.response) {
            BillingResponse.OK -> grant(update.purchases)
            BillingResponse.USER_CANCELED -> PurchaseOutcome.CANCELLED
            BillingResponse.ITEM_ALREADY_OWNED,
            BillingResponse.UNAVAILABLE,
            BillingResponse.ERROR -> PurchaseOutcome.FAILED
        }
        openPurchase?.complete(outcome)
    }

    private suspend fun grant(purchases: List<StorePurchase>): PurchaseOutcome {
        val purchased = purchases.filter { it.isPurchased }
        acknowledge(purchased)
        // Only these purchases, not all of them: adds to the access and never takes it away.
        val access = purchased.toAccess()
        accessStore.grant(access)
        return when {
            access.isPro -> PurchaseOutcome.PURCHASED
            purchases.any { it.state == StorePurchase.State.PENDING } -> PurchaseOutcome.PENDING
            else -> PurchaseOutcome.FAILED
        }
    }

    /**
     * Confirms the purchases that are not yet. One that fails is still unlocked, since it was paid
     * for, and confirmed with the next [restorePurchases], well within the store's three days.
     */
    private suspend fun acknowledge(purchases: List<StorePurchase>) {
        purchases.filterNot { it.isAcknowledged }.forEach { purchase ->
            try {
                billing.acknowledge(purchase.purchaseToken)
            } catch (e: BillingException) {
                Log.w(TAG, "Purchase could not be confirmed", e)
            }
        }
    }
}
