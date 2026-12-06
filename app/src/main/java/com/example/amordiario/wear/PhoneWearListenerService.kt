package com.example.amordiario.wear

import android.util.Log
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import java.nio.charset.StandardCharsets

class PhoneWearListenerService : WearableListenerService() {
    override fun onMessageReceived(messageEvent: MessageEvent) {
        super.onMessageReceived(messageEvent)
        if (messageEvent.path != PhoneWearSyncManager.PATH_WEAR_ACTION) return
        val raw = String(messageEvent.data, StandardCharsets.UTF_8)
        val parts = raw.split("|", limit = 3)
        if (parts.size < 3) {
            Log.w("PhoneWearListener", "Ignored malformed wear action: $raw")
            return
        }
        WearActionBus.emit(
            WearIncomingAction(
                type = parts[0],
                emojiOrValue = parts[1],
                label = parts[2]
            )
        )
    }
}
