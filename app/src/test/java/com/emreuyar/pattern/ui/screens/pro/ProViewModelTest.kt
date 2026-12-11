package com.emreuyar.pattern.ui.screens.pro

import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.ProOffer
import com.emreuyar.pattern.domain.model.ProPlan
import com.emreuyar.pattern.domain.model.PurchaseOutcome
import com.emreuyar.pattern.testing.FakeProRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProViewModelTest {

    private val lifetime = ProOffer(ProPlan.LIFETIME, "€59.99")
    private val annual = ProOffer(ProPlan.ANNUAL, "€23.99", monthlyPrice = "€2.00")
    private val monthly = ProOffer(ProPlan.MONTHLY, "€3.99")

    private val repository = FakeProRepository().apply { offers = listOf(lifetime, annual, monthly) }

    @BeforeEach
    fun setup() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    private val ProViewModel.state get() = uiState.value

    @Test
    fun `the store's offers are shown with the annual plan suggested`() = runTest {
        val viewModel = ProViewModel(repository)
        assertTrue(viewModel.state.isLoading)
        assertFalse(viewModel.state.canPurchase)

        advanceUntilIdle()

        assertEquals(listOf(lifetime, annual, monthly), viewModel.state.offers)
        assertEquals(ProPlan.ANNUAL, viewModel.state.selectedPlan)
        assertTrue(viewModel.state.canPurchase)
    }

    @Test
    fun `another plan is suggested if the store does not sell the annual one`() = runTest {
        repository.offers = listOf(lifetime, monthly)
        val viewModel = ProViewModel(repository)
        advanceUntilIdle()

        assertEquals(ProPlan.LIFETIME, viewModel.state.selectedPlan)
    }

    @Test
    fun `an unreachable store can be asked again`() = runTest {
        repository.offers = emptyList()
        val viewModel = ProViewModel(repository)
        advanceUntilIdle()
        assertTrue(viewModel.state.isUnavailable)
        assertFalse(viewModel.state.canPurchase)

        repository.offers = listOf(monthly)
        viewModel.loadOffers()
        advanceUntilIdle()

        assertFalse(viewModel.state.isUnavailable)
        assertEquals(ProPlan.MONTHLY, viewModel.state.selectedPlan)
    }

    @Test
    fun `the selected plan is bought and the page closes`() = runTest {
        val viewModel = ProViewModel(repository)
        advanceUntilIdle()

        viewModel.onPlanSelected(ProPlan.LIFETIME)
        viewModel.onPurchaseClick()
        advanceUntilIdle()

        assertEquals(listOf(ProPlan.LIFETIME), repository.purchasedPlans)
        assertTrue(viewModel.state.isFinished)
        assertNull(viewModel.state.message)
    }

    @Test
    fun `a second tap opens no second purchase screen`() = runTest {
        val viewModel = ProViewModel(repository)
        advanceUntilIdle()

        viewModel.onPurchaseClick()
        viewModel.onPurchaseClick()
        advanceUntilIdle()

        assertEquals(1, repository.purchasedPlans.size)
    }

    @Test
    fun `a cancelled purchase leaves the page as it was`() = runTest {
        repository.purchaseOutcome = PurchaseOutcome.CANCELLED
        val viewModel = ProViewModel(repository)
        advanceUntilIdle()

        viewModel.onPurchaseClick()
        advanceUntilIdle()

        assertFalse(viewModel.state.isFinished)
        assertFalse(viewModel.state.isPurchasing)
        assertNull(viewModel.state.message)
    }

    @Test
    fun `a pending payment is explained`() = runTest {
        repository.purchaseOutcome = PurchaseOutcome.PENDING
        val viewModel = ProViewModel(repository)
        advanceUntilIdle()

        viewModel.onPurchaseClick()
        advanceUntilIdle()

        assertEquals(R.string.pro_purchase_pending, viewModel.state.message)
        viewModel.onMessageShown()
        assertNull(viewModel.state.message)
    }

    @Test
    fun `a failed purchase can be tried again`() = runTest {
        repository.purchaseOutcome = PurchaseOutcome.FAILED
        val viewModel = ProViewModel(repository)
        advanceUntilIdle()

        viewModel.onPurchaseClick()
        advanceUntilIdle()

        assertEquals(R.string.pro_purchase_failed, viewModel.state.message)
        assertTrue(viewModel.state.canPurchase)
    }
}
