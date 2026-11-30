package com.music.bitchord.desktop

/** Which desktop this is running on. */
internal object DesktopPlatform {
    private val name: String = System.getProperty("os.name").orEmpty()
    val isWindows: Boolean = name.startsWith("Windows", ignoreCase = true)
    val isLinux: Boolean = name.contains("linux", ignoreCase = true)
    val isMac: Boolean = name.contains("mac", ignoreCase = true)

    /** Conventional per-user application-data directory for the running desktop. */
    fun dataHome(): java.nio.file.Path {
        val home = java.nio.file.Path.of(System.getProperty("user.home"))
        return when {
            isWindows -> System.getenv("LOCALAPPDATA")?.takeIf(String::isNotBlank)?.let(java.nio.file.Path::of)
                ?: home.resolve("AppData/Local")
            isMac -> home.resolve("Library/Application Support")
            else -> System.getenv("XDG_DATA_HOME")?.takeIf(String::isNotBlank)?.let(java.nio.file.Path::of)
                ?: home.resolve(".local/share")
        }
    }

    /** Conventional per-user cache directory for the running desktop. */
    fun cacheHome(): java.nio.file.Path {
        val home = java.nio.file.Path.of(System.getProperty("user.home"))
        return when {
            isWindows -> System.getenv("LOCALAPPDATA")?.takeIf(String::isNotBlank)?.let(java.nio.file.Path::of)
                ?: home.resolve("AppData/Local")
            isMac -> home.resolve("Library/Caches")
            else -> System.getenv("XDG_CACHE_HOME")?.takeIf(String::isNotBlank)?.let(java.nio.file.Path::of)
                ?: home.resolve(".cache")
        }
    }

    /** Conventional per-user state/log directory for the running desktop. */
    fun stateHome(): java.nio.file.Path {
        val home = java.nio.file.Path.of(System.getProperty("user.home"))
        return when {
            isWindows -> System.getenv("LOCALAPPDATA")?.takeIf(String::isNotBlank)?.let(java.nio.file.Path::of)
                ?: home.resolve("AppData/Local")
            isMac -> home.resolve("Library/Logs")
            else -> System.getenv("XDG_STATE_HOME")?.takeIf(String::isNotBlank)?.let(java.nio.file.Path::of)
                ?: home.resolve(".local/state")
        }
    }
}
