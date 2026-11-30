package com.music.bitchord.ios

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeUIViewController
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.UiState
import com.music.bitchord.data.settings.LibrarySort
import com.music.bitchord.data.settings.LibraryViewType
import com.music.bitchord.ui.AppUi
import com.music.bitchord.ui.AppUiHost
import com.music.bitchord.ui.screens.HomeScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
    MaterialTheme(colorScheme = bitChordDark) {
        Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding(), color = MaterialTheme.colorScheme.background) {
            HomeScreen(
                state = UiState.Success(
                    listOf(
                        HomeShelf(
                            title = "Quick picks",
                            items = listOf(
                                ShelfItem("BitChord", "YouTube Music", null, "dQw4w9WgXcQ", null),
                            ),
                        ),
                    ),
                ),
                listState = rememberLazyListState(),
                onItemClick = { _, _ -> },
                onRetry = {},
                refreshing = false,
                onRefresh = {},
                pullState = rememberPullToRefreshState(),
                contentPadding = PaddingValues(0.dp),
                title = "Home",
                signedIn = false,
            )
        }
    }
}

fun MainViewController(): UIViewController = ComposeUIViewController { IosBitChordApp() }
