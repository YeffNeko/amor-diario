package com.example.amordiario.ai

import com.example.amordiario.data.BondMode
import com.example.amordiario.data.TruthOrDareItem
import com.example.amordiario.data.TruthOrDareNormalizer
import com.example.amordiario.data.TruthOrDareType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeout

/**
 * Contract for generating non-repeating Truth or Dare prompts from Varka AI
 * with graceful timeout and offline queue fallback.
 */
interface VarkaPromptGenerator {
    suspend fun generateBatch(
        type: TruthOrDareType,
        count: Int = 8,
        avoidExamples: List<String> = emptyList(),
        myName: String = "Tú",
        partnerName: String = "Tu pareja",
        bondMode: BondMode = BondMode.COUPLE
    ): List<TruthOrDareItem>
}

/**
 * Real adapter connected to the project's existing Firebase AI Logic endpoint
 * (`CupidoAiService`), adding an explicit request timeout, normalized deduplication,
 * and safe fallback so the caller transparently pulls from the offline queue.
 */
class CupidoVarkaPromptGenerator(
    private val aiService: CupidoAiService = CupidoAiService(),
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS
) : VarkaPromptGenerator {

    override suspend fun generateBatch(
        type: TruthOrDareType,
        count: Int,
        avoidExamples: List<String>,
        myName: String,
        partnerName: String,
        bondMode: BondMode
    ): List<TruthOrDareItem> {
        return try {
            val rawBatch = withTimeout(timeoutMs) {
                aiService.generateTruthOrDareBatch(
                    type = type,
                    count = count,
                    avoidExamples = avoidExamples,
                    myName = myName,
                    partnerName = partnerName,
                    bondMode = bondMode
                )
            }
            rawBatch.distinctBy { TruthOrDareNormalizer.fingerprint(it.type, it.text) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Returning empty delegates cleanly to the ViewModel's offline fallback buffer.
            emptyList()
        }
    }

    companion object {
        const val DEFAULT_TIMEOUT_MS = 18_000L
    }
}
