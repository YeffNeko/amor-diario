package com.example.amordiario.wear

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

object WearLinkNotificationHelper {
    const val CHANNEL_ID = "amor_wear_pair_link"
    const val CHANNEL_NAME = "Vinculación de sala"
    const val NOTIFICATION_ID = 4095
    const val EXTRA_WEAR_SECTION = "wear_section"
    const val SECTION_LINK_STATUS = "LINK_STATUS"

    fun shouldNotifyRoomLink(
        previousCoupleId: String,
        lastNotifiedCoupleId: String,
        incomingCoupleId: String,
        hasCoupleIdKey: Boolean
    ): Boolean {
        if (!hasCoupleIdKey) return false
        val incoming = incomingCoupleId.trim()
        if (incoming.isBlank()) return false
        val previous = previousCoupleId.trim()
        val lastNotified = lastNotifiedCoupleId.trim()
        if (incoming == previous) return false
        if (incoming == lastNotified) return false
        return true
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.wear_link_notif_channel_desc)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun showRoomLinkedNotification(
        context: Context,
        coupleId: String,
        coupleTitle: String = ""
    ) {
        val cleanCoupleId = coupleId.trim()
        if (cleanCoupleId.isBlank()) return
        val appCtx = context.applicationContext
        if (!hasNotificationPermission(appCtx)) return
        ensureChannel(appCtx)

        val openIntent = Intent(appCtx, WearMainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_WEAR_SECTION, SECTION_LINK_STATUS)
        }
        val pendingIntent = PendingIntent.getActivity(
            appCtx,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cleanTitle = coupleTitle.trim().takeIf {
            it.isNotBlank() && !it.equals("Amor Diario", ignoreCase = true)
        }
        val body = if (cleanTitle != null) {
            appCtx.getString(R.string.wear_link_notif_body_with_title_fmt, cleanTitle, cleanCoupleId)
        } else {
            appCtx.getString(R.string.wear_link_notif_body_fmt, cleanCoupleId)
        }

        val notification = NotificationCompat.Builder(appCtx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wear_heart)
            .setContentTitle(appCtx.getString(R.string.wear_link_notif_title))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(appCtx).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked between check and notify
        }
    }

    fun cancelNotification(context: Context) {
        try {
            NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
        } catch (_: Exception) {
            // Safe ignore
        }
    }

    fun cancelAllNotifications(context: Context) {
        try {
            NotificationManagerCompat.from(context.applicationContext).cancelAll()
        } catch (_: Exception) {
            // Safe ignore
        }
    }
}
