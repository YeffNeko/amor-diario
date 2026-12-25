package com.example.amordiario.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class PetSfxType {
    EAT,
    BATH,
    SLEEP,
    PLAY,
    SICK,
    CURE,
    TAP,
    MINIGAME_WIN,
    SEAL,
    GRAY_BEAR
}

class PetSfxPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lastPlayedMs = mutableMapOf<PetSfxType, Long>()

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    private var released = false

    @Volatile
    private var activeTrack: AudioTrack? = null

    fun play(type: PetSfxType) {
        if (released || isMuted) return
        val now = SystemClock.elapsedRealtime()
        val cooldownMs = when (type) {
            PetSfxType.TAP -> 95L
            PetSfxType.EAT, PetSfxType.BATH -> 260L
            PetSfxType.SEAL, PetSfxType.GRAY_BEAR -> 700L
            else -> 180L
        }
        synchronized(lastPlayedMs) {
            val prev = lastPlayedMs[type] ?: 0L
            if (now - prev < cooldownMs) return
            lastPlayedMs[type] = now
        }
        scope.launch {
            playPattern(type)
        }
    }

    private fun playPattern(type: PetSfxType) {
        if (released || isMuted) return
        val sampleRate = 22_050
        val notes: List<Triple<Double, Int, Double>> = when (type) {
            PetSfxType.EAT -> listOf(
                Triple(420.0, 75, 0.35),
                Triple(320.0, 70, 0.32),
                Triple(510.0, 85, 0.38)
            )
            PetSfxType.BATH -> listOf(
                Triple(680.0, 60, 0.25),
                Triple(920.0, 70, 0.26),
                Triple(1180.0, 80, 0.22),
                Triple(1420.0, 95, 0.20)
            )
            PetSfxType.SLEEP -> listOf(
                Triple(392.0, 140, 0.22),
                Triple(330.0, 170, 0.18),
                Triple(262.0, 220, 0.14)
            )
            PetSfxType.PLAY -> listOf(
                Triple(523.0, 75, 0.30),
                Triple(659.0, 75, 0.32),
                Triple(784.0, 110, 0.34)
            )
            PetSfxType.SICK -> listOf(
                Triple(310.0, 120, 0.28),
                Triple(230.0, 180, 0.24)
            )
            PetSfxType.CURE -> listOf(
                Triple(523.0, 90, 0.28),
                Triple(659.0, 90, 0.30),
                Triple(784.0, 95, 0.32),
                Triple(1046.0, 180, 0.34)
            )
            PetSfxType.TAP -> listOf(
                Triple(580.0, 55, 0.22)
            )
            PetSfxType.MINIGAME_WIN -> listOf(
                Triple(523.0, 80, 0.30),
                Triple(659.0, 80, 0.32),
                Triple(784.0, 90, 0.34),
                Triple(1046.0, 220, 0.38)
            )
            // Seal: playful rising chirp-bark double call
            PetSfxType.SEAL -> listOf(
                Triple(540.0, 68, 0.30),
                Triple(760.0, 85, 0.32),
                Triple(620.0, 58, 0.26),
                Triple(860.0, 95, 0.30)
            )
            // Gray Bear: warm low cozy double grumble
            PetSfxType.GRAY_BEAR -> listOf(
                Triple(142.0, 125, 0.38),
                Triple(118.0, 165, 0.34),
                Triple(156.0, 110, 0.28)
            )
        }
        val totalSamples = notes.sumOf { (sampleRate * (it.second + 18)) / 1000 }
        if (totalSamples <= 0) return
        val pcm = ShortArray(totalSamples)
        var cursor = 0
        for ((freq, durMs, amp) in notes) {
            val n = (sampleRate * durMs) / 1000
            for (i in 0 until n) {
                if (cursor >= pcm.size) break
                val t = i.toDouble() / sampleRate
                val env = (1.0 - exp(-i / 110.0)) * exp(-3.4 * i / n.coerceAtLeast(1))
                val wave = sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
                pcm[cursor++] = (wave * env * amp * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            cursor += (sampleRate * 18) / 1000
        }

        try {
            stopCurrent()
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            activeTrack = track
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (totalSamples * 1000L / sampleRate) + 40L
            Thread.sleep(sleepMs)
            if (activeTrack === track) {
                activeTrack = null
            }
            track.release()
        } catch (_: Exception) {
            // Audio device unavailable or released during playback
        }
    }

    fun stopCurrent() {
        val t = activeTrack
        activeTrack = null
        try {
            t?.pause()
            t?.flush()
            t?.release()
        } catch (_: Exception) {
        }
    }

    fun release() {
        released = true
        stopCurrent()
        scope.cancel()
    }
}
