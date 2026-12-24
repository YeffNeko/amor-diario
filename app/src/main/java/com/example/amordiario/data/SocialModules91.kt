package com.example.amordiario.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

/**
 * Shared JSON models & helpers for Amor Diario 9.1 social modules:
 * 1. Screen Invasion (turngame_invasion)
 * 2. Challenge & Match History (turngame_history)
 * 3. Weekly Cooperative Pet Challenge (turngame_petcoop)
 *
 * Stored inside couples/{coupleId}/memories/ using memoryType="tastes",
 * category="turngame_*", keeping payloads well under the 4000-byte rules limit.
 */
object ScreenInvasionEngine {
    const val GAME_KEY = "invasion"
    const val DOC_ID = "turngame_invasion"
    const val COOLDOWN_MS = 4_000L
    const val MAX_AGE_MS = 30L * 60L * 1000L
    private const val PREF_NAME = "amor_diario_social91"
    private const val KEY_SEEN_IDS = "invasion_seen_ids"

    data class StickerOption(val emoji: String, val label: String)

    val STICKERS = listOf(
        StickerOption("🐙", "Pulpito travieso"),
        StickerOption("🐱", "Michi curioso"),
        StickerOption("👻", "Fantasmita dulce"),
        StickerOption("🧸", "Osito abrazo"),
        StickerOption("🦋", "Mariposa rápida"),
        StickerOption("🐸", "Ranita saltarina"),
        StickerOption("💖", "Lluvia de amor"),
        StickerOption("✨", "Chispa mágica")
    )

    data class InvasionEvent(
        val eventId: String = "",
        val senderUid: String = "",
        val targetUid: String = "",
        val sticker: String = "🐙",
        val label: String = "¡Te invadí!",
        val reaction: String = "",
        val kind: String = "invasion", // "invasion" | "love_tap"
        val createdAtMs: Long = 0L
    ) {
        fun isValidFor(myUid: String, partnerUid: String, nowMs: Long = System.currentTimeMillis()): Boolean {
            if (eventId.isBlank() || senderUid.isBlank() || targetUid.isBlank()) return false
            if (myUid.isBlank() || partnerUid.isBlank()) return false
            if (senderUid != partnerUid || targetUid != myUid) return false
            if (createdAtMs > 0L && (nowMs - createdAtMs) > MAX_AGE_MS) return false
            return true
        }

        fun toJson(): String {
            val obj = JSONObject()
            obj.put("eventId", eventId)
            obj.put("senderUid", senderUid)
            obj.put("targetUid", targetUid)
            obj.put("sticker", sticker.take(12))
            obj.put("label", label.take(40))
            obj.put("reaction", reaction.take(60))
            obj.put("kind", if (kind == "love_tap") "love_tap" else "invasion")
            obj.put("createdAtMs", createdAtMs)
            return obj.toString()
        }
    }

    fun createEvent(
        senderUid: String,
        targetUid: String,
        sticker: String,
        label: String,
        reaction: String,
        kind: String = "invasion",
        nowMs: Long = System.currentTimeMillis()
    ): InvasionEvent {
        val shortId = UUID.randomUUID().toString().replace("-", "").take(8)
        return InvasionEvent(
            eventId = "inv_${nowMs}_$shortId",
            senderUid = senderUid.trim(),
            targetUid = targetUid.trim(),
            sticker = sticker.trim().ifBlank { "🐙" }.take(12),
            label = label.trim().ifBlank { if (kind == "love_tap") "¡Cariño recibido!" else "¡Te invadí!" }.take(40),
            reaction = reaction.trim().take(60),
            kind = if (kind == "love_tap") "love_tap" else "invasion",
            createdAtMs = nowMs
        )
    }

    fun fromJson(raw: String?): InvasionEvent? {
        if (raw.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(raw)
            val id = obj.optString("eventId", "").trim()
            val sender = obj.optString("senderUid", "").trim()
            val target = obj.optString("targetUid", "").trim()
            if (id.isBlank() || sender.isBlank() || target.isBlank()) return null
            InvasionEvent(
                eventId = id,
                senderUid = sender,
                targetUid = target,
                sticker = obj.optString("sticker", "🐙").ifBlank { "🐙" },
                label = obj.optString("label", "¡Te invadí!").ifBlank { "¡Te invadí!" },
                reaction = obj.optString("reaction", ""),
                kind = obj.optString("kind", "invasion").let { if (it == "love_tap") "love_tap" else "invasion" },
                createdAtMs = obj.optLong("createdAtMs", 0L)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun loadSeenIds(context: Context): Set<String> {
        return try {
            val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_SEEN_IDS, "") ?: ""
            raw.split(',').map { it.trim() }.filter { it.isNotBlank() }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun markSeen(context: Context, eventId: String): Set<String> {
        if (eventId.isBlank()) return loadSeenIds(context)
        val next = (loadSeenIds(context).toList() + eventId).distinct().takeLast(60)
        try {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SEEN_IDS, next.joinToString(","))
                .apply()
        } catch (_: Exception) {
            // ignore
        }
        return next.toSet()
    }
}

object ChallengeHistoryEngine {
    const val GAME_KEY = "history"
    const val DOC_ID = "turngame_history"
    const val MAX_ENTRIES = 18
    private const val PREF_NAME = "amor_diario_social91"
    private const val KEY_CACHE = "challenge_history_cache_v1"

    data class HistoryEntry(
        val id: String,
        val mode: String, // "ttt" | "c4" | "rps" | "kiss"
        val winnerUid: String, // uid or "DRAW"
        val actorUid: String,
        val ts: Long,
        val summary: String = ""
    )

    data class HistoryState(
        val entries: List<HistoryEntry> = emptyList(),
        val streaks: Map<String, Int> = emptyMap(),
        val updatedAtMs: Long = 0L
    ) {
        fun streakFor(uid: String): Int = streaks[uid] ?: 0

        fun toJson(): String {
            val obj = JSONObject()
            val arr = JSONArray()
            entries.take(MAX_ENTRIES).forEach { e ->
                val item = JSONObject()
                item.put("id", e.id)
                item.put("mode", e.mode)
                item.put("winnerUid", e.winnerUid)
                item.put("actorUid", e.actorUid)
                item.put("ts", e.ts)
                item.put("summary", e.summary.take(36))
                arr.put(item)
            }
            obj.put("entries", arr)
            val stObj = JSONObject()
            streaks.forEach { (k, v) -> stObj.put(k, v.coerceAtLeast(0)) }
            obj.put("streaks", stObj)
            obj.put("updatedAtMs", updatedAtMs)
            return obj.toString()
        }
    }

    fun modeLabel(mode: String): String = when (mode.lowercase()) {
        "ttt" -> "3 en raya"
        "c4" -> "Conecta 4"
        "rps" -> "Piedra, papel o tijera"
        "kiss" -> "Reto de besos"
        else -> mode.uppercase()
    }

    fun fromJson(raw: String?): HistoryState {
        if (raw.isNullOrBlank()) return HistoryState()
        return try {
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray("entries")
            val list = mutableListOf<HistoryEntry>()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val id = item.optString("id", "").trim()
                    if (id.isBlank()) continue
                    list.add(
                        HistoryEntry(
                            id = id,
                            mode = item.optString("mode", "ttt"),
                            winnerUid = item.optString("winnerUid", "DRAW"),
                            actorUid = item.optString("actorUid", ""),
                            ts = item.optLong("ts", 0L),
                            summary = item.optString("summary", "")
                        )
                    )
                }
            }
            val stObj = obj.optJSONObject("streaks")
            val stMap = mutableMapOf<String, Int>()
            if (stObj != null) {
                val keys = stObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    stMap[k] = stObj.optInt(k, 0).coerceAtLeast(0)
                }
            }
            HistoryState(
                entries = list.sortedByDescending { it.ts }.distinctBy { it.id }.take(MAX_ENTRIES),
                streaks = stMap,
                updatedAtMs = obj.optLong("updatedAtMs", 0L)
            )
        } catch (_: Exception) {
            HistoryState()
        }
    }

    fun recordResult(
        current: HistoryState,
        entryId: String,
        mode: String,
        winnerUid: String,
        actorUid: String,
        summary: String,
        partnerUid: String,
        nowMs: Long = System.currentTimeMillis()
    ): HistoryState? {
        if (entryId.isBlank() || actorUid.isBlank()) return null
        if (current.entries.any { it.id == entryId }) return null
        val newEntry = HistoryEntry(
            id = entryId,
            mode = mode,
            winnerUid = winnerUid.ifBlank { "DRAW" },
            actorUid = actorUid,
            ts = nowMs,
            summary = summary.take(36)
        )
        val nextStreaks = current.streaks.toMutableMap()
        if (winnerUid != "DRAW" && winnerUid.isNotBlank()) {
            nextStreaks[winnerUid] = (nextStreaks[winnerUid] ?: 0) + 1
            if (partnerUid.isNotBlank() && partnerUid != winnerUid) {
                nextStreaks[partnerUid] = 0
            }
            if (actorUid.isNotBlank() && actorUid != winnerUid) {
                nextStreaks[actorUid] = 0
            }
        }
        return HistoryState(
            entries = (listOf(newEntry) + current.entries).distinctBy { it.id }.take(MAX_ENTRIES),
            streaks = nextStreaks,
            updatedAtMs = nowMs
        )
    }

    fun loadCache(context: Context): HistoryState {
        return try {
            val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_CACHE, null)
            fromJson(raw)
        } catch (_: Exception) {
            HistoryState()
        }
    }

    fun saveCache(context: Context, state: HistoryState) {
        try {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_CACHE, state.toJson())
                .apply()
        } catch (_: Exception) {
            // ignore
        }
    }
}

object PetCoopWeeklyEngine {
    const val GAME_KEY = "petcoop"
    const val DOC_ID = "turngame_petcoop"
    const val DEFAULT_GOAL = 100
    const val REWARD_NAME = "Aurora Real ✨"
    private const val PREF_NAME = "amor_diario_social91"
    private const val KEY_CACHE = "pet_coop_cache_v1"

    fun currentWeekKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance()
        cal.minimalDaysInFirstWeek = 4
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.timeInMillis = nowMs
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        var year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        if (month == Calendar.DECEMBER && week == 1) year += 1
        if (month == Calendar.JANUARY && week >= 52) year -= 1
        return String.format(java.util.Locale.US, "%04d-W%02d", year, week)
    }

    data class CoopState(
        val weekKey: String = currentWeekKey(),
        val goal: Int = DEFAULT_GOAL,
        val contributions: Map<String, Int> = emptyMap(),
        val seenIds: List<String> = emptyList(),
        val equippedEffect: Boolean = false,
        val updatedAtMs: Long = 0L
    ) {
        val totalPoints: Int get() = contributions.values.sum()
        val isCompleted: Boolean get() = totalPoints >= goal
        val progressFraction: Float get() = (totalPoints.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)
        fun pointsFor(uid: String): Int = contributions[uid] ?: 0

        fun toJson(): String {
            val obj = JSONObject()
            obj.put("weekKey", weekKey)
            obj.put("goal", goal.coerceAtLeast(20))
            val cObj = JSONObject()
            contributions.forEach { (k, v) -> cObj.put(k, v.coerceAtLeast(0)) }
            obj.put("contributions", cObj)
            obj.put("seenIds", JSONArray(seenIds.takeLast(40)))
            obj.put("equippedEffect", equippedEffect)
            obj.put("updatedAtMs", updatedAtMs)
            return obj.toString()
        }
    }

    fun normalizeForWeek(state: CoopState, nowMs: Long = System.currentTimeMillis()): CoopState {
        val nowWeek = currentWeekKey(nowMs)
        return if (state.weekKey == nowWeek) state else CoopState(weekKey = nowWeek, goal = state.goal)
    }

    fun fromJson(raw: String?, nowMs: Long = System.currentTimeMillis()): CoopState {
        val nowWeek = currentWeekKey(nowMs)
        if (raw.isNullOrBlank()) return CoopState(weekKey = nowWeek)
        return try {
            val obj = JSONObject(raw)
            val savedWeek = obj.optString("weekKey", nowWeek).ifBlank { nowWeek }
            val goal = obj.optInt("goal", DEFAULT_GOAL).coerceIn(20, 1000)
            if (savedWeek != nowWeek) {
                return CoopState(weekKey = nowWeek, goal = goal, updatedAtMs = obj.optLong("updatedAtMs", 0L))
            }
            val cObj = obj.optJSONObject("contributions")
            val cMap = mutableMapOf<String, Int>()
            if (cObj != null) {
                val keys = cObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    cMap[k] = cObj.optInt(k, 0).coerceAtLeast(0)
                }
            }
            val seenArr = obj.optJSONArray("seenIds")
            val seenList = mutableListOf<String>()
            if (seenArr != null) {
                for (i in 0 until seenArr.length()) {
                    val s = seenArr.optString(i, "").trim()
                    if (s.isNotBlank()) seenList.add(s)
                }
            }
            CoopState(
                weekKey = savedWeek,
                goal = goal,
                contributions = cMap,
                seenIds = seenList.distinct().takeLast(40),
                equippedEffect = obj.optBoolean("equippedEffect", false),
                updatedAtMs = obj.optLong("updatedAtMs", 0L)
            )
        } catch (_: Exception) {
            CoopState(weekKey = nowWeek)
        }
    }

    fun addPoints(
        current: CoopState,
        uid: String,
        points: Int,
        contribId: String,
        nowMs: Long = System.currentTimeMillis()
    ): Pair<CoopState, Boolean>? {
        if (uid.isBlank() || points <= 0 || contribId.isBlank()) return null
        val normalized = normalizeForWeek(current, nowMs)
        if (normalized.seenIds.contains(contribId)) return null
        val wasDone = normalized.isCompleted
        val nextContrib = normalized.contributions.toMutableMap()
        nextContrib[uid] = (nextContrib[uid] ?: 0) + points
        val next = normalized.copy(
            contributions = nextContrib,
            seenIds = (normalized.seenIds + contribId).distinct().takeLast(40),
            updatedAtMs = nowMs
        )
        return next to (!wasDone && next.isCompleted)
    }

    fun toggleEquipped(current: CoopState, nowMs: Long = System.currentTimeMillis()): CoopState {
        val normalized = normalizeForWeek(current, nowMs)
        if (!normalized.isCompleted) return normalized
        return normalized.copy(equippedEffect = !normalized.equippedEffect, updatedAtMs = nowMs)
    }

    fun loadCache(context: Context): CoopState {
        return try {
            val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_CACHE, null)
            fromJson(raw)
        } catch (_: Exception) {
            CoopState()
        }
    }

    fun saveCache(context: Context, state: CoopState) {
        try {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_CACHE, state.toJson())
                .apply()
        } catch (_: Exception) {
            // ignore
        }
    }
}
