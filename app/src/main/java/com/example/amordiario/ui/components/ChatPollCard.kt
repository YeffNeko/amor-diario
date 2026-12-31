package com.example.amordiario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.amordiario.data.CoupleMemoryDoc
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

const val CHAT_POLL_PREFIX = "[ENCUESTA_CHAT]:"
const val CHAT_POLL_VOTE_CATEGORY = "chat_poll_vote"

data class ChatPollPayload(
    val id: String,
    val kind: String, // "poll" or "challenge"
    val question: String,
    val options: List<String>
)

data class ChatPollPreset(
    val kind: String,
    val question: String,
    val options: List<String>
)

val DAILY_CHAT_POLL_PRESETS: List<ChatPollPreset> = listOf(
    ChatPollPreset(
        kind = "challenge",
        question = "Mini reto de hoy: ¿qué plan nos recarga más?",
        options = listOf("Noche de película y manta", "Llamada con cena juntos", "Paseo sorpresa al atardecer")
    ),
    ChatPollPreset(
        kind = "poll",
        question = "¿Qué nos antojamos hoy?",
        options = listOf("Pizza casera", "Tacos o sushi", "Postre y café")
    ),
    ChatPollPreset(
        kind = "challenge",
        question = "Reto rápido: ¿qué canción define nuestro día?",
        options = listOf("Algo tranquilo y romántico", "Un temazo para bailar", "Nostalgia de la buena")
    )
)

object ChatPollCodec {
    fun parse(rawText: String): ChatPollPayload? {
        val trimmed = rawText.trim()
        if (!trimmed.startsWith(CHAT_POLL_PREFIX)) return null
        val jsonPart = trimmed.removePrefix(CHAT_POLL_PREFIX).trim()
        return try {
            val obj = JSONObject(jsonPart)
            val id = obj.optString("id").trim().take(64)
            val q = obj.optString("q").trim().take(180)
            val kind = if (obj.optString("kind") == "challenge") "challenge" else "poll"
            val arr = obj.optJSONArray("opts") ?: JSONArray()
            val opts = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val label = arr.optString(i).trim().take(80)
                if (label.isNotBlank()) opts.add(label)
            }
            if (id.isBlank() || q.isBlank() || opts.size < 2) null
            else ChatPollPayload(id = id, kind = kind, question = q, options = opts.take(4))
        } catch (_: Exception) {
            null
        }
    }

    fun encode(kind: String, question: String, options: List<String>, id: String = newPollId()): String {
        val cleanOpts = options.map { it.trim().take(80) }.filter { it.isNotBlank() }.take(4)
        val obj = JSONObject().apply {
            put("id", id)
            put("kind", if (kind == "challenge") "challenge" else "poll")
            put("q", question.trim().take(180))
            put("opts", JSONArray(cleanOpts))
        }
        return "$CHAT_POLL_PREFIX$obj"
    }

    fun newPollId(): String = "p${System.currentTimeMillis().toString(36)}${UUID.randomUUID().toString().take(4)}"

    fun voteDocId(pollId: String, uid: String): String {
        val safePoll = pollId.replace(Regex("[^a-zA-Z0-9_-]"), "").take(48)
        val safeUid = uid.replace(Regex("[^a-zA-Z0-9_-]"), "").take(48)
        return "pollvote_${safePoll}_$safeUid"
    }
}

@Composable
fun ChatPollCard(
    poll: ChatPollPayload,
    memories: List<CoupleMemoryDoc>,
    currentUserId: String,
    partnerName: String,
    onVote: (pollId: String, optionIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val voteMemories = remember(memories, poll.id) {
        memories.filter { it.category == CHAT_POLL_VOTE_CATEGORY && it.emoji == poll.id }
    }
    val counts = remember(voteMemories, poll.options.size) {
        val arr = IntArray(poll.options.size)
        voteMemories.forEach { m ->
            val idx = m.body.trim().toIntOrNull()
            if (idx != null && idx in arr.indices) arr[idx]++
        }
        arr
    }
    val totalVotes = counts.sum()
    val myVoteIdx = voteMemories.firstOrNull { it.authorUid == currentUserId }?.body?.trim()?.toIntOrNull()
    val partnerVoteIdx = voteMemories.firstOrNull { it.authorUid != currentUserId }?.body?.trim()?.toIntOrNull()
    val isChallenge = poll.kind == "challenge"

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("chat_poll_card_${poll.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isChallenge) Icons.Default.SportsEsports else Icons.Default.Poll,
                    contentDescription = if (isChallenge) "Mini reto" else "Encuesta",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isChallenge) "Mini reto diario" else "Encuesta rápida",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "$totalVotes/2 votos",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = poll.question,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            poll.options.forEachIndexed { idx, label ->
                val count = counts.getOrElse(idx) { 0 }
                val progress = if (totalVotes > 0) count.toFloat() / totalVotes.toFloat() else 0f
                val isMineSelected = myVoteIdx == idx
                val isPartnerSelected = partnerVoteIdx == idx
                val pct = if (totalVotes > 0) ((count * 100f) / totalVotes).toInt() else 0

                Surface(
                    onClick = { onVote(poll.id, idx) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isMineSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
                    },
                    border = BorderStroke(
                        width = if (isMineSelected) 1.5.dp else 0.8.dp,
                        color = if (isMineSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .semantics {
                            contentDescription = "Opción $label, $pct por ciento${if (isMineSelected) ", elegida por ti" else ""}"
                        }
                        .testTag("chat_poll_opt_${poll.id}_$idx")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isMineSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Tu voto",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isMineSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isMineSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (totalVotes > 0) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                            )
                        }
                        if (isMineSelected || isPartnerSelected) {
                            val who = buildList {
                                if (isMineSelected) add("Tú")
                                if (isPartnerSelected) add(partnerName.ifBlank { "Tu pareja" })
                            }.joinToString(" · ")
                            Text(
                                text = who,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (myVoteIdx != null && partnerVoteIdx != null && myVoteIdx == partnerVoteIdx) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "¡Coincidieron en la misma opción!",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun CreateChatPollDialog(
    onDismiss: () -> Unit,
    onCreate: (kind: String, question: String, options: List<String>) -> Unit
) {
    var kind by remember { mutableStateOf("poll") }
    var question by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    val validOptions = listOf(opt1, opt2, opt3).map { it.trim() }.filter { it.isNotBlank() }
    val canSubmit = question.trim().length >= 3 && validOptions.size >= 2

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Poll, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(if (kind == "challenge") "Nuevo mini reto" else "Nueva encuesta")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = kind == "poll",
                        onClick = { kind = "poll" },
                        label = { Text("Encuesta") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = kind == "challenge",
                        onClick = { kind = "challenge" },
                        label = { Text("Mini reto") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                Text(
                    text = "Atajos del día",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                DAILY_CHAT_POLL_PRESETS.forEach { preset ->
                    Surface(
                        onClick = {
                            kind = preset.kind
                            question = preset.question
                            opt1 = preset.options.getOrElse(0) { "" }
                            opt2 = preset.options.getOrElse(1) { "" }
                            opt3 = preset.options.getOrElse(2) { "" }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = preset.question,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it.take(180) },
                    label = { Text("Pregunta o reto") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_poll_question_input")
                )
                OutlinedTextField(
                    value = opt1,
                    onValueChange = { opt1 = it.take(80) },
                    label = { Text("Opción 1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = opt2,
                    onValueChange = { opt2 = it.take(80) },
                    label = { Text("Opción 2") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = opt3,
                    onValueChange = { opt3 = it.take(80) },
                    label = { Text("Opción 3 (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(kind, question, validOptions) },
                enabled = canSubmit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chat_poll_send_button")
            ) {
                Text("Enviar al chat")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar")
            }
        }
    )
}
