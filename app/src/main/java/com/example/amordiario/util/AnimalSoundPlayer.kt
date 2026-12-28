package com.example.amordiario.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.SystemClock
import com.example.amordiario.data.AnimalSoundCacheRepository
import com.example.amordiario.data.SoundPlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Singleton reusable audio player shared by:
 * - Animal Sounds catalog screen
 * - Quiz mode
 * - CoupleChatScreen interactive sound cards
 * - Jetpack Glance home screen widget
 */
class AnimalSoundPlayer private constructor(context: Context) {

    private val appContext = context.applicationContext
    val cacheRepository: AnimalSoundCacheRepository = AnimalSoundCacheRepository.getInstance(appContext)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var mediaPlayer: MediaPlayer? = null

    private var playJob: Job? = null
    private var progressJob: Job? = null

    private val _playbackState = MutableStateFlow<SoundPlaybackState>(SoundPlaybackState.Idle)
    val playbackState: StateFlow<SoundPlaybackState> = _playbackState.asStateFlow()

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    var volume: Float = 0.9f

    @Volatile
    private var lastTriggerMs: Long = 0L

    @Volatile
    private var lastTriggerId: String = ""

    fun setAudioPrefs(enabled: Boolean, volumeLevel: Float) {
        isMuted = !enabled
        volume = volumeLevel.coerceIn(0f, 1f)
        runCatching {
            val v = if (isMuted) 0f else volume
            mediaPlayer?.setVolume(v, v)
        }
        if (isMuted && _playbackState.value is SoundPlaybackState.Playing) {
            stop()
        }
    }

    fun togglePlay(soundId: String) {
        val normalized = soundId.trim().lowercase()
        val current = _playbackState.value
        if (current is SoundPlaybackState.Playing && current.soundId == normalized) {
            stop()
            return
        }
        play(normalized)
    }

    fun play(soundId: String, ignoreCooldown: Boolean = false) {
        val normalized = soundId.trim().lowercase()
        if (normalized.isBlank()) return
        if (isMuted) {
            _playbackState.value = SoundPlaybackState.Error(normalized, "Silencio global activo")
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (!ignoreCooldown && normalized == lastTriggerId && (now - lastTriggerMs) < 160L) {
            return
        }
        lastTriggerId = normalized
        lastTriggerMs = now

        playJob?.cancel()
        progressJob?.cancel()
        releaseMediaPlayerOnly()

        playJob = scope.launch {
            if (!cacheRepository.isCached(normalized)) {
                _playbackState.value = SoundPlaybackState.Loading(normalized)
            }
            val fileResult = cacheRepository.getOrPrepareAudioFile(normalized)
            val file = fileResult.getOrElse { err ->
                _playbackState.value = SoundPlaybackState.Error(
                    soundId = normalized,
                    message = err.message ?: "No se pudo cargar el audio"
                )
                return@launch
            }
            startMediaPlayer(normalized, file.absolutePath)
        }
    }

    /**
     * Suspend-friendly playback entry point for Glance Widget ActionCallbacks.
     */
    suspend fun playFromWidget(soundId: String, maxDurationMs: Long = 3_500L): Result<Unit> =
        withContext(Dispatchers.Main.immediate) {
            val normalized = soundId.trim().lowercase()
            if (isMuted) {
                return@withContext Result.failure(IllegalStateException("muted"))
            }
            val file = cacheRepository.getOrPrepareAudioFile(normalized)
                .getOrElse { return@withContext Result.failure(it) }

            runCatching {
                releaseMediaPlayerOnly()
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(file.absolutePath)
                    setVolume(volume, volume)
                    prepare()
                }
                mediaPlayer = player
                _playbackState.value = SoundPlaybackState.Playing(normalized, 0f)
                player.setOnCompletionListener {
                    if (mediaPlayer === it) {
                        stop()
                    }
                }
                player.setOnErrorListener { mp, _, _ ->
                    if (mediaPlayer === mp) {
                        stop()
                    }
                    true
                }
                player.start()
                val duration = player.duration.coerceAtLeast(350).toLong().coerceAtMost(maxDurationMs)
                startProgressLoop(normalized, duration)
                Unit
            }.onFailure { err ->
                releaseMediaPlayerOnly()
                _playbackState.value = SoundPlaybackState.Error(
                    normalized,
                    err.message ?: "Error al reproducir"
                )
            }
        }

    private fun startMediaPlayer(soundId: String, filePath: String) {
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(filePath)
                setVolume(volume, volume)
                setOnPreparedListener { mp ->
                    if (mediaPlayer !== mp) return@setOnPreparedListener
                    val durationMs = mp.duration.coerceAtLeast(cacheRepository.estimatedDurationMs(soundId)).toLong()
                    _playbackState.value = SoundPlaybackState.Playing(soundId, 0f)
                    runCatching { mp.start() }
                    startProgressLoop(soundId, durationMs)
                }
                setOnCompletionListener { mp ->
                    if (mediaPlayer === mp) {
                        progressJob?.cancel()
                        _playbackState.value = SoundPlaybackState.Idle
                        releaseMediaPlayerOnly()
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    if (mediaPlayer === mp) {
                        progressJob?.cancel()
                        releaseMediaPlayerOnly()
                        _playbackState.value = SoundPlaybackState.Error(soundId, "Error de reproducción")
                    }
                    true
                }
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (e: Exception) {
            releaseMediaPlayerOnly()
            _playbackState.value = SoundPlaybackState.Error(
                soundId,
                e.message ?: "No se pudo iniciar el reproductor"
            )
        }
    }

    private fun startProgressLoop(soundId: String, durationMs: Long) {
        progressJob?.cancel()
        val safeDuration = durationMs.coerceAtLeast(250L).toFloat()
        progressJob = scope.launch {
            val startAt = SystemClock.elapsedRealtime()
            while (isActive) {
                val mp = mediaPlayer ?: break
                val progress = runCatching {
                    if (mp.isPlaying) {
                        (mp.currentPosition / safeDuration).coerceIn(0f, 1f)
                    } else {
                        ((SystemClock.elapsedRealtime() - startAt) / safeDuration).coerceIn(0f, 1f)
                    }
                }.getOrDefault(1f)
                _playbackState.value = SoundPlaybackState.Playing(soundId, progress)
                if (progress >= 1f) break
                delay(45L)
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        progressJob?.cancel()
        releaseMediaPlayerOnly()
        _playbackState.value = SoundPlaybackState.Idle
    }

    fun clearError() {
        if (_playbackState.value is SoundPlaybackState.Error) {
            _playbackState.value = SoundPlaybackState.Idle
        }
    }

    private fun releaseMediaPlayerOnly() {
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching {
                mp.setOnPreparedListener(null)
                mp.setOnCompletionListener(null)
                mp.setOnErrorListener(null)
                if (mp.isPlaying) mp.stop()
            }
            runCatching { mp.release() }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AnimalSoundPlayer? = null

        fun getInstance(context: Context): AnimalSoundPlayer {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AnimalSoundPlayer(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}
