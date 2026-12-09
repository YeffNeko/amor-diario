package com.example.amordiario.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingBag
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.PetGestureType
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.data.PetOutfit
import com.example.amordiario.data.PetReactionHelper
import com.example.amordiario.data.PetSpecies
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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

    var showCustomize by remember { mutableStateOf(false) }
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
                happiness = computed.effectiveHappiness,
                hunger = computed.effectiveHunger,
                gesture = null,
                hasUnreadNoteOrMessage = hasUnreadNoteOrMessage,
                partnerMoodEmoji = partnerMoodEmoji
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pet_idle")
    val idleBob by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pet_bob"
    )
    val scaleAnim by animateFloatAsState(
        targetValue = when {
            doubleTapHop -> 1.24f
            bounceTrigger -> 1.15f
            cuddleSquish -> 0.92f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        finishedListener = {
            bounceTrigger = false
            doubleTapHop = false
        },
        label = "pet_tap_scale"
    )
    val tiltAnim by animateFloatAsState(
        targetValue = when {
            doubleTapHop -> 9f
            cuddleSquish -> -7f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pet_gesture_tilt"
    )

    val containerColor = when (computed.status) {
        "deceased" -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
        "runaway", "hungry" -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f)
        else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = amorCardColors(containerColor),
        border = amorCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .pointerInput(computed.status, species.key, petName, hasUnreadNoteOrMessage, partnerMoodEmoji) {
                            if (computed.status == "active" || computed.status == "hungry") {
                                detectTapGestures(
                                    onTap = {
                                        playSound(AppSoundEffect.TAP)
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
                                        playSound(AppSoundEffect.KISS)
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
                                        playSound(AppSoundEffect.HEARTBEAT)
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
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(y = if (computed.status == "deceased") 0.dp else idleBob.dp)
                            .scale(scaleAnim)
                            .rotate(tiltAnim)
                            .padding(end = 10.dp)
                    ) {
                        CustomPetCanvas(
                            species = species,
                            outfit = outfit,
                            stage = computed.stage,
                            status = computed.status,
                            sizeDp = 88.dp
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "$petName · ${species.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Etapa ${computed.stage.stageNumber}/4: ${computed.stage.title} ${computed.stage.badgeEmoji} (Nv.${computed.level})",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Traje: ${outfit.displayName} ${outfit.emoji}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "🪙 ${computed.coins}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = {
                        playSound(AppSoundEffect.CARD_OPEN)
                        dialogTab = 1
                        showCustomize = true
                    },
                    modifier = Modifier.testTag("customize_pet_button")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Personalizar Mascota")
                }
            }

            AnimatedVisibility(visible = speechLine.isNotBlank()) {
                val reactionPrefix = when (lastGesture) {
                    PetGestureType.DOUBLE_TAP -> "💖 "
                    PetGestureType.LONG_PRESS -> "🫂 "
                    else -> "💬 "
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "$reactionPrefix\"$speechLine\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                        if (computed.status == "active" || computed.status == "hungry") {
                            Text(
                                text = "Toca · Doble toque · Mantén presionado para mimos 🐾",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
                                text = "🕊️ $petName cruzó el arcoíris",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Pasaron más de 4 días sin alimento ni cuidados. Pueden adoptar un nuevo compañero para seguir cuidándolo juntos.",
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
                                Text("Adoptar Nuevo Compañero 🥚")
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
                                text = "🐾 ¡$petName se escapó de casa!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Lleva ${computed.hoursSinceFed}h sin comer. Quedan ${computed.hoursUntilDeceased}h para rescatarlo antes de que sea demasiado tarde.",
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
                                Text("Buscar y Alimentar Ahora 🍓")
                            }
                        }
                    }
                }

                else -> {
                    if (computed.status == "hungry") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚠️ ¡Tiene hambre! Aliméntalo antes de ${computed.hoursUntilRunaway}h o podría escapar.",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    PetStatBar(label = "Amor 💖", value = computed.effectiveHappiness.toLong())
                    PetStatBar(label = "Energía ⚡", value = computed.effectiveEnergy.toLong())
                    PetStatBar(label = "Pancita 🍓", value = computed.effectiveHunger.toLong())

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.TAP)
                                bounceTrigger = true
                                speechLine = "¡Qué rico snack, gracias!"
                                onUpdatePet(
                                    species.key, petName, outfit.key,
                                    6L, 4L, 28L, true, 5L, "active", false,
                                    "¡Alimentaste a $petName! +5 XP y +8 🪙"
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_feed_button")
                        ) {
                            Text("Snack 🍓", fontFamily = AmorMetaSnasmFont)
                        }
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.SPIN)
                                bounceTrigger = true
                                speechLine = "¡Jugar juntos es lo mejor!"
                                onUpdatePet(
                                    species.key, petName, outfit.key,
                                    10L, -5L, -4L, false, 6L, null, false,
                                    "¡Jugaron con $petName! +6 XP y +8 🪙"
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_play_button")
                        ) {
                            Text("Jugar 🎾", fontFamily = AmorMetaSnasmFont)
                        }
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.SLEEP_LOG)
                                bounceTrigger = true
                                speechLine = "Zzz... recargando energía con amor"
                                onUpdatePet(
                                    species.key, petName, outfit.key,
                                    4L, 20L, 0L, false, 3L, null, false,
                                    "$petName descansó feliz +3 XP y +5 🪙"
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_rest_button")
                        ) {
                            Text("Siesta 😴", fontFamily = AmorMetaSnasmFont)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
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
                                text = "Tienda (${computed.unlockedOutfits.size}/${PetOutfit.entries.size})",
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
                                text = "Mascotas 🐾",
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

    if (showCustomize) {
        var editedName by remember(showCustomize, petName) { mutableStateOf(petName) }
        var editedSpecies by remember(showCustomize, species) { mutableStateOf(species) }
        var previewOutfit by remember(showCustomize, outfit) { mutableStateOf(outfit) }
        var selectedCategory by remember { mutableStateOf("Todos") }

        val categories = remember { listOf("Todos", "Gorros", "Trajes", "Lentes", "Bufandas", "Collares", "Coronas", "Accesorios") }
        val filteredOutfits = remember(selectedCategory) {
            if (selectedCategory == "Todos") PetOutfit.entries
            else PetOutfit.entries.filter { it.category == selectedCategory }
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
                        text = if (dialogTab == 0) "Tienda de Ropa 🛍️" else "Mascota (${PetSpecies.entries.size}) 🐾",
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = "🪙 ${computed.coins} monedas",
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
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TabRow(selectedTabIndex = dialogTab) {
                        Tab(
                            selected = dialogTab == 0,
                            onClick = {
                                playSound(AppSoundEffect.NAV_TAB)
                                dialogTab = 0
                            },
                            text = { Text("Ropa 🛍️", fontFamily = AmorMetaSnasmFont) }
                        )
                        Tab(
                            selected = dialogTab == 1,
                            onClick = {
                                playSound(AppSoundEffect.NAV_TAB)
                                dialogTab = 1
                            },
                            text = { Text("Animalitos 🐾", fontFamily = AmorMetaSnasmFont) }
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
                                    text = "Vista previa: ${previewOutfit.displayName} ${previewOutfit.emoji}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Gana 🪙 cuidándolo o completando retos diarios.",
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
                                    label = { Text(cat, fontFamily = AmorMetaSnasmFont) }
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
                                                text = if (isUnlocked) "${fit.category} · En tu armario" else "${fit.category} · Precio: ${fit.priceCoins} 🪙",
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
                                        modifier = Modifier.testTag("store_outfit_${fit.key}")
                                    ) {
                                        Text(
                                            text = when {
                                                isEquipped -> "Puesto ✓"
                                                isUnlocked -> "Equipar"
                                                canAfford -> "Comprar ${fit.priceCoins}🪙"
                                                else -> "Faltan 🪙"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = AmorMetaSnasmFont
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = editedName,
                            onValueChange = { editedName = it },
                            label = { Text("Nombre de la mascota") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Elige animalito (${PetSpecies.entries.size} modelos):",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PetSpecies.entries.forEach { sp ->
                                FilterChip(
                                    selected = editedSpecies == sp,
                                    onClick = {
                                        playSound(AppSoundEffect.CHIP_SELECT)
                                        editedSpecies = sp
                                    },
                                    label = { Text("${sp.emoji} ${sp.displayName}", fontFamily = AmorMetaSnasmFont) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (dialogTab == 1) {
                    Button(onClick = {
                        playSound(AppSoundEffect.SUCCESS)
                        val finalName = editedName.trim().ifBlank { editedSpecies.displayName }
                        speechLine = editedSpecies.soundLine
                        onUpdatePet(
                            editedSpecies.key,
                            finalName,
                            outfit.key,
                            5L,
                            0L,
                            0L,
                            false,
                            0L,
                            null,
                            false,
                            "¡Guardaste a $finalName (${editedSpecies.displayName})! 🐾"
                        )
                        showCustomize = false
                    }) {
                        Text("Guardar Mascota")
                    }
                } else {
                    TextButton(onClick = {
                        playSound(AppSoundEffect.TAP)
                        showCustomize = false
                    }) {
                        Text("Listo", fontFamily = AmorMetaSnasmFont)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    playSound(AppSoundEffect.TAP)
                    showCustomize = false
                }) {
                    Text("Cerrar", fontFamily = AmorMetaSnasmFont)
                }
            }
        )
    }
}

@Composable
private fun PetStatBar(label: String, value: Long) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$value%",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { value / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(6.dp))
        )
    }
}
