package com.example.amordiario.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.max
import kotlin.random.Random

/**
 * Color/wax-seal visual styles for Surprise Envelopes.
 * Stored inside the existing `memories` (`memoryType = "capsule"`) category field
 * so no Firestore rules changes are needed.
 */
enum class SurpriseEnvelopeTheme(
    val key: String,
    val emoji: String,
    val waxHex: Long,
    val paperLightHex: Long,
    val paperDarkHex: Long
) {
    ROSE_GOLD("rose", "💌", 0xFFD81B60, 0xFFFFF0F4, 0xFF2B1722),
    CRIMSON("crimson", "❤️", 0xFFB91C1C, 0xFFFEF2F2, 0xFF2B1215),
    MIDNIGHT("midnight", "🌙", 0xFF3B82F6, 0xFFEFF6FF, 0xFF141D2E),
    LAVENDER("lavender", "💜", 0xFF7C3AED, 0xFFF5F3FF, 0xFF201833),
    EMERALD("emerald", "🌿", 0xFF059669, 0xFFECFDF5, 0xFF112620),
    SUNSET("sunset", "🌅", 0xFFEA580C, 0xFFFFF7ED, 0xFF2B1A12);

    companion object {
        fun fromKey(key: String?): SurpriseEnvelopeTheme =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: ROSE_GOLD
    }
}

/**
 * Curated random special-date pools used when sealing a surprise envelope.
 */
enum class SurpriseOccasionType(
    val key: String,
    val emoji: String
) {
    MYSTERY_DAY("mystery", "✨"),
    WEEKEND_ESCAPE("weekend", "🌙"),
    MONTHLY_TWINKLE("monthly", "💫"),
    STELLAR_DATE("stellar", "🌟"),
    MILESTONE("milestone", "💍");

    companion object {
        fun fromKey(key: String?): SurpriseOccasionType =
            entries.firstOrNull { it.key.equals(key?.trim(), ignoreCase = true) } ?: MYSTERY_DAY
    }
}

data class SurpriseEnvelopeMeta(
    val theme: SurpriseEnvelopeTheme,
    val occasion: SurpriseOccasionType,
    val hideDateHint: Boolean
)

data class SurpriseDatePick(
    val unlockAtMillis: Long,
    val occasion: SurpriseOccasionType
)

object SurpriseEnvelopeLogic {

    const val MEMORY_TYPE = "capsule"
    const val CATEGORY_PREFIX = "surprise_env|"
    private const val DAY_MS = 86_400_000L

    fun isSurpriseEnvelope(memory: CoupleMemoryDoc): Boolean =
        memory.memoryType == MEMORY_TYPE &&
            memory.category?.startsWith(CATEGORY_PREFIX) == true

    /**
     * Format: `surprise_env|<themeKey>|<occasionKey>|<H|S>` (always well under 60 chars).
     */
    fun packCategory(
        theme: SurpriseEnvelopeTheme,
        occasion: SurpriseOccasionType,
        hideDateHint: Boolean
    ): String {
        val flag = if (hideDateHint) "H" else "S"
        return "$CATEGORY_PREFIX${theme.key}|${occasion.key}|$flag".take(60)
    }

    fun parseCategory(category: String?): SurpriseEnvelopeMeta {
        val raw = category?.trim().orEmpty()
        if (!raw.startsWith(CATEGORY_PREFIX)) {
            return SurpriseEnvelopeMeta(
                theme = SurpriseEnvelopeTheme.ROSE_GOLD,
                occasion = SurpriseOccasionType.MYSTERY_DAY,
                hideDateHint = true
            )
        }
        val parts = raw.removePrefix(CATEGORY_PREFIX).split("|")
        val theme = SurpriseEnvelopeTheme.fromKey(parts.getOrNull(0))
        val occasion = SurpriseOccasionType.fromKey(parts.getOrNull(1))
        val hideFlag = parts.getOrNull(2)?.equals("S", ignoreCase = true) != true
        return SurpriseEnvelopeMeta(
            theme = theme,
            occasion = occasion,
            hideDateHint = hideFlag
        )
    }

    fun unlockMillis(memory: CoupleMemoryDoc): Long? =
        memory.eventTimestamp?.takeIf { it > 0L }

    fun isOpened(memory: CoupleMemoryDoc): Boolean =
        (memory.openedAtMillis ?: 0L) > 0L

    fun isUnlocked(
        memory: CoupleMemoryDoc,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (isOpened(memory)) return true
        val unlockAt = unlockMillis(memory) ?: return false
        return nowMillis >= unlockAt
    }

    fun remainingDays(
        memory: CoupleMemoryDoc,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        if (isUnlocked(memory, nowMillis)) return 0L
        val unlockAt = unlockMillis(memory) ?: return 0L
        return max(1L, CalendarDateHelper.daysBetweenLocalDates(nowMillis, unlockAt, timeZone))
    }

    /**
     * Picks a genuine random upcoming special date (strictly after today) at local 00:00:00.000
     * so the envelope unlocks cleanly at the start of that special day.
     */
    fun pickRandomSpecialDate(
        occasion: SurpriseOccasionType,
        nowMillis: Long = System.currentTimeMillis(),
        anniversaryMillis: Long = 0L,
        random: Random = Random.Default,
        timeZone: TimeZone = TimeZone.getDefault()
    ): SurpriseDatePick {
        val baseStart = startOfDay(nowMillis, timeZone)
        val candidates: List<Long> = when (occasion) {
            SurpriseOccasionType.MYSTERY_DAY -> {
                val offset = random.nextInt(from = 3, until = 121)
                listOf(addDays(baseStart, offset, timeZone))
            }

            SurpriseOccasionType.WEEKEND_ESCAPE -> {
                val weekendDates = mutableListOf<Long>()
                for (d in 3..84) {
                    val cal = Calendar.getInstance(timeZone).apply { timeInMillis = addDays(baseStart, d, timeZone) }
                    val dow = cal.get(Calendar.DAY_OF_WEEK)
                    if (dow == Calendar.FRIDAY || dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) {
                        weekendDates.add(cal.timeInMillis)
                    }
                }
                weekendDates
            }

            SurpriseOccasionType.MONTHLY_TWINKLE -> {
                val specialDays = setOf(14, 21, 28)
                val list = mutableListOf<Long>()
                for (mOffset in 0..6) {
                    val monthCal = Calendar.getInstance(timeZone).apply {
                        timeInMillis = baseStart
                        set(Calendar.DAY_OF_MONTH, 1)
                        add(Calendar.MONTH, mOffset)
                    }
                    val maxDay = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    for (day in specialDays) {
                        if (day <= maxDay) {
                            monthCal.set(Calendar.DAY_OF_MONTH, day)
                            val candidate = startOfDay(monthCal.timeInMillis, timeZone)
                            if (candidate > baseStart + DAY_MS) list.add(candidate)
                        }
                    }
                }
                list
            }

            SurpriseOccasionType.STELLAR_DATE -> {
                val year = Calendar.getInstance(timeZone).apply { timeInMillis = baseStart }.get(Calendar.YEAR)
                val monthDays = listOf(
                    1 to 1, 2 to 2, 2 to 14, 3 to 3, 3 to 20,
                    4 to 4, 5 to 5, 6 to 6, 6 to 21, 7 to 7,
                    8 to 8, 9 to 9, 9 to 22, 10 to 10, 11 to 1,
                    11 to 11, 12 to 12, 12 to 21, 12 to 24, 12 to 31
                )
                val list = mutableListOf<Long>()
                for (y in year..(year + 1)) {
                    for ((m1, d) in monthDays) {
                        val c = Calendar.getInstance(timeZone).apply {
                            clear()
                            set(Calendar.YEAR, y)
                            set(Calendar.MONTH, m1 - 1)
                            set(Calendar.DAY_OF_MONTH, d)
                        }
                        if (c.timeInMillis > baseStart + DAY_MS) list.add(c.timeInMillis)
                    }
                }
                list
            }

            SurpriseOccasionType.MILESTONE -> {
                val list = mutableListOf<Long>()
                if (anniversaryMillis > 0L) {
                    val annivNorm = CalendarDateHelper.normalizeStoredDateToLocalNoon(anniversaryMillis, timeZone)
                    val aCal = Calendar.getInstance(timeZone).apply { timeInMillis = annivNorm }
                    val aMonth = aCal.get(Calendar.MONTH)
                    val aDay = aCal.get(Calendar.DAY_OF_MONTH)
                    val curYear = Calendar.getInstance(timeZone).apply { timeInMillis = baseStart }.get(Calendar.YEAR)
                    for (y in curYear..(curYear + 1)) {
                        // Anniversary day & half-anniversary (+6 months)
                        for (mShift in listOf(0, 6)) {
                            val c = Calendar.getInstance(timeZone).apply {
                                clear()
                                set(Calendar.YEAR, y)
                                set(Calendar.MONTH, aMonth)
                                set(Calendar.DAY_OF_MONTH, 1)
                                add(Calendar.MONTH, mShift)
                                val maxD = getActualMaximum(Calendar.DAY_OF_MONTH)
                                set(Calendar.DAY_OF_MONTH, aDay.coerceAtMost(maxD))
                            }
                            if (c.timeInMillis > baseStart + DAY_MS) list.add(c.timeInMillis)
                        }
                    }
                }
                // Fallback to random 14–180 days if no anniversary is configured
                if (list.isEmpty()) {
                    list.add(addDays(baseStart, random.nextInt(from = 14, until = 181), timeZone))
                }
                list
            }
        }

        val chosen = if (candidates.isNotEmpty()) {
            candidates[random.nextInt(candidates.size)]
        } else {
            addDays(baseStart, random.nextInt(from = 7, until = 60), timeZone)
        }
        return SurpriseDatePick(
            unlockAtMillis = chosen,
            occasion = occasion
        )
    }

    private fun startOfDay(millis: Long, timeZone: TimeZone): Long {
        return Calendar.getInstance(timeZone).apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun addDays(baseStartMillis: Long, days: Int, timeZone: TimeZone): Long {
        return Calendar.getInstance(timeZone).apply {
            timeInMillis = baseStartMillis
            add(Calendar.DAY_OF_YEAR, days)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
