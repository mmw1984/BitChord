package com.music.bitchord.data

/** Platform-localised display name for an ISO language code, or null when unknown. */
internal expect fun platformLanguageName(code: String, displayTag: String): String?
