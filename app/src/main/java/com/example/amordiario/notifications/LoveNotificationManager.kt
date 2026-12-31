package com.example.amordiario.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.amordiario.MainActivity
import com.example.amordiario.R

class LoveNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_MESSAGES = "amor_diario_couple_messages"
        const val CHANNEL_REQUESTS = "amor_diario_friend_requests"
        const val CHANNEL_DAILY = "amor_diario_daily_love"
        const val CHANNEL_ACTIVITY = "amor_diario_couple_activity"
        const val CHANNEL_CALLS = "corelink_incoming_calls"
        const val CHANNEL_ACTIVE_CALL = "corelink_active_call"
        const val EXTRA_OPEN_REQUESTS = "extra_open_requests"
        const val EXTRA_OPEN_CALL_ID = "extra_open_call_id"
        const val EXTRA_OPEN_CALL_COUPLE_ID = "extra_open_call_couple_id"
        const val NOTIFICATION_ID_WIND_DOWN = 2099
    }

    @Volatile
    private var channelsReady = false

    @Volatile
    var notificationSoundsEnabled: Boolean = true

    @Volatile
    var vibrationEnabled: Boolean = true

    @Volatile
    var quietModeEnabled: Boolean = false

    fun syncAudioPreferences(
        soundsEnabled: Boolean,
        vibEnabled: Boolean,
        quietMode: Boolean
    ) {
        notificationSoundsEnabled = soundsEnabled
        vibrationEnabled = vibEnabled
        quietModeEnabled = quietMode
    }

    private fun NotificationCompat.Builder.applyAudioPreferences(): NotificationCompat.Builder {
        val shouldSilence = !notificationSoundsEnabled || quietModeEnabled
        val shouldVibrate = vibrationEnabled && !quietModeEnabled
        if (shouldSilence) {
            setSilent(true)
        }
        if (!shouldVibrate) {
            setVibrate(longArrayOf())
        }
        return this
    }

    fun ensureChannels() {
        if (channelsReady) return
        synchronized(this) {
            if (channelsReady) return
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val msgChannel = NotificationChannel(
                CHANNEL_MESSAGES,
                "Mensajes y Susurros",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas en tiempo real de mensajes y dibujos de tu conexión en Amor Diario"
                enableVibration(true)
            }

            val reqChannel = NotificationChannel(
                CHANNEL_REQUESTS,
                "Solicitudes de Vínculo",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos cuando recibes o aceptan una solicitud en Amor Diario"
                enableVibration(true)
            }

            val dailyChannel = NotificationChannel(
                CHANNEL_DAILY,
                "Recordatorio Diario Amor Diario",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Saludos diarios y recordatorios de fechas especiales"
            }

            val activityChannel = NotificationChannel(
                CHANNEL_ACTIVITY,
                "Actividad en Vivo",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Susurros de voz, latidos, respuestas de preguntas, recuerdos y ánimo"
                enableVibration(true)
            }

            val incomingCallChannel = NotificationChannel(
                CHANNEL_CALLS,
                "Llamadas Entrantes",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos de llamadas de voz y videollamadas entrantes en Amor Diario"
                enableVibration(true)
            }

            val activeCallChannel = NotificationChannel(
                CHANNEL_ACTIVE_CALL,
                "Llamada en Curso",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Mantiene activa tu llamada de voz o video dentro de Amor Diario"
                setSound(null, null)
                enableVibration(false)
            }

            manager.createNotificationChannel(msgChannel)
            manager.createNotificationChannel(reqChannel)
            manager.createNotificationChannel(dailyChannel)
            manager.createNotificationChannel(activityChannel)
            manager.createNotificationChannel(incomingCallChannel)
            manager.createNotificationChannel(activeCallChannel)
            channelsReady = true
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showFriendRequestNotification(
        requestId: String,
        fromName: String,
        fromHandle: String,
        modeLabel: String
    ) {
        if (!hasNotificationPermission()) return
        ensureChannels()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_REQUESTS, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val body = "$fromName ($fromHandle) quiere vincularse contigo en modo $modeLabel."
        val notification = NotificationCompat.Builder(context, CHANNEL_REQUESTS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("💞 ¡Solicitud de Vinculación!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .applyAudioPreferences()
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                ("req_$requestId").hashCode(),
                notification
            )
        } catch (_: SecurityException) {
        }
    }

    fun showPartnerMessageNotification(
        coupleId: String,
        targetCoupleIdFilter: String,
        senderName: String,
        previewText: String
    ) {
        if (coupleId.isBlank() || coupleId != targetCoupleIdFilter) return
        if (!hasNotificationPermission()) return
        ensureChannels()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            coupleId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_MESSAGES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("💌 Mensaje de $senderName")
            .setContentText(previewText.take(120))
            .setStyle(NotificationCompat.BigTextStyle().bigText(previewText.take(300)))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .applyAudioPreferences()
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                (System.currentTimeMillis() and 0xFFFFFFF).toInt(),
                notification
            )
        } catch (_: SecurityException) {
        }
    }

    fun showDailyOrTestNotification(title: String, body: String) {
        if (!hasNotificationPermission()) return
        ensureChannels()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .applyAudioPreferences()
            .build()

        try {
            NotificationManagerCompat.from(context).notify(2026, notification)
        } catch (_: SecurityException) {
        }
    }

    fun showCustomDailyNotification(title: String, body: String) {
        if (!hasNotificationPermission()) return
        ensureChannels()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            2031,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .applyAudioPreferences()
            .build()

        try {
            NotificationManagerCompat.from(context).notify(2031, notification)
        } catch (_: SecurityException) {
        }
    }

    fun showAnniversaryReminderNotification(title: String, body: String) {
        if (!hasNotificationPermission()) return
        ensureChannels()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            2032,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .applyAudioPreferences()
            .build()

        try {
            NotificationManagerCompat.from(context).notify(2032, notification)
        } catch (_: SecurityException) {
        }
    }

    fun showNightWindDownNotification(
        title: String,
        body: String,
        tag: String = "amor_wind_down"
    ) {
        if (!hasNotificationPermission()) return
        ensureChannels()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_WIND_DOWN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .applyAudioPreferences()
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                tag.ifBlank { "amor_wind_down" },
                NOTIFICATION_ID_WIND_DOWN,
                notification
            )
        } catch (_: SecurityException) {
        }
    }

    fun showActivityNotification(
        coupleId: String,
        targetCoupleIdFilter: String,
        tagKey: String,
        title: String,
        body: String
    ) {
        if (coupleId.isBlank() || coupleId != targetCoupleIdFilter) return
        if (!hasNotificationPermission()) return
        ensureChannels()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            tagKey.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ACTIVITY)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body.take(140))
            .setStyle(NotificationCompat.BigTextStyle().bigText(body.take(320)))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .applyAudioPreferences()
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                ("act_${coupleId}_$tagKey").hashCode(),
                notification
            )
        } catch (_: SecurityException) {
        }
    }

    fun showIncomingCallNotification(
        callId: String,
        coupleId: String,
        callerName: String,
        isVideo: Boolean
    ) {
        if (callId.isBlank() || !hasNotificationPermission()) return
        ensureChannels()

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_CALL_ID, callId)
            putExtra(EXTRA_OPEN_CALL_COUPLE_ID, coupleId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            ("call_intent_$callId").hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isVideo) "📹 Videollamada de $callerName" else "📞 Llamada de voz de $callerName"
        val body = "Toca para contestar o rechazar dentro de Amor Diario."
        val notification = NotificationCompat.Builder(context, CHANNEL_CALLS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setTimeoutAfter(35_000L)
            .setContentIntent(pendingIntent)
            .applyAudioPreferences()
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                ("call_$callId").hashCode(),
                notification
            )
        } catch (_: SecurityException) {
        }
    }

    fun cancelIncomingCallNotification(callId: String) {
        if (callId.isBlank()) return
        try {
            NotificationManagerCompat.from(context).cancel(("call_$callId").hashCode())
        } catch (_: Exception) {
        }
    }

    fun cancelAllNotifications() {
        try {
            NotificationManagerCompat.from(context).cancelAll()
        } catch (_: Exception) {
        }
    }
}
