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
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class AppSoundEffect(@RawRes val rawResId: Int, val defaultVolume: Float = 0.70f) {
    WELCOME(R.raw.sfx_welcome, 0.72f),
    TAP(R.raw.sfx_tap, 0.46f),
    NAV_TAB(R.raw.sfx_nav, 0.50f),
    SWITCH_TOGGLE(R.raw.sfx_switch, 0.50f),
    CHIP_SELECT(R.raw.sfx_chip, 0.46f),
    CARD_OPEN(R.raw.sfx_card, 0.48f),
    FLIP(R.raw.sfx_flip, 0.56f),
    SPIN(R.raw.sfx_spin, 0.56f),
    SUCCESS(R.raw.sfx_success, 0.66f),
    ERROR(R.raw.sfx_error, 0.60f),
    ALERT(R.raw.sfx_alert, 0.64f),
    KISS(R.raw.sfx_kiss, 0.62f),
    MSG_SENT(R.raw.sfx_msg_sent, 0.58f),
    MSG_RECEIVED(R.raw.sfx_msg_recv, 0.66f),
    WHISPER(R.raw.sfx_whisper, 0.56f),
    HEARTBEAT(R.raw.sfx_heartbeat, 0.72f),
    HANDLE_SAVED(R.raw.sfx_handle_saved, 0.66f),
    COPY_LINK(R.raw.sfx_copy_link, 0.56f),
    OPEN_LINK(R.raw.sfx_open_link, 0.64f),
    FRIEND_ACCEPT(R.raw.sfx_friend_accept, 0.66f),
    FRIEND_REJECT(R.raw.sfx_friend_reject, 0.54f),
    AI_START(R.raw.sfx_ai_start, 0.54f),
    AI_READY(R.raw.sfx_ai_ready, 0.66f),
    SLEEP_LOG(R.raw.sfx_sleep_log, 0.62f),
    CHAT_REACTION(R.raw.sfx_chip, 0.56f),
    LETTER_SENT(R.raw.sfx_open_link, 0.66f),
    LETTER_RECEIVED(R.raw.sfx_ai_ready, 0.70f),
    TAB_HOME(R.raw.sfx_nav, 0.52f),
    TAB_CHAT(R.raw.sfx_nav, 0.52f),
    TAB_COUPLE(R.raw.sfx_nav, 0.54f),
    TAB_TREE(R.raw.sfx_nav, 0.52f),
    TAB_GAMES(R.raw.sfx_nav, 0.52f),
    TAB_MAP(R.raw.sfx_nav, 0.52f),
    TAB_SETTINGS(R.raw.sfx_nav, 0.48f)
}

val LocalSoundManager = staticCompositionLocalOf<SoundManager?> { null }

/**
 * Unified app-wide audio manager backed by SoundPool on USAGE_MEDIA (STREAM_MUSIC).
 * Tab navigation and chat interaction cues use distinct synthesized multi-note/shaped
 * WAV profiles so each destination and chat action sounds clearly different instead
 * of collapsing onto a single generic clip.
 */
class SoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var soundPool: SoundPool? = null

    private val soundIds = ConcurrentHashMap<AppSoundEffect, Int>()
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()
    private val pendingPlays = CopyOnWriteArrayList<PendingPlay>()
    private val activeStreamIds = ConcurrentHashMap.newKeySet<Int>()
    private val lastPlayAtMs = ConcurrentHashMap<AppSoundEffect, Long>()
    private val variantCounters = ConcurrentHashMap<String, Int>()

    @Volatile
    var soundEnabled: Boolean = true
        private set

    @Volatile
    var masterVolume: Float = 0.75f
        private set

    @Volatile
    private var released: Boolean = false

    private data class PendingPlay(
        val effect: AppSoundEffect,
        val volumeMultiplier: Float,
        val playbackRate: Float,
        val enqueuedAtMs: Long
    )

    private data class ToneStep(
        val freqStart: Double,
        val freqEnd: Double = freqStart,
        val durationMs: Int,
        val gapMs: Int = 0,
        val wave: WaveType = WaveType.SINE,
        val gain: Double = 0.42,
        val harmonicRatio: Double = 2.0,
        val harmonicGain: Double = 0.0,
        val attackMs: Int = 8,
        val decayRate: Double = 10.0,
        val noiseGain: Double = 0.0
    )

    private enum class WaveType { SINE, TRIANGLE, SOFT_SQUARE }

    init {
        scope.launch {
            prepareSounds()
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            stopAll()
        }
    }

    fun setVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
        if (masterVolume <= 0.01f) {
            stopAll()
        }
    }

    fun setMuted(isMuted: Boolean) {
        setSoundEnabled(!isMuted)
    }

    fun stopAll() {
        pendingPlays.clear()
        val pool = soundPool
        if (pool != null) {
            activeStreamIds.forEach { streamId ->
                runCatching { pool.stop(streamId) }
            }
        }
        activeStreamIds.clear()
    }

    fun playTab(tabKey: String, volumeMultiplier: Float = 1.0f) {
        val effect = resolveTabEffect(tabKey)
        val counterKey = "tab_${effect.name}"
        val step = (variantCounters[counterKey] ?: 0) % 3
        variantCounters[counterKey] = step + 1
        val microRate = when (step) {
            0 -> 0.97f
            1 -> 1.00f
            else -> 1.04f
        }
        play(effect, volumeMultiplier, rateOverride = microRate)
    }

    private fun resolveTabEffect(rawKey: String): AppSoundEffect {
        return when (rawKey.trim().lowercase()) {
            "home", "inicio" -> AppSoundEffect.TAB_HOME
            "chat", "mensajes" -> AppSoundEffect.TAB_CHAT
            "couple", "our_love", "ourlove", "pareja", "friends" -> AppSoundEffect.TAB_COUPLE
            "tree", "arbol", "christmas_tree" -> AppSoundEffect.TAB_TREE
            "games", "juegos" -> AppSoundEffect.TAB_GAMES
            "map", "distance", "mapa", "distancia" -> AppSoundEffect.TAB_MAP
            "settings", "ajustes" -> AppSoundEffect.TAB_SETTINGS
            else -> AppSoundEffect.NAV_TAB
        }
    }

    fun play(effect: AppSoundEffect, volumeMultiplier: Float = 1.0f, rateOverride: Float? = null) {
        if (!soundEnabled || released || masterVolume <= 0.01f) return
        val cooldown = cooldownFor(effect)
        if (cooldown > 0L) {
            val now = System.currentTimeMillis()
            val prev = lastPlayAtMs[effect] ?: 0L
            if (now - prev < cooldown) return
            lastPlayAtMs[effect] = now
        }
        val playbackRate = (rateOverride ?: nextVariantRate(effect)).coerceIn(0.75f, 1.30f)
        val pool = soundPool
        val sampleId = soundIds[effect]
        if (pool == null || sampleId == null || sampleId <= 0 || !loadedSampleIds.contains(sampleId)) {
            if (pendingPlays.size < 16) {
                pendingPlays.add(PendingPlay(effect, volumeMultiplier, playbackRate, System.currentTimeMillis()))
            }
            return
        }
        val effective = (effect.defaultVolume * volumeMultiplier * masterVolume).coerceIn(0.02f, 0.92f)
        playLoadedSample(pool, sampleId, effective, playbackRate)
    }

    private fun cooldownFor(effect: AppSoundEffect): Long = when (effect) {
        AppSoundEffect.NAV_TAB,
        AppSoundEffect.TAB_HOME,
        AppSoundEffect.TAB_CHAT,
        AppSoundEffect.TAB_COUPLE,
        AppSoundEffect.TAB_TREE,
        AppSoundEffect.TAB_GAMES,
        AppSoundEffect.TAB_MAP,
        AppSoundEffect.TAB_SETTINGS -> 90L
        AppSoundEffect.MSG_SENT -> 75L
        AppSoundEffect.MSG_RECEIVED -> 90L
        AppSoundEffect.CHAT_REACTION -> 65L
        AppSoundEffect.HEARTBEAT -> 140L
        AppSoundEffect.LETTER_SENT -> 130L
        AppSoundEffect.LETTER_RECEIVED -> 150L
        AppSoundEffect.WHISPER -> 120L
        AppSoundEffect.CHIP_SELECT -> 55L
        else -> 0L
    }

    private fun nextVariantRate(effect: AppSoundEffect): Float {
        val rates = EFFECT_RATES[effect] ?: return 1.0f
        val key = effect.name
        val idx = (variantCounters[key] ?: 0) % rates.size
        variantCounters[key] = idx + 1
        return rates[idx]
    }

    private fun playLoadedSample(pool: SoundPool, sampleId: Int, volume: Float, rate: Float = 1.0f) {
        try {
            val streamId = pool.play(sampleId, volume, volume, 1, 0, rate.coerceIn(0.5f, 2.0f))
            if (streamId > 0) {
                if (activeStreamIds.size > 24) activeStreamIds.clear()
                activeStreamIds.add(streamId)
            }
        } catch (e: Exception) {
            Log.w(TAG, "SoundPool play failed: ${e.message}")
        }
    }

    fun release() {
        released = true
        stopAll()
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
                val sampleId = if (effect in DISTINCT_SYNTH_EFFECTS) {
                    val synthFile = buildDistinctSynthWav(cache, effect)
                    if (synthFile.exists()) pool.load(synthFile.absolutePath, 1) else 0
                } else {
                    val loadedFromRaw = runCatching {
                        pool.load(appContext, effect.rawResId, 1)
                    }.getOrDefault(0)
                    if (loadedFromRaw > 0) {
                        loadedFromRaw
                    } else {
                        val fallbackFile = buildFallbackWav(cache, effect)
                        if (fallbackFile.exists()) pool.load(fallbackFile.absolutePath, 1) else 0
                    }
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
            if (now - pending.enqueuedAtMs <= 4_500L && masterVolume > 0.01f) {
                val vol = (pending.effect.defaultVolume * pending.volumeMultiplier * masterVolume).coerceIn(0.02f, 0.92f)
                playLoadedSample(pool, loadedSampleId, vol, pending.playbackRate)
            }
        }
    }

    /**
     * Generates clearly audible, distinct multi-note / shaped WAV files for all
     * tab destinations and chat interactions so they never fall back to one generic clip.
     */
    private fun buildDistinctSynthWav(dir: File, effect: AppSoundEffect): File {
        val filename = "sfx_v9_${effect.name.lowercase()}.wav"
        val steps = when (effect) {
            // 7 clearly distinct tab destinations (different pitches, note counts, waves & durations)
            AppSoundEffect.TAB_HOME -> listOf(
                ToneStep(523.25, durationMs = 70, gapMs = 10, wave = WaveType.TRIANGLE, gain = 0.36, harmonicRatio = 2.0, harmonicGain = 0.14, attackMs = 6, decayRate = 16.0),
                ToneStep(783.99, durationMs = 115, wave = WaveType.SINE, gain = 0.38, harmonicRatio = 2.0, harmonicGain = 0.10, attackMs = 8, decayRate = 11.0)
            )
            AppSoundEffect.TAB_CHAT -> listOf(
                ToneStep(620.0, 880.0, durationMs = 46, gapMs = 8, wave = WaveType.SINE, gain = 0.36, attackMs = 4, decayRate = 22.0),
                ToneStep(987.77, 1174.66, durationMs = 64, wave = WaveType.SINE, gain = 0.34, attackMs = 4, decayRate = 18.0)
            )
            AppSoundEffect.TAB_COUPLE -> listOf(
                ToneStep(349.23, durationMs = 68, gapMs = 6, wave = WaveType.SINE, gain = 0.34, harmonicRatio = 2.0, harmonicGain = 0.14, attackMs = 14, decayRate = 9.0),
                ToneStep(440.00, durationMs = 72, gapMs = 6, wave = WaveType.SINE, gain = 0.36, harmonicRatio = 2.0, harmonicGain = 0.12, attackMs = 12, decayRate = 8.5),
                ToneStep(523.25, durationMs = 145, wave = WaveType.SINE, gain = 0.38, harmonicRatio = 1.5, harmonicGain = 0.12, attackMs = 14, decayRate = 7.0)
            )
            AppSoundEffect.TAB_TREE -> listOf(
                ToneStep(783.99, durationMs = 58, gapMs = 10, wave = WaveType.SINE, gain = 0.30, harmonicRatio = 3.0, harmonicGain = 0.16, attackMs = 3, decayRate = 18.0),
                ToneStep(987.77, durationMs = 58, gapMs = 10, wave = WaveType.SINE, gain = 0.32, harmonicRatio = 3.0, harmonicGain = 0.16, attackMs = 3, decayRate = 18.0),
                ToneStep(1174.66, durationMs = 135, wave = WaveType.SINE, gain = 0.34, harmonicRatio = 2.0, harmonicGain = 0.18, attackMs = 3, decayRate = 11.0)
            )
            AppSoundEffect.TAB_GAMES -> listOf(
                ToneStep(440.00, durationMs = 42, gapMs = 8, wave = WaveType.SOFT_SQUARE, gain = 0.24, attackMs = 3, decayRate = 16.0),
                ToneStep(554.37, durationMs = 42, gapMs = 8, wave = WaveType.SOFT_SQUARE, gain = 0.25, attackMs = 3, decayRate = 16.0),
                ToneStep(659.25, durationMs = 42, gapMs = 8, wave = WaveType.SOFT_SQUARE, gain = 0.26, attackMs = 3, decayRate = 16.0),
                ToneStep(880.00, durationMs = 95, wave = WaveType.TRIANGLE, gain = 0.30, attackMs = 4, decayRate = 12.0)
            )
            AppSoundEffect.TAB_MAP -> listOf(
                ToneStep(587.33, 554.37, durationMs = 110, gapMs = 14, wave = WaveType.SINE, gain = 0.34, harmonicRatio = 2.0, harmonicGain = 0.08, attackMs = 10, decayRate = 9.0),
                ToneStep(440.00, durationMs = 125, wave = WaveType.SINE, gain = 0.26, attackMs = 12, decayRate = 8.0)
            )
            AppSoundEffect.TAB_SETTINGS -> listOf(
                ToneStep(392.00, durationMs = 42, gapMs = 12, wave = WaveType.TRIANGLE, gain = 0.36, attackMs = 3, decayRate = 28.0),
                ToneStep(293.66, durationMs = 56, wave = WaveType.TRIANGLE, gain = 0.32, attackMs = 3, decayRate = 24.0)
            )

            // Distinct chat interaction profiles
            AppSoundEffect.MSG_SENT -> listOf(
                ToneStep(420.0, 940.0, durationMs = 92, wave = WaveType.SINE, gain = 0.36, harmonicRatio = 2.0, harmonicGain = 0.08, attackMs = 4, decayRate = 14.0, noiseGain = 0.05)
            )
            AppSoundEffect.MSG_RECEIVED -> listOf(
                ToneStep(659.25, durationMs = 74, gapMs = 14, wave = WaveType.TRIANGLE, gain = 0.40, harmonicRatio = 2.0, harmonicGain = 0.16, attackMs = 5, decayRate = 13.0),
                ToneStep(987.77, durationMs = 130, wave = WaveType.SINE, gain = 0.42, harmonicRatio = 2.0, harmonicGain = 0.12, attackMs = 5, decayRate = 9.5)
            )
            AppSoundEffect.CHAT_REACTION -> listOf(
                ToneStep(840.0, 1380.0, durationMs = 68, wave = WaveType.SINE, gain = 0.36, harmonicRatio = 2.0, harmonicGain = 0.10, attackMs = 3, decayRate = 22.0)
            )
            AppSoundEffect.HEARTBEAT -> listOf(
                ToneStep(132.0, 74.0, durationMs = 95, gapMs = 72, wave = WaveType.SINE, gain = 0.62, harmonicRatio = 2.0, harmonicGain = 0.16, attackMs = 8, decayRate = 12.0),
                ToneStep(108.0, 62.0, durationMs = 120, wave = WaveType.SINE, gain = 0.48, harmonicRatio = 2.0, harmonicGain = 0.12, attackMs = 10, decayRate = 10.0)
            )
            AppSoundEffect.LETTER_SENT -> listOf(
                ToneStep(523.25, durationMs = 68, gapMs = 8, wave = WaveType.SINE, gain = 0.32, harmonicRatio = 2.0, harmonicGain = 0.16, attackMs = 6, decayRate = 12.0),
                ToneStep(659.25, durationMs = 68, gapMs = 8, wave = WaveType.SINE, gain = 0.34, harmonicRatio = 2.0, harmonicGain = 0.16, attackMs = 6, decayRate = 12.0),
                ToneStep(783.99, durationMs = 68, gapMs = 8, wave = WaveType.SINE, gain = 0.36, harmonicRatio = 2.0, harmonicGain = 0.16, attackMs = 6, decayRate = 11.0),
                ToneStep(987.77, durationMs = 160, wave = WaveType.TRIANGLE, gain = 0.38, harmonicRatio = 2.0, harmonicGain = 0.18, attackMs = 8, decayRate = 7.5)
            )
            AppSoundEffect.LETTER_RECEIVED -> listOf(
                ToneStep(349.23, durationMs = 72, gapMs = 8, wave = WaveType.SINE, gain = 0.32, harmonicRatio = 2.0, harmonicGain = 0.14, attackMs = 10, decayRate = 10.0),
                ToneStep(440.00, durationMs = 72, gapMs = 8, wave = WaveType.SINE, gain = 0.34, harmonicRatio = 2.0, harmonicGain = 0.16, attackMs = 10, decayRate = 9.5),
                ToneStep(523.25, durationMs = 72, gapMs = 8, wave = WaveType.SINE, gain = 0.36, harmonicRatio = 2.0, harmonicGain = 0.18, attackMs = 10, decayRate = 9.0),
                ToneStep(659.25, durationMs = 85, gapMs = 8, wave = WaveType.TRIANGLE, gain = 0.38, harmonicRatio = 2.0, harmonicGain = 0.18, attackMs = 10, decayRate = 8.0),
                ToneStep(783.99, durationMs = 190, wave = WaveType.SINE, gain = 0.38, harmonicRatio = 1.5, harmonicGain = 0.16, attackMs = 12, decayRate = 6.2)
            )
            AppSoundEffect.WHISPER -> listOf(
                ToneStep(260.0, 410.0, durationMs = 115, gapMs = 12, wave = WaveType.SINE, gain = 0.24, attackMs = 26, decayRate = 6.5, noiseGain = 0.12),
                ToneStep(380.0, 290.0, durationMs = 125, wave = WaveType.SINE, gain = 0.20, attackMs = 18, decayRate = 7.5, noiseGain = 0.09)
            )
            else -> listOf(
                ToneStep(587.33, durationMs = 60, gapMs = 8, wave = WaveType.SINE, gain = 0.34, attackMs = 4, decayRate = 18.0),
                ToneStep(783.99, durationMs = 85, wave = WaveType.SINE, gain = 0.32, attackMs = 4, decayRate = 14.0)
            )
        }
        return createPatternWav(dir, filename, steps)
    }

    private fun createPatternWav(dir: File, filename: String, steps: List<ToneStep>): File {
        val file = File(dir, filename)
        if (file.exists() && file.length() > 44) return file
        val sampleRate = 22050
        val totalSamples = steps.sumOf { (sampleRate * (it.durationMs + it.gapMs)) / 1000 }.coerceAtLeast(1)
        val pcm = ShortArray(totalSamples)
        val rng = Random(filename.hashCode())
        var cursor = 0
        for (step in steps) {
            val durSamples = ((sampleRate * step.durationMs) / 1000).coerceAtLeast(1)
            val gapSamples = ((sampleRate * step.gapMs) / 1000).coerceAtLeast(0)
            val attackSamples = ((sampleRate * step.attackMs) / 1000).coerceAtLeast(1)
            var phase = 0.0
            var harmPhase = 0.0
            for (i in 0 until durSamples) {
                if (cursor + i >= totalSamples) break
                val progress = i.toDouble() / durSamples.toDouble()
                val t = i.toDouble() / sampleRate.toDouble()
                val freq = step.freqStart + (step.freqEnd - step.freqStart) * progress
                phase += 2.0 * PI * freq / sampleRate
                harmPhase += 2.0 * PI * (freq * step.harmonicRatio) / sampleRate
                val attack = (i.toDouble() / attackSamples.toDouble()).coerceIn(0.0, 1.0)
                val release = if (progress > 0.86) ((1.0 - progress) / 0.14).coerceIn(0.0, 1.0) else 1.0
                val env = attack * release * exp(-t * step.decayRate)
                val baseWave = when (step.wave) {
                    WaveType.SINE -> sin(phase)
                    WaveType.TRIANGLE -> (2.0 / PI) * kotlin.math.asin(sin(phase))
                    WaveType.SOFT_SQUARE -> {
                        val s = sin(phase)
                        (s * 0.72 + (if (s >= 0) 1.0 else -1.0) * 0.28)
                    }
                }
                val harm = if (step.harmonicGain > 0.0) sin(harmPhase) * step.harmonicGain else 0.0
                val noise = if (step.noiseGain > 0.0) (rng.nextDouble() * 2.0 - 1.0) * step.noiseGain * (1.0 - abs(progress - 0.5) * 1.4).coerceIn(0.2, 1.0) else 0.0
                val value = (baseWave * step.gain + harm + noise) * env
                pcm[cursor + i] = (value * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            cursor += durSamples + gapSamples
        }
        writeWavFile(file, pcm, sampleRate)
        return file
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
            AppSoundEffect.HANDLE_SAVED -> createToneWav(dir, filename, doubleArrayOf(587.33, 739.99, 880.0), 90, 0.40)
            AppSoundEffect.COPY_LINK -> createToneWav(dir, filename, doubleArrayOf(880.0, 1174.66), 65, 0.34)
            AppSoundEffect.OPEN_LINK -> createToneWav(dir, filename, doubleArrayOf(523.25, 659.25, 987.77), 100, 0.40)
            AppSoundEffect.FRIEND_ACCEPT -> createToneWav(dir, filename, doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 105, 0.42)
            AppSoundEffect.FRIEND_REJECT -> createToneWav(dir, filename, doubleArrayOf(440.0, 329.63), 95, 0.30)
            AppSoundEffect.AI_START -> createToneWav(dir, filename, doubleArrayOf(659.25, 783.99, 987.77), 75, 0.36)
            AppSoundEffect.AI_READY -> createToneWav(dir, filename, doubleArrayOf(587.33, 880.0, 1174.66), 110, 0.42)
            AppSoundEffect.SLEEP_LOG -> createToneWav(dir, filename, doubleArrayOf(440.0, 554.37, 659.25), 115, 0.38)
            else -> buildDistinctSynthWav(dir, effect)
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
        val DISTINCT_SYNTH_EFFECTS = setOf(
            AppSoundEffect.TAB_HOME,
            AppSoundEffect.TAB_CHAT,
            AppSoundEffect.TAB_COUPLE,
            AppSoundEffect.TAB_TREE,
            AppSoundEffect.TAB_GAMES,
            AppSoundEffect.TAB_MAP,
            AppSoundEffect.TAB_SETTINGS,
            AppSoundEffect.MSG_SENT,
            AppSoundEffect.MSG_RECEIVED,
            AppSoundEffect.CHAT_REACTION,
            AppSoundEffect.HEARTBEAT,
            AppSoundEffect.LETTER_SENT,
            AppSoundEffect.LETTER_RECEIVED,
            AppSoundEffect.WHISPER
        )
        val EFFECT_RATES = mapOf(
            AppSoundEffect.NAV_TAB to floatArrayOf(0.95f, 1.02f, 1.09f),
            AppSoundEffect.MSG_SENT to floatArrayOf(0.96f, 1.03f, 1.11f),
            AppSoundEffect.MSG_RECEIVED to floatArrayOf(0.94f, 1.00f, 1.08f),
            AppSoundEffect.CHAT_REACTION to floatArrayOf(0.95f, 1.05f, 1.16f),
            AppSoundEffect.HEARTBEAT to floatArrayOf(0.96f, 1.03f),
            AppSoundEffect.LETTER_SENT to floatArrayOf(0.97f, 1.02f),
            AppSoundEffect.LETTER_RECEIVED to floatArrayOf(0.95f, 1.01f),
            AppSoundEffect.WHISPER to floatArrayOf(0.95f, 1.01f, 1.07f),
            AppSoundEffect.CHIP_SELECT to floatArrayOf(0.97f, 1.03f, 1.09f)
        )
    }
}
