package com.example.amordiario

import com.example.amordiario.data.AnimalSoundCatalog
import com.example.amordiario.data.AnimalSoundChatPayload
import com.example.amordiario.data.AnimalSoundFilter
import com.example.amordiario.data.AnimalSoundItem
import com.example.amordiario.data.AnimalSoundSourcePolicy
import com.example.amordiario.data.AnimalSoundSourceResolution
import com.example.amordiario.ui.components.AnimalSoundPickerPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AnimalSoundModelsTest {

    @Test
    fun catalog_containsOfficial21AnimalsWithUniqueIdsAnd3dKeys() {
        val expectedIds = setOf(
            "perro", "gato", "leon", "lobo", "elefante",
            "mono", "pajaro", "buho", "vaca", "caballo",
            "oveja", "cerdo", "pato", "rana", "delfin",
            "grillo", "zorro", "tigre", "oso", "aguila",
            "foca"
        )
        val all = AnimalSoundCatalog.all
        assertEquals(21, all.size)
        assertEquals(21, all.map { it.id }.toSet().size)
        assertEquals(expectedIds, all.map { it.id }.toSet())
        assertTrue(all.all { it.asset3dKey.isNotBlank() && it.previewRes.isNotBlank() })
        assertTrue(all.all { it.emoji.isNotBlank() && it.category.isNotBlank() })
    }

    @Test
    fun normalizeId_mapsLegacyEnglishAliasesToCanonicalSpanishIds() {
        assertEquals("perro", AnimalSoundCatalog.normalizeId("puppy"))
        assertEquals("gato", AnimalSoundCatalog.normalizeId("kitty"))
        assertEquals("oso", AnimalSoundCatalog.normalizeId("gray_bear"))
        assertEquals("zorro", AnimalSoundCatalog.normalizeId("fox"))
        assertEquals("delfin", AnimalSoundCatalog.normalizeId("DOLPHIN"))
        assertEquals("aguila", AnimalSoundCatalog.normalizeId("eagle"))
        assertEquals("foca", AnimalSoundCatalog.normalizeId("seal"))
        assertNotNull(AnimalSoundCatalog.findById("foca"))
        assertNull(AnimalSoundCatalog.normalizeId("   "))
    }

    @Test
    fun filter_matchesQueryCategoryAndFavorites() {
        val favs = setOf("kitty", "delfin")

        val onlyFavs = AnimalSoundCatalog.filter(
            items = AnimalSoundCatalog.all,
            query = "",
            filter = AnimalSoundFilter.FAVORITES,
            favorites = favs
        )
        assertEquals(setOf("gato", "delfin"), onlyFavs.map { it.id }.toSet())

        val queryHowl = AnimalSoundCatalog.filter(
            items = AnimalSoundCatalog.all,
            query = "aullido nocturno",
            filter = AnimalSoundFilter.ALL,
            favorites = favs
        )
        assertEquals(listOf("lobo"), queryHowl.map { it.id })

        val aquatic = AnimalSoundCatalog.filter(
            items = AnimalSoundCatalog.all,
            query = "",
            filter = AnimalSoundFilter.AQUATIC,
            favorites = favs
        )
        assertEquals(setOf("rana", "delfin", "foca"), aquatic.map { it.id }.toSet())
    }

    @Test
    fun topFavoritesForWidget_fallsBackToThreeDefaults() {
        val withOne = AnimalSoundCatalog.topFavoritesForWidget(setOf("aguila"), limit = 3)
        assertEquals(3, withOne.size)
        assertEquals("aguila", withOne.first().id)
        assertEquals(3, withOne.map { it.id }.toSet().size)

        val withEmpty = AnimalSoundCatalog.topFavoritesForWidget(emptySet(), limit = 3)
        assertEquals(3, withEmpty.size)
        assertEquals(listOf("perro", "gato", "delfin"), withEmpty.map { it.id })
    }

    @Test
    fun chatPayload_roundTripsAndParsesLegacyAliases() {
        val original = AnimalSoundChatPayload(
            soundId = "zorro",
            displayName = "Zorro",
            emoji = "🦊"
        )
        val encoded = original.encode()
        val parsed = AnimalSoundChatPayload.parse(encoded, original.emoji)
        assertNotNull(parsed)
        assertEquals("zorro", parsed?.soundId)
        assertEquals("Zorro", parsed?.displayName)
        assertEquals("🦊", parsed?.emoji)

        val legacyParsed = AnimalSoundChatPayload.parse("[ANIMAL_SOUND]:fox|Zorrito", "🦊")
        assertNotNull(legacyParsed)
        assertEquals("zorro", legacyParsed?.soundId)
        assertEquals("Zorrito", legacyParsed?.displayName)

        assertNull(AnimalSoundChatPayload.parse("Hola amor", "❤️"))
        assertNull(AnimalSoundChatPayload.parse("[ANIMAL_SOUND]:   ", "🐾"))
    }

    @Test
    fun chatAudioPicker_exposesFullOfficial21AnimalCatalog() {
        val pickerCatalog = AnimalSoundPickerPolicy.catalog()
        assertEquals(21, pickerCatalog.size)
        assertEquals(AnimalSoundCatalog.all.map { it.id }, pickerCatalog.map { it.id })
        assertTrue(pickerCatalog.all { it.asset3dKey.isNotBlank() && it.name.isNotBlank() })
    }

    @Test
    fun sourcePolicy_forbidsSyntheticFallbackAndReturnsUnavailableWithoutRealAudio() {
        assertFalse(AnimalSoundSourcePolicy.ALLOW_SYNTHETIC_FALLBACK)

        val noUrlItem = AnimalSoundItem(
            id = "perro",
            name = "Perro",
            category = "mamiferos",
            emoji = "🐶",
            audioUrl = null,
            soundLabel = "Guau guau",
            description = "Ladrido"
        )
        val missing = AnimalSoundSourcePolicy.resolveSource(
            item = noUrlItem,
            hasCachedFile = false,
            hasBundledRaw = false
        )
        assertTrue(missing is AnimalSoundSourceResolution.Unavailable)

        val withUrl = noUrlItem.copy(audioUrl = "https://example.com/perro.mp3")
        val remote = AnimalSoundSourcePolicy.resolveSource(
            item = withUrl,
            hasCachedFile = false,
            hasBundledRaw = false
        )
        assertTrue(remote is AnimalSoundSourceResolution.Remote)

        val cached = AnimalSoundSourcePolicy.resolveSource(
            item = noUrlItem,
            hasCachedFile = true,
            hasBundledRaw = false
        )
        assertTrue(cached is AnimalSoundSourceResolution.Cached)

        val bundled = AnimalSoundSourcePolicy.resolveSource(
            item = noUrlItem,
            hasCachedFile = false,
            hasBundledRaw = true
        )
        assertTrue(bundled is AnimalSoundSourceResolution.BundledRaw)
    }

    @Test
    fun animalSoundPipeline_containsNoSyntheticToneFallbackReferences() {
        val forbiddenTokens = listOf(
            "ToneGenerator",
            "AudioTrack",
            "synthesizeSpeciesWav",
            "PetSfxPlayer"
        )
        val relativePaths = listOf(
            "src/main/java/com/example/amordiario/data/AnimalSoundCacheRepository.kt",
            "src/main/java/com/example/amordiario/data/AnimalSoundModels.kt",
            "src/main/java/com/example/amordiario/util/AnimalSoundPlayer.kt",
            "src/main/java/com/example/amordiario/viewmodel/AnimalSoundsViewModel.kt",
            "src/main/java/com/example/amordiario/ui/components/AnimalSoundsSection.kt",
            "src/main/java/com/example/amordiario/ui/components/ChatBubble92.kt",
            "src/main/java/com/example/amordiario/widget/FavoriteAnimalSoundsGlanceWidget.kt"
        )
        val baseDir = listOf(File("."), File("app"))
            .firstOrNull { File(it, relativePaths.first()).exists() }
            ?: error("Could not locate app source directory for regression scan")

        for (rel in relativePaths) {
            val file = File(baseDir, rel)
            assertTrue("Missing source file: ${file.path}", file.exists())
            val content = file.readText()
            for (token in forbiddenTokens) {
                assertFalse(
                    "Forbidden synthetic fallback token '$token' found in $rel",
                    content.contains(token)
                )
            }
        }
    }

    @Test
    fun bundledRawResources_includeAll20AnimalMp3sAnd4PetActionWavs() {
        val baseDir = listOf(File("."), File("app"))
            .firstOrNull { File(it, "src/main/res/raw").exists() }
            ?: error("Could not locate app/src/main/res/raw")
        val rawDir = File(baseDir, "src/main/res/raw")

        for (item in AnimalSoundCatalog.all) {
            val fileName = if (item.id == "foca") "pet_seal.wav" else "animal_${item.id}.mp3"
            val audioFile = File(rawDir, fileName)
            assertTrue("Missing bundled audio for ${item.id}: ${audioFile.path}", audioFile.exists())
            assertTrue("Empty bundled audio for ${item.id}", audioFile.length() > 1024L)
        }

        val expectedActions = listOf(
            "accion_alimentar.wav",
            "accion_banar.wav",
            "accion_dormir.wav",
            "accion_jugar.wav",
            "pet_seal.wav"
        )
        for (fileName in expectedActions) {
            val wav = File(rawDir, fileName)
            assertTrue("Missing pet action audio: ${wav.path}", wav.exists())
            assertTrue("Empty pet action audio: $fileName", wav.length() > 1024L)
        }
    }
}
