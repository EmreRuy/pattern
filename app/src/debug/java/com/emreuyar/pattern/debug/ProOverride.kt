package com.emreuyar.pattern.debug

/** What the debug build pretends the user has bought, to try Pro and the free version without the store. */
enum class ProOverride {
    /** What the store says. */
    DEFAULT,
    FORCE_FREE,

    /** Pro as a subscription, for what only subscribers see, such as managing the subscription. */
    FORCE_SUBSCRIPTION,

    /** Pro bought for life. */
    FORCE_PRO
}
