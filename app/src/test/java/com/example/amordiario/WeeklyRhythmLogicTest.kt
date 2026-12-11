package com.example.amordiario

import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.NightReminderMode
import com.example.amordiario.data.SleepRecordDoc
import com.example.amordiario.data.ThinkingStatusLogic
import com.example.amordiario.data.WeeklyRhythmLogic
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class WeeklyRhythmLogicTest {

    @Test
    fun timedCapsuleLocksUntilFutureUnlockTimestampAndUnlocksCleanly() {
        val now = 1_765_000_000_000L
        val unlockAt = now + 3_600_000L // +1h
        val packedCat = WeeklyRhythmLogic.packCapsuleCategory("Aniversario", "Tú", isTimed = true)

        val timedCapsule = CoupleMemoryDoc(
            id = "cap_1",
            authorUid = "u1",
            memoryType = "capsule",
            category = packedCat,
            title = "Para nuestro aniversario",
            body = "Te amo mucho",
            emoji = "⏳",
            eventTimestamp = unlockAt,
            openedAtMillis = null
        )

        assertTrue(WeeklyRhythmLogic.isTimedCapsule(timedCapsule))
        assertEquals("Aniversario", WeeklyRhythmLogic.extractCapsuleCategoryLabel(timedCapsule))
        assertEquals(unlockAt, WeeklyRhythmLogic.capsuleUnlockMillis(timedCapsule))
        assertTrue(WeeklyRhythmLogic.isCapsuleTimeLocked(timedCapsule, now))
        assertTrue(WeeklyRhythmLogic.capsuleRemainingMillis(timedCapsule, now) > 0L)
        assertFalse(WeeklyRhythmLogic.isCapsuleTimeLocked(timedCapsule, unlockAt))
        assertEquals(0L, WeeklyRhythmLogic.capsuleRemainingMillis(timedCapsule, unlockAt))

        val opened = timedCapsule.copy(openedAtMillis = unlockAt + 1000L)
        assertFalse(WeeklyRhythmLogic.isCapsuleTimeLocked(opened, now))

        val moodCapsule = CoupleMemoryDoc(
            id = "cap_2",
            authorUid = "u1",
            memoryType = "capsule",
            category = WeeklyRhythmLogic.packCapsuleCategory("Ánimo", "Tú", isTimed = false),
            title = "Día pesado",
            body = "Respira hondo",
            emoji = "💊",
            eventTimestamp = now
        )
        assertFalse(WeeklyRhythmLogic.isTimedCapsule(moodCapsule))
        assertNull(WeeklyRhythmLogic.capsuleUnlockMillis(moodCapsule))
        assertFalse(WeeklyRhythmLogic.isCapsuleTimeLocked(moodCapsule, now))
    }

    @Test
    fun weeklyRhythmRecapCombinesQuestionsGamesMemoriesAndIgnoresPreviousWeek() {
        val tz = TimeZone.getTimeZone("UTC")
        val wednesdayCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 9, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nowMs = wednesdayCal.timeInMillis
        val tueMs = nowMs - 86_400_000L
        val lastWeekMs = nowMs - 7L * 86_400_000L

        val answers = listOf(
            BlindQuestionAnswerDoc(
                id = "a1",
                authorUid = "u1",
                questionId = "bq1",
                questionText = "Pregunta 1",
                answerText = "Contigo siempre",
                dayKey = CoupleContentRepository.currentDayKey(nowMs),
                createdAt = Timestamp(nowMs / 1000L, 0)
            ),
            BlindQuestionAnswerDoc(
                id = "a2",
                authorUid = "u2",
                questionId = "wq2",
                questionText = "Comodín 2",
                answerText = "Sorpresa",
                dayKey = CoupleContentRepository.currentDayKey(tueMs),
                createdAt = Timestamp(tueMs / 1000L, 0)
            ),
            BlindQuestionAnswerDoc(
                id = "a_old",
                authorUid = "u1",
                questionId = "bq0",
                questionText = "Vieja",
                answerText = "Semana pasada",
                dayKey = CoupleContentRepository.currentDayKey(lastWeekMs),
                createdAt = Timestamp(lastWeekMs / 1000L, 0)
            )
        )

        val memories = listOf(
            CoupleMemoryDoc(
                id = "m_karaoke",
                authorUid = "u1",
                memoryType = "karaoke",
                title = "Duetos de noche",
                body = "Cantamos juntos",
                emoji = "🎤",
                createdAt = Timestamp(nowMs / 1000L, 0)
            ),
            CoupleMemoryDoc(
                id = "m_note",
                authorUid = "u2",
                memoryType = "note",
                title = "Nota bonita",
                body = "Te quiero",
                emoji = "💌",
                createdAt = Timestamp(tueMs / 1000L, 0)
            ),
            CoupleMemoryDoc(
                id = "m_ephemeral",
                authorUid = "u1",
                memoryType = ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL,
                category = ThinkingStatusLogic.CATEGORY_THINKING_NOW,
                title = "Pensando en ti",
                createdAt = Timestamp(nowMs / 1000L, 0)
            ),
            CoupleMemoryDoc(
                id = "m_cap_locked",
                authorUid = "u1",
                memoryType = "capsule",
                category = WeeklyRhythmLogic.packCapsuleCategory("Futuro", "Yo", isTimed = true),
                title = "Cápsula futura",
                body = "Hola futuro",
                eventTimestamp = nowMs + 86_400_000L,
                createdAt = Timestamp(nowMs / 1000L, 0)
            )
        )

        val sleepLogs = listOf(
            SleepRecordDoc(
                id = "s1",
                userId = "u1",
                dayKey = CoupleContentRepository.currentDayKey(nowMs),
                durationMinutes = 460,
                loggedAtMillis = nowMs
            )
        )

        val messages = listOf(
            CoupleChatMessageDoc(
                id = "c1",
                senderUid = "u1",
                messageText = "Hola",
                createdAt = Timestamp(nowMs / 1000L, 0)
            )
        )

        val recap = WeeklyRhythmLogic.computeWeeklyRhythmRecap(
            myUid = "u1",
            partnerUid = "u2",
            myName = "Jefferson",
            partnerName = "Amor",
            blindAnswers = answers,
            memories = memories,
            messages = messages,
            sleepLogs = sleepLogs,
            sharedStreakDays = 5L,
            local3dMyScore = 10,
            local3dPartnerScore = 5,
            nowMillis = nowMs,
            timeZone = tz
        )

        assertEquals(2, recap.questionsAnsweredCount)
        assertEquals(1, recap.wildcardAnsweredCount)
        // 1 karaoke dynamic + 1 for 3D combined (>0)
        assertEquals(2, recap.gamesAndDynamicsCount)
        // 15 combined -> 15 / 5 = 3 goal points + 1 karaoke = 4 gamesAndDynamicsPoints
        assertEquals(4, recap.weeklyGoal.gamesAndDynamicsPoints)
        // total = 2 questions + 4 games/dynamics = 6
        assertEquals(6, recap.weeklyGoal.totalProgress)
        assertEquals(15, recap.game3dScoreCombined)
        assertEquals(2, recap.memoriesAndLettersCount) // note + capsule
        assertEquals(1, recap.sleepNightsCount)
        assertEquals(1, recap.pendingTimedCapsulesCount)
        assertEquals(0, recap.unlockedCapsulesCount)
        assertEquals(5L, recap.sharedStreakDays)
        assertTrue(recap.activeDaysCount >= 2)
        assertTrue(recap.highlights.isNotEmpty())
    }

    @Test
    fun nightWindDownEvaluatesWindowFallbackAndSuppressionProperly() {
        val tz = TimeZone.getTimeZone("UTC")
        val eveningCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 11, 22, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val eveningMs = eveningCal.timeInMillis

        val morningCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 11, 11, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val morningMs = morningCal.timeInMillis

        // Bedtime at 23:00 (1380 min) -> wind-down starts at 21:30
        val activeState = WeeklyRhythmLogic.evaluateNightWindDown(
            nowMillis = eveningMs,
            windowStartMinutes = 23 * 60,
            nightReminderEnabled = true,
            sleepLogs = emptyList(),
            currentUserId = "u1",
            healthConnectGranted = false,
            timeZone = tz
        )
        assertEquals(NightReminderMode.ACTIVE_WIND_DOWN, activeState.mode)
        assertEquals(45, activeState.minutesUntilBedtime)
        assertFalse(activeState.hasSleepDataPermission)
        assertFalse(activeState.hasRecentSleepLog)

        // Suppressed if sleep already logged recently
        val recentSleep = SleepRecordDoc(
            id = "s_recent",
            userId = "u1",
            durationMinutes = 420,
            loggedAtMillis = eveningMs - 60L * 60_000L
        )
        val loggedState = WeeklyRhythmLogic.evaluateNightWindDown(
            nowMillis = eveningMs,
            windowStartMinutes = 23 * 60,
            nightReminderEnabled = true,
            sleepLogs = listOf(recentSleep),
            currentUserId = "u1",
            healthConnectGranted = true,
            timeZone = tz
        )
        assertEquals(NightReminderMode.DAYTIME_STANDBY, loggedState.mode)
        assertTrue(loggedState.hasSleepDataPermission)
        assertEquals(420, loggedState.latestSleepDurationMinutes)

        // Standby during daytime
        val daytimeState = WeeklyRhythmLogic.evaluateNightWindDown(
            nowMillis = morningMs,
            windowStartMinutes = 23 * 60,
            nightReminderEnabled = true,
            sleepLogs = emptyList(),
            currentUserId = "u1",
            healthConnectGranted = false,
            timeZone = tz
        )
        assertEquals(NightReminderMode.DAYTIME_STANDBY, daytimeState.mode)

        // Disabled when preference is false
        val disabledState = WeeklyRhythmLogic.evaluateNightWindDown(
            nowMillis = eveningMs,
            windowStartMinutes = 23 * 60,
            nightReminderEnabled = false,
            sleepLogs = emptyList(),
            currentUserId = "u1",
            healthConnectGranted = false,
            timeZone = tz
        )
        assertEquals(NightReminderMode.DISABLED, disabledState.mode)
    }
}
