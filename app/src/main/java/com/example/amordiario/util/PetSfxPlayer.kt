package com.example.amordiario.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.example.amordiario.R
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
    SPECIES_GRAY_BEAR,
    SPECIES_WOLF,
    SPECIES_ELEPHANT,
    SPECIES_MONKEY,
    SPECIES_BIRD,
    SPECIES_COW,
    SPECIES_HORSE,
    SPECIES_SHEEP,
    SPECIES_PIG,
    SPECIES_DUCK,
    SPECIES_FROG,
    SPECIES_DOLPHIN,
    SPECIES_CRICKET,
    SPECIES_TIGER,
    SPECIES_EAGLE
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

class PetSfxPlayer(context: Context? = null) {
    private val appContext: Context? = context?.applicationContext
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

    @Volatile
    private var activeMediaPlayer: MediaPlayer? = null

    @Volatile
    private var activePlayingType: PetSfxType? = null

    @Volatile
    var onPlaybackChanged: ((PetSfxType?) -> Unit)? = null

    private fun notifyPlayback(type: PetSfxType?) {
        activePlayingType = type
        val callback = onPlaybackChanged ?: return
        val dispatched = runCatching {
            val mainLooper = Looper.getMainLooper()
            if (Looper.myLooper() == mainLooper) {
                callback(type)
            } else {
                Handler(mainLooper).post { callback(type) }
            }
            true
        }.getOrDefault(false)
        if (!dispatched) {
            runCatching { callback(type) }
        }
    }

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
            PetSfxType.SPECIES_TIGER,
            PetSfxType.SPECIES_ELEPHANT,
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
            PetSfxType.SPECIES_TIGER,
            PetSfxType.SPECIES_ELEPHANT,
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

    private fun rawResIdFor(type: PetSfxType): Int = when (type) {
        PetSfxType.EAT -> R.raw.accion_alimentar
        PetSfxType.BATH -> R.raw.accion_banar
        PetSfxType.SLEEP -> R.raw.accion_dormir
        PetSfxType.PLAY -> R.raw.accion_jugar
        PetSfxType.SPECIES_PUPPY -> R.raw.animal_perro
        PetSfxType.SPECIES_KITTY -> R.raw.animal_gato
        PetSfxType.SPECIES_LION -> R.raw.animal_leon
        PetSfxType.SPECIES_WOLF -> R.raw.animal_lobo
        PetSfxType.SPECIES_ELEPHANT -> R.raw.animal_elefante
        PetSfxType.SPECIES_MONKEY -> R.raw.animal_mono
        PetSfxType.SPECIES_BIRD -> R.raw.animal_pajaro
        PetSfxType.SPECIES_OWL -> R.raw.animal_buho
        PetSfxType.SPECIES_COW -> R.raw.animal_vaca
        PetSfxType.SPECIES_HORSE -> R.raw.animal_caballo
        PetSfxType.SPECIES_SHEEP -> R.raw.animal_oveja
        PetSfxType.SPECIES_PIG -> R.raw.animal_cerdo
        PetSfxType.SPECIES_DUCK -> R.raw.animal_pato
        PetSfxType.SPECIES_FROG -> R.raw.animal_rana
        PetSfxType.SPECIES_DOLPHIN -> R.raw.animal_delfin
        PetSfxType.SPECIES_CRICKET -> R.raw.animal_grillo
        PetSfxType.SPECIES_FOX -> R.raw.animal_zorro
        PetSfxType.SPECIES_TIGER -> R.raw.animal_tigre
        PetSfxType.SPECIES_BEAR, PetSfxType.SPECIES_GRAY_BEAR -> R.raw.animal_oso
        PetSfxType.SPECIES_EAGLE -> R.raw.animal_aguila
        PetSfxType.SPECIES_SEAL -> R.raw.pet_seal
        else -> 0
    }

    private fun playRawClip(ctx: Context, type: PetSfxType, resId: Int): Boolean {
        return try {
            stopCurrent()
            val player = MediaPlayer()
            val doneLatch = java.util.concurrent.CountDownLatch(1)
            activeMediaPlayer = player
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            ctx.resources.openRawResourceFd(resId).use { afd ->
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            player.setOnCompletionListener { doneLatch.countDown() }
            player.setOnErrorListener { _, _, _ ->
                doneLatch.countDown()
                true
            }
            player.prepare()
            val durationMs = runCatching { player.duration.toLong() }.getOrDefault(1500L)
                .coerceIn(250L, 6000L)
            player.start()
            notifyPlayback(type)
            try {
                doneLatch.await(durationMs + 250L, java.util.concurrent.TimeUnit.MILLISECONDS)
            } catch (_: InterruptedException) {
            }
            if (activeMediaPlayer === player) {
                activeMediaPlayer = null
                notifyPlayback(null)
            }
            runCatching { player.release() }
            true
        } catch (_: Exception) {
            notifyPlayback(null)
            false
        }
    }

    private fun playPattern(type: PetSfxType) {
        if (released || isMuted || globalMuted) return
        val ctx = appContext
        val rawResId = if (ctx != null) rawResIdFor(type) else 0
        if (ctx != null && rawResId != 0 && playRawClip(ctx, type, rawResId)) {
            return
        }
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
            notifyPlayback(type)
            val sleepMs = (totalSamples * 1000L / sampleRate) + 40L
            Thread.sleep(sleepMs)
            if (activeTrack === track) {
                activeTrack = null
                notifyPlayback(null)
            }
            track.release()
        } catch (_: Exception) {
            notifyPlayback(null)
            // Audio device unavailable or released during playback
        }
    }

    fun stopCurrent() {
        val hadActive = activeTrack != null || activeMediaPlayer != null || activePlayingType != null
        val t = activeTrack
        activeTrack = null
        try {
            t?.pause()
            t?.flush()
            t?.release()
        } catch (_: Exception) {
        }
        val mp = activeMediaPlayer
        activeMediaPlayer = null
        try {
            mp?.stop()
        } catch (_: Exception) {
        }
        try {
            mp?.release()
        } catch (_: Exception) {
        }
        if (hadActive) {
            notifyPlayback(null)
        }
    }

    fun release() {
        released = true
        stopCurrent()
        onPlaybackChanged = null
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
            PetSfxType.SPECIES_GRAY_BEAR,
            PetSfxType.SPECIES_WOLF,
            PetSfxType.SPECIES_ELEPHANT,
            PetSfxType.SPECIES_MONKEY,
            PetSfxType.SPECIES_BIRD,
            PetSfxType.SPECIES_COW,
            PetSfxType.SPECIES_HORSE,
            PetSfxType.SPECIES_SHEEP,
            PetSfxType.SPECIES_PIG,
            PetSfxType.SPECIES_DUCK,
            PetSfxType.SPECIES_FROG,
            PetSfxType.SPECIES_DOLPHIN,
            PetSfxType.SPECIES_CRICKET,
            PetSfxType.SPECIES_TIGER,
            PetSfxType.SPECIES_EAGLE
        )

        fun speciesSfxType(speciesKey: String?): PetSfxType = when (speciesKey?.trim()?.lowercase()) {
            "chick", "pollito" -> PetSfxType.SPECIES_CHICK
            "kitty", "gato", "gatito" -> PetSfxType.SPECIES_KITTY
            "puppy", "perro", "perrito" -> PetSfxType.SPECIES_PUPPY
            "bunny", "conejo", "conejito" -> PetSfxType.SPECIES_BUNNY
            "bear", "oso", "osito" -> PetSfxType.SPECIES_BEAR
            "fox", "zorro", "zorrito" -> PetSfxType.SPECIES_FOX
            "panda" -> PetSfxType.SPECIES_PANDA
            "koala" -> PetSfxType.SPECIES_KOALA
            "penguin", "pinguino" -> PetSfxType.SPECIES_PENGUIN
            "otter", "nutria" -> PetSfxType.SPECIES_OTTER
            "lion", "leon", "leoncito" -> PetSfxType.SPECIES_LION
            "hamster" -> PetSfxType.SPECIES_HAMSTER
            "owl", "buho" -> PetSfxType.SPECIES_OWL
            "dino", "dinosaurio" -> PetSfxType.SPECIES_DINO
            "seal", "foca" -> PetSfxType.SPECIES_SEAL
            "gray_bear", "oso_gris" -> PetSfxType.SPECIES_GRAY_BEAR
            "wolf", "lobo" -> PetSfxType.SPECIES_WOLF
            "elephant", "elefante" -> PetSfxType.SPECIES_ELEPHANT
            "monkey", "mono" -> PetSfxType.SPECIES_MONKEY
            "bird", "pajaro" -> PetSfxType.SPECIES_BIRD
            "cow", "vaca" -> PetSfxType.SPECIES_COW
            "horse", "caballo" -> PetSfxType.SPECIES_HORSE
            "sheep", "oveja" -> PetSfxType.SPECIES_SHEEP
            "pig", "cerdo" -> PetSfxType.SPECIES_PIG
            "duck", "pato" -> PetSfxType.SPECIES_DUCK
            "frog", "rana" -> PetSfxType.SPECIES_FROG
            "dolphin", "delfin" -> PetSfxType.SPECIES_DOLPHIN
            "cricket", "grillo" -> PetSfxType.SPECIES_CRICKET
            "tiger", "tigre" -> PetSfxType.SPECIES_TIGER
            "eagle", "aguila" -> PetSfxType.SPECIES_EAGLE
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
            // 17. Lobo: haunting rising-falling moonlit howl
            PetSfxType.SPECIES_WOLF -> listOf(
                PetNote(290.0, 520.0, 180, 0.30, secondHarmonic = 0.22, thirdHarmonic = 0.08, gapMs = 6),
                PetNote(520.0, 480.0, 220, 0.32, secondHarmonic = 0.20, gapMs = 6),
                PetNote(480.0, 280.0, 240, 0.26, secondHarmonic = 0.18, gapMs = 18)
            )
            // 18. Elefante: bold resonant brassy trumpet
            PetSfxType.SPECIES_ELEPHANT -> listOf(
                PetNote(260.0, 620.0, 170, 0.38, secondHarmonic = 0.48, thirdHarmonic = 0.32, gapMs = 10),
                PetNote(620.0, 420.0, 210, 0.36, secondHarmonic = 0.44, thirdHarmonic = 0.28, gapMs = 18)
            )
            // 19. Mono: bouncy chatter trio
            PetSfxType.SPECIES_MONKEY -> listOf(
                PetNote(540.0, 820.0, 55, 0.28, secondHarmonic = 0.30, gapMs = 24),
                PetNote(640.0, 960.0, 55, 0.30, secondHarmonic = 0.32, gapMs = 24),
                PetNote(740.0, 1120.0, 75, 0.30, secondHarmonic = 0.34, gapMs = 18)
            )
            // 20. Pájaro: cheerful melodic double chirp
            PetSfxType.SPECIES_BIRD -> listOf(
                PetNote(1320.0, 1880.0, 55, 0.24, secondHarmonic = 0.10, gapMs = 22),
                PetNote(1560.0, 2140.0, 68, 0.25, secondHarmonic = 0.10, gapMs = 20),
                PetNote(1480.0, 1980.0, 85, 0.22, secondHarmonic = 0.08, gapMs = 18)
            )
            // 21. Vaca: warm steady low moo
            PetSfxType.SPECIES_COW -> listOf(
                PetNote(148.0, 178.0, 200, 0.36, secondHarmonic = 0.34, thirdHarmonic = 0.18, gapMs = 8),
                PetNote(178.0, 138.0, 280, 0.32, secondHarmonic = 0.32, thirdHarmonic = 0.16, gapMs = 18)
            )
            // 22. Caballo: rising galloping whinny vibrato
            PetSfxType.SPECIES_HORSE -> listOf(
                PetNote(480.0, 780.0, 70, 0.30, secondHarmonic = 0.34, thirdHarmonic = 0.18, gapMs = 14),
                PetNote(720.0, 980.0, 65, 0.29, secondHarmonic = 0.32, gapMs = 14),
                PetNote(880.0, 540.0, 140, 0.26, secondHarmonic = 0.28, gapMs = 18)
            )
            // 23. Oveja: gentle tremolo bleat
            PetSfxType.SPECIES_SHEEP -> listOf(
                PetNote(360.0, 390.0, 72, 0.26, secondHarmonic = 0.36, thirdHarmonic = 0.18, gapMs = 18),
                PetNote(345.0, 375.0, 72, 0.25, secondHarmonic = 0.36, thirdHarmonic = 0.18, gapMs = 18),
                PetNote(330.0, 310.0, 110, 0.24, secondHarmonic = 0.34, gapMs = 18)
            )
            // 24. Cerdo: playful short nasal oink pair
            PetSfxType.SPECIES_PIG -> listOf(
                PetNote(240.0, 310.0, 75, 0.32, secondHarmonic = 0.44, thirdHarmonic = 0.26, gapMs = 36),
                PetNote(260.0, 220.0, 95, 0.30, secondHarmonic = 0.42, thirdHarmonic = 0.24, gapMs = 18)
            )
            // 25. Pato: nasal flat double quack
            PetSfxType.SPECIES_DUCK -> listOf(
                PetNote(430.0, 390.0, 78, 0.30, secondHarmonic = 0.46, thirdHarmonic = 0.30, gapMs = 38),
                PetNote(450.0, 360.0, 98, 0.28, secondHarmonic = 0.45, thirdHarmonic = 0.28, gapMs = 18)
            )
            // 26. Rana: resonant pond ribbit pair
            PetSfxType.SPECIES_FROG -> listOf(
                PetNote(220.0, 420.0, 75, 0.32, secondHarmonic = 0.38, thirdHarmonic = 0.20, gapMs = 26),
                PetNote(250.0, 480.0, 92, 0.34, secondHarmonic = 0.40, thirdHarmonic = 0.22, gapMs = 18)
            )
            // 27. Delfín: sparkling ultrasonic sonar clicks + whistle
            PetSfxType.SPECIES_DOLPHIN -> listOf(
                PetNote(1520.0, 2180.0, 58, 0.22, secondHarmonic = 0.14, gapMs = 16),
                PetNote(1880.0, 2540.0, 74, 0.23, secondHarmonic = 0.12, gapMs = 16),
                PetNote(2380.0, 1760.0, 120, 0.21, secondHarmonic = 0.10, gapMs = 18)
            )
            // 28. Grillo: crisp rhythmic night chirp
            PetSfxType.SPECIES_CRICKET -> listOf(
                PetNote(2480.0, 2560.0, 28, 0.18, secondHarmonic = 0.08, gapMs = 20),
                PetNote(2520.0, 2600.0, 28, 0.18, secondHarmonic = 0.08, gapMs = 20),
                PetNote(2490.0, 2580.0, 28, 0.18, secondHarmonic = 0.08, gapMs = 52),
                PetNote(2500.0, 2590.0, 32, 0.18, secondHarmonic = 0.08, gapMs = 18)
            )
            // 29. Tigre: fierce deep resonant growl-roar
            PetSfxType.SPECIES_TIGER -> listOf(
                PetNote(168.0, 215.0, 110, 0.38, secondHarmonic = 0.46, thirdHarmonic = 0.30, gapMs = 10),
                PetNote(205.0, 96.0, 250, 0.40, secondHarmonic = 0.48, thirdHarmonic = 0.32, gapMs = 18)
            )
            // 30. Águila: soaring sharp high cry
            PetSfxType.SPECIES_EAGLE -> listOf(
                PetNote(1680.0, 2340.0, 95, 0.26, secondHarmonic = 0.24, thirdHarmonic = 0.12, gapMs = 8),
                PetNote(2280.0, 1480.0, 195, 0.24, secondHarmonic = 0.20, gapMs = 18)
            )
        }
    }
}
