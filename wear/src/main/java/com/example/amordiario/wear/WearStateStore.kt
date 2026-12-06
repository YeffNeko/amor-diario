package com.example.amordiario.wear

import android.content.Context
import android.util.Log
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
    val petSummary: String = "🐾 Mascota de pareja",
    val themeKey: String = "rose_classic",
    val updatedAtMillis: Long = 0L
)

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

    private val _snapshot = MutableStateFlow(WearCoupleSnapshot())
    val snapshot = _snapshot.asStateFlow()

    fun load(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _snapshot.value = WearCoupleSnapshot(
            coupleTitle = prefs.getString(KEY_COUPLE_TITLE, "Amor Diario") ?: "Amor Diario",
            daysTogether = prefs.getLong(KEY_DAYS_TOGETHER, 1L),
            daysToReunion = prefs.getLong(KEY_DAYS_REUNION, 0L),
            partnerMood = prefs.getString(KEY_PARTNER_MOOD, "💌 Pensando en ti") ?: "💌 Pensando en ti",
            myMood = prefs.getString(KEY_MY_MOOD, "🥰 Feliz contigo") ?: "🥰 Feliz contigo",
            quickNote = prefs.getString(KEY_QUICK_NOTE, "Sincroniza desde tu teléfono 📱") ?: "Sincroniza desde tu teléfono 📱",
            petSummary = prefs.getString(KEY_PET_SUMMARY, "🐾 Mascota de pareja") ?: "🐾 Mascota de pareja",
            themeKey = prefs.getString(KEY_THEME_KEY, "rose_classic") ?: "rose_classic",
            updatedAtMillis = prefs.getLong(KEY_UPDATED_AT, 0L)
        )
    }

    fun save(context: Context, snapshot: WearCoupleSnapshot) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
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
            .apply()
        _snapshot.value = snapshot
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
