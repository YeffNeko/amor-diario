package com.example.amordiario

import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.ReleaseMigrationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseMigrationHelperTest {

    @Test
    fun detectsLegacy74Markers() {
        assertTrue(ReleaseMigrationHelper.isLegacyVersionPolluted("7.4"))
        assertTrue(ReleaseMigrationHelper.isLegacyVersionPolluted("v7.4"))
        assertTrue(ReleaseMigrationHelper.isLegacyVersionPolluted("rose_classic_v7.4"))
        assertFalse(ReleaseMigrationHelper.isLegacyVersionPolluted("rose_classic"))
        assertFalse(ReleaseMigrationHelper.isLegacyVersionPolluted("starry_night"))
    }

    @Test
    fun sanitizeThemeId_cleansCorruptedValuesAndPreservesValidThemes() {
        assertEquals(
            AmorThemePreset.STARRY_NIGHT.key,
            ReleaseMigrationHelper.sanitizeThemeId("v7.4", isDarkFallback = true)
        )
        assertEquals(
            AmorThemePreset.ROSE_CLASSIC.key,
            ReleaseMigrationHelper.sanitizeThemeId("7.4", isDarkFallback = false)
        )
        assertEquals(
            AmorThemePreset.AURORA_BOREALIS.key,
            ReleaseMigrationHelper.sanitizeThemeId(AmorThemePreset.AURORA_BOREALIS.key, isDarkFallback = false)
        )
    }

    @Test
    fun sanitizeAppVersion_migratesToCurrentRelease92() {
        assertEquals("9.2", ReleaseMigrationHelper.sanitizeAppVersion("7.4", "9.2"))
        assertEquals("9.2", ReleaseMigrationHelper.sanitizeAppVersion("9.1", "9.2"))
        assertEquals("9.2", ReleaseMigrationHelper.sanitizeAppVersion("", "9.2"))
        assertEquals("9.2", ReleaseMigrationHelper.sanitizeAppVersion("9.2", "9.2"))
    }
}
