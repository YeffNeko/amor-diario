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
    val appVersion: String = "7.3.G",
    val bondMode: String = "couple",
    val mySleepSummary: String = "",
    val partnerSleepSummary: String = "",
    val sleepSourceLabel: String = ""
) {
    fun recentMessageLines(): List<String> =
        recentMessagesCompact
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotBlank() }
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
            appVersion = prefs.getString(KEY_APP_VERSION, "7.3.G") ?: "7.3.G",
            bondMode = prefs.getString(KEY_BOND_MODE, "couple") ?: "couple",
            mySleepSummary = prefs.getString(KEY_MY_SLEEP, "") ?: "",
            partnerSleepSummary = prefs.getString(KEY_PARTNER_SLEEP, "") ?: "",
            sleepSourceLabel = prefs.getString(KEY_SLEEP_SOURCE, "") ?: ""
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
        val current = load(context)
        save(
            context,
            current.copy(tileHeartbeatAtMillis = System.currentTimeMillis())
        )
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
        val existing = _snapshot.value
        val fallbackLoc = map.getLong("locationUpdatedAtMillis", 0L)
        save(
            context = context.applicationContext,
            snapshot = WearCoupleSnapshot(
                coupleTitle = map.getString("coupleTitle", "Amor Diario"),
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
                tileHeartbeatAtMillis = existing.tileHeartbeatAtMillis,
                partnerPresenceLabel = map.getString("partnerPresenceLabel", "Conectados"),
                dailyQuestionText = map.getString("dailyQuestionText", ""),
                myQuestionAnswered = map.getBoolean("myQuestionAnswered", false),
                partnerQuestionAnswered = map.getBoolean("partnerQuestionAnswered", false),
                recentMessagesCompact = map.getString("recentMessagesCompact", ""),
                appVersion = map.getString("appVersion", "7.3.G"),
                bondMode = map.getString("bondMode", "couple"),
                mySleepSummary = map.getString("mySleepSummary", ""),
                partnerSleepSummary = map.getString("partnerSleepSummary", ""),
                sleepSourceLabel = map.getString("sleepSourceLabel", "")
            )
        )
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
}
