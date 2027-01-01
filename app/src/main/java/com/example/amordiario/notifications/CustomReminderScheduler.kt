package com.example.amordiario.notifications

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.amordiario.data.CalendarDateHelper
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CustomRemindersConfig
import com.example.amordiario.data.LovePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object CustomReminderFormatter {
    fun todayDayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun computeDelayMillisToNextTime(
        hour: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val safeHour = hour.coerceIn(0, 23)
        val safeMin = minute.coerceIn(0, 59)
        val target = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, safeMin)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return (target.timeInMillis - nowMillis).coerceAtLeast(60_000L)
    }

    fun formatTemplate(
        template: String,
        partnerName: String,
        daysTogether: Long,
        daysRemaining: Long = 0L,
        upcomingYears: Int = 1
    ): String {
        val safeName = partnerName.trim().ifBlank { "mi amor" }
        val safeDays = daysTogether.coerceAtLeast(1L)
        val raw = template
            .replace("{nombre}", safeName, ignoreCase = true)
            .replace("{dias}", safeDays.toString(), ignoreCase = true)
            .replace("{faltan}", daysRemaining.coerceAtLeast(0L).toString(), ignoreCase = true)
            .replace("{años}", upcomingYears.coerceAtLeast(1).toString(), ignoreCase = true)
            .replace("{anos}", upcomingYears.coerceAtLeast(1).toString(), ignoreCase = true)
        return if (safeDays == 1L) {
            raw.replace(Regex("\\b1\\s+días\\b", RegexOption.IGNORE_CASE), "1 día")
        } else {
            raw
        }
    }

    fun buildDailyNotificationContent(
        config: CustomRemindersConfig,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<String, String> {
        val daysTogether = if (config.anniversaryDateMillis > 0L) {
            CalendarDateHelper.daysTogether(config.anniversaryDateMillis, nowMillis)
        } else {
            1L
        }
        val partnerName = config.partnerDisplayName.trim().ifBlank { "mi amor" }
        val titleRaw = config.dailyTitle.trim().ifBlank { "💌 Mensaje diario · Amor Diario" }
        val bodyRaw = config.dailyMessage.trim().ifBlank {
            val pool = CoupleContentRepository.allMessages
            val dayIdx = ((nowMillis / 86_400_000L).toInt()).let { ((it % pool.size) + pool.size) % pool.size }
            pool.getOrNull(dayIdx)?.text ?: "Un detalle bonito para ti hoy, {nombre}."
        }
        val title = formatTemplate(titleRaw, partnerName, daysTogether).take(80)
        val body = formatTemplate(bodyRaw, partnerName, daysTogether).take(260)
        return title to body
    }

    fun buildAnniversaryNotificationContent(
        config: CustomRemindersConfig,
        nowMillis: Long = System.currentTimeMillis(),
        forcePreview: Boolean = false
    ): Triple<String, String, String>? {
        val annivMs = config.anniversaryDateMillis
        if (annivMs <= 0L && !forcePreview) return null
        val info = if (annivMs > 0L) {
            CalendarDateHelper.computeAnniversaryCountdown(annivMs, nowMillis)
        } else {
            null
        }
        if (!forcePreview && info == null) return null

        val daysLeft = info?.daysRemaining ?: config.anniversaryDaysBefore.toLong()
        val upcomingYear = info?.upcomingYearNumber ?: 1
        val isToday = info?.isToday ?: (daysLeft == 0L)
        val daysTogether = if (annivMs > 0L) CalendarDateHelper.daysTogether(annivMs, nowMillis) else 1L

        val shouldFire = forcePreview || isToday || (config.anniversaryDaysBefore > 0 && daysLeft == config.anniversaryDaysBefore.toLong())
        if (!shouldFire) return null

        val partnerName = config.partnerDisplayName.trim().ifBlank { "mi amor" }
        val title = when {
            isToday -> "🎉 ¡Feliz aniversario #$upcomingYear!"
            daysLeft == 1L -> "💍 ¡Mañana es su aniversario #$upcomingYear!"
            else -> "💍 Faltan $daysLeft días para su aniversario"
        }
        val defaultBody = when {
            isToday -> "¡Hoy celebran {años} año(s) y {dias} días juntos, {nombre}! 💖"
            daysLeft == 1L -> "Mañana cumplen {años} año(s) juntos. Prepara un detalle especial para {nombre}."
            else -> "En {faltan} días cumplen {años} año(s) juntos con {nombre}. ¡Un recuerdo inolvidable se acerca!"
        }
        val bodyTemplate = config.anniversaryMessage.trim().ifBlank { defaultBody }
        val body = formatTemplate(
            template = bodyTemplate,
            partnerName = partnerName,
            daysTogether = daysTogether,
            daysRemaining = daysLeft,
            upcomingYears = upcomingYear
        ).take(260)
        val dedupeKey = "${todayDayKey(nowMillis)}:$daysLeft"
        return Triple(title, body, dedupeKey)
    }
}

object CustomReminderScheduler {
    private const val TAG = "CustomReminderSched"
    private const val WORK_DAILY_MSG = "amor_custom_daily_msg_work"
    private const val WORK_ANNIVERSARY = "amor_custom_anniversary_work"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun ensureScheduled(context: Context) {
        val appCtx = context.applicationContext
        scope.launch {
            runCatching {
                val prefs = LovePreferences(appCtx)
                val cfg = prefs.customRemindersFlow.first()
                syncSchedules(appCtx, cfg)
            }.onFailure { err ->
                Log.w(TAG, "ensureScheduled skipped: ${err.message}")
            }
        }
    }

    fun syncSchedules(context: Context, config: CustomRemindersConfig) {
        val appCtx = context.applicationContext
        val wm = runCatching { WorkManager.getInstance(appCtx) }.getOrNull() ?: return

        if (config.dailyEnabled) {
            val delayMs = CustomReminderFormatter.computeDelayMillisToNextTime(config.dailyHour, config.dailyMinute)
            val request = OneTimeWorkRequestBuilder<DailyMessageReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .build()
            wm.enqueueUniqueWork(WORK_DAILY_MSG, ExistingWorkPolicy.REPLACE, request)
        } else {
            wm.cancelUniqueWork(WORK_DAILY_MSG)
        }

        if (config.anniversaryEnabled) {
            val delayMs = CustomReminderFormatter.computeDelayMillisToNextTime(config.anniversaryHour, config.anniversaryMinute)
            val request = OneTimeWorkRequestBuilder<AnniversaryReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .build()
            wm.enqueueUniqueWork(WORK_ANNIVERSARY, ExistingWorkPolicy.REPLACE, request)
        } else {
            wm.cancelUniqueWork(WORK_ANNIVERSARY)
        }
    }
}

class DailyMessageReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val prefs = LovePreferences(applicationContext)
        val cfg = prefs.customRemindersFlow.first()
        val audio = prefs.readAudioSnapshot()
        val today = CustomReminderFormatter.todayDayKey()

        if (cfg.dailyEnabled && audio.notificationsEnabled && !audio.quietModeEnabled && cfg.dailyLastSentDayKey != today) {
            val (title, body) = CustomReminderFormatter.buildDailyNotificationContent(cfg)
            val manager = LoveNotificationManager(applicationContext).apply {
                syncAudioPreferences(
                    soundsEnabled = audio.notificationSoundsEnabled,
                    vibEnabled = audio.vibrationEnabled,
                    quietMode = audio.quietModeEnabled
                )
            }
            manager.showCustomDailyNotification(title, body)
            prefs.markDailyReminderSent(today)
        }

        // Schedule next day's reminder cleanly
        if (cfg.dailyEnabled) {
            CustomReminderScheduler.syncSchedules(applicationContext, cfg)
        }
        return Result.success()
    }
}

class AnniversaryReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val prefs = LovePreferences(applicationContext)
        val cfg = prefs.customRemindersFlow.first()
        val audio = prefs.readAudioSnapshot()

        if (cfg.anniversaryEnabled && audio.notificationsEnabled && !audio.quietModeEnabled) {
            val payload = CustomReminderFormatter.buildAnniversaryNotificationContent(cfg)
            if (payload != null && cfg.anniversaryLastSentKey != payload.third) {
                val manager = LoveNotificationManager(applicationContext).apply {
                    syncAudioPreferences(
                        soundsEnabled = audio.notificationSoundsEnabled,
                        vibEnabled = audio.vibrationEnabled,
                        quietMode = audio.quietModeEnabled
                    )
                }
                manager.showAnniversaryReminderNotification(payload.first, payload.second)
                prefs.markAnniversaryReminderSent(payload.third)
            }
        }

        // Schedule next day's anniversary check cleanly
        if (cfg.anniversaryEnabled) {
            CustomReminderScheduler.syncSchedules(applicationContext, cfg)
        }
        return Result.success()
    }
}
