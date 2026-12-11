package com.example.amordiario

import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.SharedStreakLogic
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class SharedStreakLogicTest {

    private fun dayMillisOffset(baseMillis: Long, offsetDays: Int): Long {
        return Calendar.getInstance().apply {
            timeInMillis = baseMillis
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }.timeInMillis
    }

    @Test
    fun countsConsecutiveSharedDaysAcrossDailyQuestionsAndChat() {
        val now = 1_765_000_000_000L
        val d0 = CoupleContentRepository.currentDayKey(now)
        val d1 = CoupleContentRepository.currentDayKey(dayMillisOffset(now, -1))
        val d2 = CoupleContentRepository.currentDayKey(dayMillisOffset(now, -2))

        val answers = listOf(
            BlindQuestionAnswerDoc(authorUid = "u1", dayKey = d0),
            BlindQuestionAnswerDoc(authorUid = "u2", dayKey = d0),
            BlindQuestionAnswerDoc(authorUid = "u1", dayKey = d1),
            BlindQuestionAnswerDoc(authorUid = "u2", dayKey = d1),
            BlindQuestionAnswerDoc(authorUid = "u1", dayKey = d2),
            BlindQuestionAnswerDoc(authorUid = "u2", dayKey = d2)
        )

        val summary = SharedStreakLogic.computeSharedStreak(
            myUid = "u1",
            partnerUid = "u2",
            blindAnswers = answers,
            messages = emptyList(),
            memories = emptyList(),
            sleeps = emptyList(),
            nowMillis = now
        )

        assertEquals(3L, summary.sharedDaysStreak)
        assertEquals(3L, summary.mutualQuestionStreak)
        assertTrue(summary.activeTodayByBoth)
    }

    @Test
    fun preservesYesterdayStreakMidDayBeforePartnerRepliesToday() {
        val now = 1_765_000_000_000L
        val d0 = CoupleContentRepository.currentDayKey(now)
        val d1Ms = dayMillisOffset(now, -1)
        val d2Ms = dayMillisOffset(now, -2)

        val messages = listOf(
            CoupleChatMessageDoc(senderUid = "u1", createdAt = Timestamp(now / 1000, 0)),
            CoupleChatMessageDoc(senderUid = "u1", createdAt = Timestamp(d1Ms / 1000, 0)),
            CoupleChatMessageDoc(senderUid = "u2", createdAt = Timestamp(d1Ms / 1000, 0)),
            CoupleChatMessageDoc(senderUid = "u1", createdAt = Timestamp(d2Ms / 1000, 0)),
            CoupleChatMessageDoc(senderUid = "u2", createdAt = Timestamp(d2Ms / 1000, 0))
        )

        val summary = SharedStreakLogic.computeSharedStreak(
            myUid = "u1",
            partnerUid = "u2",
            blindAnswers = emptyList(),
            messages = messages,
            memories = emptyList(),
            sleeps = emptyList(),
            nowMillis = now
        )

        assertEquals(2L, summary.sharedDaysStreak)
        assertFalse(summary.activeTodayByBoth)
    }

    @Test
    fun handlesSoloOrDisconnectedStateSafely() {
        val summary = SharedStreakLogic.computeSharedStreak(
            myUid = "u1",
            partnerUid = "",
            blindAnswers = emptyList(),
            messages = emptyList(),
            memories = emptyList(),
            sleeps = emptyList()
        )
        assertEquals(0L, summary.sharedDaysStreak)
        assertFalse(summary.activeTodayByBoth)
    }
}
