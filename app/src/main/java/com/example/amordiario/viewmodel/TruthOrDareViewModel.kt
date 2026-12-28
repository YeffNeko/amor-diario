package com.example.amordiario.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.amordiario.ai.CupidoVarkaPromptGenerator
import com.example.amordiario.ai.VarkaPromptGenerator
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.TruthOrDareItem
import com.example.amordiario.data.TruthOrDarePreferences
import com.example.amordiario.data.TruthOrDareQueueHelper
import com.example.amordiario.data.TruthOrDareType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withTimeoutOrNull

data class TruthOrDareUiState(
    val currentItem: TruthOrDareItem? = null,
    val truthQueueSize: Int = 0,
    val dareQueueSize: Int = 0,
    val seenCount: Int = 0,
    val isLoadingCurrent: Boolean = false,
    val isPreloading: Boolean = false,
    val historyExhausted: Boolean = false,
    val statusNote: String? = null
)

class TruthOrDareViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = TruthOrDarePreferences(application.applicationContext)
    private val promptGenerator: VarkaPromptGenerator = CupidoVarkaPromptGenerator()
    private val truthMutex = Mutex()
    private val dareMutex = Mutex()

    private var truthQueue: List<TruthOrDareItem> = emptyList()
    private var dareQueue: List<TruthOrDareItem> = emptyList()
    private var seenIds: Set<String> = emptySet()
    private var seenFingerprints: Set<String> = emptySet()
    private var initialized = false
    private var lastTruthRefillFailed = false
    private var lastDareRefillFailed = false

    private val _uiState = MutableStateFlow(TruthOrDareUiState())
    val uiState: StateFlow<TruthOrDareUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ensureInitialized()
            publishCounts()
            ensureBuffer(TruthOrDareType.TRUTH)
            ensureBuffer(TruthOrDareType.DARE)
        }
    }

    private suspend fun ensureInitialized() {
        if (initialized) return
        val snap = preferences.readSnapshot()
        truthQueue = TruthOrDareQueueHelper.dedupeAndFilter(
            candidates = snap.truthQueue,
            seenIds = snap.seenIds,
            seenFingerprints = snap.seenFingerprints
        )
        dareQueue = TruthOrDareQueueHelper.dedupeAndFilter(
            candidates = snap.dareQueue,
            seenIds = snap.seenIds,
            seenFingerprints = snap.seenFingerprints
        )
        seenIds = snap.seenIds
        seenFingerprints = snap.seenFingerprints
        initialized = true
    }

    fun ensureRefillIfEmpty(
        myName: String = "Tú",
        partnerName: String = "Tu pareja",
        bondMode: BondMode = BondMode.COUPLE
    ) {
        viewModelScope.launch {
            ensureInitialized()
            if (truthQueue.isEmpty()) {
                ensureBuffer(TruthOrDareType.TRUTH, myName, partnerName, bondMode)
            }
            if (dareQueue.isEmpty()) {
                ensureBuffer(TruthOrDareType.DARE, myName, partnerName, bondMode)
            }
        }
    }

    fun draw(
        type: TruthOrDareType,
        myName: String = "Tú",
        partnerName: String = "Tu pareja",
        bondMode: BondMode = BondMode.COUPLE
    ) {
        viewModelScope.launch {
            ensureInitialized()

            var queue = queueFor(type)
            if (queue.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isLoadingCurrent = true,
                        historyExhausted = false,
                        statusNote = null
                    )
                }
                refillQueueInternal(
                    type = type,
                    myName = myName,
                    partnerName = partnerName,
                    bondMode = bondMode,
                    waitIfLocked = true
                )
                queue = queueFor(type)
            }

            val next = queue.firstOrNull()
            if (next == null) {
                val outcome = TruthOrDareQueueHelper.resolveEmptyQueueOutcome(
                    seenCount = seenFingerprints.size,
                    refillAttemptFailed = if (type == TruthOrDareType.TRUTH) lastTruthRefillFailed else lastDareRefillFailed
                )
                _uiState.update {
                    it.copy(
                        isLoadingCurrent = false,
                        historyExhausted = outcome.historyExhausted,
                        statusNote = outcome.statusNote
                    )
                }
                return@launch
            }

            val remaining = queue.drop(1)
            setQueue(type, remaining)
            seenIds = seenIds + next.id
            seenFingerprints = seenFingerprints + next.fingerprint
            preferences.markSeenAndSaveQueue(type, next, remaining)

            _uiState.update {
                it.copy(
                    currentItem = next,
                    isLoadingCurrent = false,
                    historyExhausted = false,
                    statusNote = null
                )
            }
            publishCounts()

            if (remaining.size < TruthOrDareQueueHelper.PRELOAD_THRESHOLD) {
                ensureBuffer(type, myName, partnerName, bondMode)
            }
        }
    }

    fun resetHistory(
        myName: String = "Tú",
        partnerName: String = "Tu pareja",
        bondMode: BondMode = BondMode.COUPLE
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingCurrent = true,
                    historyExhausted = false,
                    statusNote = "Reiniciando historial y cargando cartas nuevas…"
                )
            }
            preferences.resetHistory()
            truthQueue = emptyList()
            dareQueue = emptyList()
            seenIds = emptySet()
            seenFingerprints = emptySet()
            lastTruthRefillFailed = false
            lastDareRefillFailed = false
            initialized = true

            refillQueueInternal(TruthOrDareType.TRUTH, myName, partnerName, bondMode, waitIfLocked = true)
            refillQueueInternal(TruthOrDareType.DARE, myName, partnerName, bondMode, waitIfLocked = true)
            _uiState.update {
                it.copy(
                    currentItem = null,
                    isLoadingCurrent = false,
                    historyExhausted = false,
                    statusNote = "Historial reiniciado. Nuevas cartas listas."
                )
            }
            publishCounts()
        }
    }

    private fun ensureBuffer(
        type: TruthOrDareType,
        myName: String = "Tú",
        partnerName: String = "Tu pareja",
        bondMode: BondMode = BondMode.COUPLE
    ) {
        if (queueFor(type).size >= TruthOrDareQueueHelper.PRELOAD_THRESHOLD) return
        viewModelScope.launch {
            refillQueueInternal(type, myName, partnerName, bondMode, waitIfLocked = false)
        }
    }

    private suspend fun refillQueueInternal(
        type: TruthOrDareType,
        myName: String,
        partnerName: String,
        bondMode: BondMode,
        waitIfLocked: Boolean
    ) {
        val mutex = if (type == TruthOrDareType.TRUTH) truthMutex else dareMutex
        if (waitIfLocked) {
            mutex.lock()
        } else if (!mutex.tryLock()) {
            return
        }
        try {
            val current = queueFor(type)
            if (current.size >= TruthOrDareQueueHelper.PRELOAD_THRESHOLD) return

            _uiState.update { it.copy(isPreloading = true) }

            val avoidExamples = current.map { it.text }
            var aiFailed = false
            val aiCandidates = try {
                val generated = withTimeoutOrNull(VARKA_REFILL_TIMEOUT_MS) {
                    promptGenerator.generateBatch(
                        type = type,
                        count = TruthOrDareQueueHelper.TARGET_BATCH_SIZE,
                        avoidExamples = avoidExamples,
                        myName = myName,
                        partnerName = partnerName,
                        bondMode = bondMode
                    )
                }
                if (generated == null) {
                    aiFailed = true
                    emptyList()
                } else {
                    generated
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                aiFailed = true
                emptyList()
            }

            val merged = TruthOrDareQueueHelper.mergeRefillCandidates(
                type = type,
                currentQueue = current,
                aiCandidates = aiCandidates,
                seenIds = seenIds,
                seenFingerprints = seenFingerprints,
                offlineCandidates = TruthOrDareQueueHelper.offlinePool(type).shuffled()
            )

            if (type == TruthOrDareType.TRUTH) {
                lastTruthRefillFailed = aiFailed && merged.isEmpty()
            } else {
                lastDareRefillFailed = aiFailed && merged.isEmpty()
            }

            setQueue(type, merged)
            preferences.saveQueue(type, merged)
            publishCounts()
        } finally {
            _uiState.update { it.copy(isPreloading = false) }
            mutex.unlock()
        }
    }

    private fun queueFor(type: TruthOrDareType): List<TruthOrDareItem> =
        if (type == TruthOrDareType.TRUTH) truthQueue else dareQueue

    private fun setQueue(type: TruthOrDareType, list: List<TruthOrDareItem>) {
        if (type == TruthOrDareType.TRUTH) truthQueue = list else dareQueue = list
    }

    private fun publishCounts() {
        _uiState.update {
            it.copy(
                truthQueueSize = truthQueue.size,
                dareQueueSize = dareQueue.size,
                seenCount = seenFingerprints.size
            )
        }
    }

    companion object {
        private const val VARKA_REFILL_TIMEOUT_MS = 10_000L
    }
}
