package com.music.bitchord.data.lyrics

import java.util.Locale

/** Java-locale convenience overload kept for the existing Android and desktop callers. */
fun translationLanguageName(code: String, inLocale: Locale): String =
    translationLanguageName(code, inLocale.toLanguageTag())
