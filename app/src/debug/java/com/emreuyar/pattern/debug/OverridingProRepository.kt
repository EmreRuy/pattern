package com.emreuyar.pattern.debug

import com.emreuyar.pattern.data.repository.ProRepositoryImpl
import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.repository.ProRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The store's [ProRepository], with what it says about the access replaced by the [ProOverride].
 * Purchases still go to the store. Only in the debug build.
 */
@Singleton
class OverridingProRepository @Inject constructor(
    private val store: ProRepositoryImpl,
    overrideStore: ProOverrideStore
) : ProRepository by store {

    override val access: Flow<ProAccess> = combine(store.access, overrideStore.override) { access, override ->
        when (override) {
            ProOverride.DEFAULT -> access
            ProOverride.FORCE_FREE -> ProAccess.FREE
            ProOverride.FORCE_SUBSCRIPTION -> ProAccess.SUBSCRIPTION
            // Everything Pro has, with nothing left to manage.
            ProOverride.FORCE_PRO -> ProAccess.LIFETIME
        }
    }
}
