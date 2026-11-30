package com.music.bitchord.ios

import com.music.bitchord.data.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFoundation.play
import platform.AVFoundation.pause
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

    suspend fun play(song: Song) {
        _loading.value = true
        try {
            val url = Innertube.streamUrl(song.videoId) ?: return
            val nsUrl = NSURL.URLWithString(url) ?: return
            val target = AVPlayer(AVPlayerItem(uRL = nsUrl))
            player = target
            target.play()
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
}
