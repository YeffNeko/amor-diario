package com.example.amordiario.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.amordiario.R
import com.example.amordiario.ai.CupidoAiMode
import com.example.amordiario.ai.CupidoAiService
import com.example.amordiario.data.BondMode
import com.example.amordiario.ui.AiUiState
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.LocalSoundManager

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CupidoAiDialog(
    aiState: AiUiState,
    initialMode: CupidoAiMode = CupidoAiMode.LOVE_LETTER,
    bondMode: BondMode = BondMode.COUPLE,
    onModeSelected: (CupidoAiMode) -> Unit = {},
    onAskAi: (CupidoAiMode, String) -> Unit,
    onSendToChat: (String) -> Unit,
    onSaveToJar: (String, String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
    onOpenLiveTranslate: (() -> Unit)? = null
) {
    val isFriends = bondMode == BondMode.FRIENDS
    val focusManager = LocalFocusManager.current
    val soundManager = LocalSoundManager.current
    var selectedMode by remember(initialMode) { mutableStateOf(initialMode) }
    var userContext by remember { mutableStateOf("") }
    val dismissCleanly: () -> Unit = {
        soundManager?.play(AppSoundEffect.TAP)
        focusManager.clearFocus(force = true)
        onDismiss()
    }

    Dialog(onDismissRequest = dismissCleanly) {
        Surface(
            shape = amorCardShape(),
            color = MaterialTheme.colorScheme.surface,
            border = amorCardBorder(),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Varka",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.varka_dialog_title),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmorDisplayLetterFont),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(
                                    if (isFriends) R.string.varka_dialog_subtitle_friends
                                    else R.string.varka_dialog_subtitle_couple
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = dismissCleanly) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.varka_dialog_close_desc))
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CupidoAiMode.entries.forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = {
                                soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                selectedMode = mode
                                onModeSelected(mode)
                            },
                            label = {
                                Text(
                                    "${mode.emoji} ${mode.label}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont)
                                )
                            },
                            modifier = Modifier.testTag("ai_mode_${mode.name.lowercase()}")
                        )
                    }
                }

                Text(
                    text = selectedMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (onOpenLiveTranslate != null) {
                    OutlinedButton(
                        onClick = {
                            soundManager?.play(AppSoundEffect.CARD_OPEN)
                            onDismiss()
                            onOpenLiveTranslate()
                        },
                        shape = amorControlShape(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("varka_open_live_translate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.live_translate_open_from_varka),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (selectedMode == CupidoAiMode.MOVIES_SERIES) {
                    val movieMoods = listOf(
                        stringResource(R.string.varka_movie_tag1),
                        stringResource(R.string.varka_movie_tag2),
                        stringResource(R.string.varka_movie_tag3),
                        stringResource(R.string.varka_movie_tag4),
                        stringResource(R.string.varka_movie_tag5)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        movieMoods.forEach { tag ->
                            FilterChip(
                                selected = userContext.contains(tag, ignoreCase = true),
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                    userContext = tag
                                },
                                label = { Text(tag, style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont)) }
                            )
                        }
                    }
                }

                val isBusy = aiState is AiUiState.Loading || aiState is AiUiState.Streaming
                val triggerGenerate: () -> Unit = {
                    if (!isBusy) {
                        focusManager.clearFocus(force = true)
                        onAskAi(selectedMode, userContext.trim())
                    }
                }

                OutlinedTextField(
                    value = userContext,
                    onValueChange = { userContext = it },
                    enabled = true,
                    label = {
                        Text(
                            stringResource(
                                if (selectedMode == CupidoAiMode.MOVIES_SERIES) R.string.varka_input_label_movies
                                else R.string.varka_input_label_default
                            )
                        )
                    },
                    placeholder = {
                        Text(
                            stringResource(
                                when (selectedMode) {
                                    CupidoAiMode.MOVIES_SERIES -> R.string.varka_input_hint_movies
                                    CupidoAiMode.SMART_COACH -> R.string.varka_input_hint_coach
                                    else -> if (isFriends) R.string.varka_input_hint_friends else R.string.varka_input_hint_couple
                                }
                            )
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = triggerGenerate,
                            enabled = !isBusy,
                            modifier = Modifier.testTag("ai_quick_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = stringResource(R.string.varka_send_desc),
                                tint = if (!isBusy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { triggerGenerate() }),
                    minLines = 2,
                    maxLines = 3,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_context_input")
                )

                Button(
                    onClick = triggerGenerate,
                    enabled = !isBusy,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("generate_ai_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (isBusy) R.string.varka_dialog_generating
                            else R.string.varka_dialog_generate
                        ),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedContent(targetState = aiState, label = "ai_response_anim") { state ->
                    when (state) {
                        AiUiState.Idle -> Unit
                        AiUiState.Loading -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = amorSubcardShape(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                    Text(
                                        text = stringResource(R.string.varka_dialog_loading),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.TAP)
                                            onReset()
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            stringResource(R.string.varka_dialog_cancel),
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        is AiUiState.Streaming -> {
                            AiResultCard(
                                text = state.text,
                                isStreaming = true,
                                mode = selectedMode,
                                onSendToChat = null,
                                onSaveToJar = null,
                                onRetry = null
                            )
                        }

                        is AiUiState.Success -> {
                            val cleanText = CupidoAiService.sanitizeVarkaOutput(state.text, isStreaming = false)
                            AiResultCard(
                                text = cleanText,
                                isStreaming = false,
                                mode = selectedMode,
                                onSendToChat = {
                                    onSendToChat(cleanText)
                                    dismissCleanly()
                                },
                                onSaveToJar = {
                                    onSaveToJar("${selectedMode.emoji} ${selectedMode.label}", cleanText)
                                },
                                onRetry = {
                                    focusManager.clearFocus(force = true)
                                    onReset()
                                    onAskAi(selectedMode, userContext.trim())
                                }
                            )
                        }

                        is AiUiState.Error -> {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = amorSubcardShape(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = state.message,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                soundManager?.play(AppSoundEffect.TAP)
                                                focusManager.clearFocus(force = true)
                                                onReset()
                                                onAskAi(selectedMode, userContext.trim())
                                            },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(stringResource(R.string.varka_dialog_retry), maxLines = 1, softWrap = false)
                                        }
                                        OutlinedButton(
                                            onClick = dismissCleanly,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(stringResource(R.string.varka_dialog_close), maxLines = 1, softWrap = false)
                                        }
                                    }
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
private fun AiResultCard(
    text: String,
    isStreaming: Boolean,
    mode: CupidoAiMode,
    onSendToChat: (() -> Unit)?,
    onSaveToJar: (() -> Unit)?,
    onRetry: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = amorSubcardShape(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${mode.emoji} ${mode.label}" + if (isStreaming) stringResource(R.string.varka_streaming_suffix) else "",
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            val renderedText = remember(text, isStreaming) {
                CupidoAiService.sanitizeVarkaOutput(text, isStreaming = isStreaming)
            }
            Text(
                text = renderedText,
                style = if (mode == CupidoAiMode.LOVE_LETTER) {
                    MaterialTheme.typography.bodyLarge.copy(fontFamily = AmorDisplayLetterFont)
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!isStreaming) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onSendToChat != null) {
                        Button(
                            onClick = onSendToChat,
                            shape = amorControlShape(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp)
                                .testTag("send_ai_to_chat_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                stringResource(R.string.varka_to_chat_btn),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (onSaveToJar != null) {
                        OutlinedButton(
                            onClick = onSaveToJar,
                            shape = amorControlShape(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .testTag("save_ai_to_jar_button")
                        ) {
                            Text(
                                stringResource(R.string.varka_to_jar_btn),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (onRetry != null) {
                        IconButton(onClick = onRetry) {
                            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.varka_regenerate_desc))
                        }
                    }
                }
            }
        }
    }
}
