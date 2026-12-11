package com.emreuyar.pattern.domain.model

/** The ways to buy Pattern Pro, in the order they are offered. */
enum class ProPlan {
    LIFETIME,
    ANNUAL,
    MONTHLY;

    val isSubscription: Boolean get() = this != LIFETIME
}
