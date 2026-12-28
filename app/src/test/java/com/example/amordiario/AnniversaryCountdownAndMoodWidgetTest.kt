package com.example.amordiario

import com.example.amordiario.data.CalendarDateHelper
import com.example.amordiario.widget.GlanceWidgetThemeHelper
import com.example.amordiario.widget.WidgetSnapshotState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AnniversaryCountdownAndMoodWidgetTest {

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun localNoon(year: Int, month1: Int, day: Int, tz: TimeZone = utc): Long {
        return Calendar.getInstance(tz).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1 - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun baseSnapshot(
        selfAt: Long = 0L,
        partnerAt: Long = 0L
    ) = WidgetSnapshotState(
        isLoggedIn = true,
        hasCouple = true,
        coupleTitle = "A & B",
        myInitials = "A",
        partnerInitials = "B",
        partnerName = "Sofia",
        daysCount = 120L,
        sinceText = "Desde 01 ene 2026",
        reunionBadge = "✈️ 10d",
        partnerMood = "🥰 Feliz",
        partnerLastSeen = "En línea",
        partnerAvatarBase64 = "",
        distanceKm = 5.0,
        selfCity = "CDMX",
        partnerCity = "GDL",
        locationUpdatedAtMillis = 0L,
        lastMessageSender = "",
        lastMessagePreview = "",
        lastMessageAtMillis = 0L,
        heartbeatFeedback = "",
        heartbeatSentAtMillis = 0L,
        themeKey = "rose_classic",
        bondMode = "couple",
        anniversaryMillis = 0L,
        selfName = "Alex",
        selfMoodEmoji = "😴",
        selfMoodLabel = "Cansado",
        selfMoodNote = "Trabajando",
        selfMoodAtMillis = selfAt,
        partnerMoodEmoji = "🥰",
        partnerMoodLabel = "Feliz",
        partnerMoodNote = "Pensando en ti",
        partnerMoodAtMillis = partnerAt
    )

    @Test
    fun countdown_returnsNullWhenUnset() {
        assertNull(CalendarDateHelper.computeAnniversaryCountdown(0L, localNoon(2026, 5, 1), utc))
        assertNull(CalendarDateHelper.computeAnniversaryCountdown(-100L, localNoon(2026, 5, 1), utc))
    }

    @Test
    fun countdown_futureAnniversarySameYear() {
        val start = localNoon(2024, 10, 15)
        val now = localNoon(2026, 10, 5)
        val info = CalendarDateHelper.computeAnniversaryCountdown(start, now, utc)
        assertNotNull(info)
        assertEquals(10L, info!!.daysRemaining)
        assertEquals(2, info.upcomingYearNumber)
        assertFalse(info.isToday)
        assertTrue(info.yearProgress in 0.9f..0.99f)
    }

    @Test
    fun countdown_pastAnniversaryRollsToNextYear() {
        val start = localNoon(2023, 3, 10)
        val now = localNoon(2026, 3, 11)
        val info = CalendarDateHelper.computeAnniversaryCountdown(start, now, utc)
        assertNotNull(info)
        assertEquals(364L, info!!.daysRemaining)
        assertEquals(4, info.upcomingYearNumber)
        assertFalse(info.isToday)
        assertEquals("10 mar 2027", CalendarDateHelper.formatStoredDate(info.nextAnniversaryMillis, "dd MMM yyyy", java.util.Locale.forLanguageTag("es-ES"), utc))
    }

    @Test
    fun countdown_exactAnniversaryDay() {
        val start = localNoon(2024, 6, 20)
        val now = localNoon(2026, 6, 20)
        val info = CalendarDateHelper.computeAnniversaryCountdown(start, now, utc)
        assertNotNull(info)
        assertEquals(0L, info!!.daysRemaining)
        assertEquals(2, info.upcomingYearNumber)
        assertTrue(info.isToday)
        assertEquals(1f, info.yearProgress, 0.001f)
    }

    @Test
    fun countdown_leapDayClampsInNonLeapYear() {
        val start = localNoon(2024, 2, 29)
        val now = localNoon(2026, 2, 25)
        val info = CalendarDateHelper.computeAnniversaryCountdown(start, now, utc)
        assertNotNull(info)
        assertEquals(3L, info!!.daysRemaining)
        assertEquals(2, info.upcomingYearNumber)
        assertFalse(info.isToday)
        assertEquals("28 feb 2026", CalendarDateHelper.formatStoredDate(info.nextAnniversaryMillis, "dd MMM yyyy", java.util.Locale.forLanguageTag("es-ES"), utc))
    }

    @Test
    fun countdown_futureStartDateCountsDownToYearOne() {
        val start = localNoon(2027, 1, 10)
        val now = localNoon(2027, 1, 1)
        val info = CalendarDateHelper.computeAnniversaryCountdown(start, now, utc)
        assertNotNull(info)
        assertEquals(9L, info!!.daysRemaining)
        assertEquals(1, info.upcomingYearNumber)
        assertFalse(info.isToday)
        assertEquals(0f, info.yearProgress, 0.001f)
    }

    @Test
    fun latestMood_picksPartnerWhenNewer() {
        val (primary, secondary) = GlanceWidgetThemeHelper.resolveLatestMoodPair(
            baseSnapshot(selfAt = 1_000L, partnerAt = 5_000L)
        )
        assertTrue(primary.isPartner)
        assertEquals("Sofia", primary.displayName)
        assertEquals("🥰", primary.emoji)
        assertFalse(secondary.isPartner)
        assertEquals("Alex", secondary.displayName)
    }

    @Test
    fun latestMood_picksSelfWhenNewer() {
        val (primary, secondary) = GlanceWidgetThemeHelper.resolveLatestMoodPair(
            baseSnapshot(selfAt = 9_000L, partnerAt = 5_000L)
        )
        assertFalse(primary.isPartner)
        assertEquals("Alex", primary.displayName)
        assertEquals("😴", primary.emoji)
        assertEquals("Trabajando", primary.note)
        assertTrue(secondary.isPartner)
        assertEquals("Sofia", secondary.displayName)
    }

    @Test
    fun latestMood_defaultsToPartnerOnTieOrUnset() {
        val (primaryTie, _) = GlanceWidgetThemeHelper.resolveLatestMoodPair(
            baseSnapshot(selfAt = 5_000L, partnerAt = 5_000L)
        )
        assertTrue(primaryTie.isPartner)

        val (primaryZero, _) = GlanceWidgetThemeHelper.resolveLatestMoodPair(
            baseSnapshot(selfAt = 0L, partnerAt = 0L)
        )
        assertTrue(primaryZero.isPartner)
    }

    @Test
    fun partnerMood_alwaysPrioritizesPartnerEvenWhenSelfIsNewer() {
        val (partner, self) = GlanceWidgetThemeHelper.resolvePartnerMoodPair(
            baseSnapshot(selfAt = 99_000L, partnerAt = 5_000L)
        )
        assertTrue(partner.isPartner)
        assertEquals("Sofia", partner.displayName)
        assertEquals("🥰", partner.emoji)
        assertEquals("Feliz", partner.label)
        assertEquals("Pensando en ti", partner.note)
        assertFalse(self.isPartner)
        assertEquals("Alex", self.displayName)
    }
}
