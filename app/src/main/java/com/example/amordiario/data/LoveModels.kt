package com.example.amordiario.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Date
import java.util.Locale

enum class BondMode(
    val key: String,
    val label: String,
    val emoji: String,
    val partnerNoun: String,
    val navTabLabel: String
) {
    COUPLE("couple", "Pareja", "💞", "pareja", "Pareja"),
    FRIENDS("friends", "Amigos", "🤝", "amistad", "Amigos");

    companion object {
        fun fromKey(raw: String?): BondMode =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: COUPLE
    }
}

object BondModeHelper {
    private const val PREFIX_START = "__bond:"
    private const val PREFIX_END = "__|"

    fun extractBondMode(rawCoupleTastes: String?): BondMode? {
        val raw = rawCoupleTastes?.trim().orEmpty()
        if (!raw.startsWith(PREFIX_START)) return null
        val endIdx = raw.indexOf(PREFIX_END)
        if (endIdx <= PREFIX_START.length) return null
        return BondMode.fromKey(raw.substring(PREFIX_START.length, endIdx))
    }

    fun cleanTastes(rawCoupleTastes: String?): String {
        val raw = rawCoupleTastes?.trim().orEmpty()
        if (!raw.startsWith(PREFIX_START)) return raw
        val endIdx = raw.indexOf(PREFIX_END)
        return if (endIdx >= 0) raw.substring(endIdx + PREFIX_END.length).trim() else raw
    }

    fun encode(mode: BondMode, rawOrCleanTastes: String): String {
        val clean = cleanTastes(rawOrCleanTastes).trim()
        return "${PREFIX_START}${mode.key}${PREFIX_END}$clean".take(1200)
    }
}

enum class ThemeCategory(val title: String, val emoji: String) {
    SPECIAL("Especiales", "🕷️"),
    COUPLE("Pareja", "💞"),
    SCENIC("Paisajes", "🏞️"),
    GAMING("Videojuegos", "🎮"),
    ANIMALS("Animalitos", "🐾")
}

enum class AmorThemePreset(
    val key: String,
    val displayName: String,
    val emoji: String,
    val subtitle: String,
    val isDark: Boolean,
    val category: ThemeCategory
) {
    // 2 Especiales de Spider-Man
    SPIDER_VERSE_RED("spider_verse_red", "Spider-Verse Rojo", "🕷️", "Telaraña carmesí y azul urbano", true, ThemeCategory.SPECIAL),
    SYMBIOTE_BLACK("symbiote_black", "Symbiote Negro", "🖤", "Venas oscuras y borde plateado OLED", true, ThemeCategory.SPECIAL),

    // 5 Clásicos originales
    ROSE_CLASSIC("rose_classic", "Rosa Clásico", "🌹", "Romántico luminoso", false, ThemeCategory.COUPLE),
    STARRY_NIGHT("starry_night", "Noche Estrellada", "🌌", "Oscuro con estrellas", true, ThemeCategory.SCENIC),
    LAVENDER("lavender", "Lavanda", "💜", "Suave floral violeta", false, ThemeCategory.COUPLE),
    SUNSET("sunset", "Atardecer", "🌅", "Cálido coral dorado", false, ThemeCategory.SCENIC),
    MINT("mint", "Menta", "🌿", "Fresco esmeralda", false, ThemeCategory.COUPLE),

    // 5 Inspirados en Videojuegos
    FALLOUT_VAULT3("fallout_vault3", "Terminal Fósforo", "☢️", "Estilo Pip-Boy verde retro", true, ThemeCategory.GAMING),
    POKEDEX_TRAINER("pokedex_trainer", "Pokédex", "🔴", "Visor carmesí y azul cian", true, ThemeCategory.GAMING),
    FALLOUT_VAULT4("fallout_vault4", "Refugio Azul", "💙", "Azul bóveda y amarillo cálido", true, ThemeCategory.GAMING),
    MINECRAFT_CRAFT("minecraft_craft", "Mundo Bloque", "⛏️", "Césped verde, tierra y diamante", false, ThemeCategory.GAMING),
    FORTNITE_PULSE("fortnite_pulse", "Pulso Neón", "⚡", "Morado vibrante y turquesa neón", true, ThemeCategory.GAMING),

    // Románticos de Pareja
    CHAMPAGNE_WEDDING("champagne_wedding", "Champán Dorado", "🥂", "Marfil elegante y oro rosado", false, ThemeCategory.COUPLE),
    VINTAGE_LETTERS("vintage_letters", "Cartas Vintage", "📜", "Pergamino cálido y borgoña", false, ThemeCategory.COUPLE),

    // Animalitos Tiernos
    PASTEL_KITTIES("pastel_kitties", "Gatitos Pastel", "🐱", "Durazno suave y crema dulce", false, ThemeCategory.ANIMALS),
    COTTON_BUNNIES("cotton_bunnies", "Conejitos Algodón", "🐰", "Nube azulada y rosa algodón", false, ThemeCategory.ANIMALS),
    HONEY_BEARS("honey_bears", "Ositos Miel", "🐻", "Miel dorada y cacao cálido", false, ThemeCategory.ANIMALS),

    // Lugares Bonitos / Paisajes
    BEACH_SUNSET("beach_sunset", "Playa Tropical", "🏖️", "Arena cálida y mar turquesa", false, ThemeCategory.SCENIC),
    AURORA_BOREALIS("aurora_borealis", "Aurora Boreal", "🏔️", "Noche ártica con luces esmeralda", true, ThemeCategory.SCENIC),
    CHERRY_GARDEN("cherry_garden", "Jardín Sakura", "🌸", "Pétalos de cerezo y cielo claro", false, ThemeCategory.SCENIC),
    MOUNTAIN_CABIN("mountain_cabin", "Cabaña Nocturna", "🪵", "Bosque nocturno y luz de fogata", true, ThemeCategory.SCENIC),
    LIQUID_GLASS("liquid_glass", "Liquid Glass", "💧", "Cristal líquido translúcido y reflejos iris", false, ThemeCategory.SCENIC),
    RAINY_NIGHT("rainy_night", "Noche de Lluvia", "🌧️", "Azul sereno y acento turquesa", true, ThemeCategory.SCENIC),
    WARM_SUNSET_DARK("warm_sunset_dark", "Atardecer Cálido", "🌇", "Terracota íntima y carbón suave", true, ThemeCategory.SCENIC),
    NIGHT_FOREST("night_forest", "Bosque Nocturno", "🌲", "Pino profundo y salvia luminosa", true, ThemeCategory.SCENIC);

    companion object {
        val specialPresets: List<AmorThemePreset> = listOf(SPIDER_VERSE_RED, SYMBIOTE_BLACK)

        fun fromKey(raw: String?): AmorThemePreset? =
            entries.firstOrNull { it.key == raw }

        fun orderedGallery(categoryFilter: ThemeCategory? = null): List<AmorThemePreset> =
            entries
                .filter { categoryFilter == null || it.category == categoryFilter }
                .sortedWith(
                    compareBy<AmorThemePreset>(
                        { it.category.ordinal },
                        { it.isDark },
                        { it.displayName }
                    )
                )
    }
}

enum class AppLanguage(
    val code: String,
    val badge: String,
    val nativeLabel: String,
    val flagEmoji: String
) {
    ES("es", "ES", "Español", "🇪🇸"),
    EN("en", "EN", "English", "🇺🇸"),
    JA("ja", "JA", "日本語", "🇯🇵"),
    KO("ko", "KO", "한국어", "🇰🇷"),
    HI("hi", "HI", "हिन्दी", "🇮🇳");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw?.trim(), ignoreCase = true) } ?: ES
    }
}

enum class AppFontPreset(
    val key: String,
    val displayName: String,
    val subtitle: String,
    val emoji: String
) {
    THEME_DEFAULT("theme_default", "Según el tema", "Midnight Letters + Snasm + base legible", "✨"),
    MIDNIGHT_LETTERS("midnight_letters", "Midnight Letters", "Títulos y dedicatorias expresivas", "🌙"),
    SNASM("snasm", "Snasm", "Etiquetas, @usuario, botones y contadores", "💠"),
    LAZENBY_COMPUTER("lazenby_computer", "Lazenby Computer", "Ordenador retro estilizado", "🖥️"),
    MILLENNIA("millennia", "Millennia", "Geométrica moderna futurista", "🛸"),
    PIXELOID("pixeloid", "Pixeloid", "Pixel art nítido y legible", "👾"),
    ZIG("zig", "Zig", "Arcade clásico de 8 bits", "🕹️"),
    HANDMADE_ALPHABET("handmade_alphabet", "Handmade Alphabet", "Trazo artesanal hecho a mano", "✍️"),
    SIMONETTA("simonetta", "Simonetta", "Editorial elegante y suave", "📖"),
    ROMANTICA("romantica", "Romántica", "Cursiva caligráfica suave", "💌");

    companion object {
        fun fromKey(raw: String?): AppFontPreset =
            entries.firstOrNull { it.key == raw } ?: THEME_DEFAULT
    }
}

enum class ColorAccentPreset(
    val key: String,
    val displayName: String,
    val emoji: String,
    val subtitle: String,
    val swatchArgb: Long
) {
    THEME_DEFAULT("theme_default", "Original del tema", "✨", "Colores propios del tema activo", 0xFFE11D48),
    WARM_ROSE("warm_rose", "Rosa Cálido", "🌹", "Acentos rosa y coral luminoso", 0xFFE11D48),
    LAVENDER("lavender", "Lavanda", "💜", "Violeta floral y lila sereno", 0xFF7B43B8),
    SERENE_BLUE("serene_blue", "Azul Sereno", "🌊", "Cielo tranquilo y azul cobalto", 0xFF0284C7),
    SUNSET("sunset", "Atardecer", "🌅", "Terracota cálida y ámbar dorado", 0xFFC84B31),
    NIGHT_TRANQUIL("night_tranquil", "Modo Noche / Tranquilo", "🌙", "Tonos nocturnos suaves de bajo estímulo", 0xFF5C6BC0);

    companion object {
        fun fromKey(raw: String?): ColorAccentPreset =
            entries.firstOrNull { it.key == raw } ?: THEME_DEFAULT
    }
}

@Keep
@IgnoreExtraProperties
data class FriendConnectionDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val memberUids: List<String> = emptyList(),
    val friendUid: String? = null,
    val friendHandle: String? = null,
    val friendName: String = "",
    val emoji: String = "🤝",
    val lastNoteText: String? = null,
    val lastReactionEmoji: String? = null,
    val lastInteractionMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendNoteDoc(
    @DocumentId val id: String = "",
    val connectionId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val memberUids: List<String> = emptyList(),
    val noteType: String = "note", // "note" | "greeting" | "reaction"
    val emoji: String = "👋",
    val text: String = "",
    val createdAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class SleepQualityLevel(
    val key: String,
    val label: String,
    val emoji: String,
    val gentleMessage: String
) {
    SHORT("short", "Descanso corto", "🌤️", "Dormiste poquito; tómate el día con calma."),
    LIGHT("light", "Descanso equilibrado", "✨", "Buen descanso base para empezar el día."),
    FULL("full", "Descanso completo", "🌙", "¡Sueño reparador y energía bien recargada!");

    companion object {
        fun fromKey(raw: String?): SleepQualityLevel =
            entries.firstOrNull { it.key == raw } ?: LIGHT
    }
}

@Keep
@IgnoreExtraProperties
data class SleepRecordDoc(
    @DocumentId val id: String = "",
    val coupleId: String = "",
    val userId: String = "",
    val authorName: String = "",
    val memberUids: List<String> = emptyList(),
    val dayKey: String = "",
    val bedTimeMinutes: Int = 23 * 60,
    val wakeTimeMinutes: Int = 7 * 60,
    val durationMinutes: Int = 8 * 60,
    val qualityKey: String = SleepQualityLevel.FULL.key,
    val note: String? = null,
    val loggedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isAutoDetected(): Boolean = note?.startsWith(SleepHelper.AUTO_NOTE_PREFIX) == true
    fun isHealthConnect(): Boolean = note?.contains("Health Connect", ignoreCase = true) == true
    fun isFromWatch(): Boolean = note?.contains("⌚") == true
}

object SleepHelper {
    const val AUTO_NOTE_PREFIX = "🤖"
    const val AUTO_NOTE_DEFAULT = "🤖 Detectado automáticamente por descanso del teléfono"
    const val AUTO_NOTE_HEALTH_CONNECT = "🤖 Sincronizado desde Health Connect"
    const val AUTO_NOTE_HEALTH_CONNECT_WATCH = "🤖 Sincronizado desde Health Connect ⌚"

    fun computeDurationMinutes(bedTimeMinutes: Int, wakeTimeMinutes: Int): Int {
        val safeBed = bedTimeMinutes.coerceIn(0, 1439)
        val safeWake = wakeTimeMinutes.coerceIn(0, 1439)
        val diff = if (safeWake > safeBed) safeWake - safeBed else (1440 - safeBed) + safeWake
        return diff.coerceIn(15, 1440)
    }

    fun evaluateQuality(durationMinutes: Int): SleepQualityLevel = when {
        durationMinutes < 360 -> SleepQualityLevel.SHORT
        durationMinutes < 450 -> SleepQualityLevel.LIGHT
        else -> SleepQualityLevel.FULL
    }

    fun formatDuration(durationMinutes: Int): String {
        val safe = durationMinutes.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return if (m == 0) "${h}h" else "${h}h ${m}m"
    }

    fun formatClockMinutes(minutesOfDay: Int): String {
        val safe = minutesOfDay.coerceIn(0, 1439)
        val h = safe / 60
        val m = safe % 60
        return "%02d:%02d".format(h, m)
    }
}

data class SpecialDateItem(
    val id: String,
    val label: String,
    val emoji: String,
    val daysRemaining: Long,
    val dateFormatted: String
)

data class GentleStreakSummary(
    val activeDaysStreak: Int,
    val activeLast7Days: Int,
    val activeToday: Boolean,
    val headline: String,
    val supportiveSubtitle: String
)

enum class PetGestureType {
    TAP,
    DOUBLE_TAP,
    LONG_PRESS
}

object PetReactionHelper {
    fun buildContextualBubble(
        species: PetSpecies,
        petName: String,
        status: String,
        happiness: Int,
        hunger: Int,
        gesture: PetGestureType?,
        hasUnreadNoteOrMessage: Boolean,
        partnerMoodEmoji: String?,
        hourOfDay: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    ): String {
        return when (gesture) {
            PetGestureType.DOUBLE_TAP -> when {
                status == "hungry" -> "¡Yay! Me alegraste, aunque mi pancita pide snack 🍓"
                hasUnreadNoteOrMessage -> "¡Tienes un mensaje nuevo esperándote! 💌✨"
                else -> "¡$petName da saltitos de pura felicidad por ustedes! 💖"
            }
            PetGestureType.LONG_PRESS -> when {
                hourOfDay >= 22 || hourOfDay < 6 -> "Mimos nocturnos suaves... que descansen bonito 🌙🫂"
                status == "hungry" -> "Qué apapacho tan rico... ¿me das un bocadito? 🍓"
                else -> "Ronroneo de mimos recibido... me siento muy querido 🐾💕"
            }
            PetGestureType.TAP -> when {
                status == "hungry" -> "¡Mi pancita suena! Dame un snack pronto 🍓"
                hasUnreadNoteOrMessage -> "¡Psst! Hay una nota o mensajito por leer 💌"
                hourOfDay in 6..11 -> "¡Buenos días! Hoy se siente un día lindo para conectar ☀️"
                hourOfDay >= 22 || hourOfDay < 5 -> "Buenas noches... hora de descansar bajo las estrellas 🌙"
                partnerMoodEmoji != null -> "${species.soundLine} ($partnerMoodEmoji cerca)"
                else -> species.soundLine
            }
            null -> when {
                status == "deceased" -> "Siempre vivirá en los recuerdos de su amor 🕊️"
                status == "runaway" -> "Salió a buscar comida... ¡llámalo pronto!"
                status == "hungry" -> "¡Mi pancita suena! Necesito un snack pronto 🍓"
                hasUnreadNoteOrMessage -> "¡Tócame o abre el chat: hay cariño nuevo! 💌"
                happiness >= 85 && hunger >= 70 -> when {
                    hourOfDay in 6..11 -> "¡Buenos días! $petName amaneció lleno de alegría ☀️"
                    hourOfDay >= 22 || hourOfDay < 5 -> "Hora tranquila de descanso junto a $petName 🌙"
                    else -> species.soundLine
                }
                else -> species.soundLine
            }
        }
    }
}


object HandleHelper {
    private val COMBINING_MARKS_REGEX = Regex("\\p{Mn}+")

    private fun stripDiacritics(raw: String): String {
        val decomposed = Normalizer.normalize(raw, Normalizer.Form.NFD)
        return COMBINING_MARKS_REGEX.replace(decomposed, "")
    }

    fun normalizeHandleKey(raw: String): String {
        val cleaned = stripDiacritics(raw)
            .trim()
            .dropWhile { it == '@' || it.isWhitespace() }
            .replace(Regex("\\s+"), "")
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9_]"), "")
        return cleaned.take(32)
    }

    /**
     * Returns UI display label with a single leading `@` in lowercase (preserving valid dots),
     * while preserving `uid:...` fallback labels without prepending `@`.
     */
    fun formatHandleDisplay(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        if (trimmed.startsWith("uid:", ignoreCase = true)) {
            return "uid:${trimmed.substring(4).trim().take(28)}"
        }
        val clean = UsernameHelper.sanitizeFallback(trimmed)
        if (clean.isNotBlank()) return "@$clean"
        val legacy = normalizeHandleKey(trimmed)
        return if (legacy.isNotBlank()) "@$legacy" else ""
    }

    fun buildDefaultHandleCandidate(name: String, uid: String, attempt: Int = 0): String {
        val base = stripDiacritics(name)
            .trim()
            .split(Regex("\\s+"))
            .firstOrNull()
            .orEmpty()
            .replace(Regex("[^a-zA-Z0-9]"), "")
            .lowercase(Locale.ROOT)
            .take(14)
            .ifBlank { "amor" }
        val digits = ((uid.hashCode() and 0x7FFFFFFF) % 90 + 10 + attempt * 7) % 100
        val suffix = if (attempt <= 1) "$digits" else "${digits}${attempt}"
        return "$base$suffix"
    }
}

object UsernameHelper {
    private val VALID_REGEX = Regex("^[a-z0-9._]+$")
    private val COMBINING_MARKS_REGEX = Regex("\\p{Mn}+")

    private fun stripDiacritics(raw: String): String {
        val decomposed = Normalizer.normalize(raw, Normalizer.Form.NFD)
        return COMBINING_MARKS_REGEX.replace(decomposed, "")
    }

    /**
     * Canonical storage/lookup normalizer: strips accents, leading `@` and whitespace,
     * removes internal whitespace, and lowercases using Locale.ROOT.
     * Does NOT silently drop invalid punctuation so validationError() can reject it explicitly.
     */
    fun normalize(raw: String): String {
        return stripDiacritics(raw)
            .trim()
            .dropWhile { it == '@' || it.isWhitespace() }
            .replace(Regex("\\s+"), "")
            .lowercase(Locale.ROOT)
    }

    fun sanitizeInput(raw: String): String {
        return stripDiacritics(raw)
            .dropWhile { it == '@' || it.isWhitespace() }
            .replace(Regex("\\s+"), "")
            .lowercase(Locale.ROOT)
            .take(20)
    }

    fun sanitizeFallback(raw: String): String {
        return normalize(raw)
            .replace(Regex("[^a-z0-9._]"), "")
            .trim('.')
            .take(20)
    }

    fun formatWithAt(raw: String): String {
        val clean = normalize(raw)
        return if (clean.isBlank()) "" else "@$clean"
    }

    fun isValidFormat(normalized: String): Boolean {
        return normalized.length in 3..20 &&
            normalized != "." &&
            normalized != ".." &&
            VALID_REGEX.matches(normalized)
    }

    fun validationError(raw: String): String? {
        val normalized = normalize(raw)
        return when {
            normalized.isBlank() -> "Escribe un nombre de usuario (3 a 20 caracteres)."
            normalized == "." || normalized == ".." -> "No puedes usar '.' ni '..' como @usuario."
            !VALID_REGEX.matches(normalized) -> "Solo se permiten letras a-z, números 0-9, punto (.) y guion bajo (_)."
            normalized.length < 3 -> "Debe tener al menos 3 caracteres."
            normalized.length > 20 -> "Máximo 20 caracteres permitidos."
            else -> null
        }
    }
}

sealed interface UsernameAvailabilityState {
    data object Idle : UsernameAvailabilityState
    data class Invalid(val reason: String) : UsernameAvailabilityState
    data class Checking(val normalized: String) : UsernameAvailabilityState
    data class Available(val normalized: String) : UsernameAvailabilityState
    data class Taken(val normalized: String) : UsernameAvailabilityState
    data class SameAsCurrent(val normalized: String) : UsernameAvailabilityState
    data class Error(val message: String) : UsernameAvailabilityState
}

object NumericUidHelper {
    private val NUMERIC_UID_REGEX = Regex("^[0-9]{9}$")

    fun fromUid(rawUid: String, attempt: Int = 0): String {
        val clean = rawUid.trim()
        if (clean.isEmpty()) return ""
        val seed = if (attempt <= 0) clean else "$clean#$attempt"
        val bytes = seed.toByteArray(Charsets.UTF_8)
        var hash = 0x811c9dc5u
        for (b in bytes) {
            hash = (hash xor (b.toUInt() and 0xFFu)) * 0x01000193u
        }
        val nineDigits = (hash % 900_000_000u) + 100_000_000u
        return nineDigits.toString()
    }

    fun normalizeNumericUid(raw: String): String? {
        val stripped = raw.trim()
            .removePrefix("#")
            .removePrefix("@")
            .replace(" ", "")
            .replace("-", "")
        return stripped.takeIf { NUMERIC_UID_REGEX.matches(it) }
    }

    fun candidateNumericUids(rawUid: String, maxAttempts: Int = 6): List<String> {
        val clean = rawUid.trim()
        if (clean.isEmpty()) return emptyList()
        return (0 until maxAttempts).map { fromUid(clean, it) }.distinct()
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val myLoveId: String = "",
    val username: String = "",
    val usernameLower: String = "",
    val handle: String = "",
    val handleKey: String = "",
    val coupleId: String = "",
    val partnerLoveId: String = "",
    val partnerUid: String = "",
    val partnerHandle: String = "",
    val fcmToken: String = "",
    val avatarBase64: String? = null,
    val photoUrl: String? = null,
    val boyfriendName: String = "Tú",
    val girlfriendName: String = "Mi Amor",
    val girlfriendNickname: String = "Mi Vida",
    val anniversaryMillis: Long = System.currentTimeMillis() - 86_400_000L * 180L,
    val reunionMillis: Long = System.currentTimeMillis() + 86_400_000L * 14L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveNormalizedUsername(): String {
        val candidates = listOf(username, usernameLower, handle, handleKey)
        for (raw in candidates) {
            val norm = UsernameHelper.normalize(raw)
            if (UsernameHelper.isValidFormat(norm)) return norm
        }
        return HandleHelper.normalizeHandleKey(handleKey)
            .takeIf { it.length >= 3 }
            .orEmpty()
    }

    fun effectiveHandleDisplay(): String {
        val norm = effectiveNormalizedUsername()
        return if (norm.isNotBlank()) "@$norm" else HandleHelper.formatHandleDisplay(handle)
    }
}

@Keep
@IgnoreExtraProperties
data class UserPreferencesDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val themePreset: String? = null,
    val colorAccent: String? = null,
    val fontPreset: String? = null,
    val appLanguage: String? = null,
    val quietMode: Boolean? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserHandleDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val handle: String = "",
    val handleKey: String = "",
    val displayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendshipRequestDoc(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val fromHandle: String = "",
    val fromName: String = "",
    val toUid: String = "",
    val toHandle: String = "",
    val toName: String = "",
    val relationshipMode: String = "distance", // "distance" | "nearby"
    val coupleId: String = "",
    val status: String = "pending", // "pending", "accepted", "rejected", "cancelled", "linked"
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoveCodeDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val displayName: String = "",
    val coupleId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoupleRoomDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val memberUids: List<String> = emptyList(),
    val relationshipMode: String = "distance", // "distance" | "nearby"
    val petSpecies: String = "chick",
    val petName: String = "Pío",
    val petOutfit: String = "crown",
    val petHappiness: Long = 85L,
    val petEnergy: Long = 85L,
    val petHunger: Long = 80L,
    val petLastFedAtMillis: Long? = null,
    val petLastCaredAtMillis: Long? = null,
    val petStageBonusXp: Long = 0L,
    val petStatus: String = "active",
    val petCoins: Long = 120L,
    val petUnlockedOutfits: String = "crown,bow",
    val reunionMillis: Long = System.currentTimeMillis() + 86_400_000L * 14L,
    val coupleTastes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoupleMemberStatusDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberUids: List<String> = emptyList(),
    val displayName: String = "",
    val moodEmoji: String = "🥰",
    val moodLabel: String = "Feliz contigo",
    val moodNote: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val cityLabel: String? = null,
    val locationShared: Boolean = false,
    val locationUpdatedAtMillis: Long? = null,
    val batteryPercent: Long? = null,
    val charging: Boolean? = null,
    val photoUrl: String? = null,
    val avatarBase64: String? = null,
    val onlineNow: Boolean? = null,
    val lastActiveAtMillis: Long? = null,
    val typingUntilMillis: Long? = null,
    val lastReadChatMillis: Long? = null,
    val readReceiptsEnabled: Boolean? = null,
    val lastHugAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoupleChatMessageDoc(
    @DocumentId val id: String = "",
    val coupleId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val memberUids: List<String> = emptyList(),
    val messageText: String = "",
    val stickerEmoji: String? = null,
    val msgType: String = "text",
    val audioBase64: String? = null,
    val audioDurationSec: Long? = null,
    val imageBase64: String? = null,
    val mediaUrl: String? = null,
    val replyToId: String? = null,
    val replyToSenderName: String? = null,
    val replyToPreview: String? = null,
    val heartReaction: Boolean = false,
    val reactionEmoji: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class PendingChatMessage(
    val id: String,
    val coupleId: String,
    val senderUid: String,
    val senderName: String,
    val messageText: String,
    val stickerEmoji: String? = null,
    val msgType: String = "text",
    val audioBase64: String? = null,
    val audioDurationSec: Long? = null,
    val imageBase64: String? = null,
    val mediaUrl: String? = null,
    val replyToId: String? = null,
    val replyToSenderName: String? = null,
    val replyToPreview: String? = null,
    val createdAtMs: Long = System.currentTimeMillis(),
    val status: String = STATUS_PENDING
) {
    val isFailed: Boolean get() = status == STATUS_FAILED || status == STATUS_OFFLINE
    val isOfflineQueued: Boolean get() = status == STATUS_OFFLINE

    fun toChatDoc(): CoupleChatMessageDoc = CoupleChatMessageDoc(
        id = id,
        coupleId = coupleId,
        senderUid = senderUid,
        senderName = senderName,
        messageText = messageText.ifBlank { stickerEmoji.orEmpty() },
        stickerEmoji = stickerEmoji,
        msgType = msgType,
        audioBase64 = audioBase64,
        audioDurationSec = audioDurationSec,
        imageBase64 = imageBase64,
        mediaUrl = mediaUrl,
        replyToId = replyToId,
        replyToSenderName = replyToSenderName,
        replyToPreview = replyToPreview,
        createdAt = Timestamp(Date(createdAtMs))
    )

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("coupleId", coupleId)
        put("senderUid", senderUid)
        put("senderName", senderName)
        put("messageText", messageText)
        if (!stickerEmoji.isNullOrBlank()) put("stickerEmoji", stickerEmoji)
        put("msgType", msgType)
        if (!audioBase64.isNullOrBlank() && audioBase64.length <= 120_000) put("audioBase64", audioBase64)
        if (audioDurationSec != null) put("audioDurationSec", audioDurationSec)
        if (!imageBase64.isNullOrBlank() && imageBase64.length <= 120_000) put("imageBase64", imageBase64)
        if (!mediaUrl.isNullOrBlank()) put("mediaUrl", mediaUrl)
        if (!replyToId.isNullOrBlank()) put("replyToId", replyToId)
        if (!replyToSenderName.isNullOrBlank()) put("replyToSenderName", replyToSenderName)
        if (!replyToPreview.isNullOrBlank()) put("replyToPreview", replyToPreview)
        put("createdAtMs", createdAtMs)
        put("status", status)
    }

    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_FAILED = "failed"
        const val STATUS_OFFLINE = "offline"

        fun encodeList(items: List<PendingChatMessage>): String {
            val arr = JSONArray()
            items.takeLast(30).forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun decodeList(raw: String): List<PendingChatMessage> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                val out = mutableListOf<PendingChatMessage>()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id").trim()
                    val coupleId = o.optString("coupleId").trim()
                    val senderUid = o.optString("senderUid").trim()
                    if (id.isBlank() || coupleId.isBlank() || senderUid.isBlank()) continue
                    out.add(
                        PendingChatMessage(
                            id = id,
                            coupleId = coupleId,
                            senderUid = senderUid,
                            senderName = o.optString("senderName", "Tú"),
                            messageText = o.optString("messageText", ""),
                            stickerEmoji = o.optString("stickerEmoji").takeIf { it.isNotBlank() },
                            msgType = o.optString("msgType", "text").ifBlank { "text" },
                            audioBase64 = o.optString("audioBase64").takeIf { it.isNotBlank() },
                            audioDurationSec = if (o.has("audioDurationSec") && !o.isNull("audioDurationSec")) o.optLong("audioDurationSec") else null,
                            imageBase64 = o.optString("imageBase64").takeIf { it.isNotBlank() },
                            mediaUrl = o.optString("mediaUrl").takeIf { it.isNotBlank() },
                            replyToId = o.optString("replyToId").takeIf { it.isNotBlank() },
                            replyToSenderName = o.optString("replyToSenderName").takeIf { it.isNotBlank() },
                            replyToPreview = o.optString("replyToPreview").takeIf { it.isNotBlank() },
                            createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
                            status = o.optString("status", STATUS_FAILED).ifBlank { STATUS_FAILED }
                        )
                    )
                }
                out
            }.getOrDefault(emptyList())
        }
    }
}

@Keep
@IgnoreExtraProperties
data class CoupleMemoryDoc(
    @DocumentId val id: String = "",
    val coupleId: String = "",
    val authorUid: String = "",
    val memberUids: List<String> = emptyList(),
    val memoryType: String = "note",
    val title: String = "",
    val body: String = "",
    val category: String? = null,
    val emoji: String? = null,
    val imageBase64: String? = null,
    val mediaUrl: String? = null,
    val audioBase64: String? = null,
    val audioDurationSec: Long? = null,
    val openedByUid: String? = null,
    val openedAtMillis: Long? = null,
    val eventTimestamp: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BlindQuestionAnswerDoc(
    @DocumentId val id: String = "",
    val coupleId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val memberUids: List<String> = emptyList(),
    val dayKey: String = "",
    val questionId: String = "",
    val questionText: String = "",
    val answerText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoupleRecipeDoc(
    @DocumentId val id: String = "",
    val coupleId: String = "",
    val authorUid: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val ingredients: String = "",
    val notes: String? = null,
    val emoji: String? = "🍝",
    val status: String = "pending", // "pending" | "completed"
    val completedByUid: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoupleWishlistItemDoc(
    @DocumentId val id: String = "",
    val coupleId: String = "",
    val authorUid: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val details: String? = null,
    val category: String? = null,
    val emoji: String? = "🌟",
    val status: String = "pending", // "pending" | "completed"
    val completedByUid: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class LoveCategory(val title: String, val emoji: String) {
    GOOD_MORNING("Buenos Días", "☀️"),
    LOVE_NOTES("Cartas de Amor", "💌"),
    DISTANCE("Amor a Distancia", "🌍"),
    GOOD_NIGHT("Buenas Noches", "🌙")
}

data class LoveMessage(
    val id: String,
    val title: String,
    val text: String,
    val signOff: String,
    val emoji: String,
    val category: LoveCategory
)

data class CoupleQuestion(
    val id: String,
    val category: String,
    val question: String
)

data class MoodOption(
    val emoji: String,
    val label: String
)

enum class PetSpecies(val key: String, val displayName: String, val emoji: String, val soundLine: String) {
    CHICK("chick", "Pollito", "🐥", "¡Pío pío! Te mando un piquito de amor"),
    KITTY("kitty", "Gatito", "🐱", "Miau~ Ronroneando por ustedes"),
    PUPPY("puppy", "Perrito", "🐶", "¡Guau! Muevo la colita feliz por su amor"),
    BUNNY("bunny", "Conejito", "🐰", "Saltando de emoción por su próximo abrazo"),
    BEAR("bear", "Osito", "🐻", "Abrazote de oso cálido en camino"),
    FOX("fox", "Zorrito", "🦊", "¡Astuto y enamorado como ustedes!"),
    PANDA("panda", "Panda", "🐼", "Relajado esperando su cita especial"),
    KOALA("koala", "Koala", "🐨", "Abrazadito como koala contigo"),
    PENGUIN("penguin", "Pingüino", "🐧", "El pingüino solo elige una pareja para siempre"),
    OTTER("otter", "Nutria", "🦦", "Tomados de la mano para no separarse"),
    LION("lion", "Leoncito", "🦁", "¡Rugiendo amor por toda la distancia!"),
    HAMSTER("hamster", "Hámster", "🐹", "Cachetes llenos de besitos guardados"),
    OWL("owl", "Búho", "🦉", "Cuidando sus noches bajo las estrellas"),
    DINO("dino", "Dinosaurio", "🦖", "¡Te amo tamaño dinosaurio!"),
    SEAL("seal", "Foca", "🦭", "¡Arf arf! Te mando un aplauso de foca lleno de amor"),
    WOLF("wolf", "Lobito", "🐺", "¡Auuu! Siempre cuidando tu corazón bajo la luna"),
    FROG("frog", "Ranita", "🐸", "¡Croac croac! Saltando feliz hasta tu corazón"),
    DOLPHIN("dolphin", "Delfín", "🐬", "¡Iiik! Nadando junto a ti en cada ola"),
    TIGER("tiger", "Tigrito", "🐯", "¡Grrr! Rayas llenas de fuerza y cariño"),
    ELEPHANT("elephant", "Elefantito", "🐘", "¡Prrruu! Nunca olvido cuánto te amo")
}

enum class PetOutfit(
    val key: String,
    val displayName: String,
    val emoji: String,
    val category: String,
    val priceCoins: Int
) {
    CROWN("crown", "Corona Real", "👑", "Coronas", 0),
    BOW("bow", "Moñito Rosa", "🎀", "Gorros", 0),
    FLOWER("flower", "Flor Sakura", "🌸", "Gorros", 25),
    STAR("star", "Collar Estrella", "⭐", "Collares", 30),
    HEART("heart", "Collar Corazón", "💖", "Collares", 35),
    SCARF("scarf", "Bufanda Cálida", "🧣", "Bufandas", 40),
    GLASSES("glasses", "Lentes Cool", "🕶️", "Lentes", 45),
    BUTTERFLY("butterfly", "Mariposa", "🦋", "Gorros", 50),
    HEART_GLASSES("heart_glasses", "Lentes Corazón", "😍", "Lentes", 55),
    TOPHAT("tophat", "Sombrero", "🎩", "Gorros", 60),
    CHEF_HAT("chef_hat", "Gorro Chef", "👨‍🍳", "Gorros", 65),
    HEADPHONES("headphones", "Audífonos", "🎧", "Accesorios", 65),
    COZY_SWEATER("cozy_sweater", "Suéter Amor", "🧶", "Trajes", 70),
    EXPLORER_HAT("explorer_hat", "Sombrero Viajero", "🧭", "Gorros", 75),
    HERO_CAPE("hero_cape", "Capa Héroe", "🦸", "Trajes", 80),
    ANGEL_WINGS("angel_wings", "Alas Celestiales", "🪽", "Trajes", 95),
    VAULT_SUIT("vault_suit", "Traje Refugio", "🛡️", "Trajes", 110)
}

enum class PetGrowthStage(
    val stageNumber: Int,
    val title: String,
    val badgeEmoji: String,
    val scaleFactor: Float,
    val minScore: Int
) {
    BABY(1, "Bebé Tierno", "🍼", 0.80f, 0),
    JUVENILE(2, "Cachorro Enamorado", "🌱", 0.90f, 30),
    COMPANION(3, "Compañero Fiel", "💞", 1.00f, 120),
    GUARDIAN(4, "Guardián del Amor", "👑", 1.12f, 365)
}

data class PetComputedState(
    val species: PetSpecies,
    val outfit: PetOutfit,
    val petName: String,
    val stage: PetGrowthStage,
    val level: Int,
    val effectiveHunger: Int,
    val effectiveHappiness: Int,
    val effectiveEnergy: Int,
    val status: String, // "active", "hungry", "runaway", "deceased"
    val hoursSinceFed: Long,
    val hoursUntilRunaway: Long,
    val hoursUntilDeceased: Long,
    val relationshipDays: Long,
    val bonusXp: Int,
    val coins: Int,
    val unlockedOutfits: Set<String>
)

object PetLifecycleHelper {
    const val RUNAWAY_HOURS = 48L
    const val DECEASED_HOURS = 96L

    fun parseUnlockedOutfits(rawCsv: String?): Set<String> {
        val parsed = rawCsv.orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toMutableSet()
        parsed.add(PetOutfit.CROWN.key)
        parsed.add(PetOutfit.BOW.key)
        return parsed
    }

    fun compute(room: CoupleRoomDoc?, daysTogether: Long, nowMillis: Long = System.currentTimeMillis()): PetComputedState {
        val safeRoom = room ?: CoupleRoomDoc()
        val species = when (safeRoom.petSpecies) {
            "gray_bear", "oso_gris" -> PetSpecies.WOLF
            else -> PetSpecies.entries.firstOrNull { it.key == safeRoom.petSpecies } ?: PetSpecies.CHICK
        }
        val outfit = PetOutfit.entries.firstOrNull { it.key == safeRoom.petOutfit } ?: PetOutfit.CROWN
        val lastFed = safeRoom.petLastFedAtMillis
            ?: safeRoom.updatedAt?.toDate()?.time
            ?: nowMillis
        val elapsedHours = ((nowMillis - lastFed).coerceAtLeast(0L)) / 3_600_000L

        val hungerDecay = (elapsedHours * 2L).toInt()
        val happinessDecay = (elapsedHours * 1.2f).toInt()
        val effectiveHunger = (safeRoom.petHunger.toInt() - hungerDecay).coerceIn(0, 100)
        val effectiveHappiness = (safeRoom.petHappiness.toInt() - happinessDecay).coerceIn(0, 100)
        val effectiveEnergy = safeRoom.petEnergy.toInt().coerceIn(0, 100)

        val status = when {
            safeRoom.petStatus == "deceased" || elapsedHours >= DECEASED_HOURS -> "deceased"
            safeRoom.petStatus == "runaway" || elapsedHours >= RUNAWAY_HOURS -> "runaway"
            effectiveHunger < 25 || elapsedHours >= 24L -> "hungry"
            else -> "active"
        }

        val safeDays = daysTogether.coerceAtLeast(1L)
        val bonusXp = safeRoom.petStageBonusXp.toInt().coerceAtLeast(0)
        val growthScore = safeDays.toInt() + (bonusXp / 5)
        val stage = PetGrowthStage.entries.lastOrNull { growthScore >= it.minScore } ?: PetGrowthStage.BABY
        val level = ((growthScore / 15) + 1).coerceIn(1, 99)

        return PetComputedState(
            species = species,
            outfit = outfit,
            petName = safeRoom.petName.ifBlank { species.displayName },
            stage = stage,
            level = level,
            effectiveHunger = effectiveHunger,
            effectiveHappiness = effectiveHappiness,
            effectiveEnergy = effectiveEnergy,
            status = status,
            hoursSinceFed = elapsedHours,
            hoursUntilRunaway = (RUNAWAY_HOURS - elapsedHours).coerceAtLeast(0L),
            hoursUntilDeceased = (DECEASED_HOURS - elapsedHours).coerceAtLeast(0L),
            relationshipDays = safeDays,
            bonusXp = bonusXp,
            coins = safeRoom.petCoins.toInt().coerceAtLeast(0),
            unlockedOutfits = parseUnlockedOutfits(safeRoom.petUnlockedOutfits)
        )
    }
}

data class KaraokeSong(
    val id: String,
    val title: String,
    val artist: String,
    val playlist: String,
    val lyrics: List<String>,
    val emoji: String = "🎤",
    val youtubeUrl: String = "",
    val spotifyUrl: String = ""
)

data class FitnessChallenge(
    val id: String,
    val title: String,
    val durationMinutes: Int,
    val kcalEstimate: Int,
    val description: String,
    val emoji: String
)

data class RomanticSpotCategory(
    val id: String,
    val title: String,
    val mapsQuery: String,
    val description: String,
    val emoji: String
)

data class RomanticSpotIdea(
    val id: String,
    val categoryId: String,
    val title: String,
    val spotType: String,
    val description: String,
    val photoTip: String,
    val mapsSearchTerms: String,
    val emoji: String
)

object CoupleContentRepository {
    val moodOptions = listOf(
        MoodOption("🥺", "Extrañándote"),
        MoodOption("💭", "Pensando en ti"),
        MoodOption("🥰", "Feliz contigo"),
        MoodOption("🤗", "Necesito un abrazo"),
        MoodOption("💋", "Mandando besos"),
        MoodOption("😴", "Con sueño")
    )

    val starterKaraokeSongs = listOf(
        KaraokeSong(
            id = "k1",
            title = "Contigo Bajo la Misma Luna",
            artist = "Dueto Romántico",
            playlist = "Románticas",
            lyrics = listOf(
                "🎤 [Tú]: Miro al cielo y sé que tú también estás mirando...",
                "💞 [Tu Pareja]: Cada kilómetro se borra cuando escucho tu voz...",
                "✨ [Juntos]: ¡No hay distancia que apague nuestro corazón!",
                "🎶 [Tú]: Guardo cada abrazo para el día de nuestro encuentro...",
                "💖 [Juntos]: ¡Contigo siempre, bajo la misma luna!"
            ),
            emoji = "🌙",
            youtubeUrl = "https://music.youtube.com/search?q=baladas+romanticas+en+espanol+dueto",
            spotifyUrl = "https://open.spotify.com/search/baladas%20romanticas%20dueto"
        ),
        KaraokeSong(
            id = "k2",
            title = "Café de la Mañana Juntos",
            artist = "Playlist Acústica",
            playlist = "Para Despertar",
            lyrics = listOf(
                "☀️ [Tú]: Buenos días, mi vida, ¿cómo amaneciste hoy?",
                "☕ [Tu Pareja]: Pensando en tu sonrisa desde que salió el sol...",
                "✨ [Juntos]: ¡Un café virtual y mil besos por videollamada!",
                "🎸 [Tú]: Qué suerte la mía de despertar eligiéndote otra vez."
            ),
            emoji = "☕",
            youtubeUrl = "https://music.youtube.com/search?q=musica+acustica+romantica+buenos+dias",
            spotifyUrl = "https://open.spotify.com/search/acustica%20romantica%20buenos%20dias"
        ),
        KaraokeSong(
            id = "k3",
            title = "Baila Conmigo en Llamada",
            artist = "Ritmo en Pareja",
            playlist = "Fiesta y Baile",
            lyrics = listOf(
                "💃 [Tú]: Sube el volumen, hoy bailamos aunque estemos lejos...",
                "🕺 [Tu Pareja]: Dos pasos a la izquierda y una vuelta con sonrisa...",
                "🎶 [Juntos]: ¡Nuestro salón es la pista más bonita del mundo!"
            ),
            emoji = "💃",
            youtubeUrl = "https://music.youtube.com/search?q=pop+latino+alegre+para+bailar+en+pareja",
            spotifyUrl = "https://open.spotify.com/search/pop%20latino%20bailar%20pareja"
        ),
        KaraokeSong(
            id = "k4",
            title = "Kilómetros de Ternura",
            artist = "Sesión Lo-Fi",
            playlist = "Noche de Lluvia",
            lyrics = listOf(
                "🌧️ [Tú]: Afuera llueve suave y escucho tu respiración...",
                "🎧 [Tu Pareja]: Pon play a la canción que guardamos para hoy...",
                "💙 [Juntos]: Cierro los ojos y te siento cerquita del corazón."
            ),
            emoji = "🌧️",
            youtubeUrl = "https://music.youtube.com/search?q=pop+suave+romantico+noche+de+lluvia",
            spotifyUrl = "https://open.spotify.com/search/pop%20suave%20noche%20de%20lluvia"
        ),
        KaraokeSong(
            id = "k5",
            title = "Nuestra Canción de Viaje",
            artist = "Indie Roadtrip",
            playlist = "Aventura",
            lyrics = listOf(
                "🚗 [Tú]: Ventanas abajo, el mapa abierto y tu mano aquí...",
                "🌅 [Tu Pareja]: Cualquier destino vale si lo cantamos juntos...",
                "✨ [Juntos]: ¡Suban el coro que esta historia apenas comienza!"
            ),
            emoji = "🚗",
            youtubeUrl = "https://music.youtube.com/search?q=indie+pop+romantico+en+espanol+viaje",
            spotifyUrl = "https://open.spotify.com/search/indie%20pop%20romantico%20viaje"
        ),
        KaraokeSong(
            id = "k6",
            title = "Estrellas en la Ventana",
            artist = "Bolero Moderno",
            playlist = "Románticas",
            lyrics = listOf(
                "✨ [Tú]: Conté mil estrellas esperando escuchar tu voz...",
                "🌹 [Tu Pareja]: Cada latido me recuerda por qué te elegí...",
                "💞 [Juntos]: Que nunca falte música en nuestra sala privada."
            ),
            emoji = "🌟",
            youtubeUrl = "https://music.youtube.com/search?q=boleros+modernos+romanticos",
            spotifyUrl = "https://open.spotify.com/search/boleros%20modernos%20romanticos"
        ),
        KaraokeSong(
            id = "k7",
            title = "Risas de Medianoche",
            artist = "Pop Nostálgico",
            playlist = "Clásicos Retro",
            lyrics = listOf(
                "🕹️ [Tú]: Son las doce y seguimos riendo sin querer colgar...",
                "🌙 [Tu Pareja]: Que el reloj avance, contigo el tiempo se detiene...",
                "💫 [Juntos]: ¡Otro dueto más antes de irnos a dormir!"
            ),
            emoji = "🌃",
            youtubeUrl = "https://music.youtube.com/search?q=baladas+retro+espanol+para+cantar",
            spotifyUrl = "https://open.spotify.com/search/baladas%20retro%20espanol%20cantar"
        ),
        KaraokeSong(
            id = "k8",
            title = "Promesa de Domingo",
            artist = "Guitarra y Voz",
            playlist = "Para Despertar",
            lyrics = listOf(
                "🎸 [Tú]: Domingo lento con olor a pan tostado y calma...",
                "💛 [Tu Pareja]: Me encanta compartir hasta los silencios contigo...",
                "☀️ [Juntos]: Qué bonito es construir hogar a tu lado."
            ),
            emoji = "🎸",
            youtubeUrl = "https://music.youtube.com/search?q=musica+romantica+guitarra+y+voz",
            spotifyUrl = "https://open.spotify.com/search/romantica%20guitarra%20y%20voz"
        ),
        KaraokeSong(
            id = "k9",
            title = "Fuego Lento y Sonrisas",
            artist = "R&B Latino",
            playlist = "Fiesta y Baile",
            lyrics = listOf(
                "🔥 [Tú]: Con una mirada basta para encender la noche...",
                "🎶 [Tu Pareja]: Sigue este ritmo suave que escribí pensando en ti...",
                "💘 [Juntos]: ¡Bailamos juntos hasta que salga el sol!"
            ),
            emoji = "🔥",
            youtubeUrl = "https://music.youtube.com/search?q=r%26b+romantico+en+espanol",
            spotifyUrl = "https://open.spotify.com/search/r%26b%20romantico%20espanol"
        ),
        KaraokeSong(
            id = "k10",
            title = "Abrazo en Notas de Voz",
            artist = "Dúo de Corazón",
            playlist = "Románticas",
            lyrics = listOf(
                "🎙️ [Tú]: Te dejo este verso guardado para cuando me extrañes...",
                "💌 [Tu Pareja]: Lo escucho cada noche antes de cerrar los ojos...",
                "🫂 [Juntos]: ¡Nunca estamos lejos si nos cantamos al oído!"
            ),
            emoji = "🎙️",
            youtubeUrl = "https://music.youtube.com/search?q=duetos+romanticos+espanol+karaoke",
            spotifyUrl = "https://open.spotify.com/search/duetos%20romanticos%20espanol"
        )
    )

    val fitnessChallenges = listOf(
        FitnessChallenge(
            id = "f1",
            title = "Caminata Romántica Sincronizada",
            durationMinutes = 20,
            kcalEstimate = 110,
            description = "Salgan a caminar al mismo tiempo mientras hablan por llamada o comparten fotos de paisajes.",
            emoji = "🚶‍♀️"
        ),
        FitnessChallenge(
            id = "f2",
            title = "Estiramiento y Yoga en Pareja",
            durationMinutes = 12,
            kcalEstimate = 45,
            description = "Respiren juntos y estiren cuello, espalda y hombros antes de dormir.",
            emoji = "🧘"
        ),
        FitnessChallenge(
            id = "f3",
            title = "Reto Cardio: Baile Libre",
            durationMinutes = 15,
            kcalEstimate = 135,
            description = "Pongan su playlist favorita de karaoke y bailen sin parar durante 3 canciones.",
            emoji = "💃"
        ),
        FitnessChallenge(
            id = "f4",
            title = "Circuito Fuerza en Pareja",
            durationMinutes = 10,
            kcalEstimate = 95,
            description = "3 rondas: 15 sentadillas, 10 flexiones suaves y 30 seg de plancha motivándose juntos.",
            emoji = "💪"
        ),
        FitnessChallenge(
            id = "f5",
            title = "Trote Suave al Atardecer",
            durationMinutes = 25,
            kcalEstimate = 210,
            description = "Corran o troten a su ritmo y al terminar envíen una selfie sudando al chat.",
            emoji = "🏃"
        )
    )

    val romanticSpotCategories = listOf(
        RomanticSpotCategory(
            id = "viewpoints",
            title = "Paisajes y Miradores",
            mapsQuery = "mirador paisajes bonitos vista panoramica atardecer",
            description = "Miradores, cerros y vistas panorámicas ideales para fotos en pareja",
            emoji = "🌄"
        ),
        RomanticSpotCategory(
            id = "cafes",
            title = "Cafés Acogedores",
            mapsQuery = "cafeteria bonita acogedora terraza parejas",
            description = "Cafecitos cálidos y rincones tranquilos para platicar sin prisa",
            emoji = "☕"
        ),
        RomanticSpotCategory(
            id = "parks",
            title = "Parques y Picnic",
            mapsQuery = "parque jardin botanico bonito caminar pareja",
            description = "Jardines, paseos arbolados y áreas verdes para picnic o caminata",
            emoji = "🌿"
        ),
        RomanticSpotCategory(
            id = "dinner",
            title = "Citas Tranquilas",
            mapsQuery = "restaurante bistro terraza luces romantico parejas",
            description = "Terrazas iluminadas, bistrós tranquilos y cenas con encanto",
            emoji = "🕯️"
        ),
        RomanticSpotCategory(
            id = "sunset",
            title = "Paseos y Fotos",
            mapsQuery = "lago malecon centro historico paseo bonito fotos",
            description = "Paseos peatonales, lagos y rincones fotogénicos al atardecer",
            emoji = "📸"
        )
    )

    val romanticSpotIdeas = listOf(
        RomanticSpotIdea(
            id = "spot_v1",
            categoryId = "viewpoints",
            title = "Mirador al Atardecer",
            spotType = "Vista panorámica",
            description = "Suban antes de que caiga el sol para ver cómo cambian los colores del cielo juntos.",
            photoTip = "Foto sugerida: silueta abrazados con el horizonte dorado detrás.",
            mapsSearchTerms = "mirador vista panoramica atardecer",
            emoji = "🌇"
        ),
        RomanticSpotIdea(
            id = "spot_v2",
            categoryId = "viewpoints",
            title = "Cerro o Colina Natural",
            spotType = "Naturaleza y aire libre",
            description = "Un respiro tranquilo lejos del tráfico con vista amplia de la ciudad o montañas.",
            photoTip = "Foto sugerida: selfie con bebidas calientes y el paisaje de fondo.",
            mapsSearchTerms = "cerro mirador natural parque panoramico",
            emoji = "⛰️"
        ),
        RomanticSpotIdea(
            id = "spot_v3",
            categoryId = "viewpoints",
            title = "Terraza o Mirador Nocturno",
            spotType = "Luces de ciudad",
            description = "Ideal para ir de noche, ver las luces encendidas y conversar con calma.",
            photoTip = "Foto sugerida: retrato suave usando las luces de la ciudad como bokeh.",
            mapsSearchTerms = "mirador nocturno terraza vista ciudad",
            emoji = "🌃"
        ),
        RomanticSpotIdea(
            id = "spot_c1",
            categoryId = "cafes",
            title = "Café con Jardín o Patio",
            spotType = "Cafetería acogedora",
            description = "Mesitas rodeadas de plantas y luz cálida para compartir un postre y café.",
            photoTip = "Foto sugerida: sus dos tazas juntas con sus manos entrelazadas.",
            mapsSearchTerms = "cafeteria jardin patio acogedora bonita",
            emoji = "🪴"
        ),
        RomanticSpotIdea(
            id = "spot_c2",
            categoryId = "cafes",
            title = "Café de Especialidad y Panadería",
            spotType = "Cita tranquila",
            description = "Aroma a café recién molido, pan artesanal y ambiente relajado para dos.",
            photoTip = "Foto sugerida: mesa de ventana con luz natural de tarde.",
            mapsSearchTerms = "cafeteria especialidad panaderia artesanal bonita",
            emoji = "🥐"
        ),
        RomanticSpotIdea(
            id = "spot_c3",
            categoryId = "cafes",
            title = "Librería Café o Rincón Bohemio",
            spotType = "Ambiente tranquilo",
            description = "Elijan un libro o escríbanse una notita mientras toman chocolate o té caliente.",
            photoTip = "Foto sugerida: sosteniendo sus libros favoritos junto al café.",
            mapsSearchTerms = "cafe libreria ambiente tranquilo parejas",
            emoji = "📚"
        ),
        RomanticSpotIdea(
            id = "spot_p1",
            categoryId = "parks",
            title = "Jardín Botánico o Invernadero",
            spotType = "Rincón para fotos",
            description = "Senderos llenos de flores, arcos verdes y rincones hermosos para caminar despacio.",
            photoTip = "Foto sugerida: caminando de la mano entre flores y árboles.",
            mapsSearchTerms = "jardin botanico invernadero flores parque",
            emoji = "🌺"
        ),
        RomanticSpotIdea(
            id = "spot_p2",
            categoryId = "parks",
            title = "Pradera para Picnic en Pareja",
            spotType = "Picnic romántico",
            description = "Lleven manta, fruta fresca y su música favorita para pasar una tarde sin prisas.",
            photoTip = "Foto sugerida: toma cenital de la manta de picnic con sus snacks.",
            mapsSearchTerms = "parque cesped areas verdes picnic lago",
            emoji = "🧺"
        ),
        RomanticSpotIdea(
            id = "spot_p3",
            categoryId = "parks",
            title = "Bosque Urbano o Alameda",
            spotType = "Paseo bonito",
            description = "Caminata bajo sombra de árboles escuchando su playlist compartida.",
            photoTip = "Foto sugerida: foto espontánea caminando bajo los árboles.",
            mapsSearchTerms = "parque alameda bosque sendero bonito caminar",
            emoji = "🌳"
        ),
        RomanticSpotIdea(
            id = "spot_d1",
            categoryId = "dinner",
            title = "Terraza Iluminada con Luces",
            spotType = "Cena romántica",
            description = "Ambiente cálido con guirnaldas de luces para brindar y celebrar su historia.",
            photoTip = "Foto sugerida: brindis nocturno con las luces cálidas detrás.",
            mapsSearchTerms = "restaurante terraza luces romantico parejas",
            emoji = "✨"
        ),
        RomanticSpotIdea(
            id = "spot_d2",
            categoryId = "dinner",
            title = "Bistró o Restaurante Italiano",
            spotType = "Cita tranquila",
            description = "Pasta o pizza artesanal al centro para compartir en una mesa tranquila.",
            photoTip = "Foto sugerida: mesa servida con velitas y sonrisas.",
            mapsSearchTerms = "restaurante italiano bistro acogedor pareja",
            emoji = "🍝"
        ),
        RomanticSpotIdea(
            id = "spot_d3",
            categoryId = "dinner",
            title = "Crepería o Heladería Nocturna",
            spotType = "Antojo dulce",
            description = "Un plan sencillo, económico y súper dulce después de caminar por la tarde.",
            photoTip = "Foto sugerida: chocando sus helados o crepas con el cielo de tarde.",
            mapsSearchTerms = "creperia heladeria postres bonita cita",
            emoji = "🍨"
        ),
        RomanticSpotIdea(
            id = "spot_s1",
            categoryId = "sunset",
            title = "Malecón, Lago o Muelle",
            spotType = "Paseo junto al agua",
            description = "El reflejo del agua al caer la tarde crea uno de los paisajes más románticos.",
            photoTip = "Foto sugerida: abrazados mirando el reflejo del atardecer en el agua.",
            mapsSearchTerms = "lago malecon muelle paseo atardecer bonito",
            emoji = "🌊"
        ),
        RomanticSpotIdea(
            id = "spot_s2",
            categoryId = "sunset",
            title = "Centro Histórico y Plazas",
            spotType = "Rincón fotogénico",
            description = "Calles peatonales, arquitectura bonita, fuentes y banquitas para conversar.",
            photoTip = "Foto sugerida: bajo un arco antiguo o junto a una fuente iluminada.",
            mapsSearchTerms = "centro historico plaza fuente paseo bonito",
            emoji = "🏛️"
        ),
        RomanticSpotIdea(
            id = "spot_s3",
            categoryId = "sunset",
            title = "Pasaje Cultural o Puente Peatonal",
            spotType = "Paseo bonito",
            description = "Recorran tiendas locales, murales bonitos y tómense fotos recuerdo del paseo.",
            photoTip = "Foto sugerida: junto a murales coloridos o luces colgantes.",
            mapsSearchTerms = "paseo peatonal corredor cultural bonito fotos",
            emoji = "🏮"
        )
    )

    fun spotsForCategory(categoryId: String): List<RomanticSpotIdea> {
        val list = romanticSpotIdeas.filter { it.categoryId == categoryId }
        return list.ifEmpty { romanticSpotIdeas.take(3) }
    }

    fun buildCoupleMapsQuery(baseQuery: String, cityLabel: String?): String {
        val cleanCity = cityLabel?.trim()?.takeIf {
            it.isNotBlank() &&
                !it.equals("Sin activar", ignoreCase = true) &&
                !it.equals("Sin compartir", ignoreCase = true)
        }
        return if (cleanCity != null) "$baseQuery cerca de $cleanCity" else baseQuery
    }

    val tasteFoodOptions = listOf("Tacos / Mexicana", "Pizza / Italiana", "Sushi / Asiática", "Café y Postres", "Picnic Casero", "Comida Saludable")
    val tasteVibeOptions = listOf("Naturaleza y Paisajes", "Acogedor en Casa", "Ciudad Nocturna", "Playa o Lago", "Arte y Museos", "Aventura al Aire Libre")
    val tasteMusicOptions = listOf("Baladas Románticas", "Pop en Español", "Indie / Acústico", "Reggaetón / Baile", "Lo-fi Relajante", "Rock Clásico")
    val tasteBudgetOptions = listOf("Gratis / Bajo", "Moderado", "Cita Especial")

    val allMessages = listOf(
        LoveMessage(
            id = "m1",
            title = "Mi primer pensamiento",
            text = "Despertar sabiendo que existes en mi vida convierte cada mañana en mi momento favorito del día, {nickname}. No importa la hora ni el lugar, mi corazón siempre empieza el día buscándote.",
            signOff = "Con todo mi amor, {sender}",
            emoji = "☀️",
            category = LoveCategory.GOOD_MORNING
        ),
        LoveMessage(
            id = "m2",
            title = "Kilómetros que no nos vencen",
            text = "Aunque hoy un mapa marque distancia entre nosotros, cada kilómetro se hace pequeño frente a todo lo que siento por ti, {nickname}. Miramos la misma luna mientras contamos los días para volver a abrazarnos.",
            signOff = "Tuyo a cualquier distancia, {sender}",
            emoji = "🌍",
            category = LoveCategory.DISTANCE
        ),
        LoveMessage(
            id = "m3",
            title = "Gracias por elegirme",
            text = "A veces me detengo a pensar en lo afortunado que soy de compartir mis días, mis risas y mis sueños contigo, {nickname}. Gracias por tu ternura, tu paciencia y por hacer de nuestro amor mi lugar seguro.",
            signOff = "Siempre tuyo, {sender}",
            emoji = "💌",
            category = LoveCategory.LOVE_NOTES
        ),
        LoveMessage(
            id = "m4",
            title = "Bajo las mismas estrellas",
            text = "Cierra los ojos tranquila esta noche, {nickname}. Si sientes una brisa suave, es el abrazo que te mando antes de dormir. Que sueñes tan bonito como iluminas mi vida.",
            signOff = "Buenas noches, mi vida — {sender}",
            emoji = "🌙",
            category = LoveCategory.GOOD_NIGHT
        ),
        LoveMessage(
            id = "m5",
            title = "Nuestro próximo abrazo",
            text = "Cada día que pasa es un día menos para volver a tomar tu mano y no soltarla, {nickname}. Guardo cada abrazo pendiente con intereses infinitos para el momento de nuestro reencuentro.",
            signOff = "Contando los segundos, {sender}",
            emoji = "✈️",
            category = LoveCategory.DISTANCE
        ),
        LoveMessage(
            id = "m6",
            title = "Eres mi hogar",
            text = "Aprendí que el hogar no es una dirección en el mapa, sino el sonido de tu risa y la paz que siento cuando hablo contigo, {nickname}. Contigo todo tiene sentido.",
            signOff = "Con amor eterno, {sender}",
            emoji = "🏡",
            category = LoveCategory.LOVE_NOTES
        ),
        LoveMessage(
            id = "m7",
            title = "Café y pensamientos de ti",
            text = "Buenos días, {nickname}. Que hoy te pasen cosas tan bonitas como la sonrisa que me provocas cada vez que llega un mensaje tuyo.",
            signOff = "Tu fan número uno, {sender}",
            emoji = "☕",
            category = LoveCategory.GOOD_MORNING
        ),
        LoveMessage(
            id = "m8",
            title = "Dulces sueños juntos",
            text = "Incluso en la distancia, siempre me voy a dormir agradeciendo por tenerte en mi vida, {nickname}. Descansa mucho, mañana seguimos escribiendo nuestra historia.",
            signOff = "Te amo infinito, {sender}",
            emoji = "✨",
            category = LoveCategory.GOOD_NIGHT
        )
    )

    val allQuestions = listOf(
        CoupleQuestion("q1", "Conexión", "¿Cuál fue el primer detalle mío que te hizo sonreír o enamorarte?"),
        CoupleQuestion("q2", "Distancia", "¿Qué es lo primerito que quieres hacer cuando nos veamos frente a frente?"),
        CoupleQuestion("q3", "Futuro", "Si pudiéramos viajar mañana a cualquier lugar del mundo juntos, ¿a dónde iríamos?"),
        CoupleQuestion("q4", "Recuerdos", "¿Cuál ha sido nuestra conversación o llamada más inolvidable?"),
        CoupleQuestion("q5", "Complicidad", "¿Qué canción te recuerda inmediatamente a nosotros?"),
        CoupleQuestion("q6", "Ternura", "¿Qué pequeño gesto mío te hace sentir más amado/a incluso a través del teléfono?"),
        CoupleQuestion("q7", "Diversión", "Si nuestra relación fuera una película, ¿qué título tendría?"),
        CoupleQuestion("q8", "Sinceridad", "¿Qué meta o sueño te emociona más cumplir juntos este año?"),
        CoupleQuestion("q9", "Hogar", "¿Qué rincón o ritual cotidiano juntos extrañas o disfrutas más?"),
        CoupleQuestion("q10", "Inspiración", "¿Qué cualidad mía admiras en silencio y quieres recordarme hoy?")
    )

    val blindQuestionsPool = listOf(
        CoupleQuestion("bq1", "Complicidad", "¿Qué canción o sonido te hace pensar en nosotros sin importar dónde estés?"),
        CoupleQuestion("bq2", "Gratitud", "¿Qué pequeño hábito o detalle mío te da más paz en un día pesado?"),
        CoupleQuestion("bq3", "Cita Ideal", "Si esta noche tuviéramos 3 horas libres juntos en casa, ¿qué cocinarías y veríamos?"),
        CoupleQuestion("bq4", "Recuerdo Vivo", "¿Cuál fue el momento exacto en que pensaste: 'aquí me quiero quedar'?"),
        CoupleQuestion("bq5", "Futuro", "¿Qué nueva tradición de pareja te gustaría que empecemos este mes?"),
        CoupleQuestion("bq6", "Ternura", "¿Qué palabra o frase mía te derrite el corazón aunque estemos lejos?"),
        CoupleQuestion("bq7", "Aventura", "¿Qué comida, ciudad o paisaje sueñas probar de la mano conmigo?"),
        CoupleQuestion("bq8", "Promesa", "¿Qué te gustaría agradecerle hoy a nuestra versión del pasado por llegar hasta aquí?"),
        CoupleQuestion("bq9", "Calma", "¿En qué momento del día te hace más falta un mensaje o abrazo mío?"),
        CoupleQuestion("bq10", "Orgullo", "¿Cuál es el logro pequeño o grande mío que más te ha llenado de orgullo?")
    )

    val wildcardQuestionsPool = listOf(
        CoupleQuestion("wq1", "Comodín ✨", "Si hoy nos regalaran un fin de semana sorpresa sin equipaje, ¿a dónde nos escaparíamos?"),
        CoupleQuestion("wq2", "Aventura 🎲", "¿Qué actividad loca o diferente deberíamos intentar juntos al menos una vez este año?"),
        CoupleQuestion("wq3", "Confesión 🌙", "¿Qué pensamiento bonito tuviste sobre nosotros esta semana y aún no me contabas?"),
        CoupleQuestion("wq4", "Súper Poder ⚡", "Si pudieras activar hoy un superpoder solo para consentirme a distancia, ¿cuál elegirías?"),
        CoupleQuestion("wq5", "Banda Sonora 🎧", "Si nuestra semana fuera una playlist de 3 canciones, ¿cuál abriría el día de hoy?"),
        CoupleQuestion("wq6", "Desafío Dulce 🍫", "¿Qué mini reto divertido o cariñoso te gustaría proponerme para los próximos 3 días?"),
        CoupleQuestion("wq7", "Máquina del Tiempo ⏳", "Si volviéramos a nuestra primera cita por 10 minutos, ¿qué te dirías o harías distinto?"),
        CoupleQuestion("wq8", "Modo Juego 🎮", "Si fuéramos un dúo en un videojuego cooperativo, ¿qué rol tendría cada uno?"),
        CoupleQuestion("wq9", "Sabores 🍓", "¿Cuál es ese antojo secreto que compartirías conmigo a medianoche sin dudarlo?"),
        CoupleQuestion("wq10", "Chispa 💫", "¿Qué detalle inesperado mío te sacaría una sonrisa instantánea en los próximos 5 minutos?"),
        CoupleQuestion("wq11", "Refugio 🏡", "Describe en tres palabras cómo se siente tu lugar seguro cuando estás conmigo."),
        CoupleQuestion("wq12", "Deseo Rápido 🌠", "Pide un deseo sencillo para nosotros dos que podamos cumplir esta misma semana.")
    )

    val decemberQuestionsPool = listOf(
        CoupleQuestion("dec_1", "Navidad", "¿Cuál es tu recuerdo navideño favorito de la infancia que quisieras revivir conmigo?"),
        CoupleQuestion("dec_2", "Navidad", "Si decoráramos juntos nuestra primera casa en diciembre, ¿qué adorno no podría faltar?"),
        CoupleQuestion("dec_3", "Navidad", "¿Cuál es la cena, postre o bebida navideña que más te hace sentir en hogar?"),
        CoupleQuestion("dec_4", "Navidad", "¿Qué canción o película de Navidad te gustaría que se vuelva tradición nuestra?"),
        CoupleQuestion("dec_5", "Fin de año", "¿Cuál fue tu momento favorito de nosotros dos durante todo este año?"),
        CoupleQuestion("dec_6", "Fin de año", "¿Qué pequeño reto superamos juntos este año que te llena de orgullo?"),
        CoupleQuestion("dec_7", "Fin de año", "Si resumieras nuestro año juntos en una sola palabra o título de película, ¿cuál sería?"),
        CoupleQuestion("dec_8", "Fin de año", "¿Cómo imaginas nuestra noche perfecta de 31 de diciembre para recibir el año nuevo?"),
        CoupleQuestion("dec_9", "Deseos", "¿Qué viaje o escapada sueñas que hagamos juntos el próximo año?"),
        CoupleQuestion("dec_10", "Deseos", "¿Qué nueva costumbre de pareja te gustaría estrenar en enero?"),
        CoupleQuestion("dec_11", "Deseos", "¿Qué es eso que más le agradeces a este año por haber puesto en nuestro camino?"),
        CoupleQuestion("dec_12", "Deseos", "Escribe un deseo sincero para nosotros dos que quieras leer el próximo diciembre.")
    )

    val homeDateAmbiences = listOf(
        "🕯️ Velas cálidas y luces tenues",
        "🎶 Playlist acústica o lo-fi de fondo",
        "🍿 Manta gigante y cojines de cine",
        "✨ Picnic romántico en la sala",
        "🌙 Charla nocturna con té o chocolate caliente"
    )

    val homeDateMovies = listOf(
        "🎬 About Time (Cuestión de tiempo)",
        "🎥 La La Land",
        "🍿 Up: Una aventura de altura",
        "🎞️ Antes del amanecer (Before Sunrise)",
        "💖 Diario de una pasión",
        "🍿 Tu película o serie pendiente juntos"
    )

    val homeDateRecipeSuggestions = listOf(
        "🍝 Pasta cremosa con ajo y albahaca",
        "🌮 Noche de tacos caseros hechos en equipo",
        "🍕 Pizza artesanal con ingredientes favoritos",
        "🥞 Hotcakes con fresas y chocolate",
        "🍣 Bowls de arroz, aguacate y salmón/pollo"
    )

    fun currentDayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
        val y = cal.get(java.util.Calendar.YEAR)
        val m = cal.get(java.util.Calendar.MONTH) + 1
        val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    fun getDailyBlindQuestion(dayKey: String = currentDayKey()): CoupleQuestion {
        val pool = blindQuestionsPool
        val idx = (dayKey.hashCode() and 0x7FFFFFFF) % pool.size
        return pool[idx]
    }

    fun getDailyWildcardQuestion(
        dayKey: String = currentDayKey(),
        variantIndex: Int = 0
    ): CoupleQuestion {
        val baseIdx = ((dayKey + "_wildcard").hashCode() and 0x7FFFFFFF)
        val poolSize = wildcardQuestionsPool.size
        val normalizedVariant = ((variantIndex % poolSize) + poolSize) % poolSize
        val idx = (baseIdx + normalizedVariant) % poolSize
        return wildcardQuestionsPool[idx]
    }

    fun formatLoveText(template: String, nickname: String, sender: String): String {
        return template
            .replace("{nickname}", nickname.ifBlank { "Mi Amor" })
            .replace("{sender}", sender.ifBlank { "Tu Pareja" })
    }
}
