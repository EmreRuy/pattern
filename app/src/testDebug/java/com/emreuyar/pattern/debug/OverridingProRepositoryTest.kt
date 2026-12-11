package com.emreuyar.pattern.debug

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.emreuyar.pattern.data.repository.ProRepositoryImpl
import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.model.ProPlan
import com.emreuyar.pattern.domain.model.PurchaseOutcome
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.io.File

class OverridingProRepositoryTest {

    @TempDir
    lateinit var directory: File

    private val storeAccess = MutableStateFlow(ProAccess.SUBSCRIPTION)
    private val store = mockk<ProRepositoryImpl> {
        every { access } returns storeAccess
        coEvery { purchase(any()) } returns PurchaseOutcome.CANCELLED
    }

    private fun TestScope.overrideStore() = ProOverrideStore(
        PreferenceDataStoreFactory.create(scope = backgroundScope) { directory.resolve("pro_override.preferences_pb") }
    )

    @ParameterizedTest(name = "{1} with {0} from the store: {2}")
    @CsvSource(
        "SUBSCRIPTION, DEFAULT, SUBSCRIPTION",
        "FREE, DEFAULT, FREE",
        "SUBSCRIPTION, FORCE_FREE, FREE",
        "FREE, FORCE_SUBSCRIPTION, SUBSCRIPTION",
        "LIFETIME, FORCE_SUBSCRIPTION, SUBSCRIPTION",
        "FREE, FORCE_PRO, LIFETIME"
    )
    fun `the override replaces what the store says`(fromStore: ProAccess, override: ProOverride, expected: ProAccess) =
        runTest {
            storeAccess.value = fromStore
            val overrides = overrideStore()
            overrides.set(override)

            assertEquals(expected, OverridingProRepository(store, overrides).access.first())
        }

    @Test
    fun `without an override the store decides`() = runTest {
        assertEquals(ProAccess.SUBSCRIPTION, OverridingProRepository(store, overrideStore()).access.first())
    }

    @Test
    fun `a forced subscription unlocks Pro as a subscription`() = runTest {
        storeAccess.value = ProAccess.FREE
        val overrides = overrideStore().apply { set(ProOverride.FORCE_SUBSCRIPTION) }

        val access = OverridingProRepository(store, overrides).access.first()

        // What the settings show the subscription management for.
        assertEquals(ProAccess.SUBSCRIPTION, access)
        assertEquals(true, access.isPro)
    }

    @Test
    fun `purchases still go to the store`() = runTest {
        val repository = OverridingProRepository(store, overrideStore().apply { set(ProOverride.FORCE_PRO) })

        assertEquals(PurchaseOutcome.CANCELLED, repository.purchase(ProPlan.ANNUAL))
        coVerify { store.purchase(ProPlan.ANNUAL) }
    }
}
