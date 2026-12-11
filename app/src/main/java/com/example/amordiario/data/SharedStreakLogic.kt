package com.example.amordiario.data

import java.util.Calendar

data class SharedStreakSummary(
    val sharedDaysStreak: Long,
    val mutualQuestionStreak: Long,
    val activeTodayByBoth: Boolean
)

object SharedStreakLogic {
    fun computeSharedStreak(
        myUid: String,
        partnerUid: String,
        blindAnswers: List<BlindQuestionAnswerDoc>,
        messages: List<CoupleChatMessageDoc>,
        memories: List<CoupleMemoryDoc>,
        sleeps: List<SleepRecordDoc>,
        storedGentleDays: Set<String> = emptySet(),
        nowMillis: Long = System.currentTimeMillis()
    ): SharedStreakSummary {
        val myDays = storedGentleDays.toMutableSet()
        val partnerDays = mutableSetOf<String>()

        val myQuestionDays = mutableSetOf<String>()
        val partnerQuestionDays = mutableSetOf<String>()

        blindAnswers.forEach { ans ->
            val key = ans.dayKey.takeIf { it.length == 10 }
                ?: ans.createdAt?.toDate()?.time?.let { CoupleContentRepository.currentDayKey(it) }
                ?: return@forEach
            if (ans.authorUid == myUid && myUid.isNotBlank()) {
                myDays.add(key)
                myQuestionDays.add(key)
            } else if (ans.authorUid.isNotBlank()) {
                partnerDays.add(key)
                partnerQuestionDays.add(key)
            }
        }

        messages.forEach { msg ->
            val ts = msg.createdAt?.toDate()?.time ?: return@forEach
            val key = CoupleContentRepository.currentDayKey(ts)
            if (msg.senderUid == myUid && myUid.isNotBlank()) {
                myDays.add(key)
            } else if (msg.senderUid.isNotBlank()) {
                partnerDays.add(key)
            }
        }

        memories.forEach { mem ->
            val ts = mem.eventTimestamp ?: mem.createdAt?.toDate()?.time ?: return@forEach
            val key = CoupleContentRepository.currentDayKey(ts)
            if (mem.authorUid == myUid && myUid.isNotBlank()) {
                myDays.add(key)
            } else if (mem.authorUid.isNotBlank()) {
                partnerDays.add(key)
            }
        }

        sleeps.forEach { log ->
            if (log.dayKey.length == 10) {
                if (log.userId == myUid && myUid.isNotBlank()) {
                    myDays.add(log.dayKey)
                } else if (log.userId.isNotBlank()) {
                    partnerDays.add(log.dayKey)
                }
            }
        }

        val hasPartnerData = partnerUid.isNotBlank() && partnerDays.isNotEmpty()
        val sharedActivityDays: Set<String> = if (hasPartnerData) {
            myDays intersect partnerDays
        } else {
            myDays
        }

        val mutualQuestionDays: Set<String> = if (hasPartnerData && partnerQuestionDays.isNotEmpty()) {
            myQuestionDays intersect partnerQuestionDays
        } else {
            myQuestionDays
        }

        val todayKey = CoupleContentRepository.currentDayKey(nowMillis)
        val activeTodayByBoth = todayKey in sharedActivityDays
        val activityStreak = countConsecutiveDays(sharedActivityDays, nowMillis)
        val questionStreak = countConsecutiveDays(mutualQuestionDays, nowMillis)

        return SharedStreakSummary(
            sharedDaysStreak = maxOf(activityStreak, questionStreak).toLong(),
            mutualQuestionStreak = questionStreak.toLong(),
            activeTodayByBoth = activeTodayByBoth
        )
    }

    private fun countConsecutiveDays(days: Set<String>, nowMillis: Long): Int {
        if (days.isEmpty()) return 0
        val todayKey = CoupleContentRepository.currentDayKey(nowMillis)
        val cursor = Calendar.getInstance().apply { timeInMillis = nowMillis }
        if (todayKey !in days) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        var streak = 0
        while (streak < 365) {
            val key = CoupleContentRepository.currentDayKey(cursor.timeInMillis)
            if (key in days) {
                streak++
                cursor.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }
}
