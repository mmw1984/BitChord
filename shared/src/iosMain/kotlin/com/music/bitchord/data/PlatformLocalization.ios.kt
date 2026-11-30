package com.music.bitchord.data

import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleLanguageCode

internal actual fun platformLanguageName(code: String, displayTag: String): String? {
    val locale = NSLocale(localeIdentifier = displayTag.replace('-', '_'))
    return locale.displayNameForKey(NSLocaleLanguageCode, code)
}
