package com.example.amordiario.call

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class CallToneAndVibrationController(context: Context) {

    private val appContext = context.applicationContext
    private val lock = Any()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var useSystemRingtone: Boolean = true

    @Volatile
    var vibrationEnabled: Boolean = true

    @Volatile
    var silentMode: Boolean = false

    private var toneJob: Job? = null
    private var activeRingtone: Ringtone? = null
    private var activeAudioTrack: AudioTrack? = null

    companion object {
        private const val TAG = "CallToneController"
    }

    fun startIncomingRingtoneAndVibration() {
        stopAll()
        synchronized(lock) {
            if (vibrationEnabled && !silentMode) {
                startVibrationInternal()
            }
            if (silentMode) return

            val ringtone = if (useSystemRingtone) createIncomingRingtone() else null
            if (ringtone != null) {
                activeRingtone = ringtone
                runCatching { ringtone.play() }
                toneJob = scope.launch {
                    while (isActive) {
                        delay(1_200L)
                        val current = synchronized(lock) { activeRingtone } ?: break
                        runCatching {
                            if (!current.isPlaying) {
                                current.play()
                            }
                        }
                    }
                }
            } else {
                // Soft gentle dual-tone ringback pattern when user prefers app tone or emulator lacks system ringtones
                toneJob = scope.launch {
                    while (isActive) {
                        playSoftToneBurst(freqA = 440.0, freqB = 480.0, durationMs = 700, gain = 0.22, usage = AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        delay(1_100L)
                    }
                }
            }
        }
    }

    fun startOutgoingDialbackTone() {
        stopAll()
        if (silentMode) return
        synchronized(lock) {
            toneJob = scope.launch {
                while (isActive) {
                    playSoftToneBurst(
                        freqA = 425.0,
                        freqB = 440.0,
                        durationMs = 1_050,
                        gain = 0.16,
                        usage = AudioAttributes.USAGE_VOICE_COMMUNICATION
                    )
                    delay(2_400L)
                }
            }
        }
    }

    fun stopAll() {
        synchronized(lock) {
            toneJob?.cancel()
            toneJob = null

            runCatching { activeRingtone?.stop() }
            activeRingtone = null

            stopAudioTrackLocked()
            cancelVibrationInternal()
        }
    }

    fun release() {
        stopAll()
        scope.cancel()
    }

    private fun createIncomingRingtone(): Ringtone? {
        return try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return null
            RingtoneManager.getRingtone(appContext, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    isLooping = true
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "Unable to initialize system ringtone: ${e.message}")
            null
        }
    }

    private fun resolveVibrator(): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun startVibrationInternal() {
        val vibrator = resolveVibrator() ?: return
        if (!vibrator.hasVibrator()) return
        val pattern = longArrayOf(0L, 650L, 950L)
        val effect = VibrationEffect.createWaveform(pattern, 0)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attrs = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_RINGTONE)
                    .build()
                vibrator.vibrate(effect, attrs)
            } else {
                @Suppress("DEPRECATION")
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                @Suppress("DEPRECATION")
                vibrator.vibrate(effect, attrs)
            }
        }
    }

    private fun cancelVibrationInternal() {
        runCatching { resolveVibrator()?.cancel() }
    }

    private suspend fun playSoftToneBurst(
        freqA: Double,
        freqB: Double,
        durationMs: Int,
        gain: Double,
        usage: Int
    ) {
        val sampleRate = 16_000
        val sampleCount = (sampleRate * durationMs) / 1000
        val fadeSamples = (sampleRate * 0.025).toInt().coerceAtLeast(1)
        val pcm = ShortArray(sampleCount)

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleRate
            val env = when {
                i < fadeSamples -> i.toDouble() / fadeSamples
                i > sampleCount - fadeSamples -> (sampleCount - i).toDouble().coerceAtLeast(0.0) / fadeSamples
                else -> 1.0
            }
            val wave = 0.5 * (sin(2.0 * PI * freqA * t) + sin(2.0 * PI * freqB * t))
            pcm[i] = (wave * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(sampleCount * 2)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(usage)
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
                .setBufferSizeInBytes(maxOf(minBuf, sampleCount * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } catch (e: Exception) {
            Log.d(TAG, "AudioTrack creation skipped: ${e.message}")
            return
        }

        synchronized(lock) {
            stopAudioTrackLocked()
            activeAudioTrack = track
        }

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            delay(durationMs.toLong())
        } finally {
            synchronized(lock) {
                if (activeAudioTrack === track) {
                    stopAudioTrackLocked()
                } else {
                    runCatching { track.pause() }
                    runCatching { track.flush() }
                    runCatching { track.release() }
                }
            }
        }
    }

    private fun stopAudioTrackLocked() {
        val track = activeAudioTrack ?: return
        activeAudioTrack = null
        runCatching { track.pause() }
        runCatching { track.flush() }
        runCatching { track.stop() }
        runCatching { track.release() }
    }
}
