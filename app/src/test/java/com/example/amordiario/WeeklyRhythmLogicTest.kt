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

    @Test
    fun weeklyGoalCompactCacheRoundTripAndOfflineFallback() {
        val cached = com.example.amordiario.data.WeeklyGoalSummary(
            weekKey = "2026-W51",
            questionsPoints = 5,
            gamesAndDynamicsPoints = 4,
            myContributions = 5,
            partnerContributions = 4,
            totalProgress = 9,
            weeklyTarget = 14
        )
        val decoded = com.example.amordiario.data.WeeklyGoalSummary.decodeCompact(cached.encodeCompact())
        assertEquals(cached, decoded)

        // When offline, live is 0 -> keep cached same-week goal
        val offlineLive = cached.copy(questionsPoints = 0, gamesAndDynamicsPoints = 0, totalProgress = 0)
        assertEquals(cached, WeeklyRhythmLogic.resolveEffectiveGoal(offlineLive, cached))

        // When live catches up / surpasses cached -> prefer live
        val higherLive = cached.copy(questionsPoints = 7, totalProgress = 11)
        assertEquals(higherLive, WeeklyRhythmLogic.resolveEffectiveGoal(higherLive, cached))

        // Different week -> always reset to live
        val nextWeekLive = offlineLive.copy(weekKey = "2026-W52")
        assertEquals(nextWeekLive, WeeklyRhythmLogic.resolveEffectiveGoal(nextWeekLive, cached))
    }

    @Test
    fun capsulesOfflineCacheRoundTripAndMergeExcludesChristmasGifts() {
        val unlockAt = 1_766_800_000_000L
        val timed = CoupleMemoryDoc(
            id = "cap_t1",
            coupleId = "c1",
            authorUid = "u1",
            memoryType = "capsule",
            title = "Para enero",
            body = "Feliz año nuevo",
            category = WeeklyRhythmLogic.packCapsuleCategory("Año Nuevo", "Yo", isTimed = true),
            emoji = "⏳",
            eventTimestamp = unlockAt
        )
        val xmasGift = CoupleMemoryDoc(
            id = "xmas_g1",
            coupleId = "c1",
            authorUid = "u1",
            memoryType = "capsule",
            category = "xmas_gift|crimson|gold",
            title = "Regalo navidad",
            body = "Sorpresa"
        )
        val encoded = WeeklyRhythmLogic.encodeCapsulesCache(listOf(timed, xmasGift))
        val decoded = WeeklyRhythmLogic.decodeCapsulesCache(encoded)
        assertEquals(1, decoded.size)
        assertEquals("cap_t1", decoded[0].id)
        assertEquals(unlockAt, decoded[0].eventTimestamp)
        assertTrue(WeeklyRhythmLogic.isCapsuleTimeLocked(decoded[0], unlockAt - 60_000L))
        assertFalse(WeeklyRhythmLogic.isCapsuleTimeLocked(decoded[0], unlockAt))

        val merged = WeeklyRhythmLogic.mergeCapsulesWithCache(
            liveMemories = listOf(xmasGift),
            cachedCapsules = decoded
        )
        assertEquals(2, merged.size)
        assertTrue(merged.any { it.id == "cap_t1" })
        assertTrue(merged.any { it.id == "xmas_g1" })
    }

    @Test
    fun shouldSendNightReminderRespectsQuietModeToggleAndPermission() {
        assertTrue(
            WeeklyRhythmLogic.shouldSendNightReminder(
                nightReminderEnabled = true,
                notificationsEnabled = true,
                quietModeEnabled = false,
                hasPermission = true,
                mode = NightReminderMode.ACTIVE_WIND_DOWN
            )
        )
        assertFalse(
            WeeklyRhythmLogic.shouldSendNightReminder(
                nightReminderEnabled = true,
                notificationsEnabled = true,
                quietModeEnabled = true,
                hasPermission = true,
                mode = NightReminderMode.ACTIVE_WIND_DOWN
            )
        )
        assertFalse(
            WeeklyRhythmLogic.shouldSendNightReminder(
                nightReminderEnabled = false,
                notificationsEnabled = true,
                quietModeEnabled = false,
                hasPermission = true,
                mode = NightReminderMode.ACTIVE_WIND_DOWN
            )
        )
        assertFalse(
            WeeklyRhythmLogic.shouldSendNightReminder(
                nightReminderEnabled = true,
                notificationsEnabled = true,
                quietModeEnabled = false,
                hasPermission = false,
                mode = NightReminderMode.ACTIVE_WIND_DOWN
            )
        )
        assertFalse(
            WeeklyRhythmLogic.shouldSendNightReminder(
                nightReminderEnabled = true,
                notificationsEnabled = true,
                quietModeEnabled = false,
                hasPermission = true,
                mode = NightReminderMode.DAYTIME_STANDBY
            )
        )
    }

    @Test
    fun weeklyRecapCountsSharedMoodsFromMembersAndEphemeralNotes() {
        val tz = TimeZone.getTimeZone("UTC")
        val nowMs = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 10, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val ephemeral = CoupleMemoryDoc(
            id = "ep_1",
            authorUid = "u1",
            memoryType = ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL,
            category = ThinkingStatusLogic.CATEGORY_THINKING_NOW,
            title = "Pensando en ti",
            createdAt = Timestamp(nowMs / 1000L, 0)
        )
        val recap = WeeklyRhythmLogic.computeWeeklyRhythmRecap(
            myUid = "u1",
            partnerUid = "u2",
            myName = "Tú",
            partnerName = "Amor",
            blindAnswers = emptyList(),
            memories = listOf(ephemeral),
            messages = emptyList(),
            sleepLogs = emptyList(),
            sharedStreakDays = 3L,
            memberMoodUpdatedAtMillis = listOf(nowMs, nowMs - 86_400_000L, nowMs - 14L * 86_400_000L),
            nowMillis = nowMs,
            timeZone = tz
        )
        assertEquals(3, recap.moodsSharedCount)
    }

    @Test
    fun habitualBedtimeAdaptsFromSleepAndActivityWithoutFixed2100() {
        val tz = TimeZone.getTimeZone("UTC")
        // Thursday evening 2026-12-10 18:00 UTC
        val thursdayMs = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 10, 18, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        // Friday evening 2026-12-11 18:00 UTC
        val fridayMs = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 11, 18, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Local fallback adapts to weekday (22:30) vs weekend (23:00), never fixed 21:00
        val thuFallback = WeeklyRhythmLogic.computeHabitualBedtime(
            nowMillis = thursdayMs,
            sleepLogs = emptyList(),
            recentActivityMillis = emptyList(),
            windowCustomized = false,
            timeZone = tz
        )
        assertEquals(com.example.amordiario.data.BedtimeSource.LOCAL_FALLBACK, thuFallback.source)
        assertEquals(22 * 60 + 30, thuFallback.bedtimeMinutes)
        assertTrue(thuFallback.bedtimeMinutes != 21 * 60)

        val friFallback = WeeklyRhythmLogic.computeHabitualBedtime(
            nowMillis = fridayMs,
            sleepLogs = emptyList(),
            recentActivityMillis = emptyList(),
            windowCustomized = false,
            timeZone = tz
        )
        assertEquals(23 * 60, friFallback.bedtimeMinutes)

        // Activity history overrides local fallback (23:15 & 23:45 -> ~23:45 + 15m buffer = 00:00? Wait weighted avg)
        val act1 = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 8, 23, 15, 0) }.timeInMillis
        val act2 = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 9, 23, 45, 0) }.timeInMillis
        val fromActivity = WeeklyRhythmLogic.computeHabitualBedtime(
            nowMillis = thursdayMs,
            sleepLogs = emptyList(),
            recentActivityMillis = listOf(act1, act2),
            windowCustomized = false,
            timeZone = tz
        )
        assertEquals(com.example.amordiario.data.BedtimeSource.ACTIVITY_HISTORY, fromActivity.source)
        assertEquals(2, fromActivity.sampleCount)
        assertTrue(fromActivity.bedtimeMinutes >= 23 * 60 + 30 || fromActivity.bedtimeMinutes <= 30)

        // Sleep history takes highest priority including midnight-crossing bedtimes (23:30 and 00:30 -> ~00:10)
        val sleeps = listOf(
            SleepRecordDoc(id = "s1", userId = "self", dayKey = "2026-12-09", bedTimeMinutes = 23 * 60 + 30, loggedAtMillis = thursdayMs - 86_400_000L),
            SleepRecordDoc(id = "s2", userId = "self", dayKey = "2026-12-10", bedTimeMinutes = 30, loggedAtMillis = thursdayMs - 3_600_000L)
        )
        val fromSleep = WeeklyRhythmLogic.computeHabitualBedtime(
            nowMillis = thursdayMs,
            sleepLogs = sleeps,
            recentActivityMillis = listOf(act1, act2),
            currentUserId = "self",
            timeZone = tz
        )
        assertEquals(com.example.amordiario.data.BedtimeSource.SLEEP_HISTORY, fromSleep.source)
        assertEquals(10, fromSleep.bedtimeMinutes) // weighted (330*1 + 390*2)/3 = 370 -> 00:10
    }

    @Test
    fun windDownValidatesWindowStalenessAndReschedulesWithCycleTagDedup() {
        val tz = TimeZone.getTimeZone("UTC")
        // Midnight-crossing check: 00:15 on Dec 12 still belongs to cycle 2026-12-11
        val afterMidnightMs = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 12, 0, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        assertEquals("2026-12-11", WeeklyRhythmLogic.computeNightCycleDayKey(afterMidnightMs, tz))
        assertEquals("amor_wind_down_2026-12-11", WeeklyRhythmLogic.windDownNotificationTag("2026-12-11"))

        val bedtime = com.example.amordiario.data.HabitualBedtimeResult(
            bedtimeMinutes = 23 * 60, // 23:00
            source = com.example.amordiario.data.BedtimeSource.SLEEP_HISTORY,
            sampleCount = 4
        )
        // At 21:00 UTC on Dec 11 -> scheduled for 22:00 (lead 60m)
        val ninePmMs = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 11, 21, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val plan = WeeklyRhythmLogic.planNextWindDownCheck(
            nowMillis = ninePmMs,
            bedtimeResult = bedtime,
            lastSentCycleKey = "",
            loggedTonight = false,
            timeZone = tz
        )
        assertEquals("2026-12-11", plan.cycleDayKey)
        assertEquals("amor_wind_down_2026-12-11", plan.notificationTag)
        assertEquals(60 * 60_000L, plan.delayMillis)
        assertFalse(plan.shouldTriggerNow)

        // Fresh inside window -> SEND
        assertEquals(
            com.example.amordiario.data.WindDownDeliveryDecision.SEND,
            WeeklyRhythmLogic.validateWindDownDelivery(
                nowMillis = plan.triggerAtMillis + 5 * 60_000L,
                scheduledForMillis = plan.triggerAtMillis,
                windowStartMillis = plan.windowStartMillis,
                windowEndMillis = plan.windowEndMillis,
                nightReminderEnabled = true,
                notificationsEnabled = true,
                quietModeEnabled = false,
                hasPermission = true,
                loggedTonight = false,
                lastSentCycleKey = "",
                currentCycleKey = plan.cycleDayKey
            )
        )

        // Delayed > 45m by Doze/offline -> SKIP_STALE_DELAYED
        assertEquals(
            com.example.amordiario.data.WindDownDeliveryDecision.SKIP_STALE_DELAYED,
            WeeklyRhythmLogic.validateWindDownDelivery(
                nowMillis = plan.triggerAtMillis + 50 * 60_000L,
                scheduledForMillis = plan.triggerAtMillis,
                windowStartMillis = plan.windowStartMillis,
                windowEndMillis = plan.windowEndMillis,
                nightReminderEnabled = true,
                notificationsEnabled = true,
                quietModeEnabled = false,
                hasPermission = true,
                loggedTonight = false,
                lastSentCycleKey = "",
                currentCycleKey = plan.cycleDayKey
            )
        )

        // Too early (> 15m before scheduled) -> SKIP_TOO_EARLY
        assertEquals(
            com.example.amordiario.data.WindDownDeliveryDecision.SKIP_TOO_EARLY,
            WeeklyRhythmLogic.validateWindDownDelivery(
                nowMillis = plan.triggerAtMillis - 20 * 60_000L,
                scheduledForMillis = plan.triggerAtMillis,
                windowStartMillis = plan.windowStartMillis,
                windowEndMillis = plan.windowEndMillis,
                nightReminderEnabled = true,
                notificationsEnabled = true,
                quietModeEnabled = false,
                hasPermission = true,
                loggedTonight = false,
                lastSentCycleKey = "",
                currentCycleKey = plan.cycleDayKey
            )
        )

        // Already sent same cycle -> SKIP_ALREADY_SENT
        assertEquals(
            com.example.amordiario.data.WindDownDeliveryDecision.SKIP_ALREADY_SENT,
            WeeklyRhythmLogic.validateWindDownDelivery(
                nowMillis = plan.triggerAtMillis + 5 * 60_000L,
                scheduledForMillis = plan.triggerAtMillis,
                windowStartMillis = plan.windowStartMillis,
                windowEndMillis = plan.windowEndMillis,
                nightReminderEnabled = true,
                notificationsEnabled = true,
                quietModeEnabled = false,
                hasPermission = true,
                loggedTonight = false,
                lastSentCycleKey = "2026-12-11",
                currentCycleKey = "2026-12-11"
            )
        )

        // Once sent, next plan automatically advances to 2026-12-12
        val nextPlan = WeeklyRhythmLogic.planNextWindDownCheck(
            nowMillis = plan.triggerAtMillis + 5 * 60_000L,
            bedtimeResult = bedtime,
            lastSentCycleKey = "2026-12-11",
            loggedTonight = false,
            timeZone = tz
        )
        assertEquals("2026-12-12", nextPlan.cycleDayKey)
        assertEquals("amor_wind_down_2026-12-12", nextPlan.notificationTag)
        assertFalse(nextPlan.shouldTriggerNow)
        assertTrue(nextPlan.delayMillis > 20 * 3_600_000L)
    }
}
