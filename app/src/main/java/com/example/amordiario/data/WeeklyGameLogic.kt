package com.example.amordiario.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max

data class WeeklyGameScoreboard(
    val weekKey: String,
    val myScore: Int,
    val partnerScore: Int,
    val myUid: String,
    val partnerUid: String,
    val myName: String,
    val partnerName: String
)

object WeeklyGameLogic {
    const val CATEGORY_PREFIX = "game3d_week_"

    fun currentWeekKey(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val cal = Calendar.getInstance(timeZone).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = nowMillis
        }
        val weekYear = runCatching { cal.getWeekYear() }.getOrElse { cal.get(Calendar.YEAR) }
        val weekOfYear = cal.get(Calendar.WEEK_OF_YEAR).coerceIn(1, 53)
        return String.format(Locale.US, "%04d-W%02d", weekYear, weekOfYear)
    }

    fun categoryForWeek(weekKey: String): String = "$CATEGORY_PREFIX$weekKey"

    fun memoryDocId(weekKey: String, uid: String): String {
        val cleanWeek = weekKey.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24)
        val cleanUid = uid.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(60)
        return "game3d_${cleanWeek}_$cleanUid"
    }

    fun extractScoreboard(
        memories: List<CoupleMemoryDoc>,
        weekKey: String,
        myUid: String,
        partnerUid: String,
        myName: String,
        partnerName: String,
        localMyScoreOverride: Int = 0,
        localPartnerScoreOverride: Int = 0
    ): WeeklyGameScoreboard {
        val expectedCategory = categoryForWeek(weekKey)
        val thisWeekEntries = memories.filter {
            it.memoryType == "quiz" && it.category == expectedCategory
        }
        val remoteMine = thisWeekEntries
            .filter { myUid.isNotBlank() && it.authorUid == myUid }
            .maxOfOrNull { it.title.trim().toIntOrNull() ?: 0 } ?: 0
        val remotePartner = thisWeekEntries
            .filter {
                (partnerUid.isNotBlank() && it.authorUid == partnerUid) ||
                    (myUid.isNotBlank() && it.authorUid != myUid)
            }
            .maxOfOrNull { it.title.trim().toIntOrNull() ?: 0 } ?: 0

        return WeeklyGameScoreboard(
            weekKey = weekKey,
            myScore = max(remoteMine, localMyScoreOverride),
            partnerScore = max(remotePartner, localPartnerScoreOverride),
            myUid = myUid,
            partnerUid = partnerUid,
            myName = myName,
            partnerName = partnerName
        )
    }

    fun millisUntilNextMondayReset(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            firstDayOfWeek = Calendar.MONDAY
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val daysUntilMonday = when (dayOfWeek) {
            Calendar.MONDAY -> 7
            Calendar.TUESDAY -> 6
            Calendar.WEDNESDAY -> 5
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 3
            Calendar.SATURDAY -> 2
            Calendar.SUNDAY -> 1
            else -> 7
        }
        cal.add(Calendar.DAY_OF_YEAR, daysUntilMonday)
        return (cal.timeInMillis - nowMillis).coerceAtLeast(0L)
    }
}
