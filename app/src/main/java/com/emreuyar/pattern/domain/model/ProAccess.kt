package com.emreuyar.pattern.domain.model

/**
 * What the user has bought. Ordered from the least to the most, so that the greater of two is
 * the one that counts.
 */
enum class ProAccess {
    FREE,
    SUBSCRIPTION,
    LIFETIME;

    val isPro: Boolean get() = this != FREE
}
