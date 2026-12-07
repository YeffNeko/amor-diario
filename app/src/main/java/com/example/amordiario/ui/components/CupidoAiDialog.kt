package com.example.amordiario.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.amordiario.ai.CupidoAiMode
import com.example.amordiario.data.BondMode
import com.example.amordiario.ui.AiUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CupidoAiDialog(
    aiState: AiUiState,
    initialMode: CupidoAiMode = CupidoAiMode.LOVE_LETTER,
    bondMode: BondMode = BondMode.COUPLE,
    onAskAi: (CupidoAiMode, String) -> Unit,
    onSendToChat: (String) -> Unit,
    onSaveToJar: (String, String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val isFriends = bondMode == BondMode.FRIENDS
    var selectedMode by remember(initialMode) { mutableStateOf(initialMode) }
    var userContext by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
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
                                text = "Varka · CoreLink AI",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isFriends) {
                                    "Copiloto inteligente para mejores amigos"
                                } else {
                                    "Asistente emocional e ideas en pareja"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar Varka")
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CupidoAiMode.entries.forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text("${mode.emoji} ${mode.label}") },
                            modifier = Modifier.testTag("ai_mode_${mode.name.lowercase()}")
                        )
                    }
                }

                Text(
                    text = selectedMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (selectedMode == CupidoAiMode.MOVIES_SERIES) {
                    val movieMoods = listOf("Romántica 💕", "Comedia 😂", "Suspenso 🕵️", "Anime ✨", "Serie adictiva 🍿")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        movieMoods.forEach { tag ->
                            FilterChip(
                                selected = userContext.contains(tag, ignoreCase = true),
                                onClick = { userContext = tag },
                                label = { Text(tag, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = userContext,
                    onValueChange = { userContext = it },
                    label = {
                        Text(
                            if (selectedMode == CupidoAiMode.MOVIES_SERIES) "Género, plataforma o película parecida"
                            else "Cuéntale un detalle a Varka (opcional)"
                        )
                    },
                    placeholder = {
                        Text(
                            when (selectedMode) {
                                CupidoAiMode.MOVIES_SERIES -> "Ej. Algo entretenido para ver por videollamada..."
                                CupidoAiMode.SMART_COACH -> "Ej. Queremos ideas inteligentes según el clima de hoy..."
                                else -> if (isFriends) {
                                    "Ej. Queremos celebrar un logro o armar un plan épico..."
                                } else {
                                    "Ej. Hoy cumplimos meses, le extraño mucho..."
                                }
                            }
                        )
                    },
                    minLines = 2,
                    maxLines = 3,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_context_input")
                )

                Button(
                    onClick = { onAskAi(selectedMode, userContext) },
                    enabled = aiState !is AiUiState.Loading && aiState !is AiUiState.Streaming,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("generate_ai_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (aiState is AiUiState.Loading || aiState is AiUiState.Streaming) {
                            "Inspirando a Varka..."
                        } else {
                            "Generar con Varka"
                        },
                        fontWeight = FontWeight.SemiBold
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
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                    Text(
                                        text = "Escribiendo algo especial para ustedes...",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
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
                            AiResultCard(
                                text = state.text,
                                isStreaming = false,
                                mode = selectedMode,
                                onSendToChat = {
                                    onSendToChat(state.text)
                                    onDismiss()
                                },
                                onSaveToJar = {
                                    onSaveToJar("${selectedMode.emoji} ${selectedMode.label}", state.text)
                                },
                                onRetry = {
                                    onReset()
                                    onAskAi(selectedMode, userContext)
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
                                    OutlinedButton(onClick = { onAskAi(selectedMode, userContext) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Reintentar")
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
                text = "${mode.emoji} ${mode.label}" + if (isStreaming) " · escribiendo..." else "",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!isStreaming) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onSendToChat != null) {
                        Button(
                            onClick = onSendToChat,
                            shape = amorControlShape(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("send_ai_to_chat_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Al Chat 💌")
                        }
                    }
                    if (onSaveToJar != null) {
                        OutlinedButton(
                            onClick = onSaveToJar,
                            shape = amorControlShape(),
                            modifier = Modifier.testTag("save_ai_to_jar_button")
                        ) {
                            Text("Al Frasco 🍯")
                        }
                    }
                    if (onRetry != null) {
                        IconButton(onClick = onRetry) {
                            Icon(Icons.Default.Refresh, contentDescription = "Regenerar")
                        }
                    }
                }
            }
        }
    }
}
