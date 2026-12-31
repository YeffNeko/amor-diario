package com.example.amordiario.notifications

import android.util.Log
import com.example.amordiario.data.LovePreferences
import com.example.amordiario.data.LoveRepository
import com.example.amordiario.widget.WidgetSyncWorker
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

class AmorFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("AmorFCM", "New FCM token received")
        if (Firebase.auth.currentUser != null && token.isNotBlank()) {
            serviceScope.launch {
                runCatching {
                    LoveRepository(applicationContext).syncMyFcmToken(token)
                }.onFailure { err ->
                    Log.d("AmorFCM", "Deferred onNewToken sync: ${err.message}")
                }
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val senderUid = (data["senderUid"] ?: data["callerId"] ?: data["fromUid"]).orEmpty().trim()
        val currentUid = Firebase.auth.currentUser?.uid.orEmpty()
        if (senderUid.isNotBlank() && currentUid.isNotBlank() && senderUid == currentUid) {
            return
        }

        val notifManager = LoveNotificationManager(applicationContext)
        val audioSnapshot = runCatching {
            runBlocking(Dispatchers.IO) {
                withTimeoutOrNull(400L) {
                    LovePreferences(applicationContext).readAudioSnapshot()
                }
            }
        }.getOrNull()
        if (audioSnapshot != null) {
            notifManager.syncAudioPreferences(
                soundsEnabled = audioSnapshot.notificationSoundsEnabled && !audioSnapshot.soundMuted,
                vibEnabled = audioSnapshot.vibrationEnabled,
                quietMode = audioSnapshot.quietModeEnabled
            )
        }
        val type = data["type"].orEmpty().trim().lowercase()

        when (type) {
            "friendship_request" -> {
                if (audioSnapshot?.notificationsEnabled == false) return
                notifManager.showFriendRequestNotification(
                    requestId = data["requestId"] ?: "fcm_req",
                    fromName = data["fromName"] ?: "Tu Contacto",
                    fromHandle = data["fromHandle"] ?: "@AmorDiario",
                    modeLabel = if (data["relationshipMode"] == "nearby") "Cercana" else "A distancia"
                )
            }
            "incoming_call", "call_invite", "video_call", "voice_call" -> {
                val callId = data["callId"].orEmpty().ifBlank { "fcm_call" }
                val coupleId = data["coupleId"].orEmpty()
                val callerName = data["callerName"] ?: data["fromName"] ?: "Tu Vínculo"
                val isVideo = data["callType"] == "video" || type == "video_call"
                notifManager.showIncomingCallNotification(
                    callId = callId,
                    coupleId = coupleId,
                    callerName = callerName,
                    isVideo = isVideo
                )
            }
            "call_ended", "call_cancelled", "call_missed", "call_declined" -> {
                val callId = data["callId"].orEmpty()
                if (callId.isNotBlank()) {
                    notifManager.cancelIncomingCallNotification(callId)
                }
            }
            else -> {
                val title = message.notification?.title
                    ?: data["title"]
                    ?: when (type) {
                        "friendship_accepted" -> "🎉 ¡Aceptaron tu solicitud!"
                        else -> "✨ Amor Diario"
                    }
                val body = message.notification?.body
                    ?: data["body"]
                    ?: "Tienes una nueva actualización en Amor Diario."
                notifManager.showDailyOrTestNotification(title = title, body = body)
                runCatching { WidgetSyncWorker.enqueueOneShot(applicationContext) }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
