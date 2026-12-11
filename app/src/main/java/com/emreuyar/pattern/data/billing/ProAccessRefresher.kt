package com.emreuyar.pattern.data.billing

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.emreuyar.pattern.di.ApplicationScope
import com.emreuyar.pattern.domain.repository.ProRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Each time the app comes to the foreground, as Google Play recommends: asks the store for the
 * user's purchases, which unlocks purchases made elsewhere, confirms those left unconfirmed and
 * notices refunds and ended subscriptions; and shows the store's messages about payment problems.
 * Observes the lifecycle of the whole process.
 */
@Singleton
class ProAccessRefresher @Inject constructor(
    private val proRepository: ProRepository,
    @param:ApplicationScope private val applicationScope: CoroutineScope
) : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) {
        applicationScope.launch { proRepository.restorePurchases() }
    }

    /** Not on start: the messages need the activity in the foreground, which is known only once it has resumed. */
    override fun onResume(owner: LifecycleOwner) {
        applicationScope.launch { proRepository.showPaymentIssues() }
    }
}
