package com.example.amordiario.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.min

data class WeeklyGoalSummary(
    val weekKey: String,
    val questionsPoints: Int,
    val gamesAndDynamicsPoints: Int,
    val myContributions: Int,
    val partnerContributions: Int,
    val totalProgress: Int,
    val weeklyTarget: Int = WeeklyRhythmLogic.DEFAULT_WEEKLY_TARGET
) {
    val progressFraction: Float
        get() = (totalProgress.toFloat() / weeklyTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val isCompleted: Boolean
        get() = totalProgress >= weeklyTarget

    fun encodeCompact(): String = listOf(
        weekKey,
        questionsPoints.toString(),
        gamesAndDynamicsPoints.toString(),
        myContributions.toString(),
        partnerContributions.toString(),
        totalProgress.toString(),
        weeklyTarget.toString()
    ).joinToString("|")

    companion object {
        fun decodeCompact(raw: String?): WeeklyGoalSummary? {
            val parts = raw?.trim()?.split("|") ?: return null
            if (parts.size < 7) return null
            val week = parts[0].trim().takeIf { it.isNotBlank() } ?: return null
            return WeeklyGoalSummary(
                weekKey = week,
                questionsPoints = parts[1].toIntOrNull()?.coerceAtLeast(0) ?: 0,
                gamesAndDynamicsPoints = parts[2].toIntOrNull()?.coerceAtLeast(0) ?: 0,
                myContributions = parts[3].toIntOrNull()?.coerceAtLeast(0) ?: 0,
                partnerContributions = parts[4].toIntOrNull()?.coerceAtLeast(0) ?: 0,
                totalProgress = parts[5].toIntOrNull()?.coerceAtLeast(0) ?: 0,
                weeklyTarget = (parts[6].toIntOrNull() ?: WeeklyRhythmLogic.DEFAULT_WEEKLY_TARGET).coerceAtLeast(1)
            )
        }
    }
}

data class WeeklyMomentHighlight(
    val id: String,
    val emoji: String,
    val title: String,
    val timestampMillis: Long
)

data class WeeklyMomentsRecap(
    val weekKey: String,
    val activeDaysCount: Int,
    val sharedStreakDays: Long,
    val questionsAnsweredCount: Int,
    val wildcardAnsweredCount: Int,
    val gamesAndDynamicsCount: Int,
    val game3dScoreCombined: Int,
    val memoriesAndLettersCount: Int,
    val sleepNightsCount: Int,
    val unlockedCapsulesCount: Int,
    val pendingTimedCapsulesCount: Int,
    val moodsSharedCount: Int = 0,
    val weeklyGoal: WeeklyGoalSummary,
    val highlights: List<WeeklyMomentHighlight>
)

enum class NightReminderMode {
    ACTIVE_WIND_DOWN,
    DAYTIME_STANDBY,
    DISABLED
}

enum class BedtimeSource {
    SLEEP_HISTORY,
    ACTIVITY_HISTORY,
    USER_WINDOW,
    LOCAL_FALLBACK
}

data class HabitualBedtimeResult(
    val bedtimeMinutes: Int,
    val source: BedtimeSource,
    val sampleCount: Int
)

data class WindDownSchedulePlan(
    val cycleDayKey: String,
    val notificationTag: String,
    val bedtimeMinutes: Int,
    val bedtimeLabel: String,
    val triggerAtMillis: Long,
    val windowStartMillis: Long,
    val windowEndMillis: Long,
    val delayMillis: Long,
    val source: BedtimeSource,
    val shouldTriggerNow: Boolean
)

enum class WindDownDeliveryDecision {
    SEND,
    SKIP_DISABLED,
    SKIP_LOGGED_TONIGHT,
    SKIP_ALREADY_SENT,
    SKIP_OUTSIDE_WINDOW,
    SKIP_STALE_DELAYED,
    SKIP_TOO_EARLY
}

data class NightWindDownState(
    val mode: NightReminderMode,
    val bedtimeLabel: String,
    val minutesUntilBedtime: Int,
    val hasSleepDataPermission: Boolean,
    val hasRecentSleepLog: Boolean,
    val latestSleepDurationMinutes: Int?,
    val bedtimeSource: BedtimeSource = BedtimeSource.LOCAL_FALLBACK
)

object WeeklyRhythmLogic {
    const val DEFAULT_WEEKLY_TARGET = 14
    const val CAPSULE_TIMELOCK_PREFIX = "timelock|"
    const val WIND_DOWN_TAG_PREFIX = "amor_wind_down_"
    const val WIND_DOWN_LEAD_MINUTES = 60
    const val WIND_DOWN_EARLY_WINDOW_MINUTES = 90
    const val WIND_DOWN_LATE_WINDOW_MINUTES = 30
    const val MAX_WIND_DOWN_STALENESS_MS = 45 * 60_000L
    const val MAX_WIND_DOWN_EARLY_TOLERANCE_MS = 15 * 60_000L
    private const val NIGHT_PIVOT_MINUTES = 18 * 60 // 18:00 anchor for circular bedtime math
    private const val LATE_NIGHT_CUTOFF_MINUTES = 270 // 04:30 AM local
    private const val ACTIVITY_LOOKBACK_DAYS = 14
    private const val ACTIVITY_EVENING_BUFFER_MINUTES = 15
    private const val RECENT_SLEEP_LOGGED_CUTOFF_MS = 8L * 3_600_000L

    private val dynamicAndMemoryTypes = setOf(
        "quiz",
        "fitness",
        "karaoke",
        "home_date",
        "plan",
        "note",
        "whisper",
        "capsule",
        "noteit",
        "story",
        "milestone"
    )

    private val gameDynamicTypes = setOf("quiz", "fitness", "karaoke", "home_date", "plan")

    fun packCapsuleCategory(moodHint: String, authorName: String, isTimed: Boolean): String {
        val cleanHint = moodHint.trim()
        return if (isTimed) {
            val suffix = cleanHint.ifBlank { authorName.trim().ifBlank { "Tú" } }
            "$CAPSULE_TIMELOCK_PREFIX$suffix".take(60)
        } else {
            cleanHint.ifBlank { "De ${authorName.trim().ifBlank { "Tú" }}" }.take(60)
        }
    }

    fun isTimedCapsule(memory: CoupleMemoryDoc): Boolean {
        return memory.memoryType == "capsule" &&
            memory.category?.startsWith(CAPSULE_TIMELOCK_PREFIX) == true &&
            (memory.eventTimestamp ?: 0L) > 0L
    }

    fun extractCapsuleCategoryLabel(memory: CoupleMemoryDoc): String {
        val raw = memory.category?.trim().orEmpty()
        return if (raw.startsWith(CAPSULE_TIMELOCK_PREFIX)) {
            raw.removePrefix(CAPSULE_TIMELOCK_PREFIX).trim().ifBlank { "Cápsula del tiempo" }
        } else {
            raw.ifBlank { "Cápsula" }
        }
    }

    fun capsuleUnlockMillis(memory: CoupleMemoryDoc): Long? {
        if (!isTimedCapsule(memory)) return null
        return memory.eventTimestamp?.takeIf { it > 0L }
    }

    fun isCapsuleTimeLocked(
        memory: CoupleMemoryDoc,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (memory.openedAtMillis != null) return false
        val unlockAt = capsuleUnlockMillis(memory) ?: return false
        return nowMillis < unlockAt
    }

    fun capsuleRemainingMillis(
        memory: CoupleMemoryDoc,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val unlockAt = capsuleUnlockMillis(memory) ?: return 0L
        return (unlockAt - nowMillis).coerceAtLeast(0L)
    }

    fun currentWeekRangeMillis(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Pair<Long, Long> {
        val cal = Calendar.getInstance(timeZone).apply {
            firstDayOfWeek = Calendar.MONDAY
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val daysSinceMonday = when (dow) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
        cal.add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
        val startMs = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, 7)
        val endMs = cal.timeInMillis
        return startMs to endMs
    }

    fun dayKeyInRange(
        dayKey: String,
        startMs: Long,
        endMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        val parts = dayKey.trim().split("-")
        if (parts.size != 3) return false
        val year = parts[0].toIntOrNull() ?: return false
        val month = parts[1].toIntOrNull() ?: return false
        val day = parts[2].toIntOrNull() ?: return false
        if (month !in 1..12 || day !in 1..31) return false
        val cal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val ts = cal.timeInMillis
        return ts in startMs until endMs
    }

    fun computeWeeklyRhythmRecap(
        myUid: String,
        partnerUid: String,
        myName: String,
        partnerName: String,
        blindAnswers: List<BlindQuestionAnswerDoc>,
        memories: List<CoupleMemoryDoc>,
        messages: List<CoupleChatMessageDoc>,
        sleepLogs: List<SleepRecordDoc>,
        sharedStreakDays: Long,
        local3dMyScore: Int = 0,
        local3dPartnerScore: Int = 0,
        cachedGoalFallback: WeeklyGoalSummary? = null,
        memberMoodUpdatedAtMillis: List<Long> = emptyList(),
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): WeeklyMomentsRecap {
        val weekKey = WeeklyGameLogic.currentWeekKey(nowMillis, timeZone)
        val (weekStartMs, weekEndMs) = currentWeekRangeMillis(nowMillis, timeZone)

        val activeDayKeys = mutableSetOf<String>()
        var myContrib = 0
        var partnerContrib = 0

        val weekAnswers = blindAnswers.filter { ans ->
            val ts = ans.createdAt?.toDate()?.time
            when {
                ans.dayKey.length == 10 -> dayKeyInRange(ans.dayKey, weekStartMs, weekEndMs, timeZone)
                ts != null -> ts in weekStartMs until weekEndMs
                else -> false
            }
        }
        weekAnswers.forEach { ans ->
            val key = ans.dayKey.takeIf { it.length == 10 }
                ?: ans.createdAt?.toDate()?.time?.let { CoupleContentRepository.currentDayKey(it) }
            if (key != null) activeDayKeys.add(key)
            if (myUid.isNotBlank() && ans.authorUid == myUid) myContrib++ else if (ans.authorUid.isNotBlank()) partnerContrib++
        }
        val wildcardCount = weekAnswers.count { ThinkingStatusLogic.isWildcardQuestionId(it.questionId) }

        val scoreboard = WeeklyGameLogic.extractScoreboard(
            memories = memories,
            weekKey = weekKey,
            myUid = myUid,
            partnerUid = partnerUid,
            myName = myName,
            partnerName = partnerName,
            localMyScoreOverride = local3dMyScore,
            localPartnerScoreOverride = local3dPartnerScore
        )
        val game3dCombined = scoreboard.myScore + scoreboard.partnerScore
        val game3dGoalPoints = min(6, game3dCombined / 5)
        if (scoreboard.myScore > 0) myContrib += min(3, scoreboard.myScore / 5)
        if (scoreboard.partnerScore > 0) partnerContrib += min(3, scoreboard.partnerScore / 5)

        val weekMemories = memories.filter { mem ->
            if (mem.memoryType == ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL) return@filter false
            if (ChristmasLogic.isTreeConfigMemory(mem)) return@filter false
            if (mem.category?.startsWith(WeeklyGameLogic.CATEGORY_PREFIX) == true) return@filter false
            if (TurnGameSync.isTurnGameMemory(mem)) return@filter false
            val createdMs = mem.createdAt?.toDate()?.time ?: mem.eventTimestamp ?: 0L
            createdMs in weekStartMs until weekEndMs
        }
        weekMemories.forEach { mem ->
            val ts = mem.createdAt?.toDate()?.time ?: mem.eventTimestamp
            if (ts != null) activeDayKeys.add(CoupleContentRepository.currentDayKey(ts))
            if (mem.memoryType in dynamicAndMemoryTypes) {
                if (myUid.isNotBlank() && mem.authorUid == myUid) myContrib++ else if (mem.authorUid.isNotBlank()) partnerContrib++
            }
        }

        messages.forEach { msg ->
            val ts = msg.createdAt?.toDate()?.time ?: return@forEach
            if (ts in weekStartMs until weekEndMs) {
                activeDayKeys.add(CoupleContentRepository.currentDayKey(ts))
            }
        }

        val weekSleeps = sleepLogs.filter { log ->
            when {
                log.dayKey.length == 10 -> dayKeyInRange(log.dayKey, weekStartMs, weekEndMs, timeZone)
                log.loggedAtMillis > 0L -> log.loggedAtMillis in weekStartMs until weekEndMs
                else -> false
            }
        }
        weekSleeps.forEach { log ->
            if (log.dayKey.length == 10) activeDayKeys.add(log.dayKey)
        }

        val gameDynamicsMemoriesCount = weekMemories.count { it.memoryType in gameDynamicTypes }
        val memoriesAndLettersCount = weekMemories.count {
            it.memoryType in setOf("note", "noteit", "whisper", "capsule", "story", "milestone")
        }

        val questionsPoints = weekAnswers.size
        val gamesAndDynamicsPoints = gameDynamicsMemoriesCount + game3dGoalPoints
        val totalProgress = questionsPoints + gamesAndDynamicsPoints

        val liveGoal = WeeklyGoalSummary(
            weekKey = weekKey,
            questionsPoints = questionsPoints,
            gamesAndDynamicsPoints = gamesAndDynamicsPoints,
            myContributions = myContrib,
            partnerContributions = partnerContrib,
            totalProgress = totalProgress,
            weeklyTarget = DEFAULT_WEEKLY_TARGET
        )
        val goal = resolveEffectiveGoal(liveGoal, cachedGoalFallback)

        val ephemeralMoodMemoriesCount = memories.count { mem ->
            if (mem.memoryType != ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL) return@count false
            val ts = mem.createdAt?.toDate()?.time ?: mem.eventTimestamp ?: 0L
            ts in weekStartMs until weekEndMs
        }
        val memberMoodCount = memberMoodUpdatedAtMillis.count { it in weekStartMs until weekEndMs }
        val moodsSharedCount = ephemeralMoodMemoriesCount + memberMoodCount

        val allCapsules = memories.filter {
            it.memoryType == "capsule" &&
                !ChristmasLogic.isChristmasGiftMemory(it) &&
                !SurpriseEnvelopeLogic.isSurpriseEnvelope(it)
        }
        val unlockedCapsulesCount = allCapsules.count { it.openedAtMillis != null }
        val pendingTimedCapsulesCount = allCapsules.count { isCapsuleTimeLocked(it, nowMillis) }

        val highlights = mutableListOf<WeeklyMomentHighlight>()
        weekMemories.forEach { mem ->
            val ts = mem.createdAt?.toDate()?.time ?: mem.eventTimestamp ?: nowMillis
            highlights.add(
                WeeklyMomentHighlight(
                    id = "mem_${mem.id}",
                    emoji = mem.emoji?.trim()?.ifBlank { "✨" } ?: "✨",
                    title = mem.title.ifBlank { mem.body.take(40) },
                    timestampMillis = ts
                )
            )
        }
        weekAnswers.take(3).forEach { ans ->
            val ts = ans.createdAt?.toDate()?.time ?: nowMillis
            highlights.add(
                WeeklyMomentHighlight(
                    id = "ans_${ans.id}",
                    emoji = if (ThinkingStatusLogic.isWildcardQuestionId(ans.questionId)) "🎲" else "💬",
                    title = ans.questionText.ifBlank { ans.answerText },
                    timestampMillis = ts
                )
            )
        }
        if (game3dCombined > 0) {
            highlights.add(
                WeeklyMomentHighlight(
                    id = "game3d_$weekKey",
                    emoji = "💎",
                    title = "$game3dCombined pts 3D",
                    timestampMillis = nowMillis - 1L
                )
            )
        }

        return WeeklyMomentsRecap(
            weekKey = weekKey,
            activeDaysCount = activeDayKeys.size.coerceIn(0, 7),
            sharedStreakDays = sharedStreakDays.coerceAtLeast(0L),
            questionsAnsweredCount = weekAnswers.size,
            wildcardAnsweredCount = wildcardCount,
            gamesAndDynamicsCount = gameDynamicsMemoriesCount + (if (game3dCombined > 0) 1 else 0),
            game3dScoreCombined = game3dCombined,
            memoriesAndLettersCount = memoriesAndLettersCount,
            sleepNightsCount = weekSleeps.map { it.dayKey }.distinct().size,
            unlockedCapsulesCount = unlockedCapsulesCount,
            pendingTimedCapsulesCount = pendingTimedCapsulesCount,
            moodsSharedCount = moodsSharedCount,
            weeklyGoal = goal,
            highlights = highlights
                .sortedByDescending { it.timestampMillis }
                .distinctBy { it.id }
                .take(5)
        )
    }

    fun resolveEffectiveGoal(
        liveGoal: WeeklyGoalSummary,
        cachedGoal: WeeklyGoalSummary?
    ): WeeklyGoalSummary {
        if (cachedGoal == null) return liveGoal
        if (cachedGoal.weekKey != liveGoal.weekKey) return liveGoal
        return if (cachedGoal.totalProgress > liveGoal.totalProgress) cachedGoal else liveGoal
    }

    fun shouldSendNightReminder(
        nightReminderEnabled: Boolean,
        notificationsEnabled: Boolean,
        quietModeEnabled: Boolean,
        hasPermission: Boolean,
        mode: NightReminderMode
    ): Boolean {
        return nightReminderEnabled &&
            notificationsEnabled &&
            !quietModeEnabled &&
            hasPermission &&
            mode == NightReminderMode.ACTIVE_WIND_DOWN
    }

    fun encodeCapsulesCache(capsules: List<CoupleMemoryDoc>): String {
        return capsules
            .filter {
                it.memoryType == "capsule" &&
                    !ChristmasLogic.isChristmasGiftMemory(it) &&
                    !SurpriseEnvelopeLogic.isSurpriseEnvelope(it) &&
                    it.id.isNotBlank()
            }
            .take(40)
            .joinToString("\u001E") { mem ->
                val cleanTitle = mem.title.replace("\u001F", " ").replace("\u001E", " ").take(160)
                val cleanBody = mem.body.replace("\u001F", " ").replace("\u001E", " ").take(3000)
                val cleanCat = mem.category.orEmpty().replace("\u001F", " ").replace("\u001E", " ").take(60)
                val cleanEmoji = mem.emoji.orEmpty().replace("\u001F", "").replace("\u001E", "").take(12)
                listOf(
                    mem.id,
                    mem.coupleId,
                    mem.authorUid,
                    cleanTitle,
                    cleanBody,
                    cleanCat,
                    cleanEmoji,
                    (mem.eventTimestamp ?: 0L).toString(),
                    (mem.openedAtMillis ?: -1L).toString(),
                    mem.openedByUid.orEmpty().replace("\u001F", "")
                ).joinToString("\u001F")
            }
    }

    fun decodeCapsulesCache(raw: String?): List<CoupleMemoryDoc> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("\u001E").mapNotNull { entry ->
            val p = entry.split("\u001F")
            if (p.size < 10) return@mapNotNull null
            val id = p[0].trim().takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val eventMs = p[7].toLongOrNull()?.takeIf { it > 0L }
            val openedMs = p[8].toLongOrNull()?.takeIf { it > 0L }
            CoupleMemoryDoc(
                id = id,
                coupleId = p[1],
                authorUid = p[2],
                memoryType = "capsule",
                title = p[3],
                body = p[4],
                category = p[5].takeIf { it.isNotBlank() },
                emoji = p[6].takeIf { it.isNotBlank() },
                eventTimestamp = eventMs,
                openedAtMillis = openedMs,
                openedByUid = p[9].takeIf { it.isNotBlank() }
            )
        }
    }

    fun mergeCapsulesWithCache(
        liveMemories: List<CoupleMemoryDoc>,
        cachedCapsules: List<CoupleMemoryDoc>
    ): List<CoupleMemoryDoc> {
        val liveCapsules = liveMemories.filter {
            it.memoryType == "capsule" &&
                !ChristmasLogic.isChristmasGiftMemory(it) &&
                !SurpriseEnvelopeLogic.isSurpriseEnvelope(it)
        }
        val liveIds = liveCapsules.map { it.id }.toSet()
        val offlineOnly = cachedCapsules.filter { it.id !in liveIds }
        val nonCapsules = liveMemories.filter {
            it.memoryType != "capsule" ||
                ChristmasLogic.isChristmasGiftMemory(it) ||
                SurpriseEnvelopeLogic.isSurpriseEnvelope(it)
        }
        return nonCapsules + liveCapsules + offlineOnly
    }

    fun windDownNotificationTag(cycleDayKey: String): String {
        return "$WIND_DOWN_TAG_PREFIX${cycleDayKey.trim()}"
    }

    /**
     * Night cycle key in local time: between 00:00 and 04:30, belongs to the previous
     * calendar evening so late-night checks share the same deduplication key/tag.
     */
    fun computeNightCycleDayKey(
        timestampMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = timestampMillis }
        val minuteOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        if (minuteOfDay <= LATE_NIGHT_CUTOFF_MINUTES) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun isLoggedTonight(
        nowMillis: Long,
        sleepLogs: List<SleepRecordDoc>,
        currentUserId: String
    ): Boolean {
        val myLatest = sleepLogs
            .filter { currentUserId.isBlank() || it.userId == currentUserId || it.userId == "self" }
            .maxByOrNull { it.loggedAtMillis }
            ?: sleepLogs.maxByOrNull { it.loggedAtMillis }
            ?: return false
        return myLatest.loggedAtMillis >= nowMillis - RECENT_SLEEP_LOGGED_CUTOFF_MS &&
            myLatest.loggedAtMillis <= nowMillis + 15 * 60_000L
    }

    private fun toNightOffset(minuteOfDay: Int): Int {
        val safe = ((minuteOfDay % 1440) + 1440) % 1440
        return (safe - NIGHT_PIVOT_MINUTES + 1440) % 1440
    }

    private fun fromNightOffset(offsetMinutes: Int): Int {
        val rounded = (((offsetMinutes + 2) / 5) * 5).coerceIn(0, 720)
        return (NIGHT_PIVOT_MINUTES + rounded) % 1440
    }

    fun computeHabitualBedtime(
        nowMillis: Long,
        sleepLogs: List<SleepRecordDoc>,
        recentActivityMillis: List<Long> = emptyList(),
        customWindowStartMinutes: Int? = null,
        windowCustomized: Boolean = false,
        currentUserId: String = "",
        timeZone: TimeZone = TimeZone.getDefault()
    ): HabitualBedtimeResult {
        val lookbackCutoffMs = nowMillis - ACTIVITY_LOOKBACK_DAYS.toLong() * 86_400_000L

        // 1) Recent sleep logs / Health Connect sessions (weighted by recency)
        val relevantSleeps = sleepLogs
            .filter { log ->
                (currentUserId.isBlank() || log.userId == currentUserId || log.userId == "self") &&
                    (log.loggedAtMillis == 0L || log.loggedAtMillis >= lookbackCutoffMs)
            }
            .sortedBy { it.loggedAtMillis }
            .takeLast(14)
        val sleepOffsets = relevantSleeps.mapNotNull { log ->
            val offset = toNightOffset(log.bedTimeMinutes)
            // Keep realistic night bedtimes: 18:00..05:00 local (0..660)
            if (offset in 0..660) offset else null
        }
        if (sleepOffsets.isNotEmpty()) {
            var weightedSum = 0L
            var weightTotal = 0L
            sleepOffsets.forEachIndexed { idx, offset ->
                val weight = (idx + 1).toLong()
                weightedSum += offset.toLong() * weight
                weightTotal += weight
            }
            val avgOffset = (weightedSum / weightTotal).toInt().coerceIn(120, 570) // clamp 20:00..03:30
            return HabitualBedtimeResult(
                bedtimeMinutes = fromNightOffset(avgOffset),
                source = BedtimeSource.SLEEP_HISTORY,
                sampleCount = sleepOffsets.size
            )
        }

        // 2) Recent local device activity history (latest evening/night activity per cycle day)
        val latestActivityByCycle = sortedMapOf<String, Int>()
        recentActivityMillis
            .filter { it in lookbackCutoffMs..nowMillis }
            .sorted()
            .forEach { ts ->
                val cal = Calendar.getInstance(timeZone).apply { timeInMillis = ts }
                val mod = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
                // Only evening/late-night activity (19:00..04:30)
                val offset = toNightOffset(mod)
                if (offset in 60..630) {
                    val cycle = computeNightCycleDayKey(ts, timeZone)
                    val prev = latestActivityByCycle[cycle]
                    if (prev == null || offset > prev) {
                        latestActivityByCycle[cycle] = offset
                    }
                }
            }
        if (latestActivityByCycle.isNotEmpty()) {
            val offsets = latestActivityByCycle.values.toList().takeLast(14)
            var weightedSum = 0L
            var weightTotal = 0L
            offsets.forEachIndexed { idx, offset ->
                val weight = (idx + 1).toLong()
                weightedSum += offset.toLong() * weight
                weightTotal += weight
            }
            val avgOffset = ((weightedSum / weightTotal).toInt() + ACTIVITY_EVENING_BUFFER_MINUTES)
                .coerceIn(150, 570) // clamp 20:30..03:30
            return HabitualBedtimeResult(
                bedtimeMinutes = fromNightOffset(avgOffset),
                source = BedtimeSource.ACTIVITY_HISTORY,
                sampleCount = offsets.size
            )
        }

        // 3) Explicitly user-customized window start
        if (windowCustomized && customWindowStartMinutes != null) {
            return HabitualBedtimeResult(
                bedtimeMinutes = ((customWindowStartMinutes % 1440) + 1440) % 1440,
                source = BedtimeSource.USER_WINDOW,
                sampleCount = 1
            )
        }

        // 4) Dynamic local device calendar fallback (no fixed 21:00)
        return HabitualBedtimeResult(
            bedtimeMinutes = SleepDetectionLogic.localFallbackBedtimeMinutes(nowMillis, timeZone),
            source = BedtimeSource.LOCAL_FALLBACK,
            sampleCount = 0
        )
    }

    private fun cycleBoundsMillis(
        cycleDayKey: String,
        bedtimeMinutes: Int,
        timeZone: TimeZone
    ): Triple<Long, Long, Long>? {
        val parts = cycleDayKey.trim().split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        val safeBed = ((bedtimeMinutes % 1440) + 1440) % 1440
        val offsetFromPivot = toNightOffset(safeBed)
        val bedCal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, offsetFromPivot)
        }
        val bedtimeMs = bedCal.timeInMillis
        val triggerMs = bedtimeMs - WIND_DOWN_LEAD_MINUTES * 60_000L
        val windowStartMs = bedtimeMs - WIND_DOWN_EARLY_WINDOW_MINUTES * 60_000L
        val rawWindowEndMs = bedtimeMs + WIND_DOWN_LATE_WINDOW_MINUTES * 60_000L
        val lateCapCal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 4)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val windowEndMs = minOf(rawWindowEndMs, lateCapCal.timeInMillis).coerceAtLeast(windowStartMs + 30 * 60_000L)
        return Triple(triggerMs, windowStartMs, windowEndMs)
    }

    fun planNextWindDownCheck(
        nowMillis: Long,
        bedtimeResult: HabitualBedtimeResult,
        lastSentCycleKey: String,
        loggedTonight: Boolean,
        timeZone: TimeZone = TimeZone.getDefault()
    ): WindDownSchedulePlan {
        val currentCycle = computeNightCycleDayKey(nowMillis, timeZone)
        val currentBounds = cycleBoundsMillis(currentCycle, bedtimeResult.bedtimeMinutes, timeZone)
            ?: Triple(nowMillis + 60_000L, nowMillis, nowMillis + 90 * 60_000L)
        val (curTrigger, curWinStart, curWinEnd) = currentBounds

        val alreadyHandled = (lastSentCycleKey.isNotBlank() && lastSentCycleKey == currentCycle) || loggedTonight
        val pastWindow = nowMillis > curWinEnd

        val targetCycle: String
        val targetTrigger: Long
        val targetWinStart: Long
        val targetWinEnd: Long
        val shouldTriggerNow: Boolean

        if (!alreadyHandled && !pastWindow) {
            targetCycle = currentCycle
            targetTrigger = curTrigger
            targetWinStart = curWinStart
            targetWinEnd = curWinEnd
            shouldTriggerNow = nowMillis in curWinStart..curWinEnd && nowMillis >= curTrigger - MAX_WIND_DOWN_EARLY_TOLERANCE_MS
        } else {
            val nextCal = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            targetCycle = computeNightCycleDayKey(nextCal.timeInMillis, timeZone)
            val nextBedtime = if (bedtimeResult.source == BedtimeSource.LOCAL_FALLBACK) {
                SleepDetectionLogic.localFallbackBedtimeMinutes(nextCal.timeInMillis, timeZone)
            } else {
                bedtimeResult.bedtimeMinutes
            }
            val nextBounds = cycleBoundsMillis(targetCycle, nextBedtime, timeZone)
                ?: Triple(nowMillis + 12 * 3_600_000L, nowMillis + 11 * 3_600_000L, nowMillis + 14 * 3_600_000L)
            targetTrigger = nextBounds.first
            targetWinStart = nextBounds.second
            targetWinEnd = nextBounds.third
            shouldTriggerNow = false
        }

        val effectiveBedtime = if (targetCycle != currentCycle && bedtimeResult.source == BedtimeSource.LOCAL_FALLBACK) {
            val tomorrowNoon = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 12)
            }.timeInMillis
            SleepDetectionLogic.localFallbackBedtimeMinutes(tomorrowNoon, timeZone)
        } else {
            bedtimeResult.bedtimeMinutes
        }

        val delayMs = if (shouldTriggerNow) 0L else (targetTrigger - nowMillis).coerceAtLeast(60_000L)
        return WindDownSchedulePlan(
            cycleDayKey = targetCycle,
            notificationTag = windDownNotificationTag(targetCycle),
            bedtimeMinutes = effectiveBedtime,
            bedtimeLabel = SleepHelper.formatClockMinutes(effectiveBedtime),
            triggerAtMillis = targetTrigger,
            windowStartMillis = targetWinStart,
            windowEndMillis = targetWinEnd,
            delayMillis = delayMs,
            source = bedtimeResult.source,
            shouldTriggerNow = shouldTriggerNow
        )
    }

    fun validateWindDownDelivery(
        nowMillis: Long,
        scheduledForMillis: Long,
        windowStartMillis: Long,
        windowEndMillis: Long,
        nightReminderEnabled: Boolean,
        notificationsEnabled: Boolean,
        quietModeEnabled: Boolean,
        hasPermission: Boolean,
        loggedTonight: Boolean,
        lastSentCycleKey: String,
        currentCycleKey: String
    ): WindDownDeliveryDecision {
        if (!nightReminderEnabled || !notificationsEnabled || quietModeEnabled || !hasPermission) {
            return WindDownDeliveryDecision.SKIP_DISABLED
        }
        if (loggedTonight) {
            return WindDownDeliveryDecision.SKIP_LOGGED_TONIGHT
        }
        if (lastSentCycleKey.isNotBlank() && lastSentCycleKey == currentCycleKey) {
            return WindDownDeliveryDecision.SKIP_ALREADY_SENT
        }
        if (scheduledForMillis > 0L) {
            if (nowMillis - scheduledForMillis > MAX_WIND_DOWN_STALENESS_MS) {
                return WindDownDeliveryDecision.SKIP_STALE_DELAYED
            }
            if (scheduledForMillis - nowMillis > MAX_WIND_DOWN_EARLY_TOLERANCE_MS) {
                return WindDownDeliveryDecision.SKIP_TOO_EARLY
            }
        }
        if (nowMillis < windowStartMillis || nowMillis > windowEndMillis) {
            return WindDownDeliveryDecision.SKIP_OUTSIDE_WINDOW
        }
        return WindDownDeliveryDecision.SEND
    }

    fun evaluateNightWindDown(
        nowMillis: Long,
        windowStartMinutes: Int,
        nightReminderEnabled: Boolean,
        sleepLogs: List<SleepRecordDoc>,
        currentUserId: String,
        healthConnectGranted: Boolean,
        timeZone: TimeZone = TimeZone.getDefault(),
        recentActivityMillis: List<Long> = emptyList(),
        windowCustomized: Boolean = true
    ): NightWindDownState {
        val habitual = computeHabitualBedtime(
            nowMillis = nowMillis,
            sleepLogs = sleepLogs,
            recentActivityMillis = recentActivityMillis,
            customWindowStartMinutes = windowStartMinutes,
            windowCustomized = windowCustomized,
            currentUserId = currentUserId,
            timeZone = timeZone
        )
        val safeBedtime = habitual.bedtimeMinutes
        val bedtimeLabel = SleepHelper.formatClockMinutes(safeBedtime)
        val myLatest = sleepLogs.firstOrNull { currentUserId.isNotBlank() && it.userId == currentUserId }
            ?: sleepLogs.firstOrNull()

        val loggedTonight = isLoggedTonight(nowMillis, sleepLogs, currentUserId)

        if (!nightReminderEnabled) {
            return NightWindDownState(
                mode = NightReminderMode.DISABLED,
                bedtimeLabel = bedtimeLabel,
                minutesUntilBedtime = 0,
                hasSleepDataPermission = healthConnectGranted,
                hasRecentSleepLog = myLatest != null,
                latestSleepDurationMinutes = myLatest?.durationMinutes,
                bedtimeSource = habitual.source
            )
        }

        val currentCycle = computeNightCycleDayKey(nowMillis, timeZone)
        val bounds = cycleBoundsMillis(currentCycle, safeBedtime, timeZone)
        val inEveningWindow = if (bounds != null) {
            nowMillis in bounds.second..bounds.third
        } else {
            false
        }

        val minsUntil = if (bounds != null) {
            val bedMs = bounds.first + WIND_DOWN_LEAD_MINUTES * 60_000L
            ((bedMs - nowMillis) / 60_000L).toInt().coerceAtLeast(0)
        } else {
            0
        }

        val mode = if (inEveningWindow && !loggedTonight) {
            NightReminderMode.ACTIVE_WIND_DOWN
        } else {
            NightReminderMode.DAYTIME_STANDBY
        }

        return NightWindDownState(
            mode = mode,
            bedtimeLabel = bedtimeLabel,
            minutesUntilBedtime = minsUntil,
            hasSleepDataPermission = healthConnectGranted,
            hasRecentSleepLog = myLatest != null,
            latestSleepDurationMinutes = myLatest?.durationMinutes,
            bedtimeSource = habitual.source
        )
    }

    fun formatDurationCompact(millis: Long): String {
        val safe = millis.coerceAtLeast(0L)
        val totalMins = (safe + 59_999L) / 60_000L
        val days = totalMins / (24L * 60L)
        val hours = (totalMins % (24L * 60L)) / 60L
        val mins = totalMins % 60L
        return when {
            days > 0L -> String.format(Locale.US, "%dd %dh", days, hours)
            hours > 0L -> String.format(Locale.US, "%dh %dm", hours, mins)
            else -> String.format(Locale.US, "%dm", mins.coerceAtLeast(1L))
        }
    }
}
