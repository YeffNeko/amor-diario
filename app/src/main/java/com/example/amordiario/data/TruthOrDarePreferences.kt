package com.example.amordiario.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.truthOrDareDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "truth_or_dare_prefs"
)

data class TruthOrDareStorageSnapshot(
    val truthQueue: List<TruthOrDareItem> = emptyList(),
    val dareQueue: List<TruthOrDareItem> = emptyList(),
    val seenIds: Set<String> = emptySet(),
    val seenFingerprints: Set<String> = emptySet()
)

class TruthOrDarePreferences(private val context: Context) {

    private object Keys {
        val TRUTH_QUEUE_JSON = stringPreferencesKey("truth_queue_json")
        val DARE_QUEUE_JSON = stringPreferencesKey("dare_queue_json")
        val SEEN_IDS = stringSetPreferencesKey("seen_ids")
        val SEEN_FINGERPRINTS = stringSetPreferencesKey("seen_fingerprints")
    }

    val snapshotFlow: Flow<TruthOrDareStorageSnapshot> = context.truthOrDareDataStore.data.map { prefs ->
        TruthOrDareStorageSnapshot(
            truthQueue = TruthOrDareQueueHelper.decodeQueue(prefs[Keys.TRUTH_QUEUE_JSON]),
            dareQueue = TruthOrDareQueueHelper.decodeQueue(prefs[Keys.DARE_QUEUE_JSON]),
            seenIds = prefs[Keys.SEEN_IDS] ?: emptySet(),
            seenFingerprints = prefs[Keys.SEEN_FINGERPRINTS] ?: emptySet()
        )
    }

    suspend fun readSnapshot(): TruthOrDareStorageSnapshot = snapshotFlow.first()

    suspend fun saveQueue(type: TruthOrDareType, queue: List<TruthOrDareItem>) {
        context.truthOrDareDataStore.edit { prefs ->
            val key = if (type == TruthOrDareType.TRUTH) Keys.TRUTH_QUEUE_JSON else Keys.DARE_QUEUE_JSON
            prefs[key] = TruthOrDareQueueHelper.encodeQueue(queue)
        }
    }

    suspend fun markSeenAndSaveQueue(
        type: TruthOrDareType,
        item: TruthOrDareItem,
        remainingQueue: List<TruthOrDareItem>
    ) {
        context.truthOrDareDataStore.edit { prefs ->
            val queueKey = if (type == TruthOrDareType.TRUTH) Keys.TRUTH_QUEUE_JSON else Keys.DARE_QUEUE_JSON
            prefs[queueKey] = TruthOrDareQueueHelper.encodeQueue(remainingQueue)
            val updatedIds = ((prefs[Keys.SEEN_IDS] ?: emptySet()) + item.id)
                .toList()
                .takeLast(MAX_SEEN_ENTRIES)
                .toSet()
            val updatedFps = ((prefs[Keys.SEEN_FINGERPRINTS] ?: emptySet()) + item.fingerprint)
                .toList()
                .takeLast(MAX_SEEN_ENTRIES)
                .toSet()
            prefs[Keys.SEEN_IDS] = updatedIds
            prefs[Keys.SEEN_FINGERPRINTS] = updatedFps
        }
    }

    suspend fun resetHistory() {
        context.truthOrDareDataStore.edit { prefs ->
            prefs.remove(Keys.SEEN_IDS)
            prefs.remove(Keys.SEEN_FINGERPRINTS)
            prefs.remove(Keys.TRUTH_QUEUE_JSON)
            prefs.remove(Keys.DARE_QUEUE_JSON)
        }
    }

    companion object {
        private const val MAX_SEEN_ENTRIES = 600
    }
}
