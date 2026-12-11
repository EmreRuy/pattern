package com.example.pattern.data.billing

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.pattern.di.ApplicationScope
import com.example.pattern.domain.repository.ProRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Asks the store for the user's purchases each time the app comes to the foreground, as Google Play
 * recommends: it unlocks purchases made elsewhere, confirms those left unconfirmed and notices
 * refunds and ended subscriptions. Observes the lifecycle of the whole process.
 */
@Singleton
class ProAccessRefresher @Inject constructor(
    private val proRepository: ProRepository,
    @param:ApplicationScope private val applicationScope: CoroutineScope
) : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) {
        applicationScope.launch { proRepository.restorePurchases() }
    }
}
