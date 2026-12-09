package com.example.amordiario.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import androidx.annotation.RawRes
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.amordiario.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class AppSoundEffect(@RawRes val rawResId: Int, val defaultVolume: Float = 0.85f) {
    WELCOME(R.raw.sfx_welcome, 0.92f),
    TAP(R.raw.sfx_tap, 0.72f),
    NAV_TAB(R.raw.sfx_nav, 0.76f),
    SWITCH_TOGGLE(R.raw.sfx_switch, 0.76f),
    CHIP_SELECT(R.raw.sfx_chip, 0.74f),
    CARD_OPEN(R.raw.sfx_card, 0.74f),
    FLIP(R.raw.sfx_flip, 0.80f),
    SPIN(R.raw.sfx_spin, 0.80f),
    SUCCESS(R.raw.sfx_success, 0.88f),
    ERROR(R.raw.sfx_error, 0.84f),
    ALERT(R.raw.sfx_alert, 0.86f),
    KISS(R.raw.sfx_kiss, 0.84f),
    MSG_SENT(R.raw.sfx_msg_sent, 0.78f),
    MSG_RECEIVED(R.raw.sfx_msg_recv, 0.84f),
    WHISPER(R.raw.sfx_whisper, 0.78f),
    HEARTBEAT(R.raw.sfx_heartbeat, 0.88f),
    HANDLE_SAVED(R.raw.sfx_handle_saved, 0.88f),
    COPY_LINK(R.raw.sfx_copy_link, 0.80f),
    OPEN_LINK(R.raw.sfx_open_link, 0.88f),
    FRIEND_ACCEPT(R.raw.sfx_friend_accept, 0.88f),
    FRIEND_REJECT(R.raw.sfx_friend_reject, 0.76f),
    AI_START(R.raw.sfx_ai_start, 0.80f),
    AI_READY(R.raw.sfx_ai_ready, 0.88f),
    SLEEP_LOG(R.raw.sfx_sleep_log, 0.86f)
}

val LocalSoundManager = staticCompositionLocalOf<SoundManager?> { null }

/**
 * Unified app-wide audio manager backed by SoundPool on USAGE_MEDIA (STREAM_MUSIC).
 * Sounds are enabled by default (`soundEnabled = true`) with pending-load queueing
 * so entry/welcome chimes and rapid taps never get dropped during startup loading.
 */
class SoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var soundPool: SoundPool? = null

    private val soundIds = ConcurrentHashMap<AppSoundEffect, Int>()
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()
    private val pendingPlays = CopyOnWriteArrayList<PendingPlay>()

    @Volatile
    var soundEnabled: Boolean = true
        private set

    @Volatile
    private var released: Boolean = false

    private data class PendingPlay(
        val effect: AppSoundEffect,
        val volumeMultiplier: Float,
        val enqueuedAtMs: Long
    )

    init {
        scope.launch {
            prepareSounds()
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            pendingPlays.clear()
        }
    }

    fun setMuted(isMuted: Boolean) {
        setSoundEnabled(!isMuted)
    }

    fun play(effect: AppSoundEffect, volumeMultiplier: Float = 1.0f) {
        if (!soundEnabled || released) return
        val pool = soundPool
        val sampleId = soundIds[effect]
        if (pool == null || sampleId == null || sampleId <= 0 || !loadedSampleIds.contains(sampleId)) {
            if (pendingPlays.size < 16) {
                pendingPlays.add(PendingPlay(effect, volumeMultiplier, System.currentTimeMillis()))
            }
            return
        }
        playLoadedSample(pool, sampleId, (effect.defaultVolume * volumeMultiplier).coerceIn(0.05f, 1.0f))
    }

    private fun playLoadedSample(pool: SoundPool, sampleId: Int, volume: Float) {
        try {
            pool.play(sampleId, volume, volume, 1, 0, 1.0f)
        } catch (e: Exception) {
            Log.w(TAG, "SoundPool play failed: ${e.message}")
        }
    }

    fun release() {
        released = true
        pendingPlays.clear()
        loadedSampleIds.clear()
        soundIds.clear()
        try {
            soundPool?.release()
            soundPool = null
        } catch (_: Exception) {
        }
    }

    private fun prepareSounds() {
        try {
            if (released) return
            val pool = SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .build()

            pool.setOnLoadCompleteListener { sp, sampleId, status ->
                if (status == 0 && !released) {
                    loadedSampleIds.add(sampleId)
                    drainPendingForSample(sp, sampleId)
                }
            }

            if (released) {
                pool.release()
                return
            }
            soundPool = pool

            val cache = appContext.cacheDir
            AppSoundEffect.entries.forEach { effect ->
                if (released) return@forEach
                val loadedFromRaw = runCatching {
                    pool.load(appContext, effect.rawResId, 1)
                }.getOrDefault(0)

                val sampleId = if (loadedFromRaw > 0) {
                    loadedFromRaw
                } else {
                    val fallbackFile = buildFallbackWav(cache, effect)
                    if (fallbackFile.exists()) pool.load(fallbackFile.absolutePath, 1) else 0
                }
                if (sampleId > 0) {
                    soundIds[effect] = sampleId
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not prepare sounds: ${e.message}")
        }
    }

    private fun drainPendingForSample(pool: SoundPool, loadedSampleId: Int) {
        if (!soundEnabled || released) return
        val now = System.currentTimeMillis()
        val matching = pendingPlays.filter { pending ->
            soundIds[pending.effect] == loadedSampleId
        }
        if (matching.isEmpty()) return
        pendingPlays.removeAll(matching.toSet())
        matching.forEach { pending ->
            if (now - pending.enqueuedAtMs <= 4_500L) {
                val vol = (pending.effect.defaultVolume * pending.volumeMultiplier).coerceIn(0.05f, 1.0f)
                playLoadedSample(pool, loadedSampleId, vol)
            }
        }
    }

    private fun buildFallbackWav(dir: File, effect: AppSoundEffect): File {
        val filename = "sfx_fallback_${effect.name.lowercase()}.wav"
        return when (effect) {
            AppSoundEffect.WELCOME -> createToneWav(dir, filename, doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 115, 0.42)
            AppSoundEffect.TAP -> createSweepWav(dir, filename, 560.0, 680.0, 50, 0.34)
            AppSoundEffect.NAV_TAB -> createToneWav(dir, filename, doubleArrayOf(587.33, 783.99), 70, 0.34)
            AppSoundEffect.SWITCH_TOGGLE -> createSweepWav(dir, filename, 460.0, 820.0, 60, 0.35)
            AppSoundEffect.CHIP_SELECT -> createSweepWav(dir, filename, 640.0, 920.0, 52, 0.32)
            AppSoundEffect.CARD_OPEN -> createSweepWav(dir, filename, 392.0, 659.25, 95, 0.32)
            AppSoundEffect.FLIP -> createSweepWav(dir, filename, 380.0, 740.0, 110, 0.34)
            AppSoundEffect.SPIN -> createSweepWav(dir, filename, 280.0, 920.0, 200, 0.32)
            AppSoundEffect.SUCCESS -> createToneWav(dir, filename, doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 95, 0.40)
            AppSoundEffect.ERROR -> createToneWav(dir, filename, doubleArrayOf(370.0, 293.66), 110, 0.36)
            AppSoundEffect.ALERT -> createToneWav(dir, filename, doubleArrayOf(783.99, 987.77), 100, 0.38)
            AppSoundEffect.KISS -> createSweepWav(dir, filename, 880.0, 440.0, 110, 0.36)
            AppSoundEffect.MSG_SENT -> createSweepWav(dir, filename, 620.0, 980.0, 75, 0.28)
            AppSoundEffect.MSG_RECEIVED -> createToneWav(dir, filename, doubleArrayOf(659.25, 880.0), 75, 0.32)
            AppSoundEffect.WHISPER -> createSweepWav(dir, filename, 460.0, 640.0, 140, 0.24)
            AppSoundEffect.HEARTBEAT -> createToneWav(dir, filename, doubleArrayOf(196.0, 246.94), 95, 0.40)
            AppSoundEffect.HANDLE_SAVED -> createToneWav(dir, filename, doubleArrayOf(587.33, 739.99, 880.0), 90, 0.40)
            AppSoundEffect.COPY_LINK -> createToneWav(dir, filename, doubleArrayOf(880.0, 1174.66), 65, 0.34)
            AppSoundEffect.OPEN_LINK -> createToneWav(dir, filename, doubleArrayOf(523.25, 659.25, 987.77), 100, 0.40)
            AppSoundEffect.FRIEND_ACCEPT -> createToneWav(dir, filename, doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 105, 0.42)
            AppSoundEffect.FRIEND_REJECT -> createToneWav(dir, filename, doubleArrayOf(440.0, 329.63), 95, 0.30)
            AppSoundEffect.AI_START -> createToneWav(dir, filename, doubleArrayOf(659.25, 783.99, 987.77), 75, 0.36)
            AppSoundEffect.AI_READY -> createToneWav(dir, filename, doubleArrayOf(587.33, 880.0, 1174.66), 110, 0.42)
            AppSoundEffect.SLEEP_LOG -> createToneWav(dir, filename, doubleArrayOf(440.0, 554.37, 659.25), 115, 0.38)
        }
    }

    private fun createToneWav(
        dir: File,
        filename: String,
        frequencies: DoubleArray,
        noteDurationMs: Int,
        volume: Double
    ): File {
        val file = File(dir, filename)
        if (file.exists() && file.length() > 44) return file
        val sampleRate = 22050
        val samplesPerNote = (sampleRate * noteDurationMs) / 1000
        val totalSamples = samplesPerNote * frequencies.size
        val pcm = ShortArray(totalSamples)
        frequencies.forEachIndexed { noteIndex, freq ->
            for (i in 0 until samplesPerNote) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 14.0)
                val sample = sin(2.0 * PI * freq * t) * env * volume
                pcm[noteIndex * samplesPerNote + i] = (sample * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        writeWavFile(file, pcm, sampleRate)
        return file
    }

    private fun createSweepWav(
        dir: File,
        filename: String,
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Double
    ): File {
        val file = File(dir, filename)
        if (file.exists() && file.length() > 44) return file
        val sampleRate = 22050
        val totalSamples = (sampleRate * durationMs) / 1000
        val pcm = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val progress = i.toDouble() / totalSamples.coerceAtLeast(1)
            val freq = startFreq + (endFreq - startFreq) * progress
            val env = sin(PI * progress)
            phase += 2.0 * PI * freq / sampleRate
            val sample = sin(phase) * env * volume
            pcm[i] = (sample * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeWavFile(file, pcm, sampleRate)
        return file
    }

    private fun writeWavFile(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }.array()

        val dataBuf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        pcm.forEach { dataBuf.putShort(it) }

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(dataBuf.array())
        }
    }

    private companion object {
        const val TAG = "SoundManager"
    }
}
