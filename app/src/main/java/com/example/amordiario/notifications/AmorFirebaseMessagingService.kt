package com.example.amordiario.notifications

import android.util.Log
import com.example.amordiario.data.LoveRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AmorFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("AmorFCM", "New FCM token received")
        if (Firebase.auth.currentUser != null && token.isNotBlank()) {
            serviceScope.launch {
                LoveRepository(applicationContext).syncMyFcmToken(token)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val notifManager = LoveNotificationManager(applicationContext)
        val data = message.data
        val type = data["type"].orEmpty()

        val title = message.notification?.title
            ?: data["title"]
            ?: when (type) {
                "friendship_request" -> "💞 ¡Solicitud de Vinculación!"
                "friendship_accepted" -> "🎉 ¡Tu pareja aceptó tu solicitud!"
                else -> "💖 Amor Diario"
            }
        val body = message.notification?.body
            ?: data["body"]
            ?: "Tienes una nueva actualización de tu pareja."

        if (type == "friendship_request") {
            notifManager.showFriendRequestNotification(
                requestId = data["requestId"] ?: "fcm_req",
                fromName = data["fromName"] ?: "Tu Amor",
                fromHandle = data["fromHandle"] ?: "@Amor",
                modeLabel = if (data["relationshipMode"] == "nearby") "Cercana" else "A distancia"
            )
        } else {
            notifManager.showDailyOrTestNotification(title = title, body = body)
        }
    }
}
