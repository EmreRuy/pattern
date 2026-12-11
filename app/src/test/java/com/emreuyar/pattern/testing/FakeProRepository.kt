package com.emreuyar.pattern.testing

import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.model.ProOffer
import com.emreuyar.pattern.domain.model.ProPlan
import com.emreuyar.pattern.domain.model.PurchaseOutcome
import com.emreuyar.pattern.domain.model.RestoreOutcome
import com.emreuyar.pattern.domain.repository.ProRepository
import kotlinx.coroutines.flow.MutableStateFlow

/** A store that sells [offers] and answers with the outcomes it is given. */
class FakeProRepository(access: ProAccess = ProAccess.FREE) : ProRepository {

    override val access = MutableStateFlow(access)

    var offers: List<ProOffer> = emptyList()
    var purchaseOutcome: PurchaseOutcome = PurchaseOutcome.PURCHASED
    var restoreOutcome: RestoreOutcome = RestoreOutcome.NOTHING_TO_RESTORE

    val purchasedPlans = mutableListOf<ProPlan>()

    override suspend fun getOffers(): List<ProOffer> = offers

    override suspend fun purchase(plan: ProPlan): PurchaseOutcome {
        purchasedPlans += plan
        if (purchaseOutcome == PurchaseOutcome.PURCHASED) {
            access.value = if (plan.isSubscription) ProAccess.SUBSCRIPTION else ProAccess.LIFETIME
        }
        return purchaseOutcome
    }

    override suspend fun restorePurchases(): RestoreOutcome = restoreOutcome

    override suspend fun showPaymentIssues() = Unit
}
