package com.example.amordiario.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.mutableStateListOf
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HideImage
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.amordiario.R
import com.example.amordiario.ai.CupidoAiService
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.PendingChatMessage
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.isDarkSurface
import com.example.amordiario.ui.components.isLiquidGlassTheme
import com.example.amordiario.ui.components.isPipBoyTerminalTheme
import com.example.amordiario.ui.components.isPokedexTheme
import com.example.amordiario.ui.components.liquidGlassChrome
import com.example.amordiario.ui.components.liquidGlassSpecularBorder
import com.example.amordiario.ui.components.rememberPlaySound
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AmorHaptics
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.ImageAndDrawingCodec
import com.example.amordiario.util.NetworkStatusMonitor
import com.example.amordiario.util.VoiceNotePlayer
import com.example.amordiario.util.VoiceNoteRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.firebase.Timestamp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CoupleChatScreen(
    currentUserId: String,
    profile: UserProfileDoc?,
    messages: List<CoupleChatMessageDoc>,
    partnerStatus: CoupleMemberStatusDoc? = null,
    selfStatus: CoupleMemberStatusDoc? = null,
    cachedPartnerAvatarBase64: String? = null,
    cachedPartnerPhotoUrl: String? = null,
    cachedSelfAvatarBase64: String? = null,
    cachedSelfPhotoUrl: String? = null,
    chatBackgroundPath: String? = null,
    chatBackgroundPreset: String = "default",
    chatBackgroundAuthorName: String? = null,
    onSelectChatBackgroundPreset: (String) -> Unit = {},
    onPickChatBackground: (Uri) -> Unit = {},
    onClearChatBackground: () -> Unit = {},
    chatEdits: Map<String, CoupleMemoryDoc> = emptyMap(),
    readReceiptsEnabled: Boolean = true,
    pendingMessages: List<PendingChatMessage> = emptyList(),
    onRetryPendingMessage: (String) -> Unit = {},
    onDiscardPendingMessage: (String) -> Unit = {},
    onFlushPendingMessages: () -> Unit = {},
    onSendMessage: (
        text: String,
        stickerEmoji: String?,
        msgType: String,
        audioBase64: String?,
        audioDurationSec: Long?,
        imageBase64: String?,
        mediaUrl: String?,
        replyToId: String?,
        replyToSenderName: String?,
        replyToPreview: String?
    ) -> Unit,
    onTypingChanged: (Boolean) -> Unit = {},
    onMarkChatRead: (Long) -> Unit = {},
    onToggleHeart: (CoupleChatMessageDoc) -> Unit,
    onReactMessage: (CoupleChatMessageDoc, String) -> Unit = { _, _ -> },
    onEditMessage: (CoupleChatMessageDoc, String) -> Unit = { _, _ -> },
    onDeleteMessage: (CoupleChatMessageDoc) -> Unit = {},
    onSaveLetterToJar: (title: String, body: String) -> Unit,
    onSaveNoteItToGallery: (title: String, imageBase64: String) -> Unit,
    onPinNoteItWidget: (String) -> Unit,
    onOpenCupidoAi: () -> Unit,
    onOpenNoteItStudio: () -> Unit,
    onOpenVideoCall: () -> Unit,
    onStartCall: (audioOnly: Boolean) -> Unit,
    bondMode: BondMode = BondMode.COUPLE,
    isWideLayout: Boolean = false,
    isLandscape: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val playSound = rememberPlaySound()
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var messageInput by remember { mutableStateOf("") }
    var showLetterPicker by remember { mutableStateOf(false) }
    var showHeaderMenu by remember { mutableStateOf(false) }
    var showBgPicker by remember { mutableStateOf(false) }
    var replyingToMessage by remember { mutableStateOf<CoupleChatMessageDoc?>(null) }
    var isSendCooldown by remember { mutableStateOf(false) }
    val isOnline by remember(context) {
        NetworkStatusMonitor.observeIsOnline(context)
    }.collectAsStateWithLifecycle(initialValue = NetworkStatusMonitor.isCurrentlyOnline(context))

    val voiceRecorder = remember { VoiceNoteRecorder(context) }
    val voicePlayer = remember { VoiceNotePlayer(context) }
    var isRecording by remember { mutableStateOf(false) }
    var playingMessageId by remember { mutableStateOf<String?>(null) }
    var voiceError by remember { mutableStateOf<String?>(null) }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onTypingChanged(false)
            voiceRecorder.stopSilently()
            voicePlayer.stop()
        }
    }

    var initialScrollDone by remember { mutableStateOf(false) }
    var previousMessageCount by remember { mutableIntStateOf(messages.size) }
    var unreadWhileScrolledUp by remember { mutableIntStateOf(0) }
    var lastActionSentBySelf by remember { mutableStateOf(false) }
    val knownMsgIds = remember { mutableStateListOf<String>() }
    val enteringMsgIds = remember { mutableStateListOf<String>() }
    val recentLocalSentKeys = remember { mutableStateListOf<Pair<String, Long>>() }
    var historySeeded by remember { mutableStateOf(false) }
    val animationsEnabled = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }.getOrDefault(true)
    }

    val optimisticMessages = remember { mutableStateListOf<CoupleChatMessageDoc>() }
    val sendBtnPulse = remember { Animatable(1f) }
    val pendingById = remember(pendingMessages) { pendingMessages.associateBy { it.id } }
    val failedPendingCount = remember(pendingMessages) { pendingMessages.count { it.isFailed } }
    val displayedMessages = remember(messages, pendingMessages, optimisticMessages.toList(), nowMs, currentUserId) {
        val serverIds = messages.mapTo(mutableSetOf()) { it.id }
        val activePendingDocs = pendingMessages
            .filter { it.id !in serverIds }
            .map { it.toChatDoc() }
        val combinedBase = messages + activePendingDocs
        val activeOptimistic = optimisticMessages.filter { opt ->
            val optMs = opt.createdAt?.toDate()?.time ?: nowMs
            val expired = (nowMs - optMs) > 6_000L
            val matchedOnBase = combinedBase.any { srv ->
                val srvMs = srv.createdAt?.toDate()?.time ?: nowMs
                srv.senderUid == currentUserId &&
                    srv.msgType == opt.msgType &&
                    srv.messageText == opt.messageText &&
                    srvMs >= optMs - 4000L
            }
            !expired && !matchedOnBase
        }
        combinedBase + activeOptimistic
    }

    LaunchedEffect(messages, pendingMessages, nowMs) {
        val serverIds = messages.mapTo(mutableSetOf()) { it.id }
        val combinedBase = messages + pendingMessages.filter { it.id !in serverIds }.map { it.toChatDoc() }
        optimisticMessages.removeAll { opt ->
            val optMs = opt.createdAt?.toDate()?.time ?: nowMs
            val expired = (nowMs - optMs) > 6_000L
            val matchedOnBase = combinedBase.any { srv ->
                val srvMs = srv.createdAt?.toDate()?.time ?: nowMs
                srv.senderUid == currentUserId &&
                    srv.msgType == opt.msgType &&
                    srv.messageText == opt.messageText &&
                    srvMs >= optMs - 4000L
            }
            expired || matchedOnBase
        }
    }

    LaunchedEffect(displayedMessages) {
        val currentPairs = displayedMessages.mapIndexed { idx, msg ->
            val key = msg.id.ifBlank { "${idx}_${msg.senderUid}_${msg.createdAt}" }
            key to msg
        }
        if (!historySeeded) {
            if (currentPairs.isNotEmpty()) {
                knownMsgIds.addAll(currentPairs.map { it.first })
                historySeeded = true
            }
            return@LaunchedEffect
        }
        val addedPairs = currentPairs.filter { it.first !in knownMsgIds }
        if (addedPairs.isNotEmpty()) {
            knownMsgIds.addAll(addedPairs.map { it.first })
            if (animationsEnabled) {
                val nowWall = System.currentTimeMillis()
                recentLocalSentKeys.removeAll { nowWall - it.second > 8_000L }
                addedPairs.forEach { (key, msg) ->
                    if (!key.startsWith("local_") && msg.senderUid == currentUserId) {
                        val fp = "${msg.senderUid}|${msg.msgType}|${msg.messageText.ifBlank { msg.stickerEmoji.orEmpty() }.trim().take(40)}"
                        val matchIdx = recentLocalSentKeys.indexOfFirst { it.first == fp }
                        if (matchIdx >= 0) {
                            recentLocalSentKeys.removeAt(matchIdx)
                            return@forEach
                        }
                    }
                    enteringMsgIds.add(key)
                }
            }
        }
    }

    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            if (totalItems == 0) {
                true
            } else {
                val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                lastVisible >= totalItems - 2
            }
        }
    }

    LaunchedEffect(isAtBottom) {
        if (isAtBottom) {
            unreadWhileScrolledUp = 0
        }
    }

    LaunchedEffect(displayedMessages.size) {
        if (displayedMessages.isEmpty()) {
            previousMessageCount = 0
            unreadWhileScrolledUp = 0
            return@LaunchedEffect
        }
        if (!initialScrollDone) {
            listState.scrollToItem(displayedMessages.lastIndex)
            initialScrollDone = true
            previousMessageCount = displayedMessages.size
            return@LaunchedEffect
        }
        val delta = displayedMessages.size - previousMessageCount
        previousMessageCount = displayedMessages.size
        if (delta > 0) {
            val newestMsg = displayedMessages.lastOrNull()
            val shouldAutoScroll = isAtBottom ||
                lastActionSentBySelf ||
                newestMsg?.senderUid == currentUserId
            lastActionSentBySelf = false
            if (shouldAutoScroll) {
                listState.animateScrollToItem(displayedMessages.lastIndex)
                unreadWhileScrolledUp = 0
            } else {
                unreadWhileScrolledUp += delta
            }
        }
    }

    LaunchedEffect(messages, readReceiptsEnabled) {
        if (readReceiptsEnabled && messages.isNotEmpty()) {
            val latestPartnerTs = messages
                .filter { it.senderUid != currentUserId }
                .maxOfOrNull { it.createdAt?.toDate()?.time ?: 0L }
                ?: 0L
            if (latestPartnerTs > 0L) {
                onMarkChatRead(latestPartnerTs)
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceError = null
            isRecording = voiceRecorder.startRecording()
            if (!isRecording) {
                voiceError = context.getString(R.string.chat_voice_start_error)
            }
        } else {
            voiceError = context.getString(R.string.chat_voice_perm_needed)
        }
    }

    val partnerName = profile?.girlfriendNickname?.ifBlank { profile.girlfriendName } ?: stringResource(R.string.common_my_love)
    val myName = profile?.boyfriendName ?: stringResource(R.string.common_you)
    var showBubbleAvatars by remember { mutableStateOf(true) }
    var activeReactionPickerMsgId by remember { mutableStateOf<String?>(null) }
    var editingMessage by remember { mutableStateOf<CoupleChatMessageDoc?>(null) }
    var editingDraft by remember { mutableStateOf("") }
    var deletingMessage by remember { mutableStateOf<CoupleChatMessageDoc?>(null) }
    val resolvedPartnerAvatarBase64 = partnerStatus?.avatarBase64?.takeIf { it.isNotBlank() }
        ?: cachedPartnerAvatarBase64?.takeIf { it.isNotBlank() }
    val resolvedPartnerPhotoUrl = partnerStatus?.photoUrl?.takeIf { it.isNotBlank() }
        ?: cachedPartnerPhotoUrl?.takeIf { it.isNotBlank() }
    val partnerAvatarBitmap = remember(resolvedPartnerAvatarBase64) {
        ImageAndDrawingCodec.decodeBase64ToBitmap(resolvedPartnerAvatarBase64)?.asImageBitmap()
    }
    val resolvedSelfAvatarBase64 = selfStatus?.avatarBase64?.takeIf { it.isNotBlank() }
        ?: cachedSelfAvatarBase64?.takeIf { it.isNotBlank() }
    val resolvedSelfPhotoUrl = selfStatus?.photoUrl?.takeIf { it.isNotBlank() }
        ?: cachedSelfPhotoUrl?.takeIf { it.isNotBlank() }
    val selfAvatarBitmap = remember(resolvedSelfAvatarBase64) {
        ImageAndDrawingCodec.decodeBase64ToBitmap(resolvedSelfAvatarBase64)?.asImageBitmap()
    }
    val chatBgPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickChatBackground(uri)
        }
    }
    val chatBackgroundBitmap by produceState<ImageBitmap?>(initialValue = null, chatBackgroundPath) {
        value = if (chatBackgroundPath.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(chatBackgroundPath)
                    if (!file.exists()) return@runCatching null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.absolutePath, bounds)
                    var sample = 1
                    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                    while (maxDim / sample > 1440) {
                        sample *= 2
                    }
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
                }.getOrNull()
            }
        }
    }
    val isDark = isDarkSurface()
    val isGlass = isLiquidGlassTheme()
    val isPipBoy = isPipBoyTerminalTheme()
    val isPokedex = isPokedexTheme()

    val linkedPartnerUid = profile?.partnerUid?.takeIf { it.isNotBlank() && it != currentUserId }
    val isVerifiedPartner = partnerStatus != null &&
        partnerStatus.userId.isNotBlank() &&
        partnerStatus.userId != currentUserId &&
        (linkedPartnerUid == null || partnerStatus.userId == linkedPartnerUid)
    val isPartnerTyping = isVerifiedPartner && (partnerStatus?.typingUntilMillis ?: 0L) > nowMs
    val isPartnerOnline = isVerifiedPartner &&
        partnerStatus?.onlineNow == true &&
        (nowMs - (partnerStatus.lastActiveAtMillis ?: 0L)) < 150_000L

    val presenceText = when {
        isPartnerTyping -> stringResource(R.string.chat_presence_typing)
        isPartnerOnline -> stringResource(
            R.string.chat_presence_online_fmt,
            "${partnerStatus?.moodEmoji ?: "💞"} ${partnerStatus?.moodLabel ?: ""}".trim()
        )
        (partnerStatus?.lastActiveAtMillis ?: 0L) > 0L ->
            stringResource(R.string.chat_presence_last_seen_fmt, formatLastSeen(context, activeLocale, partnerStatus!!.lastActiveAtMillis!!))
        partnerStatus != null -> "${partnerStatus.moodEmoji} ${partnerStatus.moodLabel}"
        bondMode == BondMode.FRIENDS -> stringResource(R.string.chat_room_friends)
        else -> stringResource(R.string.chat_room_couple)
    }

    val presenceColor = when {
        isPartnerTyping || isPartnerOnline -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    fun sendWithReply(
        text: String,
        stickerEmoji: String?,
        msgType: String,
        audioBase64: String? = null,
        audioDurationSec: Long? = null,
        imageBase64: String? = null,
        mediaUrl: String? = null
    ) {
        if (isSendCooldown) return
        isSendCooldown = true
        lastActionSentBySelf = true
        when (msgType) {
            "hug" -> AmorHaptics.performHeartbeatPulse(context)
            "voice" -> AmorHaptics.performWhisperFeedback(context)
            else -> AmorHaptics.performSoftTap(context)
        }
        val reply = replyingToMessage
        val replyPreview = reply?.let { buildReplyPreview(context, it) }
        val optimisticId = "local_${UUID.randomUUID()}"
        val optimisticMsg = CoupleChatMessageDoc(
            id = optimisticId,
            coupleId = profile?.coupleId.orEmpty(),
            senderUid = currentUserId,
            senderName = myName,
            messageText = text.ifBlank { stickerEmoji.orEmpty() },
            stickerEmoji = stickerEmoji,
            msgType = msgType,
            audioBase64 = audioBase64,
            audioDurationSec = audioDurationSec,
            imageBase64 = imageBase64,
            mediaUrl = mediaUrl,
            replyToId = reply?.id?.takeIf { it.isNotBlank() },
            replyToSenderName = reply?.senderName?.takeIf { it.isNotBlank() },
            replyToPreview = replyPreview,
            createdAt = Timestamp.now()
        )
        optimisticMessages.add(optimisticMsg)
        val localFp = "${currentUserId}|${msgType}|${text.ifBlank { stickerEmoji.orEmpty() }.trim().take(40)}"
        recentLocalSentKeys.add(localFp to System.currentTimeMillis())
        if (animationsEnabled) {
            enteringMsgIds.add(optimisticId)
            coroutineScope.launch {
                sendBtnPulse.snapTo(0.84f)
                sendBtnPulse.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
        onSendMessage(
            text,
            stickerEmoji,
            msgType,
            audioBase64,
            audioDurationSec,
            imageBase64,
            mediaUrl,
            reply?.id?.takeIf { it.isNotBlank() },
            reply?.senderName?.takeIf { it.isNotBlank() },
            replyPreview
        )
        replyingToMessage = null
        coroutineScope.launch {
            delay(260L)
            isSendCooldown = false
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideLayout) 960.dp else 640.dp)
        ) {
            // Compact Top Chat Header with real-time presence, call icon & overflow menu
            Surface(
                tonalElevation = if (isGlass) 0.dp else 2.dp,
                color = when {
                    isGlass -> Color.White.copy(alpha = 0.54f)
                    isPokedex -> Color(0xFF101723).copy(alpha = 0.96f)
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                },
                border = when {
                    isGlass -> liquidGlassSpecularBorder(0.85f)
                    isPokedex -> amorCardBorder()
                    else -> androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                    )
                },
                shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
                            vertical = if (isLandscape) 6.dp else 10.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box {
                            CoupleAvatarCircle(
                                displayName = partnerName,
                                avatarBitmap = partnerAvatarBitmap,
                                photoUrl = resolvedPartnerPhotoUrl,
                                size = if (isLandscape) 36.dp else 44.dp
                            )
                            if (isPartnerOnline || isPartnerTyping) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E))
                                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = partnerName,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = presenceText,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = if (isPartnerTyping) FontWeight.Bold else FontWeight.Medium,
                                color = presenceColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                playSound(AppSoundEffect.CARD_OPEN)
                                showHeaderMenu = false
                                showBgPicker = !showBgPicker
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_bg_toggle_button")
                        ) {
                            Icon(
                                Icons.Default.Wallpaper,
                                contentDescription = "Fondo del chat",
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        FilledTonalIconButton(
                            onClick = {
                                playSound(AppSoundEffect.CARD_OPEN)
                                onOpenVideoCall()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_call_button")
                        ) {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = stringResource(R.string.chat_call_desc),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box {
                            FilledTonalIconButton(
                                onClick = {
                                    playSound(AppSoundEffect.CARD_OPEN)
                                    showHeaderMenu = true
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("chat_more_menu_button")
                            ) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = stringResource(R.string.chat_more_options_desc),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showHeaderMenu,
                                onDismissRequest = { showHeaderMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.chat_menu_video_call)) },
                                    leadingIcon = { Icon(Icons.Default.Videocam, contentDescription = null) },
                                    onClick = {
                                        playSound(AppSoundEffect.CARD_OPEN)
                                        showHeaderMenu = false
                                        onOpenVideoCall()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.chat_menu_send_letter)) },
                                    leadingIcon = { Icon(Icons.Default.MailOutline, contentDescription = null) },
                                    onClick = {
                                        playSound(AppSoundEffect.CARD_OPEN)
                                        showHeaderMenu = false
                                        showLetterPicker = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.chat_menu_ask_varka)) },
                                    leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                                    onClick = {
                                        playSound(AppSoundEffect.AI_START)
                                        showHeaderMenu = false
                                        onOpenCupidoAi()
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(stringResource(if (showBubbleAvatars) R.string.chat_menu_hide_avatars else R.string.chat_menu_show_avatars))
                                    },
                                    leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                                    onClick = {
                                        playSound(AppSoundEffect.SWITCH_TOGGLE)
                                        showBubbleAvatars = !showBubbleAvatars
                                        showHeaderMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Fondo del chat") },
                                    leadingIcon = { Icon(Icons.Default.Wallpaper, contentDescription = null) },
                                    onClick = {
                                        playSound(AppSoundEffect.CARD_OPEN)
                                        showHeaderMenu = false
                                        showBgPicker = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Subir foto de fondo") },
                                    leadingIcon = { Icon(Icons.Default.Wallpaper, contentDescription = null) },
                                    onClick = {
                                        playSound(AppSoundEffect.CARD_OPEN)
                                        showHeaderMenu = false
                                        chatBgPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                )
                                if (chatBackgroundPreset != "default" || !chatBackgroundPath.isNullOrBlank()) {
                                    DropdownMenuItem(
                                        text = { Text("Quitar fondo") },
                                        leadingIcon = { Icon(Icons.Default.HideImage, contentDescription = null) },
                                        onClick = {
                                            playSound(AppSoundEffect.TAP)
                                            showHeaderMenu = false
                                            onClearChatBackground()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val effectiveBgPreset = when (chatBackgroundPreset.trim().lowercase()) {
                "night", "sunset", "mesh" -> chatBackgroundPreset.trim().lowercase()
                "custom" -> if (chatBackgroundBitmap != null) "custom" else "default"
                else -> if (chatBackgroundBitmap != null) "custom" else "default"
            }

            AnimatedVisibility(visible = showBgPicker) {
                val chipShape = if (isPipBoy) {
                    RoundedCornerShape(4.dp)
                } else {
                    RoundedCornerShape(topStart = 16.dp, topEnd = 5.dp, bottomEnd = 16.dp, bottomStart = 5.dp)
                }
                val presets = listOf(
                    "default" to "✨ Tema",
                    "night" to "🌙 Noche",
                    "sunset" to "🌅 Atardecer",
                    "mesh" to "◈ Malla"
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    border = amorCardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_bg_picker_panel")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "FONDO DEL CHAT",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = {
                                    playSound(AppSoundEffect.TAP)
                                    showBgPicker = false
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar selector de fondo", modifier = Modifier.size(18.dp))
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            presets.forEach { (presetKey, label) ->
                                val selected = effectiveBgPreset == presetKey
                                Surface(
                                    shape = chipShape,
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            playSound(AppSoundEffect.CHIP_SELECT)
                                            onSelectChatBackgroundPreset(presetKey)
                                        }
                                        .testTag("chat_bg_preset_$presetKey")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = chipShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (effectiveBgPreset == "custom") 1.5.dp else 1.dp,
                                    color = if (effectiveBgPreset == "custom") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        playSound(AppSoundEffect.CARD_OPEN)
                                        chatBgPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .testTag("chat_bg_upload_button")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "📷 Subir foto",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                            if (effectiveBgPreset != "default") {
                                Surface(
                                    shape = chipShape,
                                    color = Color.Transparent,
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            playSound(AppSoundEffect.TAP)
                                            onClearChatBackground()
                                        }
                                        .testTag("chat_bg_reset_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = "Quitar",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        if (!chatBackgroundAuthorName.isNullOrBlank() && effectiveBgPreset != "default") {
                            Text(
                                text = "Sincronizado por $chatBackgroundAuthorName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = !isOnline) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.chat_offline_banner),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            AnimatedVisibility(visible = failedPendingCount > 0) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_outbox_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.chat_outbox_banner_fmt, failedPendingCount),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.TAP)
                                onFlushPendingMessages()
                            },
                            enabled = isOnline,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chat_flush_outbox_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.chat_outbox_retry_all), maxLines = 1, softWrap = false)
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

            // Messages List with discreet scroll-to-bottom floating action pill
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val bgPrimary = MaterialTheme.colorScheme.primary
                val bgPrimaryContainer = MaterialTheme.colorScheme.primaryContainer
                val bgSecondaryContainer = MaterialTheme.colorScheme.secondaryContainer
                val bgTertiary = MaterialTheme.colorScheme.tertiary
                val bgSurface = MaterialTheme.colorScheme.surface
                val bgOutline = MaterialTheme.colorScheme.outline
                when (effectiveBgPreset) {
                    "custom" -> {
                        chatBackgroundBitmap?.let { bg ->
                            Image(
                                bitmap = bg,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isDark) Color.Black.copy(alpha = 0.56f)
                                        else bgSurface.copy(alpha = 0.44f)
                                    )
                            )
                        }
                    }
                    "night" -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF13182B), Color(0xFF1F1B3A), Color(0xFF111526))
                                    )
                                )
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = bgPrimary.copy(alpha = 0.22f),
                                radius = size.minDimension * 0.45f,
                                center = Offset(size.width * 0.82f, size.height * 0.14f)
                            )
                            val stars = listOf(
                                0.18f to 0.14f, 0.72f to 0.22f, 0.34f to 0.42f,
                                0.64f to 0.68f, 0.22f to 0.78f, 0.85f to 0.54f,
                                0.48f to 0.18f, 0.12f to 0.56f
                            )
                            stars.forEach { (fx, fy) ->
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.18f),
                                    radius = 3.2f,
                                    center = Offset(size.width * fx, size.height * fy)
                                )
                            }
                        }
                    }
                    "sunset" -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            bgPrimaryContainer.copy(alpha = if (isDark) 0.78f else 0.90f),
                                            bgSecondaryContainer.copy(alpha = if (isDark) 0.70f else 0.84f),
                                            bgSurface
                                        )
                                    )
                                )
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = bgTertiary.copy(alpha = 0.34f),
                                radius = size.minDimension * 0.52f,
                                center = Offset(size.width * 0.86f, size.height * 0.16f)
                            )
                            drawCircle(
                                color = bgPrimary.copy(alpha = 0.24f),
                                radius = size.minDimension * 0.56f,
                                center = Offset(size.width * 0.12f, size.height * 0.84f)
                            )
                        }
                    }
                    "mesh" -> {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(bgSurface)
                        ) {
                            val step = 48f
                            val dotStep = 24f
                            var x = 0f
                            while (x <= size.width) {
                                drawLine(
                                    color = bgOutline.copy(alpha = 0.10f),
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1f
                                )
                                x += step
                            }
                            var y = 0f
                            while (y <= size.height) {
                                drawLine(
                                    color = bgOutline.copy(alpha = 0.10f),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1f
                                )
                                y += step
                            }
                            var dx = dotStep / 2f
                            while (dx < size.width) {
                                var dy = dotStep / 2f
                                while (dy < size.height) {
                                    drawCircle(
                                        color = bgPrimary.copy(alpha = 0.16f),
                                        radius = 1.8f,
                                        center = Offset(dx, dy)
                                    )
                                    dy += dotStep
                                }
                                dx += dotStep
                            }
                        }
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = if (isLandscape) 8.dp else 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                if (messages.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = amorCardColors(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)),
                            border = amorCardBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(if (isLandscape) 12.dp else 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("💌", fontSize = if (isLandscape) 26.sp else 36.sp)
                                Text(
                                    text = stringResource(R.string.chat_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = AmorDisplayLetterFont,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.chat_empty_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                itemsIndexed(displayedMessages, key = { idx, it -> it.id.ifBlank { "${idx}_${it.senderUid}_${it.createdAt}" } }) { index, msg ->
                    val currentDate = msg.createdAt?.toDate()
                    val prevDate = displayedMessages.getOrNull(index - 1)?.createdAt?.toDate()
                    val showDateHeader = index == 0 || !isSameCalendarDay(currentDate, prevDate)
                    if (showDateHeader) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = if (isPipBoy) RoundedCornerShape(4.dp) else RoundedCornerShape(999.dp),
                                color = if (isGlass) {
                                    Color.White.copy(alpha = 0.56f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                                },
                                border = amorCardBorder()
                            ) {
                                Text(
                                    text = formatChatDateHeader(context, activeLocale, currentDate),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    val isMine = msg.senderUid == currentUserId
                    val msgKey = msg.id.ifBlank { "${index}_${msg.senderUid}_${msg.createdAt}" }
                    val msgMillis = msg.createdAt?.toDate()?.time ?: 0L
                    val canShowReadReceipt = readReceiptsEnabled &&
                        (selfStatus?.readReceiptsEnabled != false) &&
                        (partnerStatus?.readReceiptsEnabled != false)
                    val isSeenByPartner = isMine &&
                        canShowReadReceipt &&
                        msgMillis > 0L &&
                        (partnerStatus?.lastReadChatMillis ?: 0L) >= msgMillis

                    val editDoc = chatEdits[msg.id]?.takeIf {
                        it.memoryType == "tastes" &&
                            it.category == "chat_edit" &&
                            it.authorUid == msg.senderUid &&
                            it.body.isNotBlank()
                    }
                    val effectiveText = editDoc?.body ?: msg.messageText
                    val editedAtMillis = editDoc?.eventTimestamp ?: 0L
                    val canEditMsg = isMine &&
                        msg.msgType !in setOf("voice", "sticker", "video_call", "voice_call", "call_invite") &&
                        msg.imageBase64.isNullOrBlank() &&
                        msg.audioBase64.isNullOrBlank()

                    val shouldAnimateEntrance = animationsEnabled && (msgKey in enteringMsgIds)
                    val pendingMeta = pendingById[msg.id]
                    ChatMessageBubble(
                        msg = msg,
                        displayMessageText = effectiveText,
                        editedAtMillis = editedAtMillis,
                        isMine = isMine,
                        canEdit = canEditMsg && pendingMeta == null,
                        canDelete = isMine && pendingMeta == null,
                        isSeenByPartner = isSeenByPartner,
                        isPendingOutbox = pendingMeta != null && !pendingMeta.isFailed,
                        isFailedOutbox = pendingMeta?.isFailed == true,
                        onRetryOutbox = {
                            playSound(AppSoundEffect.TAP)
                            onRetryPendingMessage(msg.id)
                        },
                        onDiscardOutbox = {
                            playSound(AppSoundEffect.TAP)
                            onDiscardPendingMessage(msg.id)
                        },
                        isPlayingVoice = playingMessageId == msg.id,
                        isWideLayout = isWideLayout,
                        bondMode = bondMode,
                        showAvatar = showBubbleAvatars && !isMine,
                        partnerName = if (isMine) myName else partnerName,
                        partnerAvatarBitmap = if (isMine) selfAvatarBitmap else partnerAvatarBitmap,
                        partnerPhotoUrl = if (isMine) resolvedSelfPhotoUrl else resolvedPartnerPhotoUrl,
                        showReactionPicker = activeReactionPickerMsgId == msgKey,
                        animateEntrance = shouldAnimateEntrance,
                        onEntranceFinished = { enteringMsgIds.remove(msgKey) },
                        onToggleReactionPicker = {
                            playSound(AppSoundEffect.CARD_OPEN)
                            activeReactionPickerMsgId = if (activeReactionPickerMsgId == msgKey) null else msgKey
                        },
                        onSelectReaction = { emoji ->
                            playSound(AppSoundEffect.CHIP_SELECT)
                            activeReactionPickerMsgId = null
                            onReactMessage(msg, emoji)
                        },
                        onReplyClick = {
                            playSound(AppSoundEffect.TAP)
                            activeReactionPickerMsgId = null
                            replyingToMessage = msg
                        },
                        onEditClick = {
                            playSound(AppSoundEffect.TAP)
                            activeReactionPickerMsgId = null
                            editingMessage = msg
                            editingDraft = effectiveText
                        },
                        onDeleteClick = {
                            playSound(AppSoundEffect.TAP)
                            activeReactionPickerMsgId = null
                            deletingMessage = msg
                        },
                        onToggleHeart = {
                            playSound(AppSoundEffect.HEARTBEAT)
                            onToggleHeart(msg)
                        },
                        onReturnHug = {
                            sendWithReply(context.getString(R.string.chat_return_hug_msg), "🫂", "hug")
                        },
                        onPlayVoice = {
                            playSound(AppSoundEffect.TAP)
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
                            playSound(AppSoundEffect.SUCCESS)
                            val rawBody = msg.messageText
                                .removePrefix("[CARTA_ROMANTICA]:")
                                .removePrefix("[DUELO_PREGUNTAS]:")
                                .trim()
                            val cleaned = CupidoAiService.sanitizeVarkaOutput(rawBody, isStreaming = false)
                            val authorLabel = if (isVarkaChatMessage(msg, rawBody)) "Varka IA" else msg.senderName
                            onSaveLetterToJar(context.getString(R.string.chat_letter_from_fmt, authorLabel), cleaned)
                        },
                        onSaveNoteItToGallery = {
                            playSound(AppSoundEffect.SUCCESS)
                            msg.imageBase64?.let { b64 ->
                                onSaveNoteItToGallery(context.getString(R.string.chat_noteit_from_fmt, msg.senderName), b64)
                            }
                        },
                        onPinWidget = {
                            playSound(AppSoundEffect.SUCCESS)
                            msg.imageBase64?.let { b64 -> onPinNoteItWidget(b64) }
                        },
                        onJoinVideoCall = {
                            playSound(AppSoundEffect.CARD_OPEN)
                            onStartCall(false)
                        },
                        onJoinVoiceCall = {
                            playSound(AppSoundEffect.CARD_OPEN)
                            onStartCall(true)
                        }
                    )
                }

                if (isPartnerTyping) {
                    item(key = "partner_typing_indicator") {
                        ChatTypingIndicatorBubble(
                            partnerName = partnerName,
                            animationsEnabled = animationsEnabled
                        )
                    }
                }
            }

                androidx.compose.animation.AnimatedVisibility(
                    visible = !isAtBottom && messages.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 12.dp)
                ) {
                    Surface(
                        onClick = {
                            playSound(AppSoundEffect.NAV_TAB)
                            AmorHaptics.performSoftTap(context)
                            coroutineScope.launch {
                                unreadWhileScrolledUp = 0
                                if (messages.isNotEmpty()) {
                                    listState.animateScrollToItem(messages.lastIndex)
                                }
                            }
                        },
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 4.dp),
                        color = if (isGlass) {
                            Color.White.copy(alpha = 0.86f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.96f)
                        },
                        border = if (isGlass) liquidGlassSpecularBorder(0.95f) else androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
                        ),
                        tonalElevation = if (isGlass) 0.dp else 4.dp,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chat_scroll_to_bottom_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = stringResource(R.string.chat_scroll_bottom_desc),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            if (unreadWhileScrolledUp > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = if (unreadWhileScrolledUp > 99) "99+" else unreadWhileScrolledUp.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = stringResource(R.string.chat_scroll_bottom_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Reply Quote Preview Banner above Composer
            AnimatedVisibility(visible = replyingToMessage != null) {
                replyingToMessage?.let { target ->
                    Surface(
                        color = if (isGlass) {
                            Color.White.copy(alpha = 0.68f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        },
                        border = if (isGlass) liquidGlassSpecularBorder(0.85f) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Reply,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.chat_replying_to_fmt, target.senderName),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                                Text(
                                    text = buildReplyPreview(context, target),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    playSound(AppSoundEffect.TAP)
                                    replyingToMessage = null
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.chat_cancel_reply_desc), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Clean Composer Bar — stepped editorial top silhouette + accent hairline
            val composerShape = if (isPipBoy) {
                RoundedCornerShape(4.dp)
            } else {
                RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
            }
            val composerAccent = Brush.horizontalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f),
                    Color.Transparent
                )
            )
            Surface(
                tonalElevation = if (isGlass) 0.dp else 4.dp,
                shape = composerShape,
                color = if (isGlass) Color.White.copy(alpha = 0.64f) else MaterialTheme.colorScheme.surface,
                border = when {
                    isGlass -> liquidGlassSpecularBorder(0.9f)
                    isPipBoy -> amorCardBorder()
                    else -> androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(composerAccent)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 8.dp,
                                vertical = if (isLandscape) 5.dp else 8.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                playSound(AppSoundEffect.CARD_OPEN)
                                onOpenNoteItStudio()
                            },
                            enabled = !isRecording,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_noteit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Brush,
                                contentDescription = stringResource(R.string.chat_noteit_desc),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { next ->
                                messageInput = next
                                onTypingChanged(next.isNotBlank())
                            },
                            placeholder = {
                                Text(stringResource(if (isRecording) R.string.chat_recording_placeholder else R.string.chat_input_placeholder))
                            },
                            enabled = !isRecording,
                            maxLines = if (isLandscape) 2 else 3,
                            shape = if (isPipBoy) {
                                RoundedCornerShape(4.dp)
                            } else {
                                RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomEnd = 20.dp, bottomStart = 6.dp)
                            },
                            colors = if (isGlass) {
                                OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.55f),
                                    focusedContainerColor = Color.White.copy(alpha = 0.72f),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.85f)
                                )
                            } else {
                                OutlinedTextFieldDefaults.colors()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )

                    val hasDraft = messageInput.isNotBlank()
                    FilledIconButton(
                        onClick = {
                            when {
                                isRecording -> {
                                    val recorded = voiceRecorder.stopAndEncodeBase64()
                                    isRecording = false
                                    if (recorded != null) {
                                        sendWithReply(
                                            text = context.getString(R.string.chat_voice_sent_fmt, recorded.second),
                                            stickerEmoji = null,
                                            msgType = "voice",
                                            audioBase64 = recorded.first,
                                            audioDurationSec = recorded.second
                                        )
                                    } else {
                                        voiceError = context.getString(R.string.chat_voice_too_long_empty)
                                    }
                                }
                                hasDraft -> {
                                    val trimmed = messageInput.trim()
                                    if (trimmed.isNotEmpty() && !isSendCooldown) {
                                        sendWithReply(trimmed, null, "text")
                                        messageInput = ""
                                        onTypingChanged(false)
                                    }
                                }
                                else -> {
                                    val hasMic = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasMic) {
                                        voiceError = null
                                        isRecording = voiceRecorder.startRecording()
                                        if (isRecording) {
                                            playSound(AppSoundEffect.WHISPER)
                                        } else {
                                            playSound(AppSoundEffect.ERROR)
                                            voiceError = context.getString(R.string.chat_mic_open_error)
                                        }
                                    } else {
                                        playSound(AppSoundEffect.TAP)
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                        },
                        enabled = !(hasDraft && isSendCooldown),
                        shape = if (isPipBoy) RoundedCornerShape(4.dp) else RoundedCornerShape(topStart = 16.dp, topEnd = 5.dp, bottomEnd = 16.dp, bottomStart = 5.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = when {
                                isRecording -> MaterialTheme.colorScheme.error
                                hasDraft -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.secondaryContainer
                            },
                            contentColor = when {
                                isRecording -> MaterialTheme.colorScheme.onError
                                hasDraft -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer {
                                scaleX = sendBtnPulse.value
                                scaleY = sendBtnPulse.value
                            }
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = when {
                                isRecording -> Icons.Default.Stop
                                hasDraft -> Icons.AutoMirrored.Filled.Send
                                else -> Icons.Default.Mic
                            },
                            contentDescription = stringResource(
                                when {
                                    isRecording -> R.string.chat_stop_voice_desc
                                    hasDraft -> R.string.chat_send_msg_desc
                                    else -> R.string.chat_record_voice_desc
                                }
                            )
                        )
                    }
                    }
                }
            }
        }
    }

    if (showLetterPicker) {
        AlertDialog(
            onDismissRequest = {
                playSound(AppSoundEffect.TAP)
                showLetterPicker = false
            },
            title = {
                Text(
                    stringResource(R.string.chat_letter_picker_title),
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(CoupleContentRepository.allMessages, key = { it.id }) { msg ->
                        val body = CoupleContentRepository.formatLoveText(msg.text, partnerName, myName)
                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                            border = amorCardBorder(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playSound(AppSoundEffect.MSG_SENT)
                                    sendWithReply(
                                        text = "[CARTA_ROMANTICA]: ${msg.emoji} ${msg.title}\n\n$body",
                                        stickerEmoji = msg.emoji,
                                        msgType = "letter"
                                    )
                                    showLetterPicker = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${msg.emoji} ${msg.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = AmorDisplayLetterFont,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = AmorReadableBodyFont,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    playSound(AppSoundEffect.TAP)
                    showLetterPicker = false
                }) {
                    Text(stringResource(R.string.varka_dialog_close), fontFamily = AmorMetaSnasmFont)
                }
            }
        )
    }

    editingMessage?.let { target ->
        AlertDialog(
            onDismissRequest = { editingMessage = null },
            title = { Text("Editar mensaje", fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editingDraft,
                    onValueChange = { if (it.length <= 4000) editingDraft = it },
                    placeholder = { Text("Escribe el nuevo texto…") },
                    singleLine = false,
                    minLines = 2,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("edit_chat_message_input")
                )
            },
            confirmButton = {
                Button(
                    enabled = editingDraft.trim().isNotBlank(),
                    onClick = {
                        val nextText = editingDraft.trim()
                        editingMessage = null
                        onEditMessage(target, nextText)
                    },
                    modifier = Modifier.testTag("confirm_edit_chat_message_btn")
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingMessage = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    deletingMessage?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingMessage = null },
            title = { Text("Borrar mensaje", fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold) },
            text = { Text("Este mensaje se eliminará para ti y tu pareja. Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        deletingMessage = null
                        onDeleteMessage(target)
                    },
                    modifier = Modifier.testTag("confirm_delete_chat_message_btn")
                ) {
                    Text("Borrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingMessage = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

private fun buildReplyPreview(context: android.content.Context, msg: CoupleChatMessageDoc): String {
    return when {
        msg.msgType == "voice" -> context.getString(R.string.chat_voice_sent_fmt, msg.audioDurationSec ?: 1)
        !msg.imageBase64.isNullOrBlank() -> "🎨 NoteIt: ${msg.messageText.take(50)}"
        msg.msgType == "sticker" && !msg.stickerEmoji.isNullOrBlank() -> "${msg.stickerEmoji} ${context.getString(R.string.chat_sticker_label)}"
        else -> CupidoAiService.sanitizeVarkaOutput(
            msg.messageText
                .removePrefix("[CARTA_ROMANTICA]:")
                .removePrefix("[DUELO_PREGUNTAS]:")
                .trim(),
            isStreaming = false
        )
            .take(80)
            .ifBlank { context.getString(R.string.chat_message_fallback) }
    }
}

private val VARKA_HEADER_REGEX = Regex(
    "^(?:✨\\s*varka\\b|🧠\\s*consejo\\s+varka\\b|🎤\\s*dueto\\s+varka\\b|🗓️\\s*plan\\s+de\\s+cita\\s+varka\\b|\\[varka(?:_ai)?]:?)",
    RegexOption.IGNORE_CASE
)

private val VARKA_UID_TOKENS = setOf("varka", "varka_ai", "varka-ai", "cupido", "cupido_ai", "ai_assistant")

private fun isVarkaChatMessage(msg: CoupleChatMessageDoc, textOverride: String = msg.messageText): Boolean {
    val typeLower = msg.msgType.trim().lowercase(Locale.ROOT)
    if (typeLower == "varka" || typeLower == "varka_ai" || typeLower == "cupido_ai") return true
    if (msg.senderUid.trim().lowercase(Locale.ROOT) in VARKA_UID_TOKENS) return true
    val nameLower = msg.senderName.trim().lowercase(Locale.ROOT)
    if (nameLower == "varka" || nameLower == "varka ia" || nameLower == "varka ai") return true
    val stripped = textOverride
        .removePrefix("[CARTA_ROMANTICA]:")
        .removePrefix("[DUELO_PREGUNTAS]:")
        .trim()
    return VARKA_HEADER_REGEX.containsMatchIn(stripped)
}

private fun formatLastSeen(context: android.content.Context, locale: Locale, lastActiveAtMillis: Long): String {
    val diffMs = (System.currentTimeMillis() - lastActiveAtMillis).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    return when {
        mins < 1L -> context.getString(R.string.chat_just_now)
        mins < 60L -> context.getString(R.string.chat_mins_ago_fmt, mins)
        mins < 24L * 60L -> SimpleDateFormat("HH:mm", locale).format(Date(lastActiveAtMillis))
        else -> SimpleDateFormat("dd MMM", locale).format(Date(lastActiveAtMillis))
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

private fun formatChatDateHeader(context: android.content.Context, locale: Locale, date: Date?): String {
    if (date == null) return context.getString(R.string.common_today)
    val now = Date()
    if (isSameCalendarDay(date, now)) return context.getString(R.string.common_today)
    val yesterday = Calendar.getInstance().apply {
        time = now
        add(Calendar.DAY_OF_YEAR, -1)
    }.time
    if (isSameCalendarDay(date, yesterday)) return context.getString(R.string.common_yesterday)
    return SimpleDateFormat("dd MMM yyyy", locale).format(date)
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
    displayMessageText: String = msg.messageText,
    editedAtMillis: Long = 0L,
    isMine: Boolean,
    canEdit: Boolean = false,
    canDelete: Boolean = false,
    isSeenByPartner: Boolean,
    isPendingOutbox: Boolean = false,
    isFailedOutbox: Boolean = false,
    onRetryOutbox: () -> Unit = {},
    onDiscardOutbox: () -> Unit = {},
    isPlayingVoice: Boolean,
    isWideLayout: Boolean,
    bondMode: BondMode = BondMode.COUPLE,
    showAvatar: Boolean,
    partnerName: String,
    partnerAvatarBitmap: ImageBitmap?,
    partnerPhotoUrl: String?,
    showReactionPicker: Boolean,
    animateEntrance: Boolean = false,
    onEntranceFinished: () -> Unit = {},
    onToggleReactionPicker: () -> Unit,
    onSelectReaction: (String) -> Unit,
    onReplyClick: () -> Unit,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onToggleHeart: () -> Unit,
    onReturnHug: () -> Unit,
    onPlayVoice: () -> Unit,
    onSaveToJar: () -> Unit,
    onSaveNoteItToGallery: () -> Unit,
    onPinWidget: () -> Unit,
    onJoinVideoCall: () -> Unit,
    onJoinVoiceCall: () -> Unit
) {
    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val timeFormatter = remember(activeLocale) { SimpleDateFormat("HH:mm", activeLocale) }
    val timeText = msg.createdAt?.toDate()?.let { timeFormatter.format(it) } ?: stringResource(R.string.chat_now)
    val editedTimeText = remember(editedAtMillis, activeLocale) {
        if (editedAtMillis > 0L) timeFormatter.format(Date(editedAtMillis)) else null
    }
    val isVarka = remember(msg.id, msg.msgType, msg.senderUid, msg.senderName, displayMessageText) {
        isVarkaChatMessage(msg, displayMessageText)
    }
    val isSpecialLetter = msg.msgType == "letter" || displayMessageText.startsWith("[CARTA_ROMANTICA]:")
    val isQuizDuel = msg.msgType == "quiz" || displayMessageText.startsWith("[DUELO_PREGUNTAS]:")
    val isVoice = msg.msgType == "voice" && !msg.audioBase64.isNullOrBlank()
    val isNoteIt = !msg.imageBase64.isNullOrBlank()
    val isVideoCall = msg.msgType == "video_call"
    val isVoiceCall = msg.msgType == "voice_call" || msg.msgType == "call_invite"
    val isHug = msg.msgType == "hug"
    val reactionChoices = remember { listOf("❤️", "🥰", "😂", "🫂", "🔥", "✨") }
    val activeReaction = msg.reactionEmoji?.takeIf { it.isNotBlank() }
        ?: if (msg.heartReaction) "❤️" else null
    val isGlass = isLiquidGlassTheme()
    val isPipBoy = isPipBoyTerminalTheme()
    val isStickerOnly = msg.msgType == "sticker" && !msg.stickerEmoji.isNullOrBlank()
    val density = LocalDensity.current
    val slideXPx = remember(density) { with(density) { 14.dp.toPx() } }
    val slideYPx = remember(density) { with(density) { 20.dp.toPx() } }
    val alphaProgress = remember(msg.id) { Animatable(if (animateEntrance) 0f else 1f) }
    val enterProgress = remember(msg.id) { Animatable(if (animateEntrance) 0f else 1f) }
    val stickerScale = remember(msg.id) { Animatable(if (animateEntrance && isStickerOnly) 0.42f else if (animateEntrance && isHug) 0.8f else 1f) }
    val stickerRotation = remember(msg.id) { Animatable(if (animateEntrance && isStickerOnly) (if (isMine) 8f else -8f) else 0f) }

    LaunchedEffect(animateEntrance, msg.id) {
        if (animateEntrance) {
            launch {
                alphaProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                )
            }
            launch {
                enterProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = 360f
                    )
                )
            }
            if (isStickerOnly || isHug) {
                launch {
                    stickerScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                if (isStickerOnly) {
                    stickerRotation.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            }
            delay(480L)
            onEntranceFinished()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = enterProgress.value
                val a = alphaProgress.value.coerceIn(0f, 1f)
                alpha = a
                transformOrigin = when {
                    isVarka -> TransformOrigin(0.5f, 1f)
                    isMine -> TransformOrigin(1f, 1f)
                    else -> TransformOrigin(0f, 1f)
                }
                val slideSign = if (isVarka) 0f else if (isMine) 1f else -1f
                translationX = (1f - p) * slideXPx * slideSign
                translationY = (1f - p) * slideYPx
                val s = (0.94f + 0.06f * p).coerceIn(0.92f, 1.03f)
                scaleX = s
                scaleY = s
            },
        horizontalAlignment = when {
            isVarka -> Alignment.CenterHorizontally
            isMine -> Alignment.End
            else -> Alignment.Start
        }
    ) {
        AnimatedVisibility(visible = showReactionPicker) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                tonalElevation = if (isGlass) 0.dp else 4.dp,
                color = if (isGlass) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.surface,
                border = if (isGlass) liquidGlassSpecularBorder(0.95f) else null,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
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
                    Surface(
                        onClick = onReplyClick,
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Reply,
                                contentDescription = stringResource(R.string.chat_reply_action),
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(R.string.chat_reply_short),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = when {
                isVarka -> Arrangement.Center
                isMine -> Arrangement.End
                else -> Arrangement.Start
            },
            verticalAlignment = if (isVarka) Alignment.Top else Alignment.Bottom
        ) {
            if (isVarka) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier
                        .padding(end = 6.dp, top = 2.dp)
                        .size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✨", fontSize = 14.sp)
                    }
                }
            } else if (showAvatar) {
                CoupleAvatarCircle(
                    displayName = msg.senderName.ifBlank { partnerName },
                    avatarBitmap = partnerAvatarBitmap,
                    photoUrl = partnerPhotoUrl,
                    size = 28.dp,
                    modifier = Modifier.padding(end = 6.dp, bottom = 2.dp)
                )
            }

            val bubbleShape = if (isPipBoy) {
                RoundedCornerShape(4.dp)
            } else if (isVarka) {
                RoundedCornerShape(22.dp)
            } else {
                RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isMine) 18.dp else 6.dp,
                    bottomEnd = if (isMine) 6.dp else 18.dp
                )
            }
            val bubbleContainer = when {
                isGlass && isMine -> Color(0xFFD6F0FF).copy(alpha = 0.72f)
                isGlass -> Color.White.copy(alpha = 0.68f)
                isPipBoy && isMine -> Color(0xFF0E2B14).copy(alpha = 0.94f)
                isPipBoy -> Color(0xFF07130A).copy(alpha = 0.94f)
                isHug -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f)
                isSpecialLetter || isQuizDuel || isVideoCall || isVoiceCall -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.88f)
                isMine -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val bubbleAccentBrush = when {
                isHug -> Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.secondary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        Color.Transparent
                    )
                )
                isSpecialLetter || isQuizDuel || isVideoCall || isVoiceCall -> Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.tertiary,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        Color.Transparent
                    )
                )
                isMine -> Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                        Color.Transparent
                    )
                )
                else -> Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        Color.Transparent
                    )
                )
            }

            Card(
                shape = bubbleShape,
                colors = CardDefaults.cardColors(containerColor = bubbleContainer),
                border = when {
                    isGlass -> liquidGlassSpecularBorder(0.85f)
                    isPipBoy -> amorCardBorder()
                    isFailedOutbox -> androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.62f))
                    isHug -> androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.34f))
                    isSpecialLetter || isQuizDuel || isVideoCall || isVoiceCall -> androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.38f))
                    isMine -> androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
                    else -> androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                },
                elevation = CardDefaults.cardElevation(defaultElevation = if (isHug || isSpecialLetter) 2.dp else 1.dp),
                modifier = Modifier
                    .widthIn(max = if (isWideLayout) 460.dp else 305.dp)
                    .combinedClickable(
                        onClick = { onToggleReactionPicker() },
                        onLongClick = { onToggleReactionPicker() }
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(bubbleAccentBrush)
                )
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isVarka) "✨ Varka IA" else msg.senderName,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold,
                        color = if (isVarka) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                    if (isVarka && msg.senderName.isNotBlank() && msg.senderUid.lowercase(Locale.ROOT) !in VARKA_UID_TOKENS) {
                        Text(
                            text = if (isMine) "Compartido por ti" else "Compartido por ${msg.senderName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!msg.replyToPreview.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = if (isGlass) 0.55f else 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = msg.replyToSenderName ?: stringResource(R.string.chat_message_fallback),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = msg.replyToPreview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (msg.msgType == "sticker" && !msg.stickerEmoji.isNullOrBlank()) {
                        Text(
                            text = msg.stickerEmoji,
                            fontSize = 44.sp,
                            modifier = Modifier.graphicsLayer {
                                scaleX = stickerScale.value
                                scaleY = stickerScale.value
                                rotationZ = stickerRotation.value
                            }
                        )
                    } else if (isHug) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "🫂",
                                    fontSize = 30.sp,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = stickerScale.value
                                        scaleY = stickerScale.value
                                    }
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.home_action_virtual_hug),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = msg.messageText.ifBlank { stringResource(R.string.chat_hug_default_body) },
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
                                    Text(
                                        stringResource(R.string.chat_return_hug_btn),
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    } else if (isNoteIt) {
                        val noteItBitmap = remember(msg.imageBase64) {
                            ImageAndDrawingCodec.decodeBase64ToBitmap(msg.imageBase64)
                        }
                        Text(
                            text = stringResource(R.string.chat_noteit_title),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AmorMetaSnasmFont,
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
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = AmorReadableBodyFont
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
                                Text(stringResource(R.string.chat_to_widget_btn), style = MaterialTheme.typography.labelSmall, fontFamily = AmorMetaSnasmFont)
                            }
                            OutlinedButton(
                                onClick = onSaveNoteItToGallery,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.common_save), style = MaterialTheme.typography.labelSmall, fontFamily = AmorMetaSnasmFont)
                            }
                        }
                    } else if (isVideoCall) {
                        Text(
                            text = stringResource(R.string.chat_video_call_title),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = msg.messageText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = onJoinVideoCall,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.chat_start_video_call_btn))
                        }
                    } else if (isVoiceCall) {
                        Text(
                            text = stringResource(R.string.chat_voice_call_title),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = msg.messageText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = onJoinVoiceCall,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.chat_start_voice_call_btn))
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
                                    contentDescription = stringResource(if (isPlayingVoice) R.string.chat_voice_stop_desc else R.string.chat_voice_play_desc)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(if (isPlayingVoice) R.string.chat_voice_playing else R.string.chat_voice_note_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.chat_voice_duration_fmt, msg.audioDurationSec ?: 1),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    } else {
                        val rawStripped = displayMessageText
                            .removePrefix("[CARTA_ROMANTICA]:")
                            .removePrefix("[DUELO_PREGUNTAS]:")
                            .trim()
                        val displayBody = if (isSpecialLetter || isVarka) {
                            CupidoAiService.sanitizeVarkaOutput(rawStripped, isStreaming = false)
                        } else {
                            rawStripped
                        }
                        when {
                            isVarka -> {
                                Text(
                                    text = stringResource(R.string.varka_dialog_title),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            isSpecialLetter -> {
                                Text(
                                    text = stringResource(R.string.chat_badge_special_letter),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            isQuizDuel -> {
                                Text(
                                    text = stringResource(if (bondMode == BondMode.FRIENDS) R.string.chat_badge_quiz_friends else R.string.chat_badge_quiz_couple),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            msg.msgType == "karaoke" -> {
                                Text(
                                    text = stringResource(if (bondMode == BondMode.FRIENDS) R.string.chat_badge_karaoke_friends else R.string.chat_badge_karaoke_couple),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            msg.msgType == "plan" -> {
                                Text(
                                    text = stringResource(R.string.chat_badge_date_plan),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = displayBody,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = if (isSpecialLetter || isVarka) AmorDisplayLetterFont else AmorReadableBodyFont
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = AmorMetaSnasmFont,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (editedTimeText != null) {
                                Text(
                                    text = "editado · $editedTimeText",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AmorMetaSnasmFont,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                            if (isMine) {
                                val isLocalPending = isPendingOutbox || msg.id.startsWith("local_")
                                val msgCreated = msg.createdAt != null && !isLocalPending && !isFailedOutbox
                                Icon(
                                    imageVector = when {
                                        isFailedOutbox -> Icons.Default.ErrorOutline
                                        isLocalPending -> Icons.Default.Schedule
                                        isSeenByPartner || msgCreated -> Icons.Default.DoneAll
                                        else -> Icons.Default.Done
                                    },
                                    contentDescription = stringResource(
                                        when {
                                            isFailedOutbox -> R.string.chat_outbox_failed_desc
                                            isLocalPending -> R.string.chat_sent_desc
                                            isSeenByPartner -> R.string.chat_seen_desc
                                            else -> R.string.chat_sent_desc
                                        }
                                    ),
                                    tint = when {
                                        isFailedOutbox -> MaterialTheme.colorScheme.error
                                        isSeenByPartner -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(14.dp)
                                )
                                if (isSeenByPartner) {
                                    Text(
                                        text = stringResource(R.string.chat_seen_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (isFailedOutbox) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onRetryOutbox,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("chat_retry_msg_btn")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.chat_outbox_retry), maxLines = 1, softWrap = false)
                                    }
                                    IconButton(
                                        onClick = onDiscardOutbox,
                                        modifier = Modifier.testTag("chat_discard_msg_btn")
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = stringResource(R.string.chat_outbox_discard_desc),
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            if (activeReaction != null) {
                                Surface(
                                    onClick = onToggleReactionPicker,
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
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
                            IconButton(
                                onClick = onReplyClick,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Reply,
                                    contentDescription = stringResource(R.string.chat_reply_msg_desc),
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSpecialLetter || isQuizDuel) {
                                IconButton(
                                    onClick = onSaveToJar,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.BookmarkAdd,
                                        contentDescription = stringResource(R.string.chat_save_jar_desc),
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                            if (canEdit) {
                                IconButton(
                                    onClick = onEditClick,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Editar mensaje",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (canDelete) {
                                IconButton(
                                    onClick = onDeleteClick,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Borrar mensaje",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onToggleHeart,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (activeReaction != null) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = stringResource(R.string.chat_heart_react_desc),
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

@Composable
private fun ChatTypingIndicatorBubble(
    partnerName: String,
    animationsEnabled: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "chat_typing_dots")
    val dotOffsets = if (animationsEnabled) {
        (0..2).map { index ->
            infinite.animateFloat(
                initialValue = 0f,
                targetValue = -4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 520, delayMillis = index * 120, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "typing_dot_$index"
            ).value
        }
    } else {
        listOf(0f, 0f, 0f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("chat_typing_indicator_bubble"),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 6.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            tonalElevation = 1.dp,
            border = amorCardBorder()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    dotOffsets.forEach { offsetY ->
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .graphicsLayer { translationY = offsetY * density }
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
                Text(
                    text = "$partnerName · ${stringResource(R.string.chat_presence_typing)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

