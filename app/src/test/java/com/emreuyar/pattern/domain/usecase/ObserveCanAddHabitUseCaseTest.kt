package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.pro.FreeTier
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.testing.FakeProRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class ObserveCanAddHabitUseCaseTest {

    private val habitCount = MutableStateFlow(0)
    private val habitRepository = mockk<HabitRepository> {
        every { getHabitCountStream() } returns habitCount
    }

    @ParameterizedTest(name = "{0} with {1} habits: {2}")
    @CsvSource(
        "FREE, 0, true",
        "FREE, 4, true",
        "FREE, 5, false",
        // Habits kept from an ended subscription.
        "FREE, 9, false",
        "SUBSCRIPTION, 5, true",
        "LIFETIME, 50, true"
    )
    fun `habits can be added up to the free tier without Pro`(access: ProAccess, count: Int, canAdd: Boolean) = runTest {
        habitCount.value = count
        val observe = ObserveCanAddHabitUseCase(habitRepository, FakeProRepository(access))

        assertEquals(canAdd, observe().first())
    }

    @Test
    fun `the free tier holds five habits`() = assertEquals(5, FreeTier.MAX_HABITS)

    @Test
    fun `an ended subscription keeps the habits and only blocks adding`() = runTest {
        habitCount.value = 8
        val proRepository = FakeProRepository(ProAccess.SUBSCRIPTION)
        val observe = ObserveCanAddHabitUseCase(habitRepository, proRepository)
        assertEquals(true, observe().first())

        proRepository.access.value = ProAccess.FREE

        assertEquals(false, observe().first())
        assertEquals(8, habitCount.value)
    }
}
