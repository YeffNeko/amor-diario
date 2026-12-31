package com.example.amordiario.wear

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.example.amordiario.wear.tiles.LiveDistanceTileService
import com.example.amordiario.wear.tiles.QuickConnectTileService
import com.example.amordiario.wear.watchface.AmorCoupleComplicationService
import com.google.android.gms.wearable.DataMap
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.charset.StandardCharsets

data class WearCoupleSnapshot(
    val coupleTitle: String = "Amor Diario",
    val daysTogether: Long = 1L,
    val daysToReunion: Long = 0L,
    val partnerMood: String = "💌 Pensando en ti",
    val myMood: String = "🥰 Feliz contigo",
    val quickNote: String = "Abre Amor Diario en tu teléfono para sincronizar",
    val petSummary: String = "🐾 Mascota compartida",
    val themeKey: String = "rose_classic",
    val updatedAtMillis: Long = 0L,
    val whisperTitle: String = "",
    val whisperAudioBase64: String = "",
    val whisperDurationSec: Long = 0L,
    val distanceKm: Double = -1.0,
    val selfCity: String = "",
    val partnerCity: String = "",
    val locationUpdatedAtMillis: Long = 0L,
    val selfLocationUpdatedAtMillis: Long = 0L,
    val partnerLocationUpdatedAtMillis: Long = 0L,
    val partnerStatusUpdatedAtMillis: Long = 0L,
    val tileHeartbeatAtMillis: Long = 0L,
    val partnerPresenceLabel: String = "Conectados",
    val dailyQuestionText: String = "",
    val myQuestionAnswered: Boolean = false,
    val partnerQuestionAnswered: Boolean = false,
    val recentMessagesCompact: String = "",
    val appVersion: String = "9.5",
    val bondMode: String = "couple",
    val mySleepSummary: String = "",
    val partnerSleepSummary: String = "",
    val sleepSourceLabel: String = "",
    val sharedStreak: Long = 0L,
    val lastAffectionSentAtMillis: Long = 0L,
    val lastSyncRequestedAtMillis: Long = 0L,
    val thinkingText: String = "",
    val thinkingExpiresAtMillis: Long = 0L,
    val myThinkingText: String = "",
    val myThinkingExpiresAtMillis: Long = 0L,
    val wildcardAnsweredCount: Int = 0,
    val weeklyGoalDone: Int = 0,
    val weeklyGoalTarget: Int = 14,
    val weeklyActiveDays: Int = 0,
    val windDownActive: Boolean = false,
    val lastPairedCoupleId: String = "",
    val lastPairStatus: String = ""
) {
    val isPairLinked: Boolean
        get() = lastPairedCoupleId.isNotBlank()
    fun recentMessageLines(): List<String> =
        recentMessagesCompact
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotBlank() }

    fun activePartnerThinkingText(nowMillis: Long = System.currentTimeMillis()): String =
        if (thinkingText.isNotBlank() && thinkingExpiresAtMillis > nowMillis) {
            thinkingText.trim()
        } else {
            ""
        }

    fun activeMyThinkingText(nowMillis: Long = System.currentTimeMillis()): String =
        if (myThinkingText.isNotBlank() && myThinkingExpiresAtMillis > nowMillis) {
            myThinkingText.trim()
        } else {
            ""
        }
}

object WearStateStore {
    private const val PREFS_NAME = "amor_wear_prefs"
    private const val KEY_COUPLE_TITLE = "couple_title"
    private const val KEY_DAYS_TOGETHER = "days_together"
    private const val KEY_DAYS_REUNION = "days_reunion"
    private const val KEY_PARTNER_MOOD = "partner_mood"
    private const val KEY_MY_MOOD = "my_mood"
    private const val KEY_QUICK_NOTE = "quick_note"
    private const val KEY_PET_SUMMARY = "pet_summary"
    private const val KEY_THEME_KEY = "theme_key"
    private const val KEY_UPDATED_AT = "updated_at"
    private const val KEY_WHISPER_TITLE = "whisper_title"
    private const val KEY_WHISPER_AUDIO = "whisper_audio"
    private const val KEY_WHISPER_DUR = "whisper_dur"
    private const val KEY_DISTANCE_KM = "distance_km"
    private const val KEY_SELF_CITY = "self_city"
    private const val KEY_PARTNER_CITY = "partner_city"
    private const val KEY_LOC_UPDATED = "loc_updated"
    private const val KEY_SELF_LOC_UPDATED = "self_loc_updated"
    private const val KEY_PARTNER_LOC_UPDATED = "partner_loc_updated"
    private const val KEY_PARTNER_STATUS_UPDATED = "partner_status_updated"
    private const val KEY_TILE_HEARTBEAT_AT = "tile_heartbeat_at"
    private const val KEY_PARTNER_PRESENCE = "partner_presence"
    private const val KEY_DAILY_QUESTION = "daily_question"
    private const val KEY_MY_Q_ANSWERED = "my_q_answered"
    private const val KEY_PARTNER_Q_ANSWERED = "partner_q_answered"
    private const val KEY_RECENT_MSGS = "recent_msgs"
    private const val KEY_APP_VERSION = "app_version"
    private const val KEY_BOND_MODE = "bond_mode"
    private const val KEY_MY_SLEEP = "my_sleep"
    private const val KEY_PARTNER_SLEEP = "partner_sleep"
    private const val KEY_SLEEP_SOURCE = "sleep_source"
    private const val KEY_SHARED_STREAK = "shared_streak"
    private const val KEY_LAST_AFFECTION_AT = "last_affection_at"
    private const val KEY_LAST_SYNC_REQUESTED_AT = "last_sync_requested_at"
    private const val KEY_THINKING_TEXT = "thinking_text"
    private const val KEY_THINKING_EXPIRES_AT = "thinking_expires_at"
    private const val KEY_MY_THINKING_TEXT = "my_thinking_text"
    private const val KEY_MY_THINKING_EXPIRES_AT = "my_thinking_expires_at"
    private const val KEY_WILDCARD_ANSWERED_COUNT = "wildcard_answered_count"
    private const val KEY_WEEKLY_GOAL_DONE = "weekly_goal_done"
    private const val KEY_WEEKLY_GOAL_TARGET = "weekly_goal_target"
    private const val KEY_WEEKLY_ACTIVE_DAYS = "weekly_active_days"
    private const val KEY_WIND_DOWN_ACTIVE = "wind_down_active"
    private const val KEY_LAST_PAIR_COUPLE_ID = "last_pair_couple_id"
    private const val KEY_LAST_PAIR_STATUS = "last_pair_status"
    private const val KEY_LAST_NOTIFIED_LINK_COUPLE_ID = "last_notified_link_couple_id"

    private val _snapshot = MutableStateFlow(WearCoupleSnapshot())
    val snapshot = _snapshot.asStateFlow()

    fun load(context: Context): WearCoupleSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawDist = prefs.getString(KEY_DISTANCE_KM, "-1.0")?.toDoubleOrNull() ?: -1.0
        val loaded = WearCoupleSnapshot(
            coupleTitle = prefs.getString(KEY_COUPLE_TITLE, "Amor Diario") ?: "Amor Diario",
            daysTogether = prefs.getLong(KEY_DAYS_TOGETHER, 1L),
            daysToReunion = prefs.getLong(KEY_DAYS_REUNION, 0L),
            partnerMood = prefs.getString(KEY_PARTNER_MOOD, "💌 Pensando en ti") ?: "💌 Pensando en ti",
            myMood = prefs.getString(KEY_MY_MOOD, "🥰 Feliz contigo") ?: "🥰 Feliz contigo",
            quickNote = prefs.getString(KEY_QUICK_NOTE, "Sincroniza desde tu teléfono 📱") ?: "Sincroniza desde tu teléfono 📱",
            petSummary = prefs.getString(KEY_PET_SUMMARY, "🐾 Mascota compartida") ?: "🐾 Mascota compartida",
            themeKey = prefs.getString(KEY_THEME_KEY, "rose_classic") ?: "rose_classic",
            updatedAtMillis = prefs.getLong(KEY_UPDATED_AT, 0L),
            whisperTitle = prefs.getString(KEY_WHISPER_TITLE, "") ?: "",
            whisperAudioBase64 = prefs.getString(KEY_WHISPER_AUDIO, "") ?: "",
            whisperDurationSec = prefs.getLong(KEY_WHISPER_DUR, 0L),
            distanceKm = rawDist,
            selfCity = prefs.getString(KEY_SELF_CITY, "") ?: "",
            partnerCity = prefs.getString(KEY_PARTNER_CITY, "") ?: "",
            locationUpdatedAtMillis = prefs.getLong(KEY_LOC_UPDATED, 0L),
            selfLocationUpdatedAtMillis = prefs.getLong(KEY_SELF_LOC_UPDATED, 0L),
            partnerLocationUpdatedAtMillis = prefs.getLong(KEY_PARTNER_LOC_UPDATED, 0L),
            partnerStatusUpdatedAtMillis = prefs.getLong(KEY_PARTNER_STATUS_UPDATED, 0L),
            tileHeartbeatAtMillis = prefs.getLong(KEY_TILE_HEARTBEAT_AT, 0L),
            partnerPresenceLabel = prefs.getString(KEY_PARTNER_PRESENCE, "Conectados") ?: "Conectados",
            dailyQuestionText = prefs.getString(KEY_DAILY_QUESTION, "") ?: "",
            myQuestionAnswered = prefs.getBoolean(KEY_MY_Q_ANSWERED, false),
            partnerQuestionAnswered = prefs.getBoolean(KEY_PARTNER_Q_ANSWERED, false),
            recentMessagesCompact = prefs.getString(KEY_RECENT_MSGS, "") ?: "",
            appVersion = prefs.getString(KEY_APP_VERSION, "9.5") ?: "9.5",
            bondMode = prefs.getString(KEY_BOND_MODE, "couple") ?: "couple",
            mySleepSummary = prefs.getString(KEY_MY_SLEEP, "") ?: "",
            partnerSleepSummary = prefs.getString(KEY_PARTNER_SLEEP, "") ?: "",
            sleepSourceLabel = prefs.getString(KEY_SLEEP_SOURCE, "") ?: "",
            sharedStreak = prefs.getLong(KEY_SHARED_STREAK, 0L),
            lastAffectionSentAtMillis = prefs.getLong(KEY_LAST_AFFECTION_AT, 0L),
            lastSyncRequestedAtMillis = prefs.getLong(KEY_LAST_SYNC_REQUESTED_AT, 0L),
            thinkingText = prefs.getString(KEY_THINKING_TEXT, "") ?: "",
            thinkingExpiresAtMillis = prefs.getLong(KEY_THINKING_EXPIRES_AT, 0L),
            myThinkingText = prefs.getString(KEY_MY_THINKING_TEXT, "") ?: "",
            myThinkingExpiresAtMillis = prefs.getLong(KEY_MY_THINKING_EXPIRES_AT, 0L),
            wildcardAnsweredCount = prefs.getInt(KEY_WILDCARD_ANSWERED_COUNT, 0),
            weeklyGoalDone = prefs.getInt(KEY_WEEKLY_GOAL_DONE, 0),
            weeklyGoalTarget = prefs.getInt(KEY_WEEKLY_GOAL_TARGET, 14),
            weeklyActiveDays = prefs.getInt(KEY_WEEKLY_ACTIVE_DAYS, 0),
            windDownActive = prefs.getBoolean(KEY_WIND_DOWN_ACTIVE, false),
            lastPairedCoupleId = prefs.getString(KEY_LAST_PAIR_COUPLE_ID, "") ?: "",
            lastPairStatus = prefs.getString(KEY_LAST_PAIR_STATUS, "") ?: ""
        )
        _snapshot.value = loaded
        return loaded
    }

    fun save(context: Context, snapshot: WearCoupleSnapshot) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_COUPLE_TITLE, snapshot.coupleTitle)
            .putLong(KEY_DAYS_TOGETHER, snapshot.daysTogether)
            .putLong(KEY_DAYS_REUNION, snapshot.daysToReunion)
            .putString(KEY_PARTNER_MOOD, snapshot.partnerMood)
            .putString(KEY_MY_MOOD, snapshot.myMood)
            .putString(KEY_QUICK_NOTE, snapshot.quickNote)
            .putString(KEY_PET_SUMMARY, snapshot.petSummary)
            .putString(KEY_THEME_KEY, snapshot.themeKey)
            .putLong(KEY_UPDATED_AT, snapshot.updatedAtMillis)
            .putString(KEY_WHISPER_TITLE, snapshot.whisperTitle)
            .putString(KEY_WHISPER_AUDIO, snapshot.whisperAudioBase64)
            .putLong(KEY_WHISPER_DUR, snapshot.whisperDurationSec)
            .putString(KEY_DISTANCE_KM, snapshot.distanceKm.toString())
            .putString(KEY_SELF_CITY, snapshot.selfCity)
            .putString(KEY_PARTNER_CITY, snapshot.partnerCity)
            .putLong(KEY_LOC_UPDATED, snapshot.locationUpdatedAtMillis)
            .putLong(KEY_SELF_LOC_UPDATED, snapshot.selfLocationUpdatedAtMillis)
            .putLong(KEY_PARTNER_LOC_UPDATED, snapshot.partnerLocationUpdatedAtMillis)
            .putLong(KEY_PARTNER_STATUS_UPDATED, snapshot.partnerStatusUpdatedAtMillis)
            .putLong(KEY_TILE_HEARTBEAT_AT, snapshot.tileHeartbeatAtMillis)
            .putString(KEY_PARTNER_PRESENCE, snapshot.partnerPresenceLabel)
            .putString(KEY_DAILY_QUESTION, snapshot.dailyQuestionText)
            .putBoolean(KEY_MY_Q_ANSWERED, snapshot.myQuestionAnswered)
            .putBoolean(KEY_PARTNER_Q_ANSWERED, snapshot.partnerQuestionAnswered)
            .putString(KEY_RECENT_MSGS, snapshot.recentMessagesCompact)
            .putString(KEY_APP_VERSION, snapshot.appVersion)
            .putString(KEY_BOND_MODE, snapshot.bondMode)
            .putString(KEY_MY_SLEEP, snapshot.mySleepSummary)
            .putString(KEY_PARTNER_SLEEP, snapshot.partnerSleepSummary)
            .putString(KEY_SLEEP_SOURCE, snapshot.sleepSourceLabel)
            .putLong(KEY_SHARED_STREAK, snapshot.sharedStreak)
            .putLong(KEY_LAST_AFFECTION_AT, snapshot.lastAffectionSentAtMillis)
            .putLong(KEY_LAST_SYNC_REQUESTED_AT, snapshot.lastSyncRequestedAtMillis)
            .putString(KEY_THINKING_TEXT, snapshot.thinkingText)
            .putLong(KEY_THINKING_EXPIRES_AT, snapshot.thinkingExpiresAtMillis)
            .putString(KEY_MY_THINKING_TEXT, snapshot.myThinkingText)
            .putLong(KEY_MY_THINKING_EXPIRES_AT, snapshot.myThinkingExpiresAtMillis)
            .putInt(KEY_WILDCARD_ANSWERED_COUNT, snapshot.wildcardAnsweredCount)
            .putInt(KEY_WEEKLY_GOAL_DONE, snapshot.weeklyGoalDone)
            .putInt(KEY_WEEKLY_GOAL_TARGET, snapshot.weeklyGoalTarget)
            .putInt(KEY_WEEKLY_ACTIVE_DAYS, snapshot.weeklyActiveDays)
            .putBoolean(KEY_WIND_DOWN_ACTIVE, snapshot.windDownActive)
            .putString(KEY_LAST_PAIR_COUPLE_ID, snapshot.lastPairedCoupleId)
            .putString(KEY_LAST_PAIR_STATUS, snapshot.lastPairStatus)
            .apply()
        _snapshot.value = snapshot
        requestTileRefresh(appCtx)
        requestComplicationRefresh(appCtx)
    }

    fun requestTileRefresh(context: Context) {
        val appCtx = context.applicationContext
        try {
            val updater = TileService.getUpdater(appCtx)
            updater.requestUpdate(LiveDistanceTileService::class.java)
            updater.requestUpdate(QuickConnectTileService::class.java)
        } catch (_: Throwable) {
            // Safe ignore when Tiles host is unavailable
        }
    }

    fun requestComplicationRefresh(context: Context) {
        val appCtx = context.applicationContext
        try {
            ComplicationDataSourceUpdateRequester
                .create(
                    context = appCtx,
                    complicationDataSourceComponent = ComponentName(
                        appCtx,
                        AmorCoupleComplicationService::class.java
                    )
                )
                .requestUpdateAll()
        } catch (_: Throwable) {
            // Safe ignore if watch face complication host is unavailable
        }
    }

    fun recordTileHeartbeat(context: Context) {
        val now = System.currentTimeMillis()
        val current = load(context)
        save(
            context,
            current.copy(
                tileHeartbeatAtMillis = now,
                lastAffectionSentAtMillis = now
            )
        )
    }

    fun sendQuickAffection(
        context: Context,
        label: String = "Toque de cariño desde el reloj",
        onResult: (Boolean) -> Unit = {}
    ) {
        val appCtx = context.applicationContext
        runCatching { recordTileHeartbeat(appCtx) }
        sendActionToPhone(
            context = appCtx,
            type = "affection",
            emojiOrValue = "💖",
            label = label,
            onResult = onResult
        )
    }

    fun requestInstantSync(
        context: Context,
        onResult: (Boolean) -> Unit = {}
    ) {
        val appCtx = context.applicationContext
        val now = System.currentTimeMillis()
        runCatching {
            val current = load(appCtx)
            save(appCtx, current.copy(lastSyncRequestedAtMillis = now))
        }
        syncFromDataLayer(appCtx)
        sendActionToPhone(
            context = appCtx,
            type = "sync_now",
            emojiOrValue = "🔄",
            label = "InstantSync",
            onResult = onResult
        )
    }

    fun sendThinkingOfYou(
        context: Context,
        emoji: String = "💭",
        label: String,
        durationHours: Long = 4L,
        onResult: (Boolean) -> Unit = {}
    ) {
        val appCtx = context.applicationContext
        val now = System.currentTimeMillis()
        val expiresAt = now + durationHours.coerceIn(1L, 24L) * 3_600_000L
        runCatching {
            val current = load(appCtx)
            save(
                appCtx,
                current.copy(
                    myThinkingText = "$emoji ${label.trim()}".trim(),
                    myThinkingExpiresAtMillis = expiresAt,
                    updatedAtMillis = now
                )
            )
        }
        sendActionToPhone(
            context = appCtx,
            type = "thinking",
            emojiOrValue = emoji,
            label = label,
            onResult = onResult
        )
    }

    fun formatThinkingRemaining(
        context: Context,
        expiresAtMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val diffMs = (expiresAtMillis - nowMillis).coerceAtLeast(0L)
        val totalMins = ((diffMs + 59_999L) / 60_000L).coerceAtLeast(1L)
        val hours = totalMins / 60L
        val mins = totalMins % 60L
        return if (hours > 0L) {
            context.getString(R.string.wear_thinking_expires_hm_fmt, hours, mins)
        } else {
            context.getString(R.string.wear_thinking_expires_m_fmt, totalMins)
        }
    }

    fun formatRelativeTime(context: Context, timestampMillis: Long): String {
        if (timestampMillis <= 0L) return context.getString(R.string.wear_time_no_update)
        val diffMs = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
        val mins = diffMs / 60_000L
        return when {
            mins < 1L -> context.getString(R.string.wear_time_just_now)
            mins == 1L -> context.getString(R.string.wear_time_min_one)
            mins < 60L -> context.getString(R.string.wear_time_mins_fmt, mins)
            mins < 24L * 60L -> {
                val hours = mins / 60L
                if (hours == 1L) context.getString(R.string.wear_time_hour_one)
                else context.getString(R.string.wear_time_hours_fmt, hours)
            }
            else -> {
                val days = mins / (24L * 60L)
                if (days == 1L) context.getString(R.string.wear_time_day_one)
                else context.getString(R.string.wear_time_days_fmt, days)
            }
        }
    }

    fun formatRelativeTimeEs(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return "Sin actualizar"
        val diffMs = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
        val mins = diffMs / 60_000L
        return when {
            mins < 1L -> "Justo ahora"
            mins == 1L -> "Hace 1 min"
            mins < 60L -> "Hace $mins min"
            mins < 24L * 60L -> {
                val hours = mins / 60L
                if (hours == 1L) "Hace 1 h" else "Hace $hours h"
            }
            else -> {
                val days = mins / (24L * 60L)
                if (days == 1L) "Hace 1 día" else "Hace $days días"
            }
        }
    }

    fun applyDataMap(context: Context, map: DataMap) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val persistedCoupleId = (prefs.getString(KEY_LAST_PAIR_COUPLE_ID, "") ?: "").trim()
        val lastNotifiedCoupleId = (prefs.getString(KEY_LAST_NOTIFIED_LINK_COUPLE_ID, "") ?: "").trim()
        val existing = _snapshot.value.let {
            if (it.lastPairedCoupleId.isBlank() && persistedCoupleId.isNotBlank()) {
                it.copy(lastPairedCoupleId = persistedCoupleId)
            } else {
                it
            }
        }
        val hasCoupleIdKey = map.containsKey("coupleId")
        val incomingCoupleId = map.getString("coupleId", "").trim()
        val isResetPayload = map.getBoolean("reset", false)
        val roomUnlinked = hasCoupleIdKey && incomingCoupleId.isBlank()
        if (isResetPayload || roomUnlinked) {
            resetAllState(appCtx)
            return
        }
        val roomSwitched = incomingCoupleId.isNotBlank() &&
            persistedCoupleId.isNotBlank() &&
            persistedCoupleId != incomingCoupleId
        if (roomSwitched) {
            WearMediaCache.clear()
        }
        val shouldNotifyLink = WearLinkNotificationHelper.shouldNotifyRoomLink(
            previousCoupleId = persistedCoupleId,
            lastNotifiedCoupleId = lastNotifiedCoupleId,
            incomingCoupleId = incomingCoupleId,
            hasCoupleIdKey = hasCoupleIdKey
        )
        val resolvedCoupleId = if (hasCoupleIdKey) incomingCoupleId else persistedCoupleId
        val resolvedTitle = map.getString("coupleTitle", "Amor Diario")
        val fallbackLoc = map.getLong("locationUpdatedAtMillis", 0L)
        save(
            context = appCtx,
            snapshot = WearCoupleSnapshot(
                coupleTitle = resolvedTitle,
                daysTogether = map.getLong("daysTogether", 1L),
                daysToReunion = map.getLong("daysToReunion", 0L),
                partnerMood = map.getString("partnerMood", "💌 Conectados"),
                myMood = map.getString("myMood", "🥰 Feliz"),
                quickNote = map.getString("quickNote", "Pensando en ti 💖"),
                petSummary = map.getString("petSummary", "🐾 Mascota"),
                themeKey = map.getString("themeKey", "rose_classic"),
                updatedAtMillis = map.getLong("updatedAt", System.currentTimeMillis()),
                whisperTitle = map.getString("whisperTitle", ""),
                whisperAudioBase64 = map.getString("whisperAudioBase64", ""),
                whisperDurationSec = map.getLong("whisperDurationSec", 0L),
                distanceKm = map.getDouble("distanceKm", -1.0),
                selfCity = map.getString("selfCity", ""),
                partnerCity = map.getString("partnerCity", ""),
                locationUpdatedAtMillis = fallbackLoc,
                selfLocationUpdatedAtMillis = map.getLong("selfLocationUpdatedAtMillis", fallbackLoc),
                partnerLocationUpdatedAtMillis = map.getLong("partnerLocationUpdatedAtMillis", fallbackLoc),
                partnerStatusUpdatedAtMillis = map.getLong("partnerStatusUpdatedAtMillis", 0L),
                tileHeartbeatAtMillis = if (roomSwitched) 0L else existing.tileHeartbeatAtMillis,
                partnerPresenceLabel = map.getString("partnerPresenceLabel", "Conectados"),
                dailyQuestionText = map.getString("dailyQuestionText", ""),
                myQuestionAnswered = map.getBoolean("myQuestionAnswered", false),
                partnerQuestionAnswered = map.getBoolean("partnerQuestionAnswered", false),
                recentMessagesCompact = map.getString("recentMessagesCompact", ""),
                appVersion = map.getString("appVersion", "9.5"),
                bondMode = map.getString("bondMode", "couple"),
                mySleepSummary = map.getString("mySleepSummary", ""),
                partnerSleepSummary = map.getString("partnerSleepSummary", ""),
                sleepSourceLabel = map.getString("sleepSourceLabel", ""),
                sharedStreak = map.getLong("sharedStreak", if (roomSwitched) 0L else existing.sharedStreak),
                lastAffectionSentAtMillis = if (roomSwitched) 0L else existing.lastAffectionSentAtMillis,
                lastSyncRequestedAtMillis = if (roomSwitched) 0L else existing.lastSyncRequestedAtMillis,
                thinkingText = map.getString("thinkingText", ""),
                thinkingExpiresAtMillis = map.getLong("thinkingExpiresAtMillis", 0L),
                myThinkingText = map.getString("myThinkingText", ""),
                myThinkingExpiresAtMillis = map.getLong("myThinkingExpiresAtMillis", 0L),
                wildcardAnsweredCount = map.getInt("wildcardAnsweredCount", 0),
                weeklyGoalDone = map.getInt("weeklyGoalDone", 0),
                weeklyGoalTarget = map.getInt("weeklyGoalTarget", 14),
                weeklyActiveDays = map.getInt("weeklyActiveDays", 0),
                windDownActive = map.getBoolean("windDownActive", false),
                lastPairedCoupleId = resolvedCoupleId,
                lastPairStatus = if (roomSwitched) "" else existing.lastPairStatus
            )
        )
        if (shouldNotifyLink) {
            prefs.edit().putString(KEY_LAST_NOTIFIED_LINK_COUPLE_ID, incomingCoupleId).apply()
            WearLinkNotificationHelper.showRoomLinkedNotification(
                context = appCtx,
                coupleId = incomingCoupleId,
                coupleTitle = resolvedTitle
            )
        }
    }

    fun syncFromDataLayer(context: Context) {
        try {
            val appCtx = context.applicationContext
            Wearable.getDataClient(appCtx).dataItems
                .addOnSuccessListener { buffer ->
                    try {
                        for (item in buffer) {
                            if (item.uri.path == "/amor_summary") {
                                val dataMap = DataMapItem.fromDataItem(item).dataMap
                                applyDataMap(appCtx, dataMap)
                            }
                        }
                    } finally {
                        buffer.release()
                    }
                }
                .addOnFailureListener { err ->
                    Log.d("WearStateStore", "syncFromDataLayer failed: ${err.message}")
                }
        } catch (e: Throwable) {
            Log.d("WearStateStore", "Wearable DataClient unavailable: ${e.message}")
        }
    }

    fun updateLocalMyMood(context: Context, moodText: String) {
        val updated = _snapshot.value.copy(
            myMood = moodText,
            updatedAtMillis = System.currentTimeMillis()
        )
        save(context, updated)
    }

    fun sendActionToPhone(
        context: Context,
        type: String,
        emojiOrValue: String,
        label: String,
        onResult: (Boolean) -> Unit
    ) {
        try {
            val payload = "$type|$emojiOrValue|$label".toByteArray(StandardCharsets.UTF_8)
            val appCtx = context.applicationContext
            Wearable.getNodeClient(appCtx).connectedNodes
                .addOnSuccessListener { nodes ->
                    if (nodes.isEmpty()) {
                        onResult(false)
                        return@addOnSuccessListener
                    }
                    val messageClient = Wearable.getMessageClient(appCtx)
                    var sentAny = false
                    var remaining = nodes.size
                    nodes.forEach { node ->
                        messageClient.sendMessage(node.id, "/amor_wear_action", payload)
                            .addOnSuccessListener {
                                sentAny = true
                                remaining--
                                if (remaining == 0) onResult(sentAny)
                            }
                            .addOnFailureListener {
                                remaining--
                                if (remaining == 0) onResult(sentAny)
                            }
                    }
                }
                .addOnFailureListener { err ->
                    Log.d("WearStateStore", "connectedNodes error: ${err.message}")
                    onResult(false)
                }
        } catch (e: Throwable) {
            Log.d("WearStateStore", "Wearable API unavailable: ${e.message}")
            onResult(false)
        }
    }

    fun clearLocalPairLink(context: Context) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .remove(KEY_LAST_PAIR_COUPLE_ID)
            .remove(KEY_LAST_PAIR_STATUS)
            .remove(KEY_LAST_NOTIFIED_LINK_COUPLE_ID)
            .apply()
        WearMediaCache.clear()
        WearLinkNotificationHelper.cancelNotification(appCtx)
        _snapshot.value = _snapshot.value.copy(
            lastPairedCoupleId = "",
            lastPairStatus = ""
        )
        requestTileRefresh(appCtx)
        requestComplicationRefresh(appCtx)
    }

    fun deleteSummaryDataItem(context: Context) {
        try {
            val appCtx = context.applicationContext
            val dataClient = Wearable.getDataClient(appCtx)
            dataClient.dataItems
                .addOnSuccessListener { buffer ->
                    try {
                        for (item in buffer) {
                            if (item.uri.path == "/amor_summary") {
                                runCatching { dataClient.deleteDataItems(item.uri) }
                            }
                        }
                    } finally {
                        buffer.release()
                    }
                }
        } catch (_: Throwable) {
            // Safe ignore when Wearable DataClient is unavailable
        }
    }

    fun resetAllState(context: Context) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        WearMediaCache.clear()
        WearLinkNotificationHelper.cancelAllNotifications(appCtx)
        _snapshot.value = WearCoupleSnapshot()
        requestTileRefresh(appCtx)
        requestComplicationRefresh(appCtx)
    }
}
