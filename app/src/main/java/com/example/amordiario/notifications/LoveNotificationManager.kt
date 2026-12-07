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
        const val EXTRA_OPEN_REQUESTS = "extra_open_requests"
    }

    @Volatile
    private var channelsReady = false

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
                description = "Alertas en tiempo real de mensajes y dibujos de tu conexión en CoreLink"
                enableVibration(true)
            }

            val reqChannel = NotificationChannel(
                CHANNEL_REQUESTS,
                "Solicitudes de Vínculo",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos cuando recibes o aceptan una solicitud en CoreLink"
                enableVibration(true)
            }

            val dailyChannel = NotificationChannel(
                CHANNEL_DAILY,
                "Recordatorio Diario CoreLink",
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

            manager.createNotificationChannel(msgChannel)
            manager.createNotificationChannel(reqChannel)
            manager.createNotificationChannel(dailyChannel)
            manager.createNotificationChannel(activityChannel)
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
            .build()

        try {
            NotificationManagerCompat.from(context).notify(2026, notification)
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
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                ("act_${coupleId}_$tagKey").hashCode(),
                notification
            )
        } catch (_: SecurityException) {
        }
    }
}
