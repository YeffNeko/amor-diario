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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.data.PetOutfit
import com.example.amordiario.data.PetSpecies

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
    modifier: Modifier = Modifier
) {
    val computed = remember(coupleRoom, daysTogether) {
        PetLifecycleHelper.compute(coupleRoom, daysTogether)
    }
    val species = computed.species
    val outfit = computed.outfit
    val petName = computed.petName

    var showCustomize by remember { mutableStateOf(false) }
    var bounceTrigger by remember { mutableStateOf(false) }
    var speechLine by remember(species.key, computed.status) {
        mutableStateOf(
            when (computed.status) {
                "deceased" -> "Siempre vivirá en los recuerdos de su amor 🕊️"
                "runaway" -> "Salió a buscar comida... ¡llámalo pronto!"
                "hungry" -> "¡Mi pancita suena! Necesito un snack pronto 🍓"
                else -> species.soundLine
            }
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
        targetValue = if (bounceTrigger) 1.16f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        finishedListener = { bounceTrigger = false },
        label = "pet_tap_scale"
    )

    val containerColor = when (computed.status) {
        "deceased" -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
        "runaway", "hungry" -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f)
        else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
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
                        .clickable(enabled = computed.status == "active" || computed.status == "hungry") {
                            bounceTrigger = true
                            speechLine = species.soundLine
                            onUpdatePet(
                                species.key, petName, outfit.key,
                                5L, 0L, 0L, false, 2L, null, false,
                                "$petName dice: ${species.soundLine}"
                            )
                        }
                        .testTag("pet_avatar_tap")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(y = if (computed.status == "deceased") 0.dp else idleBob.dp)
                            .scale(scaleAnim)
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
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Etapa ${computed.stage.stageNumber}/4: ${computed.stage.title} ${computed.stage.badgeEmoji} (Nv.${computed.level})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Traje: ${outfit.displayName} ${outfit.emoji} · Crece con sus ${computed.relationshipDays} días",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = { showCustomize = true },
                    modifier = Modifier.testTag("customize_pet_button")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Personalizar Mascota")
                }
            }

            AnimatedVisibility(visible = speechLine.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💬 \"$speechLine\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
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
                                bounceTrigger = true
                                speechLine = "¡Qué rico snack, gracias!"
                                onUpdatePet(
                                    species.key, petName, outfit.key,
                                    6L, 4L, 28L, true, 5L, "active", false,
                                    "¡Alimentaste a $petName! +5 XP de crecimiento 🍓"
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_feed_button")
                        ) {
                            Text("Snack 🍓")
                        }
                        OutlinedButton(
                            onClick = {
                                bounceTrigger = true
                                speechLine = "¡Jugar juntos es lo mejor!"
                                onUpdatePet(
                                    species.key, petName, outfit.key,
                                    10L, -5L, -4L, false, 6L, null, false,
                                    "¡Jugaron con $petName! +6 XP 🎾"
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_play_button")
                        ) {
                            Text("Jugar 🎾")
                        }
                        OutlinedButton(
                            onClick = {
                                bounceTrigger = true
                                speechLine = "Zzz... recargando energía con amor"
                                onUpdatePet(
                                    species.key, petName, outfit.key,
                                    4L, 20L, 0L, false, 3L, null, false,
                                    "$petName descansó feliz +3 XP 😴"
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pet_rest_button")
                        ) {
                            Text("Siesta 😴")
                        }
                    }

                    Button(
                        onClick = { showCustomize = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("pet_wardrobe_button")
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Elegir entre ${PetSpecies.entries.size} Animalitos y Trajes 🐾")
                    }
                }
            }
        }
    }

    if (showCustomize) {
        var editedName by remember(showCustomize, petName) { mutableStateOf(petName) }
        var editedSpecies by remember(showCustomize, species) { mutableStateOf(species) }
        var editedOutfit by remember(showCustomize, outfit) { mutableStateOf(outfit) }

        AlertDialog(
            onDismissRequest = { showCustomize = false },
            title = { Text("Mascota de la Pareja 🐾", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                                outfit = editedOutfit,
                                stage = computed.stage,
                                status = if (computed.status == "runaway" || computed.status == "deceased") "active" else computed.status,
                                sizeDp = 82.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${editedName.ifBlank { editedSpecies.displayName }} · ${editedSpecies.displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${editedOutfit.displayName} ${editedOutfit.emoji}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        label = { Text("Nombre de la mascota") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Elige animalito (${PetSpecies.entries.size} modelos):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PetSpecies.entries.forEach { sp ->
                            FilterChip(
                                selected = editedSpecies == sp,
                                onClick = { editedSpecies = sp },
                                label = { Text("${sp.emoji} ${sp.displayName}") }
                            )
                        }
                    }

                    Text("Elige traje centrado:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PetOutfit.entries.forEach { fit ->
                            FilterChip(
                                selected = editedOutfit == fit,
                                onClick = { editedOutfit = fit },
                                label = { Text("${fit.emoji} ${fit.displayName}") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val finalName = editedName.trim().ifBlank { editedSpecies.displayName }
                    speechLine = editedSpecies.soundLine
                    onUpdatePet(
                        editedSpecies.key,
                        finalName,
                        editedOutfit.key,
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
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomize = false }) {
                    Text("Cancelar")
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
