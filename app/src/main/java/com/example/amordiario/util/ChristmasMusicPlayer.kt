package com.example.amordiario.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Local, zero-dependency looping Christmas music-box melody player.
 * Synthesizes a soft public-domain "Silent Night" / holiday chime arrangement
 * to app cacheDir off the main thread, with safe lifecycle pause/resume and release.
 */
class ChristmasMusicPlayer(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var player: MediaPlayer? = null

    @Volatile
    private var enabled: Boolean = false

    @Volatile
    private var inForeground: Boolean = true

    @Volatile
    private var masterVolume: Float = 0.75f

    @Volatile
    private var released: Boolean = false

    @Volatile
    private var preparing: Boolean = false

    private val relativeGain = 0.34f

    fun setEnabled(isEnabled: Boolean) {
        if (enabled == isEnabled) return
        enabled = isEnabled
        applyPlaybackState()
    }

    fun setForeground(foreground: Boolean) {
        if (inForeground == foreground) return
        inForeground = foreground
        applyPlaybackState()
    }

    fun setVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
        val eff = (masterVolume * relativeGain).coerceIn(0f, 0.55f)
        runCatching { player?.setVolume(eff, eff) }
        applyPlaybackState()
    }

    private fun applyPlaybackState() {
        if (released) return
        val shouldPlay = enabled && inForeground && masterVolume > 0.01f
        val current = player
        if (!shouldPlay) {
            if (current != null) {
                runCatching {
                    if (current.isPlaying) current.pause()
                }
            }
            return
        }
        if (current != null) {
            val eff = (masterVolume * relativeGain).coerceIn(0f, 0.55f)
            runCatching {
                current.setVolume(eff, eff)
                if (!current.isPlaying) current.start()
            }
            return
        }
        prepareAndStartIfNeeded()
    }

    private fun prepareAndStartIfNeeded() {
        if (preparing || released) return
        preparing = true
        scope.launch {
            val file = runCatching { ensureMelodyWav(appContext.cacheDir) }.getOrNull()
            if (file == null || !file.exists() || released) {
                preparing = false
                return@launch
            }
            withContext(Dispatchers.Main) {
                preparing = false
                if (released || player != null) return@withContext
                runCatching {
                    val mp = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        setDataSource(file.absolutePath)
                        isLooping = true
                        prepare()
                        val eff = (masterVolume * relativeGain).coerceIn(0f, 0.55f)
                        setVolume(eff, eff)
                    }
                    player = mp
                    if (enabled && inForeground && masterVolume > 0.01f) {
                        mp.start()
                    }
                }.onFailure { err ->
                    Log.w(TAG, "ChristmasMusicPlayer prepare failed: ${err.message}")
                    releasePlayerOnly()
                }
            }
        }
    }

    private fun releasePlayerOnly() {
        val current = player
        player = null
        if (current != null) {
            runCatching {
                if (current.isPlaying) current.stop()
            }
            runCatching { current.reset() }
            runCatching { current.release() }
        }
    }

    fun release() {
        released = true
        enabled = false
        releasePlayerOnly()
    }

    private fun ensureMelodyWav(dir: File): File {
        val out = File(dir, "xmas_melody_v9.wav")
        if (out.exists() && out.length() > 10_000L) return out

        val sampleRate = 22_050
        // Gentle music-box arrangement of "Silent Night" (public domain) in F major
        val notes = arrayOf(
            // (freqHz, beats) — 1 beat ~ 420ms
            349.23 to 1.5, 392.00 to 0.5, 349.23 to 1.0, 293.66 to 3.0,
            349.23 to 1.5, 392.00 to 0.5, 349.23 to 1.0, 293.66 to 3.0,
            523.25 to 2.0, 523.25 to 1.0, 440.00 to 3.0,
            466.16 to 2.0, 466.16 to 1.0, 349.23 to 3.0,
            392.00 to 2.0, 392.00 to 1.0, 466.16 to 1.5, 440.00 to 0.5, 392.00 to 1.0,
            349.23 to 1.5, 392.00 to 0.5, 349.23 to 1.0, 293.66 to 3.0,
            392.00 to 2.0, 392.00 to 1.0, 466.16 to 1.5, 440.00 to 0.5, 392.00 to 1.0,
            349.23 to 1.5, 392.00 to 0.5, 349.23 to 1.0, 293.66 to 3.0,
            523.25 to 2.0, 523.25 to 1.0, 622.25 to 1.5, 523.25 to 0.5, 440.00 to 1.0,
            466.16 to 3.0, 587.33 to 3.0,
            466.16 to 1.5, 349.23 to 0.5, 293.66 to 1.0, 349.23 to 1.5, 329.63 to 0.5, 261.63 to 1.0,
            233.08 to 4.5, 0.0 to 1.5
        )
        val beatSec = 0.44
        val totalSamples = notes.sumOf { (it.second * beatSec * sampleRate).toInt() }
        val pcm = ShortArray(totalSamples)
        var cursor = 0
        for ((freq, beats) in notes) {
            val len = (beats * beatSec * sampleRate).toInt()
            if (freq > 0.0) {
                for (i in 0 until len) {
                    val t = i.toDouble() / sampleRate
                    val attack = (t / 0.018).coerceIn(0.0, 1.0)
                    val decay = exp(-t * 2.2)
                    val env = attack * decay
                    // Warm bell/music-box timbre with subtle octave + soft 5th shimmer
                    val fundamental = sin(2.0 * PI * freq * t)
                    val overtone = 0.24 * sin(2.0 * PI * freq * 2.0 * t) * exp(-t * 3.8)
                    val shimmer = 0.08 * sin(2.0 * PI * freq * 3.0 * t) * exp(-t * 6.0)
                    val sample = (fundamental + overtone + shimmer) * env * 0.26
                    val idx = cursor + i
                    if (idx < totalSamples) {
                        pcm[idx] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                }
            }
            cursor += len
        }
        writeWavFile(out, pcm, sampleRate)
        return out
    }

    private fun writeWavFile(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()
        val tmp = File(file.parentFile, "${file.name}.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(header)
            val buf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
            for (s in pcm) buf.putShort(s)
            out.write(buf.array())
        }
        if (!tmp.renameTo(file)) {
            tmp.copyTo(file, overwrite = true)
            tmp.delete()
        }
    }

    companion object {
        private const val TAG = "ChristmasMusicPlayer"
    }
}
