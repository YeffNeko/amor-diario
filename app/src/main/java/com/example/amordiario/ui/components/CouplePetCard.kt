package com.example.amordiario.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.Pet91Action
import com.example.amordiario.data.Pet91Engine
import com.example.amordiario.data.PetEconomyHelper
import com.example.amordiario.data.PetFamily
import com.example.amordiario.data.PetSelectionStatus
import com.example.amordiario.util.LocalSoundManager
import com.example.amordiario.data.PetCoopWeeklyEngine
import com.example.amordiario.data.PetGestureType
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.data.PetOutfit
import com.example.amordiario.data.PetReactionHelper
import com.example.amordiario.data.PetSpecies
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.PetSfxPlayer
import com.example.amordiario.util.PetSfxType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CouplePetCard(
    coupleRoom: CoupleRoomDoc?,
    daysTogether: Long,
    onUpdatePet: (
        species: String,
        petName: String,
        outfit: String,
        happinessDelta: Long,
        energyDelta: Long,
        hungerDelta: Long,
        fedNow: Boolean,
        bonusXpDelta: Long,
        forcedStatus: String?,
        resetLifecycle: Boolean,
        feedbackMessage: String?
    ) -> Unit,
    hasUnreadNoteOrMessage: Boolean = false,
    partnerMoodEmoji: String? = null,
    onPetGesture: (PetGestureType, String) -> Unit = { _, _ -> },
    onPurchaseOrEquipOutfit: (PetOutfit) -> Unit = { fit ->
        val safeRoom = coupleRoom ?: CoupleRoomDoc()
        onUpdatePet(
            safeRoom.petSpecies,
            safeRoom.petName,
            fit.key,
            4L,
            0L,
            0L,
            false,
            2L,
            null,
            false,
            "¡${fit.displayName} ${fit.emoji} equipado!"
        )
    },
    onUnlockOrSwitchPet: (speciesKey: String, petName: String, outfitKey: String, opId: String, onDone: (Boolean, String) -> Unit) -> Unit = { spKey, pName, oKey, _, onDone ->
        onUpdatePet(spKey, pName, oKey, 5L, 0L, 0L, false, 0L, null, false, "¡Guardaste a $pName! 🐾")
        onDone(true, "¡Guardaste a $pName! 🐾")
    },
    memories: List<CoupleMemoryDoc> = emptyList(),
    onSavePet91State: (jsonBody: String) -> Unit = {},
    currentUserId: String = "",
    partnerUid: String = "",
    partnerName: String = "Tu pareja",
    onSavePetCoopState: (jsonBody: String) -> Unit = {},
    onSendPetReactionToRoom: (stickerEmoji: String, label: String, message: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val computed = remember(coupleRoom, daysTogether) {
        PetLifecycleHelper.compute(coupleRoom, daysTogether)
    }
    val species = computed.species
    val outfit = computed.outfit
    val petName = computed.petName
    val scope = rememberCoroutineScope()
    val playSound = rememberPlaySound()
    val globalSoundManager = LocalSoundManager.current

    val petSfxContext = LocalContext.current
    val sfxPlayer = remember(petSfxContext) { PetSfxPlayer(petSfxContext) }
    var sfxMuted by remember { mutableStateOf(false) }
    var playingSfxType by remember(sfxPlayer) { mutableStateOf<PetSfxType?>(null) }
    val globalSoundEnabled = globalSoundManager?.soundEnabled ?: true
    LaunchedEffect(globalSoundEnabled) {
        sfxPlayer.globalMuted = !globalSoundEnabled
    }
    DisposableEffect(sfxPlayer) {
        sfxPlayer.onPlaybackChanged = { playingSfxType = it }
        onDispose {
            sfxPlayer.onPlaybackChanged = null
            sfxPlayer.release()
        }
    }

    val remotePet91Doc = remember(memories) {
        memories.firstOrNull { it.id == Pet91Engine.DOC_ID }
    }
    var pet91 by remember(coupleRoom?.id) {
        mutableStateOf(Pet91Engine.fromJson(remotePet91Doc?.body, coupleRoom))
    }
    LaunchedEffect(remotePet91Doc?.body, remotePet91Doc?.eventTimestamp) {
        if (remotePet91Doc != null) {
            val parsed = Pet91Engine.fromJson(remotePet91Doc.body, coupleRoom)
            if (parsed.updatedAtMs >= pet91.updatedAtMs) {
                pet91 = parsed
            }
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val remoteCoopDoc = remember(memories) {
        memories.firstOrNull { it.id == PetCoopWeeklyEngine.DOC_ID }
    }
    var coopState by remember(coupleRoom?.id) {
        mutableStateOf(
            remoteCoopDoc?.body?.let { PetCoopWeeklyEngine.fromJson(it) }
                ?: PetCoopWeeklyEngine.loadCache(context)
        )
    }
    LaunchedEffect(remoteCoopDoc?.body, remoteCoopDoc?.eventTimestamp) {
        if (remoteCoopDoc != null) {
            val parsed = PetCoopWeeklyEngine.fromJson(remoteCoopDoc.body)
            if (parsed.updatedAtMs >= coopState.updatedAtMs || parsed.weekKey != coopState.weekKey) {
                coopState = parsed
                PetCoopWeeklyEngine.saveCache(context, parsed)
            }
        }
    }
    var showCustomize by remember { mutableStateOf(false) }
    var showMiniGames by remember { mutableStateOf(false) }
    var dialogTab by remember { mutableIntStateOf(0) } // 0 = Tienda de Ropa, 1 = Animalitos y Nombre
    var bounceTrigger by remember { mutableStateOf(false) }
    var doubleTapHop by remember { mutableStateOf(false) }
    var cuddleSquish by remember { mutableStateOf(false) }
    var lastGesture by remember { mutableStateOf<PetGestureType?>(null) }
    var speechLine by remember(species.key, computed.status, hasUnreadNoteOrMessage, partnerMoodEmoji) {
        mutableStateOf(
            PetReactionHelper.buildContextualBubble(
                species = species,
                petName = petName,
                status = computed.status,
                happiness = pet91.happiness,
                hunger = pet91.hunger,
                gesture = null,
                hasUnreadNoteOrMessage = hasUnreadNoteOrMessage,
                partnerMoodEmoji = partnerMoodEmoji
            )
        )
    }

    fun contributeCoop(points: Int, tag: String, nowMs: Long = System.currentTimeMillis()) {
        if (currentUserId.isBlank()) return
        val res = PetCoopWeeklyEngine.addPoints(
            current = coopState,
            uid = currentUserId,
            points = points,
            contribId = "${tag}_${currentUserId.take(6)}_${nowMs / 1500L}",
            nowMs = nowMs
        ) ?: return
        val (nextCoop, justCompleted) = res
        coopState = nextCoop
        PetCoopWeeklyEngine.saveCache(context, nextCoop)
        onSavePetCoopState(nextCoop.toJson())
        if (justCompleted) {
            sfxPlayer.play(PetSfxType.MINIGAME_WIN)
            speechLine = "¡Logramos la meta semanal! Desbloqueamos ${PetCoopWeeklyEngine.REWARD_NAME}"
        }
    }

    val actionQueue = remember { mutableStateListOf<Pet91Action>() }
    var queueNotice by remember { mutableStateOf<String?>(null) }
    var activeNowMs by remember { mutableStateOf(System.currentTimeMillis()) }

    fun executePet91Action(action: Pet91Action, fromQueue: Boolean = false) {
        val now = System.currentTimeMillis()
        activeNowMs = now
        val next = Pet91Engine.applyAction(pet91, action, now)
        pet91 = next
        onSavePet91State(next.toJson())
        bounceTrigger = true

        when (action) {
            Pet91Action.EATING -> {
                sfxPlayer.playActionThenSpecies(PetSfxType.EAT, species.key)
                speechLine = "¡Qué rico snack, ñam ñam! 🍓"
                contributeCoop(6, "feed", now)
                onUpdatePet(species.key, petName, outfit.key, 6L, 4L, 26L, true, 5L, "active", false, "¡Alimentaste a $petName! +5 XP (+6 pts reto)")
            }
            Pet91Action.BATHING -> {
                sfxPlayer.playActionThenSpecies(PetSfxType.BATH, species.key)
                speechLine = "¡Burbujas frescas! Qué bien huelo 🫧"
                contributeCoop(6, "bath", now)
                onUpdatePet(species.key, petName, outfit.key, 7L, 0L, 0L, false, 4L, null, false, "¡Bañaste a $petName! +Higiene 🫧 (+6 pts reto)")
            }
            Pet91Action.PLAYING -> {
                sfxPlayer.playActionThenSpecies(PetSfxType.PLAY, species.key)
                speechLine = "¡Jugar juntos es lo mejor! 🎾"
                onUpdatePet(species.key, petName, outfit.key, 12L, -5L, -4L, false, 6L, null, false, "¡Jugaron con $petName! +6 XP")
            }
            Pet91Action.SLEEPING -> {
                sfxPlayer.playActionThenSpecies(PetSfxType.SLEEP, species.key)
                speechLine = if (next.isSleeping) "Zzz... recargando energía con amor 😴" else "¡Buenos días! Ya desperté ☀️"
                onUpdatePet(species.key, petName, outfit.key, 4L, if (next.isSleeping) 18L else 0L, 0L, false, 3L, null, false, if (next.isSleeping) "$petName está durmiendo 😴" else "$petName despertó feliz")
            }
            Pet91Action.CURING -> {
                sfxPlayer.playActionThenSpecies(PetSfxType.CURE, species.key)
                speechLine = "¡Ya me siento muchísimo mejor! Gracias 💊💖"
                contributeCoop(10, "cure", now)
                onUpdatePet(species.key, petName, outfit.key, 10L, 10L, 10L, true, 8L, "active", false, "¡Curaste a $petName! Salud restaurada 💊 (+10 pts reto)")
            }
            else -> Unit
        }
        if (fromQueue) {
            queueNotice = "Ejecutando: ${action.label} ${action.emoji}"
        }
    }

    fun requestPetAction(action: Pet91Action) {
        val now = System.currentTimeMillis()
        val running = pet91.effectiveAction(now)
        val isTimedBusy = running in setOf(Pet91Action.EATING, Pet91Action.BATHING, Pet91Action.PLAYING, Pet91Action.CURING)
        if (isTimedBusy && action != Pet91Action.CURING) {
            if (actionQueue.size < 2 && action !in actionQueue) {
                actionQueue.add(action)
                queueNotice = "En cola: ${action.label} ${action.emoji}"
                sfxPlayer.play(PetSfxType.TAP)
            } else {
                queueNotice = "Espera un segundo: ${running.label} ${running.emoji}"
            }
            return
        }
        executePet91Action(action)
    }

    // Periodic clock tick for offline decay & draining queued actions without cutting animations
    LaunchedEffect(Unit) {
        while (true) {
            delay(500L)
            val now = System.currentTimeMillis()
            activeNowMs = now
            val currentEff = pet91.effectiveAction(now)
            val isBusy = currentEff in setOf(Pet91Action.EATING, Pet91Action.BATHING, Pet91Action.PLAYING, Pet91Action.CURING)
            if (!isBusy && actionQueue.isNotEmpty()) {
                val nextAct = actionQueue.removeAt(0)
                executePet91Action(nextAct, fromQueue = true)
            } else if (!isBusy && queueNotice != null) {
                queueNotice = null
            }
            if (now - pet91.lastTickAt >= 60_000L) {
                val decayed = Pet91Engine.applyOfflineDecay(pet91, now)
                if (decayed.isSick && !pet91.isSick) {
                    sfxPlayer.play(PetSfxType.SICK)
                }
                pet91 = decayed
            }
        }
    }

    val petContext = LocalContext.current
    val animationsEnabled = remember(petContext) {
        Settings.Global.getFloat(
            petContext.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    }

    val effectiveAction = pet91.effectiveAction(activeNowMs)
    val infiniteTransition = rememberInfiniteTransition(label = "pet_idle")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Restart
        ),
        label = "pet_action_phase"
    )
    val rawIdleBob by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (effectiveAction == Pet91Action.PLAYING) 520 else 1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pet_bob"
    )
    val isSealPlaying = animationsEnabled && playingSfxType == PetSfxType.SPECIES_SEAL
    val isSpeciesPlaying = animationsEnabled && playingSfxType in PetSfxPlayer.ALL_SPECIES_SFX
    val sfxPulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSealPlaying) 640 else 780),
            repeatMode = RepeatMode.Restart
        ),
        label = "pet_sfx_pulse"
    )
    val sfxWave = if (isSpeciesPlaying) sin(sfxPulsePhase * 2f * PI.toFloat()) else 0f
    val sfxBounceOffset = when {
        isSealPlaying -> -6.5f * kotlin.math.abs(sfxWave)
        isSpeciesPlaying -> -3.5f * kotlin.math.abs(sfxWave)
        else -> 0f
    }
    val sfxTilt = when {
        isSealPlaying -> 9.5f * sfxWave
        isSpeciesPlaying -> 4.5f * sfxWave
        else -> 0f
    }
    val sfxScale = when {
        isSealPlaying -> 1f + 0.08f * kotlin.math.abs(sfxWave)
        isSpeciesPlaying -> 1f + 0.04f * kotlin.math.abs(sfxWave)
        else -> 1f
    }
    val idleBob = if (animationsEnabled) rawIdleBob else 0f
    val scaleAnim by animateFloatAsState(
        targetValue = when {
            !animationsEnabled -> 1f
            doubleTapHop -> 1.24f
            bounceTrigger -> 1.15f
            cuddleSquish -> 0.92f
            else -> 1f
        },
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        } else {
            snap()
        },
        finishedListener = {
            bounceTrigger = false
            doubleTapHop = false
        },
        label = "pet_tap_scale"
    )
    val tiltAnim by animateFloatAsState(
        targetValue = when {
            !animationsEnabled -> 0f
            doubleTapHop -> 9f
            cuddleSquish -> -7f
            effectiveAction == Pet91Action.SICK -> -4f
            else -> 0f
        },
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        } else {
            snap()
        },
        label = "pet_gesture_tilt"
    )

    val containerColor = when {
        computed.status == "deceased" -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
        pet91.isSick -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.52f)
        computed.status == "runaway" || computed.status == "hungry" -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.44f)
        else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.62f)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(amorCardShape()),
        shape = amorCardShape(),
        colors = amorCardColors(containerColor),
        border = amorCardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .pointerInput(computed.status, species.key, petName, hasUnreadNoteOrMessage, partnerMoodEmoji) {
                            if (computed.status == "active" || computed.status == "hungry") {
                                detectTapGestures(
                                    onTap = {
                                        sfxPlayer.playSpecies(species.key)
                                        bounceTrigger = true
                                        lastGesture = PetGestureType.TAP
                                        val line = PetReactionHelper.buildContextualBubble(
                                            species = species,
                                            petName = petName,
                                            status = computed.status,
                                            happiness = computed.effectiveHappiness,
                                            hunger = computed.effectiveHunger,
                                            gesture = PetGestureType.TAP,
                                            hasUnreadNoteOrMessage = hasUnreadNoteOrMessage,
                                            partnerMoodEmoji = partnerMoodEmoji
                                        )
                                        speechLine = line
                                        onPetGesture(PetGestureType.TAP, line)
                                    },
                                    onDoubleTap = {
                                        sfxPlayer.playSpecies(species.key)
                                        doubleTapHop = true
                                        lastGesture = PetGestureType.DOUBLE_TAP
                                        val line = PetReactionHelper.buildContextualBubble(
                                            species = species,
                                            petName = petName,
                                            status = computed.status,
                                            happiness = computed.effectiveHappiness,
                                            hunger = computed.effectiveHunger,
                                            gesture = PetGestureType.DOUBLE_TAP,
                                            hasUnreadNoteOrMessage = hasUnreadNoteOrMessage,
                                            partnerMoodEmoji = partnerMoodEmoji
                                        )
                                        speechLine = line
                                        onPetGesture(PetGestureType.DOUBLE_TAP, line)
                                    },
                                    onLongPress = {
                                        sfxPlayer.playSpecies(species.key)
                                        cuddleSquish = true
                                        lastGesture = PetGestureType.LONG_PRESS
                                        val line = PetReactionHelper.buildContextualBubble(
                                            species = species,
                                            petName = petName,
                                            status = computed.status,
                                            happiness = computed.effectiveHappiness,
                                            hunger = computed.effectiveHunger,
                                            gesture = PetGestureType.LONG_PRESS,
                                            hasUnreadNoteOrMessage = hasUnreadNoteOrMessage,
                                            partnerMoodEmoji = partnerMoodEmoji
                                        )
                                        speechLine = line
                                        onPetGesture(PetGestureType.LONG_PRESS, line)
                                        scope.launch {
                                            delay(950L)
                                            cuddleSquish = false
                                        }
                                    }
                                )
                            }
                        }
                        .testTag("pet_avatar_tap")
                ) {
                    val sfxRingColor = if (isSealPlaying) Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(104.dp)
                    ) {
                        if (isSpeciesPlaying) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .scale(1f + sfxPulsePhase * if (isSealPlaying) 0.28f else 0.18f)
                                    .border(
                                        width = if (isSealPlaying) 2.5.dp else 1.8.dp,
                                        color = sfxRingColor.copy(alpha = (1f - sfxPulsePhase) * if (isSealPlaying) 0.85f else 0.55f),
                                        shape = CircleShape
                                    )
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(96.dp)
                                .shadow(
                                    elevation = 8.dp,
                                    shape = CircleShape,
                                    ambientColor = (if (isSealPlaying) Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary).copy(alpha = 0.28f),
                                    spotColor = Color.Black.copy(alpha = 0.28f)
                                )
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                            if (isSealPlaying) Color(0xFF38BDF8).copy(alpha = 0.28f)
                                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.56f)
                                        )
                                    )
                                )
                                .border(
                                    width = if (isSealPlaying) 2.2.dp else 1.6.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.55f),
                                            (if (isSealPlaying) Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary).copy(alpha = if (isSealPlaying) 0.82f else 0.36f)
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .offset(y = (if (computed.status == "deceased") 0f else idleBob + sfxBounceOffset).dp)
                                    .scale(scaleAnim * sfxScale)
                                    .rotate(tiltAnim + sfxTilt)
                            ) {
                                CustomPetCanvas(
                                    species = species,
                                    outfit = outfit,
                                    stage = computed.stage,
                                    status = computed.status,
                                    activeAction = effectiveAction.key,
                                    isSick = pet91.isSick,
                                    animPhase = animPhase,
                                    sizeDp = 82.dp
                                )
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "$petName · ${species.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(
                                R.string.pet_stage_fmt,
                                computed.stage.stageNumber,
                                computed.stage.title,
                                computed.stage.badgeEmoji,
                                computed.level
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.pet_outfit_fmt, outfit.displayName, outfit.emoji),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.30f)
                                )
                            ) {
                                Text(
                                    text = "🪙 ${computed.coins}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.56f),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
                    )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        IconButton(
                            onClick = {
                                sfxMuted = !sfxMuted
                                sfxPlayer.isMuted = sfxMuted
                                if (!sfxMuted) sfxPlayer.play(PetSfxType.TAP)
                            },
                            modifier = Modifier.testTag("pet_sfx_mute_button")
                        ) {
                            Icon(
                                imageVector = if (sfxMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (sfxMuted) "Activar sonidos de mascota" else "Silenciar sonidos de mascota",
                                tint = if (sfxMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = {
                                playSound(AppSoundEffect.CARD_OPEN)
                                dialogTab = 1
                                showCustomize = true
                            },
                            modifier = Modifier.testTag("customize_pet_button")
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = stringResource(R.string.pet_customize_desc),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = speechLine.isNotBlank()) {
                val reactionPrefix = when (lastGesture) {
                    PetGestureType.DOUBLE_TAP -> "💖 "
                    PetGestureType.LONG_PRESS -> "🫂 "
                    else -> "💬 "
                }
                Surface(
                    shape = amorSubcardShape(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                    ),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "$reactionPrefix\"$speechLine\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (computed.status == "active" || computed.status == "hungry") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Tap", "Doble tap", "Mantener").forEach { gestureLabel ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        border = BorderStroke(
                                            0.8.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)
                                        )
                                    ) {
                                        Text(
                                            text = gestureLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = AmorMetaSnasmFont,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            FilledTonalButton(
                                onClick = {
                                    sfxPlayer.playSpecies(species.key)
                                    bounceTrigger = true
                                    onSendPetReactionToRoom(
                                        species.emoji,
                                        "$petName (${species.displayName})",
                                        speechLine.ifBlank { species.soundLine }
                                    )
                                },
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pet_send_reaction_room_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.pet_send_reaction_btn)
                                        .replace("💬", "")
                                        .trim(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            when (computed.status) {
                "deceased" -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.pet_deceased_title_fmt, petName),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.pet_deceased_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.SUCCESS)
                                    bounceTrigger = true
                                    onUpdatePet(
                                        species.key, petName, outfit.key,
                                        0L, 0L, 0L, true, 0L, "active", true,
                                        "¡Adoptaron de nuevo a $petName con todo su amor! 🥚💖"
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("pet_adopt_new_button")
                            ) {
                                Text(stringResource(R.string.pet_adopt_btn))
                            }
                        }
                    }
                }

                "runaway" -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.pet_runaway_title_fmt, petName),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = stringResource(R.string.pet_runaway_body_fmt, computed.hoursSinceFed, computed.hoursUntilDeceased),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.SUCCESS)
                                    bounceTrigger = true
                                    speechLine = "¡Volví a casa! Gracias por buscarme 💖"
                                    onUpdatePet(
                                        species.key, petName, outfit.key,
                                        35L, 30L, 75L, true, 10L, "active", false,
                                        "¡Rescataron y alimentaron a $petName! 🍓🏡"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("pet_rescue_button")
                            ) {
                                Text(stringResource(R.string.pet_rescue_btn))
                            }
                        }
                    }
                }

                else -> {
                    if (pet91.isSick) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🤒 $petName está enfermito. Dale Medicina 💊 y báñalo para recuperar su salud.",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    } else if (computed.status == "hungry") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.pet_hungry_warn_fmt, computed.hoursUntilRunaway),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = !queueNotice.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⏳ ${queueNotice.orEmpty()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Surface(
                        shape = amorSubcardShape(),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.56f),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PetStatBar(label = stringResource(R.string.pet_stat_love), value = pet91.happiness.toLong())
                            PetStatBar(label = stringResource(R.string.pet_stat_energy), value = pet91.energy.toLong())
                            PetStatBar(label = stringResource(R.string.pet_stat_belly), value = pet91.hunger.toLong())
                            PetStatBar(label = "🫧 Higiene", value = pet91.hygiene.toLong())
                            PetStatBar(
                                label = if (pet91.isSick) "🤒 Salud (¡Enfermo!)" else "💚 Salud",
                                value = pet91.health.toLong()
                            )
                        }
                    }

                    if (coopState.equippedEffect && coopState.isCompleted) {
                        Text(
                            text = "Efecto equipado: ${PetCoopWeeklyEngine.REWARD_NAME}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    WeeklyPetCoopSection(
                        coop = coopState,
                        myUid = currentUserId,
                        partnerUid = partnerUid,
                        partnerName = partnerName,
                        onToggleEquipEffect = {
                            val toggled = PetCoopWeeklyEngine.toggleEquipped(coopState)
                            coopState = toggled
                            PetCoopWeeklyEngine.saveCache(context, toggled)
                            onSavePetCoopState(toggled.toJson())
                            sfxPlayer.play(PetSfxType.TAP)
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { requestPetAction(Pet91Action.EATING) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_feed_button")
                        ) {
                            Text("🍓 Comer", fontFamily = AmorMetaSnasmFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { requestPetAction(Pet91Action.BATHING) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_bath_button")
                        ) {
                            Text("🫧 Bañar", fontFamily = AmorMetaSnasmFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { requestPetAction(Pet91Action.SLEEPING) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_rest_button")
                        ) {
                            Text(if (pet91.isSleeping) "☀️ Despertar" else "😴 Dormir", fontFamily = AmorMetaSnasmFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                sfxPlayer.play(PetSfxType.PLAY)
                                showMiniGames = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_minigames_button")
                        ) {
                            Icon(Icons.Default.SportsEsports, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Minijuegos", fontFamily = AmorMetaSnasmFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (pet91.isSick || pet91.health < 75) {
                            Button(
                                onClick = { requestPetAction(Pet91Action.CURING) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pet_medicine_button")
                            ) {
                                Text("💊 Medicina", fontFamily = AmorMetaSnasmFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { requestPetAction(Pet91Action.PLAYING) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pet_play_button")
                            ) {
                                Text(stringResource(R.string.pet_btn_play), fontFamily = AmorMetaSnasmFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.CARD_OPEN)
                                dialogTab = 0
                                showCustomize = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_clothing_store_button")
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.pet_btn_store_fmt, computed.unlockedOutfits.size, PetOutfit.entries.size),
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.CARD_OPEN)
                                dialogTab = 1
                                showCustomize = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("pet_wardrobe_button")
                        ) {
                            Text(
                                text = stringResource(R.string.pet_btn_pets),
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMiniGames) {
        PetMiniGamesDialog(
            petName = petName,
            petEmoji = species.emoji,
            sfxPlayer = sfxPlayer,
            sfxMuted = sfxMuted,
            onToggleMute = {
                sfxMuted = !sfxMuted
                sfxPlayer.isMuted = sfxMuted
            },
            onWinReward = { gameName, happy, hunger, hygiene, energy ->
                val rewarded = Pet91Engine.applyMiniGameReward(pet91, happy, hunger, hygiene, energy)
                pet91 = rewarded
                onSavePet91State(rewarded.toJson())
                val coopPts = if (gameName.contains("Ritmo", ignoreCase = true)) 12 else 10
                contributeCoop(coopPts, "mg_${gameName.take(6).lowercase()}", System.currentTimeMillis())
                bounceTrigger = true
                speechLine = "¡Qué divertido $gameName! 🎉"
                onUpdatePet(
                    species.key, petName, outfit.key,
                    happy.toLong(), energy.toLong(), hunger.toLong(), false, 8L, null, false,
                    "¡Ganaste en $gameName! +8 XP y +$coopPts pts reto 🪙"
                )
            },
            onDismiss = { showMiniGames = false }
        )
    }

    if (showCustomize) {
        var editedName by remember(showCustomize, petName) { mutableStateOf(petName) }
        var editedSpecies by remember(showCustomize, species) { mutableStateOf(species) }
        var previewOutfit by remember(showCustomize, outfit) { mutableStateOf(outfit) }
        var selectedCategory by remember { mutableStateOf("Todos") }
        var selectedFamilyKey by remember { mutableStateOf("all") }
        var petTxBusy by remember { mutableStateOf(false) }
        var petTxError by remember { mutableStateOf<String?>(null) }
        val effectiveUnlockedPets = remember(pet91.unlockedPets, species.key) {
            PetEconomyHelper.effectiveUnlockedPets(pet91.unlockedPets, species.key)
        }
        val previewStatus = remember(editedSpecies, computed.coins, effectiveUnlockedPets, species.key) {
            PetEconomyHelper.evaluateSelection(
                speciesKey = editedSpecies.key,
                coins = computed.coins,
                unlockedPets = effectiveUnlockedPets,
                activePetId = species.key
            )
        }
        val previewPrice = PetEconomyHelper.priceOf(editedSpecies.key)

        val categories = remember { listOf("Todos", "Gorros", "Trajes", "Lentes", "Bufandas", "Collares", "Coronas", "Accesorios") }
        val filteredOutfits = remember(selectedCategory) {
            if (selectedCategory == "Todos") PetOutfit.entries
            else PetOutfit.entries.filter { it.category == selectedCategory }
        }
        val visibleSpecies = remember(selectedFamilyKey) {
            if (selectedFamilyKey == "all") PetSpecies.entries
            else PetSpecies.entries.filter { PetEconomyHelper.familyOf(it.key).key == selectedFamilyKey }
        }

        AlertDialog(
            onDismissRequest = {
                playSound(AppSoundEffect.TAP)
                showCustomize = false
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (dialogTab == 0) {
                            stringResource(R.string.pet_dialog_store_title)
                        } else {
                            stringResource(R.string.pet_dialog_pets_title_fmt, PetSpecies.entries.size)
                        },
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.pet_coins_fmt, computed.coins),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TabRow(selectedTabIndex = dialogTab) {
                        Tab(
                            selected = dialogTab == 0,
                            onClick = {
                                playSound(AppSoundEffect.NAV_TAB)
                                dialogTab = 0
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                            text = {
                                Text(
                                    stringResource(R.string.pet_tab_clothes),
                                    fontFamily = AmorMetaSnasmFont,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                        Tab(
                            selected = dialogTab == 1,
                            onClick = {
                                playSound(AppSoundEffect.NAV_TAB)
                                dialogTab = 1
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                            text = {
                                Text(
                                    stringResource(R.string.pet_tab_animals),
                                    fontFamily = AmorMetaSnasmFont,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CustomPetCanvas(
                                species = editedSpecies,
                                outfit = previewOutfit,
                                stage = computed.stage,
                                status = if (computed.status == "runaway" || computed.status == "deceased") "active" else computed.status,
                                sizeDp = 84.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${editedName.ifBlank { editedSpecies.displayName }} · ${editedSpecies.displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.pet_preview_outfit_fmt, previewOutfit.displayName, previewOutfit.emoji),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.pet_earn_coins_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (dialogTab == 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = {
                                        playSound(AppSoundEffect.CHIP_SELECT)
                                        selectedCategory = cat
                                    },
                                    label = {
                                        Text(
                                            cat,
                                            fontFamily = AmorMetaSnasmFont,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        filteredOutfits.forEach { fit ->
                            val isUnlocked = fit.key in computed.unlockedOutfits || fit.priceCoins == 0
                            val isEquipped = fit == outfit
                            val canAfford = computed.coins >= fit.priceCoins
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isEquipped) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    }
                                ),
                                border = if (previewOutfit == fit) {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        playSound(AppSoundEffect.TAP)
                                        previewOutfit = fit
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(fit.emoji, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(fit.displayName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                text = if (isUnlocked) {
                                                    stringResource(R.string.pet_wardrobe_unlocked_fmt, fit.category)
                                                } else {
                                                    stringResource(R.string.pet_wardrobe_price_fmt, fit.category, fit.priceCoins)
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = AmorMetaSnasmFont,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            playSound(AppSoundEffect.SUCCESS)
                                            previewOutfit = fit
                                            onPurchaseOrEquipOutfit(fit)
                                        },
                                        enabled = isUnlocked || canAfford,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("store_outfit_${fit.key}")
                                    ) {
                                        Text(
                                            text = when {
                                                isEquipped -> stringResource(R.string.pet_outfit_equipped)
                                                isUnlocked -> stringResource(R.string.pet_outfit_equip)
                                                canAfford -> stringResource(R.string.pet_outfit_buy_fmt, fit.priceCoins)
                                                else -> stringResource(R.string.pet_outfit_need_coins)
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = AmorMetaSnasmFont,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = editedName,
                            onValueChange = { editedName = it },
                            label = { Text(stringResource(R.string.pet_field_name)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "${stringResource(R.string.pet_choose_species_fmt, PetSpecies.entries.size)} · Desbloqueadas ${effectiveUnlockedPets.size}/${PetSpecies.entries.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Vista previa sin costo · se cobra solo al confirmar",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val famTabs = listOf(
                                "all" to "Todas",
                                PetFamily.CLASSIC.key to "${PetFamily.CLASSIC.emoji} ${PetFamily.CLASSIC.label}",
                                PetFamily.FOREST.key to "${PetFamily.FOREST.emoji} ${PetFamily.FOREST.label}",
                                PetFamily.AQUATIC.key to "${PetFamily.AQUATIC.emoji} ${PetFamily.AQUATIC.label}",
                                PetFamily.WILD.key to "${PetFamily.WILD.emoji} ${PetFamily.WILD.label}"
                            )
                            famTabs.forEach { (fKey, fLabel) ->
                                FilterChip(
                                    selected = selectedFamilyKey == fKey,
                                    onClick = {
                                        playSound(AppSoundEffect.CHIP_SELECT)
                                        selectedFamilyKey = fKey
                                    },
                                    label = {
                                        Text(
                                            text = fLabel,
                                            fontFamily = AmorMetaSnasmFont,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        if (!petTxError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = petTxError.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            visibleSpecies.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { sp ->
                                        val fam = PetEconomyHelper.familyOf(sp.key)
                                        val price = PetEconomyHelper.priceOf(sp.key)
                                        val st = PetEconomyHelper.evaluateSelection(
                                            speciesKey = sp.key,
                                            coins = computed.coins,
                                            unlockedPets = effectiveUnlockedPets,
                                            activePetId = species.key
                                        )
                                        val isPreview = editedSpecies == sp
                                        val famTint = when (fam) {
                                            PetFamily.CLASSIC -> MaterialTheme.colorScheme.primaryContainer
                                            PetFamily.FOREST -> MaterialTheme.colorScheme.secondaryContainer
                                            PetFamily.AQUATIC -> MaterialTheme.colorScheme.tertiaryContainer
                                            PetFamily.WILD -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                        val stateLabel = when (st) {
                                            PetSelectionStatus.ACTIVE -> "● Activa"
                                            PetSelectionStatus.UNLOCKED -> "✓ Desbloqueada"
                                            PetSelectionStatus.CAN_UNLOCK -> "🔒 $price 🪙"
                                            PetSelectionStatus.INSUFFICIENT_COINS -> "🔒 $price 🪙"
                                        }
                                        val stateColor = when (st) {
                                            PetSelectionStatus.ACTIVE -> MaterialTheme.colorScheme.primary
                                            PetSelectionStatus.UNLOCKED -> MaterialTheme.colorScheme.secondary
                                            PetSelectionStatus.CAN_UNLOCK -> MaterialTheme.colorScheme.tertiary
                                            PetSelectionStatus.INSUFFICIENT_COINS -> MaterialTheme.colorScheme.error
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (st == PetSelectionStatus.ACTIVE) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                width = if (isPreview) 2.dp else 1.dp,
                                                color = if (isPreview) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 68.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    sfxPlayer.playSpecies(sp.key)
                                                    editedSpecies = sp
                                                    petTxError = null
                                                }
                                                .testTag("pet_species_card_${sp.key}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(sp.emoji, fontSize = 22.sp)
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = famTint
                                                    ) {
                                                        Text(
                                                            text = "${fam.emoji} ${fam.label}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = sp.displayName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = stateLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontFamily = AmorMetaSnasmFont,
                                                    fontWeight = FontWeight.Bold,
                                                    color = stateColor,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (dialogTab == 1) {
                    val confirmText = when (previewStatus) {
                        PetSelectionStatus.ACTIVE -> "Guardar nombre"
                        PetSelectionStatus.UNLOCKED -> "Activar ${editedSpecies.emoji}"
                        PetSelectionStatus.CAN_UNLOCK -> "Desbloquear · $previewPrice 🪙"
                        PetSelectionStatus.INSUFFICIENT_COINS -> "Faltan ${previewPrice - computed.coins} 🪙"
                    }
                    Button(
                        enabled = !petTxBusy && previewStatus != PetSelectionStatus.INSUFFICIENT_COINS,
                        onClick = {
                            val finalName = editedName.trim().ifBlank { editedSpecies.displayName }
                            petTxBusy = true
                            petTxError = null
                            val opId = PetEconomyHelper.newOpId("pet")
                            onUnlockOrSwitchPet(editedSpecies.key, finalName, outfit.key, opId) { ok, msg ->
                                petTxBusy = false
                                if (ok) {
                                    sfxPlayer.playSpecies(editedSpecies.key)
                                    bounceTrigger = true
                                    speechLine = editedSpecies.soundLine
                                    showCustomize = false
                                } else {
                                    playSound(AppSoundEffect.ERROR)
                                    petTxError = msg
                                }
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pet_confirm_species_button")
                    ) {
                        Text(
                            text = if (petTxBusy) "Guardando..." else confirmText,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    TextButton(
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            showCustomize = false
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            stringResource(R.string.pet_done_btn),
                            fontFamily = AmorMetaSnasmFont,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        showCustomize = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        stringResource(R.string.pet_close_btn),
                        fontFamily = AmorMetaSnasmFont,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        )
    }
}

@Composable
private fun PetStatBar(label: String, value: Long) {
    val clamped = value.coerceIn(0L, 100L)
    val fraction = clamped / 100f
    val fillStart = when {
        clamped < 30L -> MaterialTheme.colorScheme.error
        clamped < 60L -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    val fillEnd = when {
        clamped < 30L -> MaterialTheme.colorScheme.error.copy(alpha = 0.80f)
        clamped < 60L -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.secondary
    }
    val valueColor = when {
        clamped < 30L -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.82f))
                .border(
                    width = 0.8.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(999.dp)
                )
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(fillStart, fillEnd)
                            )
                        )
                ) {
                    // Subtle upper specular sheen for tactile 3D depth
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .align(Alignment.TopStart)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                }
            }
        }
    }
}
