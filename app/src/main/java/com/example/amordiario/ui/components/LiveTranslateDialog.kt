package com.example.amordiario.ui.components

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.amordiario.R
import com.example.amordiario.ai.LiveTranslationCatalog
import com.example.amordiario.ai.LiveTranslationTurn
import com.example.amordiario.ai.LiveTranslatorService
import com.example.amordiario.ai.LiveTranslatorStatus
import com.example.amordiario.ai.TranslationLanguage
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.LocalSoundManager

private enum class LanguagePickerTarget {
    SOURCE,
    TARGET
}

@Composable
fun LiveTranslateDialog(
    onSendToChat: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val soundManager = LocalSoundManager.current

    val translator = remember { LiveTranslatorService() }
    val state by translator.state.collectAsStateWithLifecycle()

    var pickerTarget by remember { mutableStateOf<LanguagePickerTarget?>(null) }
    var quickText by remember { mutableStateOf("") }
    var permissionDeniedNotice by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNotice = false
            translator.startSession()
        } else {
            permissionDeniedNotice = true
        }
    }

    fun startWithPermissionCheck() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            permissionDeniedNotice = false
            translator.startSession()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(translator) {
        onDispose {
            translator.release()
        }
    }

    LaunchedEffect(state.turns.size, state.liveInputTranscript, state.liveOutputTranscript) {
        val total = state.turns.size +
            if (state.liveInputTranscript.isNotBlank() || state.liveOutputTranscript.isNotBlank()) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    val closeCleanly: () -> Unit = {
        soundManager?.play(AppSoundEffect.TAP)
        focusManager.clearFocus(force = true)
        translator.stopSession()
        onDismiss()
    }

    Dialog(
        onDismissRequest = closeCleanly,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = amorCardShape(),
            color = MaterialTheme.colorScheme.surface,
            border = amorCardBorder(),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .heightIn(max = 720.dp)
                .testTag("live_translate_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = stringResource(R.string.live_translate_title),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.live_translate_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorDisplayLetterFont),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(
                                    R.string.live_translate_subtitle_fmt,
                                    LiveTranslationCatalog.ALL_LANGUAGES.size
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.turns.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.TAP)
                                    translator.clearHistory()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("live_translate_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = stringResource(R.string.live_translate_clear_desc),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = closeCleanly,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("live_translate_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.live_translate_close_desc)
                            )
                        }
                    }
                }

                // Language pair selector + swap
                val (displayLangA, displayLangB) = if (state.autoConversationMode) {
                    translator.effectiveConversationPair(state.sourceLanguage, state.targetLanguage)
                } else {
                    state.sourceLanguage to state.targetLanguage
                }
                Surface(
                    shape = amorSubcardShape(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LanguageSelectorButton(
                                label = stringResource(
                                    if (state.autoConversationMode) R.string.live_translate_lang_a_label
                                    else R.string.live_translate_source_label
                                ),
                                language = displayLangA,
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                    pickerTarget = LanguagePickerTarget.SOURCE
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("live_translate_source_button")
                            )

                            IconButton(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.SWITCH_TOGGLE)
                                    translator.swapLanguages()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("live_translate_swap_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = stringResource(R.string.live_translate_swap_desc),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            LanguageSelectorButton(
                                label = stringResource(
                                    if (state.autoConversationMode) R.string.live_translate_lang_b_label
                                    else R.string.live_translate_target_label
                                ),
                                language = displayLangB,
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                    pickerTarget = LanguagePickerTarget.TARGET
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("live_translate_target_button")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FilterChip(
                                selected = state.autoConversationMode,
                                onClick = {
                                    soundManager?.play(AppSoundEffect.SWITCH_TOGGLE)
                                    translator.toggleAutoConversationMode()
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.SwapHoriz,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(R.string.live_translate_auto_conversation_chip),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("live_translate_auto_conversation_chip")
                            )
                        }

                        AnimatedVisibility(visible = state.autoConversationMode) {
                            Text(
                                text = stringResource(R.string.live_translate_auto_conversation_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Voice selector row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiveTranslationCatalog.VOICE_PRESETS.forEach { preset ->
                        FilterChip(
                            selected = state.voicePreset.id == preset.id,
                            onClick = {
                                soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                translator.setVoicePreset(preset)
                            },
                            label = {
                                Text(
                                    text = "${preset.label} · ${preset.styleHint}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("live_translate_voice_${preset.id.lowercase()}")
                        )
                    }
                }

                // Status & Live Mic Level bar
                StatusBarRow(
                    status = state.status,
                    isMicMuted = state.isMicMuted,
                    isModelSpeaking = state.isModelSpeaking,
                    micLevel = state.micLevel
                )

                // Warnings & errors
                AnimatedVisibility(visible = permissionDeniedNotice) {
                    ErrorBannerCard(
                        text = stringResource(R.string.live_translate_mic_permission_error),
                        isWarning = false
                    )
                }
                AnimatedVisibility(visible = !state.warningMessage.isNullOrBlank()) {
                    ErrorBannerCard(
                        text = state.warningMessage.orEmpty(),
                        isWarning = true
                    )
                }
                AnimatedVisibility(visible = !state.errorMessage.isNullOrBlank()) {
                    ErrorBannerCard(
                        text = state.errorMessage.orEmpty(),
                        isWarning = false
                    )
                }

                // Transcript feed
                Surface(
                    shape = amorSubcardShape(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 150.dp, max = 280.dp)
                ) {
                    val hasLiveChunk = state.liveInputTranscript.isNotBlank() ||
                        state.liveOutputTranscript.isNotBlank()
                    if (state.turns.isEmpty() && !hasLiveChunk) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (state.autoConversationMode) R.string.live_translate_auto_empty_title
                                    else R.string.live_translate_empty_title
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(
                                    if (state.autoConversationMode) R.string.live_translate_auto_empty_body
                                    else R.string.live_translate_empty_body
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(state.turns, key = { it.id }) { turn ->
                                TranslationTurnCard(
                                    turn = turn,
                                    onCopy = {
                                        copyToClipboard(context, turn.translatedText)
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.live_translate_copied),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onSendToChat = {
                                        val arrow = if (turn.bidirectional) "⇄" else "→"
                                        onSendToChat(
                                            "🌐 ${turn.sourceLabel} $arrow ${turn.targetLabel}\n${turn.translatedText}\n(${turn.originalText})"
                                        )
                                        closeCleanly()
                                    }
                                )
                            }
                            if (hasLiveChunk) {
                                item(key = "live_turn_in_progress") {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (state.liveInputTranscript.isNotBlank()) {
                                                Text(
                                                    text = state.liveInputTranscript,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                                )
                                            }
                                            if (state.liveOutputTranscript.isNotBlank()) {
                                                Text(
                                                    text = state.liveOutputTranscript,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick text translation bar (active when session is running)
                OutlinedTextField(
                    value = quickText,
                    onValueChange = { quickText = it },
                    enabled = state.isActive,
                    placeholder = {
                        Text(
                            text = stringResource(
                                if (state.isActive) R.string.live_translate_text_hint_active
                                else R.string.live_translate_text_hint_idle
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = amorControlShape(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (quickText.isNotBlank() && state.isActive) {
                            translator.sendTextToTranslate(quickText)
                            quickText = ""
                            focusManager.clearFocus(force = true)
                        }
                    }),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (quickText.isNotBlank()) {
                                    translator.sendTextToTranslate(quickText)
                                    quickText = ""
                                    focusManager.clearFocus(force = true)
                                }
                            },
                            enabled = state.isActive && quickText.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("live_translate_send_text_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = stringResource(R.string.live_translate_send_text_desc)
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_translate_text_input")
                )

                // Primary control bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            soundManager?.play(AppSoundEffect.SWITCH_TOGGLE)
                            translator.toggleSpeaker()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.isSpeakerEnabled) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .testTag("live_translate_speaker_button")
                    ) {
                        Icon(
                            imageVector = if (state.isSpeakerEnabled) Icons.AutoMirrored.Filled.VolumeUp
                            else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = stringResource(R.string.live_translate_speaker_desc),
                            tint = if (state.isSpeakerEnabled) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (state.isActive) {
                        IconButton(
                            onClick = {
                                soundManager?.play(AppSoundEffect.SWITCH_TOGGLE)
                                translator.toggleMicMute()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.isMicMuted) MaterialTheme.colorScheme.errorContainer
                                    else MaterialTheme.colorScheme.secondaryContainer
                                )
                                .testTag("live_translate_mute_button")
                        ) {
                            Icon(
                                imageVector = if (state.isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = stringResource(R.string.live_translate_mute_desc),
                                tint = if (state.isMicMuted) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Button(
                            onClick = {
                                soundManager?.play(AppSoundEffect.TAP)
                                translator.stopSession()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            shape = amorControlShape(),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("live_translate_stop_button")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.live_translate_stop_btn),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                soundManager?.play(AppSoundEffect.AI_START)
                                startWithPermissionCheck()
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("live_translate_start_button")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.live_translate_start_btn),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    pickerTarget?.let { target ->
        val includeAuto = target == LanguagePickerTarget.SOURCE && !state.autoConversationMode
        val selectedCode = if (target == LanguagePickerTarget.SOURCE) {
            state.sourceLanguage.code
        } else {
            state.targetLanguage.code
        }
        LanguagePickerDialog(
            title = stringResource(
                if (target == LanguagePickerTarget.SOURCE) R.string.live_translate_pick_source_title
                else R.string.live_translate_pick_target_title
            ),
            includeAuto = includeAuto,
            selectedCode = selectedCode,
            onSelect = { lang ->
                if (target == LanguagePickerTarget.SOURCE) {
                    translator.setSourceLanguage(lang)
                } else {
                    translator.setTargetLanguage(lang)
                }
                pickerTarget = null
            },
            onDismiss = { pickerTarget = null }
        )
    }
}

@Composable
private fun LanguageSelectorButton(
    label: String,
    language: TranslationLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = if (language.isAuto) "${language.flag} Auto" else "${language.flag} ${language.nameEs}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatusBarRow(
    status: LiveTranslatorStatus,
    isMicMuted: Boolean,
    isModelSpeaking: Boolean,
    micLevel: Float
) {
    val label = when {
        status == LiveTranslatorStatus.CONNECTING -> stringResource(R.string.live_translate_status_connecting)
        status == LiveTranslatorStatus.ERROR -> stringResource(R.string.live_translate_status_error)
        status == LiveTranslatorStatus.IDLE -> stringResource(R.string.live_translate_status_idle)
        isModelSpeaking -> stringResource(R.string.live_translate_status_speaking)
        isMicMuted -> stringResource(R.string.live_translate_status_muted)
        status == LiveTranslatorStatus.TRANSLATING -> stringResource(R.string.live_translate_status_translating)
        else -> stringResource(R.string.live_translate_status_listening)
    }

    val animatedLevel by animateFloatAsState(
        targetValue = if (isMicMuted || status == LiveTranslatorStatus.IDLE) 0f else micLevel,
        animationSpec = tween(durationMillis = 80),
        label = "mic_level_anim"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (status == LiveTranslatorStatus.CONNECTING) {
                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
            } else {
                val dotColor = when (status) {
                    LiveTranslatorStatus.LISTENING -> if (isMicMuted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
                    LiveTranslatorStatus.TRANSLATING -> MaterialTheme.colorScheme.tertiary
                    LiveTranslatorStatus.ERROR -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline
                }
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Compact live audio bars
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val weights = listOf(0.45f, 0.85f, 1.0f, 0.7f, 0.5f)
            weights.forEach { w ->
                val barHeight = (4f + (animatedLevel * 18f * w)).dp
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (status == LiveTranslatorStatus.IDLE)
                                MaterialTheme.colorScheme.outlineVariant
                            else
                                MaterialTheme.colorScheme.primary
                        )
                )
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(text: String, isWarning: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isWarning) MaterialTheme.colorScheme.tertiaryContainer
        else MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (isWarning) MaterialTheme.colorScheme.onTertiaryContainer
            else MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun TranslationTurnCard(
    turn: LiveTranslationTurn,
    onCopy: () -> Unit,
    onSendToChat: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${turn.sourceLabel} ${if (turn.bidirectional) "⇄" else "→"} ${turn.targetLabel}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = turn.originalText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Text(
                text = turn.translatedText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = stringResource(R.string.live_translate_copy_desc),
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onSendToChat,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.varka_to_chat_btn),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguagePickerDialog(
    title: String,
    includeAuto: Boolean,
    selectedCode: String,
    onSelect: (TranslationLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, includeAuto) {
        LiveTranslationCatalog.search(query, includeAuto)
    }
    val popular = remember(includeAuto) {
        val core = LiveTranslationCatalog.POPULAR_CODES.mapNotNull { LiveTranslationCatalog.findByCode(it) }
        if (includeAuto) listOf(LiveTranslationCatalog.AUTO_DETECT) + core else core
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = amorCardShape(),
            color = MaterialTheme.colorScheme.surface,
            border = amorCardBorder(),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .testTag("live_translate_language_picker")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorDisplayLetterFont),
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.live_translate_close_desc))
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text(stringResource(R.string.live_translate_search_hint)) },
                    singleLine = true,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_translate_language_search")
                )

                if (query.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        popular.forEach { lang ->
                            FilterChip(
                                selected = lang.code == selectedCode,
                                onClick = { onSelect(lang) },
                                label = { Text(if (lang.isAuto) "🌐 Auto" else "${lang.flag} ${lang.nameEs}") }
                            )
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 360.dp)
                ) {
                    items(filtered, key = { it.code }) { lang ->
                        val isSelected = lang.code == selectedCode
                        Surface(
                            onClick = { onSelect(lang) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("live_translate_lang_${lang.code.lowercase()}")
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = lang.flag, style = MaterialTheme.typography.titleMedium)
                                    Column {
                                        Text(
                                            text = lang.nameEs,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (lang.isAuto) lang.nameEn else "${lang.nativeName} · ${lang.code}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("Amor Diario Translation", text))
}
