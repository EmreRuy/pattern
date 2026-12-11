package com.example.pattern.data.billing

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.pattern.domain.model.ProAccess
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class ProAccessStoreTest {

    @TempDir
    lateinit var directory: File

    private fun TestScope.store() = ProAccessStore(
        PreferenceDataStoreFactory.create(scope = backgroundScope) { directory.resolve("pro_access.preferences_pb") }
    )

    @Test
    fun `nothing stored is free`() = runTest {
        assertEquals(ProAccess.FREE, store().access.first())
    }

    @Test
    fun `a single purchase never takes away access`() = runTest {
        val store = store()
        store.save(ProAccess.LIFETIME)

        store.grant(ProAccess.SUBSCRIPTION)

        assertEquals(ProAccess.LIFETIME, store.access.first())
    }

    @Test
    fun `the full list of purchases replaces the access`() = runTest {
        val store = store()
        store.grant(ProAccess.SUBSCRIPTION)

        store.save(ProAccess.FREE)

        assertEquals(ProAccess.FREE, store.access.first())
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
