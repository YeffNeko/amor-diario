package com.example.amordiario

import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.ThinkingStatusLogic
import com.example.amordiario.data.ThinkingStatusState
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThinkingAndWildcardLogicTest {

    @Test
    fun thinkingStatusExpiresAutomaticallyAfterDeadline() {
        val now = 1_765_000_000_000L
        val expiresAt = ThinkingStatusLogic.computeExpiresAtMillis(4L, now)
        assertEquals(now + 4L * 3_600_000L, expiresAt)

        val partnerMem = CoupleMemoryDoc(
            id = ThinkingStatusLogic.thinkingDocId("u2"),
            authorUid = "u2",
            memoryType = ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL,
            category = ThinkingStatusLogic.CATEGORY_THINKING_NOW,
            title = "Pensando en ti",
            emoji = "💭",
            eventTimestamp = expiresAt,
            updatedAt = Timestamp(now / 1000L, 0)
        )

        val activeBeforeExpiry = ThinkingStatusLogic.resolveActiveThinkingStatus(
            memories = listOf(partnerMem),
            excludeAuthorUid = "u1",
            nowMillis = now + 10_000L
        )
        assertNotNull(activeBeforeExpiry)
        assertEquals("u2", activeBeforeExpiry?.authorUid)
        assertEquals("Pensando en ti", activeBeforeExpiry?.message)

        val expiredAtDeadline = ThinkingStatusLogic.resolveActiveThinkingStatus(
            memories = listOf(partnerMem),
            excludeAuthorUid = "u1",
            nowMillis = expiresAt
        )
        assertNull(expiredAtDeadline)
    }

    @Test
    fun remainingHoursAndMinutesRoundsUpCleanly() {
        val state = ThinkingStatusState(
            authorUid = "u1",
            emoji = "💭",
            message = "Contando las horas",
            expiresAtMillis = 10_000_000L + 95L * 60_000L
        )
        val (hours, mins) = state.remainingHoursAndMinutes(10_000_000L)
        assertEquals(1L, hours)
        assertEquals(35L, mins)
        assertTrue(state.isActive(10_000_000L))
        assertFalse(state.isActive(10_000_000L + 95L * 60_000L))
    }

    @Test
    fun dailyWildcardQuestionCyclesDeterministicallyAndDiffersFromDailyQuestion() {
        val dayKey = "2026-12-11"
        val daily = CoupleContentRepository.getDailyBlindQuestion(dayKey)
        val wildcard0 = CoupleContentRepository.getDailyWildcardQuestion(dayKey, 0)
        val wildcard1 = CoupleContentRepository.getDailyWildcardQuestion(dayKey, 1)
        val wildcardWrapped = CoupleContentRepository.getDailyWildcardQuestion(
            dayKey,
            CoupleContentRepository.wildcardQuestionsPool.size
        )

        assertTrue(ThinkingStatusLogic.isWildcardQuestionId(wildcard0.id))
        assertFalse(ThinkingStatusLogic.isWildcardQuestionId(daily.id))
        assertNotEquals(wildcard0.id, wildcard1.id)
        assertEquals(wildcard0.id, wildcardWrapped.id)
    }

    @Test
    fun resolveBlindReactionsMatchesExactDayAndQuestionId() {
        val dayKey = "2026-12-11"
        val targetQuestionId = "wq3"
        val targetCat = ThinkingStatusLogic.blindReactionCategory(dayKey, targetQuestionId)
        val otherCat = ThinkingStatusLogic.blindReactionCategory(dayKey, "bq1")

        val memories = listOf(
            CoupleMemoryDoc(
                id = ThinkingStatusLogic.blindReactionDocId(dayKey, targetQuestionId, "u2"),
                authorUid = "u2",
                memoryType = ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL,
                category = targetCat,
                title = "Me encantó",
                emoji = "💖",
                eventTimestamp = 5_000L
            ),
            CoupleMemoryDoc(
                id = ThinkingStatusLogic.blindReactionDocId(dayKey, "bq1", "u1"),
                authorUid = "u1",
                memoryType = ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL,
                category = otherCat,
                title = "Te abrazo",
                emoji = "🫂",
                eventTimestamp = 6_000L
            )
        )

        val resolved = ThinkingStatusLogic.resolveBlindReactions(memories, dayKey, targetQuestionId)
        assertEquals(1, resolved.size)
        assertEquals("u2", resolved.first().authorUid)
        assertEquals("💖", resolved.first().emoji)
        assertEquals("Me encantó", resolved.first().label)
    }
}
