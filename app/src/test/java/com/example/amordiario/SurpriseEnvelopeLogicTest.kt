package com.example.amordiario

import com.example.amordiario.data.ChristmasLogic
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.SurpriseEnvelopeLogic
import com.example.amordiario.data.SurpriseEnvelopeTheme
import com.example.amordiario.data.SurpriseOccasionType
import com.example.amordiario.data.WeeklyRhythmLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone
import kotlin.random.Random

class SurpriseEnvelopeLogicTest {

    private val utc = TimeZone.getTimeZone("UTC")
    private val fixedNow: Long = Calendar.getInstance(utc).apply {
        clear()
        set(2026, Calendar.MARCH, 15, 14, 30, 0)
    }.timeInMillis

    @Test
    fun packAndParseCategoryRoundTripRespectsLimit() {
        for (theme in SurpriseEnvelopeTheme.entries) {
            for (occasion in SurpriseOccasionType.entries) {
                for (hide in listOf(true, false)) {
                    val packed = SurpriseEnvelopeLogic.packCategory(theme, occasion, hide)
                    assertTrue("Category exceeds 60 chars: $packed", packed.length <= 60)
                    val parsed = SurpriseEnvelopeLogic.parseCategory(packed)
                    assertEquals(theme, parsed.theme)
                    assertEquals(occasion, parsed.occasion)
                    assertEquals(hide, parsed.hideDateHint)
                }
            }
        }
    }

    @Test
    fun pickRandomSpecialDateAlwaysReturnsStrictlyFutureLocalMidnight() {
        val annivMs = Calendar.getInstance(utc).apply {
            clear()
            set(2023, Calendar.OCTOBER, 20, 12, 0, 0)
        }.timeInMillis
        val rng = Random(42)

        for (occasion in SurpriseOccasionType.entries) {
            repeat(20) {
                val pick = SurpriseEnvelopeLogic.pickRandomSpecialDate(
                    occasion = occasion,
                    nowMillis = fixedNow,
                    anniversaryMillis = annivMs,
                    random = rng,
                    timeZone = utc
                )
                assertEquals(occasion, pick.occasion)
                assertTrue(
                    "Expected future date for $occasion but got ${pick.unlockAtMillis}",
                    pick.unlockAtMillis > fixedNow
                )
                val cal = Calendar.getInstance(utc).apply { timeInMillis = pick.unlockAtMillis }
                assertEquals(0, cal.get(Calendar.HOUR_OF_DAY))
                assertEquals(0, cal.get(Calendar.MINUTE))
                assertEquals(0, cal.get(Calendar.SECOND))

                if (occasion == SurpriseOccasionType.WEEKEND_ESCAPE) {
                    val dow = cal.get(Calendar.DAY_OF_WEEK)
                    assertTrue(
                        "Weekend escape should land on Fri/Sat/Sun",
                        dow == Calendar.FRIDAY || dow == Calendar.SATURDAY || dow == Calendar.SUNDAY
                    )
                }
            }
        }
    }

    @Test
    fun unlockAndRemainingDaysBehaveCorrectly() {
        val futureUnlock = fixedNow + 5L * 86_400_000L
        val lockedEnv = CoupleMemoryDoc(
            id = "env_1",
            coupleId = "c1",
            authorUid = "u1",
            memoryType = SurpriseEnvelopeLogic.MEMORY_TYPE,
            title = "Sorpresa",
            body = "Te amo",
            category = SurpriseEnvelopeLogic.packCategory(
                SurpriseEnvelopeTheme.CRIMSON,
                SurpriseOccasionType.STELLAR_DATE,
                hideDateHint = false
            ),
            eventTimestamp = futureUnlock
        )
        assertFalse(SurpriseEnvelopeLogic.isUnlocked(lockedEnv, fixedNow))
        assertFalse(SurpriseEnvelopeLogic.isOpened(lockedEnv))
        assertTrue(SurpriseEnvelopeLogic.remainingDays(lockedEnv, fixedNow, utc) >= 4L)

        // Exact unlock time
        assertTrue(SurpriseEnvelopeLogic.isUnlocked(lockedEnv, futureUnlock))
        assertEquals(0L, SurpriseEnvelopeLogic.remainingDays(lockedEnv, futureUnlock, utc))

        // Opened overrides locked state
        val openedEnv = lockedEnv.copy(openedAtMillis = fixedNow + 1000L)
        assertTrue(SurpriseEnvelopeLogic.isOpened(openedEnv))
        assertTrue(SurpriseEnvelopeLogic.isUnlocked(openedEnv, fixedNow))
        assertEquals(0L, SurpriseEnvelopeLogic.remainingDays(openedEnv, fixedNow, utc))
    }

    @Test
    fun surpriseEnvelopeIsIsolatedFromRegularCapsulesAndChristmasGifts() {
        val envelope = CoupleMemoryDoc(
            id = "env_iso",
            coupleId = "c1",
            authorUid = "u1",
            memoryType = "capsule",
            title = "Sobre secreto",
            body = "Hola futuro",
            category = SurpriseEnvelopeLogic.packCategory(
                SurpriseEnvelopeTheme.LAVENDER,
                SurpriseOccasionType.MYSTERY_DAY,
                hideDateHint = true
            ),
            eventTimestamp = fixedNow + 10L * 86_400_000L
        )
        val regularCapsule = CoupleMemoryDoc(
            id = "cap_reg",
            coupleId = "c1",
            authorUid = "u1",
            memoryType = "capsule",
            title = "Cápsula normal",
            body = "Ánimo",
            category = "capsule|v2|M|triste|Tú",
            eventTimestamp = fixedNow
        )

        assertTrue(SurpriseEnvelopeLogic.isSurpriseEnvelope(envelope))
        assertFalse(ChristmasLogic.isChristmasGiftMemory(envelope))
        assertFalse(SurpriseEnvelopeLogic.isSurpriseEnvelope(regularCapsule))

        val encoded = WeeklyRhythmLogic.encodeCapsulesCache(listOf(envelope, regularCapsule))
        val decoded = WeeklyRhythmLogic.decodeCapsulesCache(encoded)
        assertEquals(1, decoded.size)
        assertEquals("cap_reg", decoded.first().id)

        val merged = WeeklyRhythmLogic.mergeCapsulesWithCache(
            liveMemories = listOf(envelope, regularCapsule),
            cachedCapsules = emptyList()
        )
        assertEquals(2, merged.size)
        assertTrue(merged.any { it.id == "env_iso" })
        assertTrue(merged.any { it.id == "cap_reg" })
    }
}
