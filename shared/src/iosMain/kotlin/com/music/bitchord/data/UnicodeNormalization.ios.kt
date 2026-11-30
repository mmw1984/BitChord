package com.music.bitchord.data

import platform.Foundation.NSString
import platform.Foundation.decomposedStringWithCanonicalMapping

internal actual fun normalizeNfd(text: String): String =
    (text as NSString).decomposedStringWithCanonicalMapping
