package com.emreuyar.pattern.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.Language
import java.util.Locale

/** The user's locale, for dates and text the user has written. */
@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

/** The locale string resources are resolved in, which is English if the user's is unsupported. */
@Composable
fun resourceLocale(): Locale = Locale.forLanguageTag(stringResource(R.string.language_tag))

/** The language the app is currently displayed in. */
@Composable
fun currentLanguage(): Language = Language.fromCode(stringResource(R.string.language_tag))
