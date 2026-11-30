package com.music.bitchord.ios

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeUIViewController
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.LibraryPage
import com.music.bitchord.data.model.MoodGenreSection
import com.music.bitchord.data.model.SearchFilter
import com.music.bitchord.data.model.SearchResult
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.UiState
import com.music.bitchord.data.settings.LibrarySort
import com.music.bitchord.data.settings.LibraryViewType
import com.music.bitchord.data.model.LikeStatus
import com.music.bitchord.playback.PlaybackPosition
import com.music.bitchord.ui.player.NowPlayingScreen
import com.music.bitchord.ui.player.PlayerPlatform
import com.music.bitchord.ui.player.RepeatModes
import com.music.bitchord.ui.AppUi
import com.music.bitchord.ui.AppUiHost
import com.music.bitchord.ui.components.optimizedHazeEffect
import com.music.bitchord.ui.screens.ExploreScreen
import com.music.bitchord.ui.screens.HomeScreen
import com.music.bitchord.ui.screens.LibraryScreen
import com.music.bitchord.ui.screens.SearchScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource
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

private enum class IosTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Rounded.Home),
    Explore("Explore", Icons.Rounded.Explore),
    Library("Library", Icons.Rounded.LibraryMusic),
    Search("Search", Icons.Rounded.Search),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IosBitChordApp() {
    remember { AppUi.install(IosAppUiHost()) }
    remember { PlayerPlatform.install(IosPlayerHost()) }
    val scope = rememberCoroutineScope()
    val safeInsets = WindowInsets.safeDrawing.asPaddingValues()
    val topInset = safeInsets.calculateTopPadding()
    val bottomInset = safeInsets.calculateBottomPadding()
    val feedPadding = PaddingValues(
        top = topInset + 8.dp,
        bottom = 128.dp + bottomInset,
    )
    var selectedTab by remember { mutableStateOf(IosTab.Home) }

    var homeState by remember { mutableStateOf<UiState<List<HomeShelf>>>(UiState.Loading) }
    val homeListState = rememberLazyListState()
    val homePull = rememberPullToRefreshState()

    var exploreState by remember { mutableStateOf<UiState<List<MoodGenreSection>>>(UiState.Loading) }
    val exploreListState = rememberLazyListState()
    val explorePull = rememberPullToRefreshState()
    val libraryListState = rememberLazyListState()
    val libraryPull = rememberPullToRefreshState()

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(SearchFilter.ALL) }
    var searchResults by remember { mutableStateOf<UiState<List<SearchResult>>?>(null) }
    val searchListState = rememberLazyListState()
    var searchFocusRequested by remember { mutableStateOf(false) }

    val current by IosPlayer.current.collectAsState()
    val playing by IosPlayer.playing.collectAsState()
    val loading by IosPlayer.loading.collectAsState()
    val queue by IosPlayer.queue.collectAsState()
    val queueIndex by IosPlayer.queueIndex.collectAsState()
    val shuffleEnabled by IosPlayer.shuffleEnabled.collectAsState()
    val repeatMode by IosPlayer.repeatMode.collectAsState()
    val durationMs by IosPlayer.durationMs.collectAsState()
    var fullPlayerOpen by remember { mutableStateOf(false) }
    val playbackPosition = remember { PlaybackPosition() }
    val navHaze = remember { HazeState() }

    LaunchedEffect(current?.videoId, playing) {
        while (true) {
            IosPlayer.refreshDuration()
            playbackPosition.report(IosPlayer.positionMs(), isPlaying = playing)
            delay(500)
        }
    }

    suspend fun loadHome() {
        homeState = UiState.Loading
        homeState = try {
            UiState.Success(Innertube.home())
        } catch (error: Throwable) {
            UiState.Error(error.message ?: "Could not load Home")
        }
    }

    suspend fun loadExplore() {
        exploreState = UiState.Loading
        exploreState = try {
            UiState.Success(Innertube.explore())
        } catch (error: Throwable) {
            UiState.Error(error.message ?: "Could not load Explore")
        }
    }

    LaunchedEffect(Unit) {
        loadHome()
        loadExplore()
    }

    LaunchedEffect(query, filter) {
        if (query.isBlank()) {
            searchResults = null
        } else {
            delay(450)
            searchResults = UiState.Loading
            searchResults = try {
                UiState.Success(Innertube.searchResults(query, filter))
            } catch (error: Throwable) {
                UiState.Error(error.message ?: "Search failed")
            }
        }
    }

    fun play(song: Song) {
        scope.launch { IosPlayer.play(song) }
    }

    IosBitChordTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                when (selectedTab) {
                    IosTab.Home -> HomeScreen(
                        state = homeState,
                        listState = homeListState,
                        onItemClick = { item, shelfTitle ->
                            item.videoId?.let { videoId ->
                                play(
                                    Song(
                                        videoId = videoId,
                                        title = item.title,
                                        artist = item.subtitle.substringBefore(" • "),
                                        thumbnailUrl = item.thumbnailUrl,
                                        isVideo = item.isVideo,
                                    ),
                                )
                            }
                        },
                        onRetry = { scope.launch { loadHome() } },
                        refreshing = homeState is UiState.Loading,
                        onRefresh = { scope.launch { loadHome() } },
                        pullState = homePull,
                        contentPadding = feedPadding,
                        modifier = Modifier.hazeSource(navHaze),
                        title = "Listen Now",
                        signedIn = true,
                        currentSong = current,
                        isPlaying = playing,
                    )

                    IosTab.Search -> SearchScreen(
                        query = query,
                        onQueryChange = { query = it },
                        filter = filter,
                        currentSong = current,
                        isPlaying = playing,
                        onFilterChange = { filter = it },
                        results = searchResults,
                        loadingMore = false,
                        onLoadMore = {},
                        listState = searchListState,
                        scrollResetTrigger = 0,
                        focusRequested = searchFocusRequested,
                        onFocusHandled = { searchFocusRequested = false },
                        onSongClick = { songs, index -> scope.launch { IosPlayer.playQueue(songs, index) } },
                        onSongLongPress = {},
                        onSongSwipe = {},
                        onTopResultPlay = ::play,
                        onTopResultPlaylist = {},
                        onBrowseClick = {},
                        history = emptyList(),
                        suggestions = emptyList(),
                        typeaheadResults = emptyList(),
                        onSubmit = {},
                        onSuggestionClick = { query = it },
                        onHistoryClick = {},
                        onHistoryRemove = {},
                        onHistoryClear = {},
                        contentPadding = feedPadding,
                        topPadding = topInset + 8.dp,
                        modifier = Modifier.hazeSource(navHaze),
                    )

                    IosTab.Explore -> ExploreScreen(
                        state = exploreState,
                        listState = exploreListState,
                        onCategoryClick = {},
                        onRetry = { scope.launch { loadExplore() } },
                        refreshing = exploreState is UiState.Loading,
                        onRefresh = { scope.launch { loadExplore() } },
                        pullState = explorePull,
                        contentPadding = feedPadding,
                        modifier = Modifier.hazeSource(navHaze),
                    )

                    IosTab.Library -> LibraryScreen(
                        signedIn = false,
                        state = UiState.Error("Sign in to view your library"),
                        listState = libraryListState,
                        onShelfItemClick = {},
                        onShelfItemLongPress = {},
                        onNewPlaylist = {},
                        onShowAll = {},
                        replay = {},
                        onSignIn = {},
                        onRetry = {},
                        refreshing = false,
                        onRefresh = {},
                        pullState = libraryPull,
                        contentPadding = feedPadding,
                        links = emptyList(),
                        deviceItems = emptyList(),
                        modifier = Modifier.hazeSource(navHaze),
                    )
                }

                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        
                        .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp + bottomInset),
                ) {
                    current?.let { song ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                                .optimizedHazeEffect(navHaze, HazeStyle(backgroundColor = Color.Black.copy(alpha = 0.24f), tints = listOf(HazeTint(Color.White.copy(alpha = 0.10f))), blurRadius = 28.dp, noiseFactor = 0f, fallbackTint = HazeTint(Color.Black.copy(alpha = 0.35f))))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
                                .clickable { fullPlayerOpen = true }
                                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp + bottomInset),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = song.thumbnailUrl,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface),
                                contentScale = ContentScale.Crop,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                                Text(song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (loading) {
                                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else {
                                IconButton(onClick = { IosPlayer.toggle() }) {
                                    Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                                }
                            }
                            IconButton(onClick = { IosPlayer.next() }) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = null)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).optimizedHazeEffect(navHaze, HazeStyle(backgroundColor = Color.Black.copy(alpha = 0.22f), tints = listOf(HazeTint(Color.White.copy(alpha = 0.09f))), blurRadius = 30.dp, noiseFactor = 0f, fallbackTint = HazeTint(Color.Black.copy(alpha = 0.34f)))).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(32.dp)), horizontalArrangement = Arrangement.SpaceEvenly) {
                        IosTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            Column(
                                Modifier.weight(1f).clickable {
                                    selectedTab = tab
                                    if (tab == IosTab.Search) searchFocusRequested = true
                                }.padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    tab.label,
                                    color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }

                current?.takeIf { fullPlayerOpen }?.let { song ->
                    NowPlayingScreen(
                        song = song,
                        isPlaying = playing,
                        isLoading = loading,
                        position = playbackPosition,
                        durationMs = durationMs,
                        audioVersionSwitching = false,
                        qualityUpgraded = false,
                        queue = queue,
                        queueIndex = queueIndex,
                        hasPrevious = queueIndex > 0,
                        hasNext = queueIndex + 1 < queue.size,
                        repeatMode = repeatMode,
                        shuffleEnabled = shuffleEnabled,
                        autoplayEnabled = false,
                        signedIn = true,
                        accountName = null,
                        likeStatus = LikeStatus.INDIFFERENT,
                        onToggleLike = {},
                        onPlayPause = { IosPlayer.toggle() },
                        onNext = { IosPlayer.next() },
                        onPrevious = { IosPlayer.previous() },
                        onBlockedControl = {},
                        onSeek = { IosPlayer.seekTo(it) },
                        onSeekFraction = { fraction ->
                            if (durationMs > 0) IosPlayer.seekTo((fraction * durationMs).toLong())
                        },
                        onToggleShuffle = { IosPlayer.toggleShuffle() },
                        onCycleRepeat = { IosPlayer.cycleRepeat() },
                        onToggleAutoplay = {},
                        onJumpTo = { index -> scope.launch { IosPlayer.playQueue(queue, index) } },
                        onRemoveFromQueue = {},
                        onMoveInQueue = { _, _ -> },
                        onClearQueue = {},
                        onOpenMenu = {},
                        onOpenAlbum = {},
                        onOpenArtist = { _, _ -> },
                        onOpenPlaybackSource = { fullPlayerOpen = false },
                        onListenTogether = {},
                        lyrics = null,
                        lyricsSource = null,
                        lyricsProviderStates = emptyMap(),
                        onSelectLyricsProvider = {},
                        lyricsUnavailable = false,
                        lyricsOffsetOpen = false,
                        onDismissLyricsOffset = {},
                        windowWidth = maxWidth,
                        windowHeight = maxHeight,
                    )
                }
            }
        }
    }
}

fun MainViewController(): UIViewController = ComposeUIViewController { IosBitChordApp() }
