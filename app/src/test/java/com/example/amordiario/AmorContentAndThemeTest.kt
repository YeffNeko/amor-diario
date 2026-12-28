package com.example.amordiario

import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.ThemeCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AmorContentAndThemeTest {

    @Test
    fun dailyQuestionsAndBlindQuestionsHaveTenUniqueEntries() {
        assertEquals(10, CoupleContentRepository.allQuestions.size)
        assertEquals(10, CoupleContentRepository.blindQuestionsPool.size)
        assertEquals(10, CoupleContentRepository.allQuestions.map { it.id }.toSet().size)
        assertEquals(10, CoupleContentRepository.blindQuestionsPool.map { it.id }.toSet().size)
    }

    @Test
    fun dailyBlindQuestionRotatesDeterministicallyAtMidnight() {
        val dayOne = CoupleContentRepository.getDailyBlindQuestion("2026-12-10")
        val dayOneRepeated = CoupleContentRepository.getDailyBlindQuestion("2026-12-10")
        val dayTwo = CoupleContentRepository.getDailyBlindQuestion("2026-12-11")

        assertEquals(dayOne.id, dayOneRepeated.id)
        assertNotEquals(dayOne.id, dayTwo.id)
    }

    @Test
    fun starterKaraokeHasTenSongsWithYouTubeAndSpotifyLinks() {
        val songs = CoupleContentRepository.starterKaraokeSongs
        assertEquals(10, songs.size)
        assertEquals(10, songs.map { it.id }.toSet().size)
        songs.forEach { song ->
            assertTrue("Missing YouTube URL for ${song.title}", song.youtubeUrl.isNotBlank())
            assertTrue("Missing Spotify URL for ${song.title}", song.spotifyUrl.isNotBlank())
            assertTrue(song.spotifyUrl.startsWith("https://open.spotify.com/"))
        }
    }

    @Test
    fun pokedexThemePresetResolvesProperlyAsSpecialDarkTheme() {
        val preset = requireNotNull(AmorThemePreset.fromKey("pokedex_trainer"))
        assertEquals(AmorThemePreset.POKEDEX_TRAINER, preset)
        assertTrue(preset.isDark)
        assertEquals("pokedex_trainer", preset.key)
    }

    @Test
    fun fiveNewDarkThemesAndSpecialCategoryResolveProperly() {
        val expectedKeys = mapOf(
            "spider_verse_red" to AmorThemePreset.SPIDER_VERSE_RED,
            "symbiote_black" to AmorThemePreset.SYMBIOTE_BLACK,
            "rainy_night" to AmorThemePreset.RAINY_NIGHT,
            "warm_sunset_dark" to AmorThemePreset.WARM_SUNSET_DARK,
            "night_forest" to AmorThemePreset.NIGHT_FOREST
        )
        expectedKeys.forEach { (key, expected) ->
            val resolved = requireNotNull(AmorThemePreset.fromKey(key))
            assertEquals(expected, resolved)
            assertTrue("$key should be dark", resolved.isDark)
        }
        assertEquals(
            listOf(AmorThemePreset.SPIDER_VERSE_RED, AmorThemePreset.SYMBIOTE_BLACK),
            AmorThemePreset.specialPresets
        )
        assertEquals(ThemeCategory.SPECIAL, AmorThemePreset.SPIDER_VERSE_RED.category)
        assertEquals(ThemeCategory.SPECIAL, AmorThemePreset.SYMBIOTE_BLACK.category)
        assertEquals(
            AmorThemePreset.specialPresets.toSet(),
            AmorThemePreset.orderedGallery(ThemeCategory.SPECIAL).toSet()
        )
    }
}
