package com.example.amordiario.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.glance.appwidget.updateAll
import com.example.amordiario.data.AnimalQuizStats
import com.example.amordiario.data.AnimalSoundCatalog
import com.example.amordiario.data.AnimalSoundFilter
import com.example.amordiario.data.AnimalSoundItem
import com.example.amordiario.data.AnimalSoundPreferences
import com.example.amordiario.data.SoundPlaybackState
import com.example.amordiario.util.AnimalSoundPlayer
import com.example.amordiario.widget.FavoriteAnimalSoundsGlanceWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class AnimalSoundQuizQuestion(
    val target: AnimalSoundItem,
    val options: List<AnimalSoundItem>,
    val selectedOptionId: String? = null,
    val isCorrect: Boolean? = null
)

data class AnimalSoundsUiState(
    val isQuizMode: Boolean = false,
    val query: String = "",
    val selectedFilter: AnimalSoundFilter = AnimalSoundFilter.ALL,
    val allSounds: List<AnimalSoundItem> = AnimalSoundCatalog.all,
    val filteredSounds: List<AnimalSoundItem> = AnimalSoundCatalog.all,
    val favoriteIds: Set<String> = AnimalSoundCatalog.defaultFavorites,
    val cachedIds: Set<String> = emptySet(),
    val playbackState: SoundPlaybackState = SoundPlaybackState.Idle,
    val quizStats: AnimalQuizStats = AnimalQuizStats(),
    val currentQuestion: AnimalSoundQuizQuestion? = null,
    val errorBanner: String? = null
)

private data class LocalAnimalSoundsState(
    val isQuizMode: Boolean = false,
    val query: String = "",
    val selectedFilter: AnimalSoundFilter = AnimalSoundFilter.ALL,
    val currentQuestion: AnimalSoundQuizQuestion? = null,
    val errorBanner: String? = null
)

class AnimalSoundsViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefs = AnimalSoundPreferences(appContext)
    val player: AnimalSoundPlayer = AnimalSoundPlayer.getInstance(appContext)

    private val localState = MutableStateFlow(LocalAnimalSoundsState())

    val uiState: StateFlow<AnimalSoundsUiState> = combine(
        localState,
        prefs.favoriteIdsFlow,
        prefs.quizStatsFlow,
        player.cacheRepository.cachedIds,
        player.playbackState
    ) { local, favorites, stats, cached, playback ->
        val filtered = AnimalSoundCatalog.filter(
            items = AnimalSoundCatalog.all,
            query = local.query,
            filter = local.selectedFilter,
            favorites = favorites
        )
        AnimalSoundsUiState(
            isQuizMode = local.isQuizMode,
            query = local.query,
            selectedFilter = local.selectedFilter,
            allSounds = AnimalSoundCatalog.all,
            filteredSounds = filtered,
            favoriteIds = favorites,
            cachedIds = cached,
            playbackState = playback,
            quizStats = stats,
            currentQuestion = local.currentQuestion,
            errorBanner = local.errorBanner ?: (playback as? SoundPlaybackState.Error)?.message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AnimalSoundsUiState()
    )

    init {
        viewModelScope.launch {
            val favs = runCatching { prefs.favoriteIdsFlow.first() }.getOrDefault(emptySet())
            player.cacheRepository.preloadPopular(favs)
        }
    }

    fun setQuizMode(enabled: Boolean) {
        localState.update { state ->
            val nextQuestion = if (enabled && state.currentQuestion == null) {
                buildQuizQuestion(previousTargetId = null)
            } else {
                state.currentQuestion
            }
            state.copy(isQuizMode = enabled, currentQuestion = nextQuestion, errorBanner = null)
        }
        if (enabled) {
            localState.value.currentQuestion?.target?.id?.let { id ->
                player.play(id, ignoreCooldown = true)
            }
        } else {
            player.stop()
        }
    }

    fun updateQuery(next: String) {
        localState.update { it.copy(query = next) }
    }

    fun selectFilter(filter: AnimalSoundFilter) {
        localState.update { it.copy(selectedFilter = filter) }
    }

    fun togglePlay(soundId: String) {
        localState.update { it.copy(errorBanner = null) }
        player.togglePlay(soundId)
    }

    fun retrySound(soundId: String) {
        localState.update { it.copy(errorBanner = null) }
        player.play(soundId, ignoreCooldown = true)
    }

    fun toggleFavorite(soundId: String) {
        viewModelScope.launch {
            runCatching {
                prefs.toggleFavorite(soundId)
                runCatching { FavoriteAnimalSoundsGlanceWidget().updateAll(appContext) }
            }.onFailure { err ->
                localState.update {
                    it.copy(errorBanner = err.message ?: "No se pudo guardar favorito")
                }
            }
        }
    }

    fun replayQuizSound() {
        val targetId = localState.value.currentQuestion?.target?.id ?: return
        localState.update { it.copy(errorBanner = null) }
        player.play(targetId, ignoreCooldown = true)
    }

    fun answerQuiz(optionId: String): Boolean? {
        val question = localState.value.currentQuestion ?: return null
        if (question.selectedOptionId != null) return question.isCorrect
        val correct = optionId == question.target.id
        localState.update {
            it.copy(
                currentQuestion = question.copy(
                    selectedOptionId = optionId,
                    isCorrect = correct
                )
            )
        }
        viewModelScope.launch {
            runCatching { prefs.recordQuizAnswer(correct) }
        }
        return correct
    }

    fun nextQuizQuestion() {
        val prevId = localState.value.currentQuestion?.target?.id
        val next = buildQuizQuestion(prevId)
        localState.update { it.copy(currentQuestion = next, errorBanner = null) }
        player.play(next.target.id, ignoreCooldown = true)
    }

    fun resetQuizStats() {
        viewModelScope.launch {
            runCatching { prefs.resetQuizStats() }
        }
    }

    fun dismissError() {
        player.clearError()
        localState.update { it.copy(errorBanner = null) }
    }

    private fun buildQuizQuestion(previousTargetId: String?): AnimalSoundQuizQuestion {
        val pool = AnimalSoundCatalog.all
        val candidates = pool.filter { it.id != previousTargetId }.ifEmpty { pool }
        val target = candidates[Random.nextInt(candidates.size)]
        val distractors = pool
            .filter { it.id != target.id }
            .shuffled(Random)
            .take(3)
        val options = (distractors + target).shuffled(Random)
        return AnimalSoundQuizQuestion(
            target = target,
            options = options
        )
    }

    override fun onCleared() {
        super.onCleared()
        player.stop()
    }
}
