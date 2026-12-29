package com.example.amordiario

import com.example.amordiario.data.PendingPetOp
import com.example.amordiario.data.Pet91Engine
import com.example.amordiario.data.Pet91State
import com.example.amordiario.data.PetEconomyHelper
import com.example.amordiario.data.PetEconomySnapshot
import com.example.amordiario.data.PetSelectionStatus
import com.example.amordiario.data.PetSpecies
import com.example.amordiario.data.PetTxResult
import com.example.amordiario.util.PetSfxPlayer
import com.example.amordiario.util.PetSfxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PetEconomyAndSfxTest {

    @Test
    fun allTwentySpeciesHaveCatalogMetadataAndUniqueNonGenericSound() {
        val keys = PetSpecies.entries.map { it.key }
        assertEquals(20, keys.size)
        assertEquals(keys.toSet(), PetEconomyHelper.catalog.keys)

        val mappedSfx = keys.map { PetSfxPlayer.speciesSfxType(it) }
        assertEquals("Every species must have its own distinct SFX type", 20, mappedSfx.toSet().size)
        for (sfx in mappedSfx) {
            assertNotEquals("No valid species may fall back to generic TAP", PetSfxType.TAP, sfx)
            val notes = PetSfxPlayer.notesFor(sfx)
            assertTrue("SFX $sfx must define notes", notes.isNotEmpty())
            assertTrue("SFX $sfx must use audible frequencies", notes.all { it.freqHz >= 80.0 && it.durationMs > 0 })
        }
    }

    @Test
    fun previewEvaluationDoesNotChargeCoins() {
        val coins = 120
        val unlocked = PetEconomyHelper.effectiveUnlockedPets(emptySet(), "chick")
        assertEquals(PetSelectionStatus.ACTIVE, PetEconomyHelper.evaluateSelection("chick", coins, unlocked, "chick"))
        assertEquals(PetSelectionStatus.UNLOCKED, PetEconomyHelper.evaluateSelection("kitty", coins, unlocked, "chick"))
        assertEquals(PetSelectionStatus.CAN_UNLOCK, PetEconomyHelper.evaluateSelection("seal", coins, unlocked, "chick"))
        assertEquals(PetSelectionStatus.INSUFFICIENT_COINS, PetEconomyHelper.evaluateSelection("dino", 50, unlocked, "chick"))
        assertEquals(120, coins)
    }

    @Test
    fun unlockDeductsCoinsAndDuplicateOpIdIsIdempotent() {
        val start = PetEconomySnapshot(
            coins = 100,
            unlockedPets = PetEconomyHelper.starterPets,
            activePetId = "chick",
            processedOpIds = emptyList()
        )
        val first = PetEconomyHelper.applyUnlockOrSwitch(start, "seal", "op_seal_1")
        assertTrue(first is PetTxResult.Success)
        val s1 = first as PetTxResult.Success
        assertTrue(s1.newlyUnlocked)
        assertFalse(s1.alreadyProcessed)
        assertEquals(85, s1.chargedCoins)
        assertEquals(15, s1.snapshot.coins)
        assertEquals("seal", s1.snapshot.activePetId)
        assertTrue("seal" in s1.snapshot.unlockedPets)

        val replay = PetEconomyHelper.applyUnlockOrSwitch(s1.snapshot, "seal", "op_seal_1")
        assertTrue(replay is PetTxResult.Success)
        val s2 = replay as PetTxResult.Success
        assertTrue(s2.alreadyProcessed)
        assertEquals(0, s2.chargedCoins)
        assertEquals(15, s2.snapshot.coins)
    }

    @Test
    fun insufficientCoinsFailsWithoutMutatingSnapshot() {
        val start = PetEconomySnapshot(
            coins = 30,
            unlockedPets = PetEconomyHelper.starterPets,
            activePetId = "chick"
        )
        val res = PetEconomyHelper.applyUnlockOrSwitch(start, "dino", "op_dino_fail")
        assertTrue(res is PetTxResult.InsufficientCoins)
        val err = res as PetTxResult.InsufficientCoins
        assertEquals(110, err.needed)
        assertEquals(30, err.have)
    }

    @Test
    fun existingActiveLockedPetIsPreservedAsUnlocked() {
        val unlocked = PetEconomyHelper.effectiveUnlockedPets(emptySet(), "wolf")
        assertTrue("wolf" in unlocked)
        assertTrue("chick" in unlocked)
        assertEquals(PetSelectionStatus.ACTIVE, PetEconomyHelper.evaluateSelection("wolf", 0, emptySet(), "wolf"))
    }

    @Test
    fun unlockedPetSwitchBackIsFreeAndProcessedOpsAreCapped() {
        var snapshot = PetEconomySnapshot(
            coins = 200,
            unlockedPets = PetEconomyHelper.starterPets,
            activePetId = "chick",
            processedOpIds = emptyList()
        )
        val unlockSeal = PetEconomyHelper.applyUnlockOrSwitch(snapshot, "seal", "op_seal") as PetTxResult.Success
        assertEquals(85, unlockSeal.chargedCoins)
        assertEquals(115, unlockSeal.snapshot.coins)
        snapshot = unlockSeal.snapshot

        val backToChick = PetEconomyHelper.applyUnlockOrSwitch(snapshot, "chick", "op_back") as PetTxResult.Success
        assertEquals(0, backToChick.chargedCoins)
        assertEquals("chick", backToChick.snapshot.activePetId)
        snapshot = backToChick.snapshot

        val reactivateSeal = PetEconomyHelper.applyUnlockOrSwitch(snapshot, "seal", "op_re_seal") as PetTxResult.Success
        assertEquals(0, reactivateSeal.chargedCoins)
        assertFalse(reactivateSeal.newlyUnlocked)
        assertEquals("seal", reactivateSeal.snapshot.activePetId)
        snapshot = reactivateSeal.snapshot

        for (i in 1..40) {
            val step = PetEconomyHelper.applyUnlockOrSwitch(snapshot, if (i % 2 == 0) "kitty" else "puppy", "op_cap_$i") as PetTxResult.Success
            snapshot = step.snapshot
        }
        assertEquals(PetEconomyHelper.MAX_PROCESSED_OPS, snapshot.processedOpIds.size)
        assertTrue("op_cap_40" in snapshot.processedOpIds)
        assertTrue(PetEconomyHelper.decodePendingOps("").isEmpty())
    }

    @Test
    fun pet91StatePreservesEconomyDefaultsAndCatalogIntegrity() {
        val state = Pet91State(
            activePetId = "otter",
            unlockedPets = setOf("chick", "kitty", "puppy", "otter", "seal"),
            processedOpIds = listOf("op_1", "op_2"),
            updatedAtMs = 123456L
        )
        assertEquals("otter", state.activePetId)
        assertTrue("otter" in state.unlockedPets)
        assertTrue("seal" in state.unlockedPets)
        assertEquals(listOf("op_1", "op_2"), state.processedOpIds)
        assertEquals(20, PetEconomyHelper.catalog.size)
        assertEquals(0, PetEconomyHelper.priceOf("chick"))
        assertEquals(0, PetEconomyHelper.priceOf("kitty"))
        assertEquals(0, PetEconomyHelper.priceOf("puppy"))
        assertTrue(PetEconomyHelper.priceOf("seal") > 0)
        assertTrue(PetEconomyHelper.priceOf("wolf") > 0)
        assertTrue(PetEconomyHelper.priceOf("frog") > 0)
        assertTrue(PetEconomyHelper.priceOf("dolphin") > 0)
        assertTrue(PetEconomyHelper.priceOf("tiger") > 0)
        assertTrue(PetEconomyHelper.priceOf("elephant") > 0)
    }
}
