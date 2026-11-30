package com.music.bitchord.data

import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.localeIdentifier

internal actual fun systemLanguageTag(): String =
    NSLocale.currentLocale.localeIdentifier.replace('_', '-')
