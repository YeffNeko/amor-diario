package com.example.amordiario.ui.screens

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.PendingChatMessage
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.ui.LoveViewModel
import com.example.amordiario.util.AnimalSoundPlayer

/**
 * Release 9.2 Chat screen entry point wiring `CoupleChatScreen` directly to
 * `LoveViewModel`, the real offline outbox queue, and lifecycle-aware mute sync
 * (`onStart` / `onStop` / `onDestroy` / `onDispose`).
 */
@Composable
fun AmorChatScreen92(
    currentUserId: String,
    profile: UserProfileDoc?,
    messages: List<CoupleChatMessageDoc>,
    partnerStatus: CoupleMemberStatusDoc?,
    selfStatus: CoupleMemberStatusDoc?,
    cachedPartnerAvatarBase64: String?,
    cachedPartnerPhotoUrl: String?,
    cachedSelfAvatarBase64: String?,
    cachedSelfPhotoUrl: String?,
    chatBackgroundPath: String?,
    chatBackgroundPreset: String,
    chatBackgroundAuthorName: String?,
    chatEdits: Map<String, CoupleMemoryDoc>,
    memories: List<CoupleMemoryDoc> = emptyList(),
    readReceiptsEnabled: Boolean,
    pendingMessages: List<PendingChatMessage>,
    viewModel: LoveViewModel,
    soundEnabled: Boolean,
    soundVolume: Float,
    bondMode: BondMode,
    isWideLayout: Boolean,
    isLandscape: Boolean,
    topInsetPadding: Dp = 0.dp,
    bottomInsetPadding: Dp = 0.dp,
    onPinNoteItWidget: (String) -> Unit,
    onOpenCupidoAi: () -> Unit,
    onOpenLiveTranslate: () -> Unit = {},
    onOpenNoteItStudio: () -> Unit,
    onOpenVideoCall: () -> Unit,
    onStartCall: (audioOnly: Boolean) -> Unit,
    easterEggEnabled: Boolean = false,
    easterEggKeyword: String = com.example.amordiario.ui.components.EASTER_EGG_DEFAULT_KEYWORD,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val animalSoundPlayer = remember(context) { AnimalSoundPlayer.getInstance(context) }

    LaunchedEffect(soundEnabled, soundVolume) {
        animalSoundPlayer.setAudioPrefs(enabled = soundEnabled, volumeLevel = soundVolume)
    }

    DisposableEffect(lifecycleOwner, animalSoundPlayer, soundEnabled, soundVolume) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    animalSoundPlayer.setAudioPrefs(enabled = soundEnabled, volumeLevel = soundVolume)
                }
                Lifecycle.Event.ON_STOP,
                Lifecycle.Event.ON_DESTROY -> {
                    animalSoundPlayer.stop()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            animalSoundPlayer.stop()
        }
    }

    CoupleChatScreen(
        currentUserId = currentUserId,
        profile = profile,
        messages = messages,
        partnerStatus = partnerStatus,
        selfStatus = selfStatus,
        cachedPartnerAvatarBase64 = cachedPartnerAvatarBase64,
        cachedPartnerPhotoUrl = cachedPartnerPhotoUrl,
        cachedSelfAvatarBase64 = cachedSelfAvatarBase64,
        cachedSelfPhotoUrl = cachedSelfPhotoUrl,
        chatBackgroundPath = chatBackgroundPath,
        chatBackgroundPreset = chatBackgroundPreset,
        chatBackgroundAuthorName = chatBackgroundAuthorName,
        onSelectChatBackgroundPreset = { preset -> viewModel.setChatBackgroundPreset(preset) },
        onPickChatBackground = { uri: Uri -> viewModel.setChatBackgroundFromUri(uri) },
        onClearChatBackground = { viewModel.clearChatBackground() },
        chatEdits = chatEdits,
        memories = memories,
        readReceiptsEnabled = readReceiptsEnabled,
        onVotePoll = { pollId, optionIndex -> viewModel.voteChatPoll(pollId, optionIndex) },
        pendingMessages = pendingMessages,
        onRetryPendingMessage = { id -> viewModel.retryPendingChatMessage(id) },
        onDiscardPendingMessage = { id -> viewModel.discardPendingChatMessage(id) },
        onFlushPendingMessages = { viewModel.flushPendingChatMessages() },
        onSendMessage = { text, sticker, type, audioB64, audioSec, imageB64, mediaUrl, replyToId, replyToSender, replyToPreview ->
            viewModel.sendChatMessage(
                text = text,
                stickerEmoji = sticker,
                msgType = type,
                audioBase64 = audioB64,
                audioDurationSec = audioSec,
                imageBase64 = imageB64,
                mediaUrl = mediaUrl,
                replyToId = replyToId,
                replyToSenderName = replyToSender,
                replyToPreview = replyToPreview
            )
        },
        onTypingChanged = { isTyping -> viewModel.setTypingActive(isTyping) },
        onMarkChatRead = { latestTs -> viewModel.markChatAsRead(latestTs) },
        onToggleHeart = { msg -> viewModel.toggleMessageHeart(msg) },
        onReactMessage = { msg, emoji -> viewModel.reactToChatMessage(msg, emoji) },
        onEditMessage = { msg, nextText -> viewModel.editChatMessage(msg, nextText) },
        onDeleteMessage = { msg -> viewModel.deleteChatMessage(msg) },
        onSaveLetterToJar = { title, body ->
            viewModel.saveMemory("note", title, body, emoji = "💌")
        },
        onSaveNoteItToGallery = { title, imageB64 ->
            viewModel.saveMemory(
                memoryType = "noteit",
                title = title,
                body = "NoteIt guardado desde el chat",
                emoji = "🎨",
                imageBase64 = imageB64
            )
        },
        onPinNoteItWidget = onPinNoteItWidget,
        onOpenCupidoAi = onOpenCupidoAi,
        onOpenLiveTranslate = onOpenLiveTranslate,
        onOpenNoteItStudio = onOpenNoteItStudio,
        onOpenVideoCall = onOpenVideoCall,
        onStartCall = onStartCall,
        bondMode = bondMode,
        isWideLayout = isWideLayout,
        isLandscape = isLandscape,
        topInsetPadding = topInsetPadding,
        bottomInsetPadding = bottomInsetPadding,
        easterEggEnabled = easterEggEnabled,
        easterEggKeyword = easterEggKeyword,
        modifier = modifier
    )
}
