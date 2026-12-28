package com.example.amordiario.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.animalSoundsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "animal_sounds_prefs"
)

data class AnimalQuizStats(
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val totalAnswered: Int = 0
)

class AnimalSoundPreferences(private val context: Context) {

    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_sound_ids")
        val QUIZ_SCORE = intPreferencesKey("quiz_score")
        val QUIZ_STREAK = intPreferencesKey("quiz_streak")
        val QUIZ_BEST_STREAK = intPreferencesKey("quiz_best_streak")
        val QUIZ_TOTAL_ANSWERED = intPreferencesKey("quiz_total_answered")
    }

    val favoriteIdsFlow: Flow<Set<String>> = context.animalSoundsDataStore.data.map { prefs ->
        val stored = prefs[Keys.FAVORITE_IDS]
        if (stored == null) AnimalSoundCatalog.defaultFavorites
        else stored.mapNotNull { AnimalSoundCatalog.normalizeId(it) }.toSet()
    }

    val quizStatsFlow: Flow<AnimalQuizStats> = context.animalSoundsDataStore.data.map { prefs ->
        AnimalQuizStats(
            score = prefs[Keys.QUIZ_SCORE] ?: 0,
            streak = prefs[Keys.QUIZ_STREAK] ?: 0,
            bestStreak = prefs[Keys.QUIZ_BEST_STREAK] ?: 0,
            totalAnswered = prefs[Keys.QUIZ_TOTAL_ANSWERED] ?: 0
        )
    }

    suspend fun toggleFavorite(soundId: String): Set<String> {
        val normalized = AnimalSoundCatalog.normalizeId(soundId) ?: soundId.trim().lowercase()
        var updated: Set<String> = emptySet()
        context.animalSoundsDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_IDS] ?: AnimalSoundCatalog.defaultFavorites)
                .mapNotNull { AnimalSoundCatalog.normalizeId(it) }
                .toSet()
            updated = if (normalized in current) {
                current - normalized
            } else {
                current + normalized
            }
            prefs[Keys.FAVORITE_IDS] = updated
        }
        return updated
    }

    suspend fun recordQuizAnswer(isCorrect: Boolean): AnimalQuizStats {
        var nextStats = AnimalQuizStats()
        context.animalSoundsDataStore.edit { prefs ->
            val currentScore = prefs[Keys.QUIZ_SCORE] ?: 0
            val currentStreak = prefs[Keys.QUIZ_STREAK] ?: 0
            val currentBest = prefs[Keys.QUIZ_BEST_STREAK] ?: 0
            val currentTotal = prefs[Keys.QUIZ_TOTAL_ANSWERED] ?: 0

            val nextStreak = if (isCorrect) currentStreak + 1 else 0
            val nextScore = if (isCorrect) currentScore + (10 + (nextStreak.coerceAtMost(5) * 2)) else currentScore
            val nextBest = maxOf(currentBest, nextStreak)
            val nextTotal = currentTotal + 1

            prefs[Keys.QUIZ_SCORE] = nextScore
            prefs[Keys.QUIZ_STREAK] = nextStreak
            prefs[Keys.QUIZ_BEST_STREAK] = nextBest
            prefs[Keys.QUIZ_TOTAL_ANSWERED] = nextTotal

            nextStats = AnimalQuizStats(
                score = nextScore,
                streak = nextStreak,
                bestStreak = nextBest,
                totalAnswered = nextTotal
            )
        }
        return nextStats
    }

    suspend fun resetQuizStats() {
        context.animalSoundsDataStore.edit { prefs ->
            prefs[Keys.QUIZ_SCORE] = 0
            prefs[Keys.QUIZ_STREAK] = 0
            prefs[Keys.QUIZ_TOTAL_ANSWERED] = 0
        }
    }
}
