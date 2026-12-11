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
     * a lifetime purchase always, a subscription up to [SUBSCRIPTION_OFFLINE_DAYS] days later.
     */
    fun accessAt(access: ProAccess, verifiedAt: Instant?, now: Instant): ProAccess = when (access) {
        ProAccess.FREE, ProAccess.LIFETIME -> access
        ProAccess.SUBSCRIPTION -> {
            val validUntil = verifiedAt?.plus(Duration.ofDays(SUBSCRIPTION_OFFLINE_DAYS))
            if (validUntil != null && !now.isAfter(validUntil)) access else ProAccess.FREE
        }
    }
}
