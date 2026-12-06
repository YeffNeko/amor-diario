package com.example.amordiario.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AmorThemePreset(
    val key: String,
    val displayName: String,
    val emoji: String,
    val subtitle: String,
    val isDark: Boolean
) {
    ROSE_CLASSIC("rose_classic", "Rosa Clásico", "🌹", "Romántico luminoso", false),
    STARRY_NIGHT("starry_night", "Noche Estrellada", "🌌", "Oscuro con estrellas", true),
    LAVENDER("lavender", "Lavanda", "💜", "Suave floral violeta", false),
    SUNSET("sunset", "Atardecer", "🌅", "Cálido coral dorado", false),
    MINT("mint", "Menta", "🌿", "Fresco esmeralda", false);

    companion object {
        fun fromKey(raw: String?): AmorThemePreset? =
            entries.firstOrNull { it.key == raw }
    }
}

object HandleHelper {
    fun normalizeHandleKey(raw: String): String {
        val cleaned = raw.trim().removePrefix("@").lowercase()
            .replace(Regex("[^a-z0-9_]"), "")
        return cleaned.take(32)
    }

    fun formatHandleDisplay(raw: String): String {
        val trimmed = raw.trim().removePrefix("@").replace(Regex("[^a-zA-Z0-9_]"), "")
        return if (trimmed.isBlank()) "@Amor26" else "@${trimmed.take(32)}"
    }

    fun buildDefaultHandleCandidate(name: String, uid: String, attempt: Int = 0): String {
        val base = name.trim()
            .split(" ")
            .firstOrNull()
            .orEmpty()
            .replace(Regex("[^a-zA-Z0-9]"), "")
            .take(14)
            .ifBlank { "Amor" }
        val digits = ((uid.hashCode() and 0x7FFFFFFF) % 90 + 10 + attempt * 7) % 100
        val suffix = if (attempt <= 1) "$digits" else "${digits}${attempt}"
        return "@${base.replaceFirstChar { it.uppercase() }}$suffix"
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val myLoveId: String = "",
    val handle: String = "",
    val handleKey: String = "",
    val coupleId: String = "",
    val partnerLoveId: String = "",
    val partnerUid: String = "",
    val partnerHandle: String = "",
    val fcmToken: String = "",
    val boyfriendName: String = "Tú",
    val girlfriendName: String = "Mi Amor",
    val girlfriendNickname: String = "Mi Vida",
    val anniversaryMillis: Long = System.currentTimeMillis() - 86_400_000L * 180L,
    val reunionMillis: Long = System.currentTimeMillis() + 86_400_000L * 14L,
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
    val batteryPercent: Long? = null,
    val charging: Boolean? = null,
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
    val heartReaction: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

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
    val eventTimestamp: Long? = null,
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
    DINO("dino", "Dinosaurio", "🦖", "¡Te amo tamaño dinosaurio!")
}

enum class PetOutfit(val key: String, val displayName: String, val emoji: String) {
    CROWN("crown", "Corona Real", "👑"),
    BOW("bow", "Moñito Rosa", "🎀"),
    GLASSES("glasses", "Lentes Cool", "🕶️"),
    SCARF("scarf", "Bufanda Cálida", "🧣"),
    FLOWER("flower", "Flor", "🌸"),
    TOPHAT("tophat", "Sombrero", "🎩"),
    HEADPHONES("headphones", "Audífonos", "🎧"),
    STAR("star", "Estrellita", "⭐"),
    BUTTERFLY("butterfly", "Mariposa", "🦋"),
    HEART("heart", "Corazón", "💖")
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
    val bonusXp: Int
)

object PetLifecycleHelper {
    const val RUNAWAY_HOURS = 48L
    const val DECEASED_HOURS = 96L

    fun compute(room: CoupleRoomDoc?, daysTogether: Long, nowMillis: Long = System.currentTimeMillis()): PetComputedState {
        val safeRoom = room ?: CoupleRoomDoc()
        val species = PetSpecies.entries.firstOrNull { it.key == safeRoom.petSpecies } ?: PetSpecies.CHICK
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
            bonusXp = bonusXp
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
    val youtubeUrl: String = ""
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
            youtubeUrl = "https://music.youtube.com/search?q=baladas+romanticas+en+espanol+dueto"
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
            youtubeUrl = "https://music.youtube.com/search?q=musica+acustica+romantica+buenos+dias"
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
            youtubeUrl = "https://music.youtube.com/search?q=pop+latino+alegre+para+bailar+en+pareja"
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
            mapsQuery = "mirador paisajes bonitos vista panoramica",
            description = "Vistas panorámicas, cerros y atardeceres para fotos en pareja",
            emoji = "🌄"
        ),
        RomanticSpotCategory(
            id = "cafes",
            title = "Cafés Románticos",
            mapsQuery = "cafeteria bonita acogedora para parejas",
            description = "Cafecitos tranquilos con buen ambiente para platicar horas",
            emoji = "☕"
        ),
        RomanticSpotCategory(
            id = "parks",
            title = "Parques y Picnic",
            mapsQuery = "parque jardin botanico bonito para caminar en pareja",
            description = "Áreas verdes, lagos y jardines ideales para caminar o hacer picnic",
            emoji = "🌿"
        ),
        RomanticSpotCategory(
            id = "dinner",
            title = "Cenas Especiales",
            mapsQuery = "restaurante romantico terraza cena en pareja",
            description = "Terrazas iluminadas y restaurantes con toque especial",
            emoji = "🕯️"
        ),
        RomanticSpotCategory(
            id = "sunset",
            title = "Paseos y Agua",
            mapsQuery = "lago malecon paseo atardecer bonito",
            description = "Muelles, lagos, fuentes o paseos peatonales encantadores",
            emoji = "🌅"
        )
    )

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
        CoupleQuestion("q8", "Sinceridad", "¿Qué meta o sueño te emociona más cumplir juntos este año?")
    )

    fun formatLoveText(template: String, nickname: String, sender: String): String {
        return template
            .replace("{nickname}", nickname.ifBlank { "Mi Amor" })
            .replace("{sender}", sender.ifBlank { "Tu Pareja" })
    }
}
