package com.example.amordiario.sleep

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.amordiario.R
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.LovePreferences
import com.example.amordiario.data.LoveRepository
import com.example.amordiario.data.NightReminderMode
import com.example.amordiario.data.SleepDetectionLogic
import com.example.amordiario.data.SleepHelper
import com.example.amordiario.data.SleepRecordDoc
import com.example.amordiario.data.WeeklyRhythmLogic
import com.example.amordiario.notifications.LoveNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.TimeUnit

object AutoSleepMonitor {
    private const val TAG = "AutoSleepMonitor"
    private const val WORK_PERIODIC = "amor_auto_sleep_periodic"
    private const val WORK_SYNC = "amor_auto_sleep_sync"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    internal val stateMutex = Mutex()

    @Volatile
    private var receiverRegistered = false
    private val receiver = AutoSleepScreenReceiver()

    fun registerScreenReceiver(context: Context) {
        if (receiverRegistered) return
        synchronized(this) {
            if (receiverRegistered) return
            val appCtx = context.applicationContext
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            runCatching {
                ContextCompat.registerReceiver(
                    appCtx,
                    receiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                receiverRegistered = true
            }.onFailure { err ->
                Log.w(TAG, "Unable to register screen receiver: ${err.message}")
            }
        }
    }

    fun ensureInitialized(context: Context) {
        val appCtx = context.applicationContext
        registerScreenReceiver(appCtx)
        scope.launch {
            runCatching {
                val prefs = LovePreferences(appCtx)
                val autoSleepEnabled = prefs.readAutoSleepState().enabled
                val nightEnabled = prefs.isNightReminderEnabled()
                syncSchedule(appCtx, autoSleepEnabled || nightEnabled)
            }.onFailure { err ->
                Log.w(TAG, "Auto-sleep schedule init skipped: ${err.message}")
            }
        }
    }

    fun syncSchedule(context: Context, enabled: Boolean) {
        val appCtx = context.applicationContext
        val wm = runCatching { WorkManager.getInstance(appCtx) }.getOrNull() ?: return
        if (enabled) {
            val periodicRequest = PeriodicWorkRequestBuilder<AutoSleepPeriodicWorker>(
                30L,
                TimeUnit.MINUTES
            ).build()
            wm.enqueueUniquePeriodicWork(
                WORK_PERIODIC,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        } else {
            wm.cancelUniqueWork(WORK_PERIODIC)
            wm.cancelUniqueWork(WORK_SYNC)
        }
    }

    fun triggerSyncNow(context: Context, delayMinutes: Long = 0L) {
        val appCtx = context.applicationContext
        val wm = runCatching { WorkManager.getInstance(appCtx) }.getOrNull() ?: return
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<AutoSleepSyncWorker>()
            .setConstraints(constraints)
            .setInitialDelay(delayMinutes.coerceAtLeast(0L), TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 2L, TimeUnit.MINUTES)
            .build()
        wm.enqueueUniqueWork(
            WORK_SYNC,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    suspend fun handleScreenEvent(context: Context, action: String?) {
        val appCtx = context.applicationContext
        val prefs = LovePreferences(appCtx)
        val nowMs = System.currentTimeMillis()
        val transition = stateMutex.withLock {
            val current = prefs.readAutoSleepState()
            if (!current.enabled) return
            val result = when (action) {
                Intent.ACTION_SCREEN_OFF -> SleepDetectionLogic.onScreenOff(current, nowMs)
                Intent.ACTION_USER_PRESENT -> SleepDetectionLogic.onUserWakeActivity(
                    state = current,
                    nowMs = nowMs,
                    isInteractiveWake = true
                )
                Intent.ACTION_SCREEN_ON -> SleepDetectionLogic.onUserWakeActivity(
                    state = current,
                    nowMs = nowMs,
                    isInteractiveWake = false
                )
                else -> return
            }
            prefs.writeAutoSleepState(result.nextState)
            result
        }
        if (transition.shouldScheduleSync || (action == Intent.ACTION_USER_PRESENT && transition.nextState.hasPendingSync)) {
            triggerSyncNow(appCtx, transition.delayMinutes)
        }
    }

    suspend fun syncHealthConnectSleep(context: Context): Boolean {
        val appCtx = context.applicationContext
        val hcSession = HealthConnectSleepReader.readLatestSleepSession(appCtx) ?: return false
        val prefs = LovePreferences(appCtx)
        val hcNote = if (hcSession.fromWatch) {
            SleepHelper.AUTO_NOTE_HEALTH_CONNECT_WATCH
        } else {
            SleepHelper.AUTO_NOTE_HEALTH_CONNECT
        }
        val summary =
            "${SleepHelper.formatClockMinutes(hcSession.bedTimeMinutes)} → ${SleepHelper.formatClockMinutes(hcSession.wakeTimeMinutes)} (${SleepHelper.formatDuration(hcSession.durationMinutes)})"

        val shouldSync = stateMutex.withLock {
            val current = prefs.readAutoSleepState()
            if (!current.enabled || current.manualDayKey == hcSession.dayKey) {
                false
            } else if (current.lastSyncedDayKey == hcSession.dayKey &&
                current.lastDetectedSummary == summary
            ) {
                false
            } else {
                prefs.writeAutoSleepState(
                    current.copy(
                        pendingSyncDayKey = hcSession.dayKey,
                        pendingSyncBedMinutes = hcSession.bedTimeMinutes,
                        pendingSyncWakeMinutes = hcSession.wakeTimeMinutes,
                        pendingSyncNote = hcNote,
                        lastDetectedSummary = summary
                    )
                )
                true
            }
        }
        if (shouldSync) {
            val res = LoveRepository(appCtx).syncPendingAutoSleep(prefs)
            if (res.isFailure) {
                triggerSyncNow(appCtx, 0L)
            }
        }
        return true
    }

    suspend fun onAppResumed(context: Context) {
        val appCtx = context.applicationContext
        registerScreenReceiver(appCtx)
        val hcFound = syncHealthConnectSleep(appCtx)
        val prefs = LovePreferences(appCtx)
        val nowMs = System.currentTimeMillis()
        if (hcFound) {
            stateMutex.withLock {
                val current = prefs.readAutoSleepState()
                prefs.writeAutoSleepState(
                    current.copy(
                        candidateBedMillis = 0L,
                        pendingWakeMillis = 0L,
                        lastActivityMillis = nowMs
                    )
                )
            }
            return
        }
        val transition = stateMutex.withLock {
            val current = prefs.readAutoSleepState()
            if (!current.enabled) return
            val result = SleepDetectionLogic.onUserWakeActivity(
                state = current,
                nowMs = nowMs,
                isInteractiveWake = true
            )
            prefs.writeAutoSleepState(result.nextState)
            result
        }
        if (transition.nextState.hasPendingSync) {
            if (transition.delayMinutes > 0L) {
                triggerSyncNow(appCtx, transition.delayMinutes)
            } else {
                val res = LoveRepository(appCtx).syncPendingAutoSleep(prefs)
                if (res.isFailure) {
                    triggerSyncNow(appCtx, 0L)
                }
            }
        }
    }
}

class AutoSleepScreenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in setOf(
                Intent.ACTION_SCREEN_OFF,
                Intent.ACTION_SCREEN_ON,
                Intent.ACTION_USER_PRESENT
            )
        ) {
            return
        }
        val appCtx = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                AutoSleepMonitor.handleScreenEvent(appCtx, action)
            } catch (e: Exception) {
                Log.w("AutoSleepReceiver", "Screen event error: ${e.message}")
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class AutoSleepSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = LovePreferences(applicationContext)
        val state = prefs.readAutoSleepState()
        if (!state.enabled || !state.hasPendingSync) {
            return Result.success()
        }
        val syncResult = LoveRepository(applicationContext).syncPendingAutoSleep(prefs)
        return if (syncResult.isSuccess) {
            Result.success()
        } else if (runAttemptCount < 4) {
            Result.retry()
        } else {
            Result.failure()
        }
    }
}

class AutoSleepPeriodicWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = LovePreferences(applicationContext)
        val currentState = prefs.readAutoSleepState()
        val nowMs = System.currentTimeMillis()
        val hcSession = runCatching {
            HealthConnectSleepReader.readLatestSleepSession(applicationContext)
        }.getOrNull()
        runCatching {
            maybeNotifyNightWindDown(prefs, currentState.windowStartMinutes, hcSession, nowMs)
        }
        if (!currentState.enabled) {
            return Result.success()
        }
        val hcSynced = AutoSleepMonitor.syncHealthConnectSleep(applicationContext)
        if (hcSynced) {
            return Result.success()
        }
        val pm = applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isInteractive = pm?.isInteractive ?: true
        val transition = AutoSleepMonitor.stateMutex.withLock {
            val current = prefs.readAutoSleepState()
            if (!current.enabled) {
                return Result.success()
            }
            val evaluated = SleepDetectionLogic.evaluatePeriodicCheck(
                state = current,
                nowMs = nowMs,
                isScreenCurrentlyInteractive = isInteractive
            )
            prefs.writeAutoSleepState(evaluated.nextState)
            evaluated
        }
        if (transition.nextState.hasPendingSync) {
            AutoSleepMonitor.triggerSyncNow(applicationContext, transition.delayMinutes)
        }
        return Result.success()
    }

    private suspend fun maybeNotifyNightWindDown(
        prefs: LovePreferences,
        windowStartMinutes: Int,
        hcSession: HealthConnectSleepResult?,
        nowMs: Long
    ) {
        val nightEnabled = prefs.isNightReminderEnabled()
        if (!nightEnabled) return
        val audioSnapshot = prefs.readAudioSnapshot()
        if (!audioSnapshot.notificationsEnabled || audioSnapshot.quietModeEnabled) return
        val notifManager = LoveNotificationManager(applicationContext)
        notifManager.syncAudioPreferences(
            soundsEnabled = audioSnapshot.notificationSoundsEnabled,
            vibEnabled = audioSnapshot.vibrationEnabled,
            quietMode = audioSnapshot.quietModeEnabled
        )
        val hasPermission = notifManager.hasNotificationPermission()
        if (!hasPermission) return

        val hcLogs = hcSession?.let { session ->
            listOf(
                SleepRecordDoc(
                    id = "hc_local_${session.dayKey}",
                    userId = "self",
                    dayKey = session.dayKey,
                    bedTimeMinutes = session.bedTimeMinutes,
                    wakeTimeMinutes = session.wakeTimeMinutes,
                    durationMinutes = session.durationMinutes,
                    qualityKey = session.quality.key,
                    note = if (session.fromWatch) SleepHelper.AUTO_NOTE_HEALTH_CONNECT_WATCH else SleepHelper.AUTO_NOTE_HEALTH_CONNECT,
                    loggedAtMillis = session.wakeMillis
                )
            )
        }.orEmpty()
        val effectiveWindowStart = hcSession?.bedTimeMinutes ?: windowStartMinutes

        val state = WeeklyRhythmLogic.evaluateNightWindDown(
            nowMillis = nowMs,
            windowStartMinutes = effectiveWindowStart,
            nightReminderEnabled = true,
            sleepLogs = hcLogs,
            currentUserId = "self",
            healthConnectGranted = HealthConnectSleepReader.hasSleepPermission(applicationContext)
        )
        if (!WeeklyRhythmLogic.shouldSendNightReminder(
                nightReminderEnabled = nightEnabled,
                notificationsEnabled = audioSnapshot.notificationsEnabled,
                quietModeEnabled = audioSnapshot.quietModeEnabled,
                hasPermission = hasPermission,
                mode = state.mode
            )
        ) {
            return
        }
        val todayKey = CoupleContentRepository.currentDayKey(nowMs)
        val acquired = AutoSleepMonitor.stateMutex.withLock {
            prefs.tryMarkNightReminderSent(todayKey)
        }
        if (acquired) {
            notifManager.showNightWindDownNotification(
                title = applicationContext.getString(R.string.sleep_night_notif_title),
                body = applicationContext.getString(R.string.sleep_night_notif_body_fmt, state.bedtimeLabel)
            )
        }
    }
}
