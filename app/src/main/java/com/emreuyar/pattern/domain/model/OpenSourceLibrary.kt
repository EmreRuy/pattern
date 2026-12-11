package com.emreuyar.pattern.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class OpenSourceLibrary(
    val id: String,
    val name: String,
    val version: String?,
    val license: LibraryLicense
)

/** [text] is null if the license may only be read at its [url]. */
@Immutable
data class LibraryLicense(
    val name: String,
    val url: String?,
    val text: String?
)
