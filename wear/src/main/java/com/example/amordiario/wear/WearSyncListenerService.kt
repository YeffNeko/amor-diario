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
                if (raw.startsWith("unlink|")) {
                    WearStateStore.clearLocalPairLink(applicationContext)
                } else {
                    WearStateStore.syncFromDataLayer(applicationContext)
                }
            }
        }
    }
}
