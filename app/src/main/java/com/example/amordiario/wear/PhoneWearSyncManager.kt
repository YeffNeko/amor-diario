package com.example.amordiario.wear

import android.content.Context
import android.util.Log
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
    val appVersion: String = "5.0.0",
    val bondMode: String = "couple"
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
                dataMap.putLong("updatedAt", System.currentTimeMillis())
            }.asPutDataRequest().setUrgent()

            val dataClient = Wearable.getDataClient(context.applicationContext)
            awaitTaskBoolean(dataClient.putDataItem(request))
        } catch (e: Throwable) {
            Log.d(TAG, "Wear OS sync skipped (Wear API unavailable): ${e.message}")
            false
        }
    }

    private suspend fun <T> awaitTaskBoolean(task: Task<T>): Boolean =
        suspendCancellableCoroutine { cont ->
            task
                .addOnSuccessListener {
                    if (cont.isActive) cont.resume(true)
                }
                .addOnFailureListener { err ->
                    Log.d(TAG, "Wear DataItem failed: ${err.message}")
                    if (cont.isActive) cont.resume(false)
                }
        }
}
