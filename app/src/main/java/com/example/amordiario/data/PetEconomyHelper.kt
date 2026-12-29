package com.example.amordiario.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class PetFamily(val key: String, val label: String, val emoji: String) {
    CLASSIC("classic", "Clásicos", "💖"),
    FOREST("forest", "Bosque", "🌲"),
    AQUATIC("aquatic", "Acuáticos", "🌊"),
    WILD("wild", "Salvajes", "✨")
}

data class PetCatalogMeta(
    val speciesKey: String,
    val family: PetFamily,
    val priceCoins: Int
)

enum class PetSelectionStatus {
    ACTIVE,
    UNLOCKED,
    CAN_UNLOCK,
    INSUFFICIENT_COINS
}

data class PetEconomySnapshot(
    val coins: Int,
    val unlockedPets: Set<String>,
    val activePetId: String,
    val processedOpIds: List<String> = emptyList()
)

sealed class PetTxResult {
    data class Success(
        val snapshot: PetEconomySnapshot,
        val chargedCoins: Int,
        val newlyUnlocked: Boolean,
        val alreadyProcessed: Boolean,
        val opId: String
    ) : PetTxResult()

    data class InsufficientCoins(
        val needed: Int,
        val have: Int
    ) : PetTxResult()

    data class InvalidSpecies(
        val speciesKey: String
    ) : PetTxResult()
}

data class PendingPetOp(
    val opId: String,
    val speciesKey: String,
    val petName: String,
    val outfitKey: String,
    val createdAtMs: Long
)

object PetEconomyHelper {
    const val MAX_PROCESSED_OPS = 30
    const val MAX_PENDING_OPS = 12
    const val DEFAULT_STARTING_COINS = 120

    val starterPets: Set<String> = setOf("chick", "kitty", "puppy")

    val catalog: Map<String, PetCatalogMeta> = listOf(
        // Clásicos
        PetCatalogMeta("chick", PetFamily.CLASSIC, 0),
        PetCatalogMeta("kitty", PetFamily.CLASSIC, 0),
        PetCatalogMeta("puppy", PetFamily.CLASSIC, 0),
        PetCatalogMeta("bunny", PetFamily.CLASSIC, 40),
        // Bosque
        PetCatalogMeta("bear", PetFamily.FOREST, 45),
        PetCatalogMeta("fox", PetFamily.FOREST, 55),
        PetCatalogMeta("wolf", PetFamily.FOREST, 65),
        PetCatalogMeta("owl", PetFamily.FOREST, 70),
        // Acuáticos
        PetCatalogMeta("frog", PetFamily.AQUATIC, 55),
        PetCatalogMeta("penguin", PetFamily.AQUATIC, 60),
        PetCatalogMeta("otter", PetFamily.AQUATIC, 70),
        PetCatalogMeta("dolphin", PetFamily.AQUATIC, 80),
        PetCatalogMeta("seal", PetFamily.AQUATIC, 85),
        // Salvajes & Tiernos
        PetCatalogMeta("hamster", PetFamily.WILD, 50),
        PetCatalogMeta("koala", PetFamily.WILD, 60),
        PetCatalogMeta("panda", PetFamily.WILD, 75),
        PetCatalogMeta("lion", PetFamily.WILD, 90),
        PetCatalogMeta("tiger", PetFamily.WILD, 95),
        PetCatalogMeta("elephant", PetFamily.WILD, 100),
        PetCatalogMeta("dino", PetFamily.WILD, 110)
    ).associateBy { it.speciesKey }

    fun newOpId(prefix: String = "petop", nowMs: Long = System.currentTimeMillis()): String {
        val rand = UUID.randomUUID().toString().replace("-", "").take(8)
        return "${prefix}_${nowMs}_$rand"
    }

    fun metaFor(speciesKey: String): PetCatalogMeta =
        catalog[speciesKey] ?: PetCatalogMeta("chick", PetFamily.CLASSIC, 0)

    fun priceOf(speciesKey: String): Int =
        catalog[speciesKey]?.priceCoins ?: 0

    fun familyOf(speciesKey: String): PetFamily =
        metaFor(speciesKey).family

    fun effectiveUnlockedPets(storedUnlocked: Collection<String>?, activeSpeciesKey: String?): Set<String> {
        val result = mutableSetOf<String>()
        result.addAll(starterPets)
        storedUnlocked?.forEach { raw ->
            val key = raw.trim().lowercase()
            if (key in catalog) result.add(key)
        }
        val active = activeSpeciesKey?.trim()?.lowercase()
        if (!active.isNullOrBlank() && active in catalog) {
            result.add(active)
        }
        return result
    }

    fun evaluateSelection(
        speciesKey: String,
        coins: Int,
        unlockedPets: Set<String>,
        activePetId: String
    ): PetSelectionStatus {
        val key = speciesKey.trim().lowercase()
        val effectiveUnlocked = effectiveUnlockedPets(unlockedPets, activePetId)
        val price = priceOf(key)
        return when {
            key == activePetId.trim().lowercase() -> PetSelectionStatus.ACTIVE
            key in effectiveUnlocked || price <= 0 -> PetSelectionStatus.UNLOCKED
            coins >= price -> PetSelectionStatus.CAN_UNLOCK
            else -> PetSelectionStatus.INSUFFICIENT_COINS
        }
    }

    fun applyUnlockOrSwitch(
        current: PetEconomySnapshot,
        speciesKey: String,
        opId: String
    ): PetTxResult {
        val key = speciesKey.trim().lowercase()
        val meta = catalog[key] ?: return PetTxResult.InvalidSpecies(speciesKey)
        val effectiveUnlocked = effectiveUnlockedPets(current.unlockedPets, current.activePetId)

        if (opId.isNotBlank() && opId in current.processedOpIds) {
            return PetTxResult.Success(
                snapshot = current.copy(unlockedPets = effectiveUnlocked),
                chargedCoins = 0,
                newlyUnlocked = false,
                alreadyProcessed = true,
                opId = opId
            )
        }

        val alreadyUnlocked = key in effectiveUnlocked || meta.priceCoins <= 0
        val charge = if (alreadyUnlocked) 0 else meta.priceCoins
        if (!alreadyUnlocked && current.coins < charge) {
            return PetTxResult.InsufficientCoins(needed = charge, have = current.coins)
        }

        val nextUnlocked = (effectiveUnlocked + key)
        val nextOps = if (opId.isNotBlank()) {
            (current.processedOpIds + opId).distinct().takeLast(MAX_PROCESSED_OPS)
        } else {
            current.processedOpIds
        }
        return PetTxResult.Success(
            snapshot = PetEconomySnapshot(
                coins = (current.coins - charge).coerceAtLeast(0),
                unlockedPets = nextUnlocked,
                activePetId = key,
                processedOpIds = nextOps
            ),
            chargedCoins = charge,
            newlyUnlocked = !alreadyUnlocked,
            alreadyProcessed = false,
            opId = opId
        )
    }

    fun encodePendingOps(ops: List<PendingPetOp>): String {
        val arr = JSONArray()
        ops.takeLast(MAX_PENDING_OPS).forEach { op ->
            arr.put(
                JSONObject().apply {
                    put("opId", op.opId)
                    put("speciesKey", op.speciesKey)
                    put("petName", op.petName.take(40))
                    put("outfitKey", op.outfitKey.take(32))
                    put("createdAtMs", op.createdAtMs)
                }
            )
        }
        return arr.toString()
    }

    fun decodePendingOps(raw: String?): List<PendingPetOp> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val opId = obj.optString("opId").trim()
                    val speciesKey = obj.optString("speciesKey").trim().lowercase()
                    if (opId.isBlank() || speciesKey !in catalog) continue
                    add(
                        PendingPetOp(
                            opId = opId,
                            speciesKey = speciesKey,
                            petName = obj.optString("petName").take(40),
                            outfitKey = obj.optString("outfitKey", "crown").take(32),
                            createdAtMs = obj.optLong("createdAtMs", 0L)
                        )
                    )
                }
            }.takeLast(MAX_PENDING_OPS)
        } catch (_: Exception) {
            emptyList()
        }
    }
}
