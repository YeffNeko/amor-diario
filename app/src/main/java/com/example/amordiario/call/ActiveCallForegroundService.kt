package com.example.amordiario.call

import android.Manifest
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.amordiario.MainActivity
import com.example.amordiario.R
import com.example.amordiario.notifications.LoveNotificationManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object CallServiceActionBus {
    private val _hangupRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val hangupRequests: SharedFlow<Unit> = _hangupRequests.asSharedFlow()

    fun emitHangup() {
        _hangupRequests.tryEmit(Unit)
    }
}

class ActiveCallForegroundService : Service() {

    companion object {
        private const val ACTION_START = "com.example.amordiario.call.ACTION_START"
        private const val ACTION_STOP = "com.example.amordiario.call.ACTION_STOP"
        private const val ACTION_HANGUP = "com.example.amordiario.call.ACTION_HANGUP"
        private const val EXTRA_PARTNER_NAME = "extra_partner_name"
        private const val EXTRA_IS_VIDEO = "extra_is_video"
        private const val NOTIFICATION_ID = 4401

        fun start(context: Context, partnerName: String, isVideo: Boolean) {
            val micGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (!micGranted) return

            val intent = Intent(context, ActiveCallForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_PARTNER_NAME, partnerName)
                putExtra(EXTRA_IS_VIDEO, isVideo)
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, ActiveCallForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching {
                context.stopService(intent)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_HANGUP -> {
                CallServiceActionBus.emitHangup()
                stopForegroundCompat()
                stopSelf()
            }
            ACTION_STOP -> {
                stopForegroundCompat()
                stopSelf()
            }
            else -> {
                val micGranted = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (!micGranted) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                val partnerName = intent?.getStringExtra(EXTRA_PARTNER_NAME).orEmpty().ifBlank { "Tu Vínculo" }
                val isVideo = intent?.getBooleanExtra(EXTRA_IS_VIDEO, false) == true
                val camGranted = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED

                LoveNotificationManager(applicationContext).ensureChannels()

                val openIntent = Intent(this, MainActivity::class.java).apply {
                    this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val openPendingIntent = PendingIntent.getActivity(
                    this,
                    NOTIFICATION_ID,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val hangupIntent = Intent(this, ActiveCallForegroundService::class.java).apply {
                    action = ACTION_HANGUP
                }
                val hangupPendingIntent = PendingIntent.getService(
                    this,
                    NOTIFICATION_ID + 1,
                    hangupIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val title = if (isVideo) "Videollamada con $partnerName" else "Llamada con $partnerName"
                val notification = NotificationCompat.Builder(this, LoveNotificationManager.CHANNEL_ACTIVE_CALL)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText("Llamada en curso en Amor Diario")
                    .setOngoing(true)
                    .setCategory(NotificationCompat.CATEGORY_CALL)
                    .setPriority(NotificationCompat.PRIORITY_LOW)
                    .setContentIntent(openPendingIntent)
                    .addAction(0, "Colgar", hangupPendingIntent)
                    .build()

                val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    var type = ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                    if (isVideo && camGranted) {
                        type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
                    }
                    type
                } else {
                    0
                }

                runCatching {
                    ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, fgsType)
                }.onFailure {
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        CallServiceActionBus.emitHangup()
        stopForegroundCompat()
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        stopForegroundCompat()
        super.onDestroy()
    }

    private fun stopForegroundCompat() {
        runCatching {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        }
    }
}
