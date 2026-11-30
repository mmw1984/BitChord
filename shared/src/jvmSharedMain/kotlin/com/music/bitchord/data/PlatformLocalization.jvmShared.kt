package com.music.bitchord.data

import java.util.Locale

internal actual fun platformLanguageName(code: String, displayTag: String): String? =
    Locale.forLanguageTag(code).getDisplayName(Locale.forLanguageTag(displayTag))
