package com.example.amordiario.wear

import android.content.Context
import android.util.Log
import com.example.amordiario.BuildConfig
import com.google.android.gms.tasks.Task
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class WearSummaryPayload(
    val coupleTitle: String,
    val daysTogether: Long,
    val daysToReunion: Long,
    val partnerMood: String,
    val myMood: String,
    val quickNote: String,
    val petSummary: String,
    val themeKey: String,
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
    val partnerPresenceLabel: String = "",
    val dailyQuestionText: String = "",
    val myQuestionAnswered: Boolean = false,
    val partnerQuestionAnswered: Boolean = false,
    val recentMessagesCompact: String = "",
    val appVersion: String = BuildConfig.VERSION_NAME,
    val bondMode: String = "couple",
    val mySleepSummary: String = "",
    val partnerSleepSummary: String = "",
    val sleepSourceLabel: String = "",
    val sharedStreak: Long = 0L,
    val thinkingText: String = "",
    val thinkingExpiresAtMillis: Long = 0L,
    val myThinkingText: String = "",
    val myThinkingExpiresAtMillis: Long = 0L,
    val wildcardAnsweredCount: Int = 0,
    val weeklyGoalDone: Int = 0,
    val weeklyGoalTarget: Int = 14,
    val weeklyActiveDays: Int = 0,
    val windDownActive: Boolean = false,
    val coupleId: String = ""
)

data class WearIncomingAction(
    val type: String,
    val emojiOrValue: String,
    val label: String
)

object WearActionBus {
    private val _actions = MutableSharedFlow<WearIncomingAction>(extraBufferCapacity = 16)
    val actions = _actions.asSharedFlow()

    fun hasSubscribers(): Boolean = _actions.subscriptionCount.value > 0

    fun emit(action: WearIncomingAction) {
        _actions.tryEmit(action)
    }
}

object PhoneWearSyncManager {
    private const val TAG = "PhoneWearSync"
    const val PATH_SUMMARY = "/amor_summary"
    const val PATH_WEAR_ACTION = "/amor_wear_action"

    suspend fun pushSummaryToWatch(context: Context, payload: WearSummaryPayload): Boolean {
        return try {
            val request = PutDataMapRequest.create(PATH_SUMMARY).apply {
                dataMap.putString("coupleTitle", payload.coupleTitle)
                dataMap.putLong("daysTogether", payload.daysTogether)
                dataMap.putLong("daysToReunion", payload.daysToReunion)
                dataMap.putString("partnerMood", payload.partnerMood)
                dataMap.putString("myMood", payload.myMood)
                dataMap.putString("quickNote", payload.quickNote)
                dataMap.putString("petSummary", payload.petSummary)
                dataMap.putString("themeKey", payload.themeKey)
                dataMap.putString("whisperTitle", payload.whisperTitle)
                dataMap.putString("whisperAudioBase64", payload.whisperAudioBase64)
                dataMap.putLong("whisperDurationSec", payload.whisperDurationSec)
                dataMap.putDouble("distanceKm", payload.distanceKm)
                dataMap.putString("selfCity", payload.selfCity)
                dataMap.putString("partnerCity", payload.partnerCity)
                dataMap.putLong("locationUpdatedAtMillis", payload.locationUpdatedAtMillis)
                dataMap.putLong("selfLocationUpdatedAtMillis", payload.selfLocationUpdatedAtMillis)
                dataMap.putLong("partnerLocationUpdatedAtMillis", payload.partnerLocationUpdatedAtMillis)
                dataMap.putLong("partnerStatusUpdatedAtMillis", payload.partnerStatusUpdatedAtMillis)
                dataMap.putString("partnerPresenceLabel", payload.partnerPresenceLabel)
                dataMap.putString("dailyQuestionText", payload.dailyQuestionText)
                dataMap.putBoolean("myQuestionAnswered", payload.myQuestionAnswered)
                dataMap.putBoolean("partnerQuestionAnswered", payload.partnerQuestionAnswered)
                dataMap.putString("recentMessagesCompact", payload.recentMessagesCompact)
                dataMap.putString("appVersion", payload.appVersion)
                dataMap.putString("bondMode", payload.bondMode)
                dataMap.putString("mySleepSummary", payload.mySleepSummary)
                dataMap.putString("partnerSleepSummary", payload.partnerSleepSummary)
                dataMap.putString("sleepSourceLabel", payload.sleepSourceLabel)
                dataMap.putLong("sharedStreak", payload.sharedStreak)
                dataMap.putString("thinkingText", payload.thinkingText)
                dataMap.putLong("thinkingExpiresAtMillis", payload.thinkingExpiresAtMillis)
                dataMap.putString("myThinkingText", payload.myThinkingText)
                dataMap.putLong("myThinkingExpiresAtMillis", payload.myThinkingExpiresAtMillis)
                dataMap.putInt("wildcardAnsweredCount", payload.wildcardAnsweredCount)
                dataMap.putInt("weeklyGoalDone", payload.weeklyGoalDone)
                dataMap.putInt("weeklyGoalTarget", payload.weeklyGoalTarget)
                dataMap.putInt("weeklyActiveDays", payload.weeklyActiveDays)
                dataMap.putBoolean("windDownActive", payload.windDownActive)
                dataMap.putString("coupleId", payload.coupleId.trim())
                dataMap.putLong("updatedAt", System.currentTimeMillis())
            }.asPutDataRequest().setUrgent()

            val appCtx = context.applicationContext
            val dataClient = Wearable.getDataClient(appCtx)
            val saved = awaitTaskBoolean(dataClient.putDataItem(request))
            if (saved) {
                pingConnectedWatchNodes(appCtx)
            }
            saved
        } catch (e: Throwable) {
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "Wear OS sync skipped (Wear API unavailable): ${e.message}")
            }
            false
        }
    }

    suspend fun checkConnectedWatchNodes(context: Context): Int {
        return try {
            val appCtx = context.applicationContext
            suspendCancellableCoroutine { cont ->
                Wearable.getNodeClient(appCtx).connectedNodes
                    .addOnSuccessListener { nodes ->
                        if (cont.isActive) cont.resume(nodes.size)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(0)
                    }
            }
        } catch (_: Throwable) {
            0
        }
    }

    suspend fun sendWatchUnlink(context: Context, message: String = "Desvinculado desde el teléfono."): Boolean {
        return try {
            val cleanMsg = message.replace("|", " ").take(90)
            val payload = "unlink|$cleanMsg".toByteArray(Charsets.UTF_8)
            val appCtx = context.applicationContext
            val request = PutDataMapRequest.create(PATH_SUMMARY).apply {
                dataMap.putString("coupleId", "")
                dataMap.putLong("updatedAt", System.currentTimeMillis())
            }.asPutDataRequest().setUrgent()
            runCatching { awaitTaskBoolean(Wearable.getDataClient(appCtx).putDataItem(request)) }
            val nodeCount = checkConnectedWatchNodes(appCtx)
            if (nodeCount == 0) return false
            val messageClient = Wearable.getMessageClient(appCtx)
            suspendCancellableCoroutine { cont ->
                Wearable.getNodeClient(appCtx).connectedNodes
                    .addOnSuccessListener { nodes ->
                        if (nodes.isEmpty()) {
                            if (cont.isActive) cont.resume(false)
                            return@addOnSuccessListener
                        }
                        var sentAny = false
                        var remaining = nodes.size
                        nodes.forEach { node ->
                            messageClient.sendMessage(node.id, PATH_SUMMARY, payload)
                                .addOnSuccessListener {
                                    sentAny = true
                                    remaining--
                                    if (remaining == 0 && cont.isActive) cont.resume(sentAny)
                                }
                                .addOnFailureListener {
                                    remaining--
                                    if (remaining == 0 && cont.isActive) cont.resume(sentAny)
                                }
                        }
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(false)
                    }
            }
        } catch (_: Throwable) {
            false
        }
    }

    suspend fun sendWatchReset(context: Context, message: String = "Reiniciado desde el teléfono."): Boolean {
        return try {
            val cleanMsg = message.replace("|", " ").take(90)
            val payload = "reset|$cleanMsg".toByteArray(Charsets.UTF_8)
            val appCtx = context.applicationContext
            val request = PutDataMapRequest.create(PATH_SUMMARY).apply {
                dataMap.putString("coupleId", "")
                dataMap.putBoolean("reset", true)
                dataMap.putLong("updatedAt", System.currentTimeMillis())
            }.asPutDataRequest().setUrgent()
            runCatching { awaitTaskBoolean(Wearable.getDataClient(appCtx).putDataItem(request)) }
            val nodeCount = checkConnectedWatchNodes(appCtx)
            if (nodeCount == 0) return false
            val messageClient = Wearable.getMessageClient(appCtx)
            suspendCancellableCoroutine { cont ->
                Wearable.getNodeClient(appCtx).connectedNodes
                    .addOnSuccessListener { nodes ->
                        if (nodes.isEmpty()) {
                            if (cont.isActive) cont.resume(false)
                            return@addOnSuccessListener
                        }
                        var sentAny = false
                        var remaining = nodes.size
                        nodes.forEach { node ->
                            messageClient.sendMessage(node.id, PATH_SUMMARY, payload)
                                .addOnSuccessListener {
                                    sentAny = true
                                    remaining--
                                    if (remaining == 0 && cont.isActive) cont.resume(sentAny)
                                }
                                .addOnFailureListener {
                                    remaining--
                                    if (remaining == 0 && cont.isActive) cont.resume(sentAny)
                                }
                        }
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(false)
                    }
            }
        } catch (_: Throwable) {
            false
        }
    }

    private fun pingConnectedWatchNodes(context: Context) {
        try {
            val messageClient = Wearable.getMessageClient(context)
            Wearable.getNodeClient(context).connectedNodes
                .addOnSuccessListener { nodes ->
                    val pingBytes = "sync".toByteArray(Charsets.UTF_8)
                    nodes.forEach { node ->
                        runCatching {
                            messageClient.sendMessage(node.id, PATH_SUMMARY, pingBytes)
                        }
                    }
                }
                .addOnFailureListener { err ->
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "No connected Wear nodes to ping: ${err.message}")
                    }
                }
        } catch (_: Throwable) {
            // Disconnected or Wear API missing: DataItem will still sync on reconnect
        }
    }

    private suspend fun <T> awaitTaskBoolean(task: Task<T>): Boolean =
        suspendCancellableCoroutine { cont ->
            task
                .addOnSuccessListener {
                    if (cont.isActive) cont.resume(true)
                }
                .addOnFailureListener { err ->
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "Wear DataItem failed: ${err.message}")
                    }
                    if (cont.isActive) cont.resume(false)
                }
        }
}
