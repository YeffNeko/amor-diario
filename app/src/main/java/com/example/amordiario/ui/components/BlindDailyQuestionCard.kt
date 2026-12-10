package com.example.amordiario.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect

@Composable
fun BlindDailyQuestionCard(
    currentUserId: String,
    myName: String,
    partnerName: String,
    blindAnswers: List<BlindQuestionAnswerDoc>,
    onSubmitAnswer: (dayKey: String, questionId: String, questionText: String, answerText: String) -> Unit,
    onShareUnlockedToChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var dayKey by remember { mutableStateOf(CoupleContentRepository.currentDayKey()) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000L)
            val latestKey = CoupleContentRepository.currentDayKey()
            if (latestKey != dayKey) {
                dayKey = latestKey
            }
        }
    }
    val todayQuestion = remember(dayKey) { CoupleContentRepository.getDailyBlindQuestion(dayKey) }

    val todayAnswers = remember(blindAnswers, dayKey, todayQuestion.id) {
        blindAnswers.filter { it.dayKey == dayKey && it.questionId == todayQuestion.id }
    }
    val myAnswer = todayAnswers.firstOrNull { it.authorUid == currentUserId }
    val partnerAnswer = todayAnswers.firstOrNull { it.authorUid != currentUserId }
    val bothAnswered = myAnswer != null && partnerAnswer != null

    var draft by remember(myAnswer?.answerText) { mutableStateOf(myAnswer?.answerText.orEmpty()) }
    var editing by remember { mutableStateOf(false) }
    var showPastHistory by remember { mutableStateOf(false) }

    val pastUnlockedDays = remember(blindAnswers, dayKey) {
        blindAnswers
            .filter { it.dayKey != dayKey }
            .groupBy { "${it.dayKey}|${it.questionId}" }
            .values
            .filter { it.size >= 2 }
            .sortedByDescending { it.firstOrNull()?.dayKey.orEmpty() }
            .take(5)
    }

    val isPipBoy = isPipBoyTerminalTheme()
    val isGlass = isLiquidGlassTheme()
    val isPokedex = isPokedexTheme()
    val playSound = rememberPlaySound()

    AmorGlassCard(
        shape = amorCardShape(),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (bothAnswered) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = stringResource(
                            if (bothAnswered) R.string.blind_unlocked_desc else R.string.blind_locked_desc
                        ),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = when {
                                isPipBoy -> "PREGUNTA_CIEGA // LOCKED"
                                isPokedex -> "DEX // PREGUNTA DIARIA"
                                else -> stringResource(R.string.blind_title)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (bothAnswered) {
                                if (isPipBoy) "STATUS: UNLOCKED // 2/2" else stringResource(R.string.blind_unlocked_sub)
                            } else {
                                stringResource(R.string.blind_rotation_sub)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = if (isPipBoy) RoundedCornerShape(2.dp) else RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = todayQuestion.category,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = amorSubcardShape(),
                color = if (isGlass) {
                    androidx.compose.ui.graphics.Color.White.copy(alpha = 0.56f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.68f)
                },
                border = amorCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isPipBoy) "> ${todayQuestion.question}" else "✨ ${todayQuestion.question}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(14.dp)
                )
            }

            if (myAnswer == null || editing) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text(stringResource(R.string.blind_input_label_fmt, myName)) },
                    minLines = 2,
                    maxLines = 4,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blind_question_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (editing) {
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.TAP)
                                editing = false
                            },
                            shape = amorControlShape(),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(stringResource(R.string.common_cancel), fontFamily = AmorMetaSnasmFont)
                        }
                    }
                    Button(
                        onClick = {
                            if (draft.isNotBlank()) {
                                playSound(AppSoundEffect.SUCCESS)
                                onSubmitAnswer(dayKey, todayQuestion.id, todayQuestion.question, draft.trim())
                                editing = false
                            }
                        },
                        enabled = draft.isNotBlank(),
                        shape = amorControlShape(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("blind_question_submit")
                    ) {
                        Text(stringResource(R.string.blind_submit_btn))
                    }
                }
            } else {
                // Both partner & self cards
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = amorSubcardShape(),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "💖 $myName",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = {
                                    playSound(AppSoundEffect.TAP)
                                    editing = true
                                }) {
                                    Text(stringResource(R.string.blind_edit_btn), style = MaterialTheme.typography.labelSmall, fontFamily = AmorMetaSnasmFont)
                                }
                            }
                            Text(myAnswer.answerText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Surface(
                        shape = amorSubcardShape(),
                        color = if (bothAnswered) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "💞 ${partnerAnswer?.authorName ?: partnerName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (bothAnswered) {
                                Text(partnerAnswer.answerText, style = MaterialTheme.typography.bodyMedium)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (partnerAnswer != null) "••••••••••••••"
                                        else stringResource(R.string.blind_unlock_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.VisibilityOff,
                                            contentDescription = stringResource(R.string.blind_hidden_desc),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.blind_waiting_fmt, partnerName),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (bothAnswered) {
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.MSG_SENT)
                                onShareUnlockedToChat(
                                    "🔓 Pregunta Ciega del Día:\n\"${todayQuestion.question}\"\n\n" +
                                        "💖 $myName: ${myAnswer.answerText}\n" +
                                        "💞 ${partnerAnswer.authorName}: ${partnerAnswer.answerText}"
                                )
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("blind_question_share_chat")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.blind_share_chat_btn), fontFamily = AmorMetaSnasmFont)
                        }
                    }
                }
            }

            if (pastUnlockedDays.isNotEmpty()) {
                TextButton(
                    onClick = {
                        playSound(AppSoundEffect.CARD_OPEN)
                        showPastHistory = !showPastHistory
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        if (showPastHistory) stringResource(R.string.blind_hide_history)
                        else stringResource(R.string.blind_show_history_fmt, pastUnlockedDays.size),
                        fontFamily = AmorMetaSnasmFont
                    )
                }
                if (showPastHistory) {
                    pastUnlockedDays.forEach { pair ->
                        val first = pair.first()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "📅 ${first.dayKey} · ${first.questionText}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                pair.forEach { ans ->
                                    Text(
                                        text = "• ${ans.authorName}: ${ans.answerText}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
