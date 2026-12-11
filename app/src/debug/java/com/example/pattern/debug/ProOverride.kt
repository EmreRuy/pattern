package com.example.pattern.debug

/** What the debug build pretends the user has bought, to try Pro and the free version without the store. */
enum class ProOverride {
    /** What the store says. */
    DEFAULT,
    FORCE_FREE,
    FORCE_PRO
}
