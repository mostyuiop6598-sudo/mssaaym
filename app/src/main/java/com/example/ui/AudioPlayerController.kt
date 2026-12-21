package com.example.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AudioPlaybackState(
    val activeSrc: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val error: String? = null,
)

class AudioPlayerController(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun togglePlay(src: String) {
        val current = _state.value
        val player = mediaPlayer
        if (current.activeSrc == src && player != null) {
            if (player.isPlaying) {
                player.pause()
                stopTicker()
                _state.value = current.copy(isPlaying = false, positionMs = player.currentPosition)
            } else {
                player.start()
                startTicker()
                _state.value = current.copy(isPlaying = true, error = null)
            }
            return
        }
        startTrack(src)
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        val clamped = positionMs.coerceIn(0, player.duration.coerceAtLeast(0))
        player.seekTo(clamped)
        _state.value = _state.value.copy(positionMs = clamped)
    }

    private fun startTrack(src: String) {
        stop()
        val assetPath = src.trimStart('/')
        runCatching {
            val afd = context.assets.openFd(assetPath)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                prepare()
                setOnCompletionListener {
                    stopTicker()
                    _state.value = _state.value.copy(isPlaying = false, positionMs = 0)
                    seekTo(0)
                }
                start()
            }
            mediaPlayer = mp
            _state.value = AudioPlaybackState(
                activeSrc = src,
                isPlaying = true,
                positionMs = 0,
                durationMs = mp.duration.coerceAtLeast(0),
            )
            startTicker()
        }.onFailure { err ->
            _state.value = AudioPlaybackState(
                activeSrc = src,
                isPlaying = false,
                error = err.localizedMessage ?: "تعذّر تشغيل الملف الصوتي",
            )
        }
    }

    private fun startTicker() {
        stopTicker()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer ?: break
                if (!mp.isPlaying) break
                _state.value = _state.value.copy(
                    positionMs = mp.currentPosition,
                    durationMs = mp.duration.coerceAtLeast(0),
                )
                delay(250)
            }
        }
    }

    private fun stopTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    fun stop() {
        stopTicker()
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            reset()
            release()
        }
        mediaPlayer = null
        _state.value = AudioPlaybackState()
    }

    fun release() {
        stop()
    }
}

fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "$min:${sec.toString().padStart(2, '0')}"
}
