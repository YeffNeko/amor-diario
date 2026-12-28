package com.example.amordiario.data

enum class AnimalSoundFilter(val key: String, val label: String, val emoji: String) {
    ALL("all", "Todos", "🐾"),
    FAVORITES("favorites", "Favoritos", "❤️"),
    MAMMALS("mamiferos", "Mamíferos", "🐶"),
    WILD("salvajes", "Salvajes", "🦁"),
    BIRDS("aves", "Aves", "🦅"),
    FARM("granja", "Granja", "🐮"),
    AQUATIC("acuaticos", "Acuáticos", "🐬"),
    NATURE("naturaleza", "Naturaleza", "🦗")
}

data class AnimalSoundItem(
    val id: String,
    val name: String,
    val category: String,
    val emoji: String,
    val audioUrl: String? = null,
    val asset3dKey: String = "3d_$id",
    val previewRes: String = asset3dKey,
    val soundLabel: String,
    val description: String,
    val remoteUrl: String? = audioUrl,
    val accentColorArgb: Long = 0xFFEC4899L,
    val isPopular: Boolean = false
)

sealed interface SoundPlaybackState {
    data object Idle : SoundPlaybackState
    data class Loading(val soundId: String) : SoundPlaybackState
    data class Playing(val soundId: String, val progress: Float) : SoundPlaybackState
    data class Error(val soundId: String, val message: String) : SoundPlaybackState
}

/**
 * Resolution of an animal sound's real audio source.
 * Synthetic tone generation is strictly forbidden for animal sounds.
 */
sealed interface AnimalSoundSourceResolution {
    data class Cached(val soundId: String) : AnimalSoundSourceResolution
    data class BundledRaw(val soundId: String, val rawName: String) : AnimalSoundSourceResolution
    data class Remote(val soundId: String, val url: String) : AnimalSoundSourceResolution
    data class Unavailable(val soundId: String, val message: String) : AnimalSoundSourceResolution
}

object AnimalSoundSourcePolicy {
    const val ALLOW_SYNTHETIC_FALLBACK = false

    fun resolveSource(
        item: AnimalSoundItem?,
        hasCachedFile: Boolean,
        hasBundledRaw: Boolean = false
    ): AnimalSoundSourceResolution {
        if (item == null) {
            return AnimalSoundSourceResolution.Unavailable(
                soundId = "",
                message = "Sonido no encontrado en el catálogo"
            )
        }
        if (hasCachedFile) {
            return AnimalSoundSourceResolution.Cached(item.id)
        }
        if (hasBundledRaw) {
            val rawName = if (item.id == "foca") "pet_seal" else "animal_${item.id}"
            return AnimalSoundSourceResolution.BundledRaw(item.id, rawName)
        }
        val url = item.audioUrl?.trim().takeIf { !it.isNullOrBlank() }
            ?: item.remoteUrl?.trim().takeIf { !it.isNullOrBlank() }
        if (url != null) {
            return AnimalSoundSourceResolution.Remote(item.id, url)
        }
        return AnimalSoundSourceResolution.Unavailable(
            soundId = item.id,
            message = "Audio real de ${item.name} aún no disponible. Toca para reintentar."
        )
    }
}

data class AnimalSoundChatPayload(
    val soundId: String,
    val displayName: String,
    val emoji: String
) {
    fun encode(): String = "$PREFIX$soundId|$displayName"

    companion object {
        const val PREFIX = "[ANIMAL_SOUND]:"

        fun parse(rawText: String?, stickerEmoji: String? = null): AnimalSoundChatPayload? {
            val text = rawText?.trim().orEmpty()
            if (!text.startsWith(PREFIX)) return null
            val body = text.removePrefix(PREFIX).trim()
            if (body.isBlank()) return null
            val parts = body.split("|", limit = 2)
            val rawId = parts.firstOrNull()?.trim()?.lowercase().orEmpty()
            if (rawId.isBlank()) return null
            val catalogMatch = AnimalSoundCatalog.findById(rawId)
            val id = catalogMatch?.id ?: rawId
            val displayName = parts.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
                ?: catalogMatch?.name
                ?: id.replaceFirstChar { it.uppercase() }
            val emoji = stickerEmoji?.takeIf { it.isNotBlank() }
                ?: catalogMatch?.emoji
                ?: "🐾"
            return AnimalSoundChatPayload(
                soundId = id,
                displayName = displayName,
                emoji = emoji
            )
        }
    }
}

/**
 * Official Amor Diario 9.2 catalog of 20 3D-styled animal sounds synced across
 * catalog picker, filters, favorites, quiz, chat cards, and Glance widget.
 */
object AnimalSoundCatalog {
    val defaultFavorites: Set<String> = setOf("perro", "gato", "delfin")
    val popularIds: Set<String> = setOf("perro", "gato", "leon", "lobo", "buho", "delfin", "aguila")

    private val legacyAliases: Map<String, String> = mapOf(
        "puppy" to "perro",
        "dog" to "perro",
        "kitty" to "gato",
        "cat" to "gato",
        "lion" to "leon",
        "wolf" to "lobo",
        "elephant" to "elefante",
        "monkey" to "mono",
        "bird" to "pajaro",
        "chick" to "pajaro",
        "owl" to "buho",
        "cow" to "vaca",
        "horse" to "caballo",
        "sheep" to "oveja",
        "pig" to "cerdo",
        "duck" to "pato",
        "frog" to "rana",
        "dolphin" to "delfin",
        "cricket" to "grillo",
        "fox" to "zorro",
        "tiger" to "tigre",
        "bear" to "oso",
        "gray_bear" to "oso",
        "eagle" to "aguila",
        "seal" to "foca"
    )

    val all: List<AnimalSoundItem> = listOf(
        AnimalSoundItem("perro", "Perro", "mamiferos", "🐶", soundLabel = "Guau guau", description = "Ladrido alegre y juguetón", accentColorArgb = 0xFFF59E0BL, isPopular = true),
        AnimalSoundItem("gato", "Gato", "mamiferos", "🐱", soundLabel = "Miau suave", description = "Maullido dulce y cercano", accentColorArgb = 0xFFEC4899L, isPopular = true),
        AnimalSoundItem("leon", "León", "salvajes", "🦁", soundLabel = "Rugido dorado", description = "Rugido profundo de la sabana", accentColorArgb = 0xFFD97706L, isPopular = true),
        AnimalSoundItem("lobo", "Lobo", "salvajes", "🐺", soundLabel = "Aullido nocturno", description = "Aullido sereno bajo la luna", accentColorArgb = 0xFF6366F1L, isPopular = true),
        AnimalSoundItem("elefante", "Elefante", "salvajes", "🐘", soundLabel = "Barrito gigante", description = "Trompeta potente y cálida", accentColorArgb = 0xFF64748BL),
        AnimalSoundItem("mono", "Mono", "salvajes", "🐵", soundLabel = "Uh-uh divertido", description = "Canto travieso de la selva", accentColorArgb = 0xFFB45309L),
        AnimalSoundItem("pajaro", "Pájaro", "aves", "🐦", soundLabel = "Trino matinal", description = "Canto alegre al amanecer", accentColorArgb = 0xFF0EA5E9L),
        AnimalSoundItem("buho", "Búho", "aves", "🦉", soundLabel = "Uh-uh del bosque", description = "Ulular tranquilo de medianoche", accentColorArgb = 0xFF7C3AEDL, isPopular = true),
        AnimalSoundItem("vaca", "Vaca", "granja", "🐮", soundLabel = "Muuu sereno", description = "Mugido cálido del campo", accentColorArgb = 0xFF475569L),
        AnimalSoundItem("caballo", "Caballo", "granja", "🐴", soundLabel = "Relincho libre", description = "Relincho vibrante al galope", accentColorArgb = 0xFF92400EL),
        AnimalSoundItem("oveja", "Oveja", "granja", "🐑", soundLabel = "Beee suave", description = "Balido tierno de pradera", accentColorArgb = 0xFF94A3B8L),
        AnimalSoundItem("cerdo", "Cerdo", "granja", "🐷", soundLabel = "Oink simpático", description = "Gruñido risueño y amigable", accentColorArgb = 0xFFF472B6L),
        AnimalSoundItem("pato", "Pato", "granja", "🦆", soundLabel = "Cuac cuac", description = "Graznido clásico del lago", accentColorArgb = 0xFF10B981L),
        AnimalSoundItem("rana", "Rana", "acuaticos", "🐸", soundLabel = "Croac del estanque", description = "Canto húmedo de lluvia", accentColorArgb = 0xFF16A34AL),
        AnimalSoundItem("delfin", "Delfín", "acuaticos", "🐬", soundLabel = "Silbido marino", description = "Sonar cristalino del océano", accentColorArgb = 0xFF06B6D4L, isPopular = true),
        AnimalSoundItem("grillo", "Grillo", "naturaleza", "🦗", soundLabel = "Cri-cri de noche", description = "Ritmo sereno de verano", accentColorArgb = 0xFF65A30DL),
        AnimalSoundItem("zorro", "Zorro", "salvajes", "🦊", soundLabel = "Yip pícaro", description = "Gritito ágil del bosque", accentColorArgb = 0xFFEA580CL),
        AnimalSoundItem("tigre", "Tigre", "salvajes", "🐯", soundLabel = "Rugido feroz", description = "Gruñido grave y poderoso", accentColorArgb = 0xFFDC2626L),
        AnimalSoundItem("oso", "Oso", "salvajes", "🐻", soundLabel = "Gruñido abrazable", description = "Sonido grave y protector", accentColorArgb = 0xFF78350FL),
        AnimalSoundItem("aguila", "Águila", "aves", "🦅", soundLabel = "Grito de cumbre", description = "Llamado agudo en el cielo", accentColorArgb = 0xFF0284C7L, isPopular = true),
        AnimalSoundItem("foca", "Foca", "acuaticos", "🦭", soundLabel = "Arf arf marino", description = "Aplauso alegre y chapoteo tierno", accentColorArgb = 0xFF38BDF8L, isPopular = true)
    )

    private val byId: Map<String, AnimalSoundItem> = all.associateBy { it.id }

    fun normalizeId(rawId: String?): String? {
        val key = rawId?.trim()?.lowercase()?.takeIf { it.isNotBlank() } ?: return null
        return if (key in byId) key else legacyAliases[key]
    }

    fun findById(id: String?): AnimalSoundItem? {
        val canonical = normalizeId(id) ?: return null
        return byId[canonical]
    }

    fun categoryLabel(category: String): String = when (category) {
        "mamiferos" -> "Mamíferos"
        "salvajes" -> "Salvajes"
        "aves" -> "Aves"
        "granja" -> "Granja"
        "acuaticos" -> "Acuáticos"
        "naturaleza" -> "Naturaleza"
        else -> category.replaceFirstChar { it.uppercase() }
    }

    fun categoryEmoji(category: String): String = when (category) {
        "mamiferos" -> "🐶"
        "salvajes" -> "🦁"
        "aves" -> "🦅"
        "granja" -> "🐮"
        "acuaticos" -> "🐬"
        "naturaleza" -> "🦗"
        else -> "🐾"
    }

    fun filter(
        items: List<AnimalSoundItem>,
        query: String,
        filter: AnimalSoundFilter,
        favorites: Set<String>
    ): List<AnimalSoundItem> {
        val normalizedQuery = query.trim().lowercase()
        val canonicalFavs = favorites.mapNotNull { normalizeId(it) }.toSet()
        return items.filter { item ->
            val matchesFilter = when (filter) {
                AnimalSoundFilter.ALL -> true
                AnimalSoundFilter.FAVORITES -> item.id in canonicalFavs
                else -> item.category == filter.key
            }
            val matchesQuery = normalizedQuery.isBlank() ||
                item.name.lowercase().contains(normalizedQuery) ||
                item.category.lowercase().contains(normalizedQuery) ||
                categoryLabel(item.category).lowercase().contains(normalizedQuery) ||
                item.soundLabel.lowercase().contains(normalizedQuery) ||
                item.description.lowercase().contains(normalizedQuery)
            matchesFilter && matchesQuery
        }
    }

    fun topFavoritesForWidget(favorites: Set<String>, limit: Int = 3): List<AnimalSoundItem> {
        val ordered = favorites.mapNotNull { findById(it) }.distinctBy { it.id }
        if (ordered.size >= limit) return ordered.take(limit)
        val fallback = defaultFavorites.mapNotNull { findById(it) }
        return (ordered + fallback).distinctBy { it.id }.take(limit)
    }
}
