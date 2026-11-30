package com.music.bitchord.data

/** Unicode NFD normalization, supplied by each platform's unicode runtime. */
internal expect fun normalizeNfd(text: String): String
