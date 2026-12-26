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
    SPECIES_CHICK,
    SPECIES_KITTY,
    SPECIES_PUPPY,
    SPECIES_BUNNY,
    SPECIES_BEAR,
    SPECIES_FOX,
    SPECIES_PANDA,
    SPECIES_KOALA,
    SPECIES_PENGUIN,
    SPECIES_OTTER,
    SPECIES_LION,
    SPECIES_HAMSTER,
    SPECIES_OWL,
    SPECIES_DINO,
    SPECIES_SEAL,
    SPECIES_GRAY_BEAR
}

data class PetNote(
    val freqHz: Double,
    val endFreqHz: Double = freqHz,
    val durationMs: Int,
    val amplitude: Double,
    val secondHarmonic: Double = 0.22,
    val thirdHarmonic: Double = 0.0,
    val gapMs: Int = 18
)

class PetSfxPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lastPlayedMs = mutableMapOf<PetSfxType, Long>()

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    var globalMuted: Boolean = false

    @Volatile
    private var released = false

    @Volatile
    private var activeTrack: AudioTrack? = null

    fun playSpecies(speciesKey: String?) {
        play(speciesSfxType(speciesKey))
    }

    fun play(type: PetSfxType) {
        if (released || isMuted || globalMuted) return
        val now = SystemClock.elapsedRealtime()
        val cooldownMs = when (type) {
            PetSfxType.TAP -> 95L
            PetSfxType.EAT, PetSfxType.BATH -> 260L
            PetSfxType.SPECIES_SEAL,
            PetSfxType.SPECIES_GRAY_BEAR,
            PetSfxType.SPECIES_LION,
            PetSfxType.SPECIES_DINO -> 680L
            in ALL_SPECIES_SFX -> 560L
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

    fun playActionThenSpecies(action: PetSfxType, speciesKey: String?, gapAfterActionMs: Long = 140L) {
        if (released || isMuted || globalMuted) return
        val now = SystemClock.elapsedRealtime()
        val actionCooldown = when (action) {
            PetSfxType.EAT, PetSfxType.BATH -> 260L
            else -> 180L
        }
        val playAction = synchronized(lastPlayedMs) {
            val prev = lastPlayedMs[action] ?: 0L
            if (now - prev < actionCooldown) {
                false
            } else {
                lastPlayedMs[action] = now
                true
            }
        }
        val spType = speciesSfxType(speciesKey)
        val hasRealSpecies = spType in ALL_SPECIES_SFX
        val spCooldown = when (spType) {
            PetSfxType.SPECIES_SEAL,
            PetSfxType.SPECIES_GRAY_BEAR,
            PetSfxType.SPECIES_LION,
            PetSfxType.SPECIES_DINO -> 680L
            else -> 560L
        }
        val playSpeciesAfter = hasRealSpecies && synchronized(lastPlayedMs) {
            val prev = lastPlayedMs[spType] ?: 0L
            if (now - prev < spCooldown) {
                false
            } else {
                lastPlayedMs[spType] = now + gapAfterActionMs
                true
            }
        }
        if (!playAction && !playSpeciesAfter) return
        scope.launch {
            if (playAction && !released && !isMuted && !globalMuted) {
                playPattern(action)
            }
            if (playSpeciesAfter && !released && !isMuted && !globalMuted) {
                if (gapAfterActionMs > 0L) {
                    try {
                        Thread.sleep(gapAfterActionMs)
                    } catch (_: InterruptedException) {
                        return@launch
                    }
                }
                if (!released && !isMuted && !globalMuted) {
                    playPattern(spType)
                }
            }
        }
    }

    private fun playPattern(type: PetSfxType) {
        if (released || isMuted || globalMuted) return
        val sampleRate = 22_050
        val notes = notesFor(type)
        val totalSamples = notes.sumOf { (sampleRate * (it.durationMs + it.gapMs)) / 1000 }
        if (totalSamples <= 0) return
        val pcm = ShortArray(totalSamples)
        var cursor = 0
        for (note in notes) {
            val n = (sampleRate * note.durationMs) / 1000
            var phase = 0.0
            for (i in 0 until n) {
                if (cursor >= pcm.size) break
                val progress = i.toDouble() / n.coerceAtLeast(1)
                val freq = note.freqHz + (note.endFreqHz - note.freqHz) * progress
                phase += (2.0 * PI * freq) / sampleRate
                val attack = 1.0 - exp(-i / 95.0)
                val decay = exp(-3.0 * progress)
                val env = attack * decay
                val wave = sin(phase) +
                    note.secondHarmonic * sin(phase * 2.0) +
                    note.thirdHarmonic * sin(phase * 3.0)
                pcm[cursor++] = (wave * env * note.amplitude * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            cursor += (sampleRate * note.gapMs) / 1000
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

    companion object {
        val ALL_SPECIES_SFX: Set<PetSfxType> = setOf(
            PetSfxType.SPECIES_CHICK,
            PetSfxType.SPECIES_KITTY,
            PetSfxType.SPECIES_PUPPY,
            PetSfxType.SPECIES_BUNNY,
            PetSfxType.SPECIES_BEAR,
            PetSfxType.SPECIES_FOX,
            PetSfxType.SPECIES_PANDA,
            PetSfxType.SPECIES_KOALA,
            PetSfxType.SPECIES_PENGUIN,
            PetSfxType.SPECIES_OTTER,
            PetSfxType.SPECIES_LION,
            PetSfxType.SPECIES_HAMSTER,
            PetSfxType.SPECIES_OWL,
            PetSfxType.SPECIES_DINO,
            PetSfxType.SPECIES_SEAL,
            PetSfxType.SPECIES_GRAY_BEAR
        )

        fun speciesSfxType(speciesKey: String?): PetSfxType = when (speciesKey?.trim()?.lowercase()) {
            "chick" -> PetSfxType.SPECIES_CHICK
            "kitty" -> PetSfxType.SPECIES_KITTY
            "puppy" -> PetSfxType.SPECIES_PUPPY
            "bunny" -> PetSfxType.SPECIES_BUNNY
            "bear" -> PetSfxType.SPECIES_BEAR
            "fox" -> PetSfxType.SPECIES_FOX
            "panda" -> PetSfxType.SPECIES_PANDA
            "koala" -> PetSfxType.SPECIES_KOALA
            "penguin" -> PetSfxType.SPECIES_PENGUIN
            "otter" -> PetSfxType.SPECIES_OTTER
            "lion" -> PetSfxType.SPECIES_LION
            "hamster" -> PetSfxType.SPECIES_HAMSTER
            "owl" -> PetSfxType.SPECIES_OWL
            "dino" -> PetSfxType.SPECIES_DINO
            "seal" -> PetSfxType.SPECIES_SEAL
            "gray_bear" -> PetSfxType.SPECIES_GRAY_BEAR
            else -> PetSfxType.TAP
        }

        fun notesFor(type: PetSfxType): List<PetNote> = when (type) {
            PetSfxType.EAT -> listOf(
                PetNote(420.0, 420.0, 75, 0.35),
                PetNote(320.0, 320.0, 70, 0.32),
                PetNote(510.0, 560.0, 85, 0.38)
            )
            PetSfxType.BATH -> listOf(
                PetNote(680.0, 740.0, 60, 0.25),
                PetNote(920.0, 990.0, 70, 0.26),
                PetNote(1180.0, 1250.0, 80, 0.22),
                PetNote(1420.0, 1480.0, 95, 0.20)
            )
            PetSfxType.SLEEP -> listOf(
                PetNote(392.0, 370.0, 140, 0.22),
                PetNote(330.0, 310.0, 170, 0.18),
                PetNote(262.0, 246.0, 220, 0.14)
            )
            PetSfxType.PLAY -> listOf(
                PetNote(523.0, 540.0, 75, 0.30),
                PetNote(659.0, 680.0, 75, 0.32),
                PetNote(784.0, 840.0, 110, 0.34)
            )
            PetSfxType.SICK -> listOf(
                PetNote(310.0, 270.0, 120, 0.28, secondHarmonic = 0.30, thirdHarmonic = 0.14),
                PetNote(230.0, 196.0, 180, 0.24, secondHarmonic = 0.30, thirdHarmonic = 0.12)
            )
            PetSfxType.CURE -> listOf(
                PetNote(523.0, 523.0, 90, 0.28),
                PetNote(659.0, 659.0, 90, 0.30),
                PetNote(784.0, 784.0, 95, 0.32),
                PetNote(1046.0, 1080.0, 180, 0.34)
            )
            PetSfxType.TAP -> listOf(
                PetNote(580.0, 600.0, 55, 0.22)
            )
            PetSfxType.MINIGAME_WIN -> listOf(
                PetNote(523.0, 523.0, 80, 0.30),
                PetNote(659.0, 659.0, 80, 0.32),
                PetNote(784.0, 784.0, 90, 0.34),
                PetNote(1046.0, 1060.0, 220, 0.38)
            )
            // 1. Pollito: bright rising double peep
            PetSfxType.SPECIES_CHICK -> listOf(
                PetNote(1180.0, 1480.0, 58, 0.26, secondHarmonic = 0.14, gapMs = 28),
                PetNote(1280.0, 1620.0, 72, 0.28, secondHarmonic = 0.16, gapMs = 18)
            )
            // 2. Gatito: warm nasal mew arc
            PetSfxType.SPECIES_KITTY -> listOf(
                PetNote(610.0, 890.0, 115, 0.27, secondHarmonic = 0.30, thirdHarmonic = 0.12, gapMs = 8),
                PetNote(870.0, 560.0, 145, 0.24, secondHarmonic = 0.28, thirdHarmonic = 0.10, gapMs = 18)
            )
            // 3. Perrito: playful bouncy mid double woof
            PetSfxType.SPECIES_PUPPY -> listOf(
                PetNote(320.0, 460.0, 62, 0.32, secondHarmonic = 0.35, thirdHarmonic = 0.16, gapMs = 42),
                PetNote(360.0, 520.0, 74, 0.34, secondHarmonic = 0.34, thirdHarmonic = 0.15, gapMs = 18)
            )
            // 4. Conejito: light staccato triple hop boop
            PetSfxType.SPECIES_BUNNY -> listOf(
                PetNote(720.0, 820.0, 42, 0.22, secondHarmonic = 0.10, gapMs = 26),
                PetNote(840.0, 960.0, 42, 0.24, secondHarmonic = 0.10, gapMs = 26),
                PetNote(980.0, 1120.0, 54, 0.26, secondHarmonic = 0.12, gapMs = 18)
            )
            // 5. Osito: cozy honey-warm mid-low double hum
            PetSfxType.SPECIES_BEAR -> listOf(
                PetNote(196.0, 224.0, 130, 0.34, secondHarmonic = 0.24, gapMs = 24),
                PetNote(174.0, 198.0, 150, 0.30, secondHarmonic = 0.20, gapMs = 18)
            )
            // 6. Zorrito: mischievous sharp rising yip
            PetSfxType.SPECIES_FOX -> listOf(
                PetNote(690.0, 1120.0, 70, 0.27, secondHarmonic = 0.36, thirdHarmonic = 0.18, gapMs = 26),
                PetNote(980.0, 740.0, 64, 0.23, secondHarmonic = 0.30, gapMs = 20),
                PetNote(1060.0, 1320.0, 62, 0.26, secondHarmonic = 0.28, gapMs = 18)
            )
            // 7. Panda: mellow pentatonic bamboo bounce
            PetSfxType.SPECIES_PANDA -> listOf(
                PetNote(330.0, 340.0, 95, 0.28, secondHarmonic = 0.12, gapMs = 24),
                PetNote(392.0, 404.0, 95, 0.28, secondHarmonic = 0.12, gapMs = 24),
                PetNote(294.0, 278.0, 135, 0.26, secondHarmonic = 0.10, gapMs = 18)
            )
            // 8. Koala: sleepy soft low eucalyptus coo
            PetSfxType.SPECIES_KOALA -> listOf(
                PetNote(246.0, 212.0, 145, 0.26, secondHarmonic = 0.10, gapMs = 30),
                PetNote(220.0, 186.0, 175, 0.22, secondHarmonic = 0.08, gapMs = 18)
            )
            // 9. Pingüino: crisp arctic honk-chirp
            PetSfxType.SPECIES_PENGUIN -> listOf(
                PetNote(490.0, 560.0, 78, 0.28, secondHarmonic = 0.40, thirdHarmonic = 0.24, gapMs = 22),
                PetNote(620.0, 580.0, 88, 0.26, secondHarmonic = 0.38, thirdHarmonic = 0.20, gapMs = 18)
            )
            // 10. Nutria: bubbly playful river trill
            PetSfxType.SPECIES_OTTER -> listOf(
                PetNote(760.0, 940.0, 48, 0.24, secondHarmonic = 0.16, gapMs = 14),
                PetNote(880.0, 1080.0, 48, 0.25, secondHarmonic = 0.16, gapMs = 14),
                PetNote(790.0, 1020.0, 60, 0.26, secondHarmonic = 0.18, gapMs = 18)
            )
            // 11. Leoncito: bold warm descending mini-roar
            PetSfxType.SPECIES_LION -> listOf(
                PetNote(220.0, 260.0, 95, 0.36, secondHarmonic = 0.42, thirdHarmonic = 0.26, gapMs = 10),
                PetNote(248.0, 128.0, 220, 0.38, secondHarmonic = 0.44, thirdHarmonic = 0.28, gapMs = 18)
            )
            // 12. Hámster: ultra-fast tiny squeak trio
            PetSfxType.SPECIES_HAMSTER -> listOf(
                PetNote(1480.0, 1780.0, 34, 0.20, secondHarmonic = 0.08, gapMs = 18),
                PetNote(1620.0, 1920.0, 34, 0.21, secondHarmonic = 0.08, gapMs = 18),
                PetNote(1760.0, 2060.0, 42, 0.22, secondHarmonic = 0.10, gapMs = 18)
            )
            // 13. Búho: hollow nocturnal two-note hoot
            PetSfxType.SPECIES_OWL -> listOf(
                PetNote(415.0, 392.0, 155, 0.28, secondHarmonic = 0.06, gapMs = 68),
                PetNote(392.0, 349.0, 230, 0.26, secondHarmonic = 0.06, gapMs = 18)
            )
            // 14. Dinosaurio: deep stomping Jurassic rumble
            PetSfxType.SPECIES_DINO -> listOf(
                PetNote(116.0, 92.0, 140, 0.40, secondHarmonic = 0.45, thirdHarmonic = 0.30, gapMs = 24),
                PetNote(152.0, 102.0, 190, 0.40, secondHarmonic = 0.44, thirdHarmonic = 0.26, gapMs = 18)
            )
            // 15. Foca: playful rising chirp-bark double call
            PetSfxType.SPECIES_SEAL -> listOf(
                PetNote(540.0, 760.0, 68, 0.30, secondHarmonic = 0.28, gapMs = 18),
                PetNote(760.0, 620.0, 85, 0.32, secondHarmonic = 0.26, gapMs = 16),
                PetNote(620.0, 860.0, 95, 0.30, secondHarmonic = 0.28, gapMs = 18)
            )
            // 16. Oso gris: warm low cozy double grumble
            PetSfxType.SPECIES_GRAY_BEAR -> listOf(
                PetNote(142.0, 126.0, 125, 0.38, secondHarmonic = 0.30, thirdHarmonic = 0.12, gapMs = 22),
                PetNote(118.0, 108.0, 165, 0.34, secondHarmonic = 0.26, thirdHarmonic = 0.10, gapMs = 20),
                PetNote(156.0, 138.0, 110, 0.28, secondHarmonic = 0.22, gapMs = 18)
            )
        }
    }
}
