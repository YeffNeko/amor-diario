package com.example.amordiario.wear

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService

class WearSyncListenerService : WearableListenerService() {
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        super.onDataChanged(dataEvents)
        dataEvents.forEach { event ->
            if (event.type == DataEvent.TYPE_CHANGED && event.dataItem.uri.path == "/amor_summary") {
                runCatching {
                    val map = DataMapItem.fromDataItem(event.dataItem).dataMap
                    // Compares incoming coupleId against persisted cache and notifies once via amor_wear_pair_link
                    WearStateStore.applyDataMap(applicationContext, map)
                }
            }
        }
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        super.onMessageReceived(messageEvent)
        when (messageEvent.path) {
            "/amor_summary" -> {
                val raw = String(messageEvent.data, java.nio.charset.StandardCharsets.UTF_8)
                when {
                    raw.startsWith("reset|") -> WearStateStore.resetAllState(applicationContext)
                    raw.startsWith("unlink|") -> WearStateStore.clearLocalPairLink(applicationContext)
                    else -> {
                        // Reads the latest /amor_summary DataItem and runs the same deduplicated coupleId check
                        WearStateStore.syncFromDataLayer(applicationContext)
                    }
                }
            }
        }
    }
}
