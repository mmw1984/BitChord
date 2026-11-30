package com.music.bitchord.ios

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeUIViewController
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.settings.LibrarySort
import com.music.bitchord.data.settings.LibraryViewType
import com.music.bitchord.ui.AppUi
import com.music.bitchord.ui.AppUiHost
import com.music.bitchord.ui.screens.CompactTrackRow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import platform.UIKit.UIViewController

private class IosAppUiHost : AppUiHost {
    override val homeRecentsViewType: StateFlow<LibraryViewType> = MutableStateFlow(LibraryViewType.LIST)
    override fun setHomeRecentsViewType(value: LibraryViewType) = Unit
    override val swipeToPlayNext: StateFlow<Boolean> = MutableStateFlow(false)
    override val pinnedPlaylists: StateFlow<List<String>> = MutableStateFlow(emptyList())
    override val librarySort: StateFlow<LibrarySort> = MutableStateFlow(LibrarySort.DEFAULT)
    @Composable
    override fun downloadedIds(): Set<String> = emptySet()
}

private val bitChordDark = darkColorScheme(
    primary = Color(0xFFE8E8E8),
    background = Color(0xFF0F0F0F),
    surface = Color(0xFF0F0F0F),
    surfaceVariant = Color(0xFF1E1E1E),
    onBackground = Color(0xFFF1F1F1),
    onSurface = Color(0xFFF1F1F1),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IosBitChordApp() {
    remember { AppUi.install(IosAppUiHost()) }
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    val current by IosPlayer.current.collectAsState()
    val playing by IosPlayer.playing.collectAsState()
    val loading by IosPlayer.loading.collectAsState()

    LaunchedEffect(query) {
        if (query.isBlank()) {
            songs = emptyList()
            searching = false
        } else {
            delay(450)
            searching = true
            songs = try { Innertube.search(query) } catch (_: Throwable) { emptyList() }
            searching = false
        }
    }

    MaterialTheme(colorScheme = bitChordDark) {
        Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                Text(
                    "BitChord",
                    modifier = Modifier.padding(top = 12.dp, bottom = 10.dp),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search YouTube Music") },
                    singleLine = true,
                )
                LazyColumn(Modifier.weight(1f).padding(top = 12.dp)) {
                    items(songs, key = { it.videoId }) { song ->
                        CompactTrackRow(
                            title = song.title,
                            subtitle = listOfNotNull(song.artist, song.durationText).joinToString(" • "),
                            thumbnailUrl = song.thumbnailUrl,
                            onClick = { scope.launch { IosPlayer.play(song) } },
                            onLongPress = null,
                            isCurrent = current?.videoId == song.videoId,
                            isPlaying = current?.videoId == song.videoId && playing,
                            isVideo = song.isVideo,
                        )
                    }
                    if (searching) {
                        item {
                            Row(Modifier.fillMaxWidth().padding(18.dp)) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
                current?.let { song ->
                    Row(
                        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { IosPlayer.toggle() }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(song.title, maxLines = 1, fontWeight = FontWeight.SemiBold)
                            Text(song.artist, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(if (loading) "Loading" else if (playing) "Pause" else "Play")
                    }
                }
            }
        }
    }
}

fun MainViewController(): UIViewController = ComposeUIViewController { IosBitChordApp() }
