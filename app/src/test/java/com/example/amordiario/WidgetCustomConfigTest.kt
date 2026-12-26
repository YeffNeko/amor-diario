package com.example.amordiario

import com.example.amordiario.widget.WidgetCornerPreset
import com.example.amordiario.widget.WidgetCustomConfig
import com.example.amordiario.widget.WidgetPhotoLayout
import com.example.amordiario.widget.WidgetStylePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetCustomConfigTest {

    @Test
    fun encodeDecode_roundTripPreservesAllFields() {
        val original = WidgetCustomConfig(
            stylePreset = WidgetStylePreset.STARRY_NIGHT,
            photoLayout = WidgetPhotoLayout.POLAROID_CARD,
            cornerPreset = WidgetCornerPreset.SOFT,
            customTitle = "Jeff & Princesa",
            customCaption = "Siempre juntos",
            showDaysCounter = true,
            showStartDate = false,
            showReunionCountdown = true,
            showHeartIcon = false,
            showPartnerMood = true,
            overlayAlpha = 0.55f,
            photoUpdatedAtMs = 1700000123L,
            secondaryPhotoUpdatedAtMs = 1700000456L
        )
        val encoded = WidgetCustomConfig.encode(original)
        val decoded = WidgetCustomConfig.decode(encoded)

        assertEquals(original, decoded)
    }

    @Test
    fun decode_handlesNullBlankAndMalformedInputGracefully() {
        val defaultCfg = WidgetCustomConfig()
        assertEquals(defaultCfg, WidgetCustomConfig.decode(null))
        assertEquals(defaultCfg, WidgetCustomConfig.decode("   "))

        val malformed = WidgetCustomConfig.decode(
            """
            style=unknown_style
            layout=weird
            corner=none
            showDays=maybe
            overlay=NaN
            photoAt=-99
            badlinewithoutseparator
            """.trimIndent()
        )
        assertEquals(WidgetStylePreset.FOLLOW_APP, malformed.stylePreset)
        assertEquals(WidgetPhotoLayout.PHOTO_BACKGROUND, malformed.photoLayout)
        assertEquals(WidgetCornerPreset.ROUNDED, malformed.cornerPreset)
        assertTrue(malformed.showDaysCounter)
        assertEquals(WidgetCustomConfig.DEFAULT_OVERLAY_ALPHA, malformed.overlayAlpha, 0.001f)
        assertEquals(0L, malformed.photoUpdatedAtMs)
    }

    @Test
    fun sanitizeAndClamp_enforceSafeBoundsAndCharacters() {
        val raw = WidgetCustomConfig(
            customTitle = "Hola\n=Mundo".repeat(8),
            customCaption = "Nota\rcorta=bonita".repeat(6),
            overlayAlpha = 0.99f
        )
        val clean = WidgetCustomConfig.normalize(raw)
        assertFalse(clean.customTitle.contains('\n'))
        assertFalse(clean.customTitle.contains('='))
        assertTrue(clean.customTitle.length <= WidgetCustomConfig.MAX_TITLE_LEN)
        assertFalse(clean.customCaption.contains('\r'))
        assertFalse(clean.customCaption.contains('='))
        assertTrue(clean.customCaption.length <= WidgetCustomConfig.MAX_CAPTION_LEN)
        assertEquals(WidgetCustomConfig.MAX_OVERLAY_ALPHA, clean.overlayAlpha, 0.001f)

        assertEquals(
            WidgetCustomConfig.MIN_OVERLAY_ALPHA,
            WidgetCustomConfig.clampOverlayAlpha(-2f),
            0.001f
        )
        assertEquals(
            WidgetCustomConfig.DEFAULT_OVERLAY_ALPHA,
            WidgetCustomConfig.clampOverlayAlpha(Float.NaN),
            0.001f
        )
    }

    @Test
    fun effectiveTextHelpers_respectTogglesAndModes() {
        val cfg = WidgetCustomConfig(customTitle = "Nosotros", showHeartIcon = true)
        assertEquals("💖 Nosotros", WidgetCustomConfig.effectiveTitle(cfg, "Fallback", isLoggedIn = true))
        assertEquals("Amor Diario", WidgetCustomConfig.effectiveTitle(cfg, "Fallback", isLoggedIn = false))

        val noHeart = cfg.copy(customTitle = "💖 Nosotros", showHeartIcon = false)
        assertEquals("Nosotros", WidgetCustomConfig.effectiveTitle(noHeart, "Fallback", isLoggedIn = true))

        assertEquals("1", WidgetCustomConfig.effectiveDaysNumber(1L, isLoggedIn = true, hasCouple = true))
        assertEquals("0", WidgetCustomConfig.effectiveDaysNumber(250L, isLoggedIn = true, hasCouple = false))
        assertEquals("día juntos ✨", WidgetCustomConfig.effectiveDaysUnit(1L, true, true, "couple", true))
        assertEquals("días juntos", WidgetCustomConfig.effectiveDaysUnit(12L, true, true, "couple", false))
        assertEquals("días conectados ✨", WidgetCustomConfig.effectiveDaysUnit(5L, true, true, "friends", true))
        assertEquals("días por contar ✨", WidgetCustomConfig.effectiveDaysUnit(5L, false, false, "couple", true))

        val customCaptionCfg = WidgetCustomConfig(customCaption = "Mi lugar favorito", showStartDate = false)
        assertEquals("Mi lugar favorito", WidgetCustomConfig.effectiveFooterLine(customCaptionCfg, "Desde 01 Ene", true, true))
        val hiddenStartCfg = WidgetCustomConfig(customCaption = "", showStartDate = false)
        assertEquals("", WidgetCustomConfig.effectiveFooterLine(hiddenStartCfg, "Desde 01 Ene", true, true))

        val hiddenReunion = WidgetCustomConfig(showReunionCountdown = false)
        assertEquals("", WidgetCustomConfig.effectiveReunionBadge(hiddenReunion, "✈️ 5d", true, true))
        val shownReunion = WidgetCustomConfig(showReunionCountdown = true)
        assertEquals("✈️ 5d", WidgetCustomConfig.effectiveReunionBadge(shownReunion, "✈️ 5d", true, true))
    }

    @Test
    fun resolvePalette_returnsExpectedThemePolarity() {
        assertTrue(WidgetCustomConfig.resolvePalette(WidgetStylePreset.STARRY_NIGHT, "rose_classic").isDark)
        assertFalse(WidgetCustomConfig.resolvePalette(WidgetStylePreset.SOFT_CREAM, "starry_night").isDark)
        assertTrue(WidgetCustomConfig.resolvePalette(WidgetStylePreset.OCEAN_GLASS, "rose_classic").isGlass)
        assertTrue(WidgetCustomConfig.resolvePalette(WidgetStylePreset.FOLLOW_APP, "starry_night").isDark)
        assertFalse(WidgetCustomConfig.resolvePalette(WidgetStylePreset.FOLLOW_APP, "rose_classic").isDark)
    }
}
