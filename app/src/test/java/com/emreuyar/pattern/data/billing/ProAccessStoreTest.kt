package com.emreuyar.pattern.data.billing

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.emreuyar.pattern.domain.model.ProAccess
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.time.Duration
import java.time.Instant

class ProAccessStoreTest {

    @TempDir
    lateinit var directory: File

    private fun TestScope.store() = ProAccessStore(
        PreferenceDataStoreFactory.create(scope = backgroundScope) { directory.resolve("pro_access.preferences_pb") }
    )

    private val monday = Instant.parse("2026-01-05T10:00:00Z")
    private val tuesday = monday.plus(Duration.ofDays(1))

    @Test
    fun `nothing stored is free and never confirmed`() = runTest {
        assertEquals(VerifiedAccess(ProAccess.FREE, verifiedAt = null), store().verifiedAccess.first())
    }

    @Test
    fun `a single purchase never takes away access`() = runTest {
        val store = store()
        store.save(ProAccess.LIFETIME, monday)

        store.grant(ProAccess.SUBSCRIPTION, tuesday)

        assertEquals(VerifiedAccess(ProAccess.LIFETIME, tuesday), store.verifiedAccess.first())
    }

    @Test
    fun `a purchase without access confirms nothing`() = runTest {
        val store = store()
        store.save(ProAccess.SUBSCRIPTION, monday)

        store.grant(ProAccess.FREE, tuesday)

        assertEquals(VerifiedAccess(ProAccess.SUBSCRIPTION, monday), store.verifiedAccess.first())
    }

    @Test
    fun `the full list of purchases replaces the access`() = runTest {
        val store = store()
        store.grant(ProAccess.SUBSCRIPTION, monday)

        store.save(ProAccess.FREE, tuesday)

        assertEquals(VerifiedAccess(ProAccess.FREE, tuesday), store.verifiedAccess.first())
    }
}

class StorePurchaseTest {

    @Test
    fun `only completed purchases give access`() {
        val purchases = listOf(
            StorePurchase(listOf("pattern_pro_lifetime"), StorePurchase.State.PENDING, "a", false),
            StorePurchase(listOf("pattern_pro"), StorePurchase.State.PURCHASED, "b", true),
            StorePurchase(listOf("unknown_product"), StorePurchase.State.PURCHASED, "c", true)
        )

        assertEquals(ProAccess.SUBSCRIPTION, purchases.toAccess())
        assertEquals(ProAccess.FREE, emptyList<StorePurchase>().toAccess())
    }
}
