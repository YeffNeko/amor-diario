package com.example.amordiario.data

data class ThinkingStatusState(
    val authorUid: String,
    val emoji: String,
    val message: String,
    val expiresAtMillis: Long,
    val updatedAtMillis: Long = 0L
) {
    fun isActive(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return message.isNotBlank() && expiresAtMillis > nowMillis
    }

    fun remainingMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        return (expiresAtMillis - nowMillis).coerceAtLeast(0L)
    }

    fun remainingHoursAndMinutes(nowMillis: Long = System.currentTimeMillis()): Pair<Long, Long> {
        val totalMinutes = (remainingMillis(nowMillis) + 59_999L) / 60_000L
        val hours = totalMinutes / 60L
        val mins = totalMinutes % 60L
        return hours to mins
    }
}

data class ThinkingPresetOption(
    val key: String,
    val emoji: String,
    val fallbackText: String
)

data class BlindAnswerReactionOption(
    val key: String,
    val emoji: String,
    val fallbackLabel: String
)

data class BlindAnswerReactionState(
    val authorUid: String,
    val dayKey: String,
    val questionId: String,
    val emoji: String,
    val label: String,
    val reactedAtMillis: Long
)

object ThinkingStatusLogic {
    const val MEMORY_TYPE_EPHEMERAL = "tastes"
    const val CATEGORY_THINKING_NOW = "thinking_now"
    const val CATEGORY_BLIND_REACT_PREFIX = "blind_react|"
    const val DEFAULT_DURATION_HOURS = 4L

    val durationOptionsHours = listOf(2L, 4L, 6L)

    val presets = listOf(
        ThinkingPresetOption("miss", "💭", "Pensando en ti"),
        ThinkingPresetOption("busy", "☕", "En algo rápido · luego hablamos"),
        ThinkingPresetOption("hug", "🫂", "Te mando un abrazo mental"),
        ThinkingPresetOption("soon", "✨", "Contando las horas para verte")
    )

    val quickReactions = listOf(
        BlindAnswerReactionOption("loved", "💖", "Me encantó"),
        BlindAnswerReactionOption("sweet", "🥹", "Qué lindo"),
        BlindAnswerReactionOption("agree", "🔥", "Totalmente"),
        BlindAnswerReactionOption("hug", "🫂", "Te abrazo"),
        BlindAnswerReactionOption("more", "☕", "Cuéntame más")
    )

    fun thinkingDocId(uid: String): String {
        val safeUid = uid.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80).ifBlank { "user" }
        return "thinking_$safeUid"
    }

    fun blindReactionDocId(dayKey: String, questionId: String, uid: String): String {
        val cleanDay = dayKey.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(16)
        val cleanQ = questionId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24)
        val cleanUid = uid.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(50)
        return "blindreact_${cleanDay}_${cleanQ}_$cleanUid".take(120)
    }

    fun blindReactionCategory(dayKey: String, questionId: String): String {
        val cleanDay = dayKey.trim().take(16)
        val cleanQ = questionId.trim().take(28)
        return "$CATEGORY_BLIND_REACT_PREFIX$cleanDay|$cleanQ".take(60)
    }

    fun isWildcardQuestionId(questionId: String): Boolean {
        val normalized = questionId.trim()
        return normalized.startsWith("wq") || normalized.startsWith("wildcard")
    }

    fun computeExpiresAtMillis(
        durationHours: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val clampedHours = durationHours.coerceIn(1L, 12L)
        return nowMillis + clampedHours * 3_600_000L
    }

    fun resolveActiveThinkingStatus(
        memories: List<CoupleMemoryDoc>,
        targetAuthorUid: String? = null,
        excludeAuthorUid: String? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): ThinkingStatusState? {
        return memories
            .asSequence()
            .filter { mem ->
                mem.category == CATEGORY_THINKING_NOW &&
                    mem.title.isNotBlank() &&
                    (mem.eventTimestamp ?: 0L) > nowMillis &&
                    (targetAuthorUid.isNullOrBlank() || mem.authorUid == targetAuthorUid) &&
                    (excludeAuthorUid.isNullOrBlank() || mem.authorUid != excludeAuthorUid)
            }
            .sortedByDescending { mem ->
                mem.updatedAt?.toDate()?.time ?: mem.createdAt?.toDate()?.time ?: mem.eventTimestamp ?: 0L
            }
            .map { mem ->
                ThinkingStatusState(
                    authorUid = mem.authorUid,
                    emoji = mem.emoji?.trim()?.ifBlank { "💭" } ?: "💭",
                    message = mem.title.trim(),
                    expiresAtMillis = mem.eventTimestamp ?: 0L,
                    updatedAtMillis = mem.updatedAt?.toDate()?.time ?: mem.createdAt?.toDate()?.time ?: 0L
                )
            }
            .firstOrNull()
    }

    fun resolveBlindReactions(
        memories: List<CoupleMemoryDoc>,
        dayKey: String,
        questionId: String
    ): List<BlindAnswerReactionState> {
        if (dayKey.isBlank() || questionId.isBlank()) return emptyList()
        val expectedCategory = blindReactionCategory(dayKey, questionId)
        return memories
            .asSequence()
            .filter { mem ->
                mem.category == expectedCategory && mem.title.isNotBlank()
            }
            .map { mem ->
                BlindAnswerReactionState(
                    authorUid = mem.authorUid,
                    dayKey = dayKey,
                    questionId = questionId,
                    emoji = mem.emoji?.trim()?.ifBlank { "💖" } ?: "💖",
                    label = mem.title.trim(),
                    reactedAtMillis = mem.eventTimestamp ?: mem.updatedAt?.toDate()?.time ?: 0L
                )
            }
            .sortedByDescending { it.reactedAtMillis }
            .toList()
    }
}
