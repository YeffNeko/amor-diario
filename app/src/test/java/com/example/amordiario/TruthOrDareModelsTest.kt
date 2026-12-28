package com.example.amordiario

import com.example.amordiario.data.TruthOrDareItem
import com.example.amordiario.data.TruthOrDareNormalizer
import com.example.amordiario.data.TruthOrDareQueueHelper
import com.example.amordiario.data.TruthOrDareSource
import com.example.amordiario.data.TruthOrDareType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TruthOrDareModelsTest {

    @Test
    fun normalizer_stripsCaseAccentsAndPunctuation() {
        val a = TruthOrDareNormalizer.fingerprint(
            TruthOrDareType.TRUTH,
            "¿Cuál es tu canción favorita, amor?"
        )
        val b = TruthOrDareNormalizer.fingerprint(
            TruthOrDareType.TRUTH,
            "cual es tu cancion favorita amor!!!"
        )
        assertEquals(a, b)
    }

    @Test
    fun dedupeAndFilter_rejectsSeenIdsAndNormalizedDuplicates() {
        val original = TruthOrDareItem(
            id = "truth_abc",
            type = TruthOrDareType.TRUTH,
            text = "¿Qué canción te recuerda a nosotros?",
            source = TruthOrDareSource.VARKA
        )
        val sameTextDifferentPunctuation = TruthOrDareItem(
            id = "truth_other",
            type = TruthOrDareType.TRUTH,
            text = "Que cancion te recuerda a nosotros!",
            source = TruthOrDareSource.OFFLINE
        )
        val sameIdDifferentText = TruthOrDareItem(
            id = "truth_abc",
            type = TruthOrDareType.TRUTH,
            text = "Otra pregunta totalmente nueva para ambos",
            source = TruthOrDareSource.VARKA
        )
        val fresh = TruthOrDareItem(
            id = "truth_new_1",
            type = TruthOrDareType.TRUTH,
            text = "¿Qué aventura planeamos este mes juntos?",
            source = TruthOrDareSource.VARKA
        )

        val result = TruthOrDareQueueHelper.dedupeAndFilter(
            candidates = listOf(sameTextDifferentPunctuation, sameIdDifferentText, fresh),
            seenIds = setOf(original.id),
            seenFingerprints = setOf(original.fingerprint),
            existingQueue = emptyList()
        )
        assertEquals(listOf("truth_new_1"), result.map { it.id })
    }

    @Test
    fun offlinePool_hasEnoughUniqueItemsAbovePreloadThreshold() {
        val truths = TruthOrDareQueueHelper.offlinePool(TruthOrDareType.TRUTH)
        val dares = TruthOrDareQueueHelper.offlinePool(TruthOrDareType.DARE)
        assertTrue(truths.size >= TruthOrDareQueueHelper.PRELOAD_THRESHOLD * 3)
        assertTrue(dares.size >= TruthOrDareQueueHelper.PRELOAD_THRESHOLD * 3)
        assertEquals(truths.size, truths.map { it.fingerprint }.toSet().size)
        assertEquals(dares.size, dares.map { it.fingerprint }.toSet().size)
    }

    @Test
    fun emptyQueue_withZeroSeen_neverReportsHistoryExhausted() {
        val outcomeFailed = TruthOrDareQueueHelper.resolveEmptyQueueOutcome(
            seenCount = 0,
            refillAttemptFailed = true
        )
        assertEquals(false, outcomeFailed.historyExhausted)
        assertTrue(!outcomeFailed.statusNote.contains("Ya vieron todos"))

        val outcomeInitial = TruthOrDareQueueHelper.resolveEmptyQueueOutcome(
            seenCount = 0,
            refillAttemptFailed = false
        )
        assertEquals(false, outcomeInitial.historyExhausted)
        assertTrue(!outcomeInitial.statusNote.contains("Ya vieron todos"))

        val outcomeTrulyExhausted = TruthOrDareQueueHelper.resolveEmptyQueueOutcome(
            seenCount = 12,
            refillAttemptFailed = false
        )
        assertEquals(true, outcomeTrulyExhausted.historyExhausted)
        assertTrue(outcomeTrulyExhausted.statusNote.contains("Ya vieron todos"))
    }

    @Test
    fun emptyQueueRefill_fallsBackToOfflinePoolWhenAiReturnsEmpty() {
        val refilledTruth = TruthOrDareQueueHelper.mergeRefillCandidates(
            type = TruthOrDareType.TRUTH,
            currentQueue = emptyList(),
            aiCandidates = emptyList(),
            seenIds = emptySet(),
            seenFingerprints = emptySet()
        )
        val refilledDare = TruthOrDareQueueHelper.mergeRefillCandidates(
            type = TruthOrDareType.DARE,
            currentQueue = emptyList(),
            aiCandidates = emptyList(),
            seenIds = emptySet(),
            seenFingerprints = emptySet()
        )
        assertTrue(refilledTruth.size >= TruthOrDareQueueHelper.PRELOAD_THRESHOLD)
        assertTrue(refilledDare.size >= TruthOrDareQueueHelper.PRELOAD_THRESHOLD)
        assertTrue(refilledTruth.all { it.source == TruthOrDareSource.OFFLINE })
        assertTrue(refilledDare.all { it.source == TruthOrDareSource.OFFLINE })
    }
}
