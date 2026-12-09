package com.example.amordiario.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleQuestion
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.components.amorControlShape
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.FitnessActivitiesSection
import com.example.amordiario.ui.components.KaraokeSection
import com.example.amordiario.ui.components.isLiquidGlassTheme
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.GameSoundEffect
import com.example.amordiario.util.GameSoundManager
import kotlin.random.Random

private enum class MiniGameTab(val title: String, val emoji: String) {
    QUIZ("Preguntas 3D", "🎴"),
    WHEEL("Ruleta", "🎡"),
    TIC_TAC_TOE("3 en Raya", "⭕"),
    MOST_LIKELY("¿Quién es más?", "🤭"),
    TRUTH_OR_DARE("Verdad o Reto", "🔥"),
    KISS_BATTLE("Duelo Besos", "💋")
}

@Composable
fun CoupleGamesScreen(
    profile: UserProfileDoc?,
    memories: List<CoupleMemoryDoc>,
    currentQuestion: CoupleQuestion,
    soundManager: GameSoundManager,
    soundMuted: Boolean,
    onToggleSoundMuted: () -> Unit,
    onNextQuestion: () -> Unit,
    onShareQuizToChat: (String) -> Unit,
    onSaveQuizToJar: (String, String) -> Unit,
    onAddKaraokeSong: (title: String, playlist: String, body: String, youtubeUrl: String?) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onSendVoiceKaraokeToChat: (audioBase64: String, durationSec: Long, songTitle: String) -> Unit,
    onInviteKaraokeChat: (songTitle: String) -> Unit,
    onOpenKaraokeAi: () -> Unit,
    onCompleteWorkout: (title: String, summary: String, emoji: String) -> Unit,
    onCreateCustomWorkout: (title: String, durationMinutes: Int, description: String) -> Unit,
    onTriggerHearts: () -> Unit,
    bondMode: BondMode = BondMode.COUPLE,
    isWideLayout: Boolean = false,
    modifier: Modifier = Modifier
) {
    var activityHubTab by remember { mutableIntStateOf(0) } // 0 = Juegos, 1 = Karaoke, 2 = Físico
    var selectedGame by remember { mutableStateOf(MiniGameTab.QUIZ) }
    val myName = profile?.boyfriendName ?: "Tú"
    val partnerName = profile?.girlfriendNickname?.ifBlank { profile.girlfriendName } ?: "Mi Amor"

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideLayout) 1040.dp else 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isGlass = isLiquidGlassTheme()
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (bondMode == BondMode.FRIENDS) "Actividades Compartidas 🎉" else "Actividades en Pareja 🎉",
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isGlass) Color.White else MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Minijuegos con sonido, Karaoke y retos físicos",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isGlass) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalIconButton(
                            onClick = {
                                if (!soundMuted) soundManager.play(GameSoundEffect.SWITCH_TOGGLE)
                                onToggleSoundMuted()
                            },
                            modifier = Modifier.testTag("games_sound_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (soundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (soundMuted) "Activar sonido" else "Silenciar juegos"
                            )
                        }
                    }

                    val hubTabs = listOf("Juegos 🎮", "Karaoke 🎤", "Físico 💪")
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        hubTabs.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = activityHubTab == idx,
                                onClick = {
                                    soundManager.play(GameSoundEffect.NAV_TAB)
                                    activityHubTab = idx
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = hubTabs.size),
                                modifier = Modifier.testTag("activities_tab_$idx")
                            ) {
                                Text(label, style = MaterialTheme.typography.labelLarge, fontFamily = AmorMetaSnasmFont)
                            }
                        }
                    }
                }
            }

            if (activityHubTab == 0) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniGameTab.entries.forEach { tab ->
                            FilterChip(
                                selected = selectedGame == tab,
                                onClick = {
                                    soundManager.play(GameSoundEffect.CHIP_SELECT)
                                    selectedGame = tab
                                },
                                label = { Text("${tab.emoji} ${tab.title}", fontFamily = AmorMetaSnasmFont) },
                                modifier = Modifier.testTag("game_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                item {
                    AnimatedContent(
                        targetState = selectedGame,
                        transitionSpec = {
                            (fadeIn(tween(260)) + slideInHorizontally { it / 6 })
                                .togetherWith(fadeOut(tween(200)) + slideOutHorizontally { -it / 6 })
                        },
                        label = "game_switch"
                    ) { game ->
                        when (game) {
                            MiniGameTab.QUIZ -> AnimatedCoupleQuizGame(
                                myName = myName,
                                partnerName = partnerName,
                                question = currentQuestion,
                                soundManager = soundManager,
                                onNextQuestion = onNextQuestion,
                                onShareToChat = onShareQuizToChat,
                                onSaveToJar = onSaveQuizToJar,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.WHEEL -> LoveWheelGame(
                                soundManager = soundManager,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.TIC_TAC_TOE -> LoveTicTacToeGame(
                                soundManager = soundManager,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.MOST_LIKELY -> MostLikelyGame(
                                myName = myName,
                                partnerName = partnerName,
                                soundManager = soundManager
                            )
                            MiniGameTab.TRUTH_OR_DARE -> TruthOrDareGame(
                                soundManager = soundManager,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.KISS_BATTLE -> KissBattleGame(
                                myName = myName,
                                partnerName = partnerName,
                                soundManager = soundManager,
                                onCelebrate = onTriggerHearts
                            )
                        }
                    }
                }
            } else if (activityHubTab == 1) {
                item {
                    KaraokeSection(
                        savedMemories = memories,
                        onAddCustomSong = onAddKaraokeSong,
                        onDeleteSong = onDeleteMemory,
                        onSendVoiceClipToChat = onSendVoiceKaraokeToChat,
                        onInvitePartnerToKaraoke = onInviteKaraokeChat,
                        onAskAiDuet = onOpenKaraokeAi
                    )
                }
            } else {
                item {
                    FitnessActivitiesSection(
                        savedMemories = memories,
                        onCompleteWorkout = onCompleteWorkout,
                        onCreateCustomChallenge = onCreateCustomWorkout
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimatedCoupleQuizGame(
    myName: String,
    partnerName: String,
    question: CoupleQuestion,
    soundManager: GameSoundManager,
    onNextQuestion: () -> Unit,
    onShareToChat: (String) -> Unit,
    onSaveToJar: (String, String) -> Unit,
    onCelebrate: () -> Unit
) {
    var revealed by remember(question.id) { mutableStateOf(false) }
    var myAnswer by remember(question.id) { mutableStateOf("") }
    var partnerAnswer by remember(question.id) { mutableStateOf("") }
    var affinityScore by remember { mutableIntStateOf(65) }
    var showConfetti by remember { mutableStateOf(false) }

    val flipRotation by animateFloatAsState(
        targetValue = if (revealed) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "quiz_card_flip"
    )

    val quickAnswers = listOf("Nuestro primer abrazo", "Ver películas juntos", "Viajar a la playa", "Nuestra risa")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = amorSubcardShape(),
            colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
            border = amorCardBorder()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Afinidad de la Pareja 💘", fontWeight = FontWeight.Bold)
                    Text(
                        "$affinityScore%",
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { affinityScore / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            Card(
                shape = amorCardShape(),
                colors = amorCardColors(
                    if (flipRotation <= 90f) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    }
                ),
                border = amorCardBorder(),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = flipRotation
                        cameraDistance = 14f * density
                    }
                    .clickable {
                        soundManager.play(GameSoundEffect.FLIP)
                        revealed = !revealed
                    }
                    .testTag("quiz_3d_card")
            ) {
                if (flipRotation <= 90f) {
                    AnimatedContent(
                        targetState = question,
                        transitionSpec = {
                            (fadeIn(tween(280)) + slideInHorizontally { it / 4 })
                                .togetherWith(fadeOut(tween(200)) + slideOutHorizontally { -it / 4 })
                                .using(SizeTransform(clip = false))
                        },
                        label = "question_transition"
                    ) { q ->
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Categoría: ${q.category} · Toca para girar 🎴",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = q.question,
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Escribe ambas respuestas abajo y gira la tarjeta para revelar la coincidencia.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .graphicsLayer { rotationY = 180f },
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "¡Respuestas Reveladas! ✨",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "$myName: ${myAnswer.ifBlank { "(Sin respuesta aún)" }}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$partnerName: ${partnerAnswer.ifBlank { "(Sin respuesta aún)" }}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = {
                                soundManager.play(GameSoundEffect.SUCCESS)
                                affinityScore = (affinityScore + 7).coerceAtMost(100)
                                showConfetti = true
                                onCelebrate()
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_match_button")
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("¡Coincidimos! +7% Afinidad 💖")
                        }
                    }
                }
            }

            if (showConfetti) {
                val confettiColors = listOf(Color(0xFFE91E63), Color(0xFFFF9800), Color(0xFF9C27B0), Color(0xFF4CAF50))
                Canvas(modifier = Modifier.matchParentSize()) {
                    repeat(22) { idx ->
                        val rx = Random(idx * 31).nextFloat() * size.width
                        val ry = Random(idx * 47).nextFloat() * size.height
                        drawCircle(
                            color = confettiColors[idx % confettiColors.size].copy(alpha = 0.65f),
                            radius = 7f,
                            center = Offset(rx, ry)
                        )
                    }
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            quickAnswers.forEach { suggestion ->
                FilterChip(
                    selected = myAnswer == suggestion,
                    onClick = {
                        soundManager.play(GameSoundEffect.CHIP_SELECT)
                        myAnswer = suggestion
                    },
                    label = { Text(suggestion, style = MaterialTheme.typography.labelSmall, fontFamily = AmorMetaSnasmFont) }
                )
            }
        }

        OutlinedTextField(
            value = myAnswer,
            onValueChange = { myAnswer = it },
            label = { Text("Respuesta de $myName") },
            shape = amorControlShape(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quiz_my_answer_input")
        )
        OutlinedTextField(
            value = partnerAnswer,
            onValueChange = { partnerAnswer = it },
            label = { Text("Respuesta de $partnerName") },
            shape = amorControlShape(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quiz_partner_answer_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    soundManager.play(GameSoundEffect.FLIP)
                    revealed = !revealed
                },
                shape = amorControlShape(),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("quiz_reveal_button")
            ) {
                Icon(Icons.Default.Flip, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (revealed) "Ver Pregunta" else "Revelar 3D")
            }
            OutlinedButton(
                onClick = {
                    soundManager.play(GameSoundEffect.TAP)
                    showConfetti = false
                    onNextQuestion()
                },
                shape = amorControlShape(),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("quiz_next_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Siguiente", fontFamily = AmorMetaSnasmFont)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    soundManager.play(GameSoundEffect.MSG_SENT)
                    val summary = "[DUELO_PREGUNTAS]: ${question.question}\n• $myName: ${myAnswer.ifBlank { "..." }}\n• $partnerName: ${partnerAnswer.ifBlank { "..." }}"
                    onShareToChat(summary)
                },
                shape = amorControlShape(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("quiz_share_chat_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Al Chat", fontFamily = AmorMetaSnasmFont)
            }
            OutlinedButton(
                onClick = {
                    soundManager.play(GameSoundEffect.SUCCESS)
                    onSaveToJar(
                        question.question,
                        "$myName: ${myAnswer.ifBlank { "—" }} | $partnerName: ${partnerAnswer.ifBlank { "—" }}"
                    )
                },
                shape = amorControlShape(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("quiz_save_jar_button")
            ) {
                Text("Guardar Recuerdo 🍯", fontFamily = AmorMetaSnasmFont)
            }
        }
    }
}

@Composable
private fun LoveWheelGame(soundManager: GameSoundManager, onCelebrate: () -> Unit) {
    val options = remember {
        listOf(
            "🎬 Maratón de pelis juntos en llamada",
            "💌 Escribirse 3 cosas que aman del otro",
            "🎧 Escuchar la misma playlist sincronizada",
            "💋 Promesa de 10 besos en el próximo encuentro",
            "📸 Mandarse una selfie haciendo corazones",
            "🍽️ Cenar lo mismo por videollamada"
        )
    }
    var result by remember { mutableStateOf("¡Gira la ruleta romántica!") }
    var spinCount by remember { mutableIntStateOf(0) }
    val rotation by animateFloatAsState(
        targetValue = spinCount * 360f + 45f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "wheel_spin"
    )

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "🎡",
                fontSize = 68.sp,
                modifier = Modifier.graphicsLayer { rotationZ = rotation }
            )
            Text(
                text = result,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = {
                    soundManager.play(GameSoundEffect.SPIN)
                    spinCount++
                    result = options.random()
                    onCelebrate()
                },
                shape = amorControlShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("spin_wheel_button")
            ) {
                Icon(Icons.Default.Casino, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Girar Ruleta de Citas")
            }
        }
    }
}

@Composable
private fun LoveTicTacToeGame(soundManager: GameSoundManager, onCelebrate: () -> Unit) {
    val board = remember { mutableStateListOf(*Array(9) { "" }) }
    var turn by remember { mutableStateOf("❤️") }
    var winner by remember { mutableStateOf<String?>(null) }

    fun checkWinner(): String? {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for ((a, b, c) in lines) {
            if (board[a].isNotEmpty() && board[a] == board[b] && board[b] == board[c]) return board[a]
        }
        return if (board.none { it.isEmpty() }) "Empate" else null
    }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when (winner) {
                    null -> "Turno de $turn"
                    "Empate" -> "¡Empate de amor! 🤝"
                    else -> "¡Ganó $winner! Premio: un abrazo 🫂"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            for (r in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        Surface(
                            onClick = {
                                if (winner == null && board[idx].isEmpty()) {
                                    board[idx] = turn
                                    val w = checkWinner()
                                    if (w != null) {
                                        winner = w
                                        soundManager.play(GameSoundEffect.SUCCESS)
                                        onCelebrate()
                                    } else {
                                        soundManager.play(GameSoundEffect.TAP)
                                        turn = if (turn == "❤️") "💋" else "❤️"
                                    }
                                }
                            },
                            shape = amorSubcardShape(),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .size(76.dp)
                                .aspectRatio(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(board[idx], fontSize = 30.sp)
                            }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    soundManager.play(GameSoundEffect.TAP)
                    for (i in 0..8) board[i] = ""
                    winner = null
                    turn = "❤️"
                },
                shape = amorControlShape()
            ) {
                Text("Reiniciar Tablero")
            }
        }
    }
}

@Composable
private fun MostLikelyGame(myName: String, partnerName: String, soundManager: GameSoundManager) {
    val prompts = remember {
        listOf(
            "¿Quién es más probable que se duerma primero en videollamada?",
            "¿Quién tarda menos en responder los mensajes?",
            "¿Quién planea las sorpresas más románticas?",
            "¿Quién dice 'te amo' más veces al día?",
            "¿Quién llora primero con una película de amor?"
        )
    }
    var idx by remember { mutableIntStateOf(0) }
    var voted by remember { mutableStateOf<String?>(null) }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                prompts[idx],
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            if (voted != null) {
                Text(
                    text = "Voto elegido: $voted 🤭",
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        soundManager.play(GameSoundEffect.TAP)
                        voted = myName
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(myName) }
                Button(
                    onClick = {
                        soundManager.play(GameSoundEffect.TAP)
                        voted = partnerName
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(partnerName) }
            }
            OutlinedButton(
                onClick = {
                    soundManager.play(GameSoundEffect.FLIP)
                    idx = (idx + 1) % prompts.size
                    voted = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Siguiente Pregunta", fontFamily = AmorMetaSnasmFont)
            }
        }
    }
}

@Composable
private fun TruthOrDareGame(soundManager: GameSoundManager, onCelebrate: () -> Unit) {
    val truths = remember {
        listOf(
            "¿En qué momento exacto supiste que te gustaba muchísimo?",
            "¿Cuál es tu recuerdo favorito de nosotros dos?",
            "¿Qué manía mía te da ternura secreta?"
        )
    }
    val dares = remember {
        listOf(
            "Graba una nota de voz de 10 segundos diciendo 3 razones por las que me amas.",
            "Cambia el apodo de la mascota de pareja por hoy.",
            "Manda una carta de amor al chat ahora mismo."
        )
    }
    var challenge by remember { mutableStateOf("Elige Verdad o Reto para empezar 🔥") }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                challenge,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        soundManager.play(GameSoundEffect.FLIP)
                        challenge = "💬 VERDAD: ${truths.random()}"
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Verdad 💬") }
                Button(
                    onClick = {
                        soundManager.play(GameSoundEffect.SUCCESS)
                        challenge = "🔥 RETO: ${dares.random()}"
                        onCelebrate()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Reto 🔥") }
            }
        }
    }
}

@Composable
private fun KissBattleGame(
    myName: String,
    partnerName: String,
    soundManager: GameSoundManager,
    onCelebrate: () -> Unit
) {
    var scoreA by remember { mutableIntStateOf(0) }
    var scoreB by remember { mutableIntStateOf(0) }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Duelo de Besos 💋",
                style = MaterialTheme.typography.titleLarge,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Toca rápido para acumular besos pendientes en el próximo reencuentro",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        scoreA++
                        if (scoreA % 5 == 0) {
                            soundManager.play(GameSoundEffect.SUCCESS)
                            onCelebrate()
                        } else {
                            soundManager.play(GameSoundEffect.KISS)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                ) {
                    Text("$myName\n💋 $scoreA", textAlign = TextAlign.Center, fontFamily = AmorMetaSnasmFont)
                }
                Button(
                    onClick = {
                        scoreB++
                        if (scoreB % 5 == 0) {
                            soundManager.play(GameSoundEffect.SUCCESS)
                            onCelebrate()
                        } else {
                            soundManager.play(GameSoundEffect.KISS)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                ) {
                    Text("$partnerName\n💋 $scoreB", textAlign = TextAlign.Center, fontFamily = AmorMetaSnasmFont)
                }
            }
            OutlinedButton(onClick = {
                soundManager.play(GameSoundEffect.TAP)
                scoreA = 0
                scoreB = 0
            }) {
                Text("Reiniciar Marcador", fontFamily = AmorMetaSnasmFont)
            }
        }
    }
}
