package com.emreuyar.pattern.data.billing

import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.InAppMessageParams
import com.android.billingclient.api.InAppMessageResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.emreuyar.pattern.di.MainDispatcher
import com.emreuyar.pattern.domain.model.ProOffer
import com.emreuyar.pattern.domain.model.ProPlan
import com.emreuyar.pattern.platform.ResumedActivityTracker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.text.NumberFormat
import java.util.Currency
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/** How long the store may take to answer before it counts as unavailable, so that no page waits forever. */
private const val StoreTimeoutMillis = 15_000L
private const val MicrosPerUnit = 1_000_000.0
private const val MonthsPerYear = 12

/** [BillingGateway] for Google Play. */
@Singleton
class PlayBillingGateway @Inject constructor(
    @param:ApplicationContext context: Context,
    private val activityTracker: ResumedActivityTracker,
    @param:MainDispatcher private val mainDispatcher: CoroutineDispatcher
) : BillingGateway {

    // Never drops an update: one that is lost would leave a paid purchase unconfirmed.
    private val updates = MutableSharedFlow<PurchaseUpdate>(
        extraBufferCapacity = Int.MAX_VALUE,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    override val purchaseUpdates: Flow<PurchaseUpdate> = updates.asSharedFlow()

    private val client: BillingClient = BillingClient.newBuilder(context)
        .setListener { result, purchases ->
            updates.tryEmit(PurchaseUpdate(result.response, purchases.orEmpty().map { it.toStorePurchase() }))
        }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        // Reconnects on the next call after the store service went away, so that only the
        // first connection is made here.
        .enableAutoServiceReconnection()
        .build()

    /** Set once the first connection is made; the client reconnects on its own after that. */
    @Volatile
    private var isConnected = false

    private val connectionLock = Any()

    /** The connection being made, which every call in the meantime waits for instead of making another. */
    private var connecting: Deferred<Unit>? = null

    /** The products of the last [queryOffers], which the purchase screen is opened with. */
    @Volatile
    private var products: Map<ProPlan, PlayProduct> = emptyMap()

    override suspend fun queryPurchases(): List<StorePurchase> = askStore {
        connect()
        // Subscriptions and one-time products are asked for separately.
        listOf(ProductType.SUBS, ProductType.INAPP).flatMap { type ->
            val params = QueryPurchasesParams.newBuilder().setProductType(type).build()
            val result = client.queryPurchasesAsync(params)
            result.billingResult.requireOk()
            result.purchasesList.map { it.toStorePurchase() }
        }
    }

    override suspend fun queryOffers(): List<ProOffer> = askStore {
        connect()
        val subscription = queryProduct(ProProducts.SUBSCRIPTION, ProductType.SUBS)
        val lifetime = queryProduct(ProProducts.LIFETIME, ProductType.INAPP)
        val available = subscription?.subscriptionPlans().orEmpty() + listOfNotNull(lifetime?.lifetimePlan())
        products = available.associateBy { it.offer.plan }
        available.map { it.offer }.sortedBy { it.plan }
    }

    override suspend fun launchPurchase(plan: ProPlan): BillingResponse {
        val product = products[plan] ?: try {
            queryOffers()
            products[plan]
        } catch (e: BillingException) {
            return e.response
        } ?: return BillingResponse.UNAVAILABLE
        val activity = activityTracker.activity ?: return BillingResponse.ERROR

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(product.details)
            .apply { product.offerToken?.let(::setOfferToken) }
            .build()
        val params = BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(productParams)).build()
        return withContext(mainDispatcher) { client.launchBillingFlow(activity, params) }.response
    }

    override suspend fun showPaymentMessages(): PaymentMessageResult {
        val activity = activityTracker.activity ?: return PaymentMessageResult.NO_ACTION_NEEDED
        askStore { connect() }
        val params = InAppMessageParams.newBuilder()
            .addInAppMessageCategoryToShow(InAppMessageParams.InAppMessageCategoryId.TRANSACTIONAL)
            .build()
        // Not limited by the timeout: the message stays until the user dismisses it.
        return withContext(mainDispatcher) {
            suspendCancellableCoroutine { continuation ->
                val shown = client.showInAppMessages(activity, params) { result ->
                    if (continuation.isActive) continuation.resume(result.toPaymentMessageResult())
                }
                // Without a message to show, the listener is never called.
                if (shown.response != BillingResponse.OK && continuation.isActive) {
                    continuation.resume(PaymentMessageResult.NO_ACTION_NEEDED)
                }
            }
        }
    }

    override suspend fun acknowledge(purchaseToken: String) = askStore {
        connect()
        val params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchaseToken).build()
        client.acknowledgePurchase(params).requireOk()
    }

    private suspend fun <T> askStore(block: suspend () -> T): T = try {
        withTimeout(StoreTimeoutMillis) { block() }
    } catch (e: TimeoutCancellationException) {
        throw BillingException(BillingResponse.UNAVAILABLE, "The store did not answer: ${e.message}")
    }

    /**
     * Makes the first connection. Calls that come while it is being made wait for it and share its
     * result, so that none starts another and runs out of time. Until one succeeds, for example while
     * Google Play is missing, the next call tries again; after that the client keeps itself connected.
     */
    private suspend fun connect() {
        if (isConnected) return
        val attempt = synchronized(connectionLock) {
            connecting?.takeIf { it.isActive } ?: startConnection().also { connecting = it }
        }
        attempt.await()
    }

    private fun startConnection(): Deferred<Unit> {
        val attempt = CompletableDeferred<Unit>()
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                // Also called after each automatic reconnection, when the attempt is long complete.
                if (result.response == BillingResponse.OK) {
                    isConnected = true
                    attempt.complete(Unit)
                } else {
                    attempt.completeExceptionally(result.toException())
                }
            }

            override fun onBillingServiceDisconnected() = Unit
        })
        return attempt
    }

    private suspend fun queryProduct(productId: String, type: String): ProductDetails? {
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(productId)
            .setProductType(type)
            .build()
        val result = client.queryProductDetails(
            QueryProductDetailsParams.newBuilder().setProductList(listOf(product)).build()
        )
        result.billingResult.requireOk()
        return result.productDetailsList?.firstOrNull()
    }
}

/** A plan as Play sells it: the product, and the offer within it to buy. */
private class PlayProduct(
    val details: ProductDetails,
    val offerToken: String?,
    val offer: ProOffer
)

/** The base plans, without promotional offers, which need their own eligibility rules. */
private fun ProductDetails.subscriptionPlans(): List<PlayProduct> = subscriptionOfferDetails.orEmpty()
    .filter { it.offerId == null }
    .mapNotNull { basePlan ->
        val plan = when (basePlan.basePlanId) {
            ProProducts.MONTHLY_BASE_PLAN -> ProPlan.MONTHLY
            ProProducts.ANNUAL_BASE_PLAN -> ProPlan.ANNUAL
            else -> return@mapNotNull null
        }
        // A base plan has a single phase: the recurring price.
        val price = basePlan.pricingPhases.pricingPhaseList.lastOrNull() ?: return@mapNotNull null
        val monthlyPrice = if (plan == ProPlan.ANNUAL) {
            formatPrice(price.priceAmountMicros / MonthsPerYear, price.priceCurrencyCode)
        } else {
            null
        }
        PlayProduct(this, basePlan.offerToken, ProOffer(plan, price.formattedPrice, monthlyPrice))
    }

private fun ProductDetails.lifetimePlan(): PlayProduct? {
    val offer = oneTimePurchaseOfferDetailsList?.firstOrNull() ?: return null
    return PlayProduct(this, offer.offerToken, ProOffer(ProPlan.LIFETIME, offer.formattedPrice))
}

private fun formatPrice(micros: Long, currencyCode: String): String =
    NumberFormat.getCurrencyInstance()
        .apply { currency = Currency.getInstance(currencyCode) }
        .format(micros / MicrosPerUnit)

private fun Purchase.toStorePurchase() = StorePurchase(
    productIds = products,
    state = when (purchaseState) {
        Purchase.PurchaseState.PURCHASED -> StorePurchase.State.PURCHASED
        Purchase.PurchaseState.PENDING -> StorePurchase.State.PENDING
        else -> StorePurchase.State.UNKNOWN
    },
    purchaseToken = purchaseToken,
    isAcknowledged = isAcknowledged
)

private fun InAppMessageResult.toPaymentMessageResult() = when (responseCode) {
    InAppMessageResult.InAppMessageResponseCode.SUBSCRIPTION_STATUS_UPDATED -> PaymentMessageResult.SUBSCRIPTION_STATUS_UPDATED
    else -> PaymentMessageResult.NO_ACTION_NEEDED
}

private val BillingResult.response: BillingResponse
    get() = when (responseCode) {
        BillingResponseCode.OK -> BillingResponse.OK
        BillingResponseCode.USER_CANCELED -> BillingResponse.USER_CANCELED
        BillingResponseCode.ITEM_ALREADY_OWNED -> BillingResponse.ITEM_ALREADY_OWNED
        BillingResponseCode.SERVICE_UNAVAILABLE,
        BillingResponseCode.SERVICE_DISCONNECTED,
        BillingResponseCode.SERVICE_TIMEOUT,
        BillingResponseCode.NETWORK_ERROR,
        BillingResponseCode.BILLING_UNAVAILABLE -> BillingResponse.UNAVAILABLE
        else -> BillingResponse.ERROR
    }

private fun BillingResult.requireOk() {
    if (response != BillingResponse.OK) throw toException()
}

private fun BillingResult.toException() =
    BillingException(response, "Billing response $responseCode: $debugMessage")
