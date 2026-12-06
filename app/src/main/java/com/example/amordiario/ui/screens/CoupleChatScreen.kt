package com.example.amordiario.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.util.ImageAndDrawingCodec
import com.example.amordiario.util.VoiceNotePlayer
import com.example.amordiario.util.VoiceNoteRecorder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CoupleChatScreen(
    currentUserId: String,
    profile: UserProfileDoc?,
    messages: List<CoupleChatMessageDoc>,
    partnerStatus: CoupleMemberStatusDoc? = null,
    onSendMessage: (
        text: String,
        stickerEmoji: String?,
        msgType: String,
        audioBase64: String?,
        audioDurationSec: Long?,
        imageBase64: String?,
        mediaUrl: String?
    ) -> Unit,
    onToggleHeart: (CoupleChatMessageDoc) -> Unit,
    onReactMessage: (CoupleChatMessageDoc, String) -> Unit = { _, _ -> },
    onSaveLetterToJar: (title: String, body: String) -> Unit,
    onSaveNoteItToGallery: (title: String, imageBase64: String) -> Unit,
    onPinNoteItWidget: (String) -> Unit,
    onOpenCupidoAi: () -> Unit,
    onOpenNoteItStudio: () -> Unit,
    onOpenVideoCall: () -> Unit,
    onJoinInAppCall: (roomUrl: String, audioOnly: Boolean) -> Unit,
    isWideLayout: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var messageInput by remember { mutableStateOf("") }
    var showLetterPicker by remember { mutableStateOf(false) }

    val voiceRecorder = remember { VoiceNoteRecorder(context) }
    val voicePlayer = remember { VoiceNotePlayer(context) }
    var isRecording by remember { mutableStateOf(false) }
    var playingMessageId by remember { mutableStateOf<String?>(null) }
    var voiceError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            voiceRecorder.stopSilently()
            voicePlayer.stop()
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceError = null
            isRecording = voiceRecorder.startRecording()
            if (!isRecording) {
                voiceError = "No se pudo iniciar la grabación de audio."
            }
        } else {
            voiceError = "Permiso de micrófono necesario para enviar notas de voz."
        }
    }

    val stickers = listOf("❤️", "😘", "🫂", "🌹", "🥺", "✨", "🐥", "💍")
    val partnerName = profile?.girlfriendNickname?.ifBlank { profile.girlfriendName } ?: "Mi Amor"
    val myName = profile?.boyfriendName ?: "Tú"
    var showBubbleAvatars by remember { mutableStateOf(true) }
    var activeReactionPickerMsgId by remember { mutableStateOf<String?>(null) }
    val partnerAvatarBitmap = remember(partnerStatus?.avatarBase64) {
        ImageAndDrawingCodec.decodeBase64ToBitmap(partnerStatus?.avatarBase64)?.asImageBitmap()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideLayout) 960.dp else 640.dp)
        ) {
            // Top Chat Header with Partner Avatar & Live Mood
            Surface(
                tonalElevation = 2.dp,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CoupleAvatarCircle(
                            displayName = partnerName,
                            avatarBitmap = partnerAvatarBitmap,
                            photoUrl = partnerStatus?.photoUrl,
                            size = 44.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = partnerName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = partnerStatus?.let { "${it.moodEmoji} ${it.moodLabel}" }
                                    ?: "Sala privada de pareja 💬",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalIconButton(
                            onClick = { showBubbleAvatars = !showBubbleAvatars },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (showBubbleAvatars) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                            modifier = Modifier.testTag("chat_toggle_avatars_button")
                        ) {
                            Icon(
                                Icons.Default.AccountCircle,
                                contentDescription = if (showBubbleAvatars) "Ocultar avatares en mensajes" else "Mostrar avatares en mensajes"
                            )
                        }
                        FilledTonalIconButton(
                            onClick = onOpenVideoCall,
                            modifier = Modifier.testTag("chat_video_call_button")
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = "Videollamada de pareja")
                        }
                        FilledTonalIconButton(
                            onClick = onOpenVideoCall,
                            modifier = Modifier.testTag("chat_call_button")
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Llamada de voz en la app")
                        }
                        FilledTonalIconButton(
                            onClick = { showLetterPicker = true },
                            modifier = Modifier.testTag("chat_letter_picker_button")
                        ) {
                            Icon(Icons.Default.MailOutline, contentDescription = "Enviar carta")
                        }
                        FilledTonalIconButton(
                            onClick = onOpenCupidoAi,
                            modifier = Modifier.testTag("chat_cupido_ai_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Varka")
                        }
                    }
                }
            }

            if (voiceError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = voiceError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("💌", fontSize = 36.sp)
                                Text(
                                    text = "Su chat privado está listo",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Envía un mensaje, una nota de voz, una carta o un sticker romántico. Cada mensaje se filtra por su ID de pareja (${profile?.coupleId ?: "..."}).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                itemsIndexed(messages, key = { idx, it -> it.id.ifBlank { "${idx}_${it.senderUid}_${it.createdAt}" } }) { index, msg ->
                    val currentDate = msg.createdAt?.toDate()
                    val prevDate = messages.getOrNull(index - 1)?.createdAt?.toDate()
                    val showDateHeader = index == 0 || !isSameCalendarDay(currentDate, prevDate)
                    if (showDateHeader) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                            ) {
                                Text(
                                    text = formatChatDateHeader(currentDate),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    val isMine = msg.senderUid == currentUserId
                    val msgKey = msg.id.ifBlank { "${index}_${msg.senderUid}" }
                    ChatMessageBubble(
                        msg = msg,
                        isMine = isMine,
                        isPlayingVoice = playingMessageId == msg.id,
                        isWideLayout = isWideLayout,
                        showAvatar = showBubbleAvatars && !isMine,
                        partnerName = partnerName,
                        partnerAvatarBitmap = partnerAvatarBitmap,
                        partnerPhotoUrl = partnerStatus?.photoUrl,
                        showReactionPicker = activeReactionPickerMsgId == msgKey,
                        onToggleReactionPicker = {
                            activeReactionPickerMsgId = if (activeReactionPickerMsgId == msgKey) null else msgKey
                        },
                        onSelectReaction = { emoji ->
                            activeReactionPickerMsgId = null
                            onReactMessage(msg, emoji)
                        },
                        onToggleHeart = { onToggleHeart(msg) },
                        onReturnHug = {
                            onSendMessage("🫂 ¡Te devuelvo ese abrazo gigante con todo mi amor!", "🫂", "hug", null, null, null, null)
                        },
                        onPlayVoice = {
                            val b64 = msg.audioBase64
                            if (!b64.isNullOrBlank()) {
                                if (playingMessageId == msg.id) {
                                    voicePlayer.stop()
                                    playingMessageId = null
                                } else {
                                    playingMessageId = msg.id
                                    voicePlayer.playBase64(msg.id, b64) {
                                        playingMessageId = null
                                    }
                                }
                            }
                        },
                        onSaveToJar = {
                            val cleaned = msg.messageText
                                .removePrefix("[CARTA_ROMANTICA]:")
                                .removePrefix("[DUELO_PREGUNTAS]:")
                                .trim()
                            onSaveLetterToJar("Carta de ${msg.senderName}", cleaned)
                        },
                        onSaveNoteItToGallery = {
                            msg.imageBase64?.let { b64 ->
                                onSaveNoteItToGallery("NoteIt de ${msg.senderName}", b64)
                            }
                        },
                        onPinWidget = {
                            msg.imageBase64?.let { b64 -> onPinNoteItWidget(b64) }
                        },
                        onJoinVideoCall = { url ->
                            onJoinInAppCall(url, false)
                        },
                        onJoinVoiceCall = { url ->
                            onJoinInAppCall(url, true)
                        }
                    )
                }
            }

            // Quick Stickers strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stickers.forEach { emoji ->
                    Surface(
                        onClick = { onSendMessage(emoji, emoji, "sticker", null, null, null, null) },
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.testTag("sticker_$emoji")
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 20.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Composer Bar
            Surface(
                tonalElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = onOpenNoteItStudio,
                        enabled = !isRecording,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_noteit_button")
                    ) {
                        Icon(Icons.Default.Brush, contentDescription = "Enviar dibujo o foto NoteIt")
                    }

                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        placeholder = {
                            Text(if (isRecording) "🎙️ Grabando..." else "Mensaje de amor...")
                        },
                        enabled = !isRecording,
                        maxLines = 3,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )

                    // Voice Note Record / Stop Button
                    FilledIconButton(
                        onClick = {
                            if (isRecording) {
                                val recorded = voiceRecorder.stopAndEncodeBase64()
                                isRecording = false
                                if (recorded != null) {
                                    onSendMessage(
                                        "🎙️ Nota de voz (${recorded.second}s)",
                                        null,
                                        "voice",
                                        recorded.first,
                                        recorded.second,
                                        null,
                                        null
                                    )
                                } else {
                                    voiceError = "La nota de voz fue demasiado larga o vacía."
                                }
                            } else {
                                val hasMic = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasMic) {
                                    voiceError = null
                                    isRecording = voiceRecorder.startRecording()
                                    if (!isRecording) {
                                        voiceError = "No se pudo abrir el micrófono en este dispositivo."
                                    }
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (isRecording) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            contentColor = if (isRecording) {
                                MaterialTheme.colorScheme.onError
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_voice_record_button")
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isRecording) "Detener y enviar nota de voz" else "Grabar nota de voz"
                        )
                    }

                    // Send Text Button
                    FilledIconButton(
                        onClick = {
                            val trimmed = messageInput.trim()
                            if (trimmed.isNotEmpty()) {
                                onSendMessage(trimmed, null, "text", null, null, null, null)
                                messageInput = ""
                            }
                        },
                        enabled = messageInput.isNotBlank() && !isRecording,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar mensaje")
                    }
                }
            }
        }
    }

    if (showLetterPicker) {
        AlertDialog(
            onDismissRequest = { showLetterPicker = false },
            title = { Text("Enviar Carta al Chat 💌", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(CoupleContentRepository.allMessages, key = { it.id }) { msg ->
                        val body = CoupleContentRepository.formatLoveText(msg.text, partnerName, myName)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSendMessage(
                                        "[CARTA_ROMANTICA]: ${msg.emoji} ${msg.title}\n\n$body",
                                        msg.emoji,
                                        "letter",
                                        null,
                                        null,
                                        null,
                                        null
                                    )
                                    showLetterPicker = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${msg.emoji} ${msg.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLetterPicker = false }) { Text("Cerrar") }
            }
        )
    }
}

private fun isSameCalendarDay(a: Date?, b: Date?): Boolean {
    if (a == null && b == null) return true
    if (a == null || b == null) return false
    val ca = Calendar.getInstance().apply { time = a }
    val cb = Calendar.getInstance().apply { time = b }
    return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
        ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
}

private fun formatChatDateHeader(date: Date?): String {
    if (date == null) return "Hoy"
    val now = Date()
    if (isSameCalendarDay(date, now)) return "Hoy"
    val yesterday = Calendar.getInstance().apply {
        time = now
        add(Calendar.DAY_OF_YEAR, -1)
    }.time
    if (isSameCalendarDay(date, yesterday)) return "Ayer"
    return SimpleDateFormat("dd MMM yyyy", Locale("es", "ES")).format(date)
}

@Composable
private fun CoupleAvatarCircle(
    displayName: String,
    avatarBitmap: ImageBitmap?,
    photoUrl: String?,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "💞"
    var photoLoadFailed by remember(photoUrl) { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f), CircleShape)
    ) {
        when {
            avatarBitmap != null -> {
                Image(
                    bitmap = avatarBitmap,
                    contentDescription = "Avatar de $displayName",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            !photoUrl.isNullOrBlank() && !photoLoadFailed -> {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "Avatar de $displayName",
                    contentScale = ContentScale.Crop,
                    onError = { photoLoadFailed = true },
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Text(
                    text = initial,
                    style = if (size >= 40.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatMessageBubble(
    msg: CoupleChatMessageDoc,
    isMine: Boolean,
    isPlayingVoice: Boolean,
    isWideLayout: Boolean,
    showAvatar: Boolean,
    partnerName: String,
    partnerAvatarBitmap: ImageBitmap?,
    partnerPhotoUrl: String?,
    showReactionPicker: Boolean,
    onToggleReactionPicker: () -> Unit,
    onSelectReaction: (String) -> Unit,
    onToggleHeart: () -> Unit,
    onReturnHug: () -> Unit,
    onPlayVoice: () -> Unit,
    onSaveToJar: () -> Unit,
    onSaveNoteItToGallery: () -> Unit,
    onPinWidget: () -> Unit,
    onJoinVideoCall: (String) -> Unit,
    onJoinVoiceCall: (String) -> Unit
) {
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val timeText = msg.createdAt?.toDate()?.let { timeFormatter.format(it) } ?: "Ahora"
    val isSpecialLetter = msg.msgType == "letter" || msg.messageText.startsWith("[CARTA_ROMANTICA]:")
    val isQuizDuel = msg.msgType == "quiz" || msg.messageText.startsWith("[DUELO_PREGUNTAS]:")
    val isVoice = msg.msgType == "voice" && !msg.audioBase64.isNullOrBlank()
    val isNoteIt = !msg.imageBase64.isNullOrBlank()
    val isVideoCall = msg.msgType == "video_call"
    val isVoiceCall = msg.msgType == "voice_call" || msg.msgType == "call_invite"
    val isHug = msg.msgType == "hug"
    val reactionChoices = remember { listOf("❤️", "🥰", "😂", "🫂", "🔥", "✨") }
    val activeReaction = msg.reactionEmoji?.takeIf { it.isNotBlank() }
        ?: if (msg.heartReaction) "❤️" else null

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        AnimatedVisibility(visible = showReactionPicker) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                tonalElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    reactionChoices.forEach { emoji ->
                        Surface(
                            onClick = { onSelectReaction(emoji) },
                            shape = CircleShape,
                            color = if (activeReaction == emoji) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            }
                        ) {
                            Text(
                                text = emoji,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        ) {
            if (showAvatar) {
                CoupleAvatarCircle(
                    displayName = msg.senderName.ifBlank { partnerName },
                    avatarBitmap = partnerAvatarBitmap,
                    photoUrl = partnerPhotoUrl,
                    size = 28.dp,
                    modifier = Modifier.padding(end = 6.dp, bottom = 2.dp)
                )
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isMine) 20.dp else 4.dp,
                    bottomEnd = if (isMine) 4.dp else 20.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isHug -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                        isSpecialLetter || isQuizDuel || isVideoCall || isVoiceCall -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
                        isMine -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                modifier = Modifier
                    .widthIn(max = if (isWideLayout) 460.dp else 305.dp)
                    .combinedClickable(
                        onClick = { onToggleReactionPicker() },
                        onLongClick = { onToggleReactionPicker() }
                    )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = msg.senderName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (msg.msgType == "sticker" && !msg.stickerEmoji.isNullOrBlank()) {
                        Text(msg.stickerEmoji, fontSize = 44.sp)
                    } else if (isHug) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("🫂", fontSize = 30.sp)
                                Column {
                                    Text(
                                        text = "Abrazo Virtual",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = msg.messageText.ifBlank { "Te envío un abrazo enorme 💞" },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            if (!isMine) {
                                OutlinedButton(
                                    onClick = onReturnHug,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("Devolver abrazo 🫂", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    } else if (isNoteIt) {
                        val noteItBitmap = remember(msg.imageBase64) {
                            ImageAndDrawingCodec.decodeBase64ToBitmap(msg.imageBase64)
                        }
                        Text(
                            text = "🎨 NoteIt para ti",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (noteItBitmap != null) {
                            Image(
                                bitmap = noteItBitmap.asImageBitmap(),
                                contentDescription = msg.messageText,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                        if (msg.messageText.isNotBlank()) {
                            Text(
                                text = msg.messageText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = onPinWidget,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Widgets, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Al Widget", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = onSaveNoteItToGallery,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Guardar", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    } else if (isVideoCall) {
                        val url = msg.mediaUrl.orEmpty()
                        Text(
                            text = "📹 Videollamada en la App",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = msg.messageText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { onJoinVideoCall(url) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Contestar Videollamada 📹")
                        }
                    } else if (isVoiceCall) {
                        val url = msg.mediaUrl.orEmpty()
                        Text(
                            text = "📞 Llamada de Voz en la App",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = msg.messageText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { onJoinVoiceCall(url) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Contestar Llamada 📞")
                        }
                    } else if (isVoice) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledIconButton(
                                onClick = onPlayVoice,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlayingVoice) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlayingVoice) "Detener nota de voz" else "Reproducir nota de voz"
                                )
                            }
                            Column {
                                Text(
                                    text = if (isPlayingVoice) "Reproduciendo audio..." else "Nota de voz 🎙️",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Duración: ${msg.audioDurationSec ?: 1}s",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    } else {
                        val displayBody = msg.messageText
                            .removePrefix("[CARTA_ROMANTICA]:")
                            .removePrefix("[DUELO_PREGUNTAS]:")
                            .trim()
                        when {
                            isSpecialLetter -> {
                                Text(
                                    text = "💌 Carta Especial",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            isQuizDuel -> {
                                Text(
                                    text = "✨ Duelo de Pareja",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            msg.msgType == "karaoke" -> {
                                Text(
                                    text = "🎤 Karaoke de Pareja",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            msg.msgType == "plan" -> {
                                Text(
                                    text = "🗓️ Plan de Cita",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = displayBody,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (activeReaction != null) {
                                Surface(
                                    onClick = onToggleReactionPicker,
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                ) {
                                    Text(
                                        text = activeReaction,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isSpecialLetter || isQuizDuel) {
                                IconButton(
                                    onClick = onSaveToJar,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Default.BookmarkAdd,
                                        contentDescription = "Guardar en el Frasco",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                            IconButton(
                                onClick = onToggleHeart,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = if (activeReaction != null) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Reaccionar con corazón",
                                    tint = if (activeReaction != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
