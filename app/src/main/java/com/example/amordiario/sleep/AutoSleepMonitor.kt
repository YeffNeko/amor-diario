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
    private const val WORK_WIND_DOWN = "amor_night_wind_down_check"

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
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                addAction(Intent.ACTION_TIME_CHANGED)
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
                scheduleNextWindDownCheck(appCtx)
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
            scope.launch { runCatching { scheduleNextWindDownCheck(appCtx) } }
        } else {
            wm.cancelUniqueWork(WORK_PERIODIC)
            wm.cancelUniqueWork(WORK_SYNC)
            wm.cancelUniqueWork(WORK_WIND_DOWN)
        }
    }

    suspend fun scheduleNextWindDownCheck(context: Context) {
        val appCtx = context.applicationContext
        val wm = runCatching { WorkManager.getInstance(appCtx) }.getOrNull() ?: return
        val prefs = LovePreferences(appCtx)
        if (!prefs.isNightReminderEnabled()) {
            wm.cancelUniqueWork(WORK_WIND_DOWN)
            prefs.saveWindDownSchedule("", 0L)
            return
        }
        val nowMs = System.currentTimeMillis()
        val autoState = prefs.readAutoSleepState()
        val hcSession = runCatching {
            HealthConnectSleepReader.readLatestSleepSession(appCtx)
        }.getOrNull()
        val sleepHistory = buildCombinedSleepHistory(prefs, hcSession)
        val habitual = WeeklyRhythmLogic.computeHabitualBedtime(
            nowMillis = nowMs,
            sleepLogs = sleepHistory,
            recentActivityMillis = autoState.recentActivityMillis,
            customWindowStartMinutes = autoState.windowStartMinutes,
            windowCustomized = autoState.windowCustomized,
            currentUserId = "self"
        )
        val lastSentCycle = prefs.getLastNightReminderCycleKey()
        val loggedTonight = WeeklyRhythmLogic.isLoggedTonight(nowMs, sleepHistory, "self")
        val plan = WeeklyRhythmLogic.planNextWindDownCheck(
            nowMillis = nowMs,
            bedtimeResult = habitual,
            lastSentCycleKey = lastSentCycle,
            loggedTonight = loggedTonight
        )
        prefs.saveWindDownSchedule(plan.cycleDayKey, plan.triggerAtMillis)
        val request = OneTimeWorkRequestBuilder<NightWindDownWorker>()
            .setInitialDelay(plan.delayMillis.coerceAtLeast(0L), TimeUnit.MILLISECONDS)
            .addTag(WORK_WIND_DOWN)
            .addTag(plan.notificationTag)
            .build()
        wm.enqueueUniqueWork(
            WORK_WIND_DOWN,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    internal suspend fun buildCombinedSleepHistory(
        prefs: LovePreferences,
        hcSession: HealthConnectSleepResult?
    ): List<SleepRecordDoc> {
        val history = prefs.readSleepBedtimeHistory().toMutableList()
        if (hcSession != null) {
            history.removeAll { it.dayKey == hcSession.dayKey }
            history.add(
                SleepRecordDoc(
                    id = "hc_local_${hcSession.dayKey}",
                    userId = "self",
                    dayKey = hcSession.dayKey,
                    bedTimeMinutes = hcSession.bedTimeMinutes,
                    wakeTimeMinutes = hcSession.wakeTimeMinutes,
                    durationMinutes = hcSession.durationMinutes,
                    qualityKey = hcSession.quality.key,
                    note = if (hcSession.fromWatch) SleepHelper.AUTO_NOTE_HEALTH_CONNECT_WATCH else SleepHelper.AUTO_NOTE_HEALTH_CONNECT,
                    loggedAtMillis = hcSession.wakeMillis
                )
            )
        }
        return history.sortedBy { it.loggedAtMillis }.takeLast(14)
    }

    fun triggerWindDownRescheduleAsync(context: Context) {
        val appCtx = context.applicationContext
        scope.launch {
            runCatching { scheduleNextWindDownCheck(appCtx) }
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
        if (action == Intent.ACTION_TIMEZONE_CHANGED || action == Intent.ACTION_TIME_CHANGED) {
            scheduleNextWindDownCheck(appCtx)
            return
        }
        runCatching { prefs.recordLocalActivityTimestamp(nowMs) }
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
        if (action == Intent.ACTION_SCREEN_OFF) {
            scheduleNextWindDownCheck(appCtx)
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
            runCatching {
                prefs.recordSleepBedtimeHistory(
                    dayKey = hcSession.dayKey,
                    bedTimeMinutes = hcSession.bedTimeMinutes,
                    loggedAtMillis = hcSession.wakeMillis
                )
            }
            val res = LoveRepository(appCtx).syncPendingAutoSleep(prefs)
            if (res.isFailure) {
                triggerSyncNow(appCtx, 0L)
            }
            runCatching { scheduleNextWindDownCheck(appCtx) }
        }
        return true
    }

    suspend fun onAppResumed(context: Context) {
        val appCtx = context.applicationContext
        registerScreenReceiver(appCtx)
        val hcFound = syncHealthConnectSleep(appCtx)
        val prefs = LovePreferences(appCtx)
        val nowMs = System.currentTimeMillis()
        runCatching { prefs.recordLocalActivityTimestamp(nowMs) }
        runCatching { scheduleNextWindDownCheck(appCtx) }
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
                Intent.ACTION_USER_PRESENT,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_TIME_CHANGED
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
            val (_, scheduledForMs) = prefs.readWindDownSchedule()
            if (prefs.isNightReminderEnabled() && scheduledForMs <= 0L) {
                AutoSleepMonitor.scheduleNextWindDownCheck(applicationContext)
            }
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
}

class NightWindDownWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = LovePreferences(applicationContext)
        try {
            val nightEnabled = prefs.isNightReminderEnabled()
            val audioSnapshot = prefs.readAudioSnapshot()
            val notifManager = LoveNotificationManager(applicationContext)
            notifManager.syncAudioPreferences(
                soundsEnabled = audioSnapshot.notificationSoundsEnabled,
                vibEnabled = audioSnapshot.vibrationEnabled,
                quietMode = audioSnapshot.quietModeEnabled
            )
            val hasPermission = notifManager.hasNotificationPermission()
            val nowMs = System.currentTimeMillis()
            val autoState = prefs.readAutoSleepState()
            val hcSession = runCatching {
                HealthConnectSleepReader.readLatestSleepSession(applicationContext)
            }.getOrNull()
            val sleepHistory = AutoSleepMonitor.buildCombinedSleepHistory(prefs, hcSession)
            val habitual = WeeklyRhythmLogic.computeHabitualBedtime(
                nowMillis = nowMs,
                sleepLogs = sleepHistory,
                recentActivityMillis = autoState.recentActivityMillis,
                customWindowStartMinutes = autoState.windowStartMinutes,
                windowCustomized = autoState.windowCustomized,
                currentUserId = "self"
            )
            val currentCycleKey = WeeklyRhythmLogic.computeNightCycleDayKey(nowMs)
            val lastSentCycleKey = prefs.getLastNightReminderCycleKey()
            val loggedTonight = WeeklyRhythmLogic.isLoggedTonight(nowMs, sleepHistory, "self")
            val (scheduledCycleKey, scheduledForMs) = prefs.readWindDownSchedule()
            val plan = WeeklyRhythmLogic.planNextWindDownCheck(
                nowMillis = nowMs,
                bedtimeResult = habitual,
                lastSentCycleKey = "",
                loggedTonight = false
            )
            val effectiveScheduledMs = if (scheduledCycleKey == currentCycleKey && scheduledForMs > 0L) {
                scheduledForMs
            } else {
                plan.triggerAtMillis
            }
            val decision = WeeklyRhythmLogic.validateWindDownDelivery(
                nowMillis = nowMs,
                scheduledForMillis = effectiveScheduledMs,
                windowStartMillis = plan.windowStartMillis,
                windowEndMillis = plan.windowEndMillis,
                nightReminderEnabled = nightEnabled,
                notificationsEnabled = audioSnapshot.notificationsEnabled,
                quietModeEnabled = audioSnapshot.quietModeEnabled,
                hasPermission = hasPermission,
                loggedTonight = loggedTonight,
                lastSentCycleKey = lastSentCycleKey,
                currentCycleKey = currentCycleKey
            )
            if (decision == com.example.amordiario.data.WindDownDeliveryDecision.SEND) {
                val acquired = AutoSleepMonitor.stateMutex.withLock {
                    prefs.tryMarkNightReminderSent(currentCycleKey)
                }
                if (acquired) {
                    val tag = WeeklyRhythmLogic.windDownNotificationTag(currentCycleKey)
                    notifManager.showNightWindDownNotification(
                        title = applicationContext.getString(R.string.sleep_night_notif_title),
                        body = applicationContext.getString(R.string.sleep_night_notif_body_fmt, plan.bedtimeLabel),
                        tag = tag
                    )
                }
            }
        } catch (err: Exception) {
            Log.w("NightWindDownWorker", "Wind-down check skipped: ${err.message}")
        } finally {
            // Always self-reschedule the next adaptive check (even after stale/Doze discard)
            runCatching { AutoSleepMonitor.scheduleNextWindDownCheck(applicationContext) }
        }
        return Result.success()
    }
}
