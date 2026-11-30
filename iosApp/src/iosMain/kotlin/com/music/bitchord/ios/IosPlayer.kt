package com.music.bitchord.ios

import com.music.bitchord.data.model.Song
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.addPeriodicTimeObserverForInterval
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.seekToTime
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL

@OptIn(ExperimentalForeignApi::class)
object IosPlayer {
    private var player: AVPlayer? = null
    private val _current = MutableStateFlow<Song?>(null)
    val current: StateFlow<Song?> = _current
    private val _playing = MutableStateFlow(false)
    val playing: StateFlow<Boolean> = _playing
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading
    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    val queue: StateFlow<List<Song>> = _queue
    private val _queueIndex = MutableStateFlow(0)
    val queueIndex: StateFlow<Int> = _queueIndex
    private val _shuffleEnabled = MutableStateFlow(false)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled
    private val _repeatMode = MutableStateFlow(0)
    val repeatMode: StateFlow<Int> = _repeatMode
    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs
    private val _positionMs = MutableStateFlow(0L)
    val positionMsFlow: StateFlow<Long> = _positionMs

    suspend fun play(song: Song) = playQueue(listOf(song), 0)

    suspend fun playQueue(songs: List<Song>, index: Int) {
        val song = songs.getOrNull(index) ?: return
        _queue.value = songs
        _queueIndex.value = index
        _loading.value = true
        try {
            val url = Innertube.streamUrl(song.videoId) ?: return
            val nsUrl = NSURL.URLWithString(url) ?: return
            val target = AVPlayer(AVPlayerItem(uRL = nsUrl))
            player = target
            target.play()
            _positionMs.value = 0
            _durationMs.value = Innertube.lastDurationMs ?: 0
            target.addPeriodicTimeObserverForInterval(
                interval = CMTimeMakeWithSeconds(0.5, 600),
                queue = null,
                usingBlock = { time ->
                    val seconds = CMTimeGetSeconds(time)
                    if (!seconds.isNaN() && !seconds.isInfinite()) {
                        _positionMs.value = (seconds * 1000).toLong()
                    }
                },
            )
            _current.value = song
            _playing.value = true
        } finally {
            _loading.value = false
        }
    }

    fun toggle() {
        val target = player ?: return
        if (_playing.value) {
            target.pause()
            _playing.value = false
        } else {
            target.play()
            _playing.value = true
        }
    }

    fun next() {
        val index = (_queueIndex.value + 1).takeIf { it < _queue.value.size } ?: return
        MainScope().launch { playQueue(_queue.value, index) }
    }

    fun previous() {
        val index = (_queueIndex.value - 1).takeIf { it >= 0 } ?: return
        MainScope().launch { playQueue(_queue.value, index) }
    }

    fun toggleShuffle() {
        _shuffleEnabled.value = !_shuffleEnabled.value
    }

    fun cycleRepeat() {
        _repeatMode.value = (_repeatMode.value + 1) % 3
    }

    fun positionMs(): Long = _positionMs.value

    fun refreshDuration() = Unit

    fun seekTo(positionMs: Long) {
        player?.seekToTime(CMTimeMakeWithSeconds(positionMs / 1000.0, 600))
    }
}
