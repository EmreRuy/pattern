package com.example.pattern.ui.screens.pro

import com.example.pattern.BuildConfig

/** Where the privacy policy and the terms are published; set in gradle.properties. Null while not set. */
internal object LegalLinks {
    val privacyPolicy: String? = BuildConfig.PRIVACY_POLICY_URL.ifBlank { null }
    val terms: String? = BuildConfig.TERMS_URL.ifBlank { null }
}
