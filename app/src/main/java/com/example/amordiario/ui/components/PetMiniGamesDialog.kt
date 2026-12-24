package com.example.amordiario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.PetSfxPlayer
import com.example.amordiario.util.PetSfxType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun PetMiniGamesDialog(
    petName: String,
    petEmoji: String,
    sfxPlayer: PetSfxPlayer,
    sfxMuted: Boolean,
    onToggleMute: () -> Unit,
    onWinReward: (gameName: String, happy: Int, hunger: Int, hygiene: Int, energy: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var gameTab by remember { mutableIntStateOf(0) } // 0=Premios, 1=Ritmo, 2=Escondite

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Minijuegos · $petName",
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("pet_minigame_mute_button")
                ) {
                    Icon(
                        imageVector = if (sfxMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (sfxMuted) "Activar sonido" else "Silenciar sonido"
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TabRow(selectedTabIndex = gameTab) {
                    Tab(
                        selected = gameTab == 0,
                        onClick = { gameTab = 0; sfxPlayer.play(PetSfxType.TAP) },
                        text = { Text("Premios", fontFamily = AmorMetaSnasmFont, maxLines = 1) }
                    )
                    Tab(
                        selected = gameTab == 1,
                        onClick = { gameTab = 1; sfxPlayer.play(PetSfxType.TAP) },
                        text = { Text("Ritmo", fontFamily = AmorMetaSnasmFont, maxLines = 1) }
                    )
                    Tab(
                        selected = gameTab == 2,
                        onClick = { gameTab = 2; sfxPlayer.play(PetSfxType.TAP) },
                        text = { Text("Escondite", fontFamily = AmorMetaSnasmFont, maxLines = 1) }
                    )
                }

                when (gameTab) {
                    0 -> CatchTreatsMiniGame(
                        sfxPlayer = sfxPlayer,
                        onFinish = { score ->
                            if (score >= 4) {
                                sfxPlayer.play(PetSfxType.MINIGAME_WIN)
                                onWinReward("Atrapa Premios ($score)", 12, 10, 0, -2)
                            } else {
                                onWinReward("Atrapa Premios ($score)", 6, 4, 0, 0)
                            }
                        }
                    )
                    1 -> RhythmPetMiniGame(
                        sfxPlayer = sfxPlayer,
                        onFinish = { level ->
                            sfxPlayer.play(PetSfxType.MINIGAME_WIN)
                            onWinReward("Ritmo de Caricias (N$level)", 14, 0, 0, 6)
                        }
                    )
                    else -> HideSeekMiniGame(
                        petEmoji = petEmoji,
                        sfxPlayer = sfxPlayer,
                        onFinish = { hits ->
                            sfxPlayer.play(PetSfxType.MINIGAME_WIN)
                            onWinReward("Escondite ($hits/3)", 12, 0, 8, -2)
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", fontFamily = AmorMetaSnasmFont)
            }
        }
    )
}

@Composable
private fun CatchTreatsMiniGame(
    sfxPlayer: PetSfxPlayer,
    onFinish: (score: Int) -> Unit
) {
    var running by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(20) }
    var score by remember { mutableIntStateOf(0) }
    var activeSlot by remember { mutableIntStateOf(-1) }
    var activeEmoji by remember { mutableStateOf("🍓") }
    var finished by remember { mutableStateOf(false) }
    val treats = remember { listOf("🍓", "🍪", "🧁", "🍎", "🦴") }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        score = 0
        timeLeft = 20
        finished = false
        while (timeLeft > 0) {
            activeSlot = Random.nextInt(9)
            activeEmoji = treats.random()
            delay(850L)
            timeLeft -= 1
        }
        activeSlot = -1
        running = false
        finished = true
        onFinish(score)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("⏱️ ${timeLeft}s", fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
            Text("Premios: $score", fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        for (r in 0..2) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in 0..2) {
                    val idx = r * 3 + c
                    val hasTreat = running && idx == activeSlot
                    Surface(
                        onClick = {
                            if (hasTreat) {
                                score += 1
                                sfxPlayer.play(PetSfxType.EAT)
                                activeSlot = -1
                            } else if (running) {
                                sfxPlayer.play(PetSfxType.TAP)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (hasTreat) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (hasTreat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .testTag("pet_treat_cell_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (hasTreat) activeEmoji else "·", fontSize = 24.sp)
                        }
                    }
                }
            }
        }
        if (finished) {
            Text("¡Atrapaste $score premios! 🎉", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Button(
            onClick = {
                sfxPlayer.play(PetSfxType.PLAY)
                running = true
            },
            enabled = !running,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("pet_treat_start_button")
        ) {
            Text(if (running) "Toca los premios..." else if (finished) "Jugar otra vez" else "Iniciar (20s)", fontFamily = AmorMetaSnasmFont)
        }
    }
}

@Composable
private fun RhythmPetMiniGame(
    sfxPlayer: PetSfxPlayer,
    onFinish: (level: Int) -> Unit
) {
    val pads = remember { listOf("💖", "🐾", "⭐", "🎵") }
    val sequence = remember { mutableStateListOf<Int>() }
    var inputIndex by remember { mutableIntStateOf(0) }
    var highlighted by remember { mutableIntStateOf(-1) }
    var phase by remember { mutableStateOf("idle") } // idle, show, input, done
    var status by remember { mutableStateOf("Repite la secuencia de caricias (3 rondas)") }
    val scope = rememberCoroutineScope()

    fun startRound(reset: Boolean) {
        scope.launch {
            if (reset) sequence.clear()
            sequence.add(Random.nextInt(4))
            inputIndex = 0
            phase = "show"
            status = "Observa (${sequence.size} pasos)..."
            delay(350L)
            for (step in sequence) {
                highlighted = step
                sfxPlayer.play(PetSfxType.TAP)
                delay(420L)
                highlighted = -1
                delay(180L)
            }
            phase = "input"
            status = "Tu turno: repite ${sequence.size} pasos"
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(status, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pads.forEachIndexed { idx, emoji ->
                val lit = highlighted == idx
                Surface(
                    onClick = {
                        if (phase != "input") return@Surface
                        sfxPlayer.play(PetSfxType.PLAY)
                        if (sequence[inputIndex] == idx) {
                            inputIndex += 1
                            if (inputIndex >= sequence.size) {
                                if (sequence.size >= 3) {
                                    phase = "done"
                                    status = "¡Ritmo perfecto! +14 amor y +6 energía"
                                    onFinish(sequence.size)
                                } else {
                                    startRound(reset = false)
                                }
                            }
                        } else {
                            sfxPlayer.play(PetSfxType.SICK)
                            phase = "done"
                            status = "¡Casi! Llegaste al paso ${sequence.size}"
                            onFinish((sequence.size - 1).coerceAtLeast(1))
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = if (lit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(
                        if (lit) 2.dp else 1.dp,
                        if (lit) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .testTag("pet_rhythm_pad_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = 26.sp)
                    }
                }
            }
        }
        Button(
            onClick = { startRound(reset = true) },
            enabled = phase == "idle" || phase == "done",
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("pet_rhythm_start_button")
        ) {
            Text(if (phase == "done") "Jugar otra vez" else "Iniciar secuencia", fontFamily = AmorMetaSnasmFont)
        }
    }
}

@Composable
private fun HideSeekMiniGame(
    petEmoji: String,
    sfxPlayer: PetSfxPlayer,
    onFinish: (hits: Int) -> Unit
) {
    var round by remember { mutableIntStateOf(0) }
    var hits by remember { mutableIntStateOf(0) }
    var hiddenIdx by remember { mutableIntStateOf(Random.nextInt(4)) }
    var revealedIdx by remember { mutableIntStateOf(-1) }
    var status by remember { mutableStateOf("¿En qué cajita se escondió? (3 rondas)") }
    var done by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(status, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        Text("Ronda ${minOf(round + 1, 3)}/3 · Aciertos: $hits", fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 0..3) {
                val isRevealed = revealedIdx == i
                val found = isRevealed && i == hiddenIdx
                OutlinedButton(
                    onClick = {
                        if (done || revealedIdx != -1) return@OutlinedButton
                        revealedIdx = i
                        if (i == hiddenIdx) {
                            hits += 1
                            sfxPlayer.play(PetSfxType.BATH)
                            status = "¡Lo encontraste! $petEmoji"
                        } else {
                            sfxPlayer.play(PetSfxType.TAP)
                            status = "Estaba en la caja ${hiddenIdx + 1}"
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 60.dp)
                        .testTag("pet_hideseek_box_$i")
                ) {
                    Text(if (found) petEmoji else if (isRevealed) "💨" else "🎁", fontSize = 24.sp)
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Button(
            onClick = {
                if (done) {
                    round = 0
                    hits = 0
                    hiddenIdx = Random.nextInt(4)
                    revealedIdx = -1
                    done = false
                    status = "¿En qué cajita se escondió? (3 rondas)"
                } else if (revealedIdx != -1) {
                    if (round + 1 >= 3) {
                        done = true
                        status = "¡Completaste Escondite ($hits/3)! 🎉"
                        onFinish(hits)
                    } else {
                        round += 1
                        hiddenIdx = Random.nextInt(4)
                        revealedIdx = -1
                        status = "¡Se escondió otra vez! Elige una cajita"
                    }
                }
            },
            enabled = done || revealedIdx != -1,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("pet_hideseek_next_button")
        ) {
            Text(
                when {
                    done -> "Jugar otra vez"
                    round + 1 >= 3 -> "Ver recompensa"
                    else -> "Siguiente ronda"
                },
                fontFamily = AmorMetaSnasmFont
            )
        }
    }
}
