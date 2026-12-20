package com.example.amordiario.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.amordiario.R
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleQuestion
import com.example.amordiario.data.ThinkingStatusLogic
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect

@Composable
fun BlindDailyQuestionCard(
    currentUserId: String,
    myName: String,
    partnerName: String,
    blindAnswers: List<BlindQuestionAnswerDoc>,
    memories: List<CoupleMemoryDoc> = emptyList(),
    onSubmitAnswer: (dayKey: String, questionId: String, questionText: String, answerText: String) -> Unit,
    onShareUnlockedToChat: (String) -> Unit,
    onReactToAnswer: (dayKey: String, questionId: String, questionText: String, emoji: String, label: String) -> Unit = { _, _, _, _, _ -> },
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

    var useWildcardMode by remember { mutableStateOf(false) }
    var wildcardVariant by remember(dayKey) { mutableIntStateOf(0) }

    val todayStandardQuestion = remember(dayKey) {
        CoupleContentRepository.getDailyBlindQuestion(dayKey)
    }

    val todayWildcardAnswers = remember(blindAnswers, dayKey) {
        blindAnswers.filter { it.dayKey == dayKey && ThinkingStatusLogic.isWildcardQuestionId(it.questionId) }
    }
    val myWildcardAnswer = todayWildcardAnswers.firstOrNull { it.authorUid == currentUserId }
    val partnerWildcardAnswer = todayWildcardAnswers.firstOrNull { it.authorUid != currentUserId }
    val anchoredWildcardDoc = myWildcardAnswer ?: partnerWildcardAnswer

    val wildcardQuestion = remember(dayKey, wildcardVariant, anchoredWildcardDoc?.questionId, anchoredWildcardDoc?.questionText) {
        if (wildcardVariant == 0 && anchoredWildcardDoc != null) {
            CoupleContentRepository.wildcardQuestionsPool.firstOrNull { it.id == anchoredWildcardDoc.questionId }
                ?: CoupleQuestion(
                    id = anchoredWildcardDoc.questionId,
                    category = "Comodín ✨",
                    question = anchoredWildcardDoc.questionText
                )
        } else {
            CoupleContentRepository.getDailyWildcardQuestion(dayKey, wildcardVariant)
        }
    }

    val rawActiveQuestion = if (useWildcardMode) wildcardQuestion else todayStandardQuestion
    val activeQuestion = resolveLocalizedDailyQuestion(rawActiveQuestion)

    val todayAnswers = remember(blindAnswers, dayKey, activeQuestion.id) {
        blindAnswers.filter { it.dayKey == dayKey && it.questionId == activeQuestion.id }
    }
    val myAnswer = todayAnswers.firstOrNull { it.authorUid == currentUserId }
    val partnerAnswer = todayAnswers.firstOrNull { it.authorUid != currentUserId }
    val bothAnswered = myAnswer != null && partnerAnswer != null

    val reactions = remember(memories, dayKey, activeQuestion.id) {
        ThinkingStatusLogic.resolveBlindReactions(memories, dayKey, activeQuestion.id)
    }
    val myReaction = reactions.firstOrNull { it.authorUid == currentUserId }
    val partnerReaction = reactions.firstOrNull { it.authorUid != currentUserId }

    var draft by remember(myAnswer?.answerText, activeQuestion.id) {
        mutableStateOf(myAnswer?.answerText.orEmpty())
    }
    var editing by remember(activeQuestion.id) { mutableStateOf(false) }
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
                                isPipBoy && useWildcardMode -> "COMODÍN // WILDCARD"
                                isPipBoy -> "PREGUNTA_CIEGA // LOCKED"
                                isPokedex && useWildcardMode -> "DEX // COMODÍN DIARIO"
                                isPokedex -> "DEX // PREGUNTA DIARIA"
                                useWildcardMode -> stringResource(R.string.blind_wildcard_title)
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
                        text = activeQuestion.category,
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

            // Daily vs Wildcard mode toggle + optional reroll when wildcard hasn't started yet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dailySelected = !useWildcardMode
                Surface(
                    onClick = {
                        if (useWildcardMode) {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            useWildcardMode = false
                        }
                    },
                    shape = amorControlShape(),
                    color = if (dailySelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    },
                    border = if (dailySelected) {
                        BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        amorCardBorder()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("blind_mode_daily_chip")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = stringResource(R.string.blind_mode_daily),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = if (dailySelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (dailySelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val wildcardSelected = useWildcardMode
                Surface(
                    onClick = {
                        if (!useWildcardMode) {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            useWildcardMode = true
                        }
                    },
                    shape = amorControlShape(),
                    color = if (wildcardSelected) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    },
                    border = if (wildcardSelected) {
                        BorderStroke(1.2.dp, MaterialTheme.colorScheme.tertiary)
                    } else {
                        amorCardBorder()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("blind_mode_wildcard_chip")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = stringResource(R.string.blind_mode_wildcard),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = if (wildcardSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (wildcardSelected) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (partnerWildcardAnswer != null && !useWildcardMode) {
                Surface(
                    onClick = {
                        playSound(AppSoundEffect.CARD_OPEN)
                        useWildcardMode = true
                    },
                    shape = amorSubcardShape(),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    border = amorCardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blind_partner_wildcard_hint")
                ) {
                    Text(
                        text = "🎲 " + stringResource(R.string.blind_wildcard_partner_badge_fmt, partnerName),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isPipBoy) "> ${activeQuestion.question}" else "✨ ${activeQuestion.question}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (useWildcardMode && myAnswer == null && partnerWildcardAnswer == null) {
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                wildcardVariant += 1
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("blind_wildcard_reroll_button")
                        ) {
                            Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.blind_wildcard_reroll),
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = AmorMetaSnasmFont
                            )
                        }
                    }
                }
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
                                onSubmitAnswer(dayKey, activeQuestion.id, activeQuestion.question, draft.trim())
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
                            if (bothAnswered && partnerReaction != null) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    border = amorCardBorder(),
                                    modifier = Modifier.testTag("blind_partner_reaction_badge")
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.blind_partner_reacted_fmt,
                                            partnerName,
                                            partnerReaction.emoji,
                                            partnerReaction.label
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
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
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "💞 ${partnerAnswer?.authorName ?: partnerName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (bothAnswered) {
                                Text(partnerAnswer.answerText, style = MaterialTheme.typography.bodyMedium)

                                Text(
                                    text = stringResource(R.string.blind_reactions_header),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AmorMetaSnasmFont,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThinkingStatusLogic.quickReactions.forEach { option ->
                                        val localizedLabel = when (option.key) {
                                            "loved" -> stringResource(R.string.blind_react_loved)
                                            "sweet" -> stringResource(R.string.blind_react_sweet)
                                            "agree" -> stringResource(R.string.blind_react_agree)
                                            "hug" -> stringResource(R.string.blind_react_hug)
                                            else -> stringResource(R.string.blind_react_more)
                                        }
                                        val isSelected = myReaction?.emoji == option.emoji &&
                                            myReaction.label.equals(localizedLabel, ignoreCase = true)
                                        Surface(
                                            onClick = {
                                                playSound(AppSoundEffect.CHIP_SELECT)
                                                onReactToAnswer(
                                                    dayKey,
                                                    activeQuestion.id,
                                                    activeQuestion.question,
                                                    option.emoji,
                                                    localizedLabel
                                                )
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                                            },
                                            border = if (isSelected) {
                                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                            } else {
                                                amorCardBorder()
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("blind_quick_react_${option.key}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(option.emoji)
                                                Text(
                                                    text = localizedLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) {
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    },
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                if (myReaction != null) {
                                    Text(
                                        text = stringResource(
                                            R.string.blind_you_reacted_fmt,
                                            myReaction.emoji,
                                            myReaction.label
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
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
                                    "🔓 ${activeQuestion.category}:\n\"${activeQuestion.question}\"\n\n" +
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

@Composable
private fun resolveLocalizedDailyQuestion(raw: CoupleQuestion): CoupleQuestion {
    val localizedCategory = when (raw.id) {
        "dec_1", "dec_2", "dec_3", "dec_4" -> stringResource(R.string.dec_cat_christmas)
        "dec_5", "dec_6", "dec_7", "dec_8" -> stringResource(R.string.dec_cat_year_end)
        "dec_9", "dec_10", "dec_11", "dec_12" -> stringResource(R.string.dec_cat_wishes)
        else -> when (raw.category) {
            "Navidad" -> stringResource(R.string.dec_cat_christmas)
            "Fin de año" -> stringResource(R.string.dec_cat_year_end)
            "Deseos" -> stringResource(R.string.dec_cat_wishes)
            else -> raw.category
        }
    }
    val localizedText = when (raw.id) {
        "dec_1" -> stringResource(R.string.dec_q1)
        "dec_2" -> stringResource(R.string.dec_q2)
        "dec_3" -> stringResource(R.string.dec_q3)
        "dec_4" -> stringResource(R.string.dec_q4)
        "dec_5" -> stringResource(R.string.dec_q5)
        "dec_6" -> stringResource(R.string.dec_q6)
        "dec_7" -> stringResource(R.string.dec_q7)
        "dec_8" -> stringResource(R.string.dec_q8)
        "dec_9" -> stringResource(R.string.dec_q9)
        "dec_10" -> stringResource(R.string.dec_q10)
        "dec_11" -> stringResource(R.string.dec_q11)
        "dec_12" -> stringResource(R.string.dec_q12)
        else -> raw.question
    }
    return raw.copy(category = localizedCategory, question = localizedText)
}

