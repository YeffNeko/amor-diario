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
            "/amor_summary" -> WearStateStore.syncFromDataLayer(applicationContext)
            "/amor_pair_result" -> {
                val raw = String(messageEvent.data, java.nio.charset.StandardCharsets.UTF_8)
                val parts = raw.split("|", limit = 3)
                val ok = parts.getOrNull(0) == "ok"
                val message = parts.getOrNull(1).orEmpty().ifBlank {
                    if (ok) "¡Vinculados!" else "Código inválido o vencido."
                }
                val coupleId = parts.getOrNull(2).orEmpty()
                WearStateStore.recordPairResult(applicationContext, ok, message, coupleId)
            }
        }
    }
}
