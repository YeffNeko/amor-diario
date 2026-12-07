package com.example.amordiario.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class GameSoundEffect {
    TAP,
    FLIP,
    SPIN,
    SUCCESS,
    KISS,
    MSG_SENT,
    MSG_RECEIVED,
    WHISPER,
    HEARTBEAT
}

/**
 * SoundPool-backed sound effects manager for mini-games.
 * Synthesizes lightweight 16-bit PCM WAV clips in cacheDir on first run so all
 * game effects play offline with zero missing raw resource issues.
 */
class GameSoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var soundPool: SoundPool? = null

    private val soundIds = mutableMapOf<GameSoundEffect, Int>()

    @Volatile
    private var muted: Boolean = false

    @Volatile
    private var initialized: Boolean = false

    @Volatile
    private var released: Boolean = false

    init {
        scope.launch {
            prepareSounds()
        }
    }

    fun setMuted(isMuted: Boolean) {
        muted = isMuted
    }

    fun play(effect: GameSoundEffect) {
        val pool = soundPool ?: return
        if (muted || !initialized || released) return
        val id = soundIds[effect] ?: return
        try {
            pool.play(id, 0.72f, 0.72f, 1, 0, 1.0f)
        } catch (e: Exception) {
            Log.w("GameSoundManager", "SoundPool play failed: ${e.message}")
        }
    }

    fun release() {
        released = true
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
                .setMaxStreams(4)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .build()
            if (released) {
                pool.release()
                return
            }
            soundPool = pool

            val cache = appContext.cacheDir
            val defs = mapOf(
                GameSoundEffect.TAP to createToneWav(cache, "sfx_tap.wav", doubleArrayOf(587.33), 65, 0.35),
                GameSoundEffect.FLIP to createSweepWav(cache, "sfx_flip.wav", 380.0, 740.0, 120, 0.32),
                GameSoundEffect.SPIN to createSweepWav(cache, "sfx_spin.wav", 280.0, 920.0, 220, 0.30),
                GameSoundEffect.SUCCESS to createToneWav(cache, "sfx_success.wav", doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 95, 0.42),
                GameSoundEffect.KISS to createSweepWav(cache, "sfx_kiss.wav", 880.0, 440.0, 110, 0.38),
                GameSoundEffect.MSG_SENT to createSweepWav(cache, "sfx_msg_sent.wav", 620.0, 980.0, 75, 0.24),
                GameSoundEffect.MSG_RECEIVED to createToneWav(cache, "sfx_msg_recv.wav", doubleArrayOf(659.25, 880.0), 70, 0.28),
                GameSoundEffect.WHISPER to createSweepWav(cache, "sfx_whisper.wav", 480.0, 660.0, 145, 0.22),
                GameSoundEffect.HEARTBEAT to createToneWav(cache, "sfx_heartbeat.wav", doubleArrayOf(196.0, 246.94), 95, 0.38)
            )
            defs.forEach { (effect, file) ->
                if (!released && file.exists()) {
                    val loadedId = pool.load(file.absolutePath, 1)
                    if (loadedId > 0) {
                        soundIds[effect] = loadedId
                    }
                }
            }
            initialized = true
        } catch (e: Exception) {
            Log.w("GameSoundManager", "Could not prepare game sounds: ${e.message}")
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
            putInt(16) // PCM chunk size
            putShort(1) // AudioFormat = PCM
            putShort(1) // Mono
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
}
