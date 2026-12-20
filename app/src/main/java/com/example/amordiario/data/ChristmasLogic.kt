package com.example.amordiario.data

import java.util.Calendar
import java.util.TimeZone

enum class ChristmasLightsStyle(val key: String, val hexColors: List<Long>) {
    WARM_GOLD("warm_gold", listOf(0xFFFFD54F, 0xFFFFE082, 0xFFFFB300)),
    CANDY_RED_GREEN("candy", listOf(0xFFFF4D5A, 0xFF3AD07E, 0xFFFFD54F)),
    WINTER_BLUE("winter_blue", listOf(0xFF7CE8FF, 0xFFE3F9FF, 0xFF5FA8FF)),
    PASTEL_MAGIC("pastel", listOf(0xFFFF9EC7, 0xFFB8A1FF, 0xFF9BF6FF, 0xFFFFE699)),
    RAINBOW("rainbow", listOf(0xFFFF4D6D, 0xFFFFB703, 0xFF2EC4B6, 0xFF4CC9F0, 0xFFB5179E));

    companion object {
        fun fromKey(raw: String?): ChristmasLightsStyle =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: WARM_GOLD
    }
}

enum class ChristmasOrnamentStyle(val key: String, val primaryArgb: Long, val secondaryArgb: Long) {
    CLASSIC_RED("classic_red", 0xFFD62839, 0xFFFFD166),
    GOLDEN_STAR("golden_star", 0xFFFFC857, 0xFFFFF3B0),
    SNOW_WHITE("snow_white", 0xFFF4F7FB, 0xFFA9D6E5),
    ROSE_HEART("rose_heart", 0xFFFF6B9E, 0xFFFFC2D4),
    EMERALD_JEWEL("emerald", 0xFF2A9D8F, 0xFFE9C46A);

    companion object {
        fun fromKey(raw: String?): ChristmasOrnamentStyle =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: CLASSIC_RED
    }
}

enum class ChristmasStarStyle(val key: String, val colorArgb: Long) {
    CLASSIC_GOLD("gold_star", 0xFFFFD54F),
    MOON_CRESCENT("moon", 0xFFFFE6A7),
    DIAMOND_ICE("ice_diamond", 0xFF9CEBFF),
    LOVE_HEART("heart_top", 0xFFFF5C8A);

    companion object {
        fun fromKey(raw: String?): ChristmasStarStyle =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: CLASSIC_GOLD
    }
}

enum class GiftWrapColor(val key: String, val boxArgb: Long, val darkShadeArgb: Long) {
    CRIMSON("crimson", 0xFFD62839, 0xFF9B1C28),
    EMERALD("emerald", 0xFF1F7A5C, 0xFF13503C),
    ROYAL_BLUE("royal_blue", 0xFF2A62B5, 0xFF1C437E),
    ROSE_GOLD("rose_gold", 0xFFE07A9A, 0xFFB05371),
    MIDNIGHT_PURPLE("purple", 0xFF6B4E9B, 0xFF47306D),
    SNOW_IVORY("ivory", 0xFFF3EFE8, 0xFFD4CBBF);

    companion object {
        fun fromKey(raw: String?): GiftWrapColor =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: CRIMSON
    }
}

enum class GiftRibbonColor(val key: String, val ribbonArgb: Long) {
    GOLD("gold", 0xFFFFD166),
    SILVER("silver", 0xFFE2E8F0),
    CRIMSON("crimson", 0xFFE63946),
    MINT("mint", 0xFF6EE7B7),
    ROSE("rose", 0xFFFFA6C1);

    companion object {
        fun fromKey(raw: String?): GiftRibbonColor =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: GOLD
    }
}

enum class TreeTabVisibility(val key: String) {
    AUTO_DECEMBER("auto_dec"),
    ALWAYS_SHOW("always"),
    HOME_ONLY("home_only");

    companion object {
        fun fromKey(raw: String?): TreeTabVisibility =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: AUTO_DECEMBER
    }
}

data class ChristmasTreeConfig(
    val lightsStyle: ChristmasLightsStyle = ChristmasLightsStyle.WARM_GOLD,
    val ornamentStyle: ChristmasOrnamentStyle = ChristmasOrnamentStyle.CLASSIC_RED,
    val starStyle: ChristmasStarStyle = ChristmasStarStyle.CLASSIC_GOLD,
    val baseMessage: String = "",
    val updatedAtMillis: Long = 0L
) {
    fun encode(): String {
        val safeMsg = baseMessage.replace("|", " ").replace("\n", " ").trim().take(60)
        return "v1|${lightsStyle.key}|${ornamentStyle.key}|${starStyle.key}|$updatedAtMillis|$safeMsg"
    }

    companion object {
        fun decode(raw: String?): ChristmasTreeConfig {
            val text = raw?.trim().orEmpty()
            if (!text.startsWith("v1|")) return ChristmasTreeConfig()
            val parts = text.split("|", limit = 6)
            if (parts.size < 5) return ChristmasTreeConfig()
            return ChristmasTreeConfig(
                lightsStyle = ChristmasLightsStyle.fromKey(parts.getOrNull(1)),
                ornamentStyle = ChristmasOrnamentStyle.fromKey(parts.getOrNull(2)),
                starStyle = ChristmasStarStyle.fromKey(parts.getOrNull(3)),
                updatedAtMillis = parts.getOrNull(4)?.toLongOrNull() ?: 0L,
                baseMessage = parts.getOrNull(5).orEmpty().trim().take(60)
            )
        }
    }
}

data class GiftCountdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val isUnlocked: Boolean
)

data class ChristmasGiftItem(
    val id: String,
    val authorUid: String,
    val titleHint: String,
    val letterBody: String,
    val wrapColor: GiftWrapColor,
    val ribbonColor: GiftRibbonColor,
    val unlockAtMillis: Long,
    val openedAtMillis: Long?,
    val openedByUid: String?,
    val createdAtMillis: Long
) {
    val isOpened: Boolean get() = openedAtMillis != null && openedAtMillis > 0L

    fun encodeCompact(): String {
        val cleanTitle = titleHint.replace("\u001F", " ").replace("\u001E", " ").take(160)
        val cleanBody = letterBody.replace("\u001F", " ").replace("\u001E", " ").take(4000)
        val safeOpened = openedAtMillis ?: -1L
        val safeOpenedBy = openedByUid.orEmpty().replace("\u001F", "")
        return listOf(
            id,
            authorUid,
            cleanTitle,
            cleanBody,
            wrapColor.key,
            ribbonColor.key,
            unlockAtMillis.toString(),
            safeOpened.toString(),
            safeOpenedBy,
            createdAtMillis.toString()
        ).joinToString("\u001F")
    }

    companion object {
        fun decodeCompact(raw: String): ChristmasGiftItem? {
            val p = raw.split("\u001F")
            if (p.size < 10) return null
            val id = p[0].trim().takeIf { it.isNotBlank() } ?: return null
            val openedRaw = p[7].toLongOrNull() ?: -1L
            return ChristmasGiftItem(
                id = id,
                authorUid = p[1],
                titleHint = p[2],
                letterBody = p[3],
                wrapColor = GiftWrapColor.fromKey(p[4]),
                ribbonColor = GiftRibbonColor.fromKey(p[5]),
                unlockAtMillis = p[6].toLongOrNull() ?: 0L,
                openedAtMillis = openedRaw.takeIf { it > 0L },
                openedByUid = p[8].takeIf { it.isNotBlank() },
                createdAtMillis = p[9].toLongOrNull() ?: 0L
            )
        }
    }
}

object ChristmasLogic {
    const val TREE_CONFIG_DOC_ID = "xmas_tree_cfg"
    const val TREE_CONFIG_MEMORY_TYPE = "tastes"
    const val TREE_CONFIG_CATEGORY = "xmas_tree_config"
    const val GIFT_MEMORY_TYPE = "capsule"
    const val GIFT_CATEGORY_PREFIX = "xmas_gift|"
    const val DECEMBER_QUESTION_ID_PREFIX = "dec_"

    fun isTreeConfigMemory(memory: CoupleMemoryDoc): Boolean =
        memory.id == TREE_CONFIG_DOC_ID || memory.category == TREE_CONFIG_CATEGORY

    fun isChristmasGiftMemory(memory: CoupleMemoryDoc): Boolean =
        memory.memoryType == GIFT_MEMORY_TYPE &&
            memory.category?.startsWith(GIFT_CATEGORY_PREFIX) == true

    fun isChristmasMemory(memory: CoupleMemoryDoc): Boolean =
        isTreeConfigMemory(memory) || isChristmasGiftMemory(memory)

    fun packGiftCategory(wrap: GiftWrapColor, ribbon: GiftRibbonColor): String =
        "$GIFT_CATEGORY_PREFIX${wrap.key}|${ribbon.key}".take(60)

    fun parseGiftColors(category: String?): Pair<GiftWrapColor, GiftRibbonColor> {
        val raw = category?.trim().orEmpty()
        if (!raw.startsWith(GIFT_CATEGORY_PREFIX)) {
            return GiftWrapColor.CRIMSON to GiftRibbonColor.GOLD
        }
        val parts = raw.removePrefix(GIFT_CATEGORY_PREFIX).split("|")
        val wrap = GiftWrapColor.fromKey(parts.getOrNull(0))
        val ribbon = GiftRibbonColor.fromKey(parts.getOrNull(1))
        return wrap to ribbon
    }

    /**
     * Computes December 25 00:00:00.000 local time for the given reference year
     * (or current year of [nowMillis]).
     */
    fun dec25UnlockMillis(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 25)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun isChristmasGiftUnlocked(
        gift: ChristmasGiftItem,
        effectiveNowMillis: Long
    ): Boolean {
        if (gift.isOpened) return true
        val unlockTarget = gift.unlockAtMillis.takeIf { it > 0L }
            ?: dec25UnlockMillis(gift.createdAtMillis.takeIf { it > 0L } ?: effectiveNowMillis)
        return effectiveNowMillis >= unlockTarget
    }

    fun computeCountdown(
        unlockAtMillis: Long,
        effectiveNowMillis: Long
    ): GiftCountdown {
        val remaining = unlockAtMillis - effectiveNowMillis
        if (remaining <= 0L) {
            return GiftCountdown(days = 0L, hours = 0L, minutes = 0L, isUnlocked = true)
        }
        val totalMinutes = (remaining + 59_999L) / 60_000L
        val days = totalMinutes / (24L * 60L)
        val hours = (totalMinutes % (24L * 60L)) / 60L
        val minutes = totalMinutes % 60L
        return GiftCountdown(
            days = days,
            hours = hours,
            minutes = minutes,
            isUnlocked = false
        )
    }

    fun extractTreeConfig(memories: List<CoupleMemoryDoc>): ChristmasTreeConfig? {
        val doc = memories
            .filter { isTreeConfigMemory(it) }
            .maxByOrNull { it.updatedAt?.toDate()?.time ?: it.eventTimestamp ?: 0L }
            ?: return null
        return ChristmasTreeConfig.decode(doc.body)
    }

    fun extractGifts(
        memories: List<CoupleMemoryDoc>,
        fallbackNowMillis: Long = System.currentTimeMillis()
    ): List<ChristmasGiftItem> {
        return memories
            .filter { isChristmasGiftMemory(it) }
            .map { mem ->
                val (wrap, ribbon) = parseGiftColors(mem.category)
                val createdMs = mem.createdAt?.toDate()?.time ?: mem.eventTimestamp ?: fallbackNowMillis
                val unlockMs = mem.eventTimestamp?.takeIf { it > 0L } ?: dec25UnlockMillis(createdMs)
                ChristmasGiftItem(
                    id = mem.id,
                    authorUid = mem.authorUid,
                    titleHint = mem.title.ifBlank { "Regalo especial" },
                    letterBody = mem.body,
                    wrapColor = wrap,
                    ribbonColor = ribbon,
                    unlockAtMillis = unlockMs,
                    openedAtMillis = mem.openedAtMillis?.takeIf { it > 0L },
                    openedByUid = mem.openedByUid?.takeIf { it.isNotBlank() },
                    createdAtMillis = createdMs
                )
            }
            .sortedWith(
                compareBy<ChristmasGiftItem> { it.isOpened }
                    .thenByDescending { it.createdAtMillis }
            )
    }

    fun encodeGiftCacheList(gifts: List<ChristmasGiftItem>): String =
        gifts.take(40).joinToString("\u001E") { it.encodeCompact() }

    fun decodeGiftCacheList(raw: String?): List<ChristmasGiftItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("\u001E").mapNotNull { ChristmasGiftItem.decodeCompact(it) }
    }

    fun isDecemberDayKey(dayKey: String): Boolean {
        val parts = dayKey.trim().split("-")
        return parts.size == 3 && parts[1] == "12"
    }

    fun isDecemberQuestionId(questionId: String): Boolean =
        questionId.startsWith(DECEMBER_QUESTION_ID_PREFIX)

    fun estimateServerOffsetMillis(
        memories: List<CoupleMemoryDoc>,
        localNowMillis: Long = System.currentTimeMillis()
    ): Long {
        val newestServerMs = memories
            .mapNotNull { it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time }
            .maxOrNull() ?: return 0L
        val diff = newestServerMs - localNowMillis
        // Only trust a realistic forward/backward drift within ±14 days to avoid stale clock corruption
        val maxReasonableDiff = 14L * 86_400_000L
        return if (diff > 5_000L && diff <= maxReasonableDiff) {
            diff
        } else {
            0L
        }
    }

    fun isDecemberNow(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        return cal.get(Calendar.MONTH) == Calendar.DECEMBER
    }

    fun shouldShowTreeInNav(
        visibility: TreeTabVisibility,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean = when (visibility) {
        TreeTabVisibility.AUTO_DECEMBER -> isDecemberNow(nowMillis, timeZone)
        TreeTabVisibility.ALWAYS_SHOW -> true
        TreeTabVisibility.HOME_ONLY -> false
    }

    /**
     * Splits gifts into (currentSeasonGifts, archivedPastYearGifts).
     * Unopened gifts stay in current season so no locked or unread letter gets hidden.
     * Opened gifts whose unlock/created year is strictly earlier than [nowMillis]'s year are archived.
     */
    fun splitCurrentAndArchivedGifts(
        gifts: List<ChristmasGiftItem>,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Pair<List<ChristmasGiftItem>, List<ChristmasGiftItem>> {
        val currentYear = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
            .get(Calendar.YEAR)
        val cal = Calendar.getInstance(timeZone)
        val current = mutableListOf<ChristmasGiftItem>()
        val archived = mutableListOf<ChristmasGiftItem>()
        for (gift in gifts) {
            val refMs = gift.unlockAtMillis.takeIf { it > 0L }
                ?: gift.createdAtMillis.takeIf { it > 0L }
                ?: nowMillis
            cal.timeInMillis = refMs
            val giftYear = cal.get(Calendar.YEAR)
            if (gift.isOpened && giftYear < currentYear) {
                archived += gift
            } else {
                current += gift
            }
        }
        return current.sortedWith(
            compareBy<ChristmasGiftItem> { it.isOpened }.thenByDescending { it.createdAtMillis }
        ) to archived.sortedByDescending { it.unlockAtMillis.takeIf { ms -> ms > 0L } ?: it.createdAtMillis }
    }
}
