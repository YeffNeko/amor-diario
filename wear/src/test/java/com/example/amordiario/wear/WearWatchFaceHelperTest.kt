package com.example.amordiario.wear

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
    fun complicationSummaryDisplaysSyncedMoodDaysAndShortNote() {
        val synced = WearCoupleSnapshot(
            daysTogether = 240L,
            daysToReunion = 15L,
            partnerMood = "🥰 Enamorado",
            quickNote = "Te pienso todo el día",
            updatedAtMillis = 1_765_000_000_000L,
            bondMode = "couple"
        )
        val summary = WearWatchFaceHelper.buildCoupleComplicationSummary(synced)
        assertTrue(summary.isSynced)
        assertTrue(summary.shortTitle.contains("240d"))
        assertTrue(summary.longTitle.contains("🥰 Enamorado"))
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
    fun palettesDistinctAcrossThemesAndAmbientFormattingBounded() {
        val rose = WearWatchFaceHelper.paletteForTheme("rose_classic")
        val pokedex = WearWatchFaceHelper.paletteForTheme("pokedex_trainer")
        assertNotEquals(rose.accentPrimary, pokedex.accentPrimary)

        val longMood = "🥰 Muy feliz y emocionado contigo hoy"
        val ambientLine = WearWatchFaceHelper.formatAmbientStatusLine(
            WearCoupleSnapshot(daysTogether = 365L, partnerMood = longMood)
        )
        assertTrue(ambientLine.length <= 24)
        assertTrue(ambientLine.startsWith("365d · "))
    }
}
