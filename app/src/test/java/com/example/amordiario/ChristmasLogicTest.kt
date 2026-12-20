package com.example.amordiario

import com.example.amordiario.data.ChristmasGiftItem
import com.example.amordiario.data.ChristmasLightsStyle
import com.example.amordiario.data.ChristmasLogic
import com.example.amordiario.data.ChristmasOrnamentStyle
import com.example.amordiario.data.ChristmasStarStyle
import com.example.amordiario.data.ChristmasTreeConfig
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.GiftRibbonColor
import com.example.amordiario.data.GiftWrapColor
import com.example.amordiario.data.TreeTabVisibility
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ChristmasLogicTest {

    @Test
    fun treeConfigEncodeDecodeRoundTripAndSanitization() {
        val original = ChristmasTreeConfig(
            lightsStyle = ChristmasLightsStyle.WINTER_BLUE,
            ornamentStyle = ChristmasOrnamentStyle.EMERALD_JEWEL,
            starStyle = ChristmasStarStyle.LOVE_HEART,
            baseMessage = "Jeff | Ana\n2026",
            updatedAtMillis = 1_766_200_000_000L
        )
        val encoded = original.encode()
        val decoded = ChristmasTreeConfig.decode(encoded)

        assertEquals(ChristmasLightsStyle.WINTER_BLUE, decoded.lightsStyle)
        assertEquals(ChristmasOrnamentStyle.EMERALD_JEWEL, decoded.ornamentStyle)
        assertEquals(ChristmasStarStyle.LOVE_HEART, decoded.starStyle)
        assertEquals(1_766_200_000_000L, decoded.updatedAtMillis)
        assertEquals("Jeff   Ana 2026", decoded.baseMessage)
    }

    @Test
    fun giftCompactCacheRoundTripPreservesFields() {
        val gifts = listOf(
            ChristmasGiftItem(
                id = "gift_1",
                authorUid = "uid_a",
                titleHint = "Para ti",
                letterBody = "Feliz Navidad mi amor",
                wrapColor = GiftWrapColor.EMERALD,
                ribbonColor = GiftRibbonColor.GOLD,
                unlockAtMillis = 1_766_620_800_000L,
                openedAtMillis = null,
                openedByUid = null,
                createdAtMillis = 1_766_200_000_000L
            ),
            ChristmasGiftItem(
                id = "gift_2",
                authorUid = "uid_b",
                titleHint = "Ábrelo con calma",
                letterBody = "Gracias por este año juntos",
                wrapColor = GiftWrapColor.ROSE_GOLD,
                ribbonColor = GiftRibbonColor.SILVER,
                unlockAtMillis = 1_766_620_800_000L,
                openedAtMillis = 1_766_630_000_000L,
                openedByUid = "uid_a",
                createdAtMillis = 1_766_210_000_000L
            )
        )

        val encoded = ChristmasLogic.encodeGiftCacheList(gifts)
        val decoded = ChristmasLogic.decodeGiftCacheList(encoded)

        assertEquals(2, decoded.size)
        assertEquals(gifts[0], decoded[0])
        assertEquals(gifts[1], decoded[1])
    }

    @Test
    fun giftCategoryPackingStaysWithinFirestoreRuleLimit() {
        GiftWrapColor.entries.forEach { wrap ->
            GiftRibbonColor.entries.forEach { ribbon ->
                val packed = ChristmasLogic.packGiftCategory(wrap, ribbon)
                assertTrue("Category too long: $packed", packed.length <= 60)
                val (parsedWrap, parsedRibbon) = ChristmasLogic.parseGiftColors(packed)
                assertEquals(wrap, parsedWrap)
                assertEquals(ribbon, parsedRibbon)
            }
        }
    }

    @Test
    fun giftDateLockEnforcesDec25MidnightAndComputesCountdown() {
        val tz = TimeZone.getTimeZone("UTC")
        val dec20 = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 20, 12, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val unlockMs = ChristmasLogic.dec25UnlockMillis(dec20, tz)

        val unlockCal = Calendar.getInstance(tz).apply { timeInMillis = unlockMs }
        assertEquals(2026, unlockCal.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, unlockCal.get(Calendar.MONTH))
        assertEquals(25, unlockCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, unlockCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, unlockCal.get(Calendar.MINUTE))

        val lockedGift = ChristmasGiftItem(
            id = "g1",
            authorUid = "u1",
            titleHint = "Pista",
            letterBody = "Carta secreta",
            wrapColor = GiftWrapColor.CRIMSON,
            ribbonColor = GiftRibbonColor.GOLD,
            unlockAtMillis = unlockMs,
            openedAtMillis = null,
            openedByUid = null,
            createdAtMillis = dec20
        )

        assertFalse(ChristmasLogic.isChristmasGiftUnlocked(lockedGift, dec20))
        val countdown = ChristmasLogic.computeCountdown(unlockMs, dec20)
        assertFalse(countdown.isUnlocked)
        assertEquals(4L, countdown.days)
        assertEquals(11L, countdown.hours)
        assertEquals(30L, countdown.minutes)

        // Exactly Dec 25 00:00 unlocks
        assertTrue(ChristmasLogic.isChristmasGiftUnlocked(lockedGift, unlockMs))
        val unlockedCountdown = ChristmasLogic.computeCountdown(unlockMs, unlockMs)
        assertTrue(unlockedCountdown.isUnlocked)
        assertEquals(0L, unlockedCountdown.days)
        assertEquals(0L, unlockedCountdown.hours)
        assertEquals(0L, unlockedCountdown.minutes)

        // Already opened gift stays readable regardless of clock
        assertTrue(ChristmasLogic.isChristmasGiftUnlocked(lockedGift.copy(openedAtMillis = dec20), dec20))
    }

    @Test
    fun estimateServerOffsetDetectsForwardDriftAndIgnoresUnreasonableClock() {
        val localNow = 1_766_200_000_000L
        val driftMs = 2L * 3_600_000L // +2h server ahead
        val docAhead = CoupleMemoryDoc(
            id = "m1",
            updatedAt = Timestamp((localNow + driftMs) / 1000L, 0)
        )
        assertEquals(driftMs, ChristmasLogic.estimateServerOffsetMillis(listOf(docAhead), localNow))

        val docTooFar = CoupleMemoryDoc(
            id = "m2",
            updatedAt = Timestamp((localNow + 40L * 86_400_000L) / 1000L, 0)
        )
        assertEquals(0L, ChristmasLogic.estimateServerOffsetMillis(listOf(docTooFar), localNow))
    }

    @Test
    fun decemberQuestionsPoolHasTwelveEntriesAndRoutesOnlyInDecember() {
        assertEquals(12, CoupleContentRepository.decemberQuestionsPool.size)
        assertTrue(ChristmasLogic.isDecemberDayKey("2026-12-20"))
        assertFalse(ChristmasLogic.isDecemberDayKey("2026-11-20"))

        val decQuestion = CoupleContentRepository.getDailyBlindQuestion("2026-12-20")
        assertTrue(ChristmasLogic.isDecemberQuestionId(decQuestion.id))
        assertNotNull(CoupleContentRepository.decemberQuestionsPool.firstOrNull { it.id == decQuestion.id })

        val novQuestion = CoupleContentRepository.getDailyBlindQuestion("2026-11-20")
        assertFalse(ChristmasLogic.isDecemberQuestionId(novQuestion.id))
    }

    @Test
    fun extractTreeConfigAndGiftsFiltersProperly() {
        val cfg = ChristmasTreeConfig(
            lightsStyle = ChristmasLightsStyle.PASTEL_MAGIC,
            ornamentStyle = ChristmasOrnamentStyle.SNOW_WHITE,
            starStyle = ChristmasStarStyle.DIAMOND_ICE,
            baseMessage = "Amor 2026",
            updatedAtMillis = 100L
        )
        val docs = listOf(
            CoupleMemoryDoc(
                id = ChristmasLogic.TREE_CONFIG_DOC_ID,
                memoryType = ChristmasLogic.TREE_CONFIG_MEMORY_TYPE,
                category = ChristmasLogic.TREE_CONFIG_CATEGORY,
                body = cfg.encode(),
                eventTimestamp = 100L
            ),
            CoupleMemoryDoc(
                id = "xmas_g1",
                authorUid = "u1",
                memoryType = ChristmasLogic.GIFT_MEMORY_TYPE,
                category = ChristmasLogic.packGiftCategory(GiftWrapColor.ROYAL_BLUE, GiftRibbonColor.ROSE),
                title = "Sorpresa azul",
                body = "Te amo mucho",
                eventTimestamp = 1_766_620_800_000L
            ),
            CoupleMemoryDoc(
                id = "regular_capsule",
                authorUid = "u1",
                memoryType = ChristmasLogic.GIFT_MEMORY_TYPE,
                category = "Cuando tengas un día pesado",
                title = "Ánimo",
                body = "Eres increíble"
            )
        )

        val extractedCfg = ChristmasLogic.extractTreeConfig(docs)
        assertNotNull(extractedCfg)
        assertEquals(ChristmasLightsStyle.PASTEL_MAGIC, extractedCfg?.lightsStyle)
        assertEquals("Amor 2026", extractedCfg?.baseMessage)

        val gifts = ChristmasLogic.extractGifts(docs, fallbackNowMillis = 500L)
        assertEquals(1, gifts.size)
        assertEquals("xmas_g1", gifts[0].id)
        assertEquals(GiftWrapColor.ROYAL_BLUE, gifts[0].wrapColor)
        assertEquals(GiftRibbonColor.ROSE, gifts[0].ribbonColor)
    }

    @Test
    fun shouldShowTreeInNavRespectsAllThreeModesAndSeason() {
        val tz = TimeZone.getTimeZone("UTC")
        val dec15 = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 15, 10, 0, 0) }.timeInMillis
        val feb10 = Calendar.getInstance(tz).apply { set(2027, Calendar.FEBRUARY, 10, 10, 0, 0) }.timeInMillis

        assertTrue(ChristmasLogic.shouldShowTreeInNav(TreeTabVisibility.AUTO_DECEMBER, dec15, tz))
        assertFalse(ChristmasLogic.shouldShowTreeInNav(TreeTabVisibility.AUTO_DECEMBER, feb10, tz))

        assertTrue(ChristmasLogic.shouldShowTreeInNav(TreeTabVisibility.ALWAYS_SHOW, dec15, tz))
        assertTrue(ChristmasLogic.shouldShowTreeInNav(TreeTabVisibility.ALWAYS_SHOW, feb10, tz))

        assertFalse(ChristmasLogic.shouldShowTreeInNav(TreeTabVisibility.HOME_ONLY, dec15, tz))
        assertFalse(ChristmasLogic.shouldShowTreeInNav(TreeTabVisibility.HOME_ONLY, feb10, tz))
    }

    @Test
    fun splitCurrentAndArchivedGiftsArchivesOnlyOpenedPastYearGifts() {
        val tz = TimeZone.getTimeZone("UTC")
        val dec2025 = Calendar.getInstance(tz).apply { set(2025, Calendar.DECEMBER, 25, 10, 0, 0) }.timeInMillis
        val dec2026 = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 25, 10, 0, 0) }.timeInMillis

        val opened2025 = ChristmasGiftItem(
            id = "old_opened", authorUid = "u1", titleHint = "2025", letterBody = "Feliz 2025",
            wrapColor = GiftWrapColor.CRIMSON, ribbonColor = GiftRibbonColor.GOLD,
            unlockAtMillis = dec2025, openedAtMillis = dec2025 + 1000L, openedByUid = "u2", createdAtMillis = dec2025
        )
        val unopened2025 = ChristmasGiftItem(
            id = "old_unopened", authorUid = "u1", titleHint = "Sin abrir", letterBody = "Ábreme",
            wrapColor = GiftWrapColor.EMERALD, ribbonColor = GiftRibbonColor.GOLD,
            unlockAtMillis = dec2025, openedAtMillis = null, openedByUid = null, createdAtMillis = dec2025
        )
        val opened2026 = ChristmasGiftItem(
            id = "cur_opened", authorUid = "u2", titleHint = "2026", letterBody = "Feliz 2026",
            wrapColor = GiftWrapColor.ROSE_GOLD, ribbonColor = GiftRibbonColor.SILVER,
            unlockAtMillis = dec2026, openedAtMillis = dec2026 + 1000L, openedByUid = "u1", createdAtMillis = dec2026
        )

        val (current, archived) = ChristmasLogic.splitCurrentAndArchivedGifts(
            gifts = listOf(opened2025, unopened2025, opened2026),
            nowMillis = dec2026,
            timeZone = tz
        )

        assertEquals(listOf("old_unopened", "cur_opened"), current.map { it.id })
        assertEquals(listOf("old_opened"), archived.map { it.id })
    }
}
