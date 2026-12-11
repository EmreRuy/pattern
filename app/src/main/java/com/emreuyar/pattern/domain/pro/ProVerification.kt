package com.emreuyar.pattern.domain.pro

import com.emreuyar.pattern.domain.model.ProAccess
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
     * Minutes the clock may read earlier than the last check without counting as set back, since
     * the device corrects its clock by itself, usually by seconds.
     */
    const val CLOCK_CORRECTION_MINUTES = 5L

    /**
     * The access that holds at [now], when the store last confirmed [access] at [verifiedAt]:
     * a lifetime purchase always, a subscription up to and including [SUBSCRIPTION_OFFLINE_DAYS]
     * days later. A clock that reads more than [CLOCK_CORRECTION_MINUTES] earlier than [verifiedAt]
     * has been set back, which could make the days last forever, so the subscription does not hold either.
     */
    fun accessAt(access: ProAccess, verifiedAt: Instant?, now: Instant): ProAccess = when (access) {
        ProAccess.FREE, ProAccess.LIFETIME -> access
        ProAccess.SUBSCRIPTION -> if (verifiedAt != null && now.isWithinDaysOf(verifiedAt)) access else ProAccess.FREE
    }

    private fun Instant.isWithinDaysOf(verifiedAt: Instant): Boolean =
        !isBefore(verifiedAt.minus(Duration.ofMinutes(CLOCK_CORRECTION_MINUTES))) &&
            !isAfter(verifiedAt.plus(Duration.ofDays(SUBSCRIPTION_OFFLINE_DAYS)))
}
