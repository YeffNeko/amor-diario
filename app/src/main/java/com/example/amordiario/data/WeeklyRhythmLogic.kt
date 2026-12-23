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

data class NightWindDownState(
    val mode: NightReminderMode,
    val bedtimeLabel: String,
    val minutesUntilBedtime: Int,
    val hasSleepDataPermission: Boolean,
    val hasRecentSleepLog: Boolean,
    val latestSleepDurationMinutes: Int?
)

object WeeklyRhythmLogic {
    const val DEFAULT_WEEKLY_TARGET = 14
    const val CAPSULE_TIMELOCK_PREFIX = "timelock|"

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

        val allCapsules = memories.filter { it.memoryType == "capsule" && !ChristmasLogic.isChristmasGiftMemory(it) }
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
            .filter { it.memoryType == "capsule" && !ChristmasLogic.isChristmasGiftMemory(it) && it.id.isNotBlank() }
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
            it.memoryType == "capsule" && !ChristmasLogic.isChristmasGiftMemory(it)
        }
        val liveIds = liveCapsules.map { it.id }.toSet()
        val offlineOnly = cachedCapsules.filter { it.id !in liveIds }
        val nonCapsules = liveMemories.filter {
            it.memoryType != "capsule" || ChristmasLogic.isChristmasGiftMemory(it)
        }
        return nonCapsules + liveCapsules + offlineOnly
    }

    fun evaluateNightWindDown(
        nowMillis: Long,
        windowStartMinutes: Int,
        nightReminderEnabled: Boolean,
        sleepLogs: List<SleepRecordDoc>,
        currentUserId: String,
        healthConnectGranted: Boolean,
        timeZone: TimeZone = TimeZone.getDefault()
    ): NightWindDownState {
        val safeBedtime = ((windowStartMinutes % 1440) + 1440) % 1440
        val bedtimeLabel = SleepHelper.formatClockMinutes(safeBedtime)
        val myLatest = sleepLogs.firstOrNull { currentUserId.isNotBlank() && it.userId == currentUserId }
            ?: sleepLogs.firstOrNull()

        val recentSleepCutoff = nowMillis - 8L * 3_600_000L
        val loggedTonight = myLatest != null && myLatest.loggedAtMillis >= recentSleepCutoff

        if (!nightReminderEnabled) {
            return NightWindDownState(
                mode = NightReminderMode.DISABLED,
                bedtimeLabel = bedtimeLabel,
                minutesUntilBedtime = 0,
                hasSleepDataPermission = healthConnectGranted,
                hasRecentSleepLog = myLatest != null,
                latestSleepDurationMinutes = myLatest?.durationMinutes
            )
        }

        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val minuteOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val windDownStart = (safeBedtime - 90 + 1440) % 1440
        val lateNightCutoff = 270 // 04:30 AM

        val inEveningWindow = if (windDownStart > lateNightCutoff) {
            minuteOfDay >= windDownStart || minuteOfDay <= lateNightCutoff
        } else {
            minuteOfDay in windDownStart..lateNightCutoff
        }

        val minsUntil = if (minuteOfDay <= safeBedtime) {
            (safeBedtime - minuteOfDay).coerceAtLeast(0)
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
            latestSleepDurationMinutes = myLatest?.durationMinutes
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
