package com.example.amordiario.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max

/**
 * Local-calendar date math and UTC-safe Material 3 DatePicker conversions.
 * Prevents off-by-one shifts (e.g. 2026-09-06 becoming Sep 5) and DST drift.
 */
object CalendarDateHelper {

    private const val DAY_MS = 86_400_000L
    private val UTC_TZ: TimeZone = TimeZone.getTimeZone("UTC")
    private val ISO_DATE_REGEX = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$")

    data class Ymd(val year: Int, val month0: Int, val day: Int)

    private fun extractYmd(millis: Long, tz: TimeZone): Ymd {
        val cal = Calendar.getInstance(tz).apply { timeInMillis = millis }
        return Ymd(
            year = cal.get(Calendar.YEAR),
            month0 = cal.get(Calendar.MONTH),
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun ymdToNoonMillis(ymd: Ymd, tz: TimeZone): Long {
        return Calendar.getInstance(tz).apply {
            clear()
            set(Calendar.YEAR, ymd.year)
            set(Calendar.MONTH, ymd.month0)
            set(Calendar.DAY_OF_MONTH, ymd.day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun ymdToUtcMidnightMillis(ymd: Ymd): Long {
        return Calendar.getInstance(UTC_TZ).apply {
            clear()
            set(Calendar.YEAR, ymd.year)
            set(Calendar.MONTH, ymd.month0)
            set(Calendar.DAY_OF_MONTH, ymd.day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /**
     * Converts a timestamp stored in Firestore/prefs into local noon for the intended calendar day.
     * Legacy Material 3 DatePicker values were saved as exact UTC midnight (00:00:00.000Z),
     * which would shift back a day in negative UTC offsets if read directly in local time.
     */
    fun normalizeStoredDateToLocalNoon(
        storedMillis: Long,
        localTz: TimeZone = TimeZone.getDefault()
    ): Long {
        if (storedMillis <= 0L) return storedMillis
        val ymd = if (storedMillis % DAY_MS == 0L) {
            extractYmd(storedMillis, UTC_TZ)
        } else {
            extractYmd(storedMillis, localTz)
        }
        return ymdToNoonMillis(ymd, localTz)
    }

    /** Converts a Material 3 DatePicker UTC-midnight value into local noon of the same calendar day. */
    fun utcPickerMillisToLocalNoon(
        utcPickerMillis: Long,
        localTz: TimeZone = TimeZone.getDefault()
    ): Long {
        val ymd = extractYmd(utcPickerMillis, UTC_TZ)
        return ymdToNoonMillis(ymd, localTz)
    }

    /** Converts a stored/local timestamp into UTC midnight for Material 3 rememberDatePickerState. */
    fun storedMillisToUtcPickerMillis(
        storedMillis: Long,
        localTz: TimeZone = TimeZone.getDefault()
    ): Long {
        val ymd = if (storedMillis % DAY_MS == 0L) {
            extractYmd(storedMillis, UTC_TZ)
        } else {
            extractYmd(storedMillis, localTz)
        }
        return ymdToUtcMidnightMillis(ymd)
    }

    /** Parses YYYY-MM-DD strictly in local timezone at noon (never UTC). */
    fun parseIsoDateToLocalNoon(
        isoDate: String,
        localTz: TimeZone = TimeZone.getDefault()
    ): Long? {
        val match = ISO_DATE_REGEX.matchEntire(isoDate.trim()) ?: return null
        val year = match.groupValues[1].toIntOrNull() ?: return null
        val month1 = match.groupValues[2].toIntOrNull() ?: return null
        val day = match.groupValues[3].toIntOrNull() ?: return null
        if (month1 !in 1..12 || day !in 1..31) return null
        return ymdToNoonMillis(Ymd(year, month1 - 1, day), localTz)
    }

    /** Formats a stored calendar date safely in local timezone without UTC day shift. */
    fun formatStoredDate(
        storedMillis: Long,
        pattern: String = "dd MMM yyyy",
        locale: Locale = Locale.getDefault(),
        localTz: TimeZone = TimeZone.getDefault()
    ): String {
        val normalized = normalizeStoredDateToLocalNoon(storedMillis, localTz)
        return SimpleDateFormat(pattern, locale).apply {
            timeZone = localTz
        }.format(Date(normalized))
    }

    /**
     * Exact calendar days from [fromMillis] to [toMillis] using local calendar dates
     * normalized via UTC noon math (immune to DST 23h/25h transitions).
     */
    fun daysBetweenLocalDates(
        fromMillis: Long,
        toMillis: Long,
        localTz: TimeZone = TimeZone.getDefault()
    ): Long {
        val fromYmd = if (fromMillis % DAY_MS == 0L) {
            extractYmd(fromMillis, UTC_TZ)
        } else {
            extractYmd(fromMillis, localTz)
        }
        val toYmd = if (toMillis % DAY_MS == 0L) {
            extractYmd(toMillis, UTC_TZ)
        } else {
            extractYmd(toMillis, localTz)
        }
        val fromUtc = ymdToNoonMillis(fromYmd, UTC_TZ)
        val toUtc = ymdToNoonMillis(toYmd, UTC_TZ)
        return (toUtc - fromUtc) / DAY_MS
    }

    /** Days together (inclusive calendar count, at least 1). */
    fun daysTogether(
        anniversaryMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        localTz: TimeZone = TimeZone.getDefault()
    ): Long {
        if (anniversaryMillis <= 0L) return 1L
        return max(1L, daysBetweenLocalDates(anniversaryMillis, nowMillis, localTz) + 1L)
    }

    /**
     * Exact signed calendar days until reunion (positive = future, 0 = today, negative = past).
     * Returns null when no reunion date is configured (<= 0).
     */
    fun signedDaysUntilReunion(
        reunionMillis: Long?,
        nowMillis: Long = System.currentTimeMillis(),
        localTz: TimeZone = TimeZone.getDefault()
    ): Long? {
        val target = reunionMillis ?: return null
        if (target <= 0L) return null
        return daysBetweenLocalDates(nowMillis, target, localTz)
    }

    /** Non-negative days until reunion (0 when unset, today, or past). */
    fun daysUntilReunion(
        reunionMillis: Long?,
        nowMillis: Long = System.currentTimeMillis(),
        localTz: TimeZone = TimeZone.getDefault()
    ): Long {
        val signed = signedDaysUntilReunion(reunionMillis, nowMillis, localTz) ?: return 0L
        return max(0L, signed)
    }

    data class AnniversaryCountdownInfo(
        val daysRemaining: Long,
        val nextAnniversaryMillis: Long,
        val upcomingYearNumber: Int,
        val yearProgress: Float,
        val isToday: Boolean
    )

    /**
     * Computes countdown to the next calendar anniversary (annual occurrence of [anniversaryMillis]),
     * handling leap-day Feb 29 safely and DST transitions via UTC noon math.
     * Returns null when [anniversaryMillis] <= 0.
     */
    fun computeAnniversaryCountdown(
        anniversaryMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        localTz: TimeZone = TimeZone.getDefault()
    ): AnniversaryCountdownInfo? {
        if (anniversaryMillis <= 0L) return null
        val startYmd = if (anniversaryMillis % DAY_MS == 0L) {
            extractYmd(anniversaryMillis, UTC_TZ)
        } else {
            extractYmd(anniversaryMillis, localTz)
        }
        val todayYmd = extractYmd(nowMillis, localTz)
        val todayUtcNoon = ymdToNoonMillis(todayYmd, UTC_TZ)
        val startUtcNoon = ymdToNoonMillis(startYmd, UTC_TZ)

        // If the start date itself is still in the future, count down directly to it.
        if (startUtcNoon > todayUtcNoon) {
            val daysLeft = (startUtcNoon - todayUtcNoon) / DAY_MS
            return AnniversaryCountdownInfo(
                daysRemaining = daysLeft,
                nextAnniversaryMillis = ymdToNoonMillis(startYmd, localTz),
                upcomingYearNumber = 1,
                yearProgress = 0f,
                isToday = false
            )
        }

        fun occurrenceForYear(year: Int): Ymd {
            val cal = Calendar.getInstance(UTC_TZ).apply {
                clear()
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, startYmd.month0)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            return Ymd(year, startYmd.month0, startYmd.day.coerceAtMost(maxDay))
        }

        val thisYearOcc = occurrenceForYear(todayYmd.year)
        val thisYearUtc = ymdToNoonMillis(thisYearOcc, UTC_TZ)

        val (prevOcc, nextOcc) = if (thisYearUtc >= todayUtcNoon) {
            occurrenceForYear(todayYmd.year - 1) to thisYearOcc
        } else {
            thisYearOcc to occurrenceForYear(todayYmd.year + 1)
        }

        val prevUtc = ymdToNoonMillis(prevOcc, UTC_TZ)
        val nextUtc = ymdToNoonMillis(nextOcc, UTC_TZ)
        val daysRemaining = max(0L, (nextUtc - todayUtcNoon) / DAY_MS)
        val totalCycleDays = max(1L, (nextUtc - prevUtc) / DAY_MS)
        val elapsedDays = (todayUtcNoon - prevUtc).coerceIn(0L, totalCycleDays * DAY_MS) / DAY_MS
        val isToday = daysRemaining == 0L
        val upcomingYear = max(1, nextOcc.year - startYmd.year)
        val progress = if (isToday) 1f else (elapsedDays.toFloat() / totalCycleDays.toFloat()).coerceIn(0f, 1f)

        return AnniversaryCountdownInfo(
            daysRemaining = daysRemaining,
            nextAnniversaryMillis = ymdToNoonMillis(nextOcc, localTz),
            upcomingYearNumber = upcomingYear,
            yearProgress = progress,
            isToday = isToday
        )
    }
}
