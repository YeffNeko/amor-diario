package com.example.amordiario.data

import org.json.JSONObject
import kotlin.math.roundToInt

enum class Pet91Action(val key: String, val label: String, val emoji: String, val durationMs: Long) {
    IDLE("idle", "Tranquilo", "🐾", 0L),
    EATING("eating", "Comiendo", "🍓", 2200L),
    BATHING("bathing", "Bañándose", "🫧", 2600L),
    SLEEPING("sleeping", "Durmiendo", "😴", 0L),
    PLAYING("playing", "Jugando", "🎾", 2200L),
    CURING("curing", "Curándose", "💊", 2400L),
    SICK("sick", "Enfermito", "🤒", 0L);

    companion object {
        fun fromKey(key: String?): Pet91Action =
            entries.firstOrNull { it.key == key } ?: IDLE
    }
}

data class Pet91State(
    val hunger: Int = 82,
    val hygiene: Int = 84,
    val energy: Int = 86,
    val happiness: Int = 88,
    val health: Int = 92,
    val isSick: Boolean = false,
    val isSleeping: Boolean = false,
    val isBathing: Boolean = false,
    val currentAction: String = Pet91Action.IDLE.key,
    val lastFedAt: Long = 0L,
    val lastBathedAt: Long = 0L,
    val lastTickAt: Long = 0L,
    val actionEndsAt: Long = 0L,
    val updatedAtMs: Long = 0L,
    val unlockedPets: Set<String> = PetEconomyHelper.starterPets,
    val activePetId: String = "chick",
    val processedOpIds: List<String> = emptyList()
) {
    fun effectiveAction(nowMs: Long = System.currentTimeMillis()): Pet91Action {
        if (currentAction == Pet91Action.EATING.key ||
            currentAction == Pet91Action.BATHING.key ||
            currentAction == Pet91Action.PLAYING.key ||
            currentAction == Pet91Action.CURING.key
        ) {
            if (actionEndsAt > nowMs) return Pet91Action.fromKey(currentAction)
        }
        if (isSick) return Pet91Action.SICK
        if (isSleeping) return Pet91Action.SLEEPING
        return Pet91Action.IDLE
    }

    fun toJson(): String = JSONObject().apply {
        val safeUnlocked = PetEconomyHelper.effectiveUnlockedPets(unlockedPets, activePetId)
        put("v", 91)
        put("hunger", hunger.coerceIn(0, 100))
        put("hygiene", hygiene.coerceIn(0, 100))
        put("energy", energy.coerceIn(0, 100))
        put("happiness", happiness.coerceIn(0, 100))
        put("health", health.coerceIn(0, 100))
        put("isSick", isSick)
        put("isSleeping", isSleeping)
        put("isBathing", isBathing)
        put("currentAction", currentAction)
        put("lastFedAt", lastFedAt)
        put("lastBathedAt", lastBathedAt)
        put("lastTickAt", lastTickAt)
        put("actionEndsAt", actionEndsAt)
        put("updatedAtMs", updatedAtMs)
        put("activePetId", activePetId.trim().lowercase().ifBlank { "chick" })
        put("unlockedPets", org.json.JSONArray(safeUnlocked.toList().sorted()))
        put("processedOpIds", org.json.JSONArray(processedOpIds.distinct().takeLast(PetEconomyHelper.MAX_PROCESSED_OPS)))
    }.toString()
}

object Pet91Engine {
    const val GAME_KEY = "pet91"
    const val DOC_ID = "turngame_pet91"

    fun initialFromRoom(room: CoupleRoomDoc?, nowMs: Long = System.currentTimeMillis()): Pet91State {
        val baseHunger = (room?.petHunger ?: 82L).toInt().coerceIn(5, 100)
        val baseEnergy = (room?.petEnergy ?: 86L).toInt().coerceIn(5, 100)
        val baseHappy = (room?.petHappiness ?: 88L).toInt().coerceIn(5, 100)
        val baseFedAt = room?.petLastFedAtMillis?.takeIf { it > 0L } ?: nowMs
        val baseTick = room?.petLastCaredAtMillis?.takeIf { it > 0L } ?: nowMs
        val activeKey = room?.petSpecies?.trim()?.lowercase()?.takeIf { it in PetEconomyHelper.catalog } ?: "chick"
        val raw = Pet91State(
            hunger = baseHunger,
            hygiene = 84,
            energy = baseEnergy,
            happiness = baseHappy,
            health = if (baseHunger < 25) 55 else 92,
            isSick = baseHunger < 18,
            lastFedAt = baseFedAt,
            lastBathedAt = baseTick,
            lastTickAt = baseTick,
            updatedAtMs = baseTick,
            unlockedPets = PetEconomyHelper.effectiveUnlockedPets(emptySet(), activeKey),
            activePetId = activeKey,
            processedOpIds = emptyList()
        )
        return applyOfflineDecay(raw, nowMs)
    }

    fun fromJson(json: String?, roomFallback: CoupleRoomDoc?, nowMs: Long = System.currentTimeMillis()): Pet91State {
        if (json.isNullOrBlank()) return initialFromRoom(roomFallback, nowMs)
        return try {
            val obj = JSONObject(json)
            val fallbackActive = roomFallback?.petSpecies?.trim()?.lowercase()?.takeIf { it in PetEconomyHelper.catalog } ?: "chick"
            val parsedActive = obj.optString("activePetId", fallbackActive)
                .trim().lowercase().takeIf { it in PetEconomyHelper.catalog } ?: fallbackActive
            val unlockedArr = obj.optJSONArray("unlockedPets")
            val unlockedList = buildList {
                if (unlockedArr != null) {
                    for (i in 0 until unlockedArr.length()) {
                        val k = unlockedArr.optString(i).trim().lowercase()
                        if (k.isNotBlank()) add(k)
                    }
                }
            }
            val opArr = obj.optJSONArray("processedOpIds")
            val opList = buildList {
                if (opArr != null) {
                    for (i in 0 until opArr.length()) {
                        val id = opArr.optString(i).trim()
                        if (id.isNotBlank()) add(id)
                    }
                }
            }.distinct().takeLast(PetEconomyHelper.MAX_PROCESSED_OPS)
            val parsed = Pet91State(
                hunger = obj.optInt("hunger", 82).coerceIn(0, 100),
                hygiene = obj.optInt("hygiene", 84).coerceIn(0, 100),
                energy = obj.optInt("energy", 86).coerceIn(0, 100),
                happiness = obj.optInt("happiness", 88).coerceIn(0, 100),
                health = obj.optInt("health", 92).coerceIn(0, 100),
                isSick = obj.optBoolean("isSick", false),
                isSleeping = obj.optBoolean("isSleeping", false),
                isBathing = obj.optBoolean("isBathing", false),
                currentAction = obj.optString("currentAction", Pet91Action.IDLE.key),
                lastFedAt = obj.optLong("lastFedAt", nowMs),
                lastBathedAt = obj.optLong("lastBathedAt", nowMs),
                lastTickAt = obj.optLong("lastTickAt", nowMs),
                actionEndsAt = obj.optLong("actionEndsAt", 0L),
                updatedAtMs = obj.optLong("updatedAtMs", 0L),
                unlockedPets = PetEconomyHelper.effectiveUnlockedPets(unlockedList, parsedActive.ifBlank { fallbackActive }),
                activePetId = parsedActive,
                processedOpIds = opList
            )
            applyOfflineDecay(parsed, nowMs)
        } catch (_: Exception) {
            initialFromRoom(roomFallback, nowMs)
        }
    }

    fun applyOfflineDecay(state: Pet91State, nowMs: Long = System.currentTimeMillis()): Pet91State {
        val lastTick = if (state.lastTickAt > 0L) state.lastTickAt else nowMs
        val elapsedMs = (nowMs - lastTick).coerceIn(0L, 7L * 24L * 3_600_000L)
        val hours = elapsedMs / 3_600_000.0

        val hungerLoss = (hours * 3.2).roundToInt()
        val hygieneLoss = (hours * 2.5).roundToInt()
        val energyDelta = if (state.isSleeping) (hours * 9.0).roundToInt() else -(hours * 2.1).roundToInt()

        val newHunger = (state.hunger - hungerLoss).coerceIn(0, 100)
        val newHygiene = (state.hygiene - hygieneLoss).coerceIn(0, 100)
        val newEnergy = (state.energy + energyDelta).coerceIn(0, 100)

        val neglectPenalty = (if (newHunger < 25) 1.5 else 0.0) +
            (if (newHygiene < 25) 1.3 else 0.0) +
            (if (newEnergy < 20) 0.9 else 0.0)
        val happyLoss = (hours * (0.9 + neglectPenalty)).roundToInt()
        val newHappy = (state.happiness - happyLoss).coerceIn(0, 100)

        val healthChange = if (neglectPenalty > 0.0) {
            -(hours * neglectPenalty * 2.4).roundToInt()
        } else if (newHunger >= 55 && newHygiene >= 55 && !state.isSick) {
            (hours * 1.4).roundToInt()
        } else {
            0
        }
        val newHealth = (state.health + healthChange).coerceIn(0, 100)
        val newSick = state.isSick || newHealth < 45 || (newHunger < 18 && newHygiene < 25)

        val stillRunning = state.actionEndsAt > nowMs && state.currentAction in setOf(
            Pet91Action.EATING.key,
            Pet91Action.BATHING.key,
            Pet91Action.PLAYING.key,
            Pet91Action.CURING.key
        )
        val nextAction = when {
            stillRunning -> state.currentAction
            newSick -> Pet91Action.SICK.key
            state.isSleeping -> Pet91Action.SLEEPING.key
            else -> Pet91Action.IDLE.key
        }
        val nextBathing = stillRunning && state.currentAction == Pet91Action.BATHING.key

        return state.copy(
            hunger = newHunger,
            hygiene = newHygiene,
            energy = newEnergy,
            happiness = newHappy,
            health = newHealth,
            isSick = newSick,
            isBathing = nextBathing,
            currentAction = nextAction,
            lastTickAt = if (elapsedMs >= 60_000L) nowMs else lastTick,
            actionEndsAt = if (stillRunning) state.actionEndsAt else 0L
        )
    }

    fun applyAction(state: Pet91State, action: Pet91Action, nowMs: Long = System.currentTimeMillis()): Pet91State {
        val decayed = applyOfflineDecay(state, nowMs)
        return when (action) {
            Pet91Action.EATING -> decayed.copy(
                hunger = (decayed.hunger + 26).coerceIn(0, 100),
                happiness = (decayed.happiness + 8).coerceIn(0, 100),
                energy = (decayed.energy + 4).coerceIn(0, 100),
                isSleeping = false,
                isBathing = false,
                currentAction = Pet91Action.EATING.key,
                lastFedAt = nowMs,
                lastTickAt = nowMs,
                actionEndsAt = nowMs + Pet91Action.EATING.durationMs,
                updatedAtMs = nowMs
            )
            Pet91Action.BATHING -> decayed.copy(
                hygiene = (decayed.hygiene + 34).coerceIn(0, 100),
                happiness = (decayed.happiness + 7).coerceIn(0, 100),
                health = (decayed.health + 5).coerceIn(0, 100),
                isSleeping = false,
                isBathing = true,
                currentAction = Pet91Action.BATHING.key,
                lastBathedAt = nowMs,
                lastTickAt = nowMs,
                actionEndsAt = nowMs + Pet91Action.BATHING.durationMs,
                updatedAtMs = nowMs
            )
            Pet91Action.SLEEPING -> {
                val wakingUp = decayed.isSleeping
                decayed.copy(
                    energy = if (wakingUp) decayed.energy else (decayed.energy + 18).coerceIn(0, 100),
                    happiness = if (wakingUp) decayed.happiness else (decayed.happiness + 4).coerceIn(0, 100),
                    isSleeping = !wakingUp,
                    isBathing = false,
                    currentAction = if (wakingUp) {
                        if (decayed.isSick) Pet91Action.SICK.key else Pet91Action.IDLE.key
                    } else Pet91Action.SLEEPING.key,
                    lastTickAt = nowMs,
                    actionEndsAt = 0L,
                    updatedAtMs = nowMs
                )
            }
            Pet91Action.PLAYING -> decayed.copy(
                happiness = (decayed.happiness + 14).coerceIn(0, 100),
                energy = (decayed.energy - 6).coerceIn(0, 100),
                hunger = (decayed.hunger - 4).coerceIn(0, 100),
                hygiene = (decayed.hygiene - 3).coerceIn(0, 100),
                isSleeping = false,
                isBathing = false,
                currentAction = Pet91Action.PLAYING.key,
                lastTickAt = nowMs,
                actionEndsAt = nowMs + Pet91Action.PLAYING.durationMs,
                updatedAtMs = nowMs
            )
            Pet91Action.CURING -> decayed.copy(
                health = (decayed.health + 42).coerceIn(0, 100),
                happiness = (decayed.happiness + 10).coerceIn(0, 100),
                isSick = false,
                isSleeping = false,
                isBathing = false,
                currentAction = Pet91Action.CURING.key,
                lastTickAt = nowMs,
                actionEndsAt = nowMs + Pet91Action.CURING.durationMs,
                updatedAtMs = nowMs
            )
            Pet91Action.SICK -> decayed.copy(
                isSick = true,
                currentAction = Pet91Action.SICK.key,
                updatedAtMs = nowMs
            )
            Pet91Action.IDLE -> decayed.copy(
                isBathing = false,
                currentAction = if (decayed.isSick) Pet91Action.SICK.key else Pet91Action.IDLE.key,
                actionEndsAt = 0L,
                updatedAtMs = nowMs
            )
        }
    }

    fun applyMiniGameReward(
        state: Pet91State,
        happinessGain: Int,
        hungerGain: Int = 0,
        hygieneGain: Int = 0,
        energyGain: Int = 0,
        nowMs: Long = System.currentTimeMillis()
    ): Pet91State {
        val decayed = applyOfflineDecay(state, nowMs)
        return decayed.copy(
            happiness = (decayed.happiness + happinessGain).coerceIn(0, 100),
            hunger = (decayed.hunger + hungerGain).coerceIn(0, 100),
            hygiene = (decayed.hygiene + hygieneGain).coerceIn(0, 100),
            energy = (decayed.energy + energyGain).coerceIn(0, 100),
            health = (decayed.health + 3).coerceIn(0, 100),
            isSleeping = false,
            currentAction = Pet91Action.PLAYING.key,
            lastTickAt = nowMs,
            actionEndsAt = nowMs + 1800L,
            updatedAtMs = nowMs
        )
    }
}
