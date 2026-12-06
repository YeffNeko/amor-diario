package com.example.amordiario.wear

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService

class WearSyncListenerService : WearableListenerService() {
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        super.onDataChanged(dataEvents)
        dataEvents.forEach { event ->
            if (event.type == DataEvent.TYPE_CHANGED && event.dataItem.uri.path == "/amor_summary") {
                val map = DataMapItem.fromDataItem(event.dataItem).dataMap
                WearStateStore.save(
                    context = applicationContext,
                    snapshot = WearCoupleSnapshot(
                        coupleTitle = map.getString("coupleTitle", "Amor Diario"),
                        daysTogether = map.getLong("daysTogether", 1L),
                        daysToReunion = map.getLong("daysToReunion", 0L),
                        partnerMood = map.getString("partnerMood", "💌 Conectados"),
                        myMood = map.getString("myMood", "🥰 Feliz"),
                        quickNote = map.getString("quickNote", "Pensando en ti 💖"),
                        petSummary = map.getString("petSummary", "🐾 Mascota"),
                        themeKey = map.getString("themeKey", "rose_classic"),
                        updatedAtMillis = map.getLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }
    }
}
