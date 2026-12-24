package com.example.amordiario.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.data.ChallengeHistoryEngine
import com.example.amordiario.data.PetCoopWeeklyEngine
import com.example.amordiario.data.ScreenInvasionEngine
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun isReducedMotionEnabled(context: android.content.Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale == 0f
    } catch (_: Exception) {
        false
    }
}

/**
 * Non-blocking floating overlay for bidirectional screen invasions.
 * Uses only the compact card surface for pointer hits so navigation & dialogs are never blocked.
 */
@Composable
fun ScreenInvasionOverlay(
    event: ScreenInvasionEngine.InvasionEvent?,
    partnerName: String,
    isAppForeground: Boolean,
    onDismiss: () -> Unit,
    onReturnInvasion: () -> Unit,
    onSendLoveTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reducedMotion = remember(context) { isReducedMotionEnabled(context) }

    val bobOffset: Float
    val tiltDeg: Float
    if (event != null && isAppForeground && !reducedMotion) {
        val inf = rememberInfiniteTransition(label = "invasion_bob")
        val animBob by inf.animateFloat(
            initialValue = -5f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "bob"
        )
        val animTilt by inf.animateFloat(
            initialValue = -5f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(tween(1150), RepeatMode.Reverse),
            label = "tilt"
        )
        bobOffset = animBob
        tiltDeg = animTilt
    } else {
        bobOffset = 0f
        tiltDeg = 0f
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = event != null && isAppForeground,
            enter = if (reducedMotion) fadeIn(tween(120)) else fadeIn(tween(180)) + scaleIn(tween(220), 0.85f),
            exit = if (reducedMotion) fadeOut(tween(120)) else fadeOut(tween(160)) + scaleOut(tween(160), 0.9f),
            modifier = Modifier
                .padding(top = 84.dp, start = 16.dp, end = 16.dp)
                .widthIn(max = 360.dp)
        ) {
            if (event != null) {
                val isLove = event.kind == "love_tap"
                Surface(
                    shape = RoundedCornerShape(22.dp, 8.dp, 22.dp, 8.dp),
                    color = if (isLove) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (isLove) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                    border = BorderStroke(
                        1.5.dp,
                        if (isLove) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    ),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("screen_invasion_overlay")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = event.sticker,
                                fontSize = 36.sp,
                                modifier = Modifier
                                    .offset(y = bobOffset.dp)
                                    .rotate(tiltDeg)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isLove) "Cariño de $partnerName" else "¡Invasión de $partnerName!",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmorDisplayLetterFont),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = event.reaction.ifBlank { event.label },
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("invasion_dismiss_button")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Espantar invasión")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onReturnInvasion,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("invasion_return_button")
                            ) {
                                Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Devolver", fontFamily = AmorMetaSnasmFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = onSendLoveTap,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("invasion_love_button")
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Cariño", fontFamily = AmorMetaSnasmFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SendInvasionDialog(
    partnerName: String,
    isLinked: Boolean,
    cooldownRemainingSec: Int,
    onSend: (sticker: String, label: String, reaction: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(ScreenInvasionEngine.STICKERS.first()) }
    var reaction by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Invadir pantalla de $partnerName",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorDisplayLetterFont),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!isLinked) {
                    Text(
                        text = "Vincula a tu pareja por @usuario o código antes de enviar invasiones.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Text("Elige un sticker o criatura:", style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScreenInvasionEngine.STICKERS.forEach { opt ->
                        FilterChip(
                            selected = selected == opt,
                            onClick = { selected = opt },
                            label = {
                                Text(
                                    "${opt.emoji} ${opt.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = reaction,
                    onValueChange = { reaction = it.take(60) },
                    label = { Text("Reacción corta (opcional)") },
                    placeholder = { Text("Ej: ¡Llegué a saludar!") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("invasion_reaction_input")
                )
                if (cooldownRemainingSec > 0) {
                    Text(
                        text = "Espera ${cooldownRemainingSec}s para enviar otra invasión.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSend(selected.emoji, selected.label, reaction.trim())
                    onDismiss()
                },
                enabled = isLinked && cooldownRemainingSec <= 0,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("send_invasion_confirm_button")
            ) {
                Text("Enviar ${selected.emoji}")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
fun ChallengeHistoryCard(
    history: ChallengeHistoryEngine.HistoryState,
    myUid: String,
    partnerName: String,
    isLinked: Boolean,
    onOpenInvasion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFmt = remember { SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()) }
    Card(
        shape = amorCardShape(),
        border = amorCardBorder(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .testTag("challenge_history_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Historial de retos",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorDisplayLetterFont),
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onOpenInvasion,
                    enabled = isLinked,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_invasion_button")
                ) {
                    Text("🐙 Invadir", fontFamily = AmorMetaSnasmFont, maxLines = 1)
                }
            }

            if (history.entries.isEmpty()) {
                Surface(
                    shape = amorSubcardShape(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Aún no hay partidas registradas. Juega 3 en raya, Conecta 4, Piedra, papel o tijera o Reto de besos para estrenar el historial.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                val myStreak = history.streakFor(myUid)
                if (myStreak > 0) {
                    Text(
                        text = "🔥 Tu racha actual: $myStreak victoria${if (myStreak == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                history.entries.take(5).forEach { entry ->
                    val outcome = when {
                        entry.winnerUid == "DRAW" -> "Empate"
                        entry.winnerUid == myUid -> "Ganaste"
                        else -> "Ganó $partnerName"
                    }
                    Surface(
                        shape = amorSubcardShape(),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${ChallengeHistoryEngine.modeLabel(entry.mode)} · $outcome",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (entry.ts > 0L) dateFmt.format(Date(entry.ts)) else "Sincronizando…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (entry.summary.isNotBlank()) {
                                Text(
                                    text = entry.summary,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyPetCoopSection(
    coop: PetCoopWeeklyEngine.CoopState,
    myUid: String,
    partnerUid: String,
    partnerName: String,
    onToggleEquipEffect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val myPts = coop.pointsFor(myUid)
    val partnerPts = coop.pointsFor(partnerUid)
    Surface(
        shape = amorSubcardShape(),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("pet_coop_weekly_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Reto semanal (${coop.weekKey})",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${coop.totalPoints}/${coop.goal} pts",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            LinearProgressIndicator(
                progress = { coop.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tú: $myPts pts · $partnerName: $partnerPts pts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (coop.isCompleted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Desbloqueado: ${PetCoopWeeklyEngine.REWARD_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(
                        onClick = onToggleEquipEffect,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("coop_toggle_effect_button")
                    ) {
                        Text(
                            text = if (coop.equippedEffect) "Quitar" else "Equipar",
                            fontFamily = AmorMetaSnasmFont,
                            maxLines = 1
                        )
                    }
                }
            } else {
                Text(
                    text = "Alimenta, baña, cura o juega minijuegos juntos para desbloquear ${PetCoopWeeklyEngine.REWARD_NAME}.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
