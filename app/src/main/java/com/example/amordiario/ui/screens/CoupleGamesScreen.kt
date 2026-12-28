package com.example.amordiario.ui.screens

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleQuestion
import com.example.amordiario.data.SleepRecordDoc
import com.example.amordiario.data.TurnGameSync
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.data.AnimalSoundItem
import com.example.amordiario.data.WeeklyRhythmLogic
import com.example.amordiario.ui.components.AnimalSoundsSection
import com.example.amordiario.ui.components.Couple3DGameSection
import com.example.amordiario.ui.components.WeeklyGoalBannerCard
import com.example.amordiario.ui.components.WeeklyMomentsRecapDialog
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.components.amorControlShape
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.FitnessActivitiesSection
import com.example.amordiario.ui.components.KaraokeSection
import com.example.amordiario.ui.components.isLiquidGlassTheme
import com.example.amordiario.ui.components.SyncedConnect4Section
import com.example.amordiario.ui.components.SyncedRpsSection
import com.example.amordiario.ui.components.SyncedTicTacToeSection
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.amordiario.data.TruthOrDareSource
import com.example.amordiario.data.TruthOrDareType
import com.example.amordiario.viewmodel.TruthOrDareViewModel
import com.example.amordiario.util.GameSoundEffect
import com.example.amordiario.util.GameSoundManager
import kotlin.random.Random

private enum class MiniGameTab(
    @StringRes val titleRes: Int? = null,
    val fallbackLabel: String = "",
    val emoji: String
) {
    GAME_3D(R.string.game_tab_3d, emoji = "❤️"),
    TIC_TAC_TOE(R.string.game_tab_tictactoe, emoji = "⭕"),
    CONNECT_4(titleRes = null, fallbackLabel = "Conecta 4", emoji = "🔴"),
    RPS(titleRes = null, fallbackLabel = "Piedra/Papel/Tijera", emoji = "✌️"),
    QUIZ(R.string.game_tab_quiz, emoji = "🎴"),
    WHEEL(R.string.game_tab_wheel, emoji = "🎡"),
    MOST_LIKELY(R.string.game_tab_most_likely, emoji = "🤭"),
    TRUTH_OR_DARE(R.string.game_tab_truth_dare, emoji = "🔥"),
    KISS_BATTLE(R.string.game_tab_kiss_battle, emoji = "💋")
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
    currentUserId: String = "",
    partnerUid: String = "",
    localWeeklyScores: Pair<Int, Int> = 0 to 0,
    onAddWeekly3DPoints: (forMe: Boolean, pointsEarned: Int, currentDisplayedScore: Int) -> Unit = { _, _, _ -> },
    onSaveTurnGame: (gameKey: String, title: String, jsonBody: String, emoji: String) -> Unit = { _, _, _, _ -> },
    blindAnswers: List<BlindQuestionAnswerDoc> = emptyList(),
    chatMessages: List<CoupleChatMessageDoc> = emptyList(),
    sleepLogs: List<SleepRecordDoc> = emptyList(),
    sharedStreakDays: Long = 0L,
    onOpenCapsules: () -> Unit = {},
    onSendAnimalSoundToChat: (AnimalSoundItem) -> Unit = {},
    isWideLayout: Boolean = false,
    modifier: Modifier = Modifier
) {
    var activityHubTab by remember { mutableIntStateOf(0) } // 0 = Juegos, 1 = Karaoke, 2 = Físico, 3 = Sonidos
    var selectedGame by remember { mutableStateOf(MiniGameTab.GAME_3D) }
    var showWeeklyRecapDialog by remember { mutableStateOf(false) }
    val myName = profile?.boyfriendName ?: stringResource(R.string.common_you)
    val partnerName = profile?.girlfriendNickname?.ifBlank { profile.girlfriendName }
        ?: stringResource(R.string.common_my_love)
    val weeklyRecap = remember(
        currentUserId,
        partnerUid,
        myName,
        partnerName,
        blindAnswers,
        memories,
        chatMessages,
        sleepLogs,
        sharedStreakDays,
        localWeeklyScores
    ) {
        WeeklyRhythmLogic.computeWeeklyRhythmRecap(
            myUid = currentUserId,
            partnerUid = partnerUid,
            myName = myName,
            partnerName = partnerName,
            blindAnswers = blindAnswers,
            memories = memories,
            messages = chatMessages,
            sleepLogs = sleepLogs,
            sharedStreakDays = sharedStreakDays,
            local3dMyScore = localWeeklyScores.first,
            local3dPartnerScore = localWeeklyScores.second
        )
    }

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
                                text = stringResource(
                                    if (bondMode == BondMode.FRIENDS) R.string.games_header_friends
                                    else R.string.games_header_couple
                                ),
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isGlass) Color.White else MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.games_subtitle),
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
                                contentDescription = stringResource(
                                    if (soundMuted) R.string.games_sound_enable else R.string.games_sound_mute
                                )
                            )
                        }
                    }

                    val hubTabs = listOf(
                        stringResource(R.string.games_tab_games),
                        stringResource(R.string.games_tab_karaoke),
                        stringResource(R.string.games_tab_fitness),
                        stringResource(R.string.games_tab_sounds)
                    )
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
                                Text(
                                    label,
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
            }

            if (activityHubTab == 0) {
                item {
                    WeeklyGoalBannerCard(
                        goal = weeklyRecap.weeklyGoal,
                        myName = myName,
                        partnerName = partnerName,
                        activeDaysCount = weeklyRecap.activeDaysCount,
                        onOpenRecap = { showWeeklyRecapDialog = true },
                        onOpenCapsules = onOpenCapsules
                    )
                }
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
                                label = {
                                    val tabLabel = tab.titleRes?.let { stringResource(it) } ?: tab.fallbackLabel
                                    Text(
                                        text = "${tab.emoji} $tabLabel",
                                        fontFamily = AmorMetaSnasmFont,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Visible,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("game_tab_${tab.name.lowercase()}")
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
                            MiniGameTab.GAME_3D -> Couple3DGameSection(
                                myUid = currentUserId,
                                partnerUid = partnerUid,
                                myName = myName,
                                partnerName = partnerName,
                                memories = memories,
                                localWeeklyScores = localWeeklyScores,
                                soundManager = soundManager,
                                onAddWeeklyPoints = onAddWeekly3DPoints,
                                onCelebrate = onTriggerHearts,
                                onSaveTurnGame = onSaveTurnGame
                            )
                            MiniGameTab.QUIZ -> AnimatedCoupleQuizGame(
                                myUid = currentUserId,
                                partnerUid = partnerUid,
                                myName = myName,
                                partnerName = partnerName,
                                memories = memories,
                                question = currentQuestion,
                                soundManager = soundManager,
                                onSaveTurnGame = onSaveTurnGame,
                                onNextQuestion = onNextQuestion,
                                onShareToChat = onShareQuizToChat,
                                onSaveToJar = onSaveQuizToJar,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.WHEEL -> LoveWheelGame(
                                soundManager = soundManager,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.TIC_TAC_TOE -> SyncedTicTacToeSection(
                                myUid = currentUserId,
                                partnerUid = partnerUid,
                                myName = myName,
                                partnerName = partnerName,
                                memories = memories,
                                soundManager = soundManager,
                                onSaveTurnGame = onSaveTurnGame,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.CONNECT_4 -> SyncedConnect4Section(
                                myUid = currentUserId,
                                partnerUid = partnerUid,
                                myName = myName,
                                partnerName = partnerName,
                                memories = memories,
                                soundManager = soundManager,
                                onSaveTurnGame = onSaveTurnGame,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.RPS -> SyncedRpsSection(
                                myUid = currentUserId,
                                partnerUid = partnerUid,
                                myName = myName,
                                partnerName = partnerName,
                                memories = memories,
                                soundManager = soundManager,
                                onSaveTurnGame = onSaveTurnGame,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.MOST_LIKELY -> MostLikelyGame(
                                myName = myName,
                                partnerName = partnerName,
                                soundManager = soundManager
                            )
                            MiniGameTab.TRUTH_OR_DARE -> TruthOrDareGame(
                                myName = myName,
                                partnerName = partnerName,
                                bondMode = bondMode,
                                soundManager = soundManager,
                                onCelebrate = onTriggerHearts
                            )
                            MiniGameTab.KISS_BATTLE -> KissBattleGame(
                                myUid = currentUserId,
                                partnerUid = partnerUid,
                                myName = myName,
                                partnerName = partnerName,
                                memories = memories,
                                soundManager = soundManager,
                                onSaveTurnGame = onSaveTurnGame,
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
            } else if (activityHubTab == 2) {
                item {
                    FitnessActivitiesSection(
                        savedMemories = memories,
                        onCompleteWorkout = onCompleteWorkout,
                        onCreateCustomChallenge = onCreateCustomWorkout
                    )
                }
            } else {
                item {
                    AnimalSoundsSection(
                        onSendSoundToChat = onSendAnimalSoundToChat
                    )
                }
            }
        }
    }

    if (showWeeklyRecapDialog) {
        WeeklyMomentsRecapDialog(
            recap = weeklyRecap,
            myName = myName,
            partnerName = partnerName,
            onOpenCapsules = onOpenCapsules,
            onDismiss = { showWeeklyRecapDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimatedCoupleQuizGame(
    myUid: String,
    partnerUid: String,
    myName: String,
    partnerName: String,
    memories: List<CoupleMemoryDoc>,
    question: CoupleQuestion,
    soundManager: GameSoundManager,
    onSaveTurnGame: (gameKey: String, title: String, jsonBody: String, emoji: String) -> Unit,
    onNextQuestion: () -> Unit,
    onShareToChat: (String) -> Unit,
    onSaveToJar: (String, String) -> Unit,
    onCelebrate: () -> Unit
) {
    val canSync = myUid.isNotBlank() && partnerUid.isNotBlank()
    val remoteDoc = remember(memories) {
        memories.firstOrNull { it.id == TurnGameSync.docIdFor(TurnGameSync.GAME_QUIZ) }
    }
    var quizState by remember(myUid, partnerUid) {
        mutableStateOf(TurnGameSync.QuizState.fromJson(remoteDoc?.body, myUid, partnerUid))
    }
    LaunchedEffect(remoteDoc?.body, remoteDoc?.eventTimestamp, myUid, partnerUid) {
        val parsed = TurnGameSync.QuizState.fromJson(remoteDoc?.body, myUid, partnerUid)
        if (parsed.updatedAtMs >= quizState.updatedAtMs) {
            quizState = parsed
        }
    }

    val questions = CoupleContentRepository.allQuestions
    val activeIdx = (quizState.questionIndex % questions.size.coerceAtLeast(1)).coerceAtLeast(0)
    val activeQuestion = if (canSync && questions.isNotEmpty()) questions[activeIdx] else question
    val activeTurnUid = quizState.turnUid.ifBlank { TurnGameSync.assignRoles(myUid, partnerUid).first }
    val savedMyAnswer = if (canSync) quizState.answerFor(myUid) else ""
    val partnerAnswer = if (canSync) quizState.answerFor(partnerUid) else ""
    val mySubmitted = savedMyAnswer.isNotBlank()
    val partnerSubmitted = partnerAnswer.isNotBlank()
    val bothSubmitted = mySubmitted && partnerSubmitted
    val revealed = quizState.revealed
    val affinityScore = quizState.affinityScore
    val showConfetti = quizState.confetti
    val isMyTurn = canSync && !revealed && !mySubmitted && activeTurnUid == myUid

    var myDraft by remember(activeIdx, quizState.round, savedMyAnswer) { mutableStateOf(savedMyAnswer) }

    fun saveQuiz(next: TurnGameSync.QuizState) {
        quizState = next
        if (canSync) {
            onSaveTurnGame(
                TurnGameSync.GAME_QUIZ,
                "Duelo de Preguntas · R${next.round}",
                next.toJson(),
                "🎴"
            )
        }
    }

    val quizContext = LocalContext.current
    val animationsEnabled = remember(quizContext) {
        Settings.Global.getFloat(
            quizContext.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    }

    val flipRotation by animateFloatAsState(
        targetValue = if (revealed) 180f else 0f,
        animationSpec = if (animationsEnabled) {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        } else {
            snap()
        },
        label = "quiz_card_flip"
    )

    val quickAnswers = listOf(
        stringResource(R.string.games_quiz_quick1),
        stringResource(R.string.games_quiz_quick2),
        stringResource(R.string.games_quiz_quick3),
        stringResource(R.string.games_quiz_quick4)
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = amorControlShape(),
            color = if (isMyTurn || bothSubmitted) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f)
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
            },
            border = BorderStroke(
                1.dp,
                if (isMyTurn || bothSubmitted) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                }
            ),
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = when {
                    !canSync -> stringResource(R.string.turn_link_required)
                    revealed -> stringResource(R.string.games_quiz_revealed_title)
                    bothSubmitted -> stringResource(R.string.games_quiz_both_ready)
                    isMyTurn -> stringResource(R.string.games_quiz_your_turn)
                    mySubmitted -> stringResource(R.string.turn_waiting_partner_fmt, partnerName)
                    else -> stringResource(R.string.turn_waiting_partner_fmt, partnerName)
                },
                style = MaterialTheme.typography.labelMedium,
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.Bold,
                color = if (isMyTurn || bothSubmitted) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
            )
        }

        Card(
            shape = amorSubcardShape(),
            colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.58f)),
            border = amorCardBorder(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.games_quiz_affinity_title), fontWeight = FontWeight.Bold)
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
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = flipRotation
                        cameraDistance = 14f * density
                    }
                    .clickable(enabled = bothSubmitted || revealed) {
                        soundManager.play(GameSoundEffect.FLIP)
                        saveQuiz(quizState.copy(revealed = !revealed, lastActorUid = myUid, updatedAtMs = System.currentTimeMillis()))
                    }
                    .testTag("quiz_3d_card")
            ) {
                if (flipRotation <= 90f) {
                    AnimatedContent(
                        targetState = activeQuestion,
                        transitionSpec = {
                            if (animationsEnabled) {
                                (fadeIn(tween(280)) + slideInHorizontally { it / 4 })
                                    .togetherWith(fadeOut(tween(200)) + slideOutHorizontally { -it / 4 })
                                    .using(SizeTransform(clip = false))
                            } else {
                                fadeIn(snap()).togetherWith(fadeOut(snap()))
                            }
                        },
                        label = "question_transition"
                    ) { q ->
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.games_quiz_category_fmt, q.category),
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
                                text = stringResource(R.string.games_quiz_flip_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    val emptyAnswerText = stringResource(R.string.games_quiz_no_answer)
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .graphicsLayer { rotationY = 180f },
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.games_quiz_revealed_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "$myName: ${savedMyAnswer.ifBlank { emptyAnswerText }}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$partnerName: ${partnerAnswer.ifBlank { emptyAnswerText }}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = {
                                soundManager.play(GameSoundEffect.SUCCESS)
                                saveQuiz(
                                    quizState.copy(
                                        affinityScore = (affinityScore + 7).coerceAtMost(100),
                                        confetti = true,
                                        lastActorUid = myUid,
                                        updatedAtMs = System.currentTimeMillis()
                                    )
                                )
                                onCelebrate()
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_match_button")
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.games_quiz_match_btn))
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
                    selected = myDraft == suggestion,
                    enabled = isMyTurn,
                    onClick = {
                        soundManager.play(GameSoundEffect.CHIP_SELECT)
                        myDraft = suggestion
                    },
                    label = { Text(suggestion, style = MaterialTheme.typography.labelSmall, fontFamily = AmorMetaSnasmFont) }
                )
            }
        }

        OutlinedTextField(
            value = myDraft,
            onValueChange = { if (isMyTurn) myDraft = it },
            enabled = isMyTurn,
            label = { Text(stringResource(R.string.games_quiz_answer_label_fmt, myName)) },
            shape = amorControlShape(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quiz_my_answer_input")
        )

        if (isMyTurn) {
            Button(
                onClick = {
                    val clean = myDraft.trim()
                    if (clean.isEmpty()) {
                        soundManager.play(GameSoundEffect.ALERT)
                        return@Button
                    }
                    soundManager.play(GameSoundEffect.MSG_SENT)
                    val nextMap = quizState.answersByUid.toMutableMap().apply { put(myUid, clean) }
                    saveQuiz(
                        quizState.copy(
                            questionIndex = activeIdx,
                            questionId = activeQuestion.id,
                            answersByUid = nextMap,
                            turnUid = partnerUid,
                            lastActorUid = myUid,
                            updatedAtMs = System.currentTimeMillis()
                        )
                    )
                },
                enabled = myDraft.isNotBlank(),
                shape = amorControlShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("quiz_submit_answer_button")
            ) {
                Text(stringResource(R.string.games_quiz_send_turn_btn), fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = when {
                    !canSync -> stringResource(R.string.turn_link_required)
                    revealed -> "$partnerName: ${partnerAnswer.ifBlank { stringResource(R.string.games_quiz_no_answer) }}"
                    partnerSubmitted -> stringResource(R.string.games_quiz_partner_ready_fmt, partnerName)
                    else -> stringResource(R.string.turn_waiting_partner_fmt, partnerName)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    soundManager.play(GameSoundEffect.FLIP)
                    saveQuiz(quizState.copy(revealed = !revealed, lastActorUid = myUid, updatedAtMs = System.currentTimeMillis()))
                },
                enabled = canSync && (bothSubmitted || revealed),
                shape = amorControlShape(),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("quiz_reveal_button")
            ) {
                Icon(Icons.Default.Flip, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(if (revealed) R.string.games_quiz_show_question else R.string.games_quiz_reveal_3d))
            }
            OutlinedButton(
                onClick = {
                    soundManager.play(GameSoundEffect.TAP)
                    val (roleA, roleB) = TurnGameSync.assignRoles(myUid, partnerUid)
                    val nextStarter = if (quizState.starterUid == roleA) roleB else roleA
                    saveQuiz(
                        TurnGameSync.QuizState(
                            round = quizState.round + 1,
                            questionIndex = (activeIdx + 1) % questions.size.coerceAtLeast(1),
                            answersByUid = emptyMap(),
                            starterUid = nextStarter,
                            turnUid = nextStarter,
                            lastActorUid = myUid,
                            revealed = false,
                            affinityScore = affinityScore,
                            confetti = false,
                            updatedAtMs = System.currentTimeMillis()
                        )
                    )
                    onNextQuestion()
                },
                enabled = canSync && (revealed || bothSubmitted || activeTurnUid == myUid),
                shape = amorControlShape(),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("quiz_next_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.onboarding_next), fontFamily = AmorMetaSnasmFont)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    soundManager.play(GameSoundEffect.MSG_SENT)
                    val summary = "[DUELO_PREGUNTAS]: ${activeQuestion.question}\n• $myName: ${savedMyAnswer.ifBlank { "..." }}\n• $partnerName: ${partnerAnswer.ifBlank { "..." }}"
                    onShareToChat(summary)
                },
                enabled = revealed || bothSubmitted,
                shape = amorControlShape(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("quiz_share_chat_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.common_to_chat), fontFamily = AmorMetaSnasmFont)
            }
            OutlinedButton(
                onClick = {
                    soundManager.play(GameSoundEffect.SUCCESS)
                    onSaveToJar(
                        activeQuestion.question,
                        "$myName: ${savedMyAnswer.ifBlank { "—" }} | $partnerName: ${partnerAnswer.ifBlank { "—" }}"
                    )
                },
                enabled = revealed || bothSubmitted,
                shape = amorControlShape(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("quiz_save_jar_button")
            ) {
                Text(stringResource(R.string.games_quiz_save_memory), fontFamily = AmorMetaSnasmFont)
            }
        }
    }
}

@Composable
private fun LoveWheelGame(soundManager: GameSoundManager, onCelebrate: () -> Unit) {
    val options = listOf(
        stringResource(R.string.games_wheel_opt1),
        stringResource(R.string.games_wheel_opt2),
        stringResource(R.string.games_wheel_opt3),
        stringResource(R.string.games_wheel_opt4),
        stringResource(R.string.games_wheel_opt5),
        stringResource(R.string.games_wheel_opt6)
    )
    var selectedIdx by remember { mutableIntStateOf(-1) }
    var spinCount by remember { mutableIntStateOf(0) }
    val rotation by animateFloatAsState(
        targetValue = spinCount * 360f + 45f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "wheel_spin"
    )
    val result = if (selectedIdx in options.indices) options[selectedIdx] else stringResource(R.string.games_wheel_prompt)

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
                    selectedIdx = Random.nextInt(options.size)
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
                Text(stringResource(R.string.games_wheel_spin_btn))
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
        return if (board.none { it.isEmpty() }) "DRAW" else null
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
                    null -> stringResource(R.string.games_ttt_turn_fmt, turn)
                    "DRAW" -> stringResource(R.string.games_ttt_draw)
                    else -> stringResource(R.string.games_ttt_win_fmt, winner.orEmpty())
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
                Text(stringResource(R.string.games_ttt_reset_btn))
            }
        }
    }
}

@Composable
private fun MostLikelyGame(myName: String, partnerName: String, soundManager: GameSoundManager) {
    val prompts = listOf(
        stringResource(R.string.games_likely_1),
        stringResource(R.string.games_likely_2),
        stringResource(R.string.games_likely_3),
        stringResource(R.string.games_likely_4),
        stringResource(R.string.games_likely_5)
    )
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
                    text = stringResource(R.string.games_likely_vote_fmt, voted.orEmpty()),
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
                Text(stringResource(R.string.games_likely_next_btn), fontFamily = AmorMetaSnasmFont)
            }
        }
    }
}

@Composable
private fun TruthOrDareGame(
    myName: String,
    partnerName: String,
    bondMode: BondMode,
    soundManager: GameSoundManager,
    onCelebrate: () -> Unit,
    viewModel: TruthOrDareViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val current = state.currentItem
    val promptFallback = stringResource(R.string.games_tod_prompt)

    LaunchedEffect(state.truthQueueSize, state.dareQueueSize, state.isPreloading, state.isLoadingCurrent) {
        if ((state.truthQueueSize == 0 || state.dareQueueSize == 0) && !state.isPreloading && !state.isLoadingCurrent) {
            viewModel.ensureRefillIfEmpty(myName, partnerName, bondMode)
        }
    }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = when {
                            current == null -> "✨ Varka · Sin repeticiones"
                            current.source == TruthOrDareSource.VARKA -> "✨ Varka IA · ${current.type.label}"
                            else -> "📦 Offline · ${current.type.label}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Cola ${state.truthQueueSize}/${state.dareQueueSize}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedContent(
                targetState = current?.id ?: if (state.isLoadingCurrent) "loading" else "idle",
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInHorizontally { it / 8 })
                        .togetherWith(fadeOut(tween(170)) + slideOutHorizontally { -it / 8 })
                },
                label = "truth_or_dare_card"
            ) { _ ->
                if (state.isLoadingCurrent) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Varka está preparando algo nuevo…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = when (current?.type) {
                            TruthOrDareType.TRUTH -> stringResource(R.string.games_tod_truth_fmt, current.text)
                            TruthOrDareType.DARE -> stringResource(R.string.games_tod_dare_fmt, current.text)
                            null -> state.statusNote ?: promptFallback
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        soundManager.play(GameSoundEffect.FLIP)
                        viewModel.draw(
                            type = TruthOrDareType.TRUTH,
                            myName = myName,
                            partnerName = partnerName,
                            bondMode = bondMode
                        )
                    },
                    enabled = !state.isLoadingCurrent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tod_truth_button")
                ) {
                    Text(
                        stringResource(R.string.games_tod_truth_btn),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = {
                        soundManager.play(GameSoundEffect.SUCCESS)
                        viewModel.draw(
                            type = TruthOrDareType.DARE,
                            myName = myName,
                            partnerName = partnerName,
                            bondMode = bondMode
                        )
                        onCelebrate()
                    },
                    enabled = !state.isLoadingCurrent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tod_dare_button")
                ) {
                    Text(
                        stringResource(R.string.games_tod_dare_btn),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (state.seenCount > 0 || state.historyExhausted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.isPreloading) {
                            "Precargando más cartas…"
                        } else {
                            "Jugadas sin repetir: ${state.seenCount}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    androidx.compose.material3.TextButton(
                        onClick = {
                            soundManager.play(GameSoundEffect.CHIP_SELECT)
                            viewModel.resetHistory(myName, partnerName, bondMode)
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tod_reset_history_button")
                    ) {
                        Text("Reiniciar", fontFamily = AmorMetaSnasmFont, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun KissBattleGame(
    myUid: String,
    partnerUid: String,
    myName: String,
    partnerName: String,
    memories: List<com.example.amordiario.data.CoupleMemoryDoc>,
    soundManager: GameSoundManager,
    onSaveTurnGame: (gameKey: String, title: String, jsonBody: String, emoji: String) -> Unit,
    onCelebrate: () -> Unit
) {
    val canSync = myUid.isNotBlank() && partnerUid.isNotBlank() && myUid != partnerUid
    val remoteDoc = remember(memories) {
        memories.firstOrNull { it.id == com.example.amordiario.data.TurnGameSync.docIdFor(com.example.amordiario.data.TurnGameSync.GAME_KISS) }
    }
    var state by remember(myUid, partnerUid) {
        mutableStateOf(com.example.amordiario.data.TurnGameSync.KissBattleState.fromJson(remoteDoc?.body, myUid, partnerUid))
    }
    androidx.compose.runtime.LaunchedEffect(remoteDoc?.body, remoteDoc?.eventTimestamp, myUid, partnerUid) {
        if (remoteDoc != null && canSync) {
            val parsed = com.example.amordiario.data.TurnGameSync.KissBattleState.fromJson(remoteDoc.body, myUid, partnerUid)
            if (parsed.updatedAtMs >= state.updatedAtMs) {
                state = parsed
            }
        }
    }

    val myScore = state.scoreFor(myUid)
    val partnerScore = state.scoreFor(partnerUid)
    val myOwnerUid = myUid
    val partnerOwnerUid = partnerUid

    fun sendMyKiss(targetOwnerUid: String) {
        // Strictly abort if session is missing or attempting to tap partner's button
        if (myUid.isBlank() || myUid != targetOwnerUid) {
            soundManager.play(GameSoundEffect.ALERT)
            return
        }
        val nextScore = state.scoreFor(myUid) + 1
        val nextScores = state.scores.toMutableMap().apply { put(myUid, nextScore) }
        val (roleA, roleB) = com.example.amordiario.data.TurnGameSync.assignRoles(myUid, partnerUid)
        val next = state.copy(
            scores = nextScores,
            ownerAUid = roleA,
            ownerBUid = roleB,
            lastSenderUid = myUid,
            lastTapAtMs = System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis()
        )
        state = next
        if (canSync) {
            onSaveTurnGame(
                com.example.amordiario.data.TurnGameSync.GAME_KISS,
                "Reto de Besos · R${next.round}",
                next.toJson(),
                "💋"
            )
        }
        if (nextScore % 5 == 0) {
            soundManager.play(GameSoundEffect.SUCCESS)
            onCelebrate()
        } else {
            soundManager.play(GameSoundEffect.KISS)
        }
    }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = amorCardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kiss_battle_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                stringResource(R.string.games_kiss_title),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (canSync) "Solo puedes pulsar tu propio botón · Sincronizado por UID"
                else "Inicia sesión y vincula a tu pareja para competir",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { sendMyKiss(myOwnerUid) },
                    enabled = myUid.isNotBlank(),
                    shape = amorControlShape(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                        .testTag("kiss_my_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("💋 $myScore", fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.ExtraBold)
                        Text(myName, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        Text("Tu botón", style = MaterialTheme.typography.labelSmall)
                    }
                }
                OutlinedButton(
                    onClick = { sendMyKiss(partnerOwnerUid) },
                    enabled = false,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                        .testTag("kiss_partner_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔒 $partnerScore", fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
                        Text(partnerName, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        Text("Esperando su toque", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    if (!canSync) return@OutlinedButton
                    soundManager.play(GameSoundEffect.TAP)
                    val (roleA, roleB) = com.example.amordiario.data.TurnGameSync.assignRoles(myUid, partnerUid)
                    val reset = com.example.amordiario.data.TurnGameSync.KissBattleState(
                        scores = mapOf(myUid to 0, partnerUid to 0),
                        ownerAUid = roleA,
                        ownerBUid = roleB,
                        lastSenderUid = myUid,
                        lastTapAtMs = System.currentTimeMillis(),
                        round = state.round + 1,
                        updatedAtMs = System.currentTimeMillis()
                    )
                    state = reset
                    onSaveTurnGame(
                        com.example.amordiario.data.TurnGameSync.GAME_KISS,
                        "Reto de Besos · R${reset.round}",
                        reset.toJson(),
                        "💋"
                    )
                },
                enabled = canSync,
                shape = amorControlShape(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.games_kiss_reset_btn), fontFamily = AmorMetaSnasmFont)
            }
        }
    }
}
