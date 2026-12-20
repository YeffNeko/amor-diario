package com.example.amordiario.wear

import com.example.amordiario.wear.watchface.WatchFaceTapZone
import com.example.amordiario.wear.watchface.WearWatchFaceHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WearWatchFaceHelperTest {

    @Test
    fun resolveThemeKeyFollowsPhoneWhenAutoAndRespectsManualOverride() {
        assertEquals(
            "pokedex_trainer",
            WearWatchFaceHelper.resolveThemeKey("auto", "pokedex_trainer")
        )
        assertEquals(
            "rose_classic",
            WearWatchFaceHelper.resolveThemeKey("", "")
        )
        assertEquals(
            "fallout_vault3",
            WearWatchFaceHelper.resolveThemeKey("fallout_vault3", "rose_classic")
        )
    }

    @Test
    fun complicationSummaryHandlesDisconnectedOrEmptyStateSafely() {
        val unsynced = WearCoupleSnapshot(
            daysTogether = 12L,
            partnerMood = "",
            quickNote = "",
            updatedAtMillis = 0L
        )
        val summary = WearWatchFaceHelper.buildCoupleComplicationSummary(unsynced)
        assertFalse(summary.isSynced)
        assertEquals("12d 💞", summary.shortTitle)
        assertTrue(summary.shortText.isNotBlank())
        assertTrue(summary.longText.contains("teléfono", ignoreCase = true))
    }

    @Test
    fun complicationSummaryDisplaysSyncedMoodDaysStreakAndShortNote() {
        val synced = WearCoupleSnapshot(
            daysTogether = 240L,
            daysToReunion = 15L,
            partnerMood = "🥰 Enamorado",
            quickNote = "Te pienso todo el día",
            updatedAtMillis = 1_765_000_000_000L,
            bondMode = "couple",
            sharedStreak = 9L
        )
        val summary = WearWatchFaceHelper.buildCoupleComplicationSummary(synced)
        assertTrue(summary.isSynced)
        assertTrue(summary.shortTitle.contains("240d"))
        assertTrue(summary.shortTitle.contains("🔥9d"))
        assertTrue(summary.longTitle.contains("🥰 Enamorado"))
        assertTrue(summary.longTitle.contains("🔥9d"))
        assertTrue(summary.longText.contains("Te pienso todo el día"))
    }

    @Test
    fun heartbeatPulseIntensityIsActiveBrieflyAndStopsForBatterySafety() {
        val midPulse = WearWatchFaceHelper.computePulseIntensity(260L)
        val afterWindow = WearWatchFaceHelper.computePulseIntensity(WearWatchFaceHelper.PULSE_DURATION_MS + 100L)
        val negative = WearWatchFaceHelper.computePulseIntensity(-10L)

        assertTrue(midPulse > 0f && midPulse <= 1f)
        assertEquals(0f, afterWindow, 0.0001f)
        assertEquals(0f, negative, 0.0001f)
    }

    @Test
    fun palettesDistinctAcrossThemesAndAmbientFormattingIncludesStreakBounded() {
        val rose = WearWatchFaceHelper.paletteForTheme("rose_classic")
        val pokedex = WearWatchFaceHelper.paletteForTheme("pokedex_trainer")
        assertNotEquals(rose.accentPrimary, pokedex.accentPrimary)

        val longMood = "🥰 Muy feliz y emocionado contigo hoy"
        val ambientLine = WearWatchFaceHelper.formatAmbientStatusLine(
            WearCoupleSnapshot(daysTogether = 365L, partnerMood = longMood, sharedStreak = 14L)
        )
        assertTrue(ambientLine.length <= 26)
        assertTrue(ambientLine.startsWith("365d · 🔥14d · "))
    }

    @Test
    fun tapZoneAndHeaderAndAffectionFeedbackWorkCorrectly() {
        assertEquals(WatchFaceTapZone.QUICK_AFFECTION, WearWatchFaceHelper.resolveTapZone(80f, 400))
        assertEquals(WatchFaceTapZone.CENTER_PULSE, WearWatchFaceHelper.resolveTapZone(200f, 400))
        assertEquals(WatchFaceTapZone.COUPLE_STATUS, WearWatchFaceHelper.resolveTapZone(310f, 400))

        val withStreak = WearWatchFaceHelper.formatWatchFaceHeader(
            WearCoupleSnapshot(daysTogether = 50L, sharedStreak = 7L)
        )
        assertEquals("AMOR DIARIO · 50D · 🔥7D", withStreak)

        val withoutStreak = WearWatchFaceHelper.formatWatchFaceHeader(
            WearCoupleSnapshot(daysTogether = 50L, sharedStreak = 0L)
        )
        assertEquals("AMOR DIARIO · 50D", withoutStreak)

        assertTrue(WearWatchFaceHelper.isAffectionFeedbackActive(5000L, 4500L))
        assertFalse(WearWatchFaceHelper.isAffectionFeedbackActive(5000L, 5100L))
        assertFalse(WearWatchFaceHelper.isAffectionFeedbackActive(0L, 100L))
    }

    @Test
    fun thinkingOfYouDisplaysBeforeExpiryAndClearsCleanlyAfterExpiry() {
        val now = 1_765_000_000_000L
        val snapshot = WearCoupleSnapshot(
            daysTogether = 88L,
            partnerMood = "🥰 Feliz",
            quickNote = "Nota fija de respaldo",
            updatedAtMillis = now,
            sharedStreak = 5L,
            thinkingText = "Te extraño mucho",
            thinkingExpiresAtMillis = now + 2 * 3_600_000L
        )

        val beforeExpiry = WearWatchFaceHelper.buildCoupleComplicationSummary(
            snapshot = snapshot,
            nowMillis = now + 60_000L
        )
        assertTrue(beforeExpiry.longText.contains("Te extraño mucho"))
        assertTrue(beforeExpiry.shortText.contains("💭"))

        val ambientActive = WearWatchFaceHelper.formatAmbientStatusLine(snapshot, now + 60_000L)
        assertTrue(ambientActive.contains("💭"))
        assertTrue(ambientActive.length <= 26)

        val afterExpiry = WearWatchFaceHelper.buildCoupleComplicationSummary(
            snapshot = snapshot,
            nowMillis = now + 3 * 3_600_000L
        )
        assertFalse(afterExpiry.longText.contains("Te extraño mucho"))
        assertTrue(afterExpiry.longText.contains("Nota fija de respaldo"))

        val ambientExpired = WearWatchFaceHelper.formatAmbientStatusLine(snapshot, now + 3 * 3_600_000L)
        assertFalse(ambientExpired.contains("💭"))
        assertTrue(ambientExpired.contains("🥰 Feliz"))
    }

    @Test
    fun christmasSeasonDetectsOnlyDecember() {
        assertTrue(WearWatchFaceHelper.isChristmasSeason(12))
        assertFalse(WearWatchFaceHelper.isChristmasSeason(1))
        assertFalse(WearWatchFaceHelper.isChristmasSeason(6))
        assertFalse(WearWatchFaceHelper.isChristmasSeason(11))
    }

    @Test
    fun quickMoodsDefinesSixDistinctPhoneMatchingMoods() {
        assertEquals(6, WearQuickMoods.ALL.size)
        assertEquals(6, WearQuickMoods.ALL.map { it.id }.toSet().size)
        assertEquals(6, WearQuickMoods.ALL.map { it.emoji }.toSet().size)
        assertTrue(WearQuickMoods.isSelectedMood("🥰 Feliz contigo", "🥰"))
        assertFalse(WearQuickMoods.isSelectedMood("🥰 Feliz contigo", "😴"))
        assertFalse(WearQuickMoods.isSelectedMood("", "🥺"))
    }
}
