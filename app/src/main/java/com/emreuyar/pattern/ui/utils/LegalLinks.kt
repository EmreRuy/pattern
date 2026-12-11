package com.emreuyar.pattern.ui.utils

import com.emreuyar.pattern.BuildConfig

/**
 * Where the privacy policy and the terms are published, linked from the Pro page and the settings.
 * Set in gradle.properties; null while not set, which only a debug build allows.
 */
object LegalLinks {
    val privacyPolicy: String? = BuildConfig.PRIVACY_POLICY_URL.ifBlank { null }
    val terms: String? = BuildConfig.TERMS_URL.ifBlank { null }
}
