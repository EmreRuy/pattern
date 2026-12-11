package com.example.pattern.domain.pro

import com.example.pattern.domain.model.ProAccess
import java.time.Duration
import java.time.Instant

/** How long Pro holds without the store confirming it again, for example offline. */
object ProVerification {

    /**
     * Days a subscription holds after the store last confirmed it. A subscription can end or be
     * refunded at any time, so it does not hold forever without the store.
     */
    const val SUBSCRIPTION_OFFLINE_DAYS = 30L

    /**
     * The access that holds at [now], when the store last confirmed [access] at [verifiedAt]:
     * a lifetime purchase always, a subscription from [verifiedAt] up to and including
     * [SUBSCRIPTION_OFFLINE_DAYS] days later. A clock that reads earlier than [verifiedAt] has been
     * set back, which could make the days last forever, so the subscription does not hold either.
     */
    fun accessAt(access: ProAccess, verifiedAt: Instant?, now: Instant): ProAccess = when (access) {
        ProAccess.FREE, ProAccess.LIFETIME -> access
        ProAccess.SUBSCRIPTION -> if (verifiedAt != null && now.isWithinDaysOf(verifiedAt)) access else ProAccess.FREE
    }

    private fun Instant.isWithinDaysOf(verifiedAt: Instant): Boolean =
        !isBefore(verifiedAt) && !isAfter(verifiedAt.plus(Duration.ofDays(SUBSCRIPTION_OFFLINE_DAYS)))
}
