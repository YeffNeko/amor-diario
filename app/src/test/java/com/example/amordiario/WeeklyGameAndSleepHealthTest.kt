package com.example.amordiario

import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.SleepQualityLevel
import com.example.amordiario.data.WeeklyGameLogic
import com.example.amordiario.sleep.HealthConnectSleepLogic
import com.example.amordiario.sleep.SleepSessionSample
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class WeeklyGameAndSleepHealthTest {

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun utcMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(utc).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun weeklyGameWeekKeyResetsBetweenWeeks() {
        val sundayNight = utcMillis(2026, 12, 6, 23, 55)
        val mondayMidnight = utcMillis(2026, 12, 7, 0, 5)
        val sundayKey = WeeklyGameLogic.currentWeekKey(sundayNight, utc)
        val mondayKey = WeeklyGameLogic.currentWeekKey(mondayMidnight, utc)
        assertNotEquals(sundayKey, mondayKey)
        assertTrue(WeeklyGameLogic.millisUntilNextMondayReset(sundayNight, utc) <= 10 * 60_000L)
    }

    @Test
    fun weeklyGameExtractScoreboardSeparatesSelfAndPartnerAndRespectsLocalOverride() {
        val weekKey = "2026-W50"
        val memories = listOf(
            CoupleMemoryDoc(
                id = "m1",
                memoryType = "quiz",
                category = WeeklyGameLogic.categoryForWeek(weekKey),
                title = "420",
                authorUid = "uid_me"
            ),
            CoupleMemoryDoc(
                id = "m2",
                memoryType = "quiz",
                category = WeeklyGameLogic.categoryForWeek(weekKey),
                title = "510",
                authorUid = "uid_partner"
            ),
            CoupleMemoryDoc(
                id = "m3",
                memoryType = "quiz",
                category = WeeklyGameLogic.categoryForWeek("2026-W49"),
                title = "9999",
                authorUid = "uid_me"
            )
        )

        val scoreboard = WeeklyGameLogic.extractScoreboard(
            memories = memories,
            weekKey = weekKey,
            myUid = "uid_me",
            partnerUid = "uid_partner",
            myName = "Jefferson",
            partnerName = "Mi Amor",
            localMyScoreOverride = 600
        )

        assertEquals(600, scoreboard.myScore)
        assertEquals(510, scoreboard.partnerScore)
        assertEquals("game3d_2026-W50_uid_me", WeeklyGameLogic.memoryDocId("2026-W50", "uid_me"))
    }

    @Test
    fun healthConnectPrefersWatchSleepSessionEndingToday() {
        val now = utcMillis(2026, 12, 10, 9, 0)
        val phoneNap = SleepSessionSample(
            startMillis = utcMillis(2026, 12, 9, 15, 0),
            endMillis = utcMillis(2026, 12, 9, 16, 0),
            fromWatch = false,
            title = "Siesta"
        )
        val phoneNight = SleepSessionSample(
            startMillis = utcMillis(2026, 12, 9, 23, 30),
            endMillis = utcMillis(2026, 12, 10, 7, 30),
            fromWatch = false
        )
        val watchNight = SleepSessionSample(
            startMillis = utcMillis(2026, 12, 9, 23, 45),
            endMillis = utcMillis(2026, 12, 10, 7, 45),
            fromWatch = true
        )

        val picked = HealthConnectSleepLogic.pickPrimarySleepWindow(
            samples = listOf(phoneNap, phoneNight, watchNight),
            nowMs = now,
            timeZone = utc
        )
        assertNotNull(picked)
        assertTrue(picked!!.fromWatch)
        assertEquals(480, picked.durationMinutes)
        assertEquals(SleepQualityLevel.FULL, picked.quality)
        assertEquals("2026-12-10", picked.dayKey)
    }

    @Test
    fun healthConnectIgnoresSessionsUnderMinimumDurationOrStale() {
        val now = utcMillis(2026, 12, 10, 9, 0)
        val tooShort = SleepSessionSample(
            startMillis = utcMillis(2026, 12, 10, 7, 0),
            endMillis = utcMillis(2026, 12, 10, 7, 15),
            fromWatch = true
        )
        val tooOld = SleepSessionSample(
            startMillis = utcMillis(2026, 12, 7, 23, 0),
            endMillis = utcMillis(2026, 12, 8, 7, 0),
            fromWatch = true
        )

        val picked = HealthConnectSleepLogic.pickPrimarySleepWindow(
            samples = listOf(tooShort, tooOld),
            nowMs = now,
            timeZone = utc
        )
        assertNull(picked)
        assertFalse(tooShort.durationMinutes >= 30)
    }
}
