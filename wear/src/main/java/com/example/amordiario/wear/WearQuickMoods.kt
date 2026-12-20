package com.example.amordiario.wear

import androidx.annotation.StringRes

data class WearQuickMoodOption(
    val id: String,
    val emoji: String,
    @StringRes val labelResId: Int
)

object WearQuickMoods {
    val ALL: List<WearQuickMoodOption> = listOf(
        WearQuickMoodOption("miss", "🥺", R.string.wear_mood_miss_label),
        WearQuickMoodOption("thinking", "💭", R.string.wear_mood_thinking_label),
        WearQuickMoodOption("happy", "🥰", R.string.wear_mood_happy_label),
        WearQuickMoodOption("hug", "🤗", R.string.wear_mood_hug_short_label),
        WearQuickMoodOption("kiss", "💋", R.string.wear_mood_kiss_label),
        WearQuickMoodOption("sleepy", "😴", R.string.wear_mood_sleepy_label)
    )

    fun isSelectedMood(currentMoodText: String?, emoji: String): Boolean {
        if (currentMoodText.isNullOrBlank()) return false
        return currentMoodText.contains(emoji)
    }
}
