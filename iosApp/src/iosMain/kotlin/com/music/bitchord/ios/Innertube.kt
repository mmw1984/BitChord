package com.music.bitchord.ios

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.MoodGenre
import com.music.bitchord.data.model.MoodGenreSection
import com.music.bitchord.data.model.SearchFilter
import com.music.bitchord.data.model.SearchResult
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.shelfLayoutFor
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

object Innertube {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = HttpClient(Darwin) {
        install(ContentNegotiation) { json(json) }
    }
    private var visitorData: String? = null
    var lastDurationMs: Long? = null
        private set

    private suspend fun post(
        endpoint: String,
        clientName: String = "WEB_REMIX",
        clientVersion: String = "1.20250101.01.00",
        clientId: String = "67",
        fields: Map<String, JsonElement>,
    ): JsonObject {
        val body = buildJsonObject {
            put("context", buildJsonObject {
                put("client", buildJsonObject {
                    put("clientName", clientName)
                    put("clientVersion", clientVersion)
                    put("hl", "en")
                    put("gl", "US")
                    visitorData?.let { put("visitorData", it) }
                })
                put("user", buildJsonObject { put("lockedSafetyMode", false) })
                put("request", buildJsonObject { put("useSsl", true) })
            })
            fields.forEach { (key, value) -> put(key, value) }
        }
        val response: JsonObject = client.post("https://music.youtube.com/youtubei/v1/$endpoint?prettyPrint=false&hl=en") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Origin, "https://music.youtube.com")
            header(HttpHeaders.Referrer, "https://music.youtube.com/")
            header("X-YouTube-Client-Name", clientId)
            header("X-YouTube-Client-Version", clientVersion)
            visitorData?.let { header("X-Goog-Visitor-Id", it) }
            header(HttpHeaders.UserAgent, "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_0) AppleWebKit/605.1.15 Safari/605.1.15")
            setBody(body)
        }.body()
        if (visitorData == null) {
            visitorData = response.obj("responseContext")?.str("visitorData")
        }
        return response
    }

    suspend fun home(): List<HomeShelf> {
        val response = post("browse", fields = mapOf("browseId" to JsonPrimitive("FEmusic_home")))
        return response.objects("musicCarouselShelfRenderer")
            .mapNotNull(::homeShelfFromRenderer)
            .filter { it.items.isNotEmpty() }
    }

    suspend fun explore(): List<MoodGenreSection> {
        val response = post("browse", fields = mapOf("browseId" to JsonPrimitive("FEmusic_explore")))
        val items = response.objects("musicNavigationButtonRenderer")
            .mapNotNull { renderer ->
                val endpoint = renderer.obj("clickCommand")?.obj("browseEndpoint") ?: return@mapNotNull null
                val browseId = endpoint.str("browseId") ?: return@mapNotNull null
                val title = renderer.obj("buttonText")?.runsText().orEmpty()
                if (title.isBlank()) return@mapNotNull null
                MoodGenre(
                    title = title,
                    browseId = browseId,
                    params = endpoint.str("params"),
                    stripeColor = renderer.obj("solid")?.long("leftStripeColor"),
                )
            }
            .distinctBy { it.browseId to it.params }
        return if (items.isEmpty()) emptyList() else listOf(MoodGenreSection("Moods & genres", items))
    }

    suspend fun search(query: String): List<Song> = searchSongs(query, SearchFilter.SONGS)

    suspend fun searchSongs(query: String, filter: SearchFilter): List<Song> {
        val fields = mutableMapOf<String, JsonElement>("query" to JsonPrimitive(query))
        filter.params?.let { fields["params"] = JsonPrimitive(it) }
        val response = post("search", fields = fields)
        return response.objects("musicResponsiveListItemRenderer")
            .mapNotNull(::songFromRenderer)
            .distinctBy { it.videoId }
    }

    suspend fun searchResults(query: String, filter: SearchFilter): List<SearchResult> =
        searchSongs(query, filter).map(SearchResult::Track)

    suspend fun streamUrl(videoId: String): String? {
        val playbackContext = buildJsonObject {
            put("contentPlaybackContext", buildJsonObject { put("html5Preference", "HTML5_PREF_WANTS") })
        }
        val response = post(
            "player",
            clientName = "ANDROID",
            clientVersion = "20.10.38",
            clientId = "32",
            fields = mapOf(
                "videoId" to JsonPrimitive(videoId),
                "contentCheckOk" to JsonPrimitive(true),
                "racyCheckOk" to JsonPrimitive(true),
                "playbackContext" to playbackContext,
            ),
        )
        val formats = response.obj("streamingData")?.arr("adaptiveFormats") ?: return null
        return formats.mapNotNull { (it as? JsonObject) }
            .filter { it.str("mimeType")?.startsWith("audio/mp4") == true && it.str("url") != null }
            .maxByOrNull { it.num("bitrate") }
            ?.str("url")
    }
}

private fun songFromRenderer(renderer: JsonObject): Song? {
    val videoId = renderer.firstString("videoId") ?: return null
    val columns = renderer.arr("flexColumns") ?: return null
    val first = (columns.firstOrNull() as? JsonObject)
        ?.obj("musicResponsiveListItemFlexColumnRenderer") ?: return null
    val title = first.obj("text")?.runsText().orEmpty()
    if (title.isBlank()) return null
    val second = (columns.getOrNull(1) as? JsonObject)
        ?.obj("musicResponsiveListItemFlexColumnRenderer")
    val parts = second?.obj("text")?.arr("runs")?.mapNotNull { (it as? JsonObject)?.str("text") }
        ?.filter { it.isNotBlank() && it != "•" }.orEmpty()
    val artist = parts.firstOrNull { it !in setOf("Song", "Video", "Episode", "Single", "Album", "Playlist") } ?: "Unknown artist"
    val duration = parts.lastOrNull { part -> part.matches(Regex("\\d+(?::\\d{2})+")) }
    return Song(
        videoId = videoId,
        title = title,
        artist = artist,
        thumbnailUrl = renderer.bestThumbnail(),
        durationText = duration,
    )
}


private fun homeShelfFromRenderer(renderer: JsonObject): HomeShelf? {
    val header = renderer.obj("header")?.obj("musicCarouselShelfBasicHeaderRenderer")
    val title = header?.obj("title")?.runsText().orEmpty()
    if (title.isBlank()) return null
    val contents = renderer.arr("contents") ?: return null
    var fromList = false
    val items = contents.mapNotNull { child ->
        val obj = child as? JsonObject ?: return@mapNotNull null
        obj.obj("musicTwoRowItemRenderer")?.let(::shelfItemFromTwoRow)
            ?: obj.obj("musicResponsiveListItemRenderer")?.let { item ->
                fromList = true
                songFromRenderer(item)?.let { song ->
                    ShelfItem(
                        title = song.title,
                        subtitle = song.artist,
                        thumbnailUrl = song.thumbnailUrl,
                        videoId = song.videoId,
                        browseId = null,
                        isVideo = song.isVideo,
                    )
                }
            }
    }
    return HomeShelf(
        title = title,
        items = items,
        layout = shelfLayoutFor(title, items, fromList),
    )
}

private fun shelfItemFromTwoRow(renderer: JsonObject): ShelfItem? {
    val title = renderer.obj("title")?.runsText().orEmpty()
    if (title.isBlank()) return null
    val subtitleRuns = renderer.obj("subtitle")?.arr("runs").orEmpty()
    val subtitle = subtitleRuns.mapNotNull { (it as? JsonObject)?.str("text") }
        .joinToString("")
        .replace(" • ", " • ")
        .trim()
    val endpoint = renderer.obj("navigationEndpoint")
    val browse = endpoint?.obj("browseEndpoint")
    val watch = endpoint?.obj("watchEndpoint")
    val aspect = renderer.str("aspectRatio").orEmpty()
    return ShelfItem(
        title = title,
        subtitle = subtitle,
        thumbnailUrl = renderer.bestThumbnail(),
        videoId = watch?.str("videoId"),
        browseId = browse?.str("browseId"),
        isVideo = aspect.contains("16X9") || aspect.contains("WIDESCREEN", ignoreCase = true),
    )
}

private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject
private fun JsonObject.arr(key: String): JsonArray? = this[key] as? JsonArray
private fun JsonObject.str(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull
private fun JsonObject.long(key: String): Long? = (this[key] as? JsonPrimitive)?.longOrNull
private fun JsonObject.num(key: String): Int = (this[key] as? JsonPrimitive)?.intOrNull ?: 0
private fun JsonObject.runsText(): String = arr("runs")?.mapNotNull { (it as? JsonObject)?.str("text") }?.joinToString("").orEmpty()

private fun JsonObject.objects(named: String): List<JsonObject> {
    val found = mutableListOf<JsonObject>()
    fun walk(value: JsonElement) {
        when (value) {
            is JsonObject -> {
                (value[named] as? JsonObject)?.let(found::add)
                value.values.forEach(::walk)
            }
            is JsonArray -> value.forEach(::walk)
            else -> Unit
        }
    }
    walk(this)
    return found
}

private fun JsonObject.firstString(named: String): String? {
    (this[named] as? JsonPrimitive)?.contentOrNull?.let { return it }
    for (value in values) {
        when (value) {
            is JsonObject -> value.firstString(named)?.let { return it }
            is JsonArray -> for (child in value) (child as? JsonObject)?.firstString(named)?.let { return it }
            else -> Unit
        }
    }
    return null
}

private fun JsonObject.bestThumbnail(): String? {
    var bestUrl: String? = null
    var bestArea = -1
    fun walk(value: JsonElement) {
        when (value) {
            is JsonObject -> {
                val url = value.str("url")
                val width = value.num("width")
                val height = value.num("height")
                if (url != null && width * height > bestArea) {
                    bestArea = width * height
                    bestUrl = url
                }
                value.values.forEach(::walk)
            }
            is JsonArray -> value.forEach(::walk)
            else -> Unit
        }
    }
    walk(this)
    return bestUrl?.let { if (it.startsWith("//")) "https:$it" else it }
}
