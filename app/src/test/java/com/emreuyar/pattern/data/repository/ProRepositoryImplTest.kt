package com.emreuyar.pattern.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.emreuyar.pattern.data.billing.BillingException
import com.emreuyar.pattern.data.billing.BillingGateway
import com.emreuyar.pattern.data.billing.BillingResponse
import com.emreuyar.pattern.data.billing.PaymentMessageResult
import com.emreuyar.pattern.data.billing.ProAccessStore
import com.emreuyar.pattern.data.billing.PurchaseUpdate
import com.emreuyar.pattern.data.billing.StorePurchase
import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.model.ProOffer
import com.emreuyar.pattern.domain.model.ProPlan
import com.emreuyar.pattern.domain.model.PurchaseOutcome
import com.emreuyar.pattern.domain.model.RestoreOutcome
import com.emreuyar.pattern.testing.FakeAppClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.io.File
import java.time.Duration

@OptIn(ExperimentalCoroutinesApi::class)
class ProRepositoryImplTest {

    @TempDir
    lateinit var directory: File

    private val billing = FakeBillingGateway()
    private val clock = FakeAppClock()

    /** The repository of one launch of the app, which ends with the [scope]. */
    private fun TestScope.repository(scope: CoroutineScope = backgroundScope): ProRepositoryImpl {
        val dataStore = PreferenceDataStoreFactory.create(scope = scope) {
            directory.resolve("pro_access.preferences_pb")
        }
        return ProRepositoryImpl(billing, ProAccessStore(dataStore), clock, scope).also { runCurrent() }
    }

    private suspend fun ProRepositoryImpl.currentAccess() = access.first()

    @Test
    fun `without purchases the app is free`() = runTest {
        assertEquals(ProAccess.FREE, repository().currentAccess())
    }

    @Test
    fun `restoring unlocks what was bought and confirms it`() = runTest {
        billing.purchases = listOf(purchase(LIFETIME, token = "a", isAcknowledged = false))
        val repository = repository()

        assertEquals(RestoreOutcome.RESTORED, repository.restorePurchases())

        assertEquals(ProAccess.LIFETIME, repository.currentAccess())
        assertEquals(listOf("a"), billing.acknowledged)
    }

    @Test
    fun `the lifetime purchase counts more than a subscription`() = runTest {
        billing.purchases = listOf(purchase(SUBSCRIPTION), purchase(LIFETIME))
        val repository = repository()

        repository.restorePurchases()

        assertEquals(ProAccess.LIFETIME, repository.currentAccess())
    }

    @Test
    fun `an ended subscription locks Pro again`() = runTest {
        billing.purchases = listOf(purchase(SUBSCRIPTION))
        val repository = repository()
        repository.restorePurchases()
        assertEquals(ProAccess.SUBSCRIPTION, repository.currentAccess())

        billing.purchases = emptyList()

        assertEquals(RestoreOutcome.NOTHING_TO_RESTORE, repository.restorePurchases())
        assertEquals(ProAccess.FREE, repository.currentAccess())
    }

    @Test
    fun `a refunded purchase locks Pro again`() = runTest {
        billing.purchases = listOf(purchase(LIFETIME))
        val repository = repository()
        repository.restorePurchases()

        // Refunded purchases are no longer among the user's purchases.
        billing.purchases = emptyList()
        repository.restorePurchases()

        assertEquals(ProAccess.FREE, repository.currentAccess())
    }

    @Test
    fun `Pro is known at the next launch without asking the store`() = runTest {
        billing.purchases = listOf(purchase(SUBSCRIPTION))
        val firstLaunch = CoroutineScope(coroutineContext + Job())
        repository(firstLaunch).restorePurchases()
        firstLaunch.coroutineContext.job.cancelAndJoin()

        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")

        assertEquals(ProAccess.SUBSCRIPTION, repository().currentAccess())
    }

    @Test
    fun `Pro stays unlocked while the store cannot be reached`() = runTest {
        billing.purchases = listOf(purchase(SUBSCRIPTION))
        val repository = repository()
        repository.restorePurchases()

        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")

        assertEquals(RestoreOutcome.FAILED, repository.restorePurchases())
        assertEquals(ProAccess.SUBSCRIPTION, repository.currentAccess())
    }

    @ParameterizedTest(name = "day {0} offline: {1}")
    @CsvSource("29, SUBSCRIPTION", "31, FREE")
    fun `a subscription holds 30 days offline`(days: Long, expected: ProAccess) = runTest {
        billing.purchases = listOf(purchase(SUBSCRIPTION))
        val repository = repository()
        repository.restorePurchases()

        clock.advance(Duration.ofDays(days))
        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")
        repository.restorePurchases()

        assertEquals(expected, repository.currentAccess())
    }

    @Test
    fun `a lifetime purchase holds offline for good`() = runTest {
        billing.purchases = listOf(purchase(LIFETIME))
        val repository = repository()
        repository.restorePurchases()

        clock.advance(Duration.ofDays(3650))
        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")
        repository.restorePurchases()

        assertEquals(ProAccess.LIFETIME, repository.currentAccess())
    }

    @Test
    fun `each successful check starts the 30 days again`() = runTest {
        billing.purchases = listOf(purchase(SUBSCRIPTION))
        val repository = repository()
        repository.restorePurchases()

        clock.advance(Duration.ofDays(25))
        repository.restorePurchases()
        clock.advance(Duration.ofDays(25))
        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")

        // 50 days after the first check, 25 after the last.
        assertEquals(ProAccess.SUBSCRIPTION, repository.currentAccess())
    }

    @Test
    fun `an expired subscription comes back once the store confirms it`() = runTest {
        billing.purchases = listOf(purchase(SUBSCRIPTION))
        val repository = repository()
        repository.restorePurchases()
        clock.advance(Duration.ofDays(31))
        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")
        assertEquals(ProAccess.FREE, repository.currentAccess())

        billing.error = null
        assertEquals(RestoreOutcome.RESTORED, repository.restorePurchases())

        assertEquals(ProAccess.SUBSCRIPTION, repository.currentAccess())
    }

    @Test
    fun `setting the clock back locks a subscription until the store confirms it`() = runTest {
        billing.purchases = listOf(purchase(SUBSCRIPTION))
        val repository = repository()
        repository.restorePurchases()

        clock.currentInstant = clock.currentInstant.minus(Duration.ofDays(1))
        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")
        repository.restorePurchases()
        assertEquals(ProAccess.FREE, repository.currentAccess())

        billing.error = null
        assertEquals(RestoreOutcome.RESTORED, repository.restorePurchases())

        assertEquals(ProAccess.SUBSCRIPTION, repository.currentAccess())
    }

    @Test
    fun `setting the clock back leaves a lifetime purchase unlocked`() = runTest {
        billing.purchases = listOf(purchase(LIFETIME))
        val repository = repository()
        repository.restorePurchases()

        clock.currentInstant = clock.currentInstant.minus(Duration.ofDays(400))
        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")
        repository.restorePurchases()

        assertEquals(ProAccess.LIFETIME, repository.currentAccess())
    }

    @Test
    fun `an open app locks an expired subscription at the next failed check`() = runTest {
        billing.purchases = listOf(purchase(SUBSCRIPTION))
        val repository = repository()
        repository.restorePurchases()
        val seen = mutableListOf<ProAccess>()
        backgroundScope.launch { repository.access.collect { seen += it } }
        repository.access.first { it == ProAccess.SUBSCRIPTION }

        clock.advance(Duration.ofDays(31))
        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")
        repository.restorePurchases()

        repository.access.first { it == ProAccess.FREE }
        advanceUntilIdle()
        assertEquals(ProAccess.FREE, seen.last())
    }

    @Test
    fun `a pending payment is neither unlocked nor confirmed`() = runTest {
        billing.purchases = listOf(purchase(LIFETIME, state = StorePurchase.State.PENDING, isAcknowledged = false))
        val repository = repository()

        assertEquals(RestoreOutcome.NOTHING_TO_RESTORE, repository.restorePurchases())

        assertEquals(ProAccess.FREE, repository.currentAccess())
        assertEquals(emptyList<String>(), billing.acknowledged)
    }

    @Test
    fun `a purchase ends once the store reports it`() = runTest {
        val repository = repository()

        val outcome = async { repository.purchase(ProPlan.LIFETIME) }
        runCurrent()
        billing.report(BillingResponse.OK, purchase(LIFETIME, token = "b", isAcknowledged = false))
        advanceUntilIdle()

        assertEquals(PurchaseOutcome.PURCHASED, outcome.await())
        assertEquals(ProAccess.LIFETIME, repository.currentAccess())
        assertEquals(listOf("b"), billing.acknowledged)
        assertEquals(listOf(ProPlan.LIFETIME), billing.launchedPlans)
    }

    @Test
    fun `a purchase that could not be confirmed is still unlocked`() = runTest {
        billing.acknowledgeError = BillingException(BillingResponse.ERROR, "Failed")
        val repository = repository()

        val outcome = async { repository.purchase(ProPlan.MONTHLY) }
        runCurrent()
        billing.report(BillingResponse.OK, purchase(SUBSCRIPTION, isAcknowledged = false))
        advanceUntilIdle()

        assertEquals(PurchaseOutcome.PURCHASED, outcome.await())
        assertEquals(ProAccess.SUBSCRIPTION, repository.currentAccess())
    }

    @Test
    fun `a pending purchase is reported as pending`() = runTest {
        val repository = repository()

        val outcome = async { repository.purchase(ProPlan.LIFETIME) }
        runCurrent()
        billing.report(BillingResponse.OK, purchase(LIFETIME, state = StorePurchase.State.PENDING))
        advanceUntilIdle()

        assertEquals(PurchaseOutcome.PENDING, outcome.await())
        assertEquals(ProAccess.FREE, repository.currentAccess())
    }

    @Test
    fun `leaving the purchase screen cancels`() = runTest {
        val repository = repository()

        val outcome = async { repository.purchase(ProPlan.ANNUAL) }
        runCurrent()
        billing.report(BillingResponse.USER_CANCELED)
        advanceUntilIdle()

        assertEquals(PurchaseOutcome.CANCELLED, outcome.await())
    }

    @Test
    fun `a purchase screen that cannot open fails`() = runTest {
        billing.launchResponse = BillingResponse.UNAVAILABLE

        assertEquals(PurchaseOutcome.FAILED, repository().purchase(ProPlan.ANNUAL))
    }

    @Test
    fun `buying what is already owned restores it`() = runTest {
        billing.launchResponse = BillingResponse.ITEM_ALREADY_OWNED
        billing.purchases = listOf(purchase(LIFETIME))
        val repository = repository()

        assertEquals(PurchaseOutcome.PURCHASED, repository.purchase(ProPlan.LIFETIME))
        assertEquals(ProAccess.LIFETIME, repository.currentAccess())
    }

    @Test
    fun `buying what is owned fails if it cannot be restored`() = runTest {
        billing.launchResponse = BillingResponse.ITEM_ALREADY_OWNED
        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")

        assertEquals(PurchaseOutcome.FAILED, repository().purchase(ProPlan.LIFETIME))
    }

    @Test
    fun `a purchase reported later is unlocked`() = runTest {
        val repository = repository()

        // A pending payment that cleared while no purchase screen was open.
        billing.report(BillingResponse.OK, purchase(SUBSCRIPTION, token = "c", isAcknowledged = false))

        // Written to the disk on another thread, after the update was handed over.
        repository.access.first { it == ProAccess.SUBSCRIPTION }
        assertEquals(listOf("c"), billing.acknowledged)
    }

    @Test
    fun `a payment fixed in the store's message is noticed`() = runTest {
        val repository = repository()
        billing.purchases = listOf(purchase(SUBSCRIPTION))
        billing.paymentMessageResult = PaymentMessageResult.SUBSCRIPTION_STATUS_UPDATED

        repository.showPaymentIssues()

        assertEquals(1, billing.purchaseQueries)
        assertEquals(ProAccess.SUBSCRIPTION, repository.currentAccess())
    }

    @Test
    fun `without a payment problem the purchases are not asked for again`() = runTest {
        val repository = repository()

        repository.showPaymentIssues()

        assertEquals(0, billing.purchaseQueries)
    }

    @Test
    fun `payment messages are skipped while the store cannot be reached`() = runTest {
        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")

        repository().showPaymentIssues()

        assertEquals(0, billing.purchaseQueries)
    }

    @Test
    fun `no offers while the store cannot be reached`() = runTest {
        billing.offers = listOf(ProOffer(ProPlan.MONTHLY, "€4.99"))
        val repository = repository()
        assertEquals(billing.offers, repository.getOffers())

        billing.error = BillingException(BillingResponse.UNAVAILABLE, "Offline")

        assertEquals(emptyList<ProOffer>(), repository.getOffers())
    }

    private fun purchase(
        productId: String,
        state: StorePurchase.State = StorePurchase.State.PURCHASED,
        token: String = productId,
        isAcknowledged: Boolean = true
    ) = StorePurchase(listOf(productId), state, token, isAcknowledged)

    private companion object {
        const val SUBSCRIPTION = "pattern_pro"
        const val LIFETIME = "pattern_pro_lifetime"
    }
}

private class FakeBillingGateway : BillingGateway {

    override val purchaseUpdates = MutableSharedFlow<PurchaseUpdate>()

    var purchases: List<StorePurchase> = emptyList()
    var offers: List<ProOffer> = emptyList()
    var launchResponse = BillingResponse.OK
    var paymentMessageResult = PaymentMessageResult.NO_ACTION_NEEDED
    var purchaseQueries = 0

    /** Thrown by every call that asks the store. */
    var error: BillingException? = null
    var acknowledgeError: BillingException? = null

    val acknowledged = mutableListOf<String>()
    val launchedPlans = mutableListOf<ProPlan>()

    /** What the store's purchase screen reports. */
    suspend fun report(response: BillingResponse, vararg purchases: StorePurchase) =
        purchaseUpdates.emit(PurchaseUpdate(response, purchases.toList()))

    override suspend fun queryPurchases(): List<StorePurchase> {
        purchaseQueries++
        return error?.let { throw it } ?: purchases
    }

    override suspend fun showPaymentMessages(): PaymentMessageResult = error?.let { throw it } ?: paymentMessageResult

    override suspend fun queryOffers(): List<ProOffer> = error?.let { throw it } ?: offers

    override suspend fun launchPurchase(plan: ProPlan): BillingResponse {
        launchedPlans += plan
        return launchResponse
    }

    override suspend fun acknowledge(purchaseToken: String) {
        (error ?: acknowledgeError)?.let { throw it }
        acknowledged += purchaseToken
    }
}
