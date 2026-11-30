package com.music.bitchord.ios

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.music.bitchord.data.canvas.CanvasArtwork
import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.data.lyrics.LyricsSource
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.settings.AudioQuality
import com.music.bitchord.data.settings.LastPlayerScreen
import com.music.bitchord.data.settings.SmartAnalysis
import com.music.bitchord.data.settings.TransitionWindow
import com.music.bitchord.ui.player.AudioOutputDevice
import com.music.bitchord.ui.player.AudioOutputKind
import com.music.bitchord.ui.player.CanvasVideoSpec
import com.music.bitchord.ui.player.LyricsRomanizationResult
import com.music.bitchord.ui.player.LyricsTranslationResult
import com.music.bitchord.ui.player.OutputFormatUi
import com.music.bitchord.ui.player.PartyUi
import com.music.bitchord.ui.player.PlayerHost
import com.music.bitchord.ui.player.PlayerSettingsSource
import com.music.bitchord.ui.player.SystemVolume
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private object IosPlayerSettings : PlayerSettingsSource {
    override val animatedCanvas = MutableStateFlow(false)
    override val audioQualityCellular = MutableStateFlow(AudioQuality.MEDIUM)
    override val audioQualityWifi = MutableStateFlow(AudioQuality.MEDIUM)
    override val canvasOverCellular = MutableStateFlow(false)
    override val fullBleedArtwork = MutableStateFlow(true)
    override val hideSongStatus = MutableStateFlow(false)
    override val hideVolumeBar = MutableStateFlow(false)
    override val lastPlayerScreen = MutableStateFlow(LastPlayerScreen.MAIN)
    override val legacyMeshGradient = MutableStateFlow(false)
    override val lyricsBlur = MutableStateFlow(true)
    override val lyricsOffsetMs = MutableStateFlow(0)
    override val lyricsSourceOrder = MutableStateFlow<List<LyricsSource>>(emptyList())
    override val meteredConnection = MutableStateFlow<Boolean?>(null)
    override val preferUsbDac = MutableStateFlow(false)
    override val prioritizeSpotifyCanvas = MutableStateFlow(false)
    override val reduceAnimation = MutableStateFlow(false)
    override val reduceDynamicBlur = MutableStateFlow(false)
    override val showNerdStats = MutableStateFlow(false)
    override val smartAnalysis = MutableStateFlow(SmartAnalysis())
    override val smartFadeEnabled = MutableStateFlow(false)
    override val smartMixInProgress = MutableStateFlow(false)
    override val smartMixBlend = MutableStateFlow<com.music.bitchord.data.settings.MixBlend?>(null)
    override val smartTransitionWindow = MutableStateFlow<TransitionWindow?>(null)
    override val spotifyCanvasAutoHide = MutableStateFlow(false)
    override val syncedLyrics = MutableStateFlow(true)
    override val translationLanguage = MutableStateFlow("en")
    override val versionAlignmentInProgress = MutableStateFlow(false)

    override fun setLastPlayerScreen(value: LastPlayerScreen) {
        lastPlayerScreen.value = value
    }

    override fun setLyricsOffsetMs(value: Int) {
        lyricsOffsetMs.value = value
    }
}

private object IosSystemVolume : SystemVolume {
    override val level: StateFlow<Float> = MutableStateFlow(0.7f)
    override fun set(level: Float) = Unit
    override fun refresh() = Unit
}

class IosPlayerHost : PlayerHost {
    override val settings: PlayerSettingsSource = IosPlayerSettings
    override fun cachedCanvas(song: Song): CanvasArtwork? = null
    override suspend fun canvasFor(song: Song): CanvasArtwork? = null
    @Composable
    override fun CanvasVideo(spec: CanvasVideoSpec, modifier: Modifier) = Unit
    @Composable
    override fun rememberRemoteArtworkUrl(song: Song?): String? = song?.thumbnailUrl
    override val volume: SystemVolume = IosSystemVolume
    @Composable
    override fun rememberAudioOutputs(): List<AudioOutputDevice> = listOf(
        AudioOutputDevice(id = 0, name = "iPhone", kind = AudioOutputKind.PHONE, isActive = true),
    )
    @Composable
    override fun rememberOutputPicker(onOpen: () -> Unit): () -> Unit = onOpen
    override fun selectAudioOutput(id: Int?) = Unit
    override val outputFormat: StateFlow<OutputFormatUi> = MutableStateFlow(OutputFormatUi())
    override val party: StateFlow<PartyUi> = MutableStateFlow(PartyUi())
    override suspend fun translateLyrics(
        trackId: String,
        lines: List<LyricLine>,
        targetLanguageTag: String,
    ): LyricsTranslationResult = LyricsTranslationResult.Unavailable
    override suspend fun romanizeLyrics(
        trackId: String,
        lines: List<LyricLine>,
        targetLanguageTag: String,
    ): LyricsRomanizationResult = LyricsRomanizationResult.Unavailable
    override fun showMessage(message: String) = Unit
    @Composable
    override fun AudioPipelineDialog(hazeState: HazeState, isPlaying: Boolean, onDismiss: () -> Unit) = Unit
}
