package com.example.amordiario.wear

import android.util.Log
import com.example.amordiario.data.LoveRepository
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.nio.charset.StandardCharsets

class PhoneWearListenerService : WearableListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(messageEvent: MessageEvent) {
        super.onMessageReceived(messageEvent)
        if (messageEvent.path != PhoneWearSyncManager.PATH_WEAR_ACTION) return
        val raw = String(messageEvent.data, StandardCharsets.UTF_8)
        val parts = raw.split("|", limit = 3)
        if (parts.size < 3) {
            if (com.example.amordiario.BuildConfig.DEBUG) {
                Log.w("PhoneWearListener", "Ignored malformed wear action: $raw")
            }
            return
        }
        val action = WearIncomingAction(
            type = parts[0],
            emojiOrValue = parts[1],
            label = parts[2]
        )
        if (WearActionBus.hasSubscribers()) {
            WearActionBus.emit(action)
        } else if (Firebase.auth.currentUser != null) {
            val appContext = applicationContext
            serviceScope.launch {
                LoveRepository(appContext).handleWearQuickActionInBackground(
                    type = action.type,
                    emojiOrValue = action.emojiOrValue,
                    label = action.label,
                    context = appContext
                )
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
