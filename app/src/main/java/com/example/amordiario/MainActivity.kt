package com.example.amordiario

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.amordiario.ai.CupidoAiMode
import com.example.amordiario.ai.CupidoAiService
import com.example.amordiario.ai.configureAppCheck
import com.example.amordiario.auth.AuthSessionState
import com.example.amordiario.auth.authSessionFlow
import com.example.amordiario.auth.signOut
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.LovePreferences
import com.example.amordiario.data.LoveRepository
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.notifications.LoveNotificationManager
import com.example.amordiario.ui.LoveViewModel
import com.example.amordiario.ui.components.ActiveCallSession
import com.example.amordiario.ui.components.AuthScreen
import com.example.amordiario.ui.components.CupidoAiDialog
import com.example.amordiario.ui.components.FloatingHeartsEffect
import com.example.amordiario.ui.components.FriendRequestDialog
import com.example.amordiario.ui.components.InAppCallScreen
import com.example.amordiario.ui.components.NoteItStudioDialog
import com.example.amordiario.ui.components.RomanticBackground
import com.example.amordiario.ui.components.VideoCallDialog
import com.example.amordiario.ui.components.buildCoupleVideoRoomUrl
import com.example.amordiario.ui.screens.CoupleChatScreen
import com.example.amordiario.ui.screens.CoupleGamesScreen
import com.example.amordiario.ui.screens.HomeScreen
import com.example.amordiario.ui.screens.LongDistanceScreen
import com.example.amordiario.ui.screens.OurLoveHubScreen
import com.example.amordiario.ui.screens.SettingsScreen
import com.example.amordiario.ui.theme.AmorDiarioTheme
import com.example.amordiario.util.BatteryMonitor
import com.example.amordiario.util.GameSoundManager
import com.example.amordiario.wear.PhoneWearSyncManager
import com.example.amordiario.wear.WearActionBus
import com.example.amordiario.wear.WearSummaryPayload
import com.example.amordiario.widget.AmorWidgetOption
import com.example.amordiario.widget.AmorWidgetProvider
import com.example.amordiario.widget.DaysTogetherWidgetProvider
import com.example.amordiario.widget.NoteItPhotoWidgetProvider
import com.example.amordiario.widget.PetAndMoodWidgetProvider
import com.example.amordiario.widget.WidgetCenterDialog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit
import kotlin.math.max

private enum class NavDestination(val label: String, val icon: ImageVector) {
    HOME("Inicio", Icons.Default.Home),
    DISTANCE("Mapa", Icons.Default.Explore),
    CHAT("Chat", Icons.Default.ChatBubble),
    GAMES("Juegos", Icons.Default.SportsEsports),
    OUR_LOVE("Pareja", Icons.Default.Favorite),
    SETTINGS("Ajustes", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {

    private val inviteHandleState = mutableStateOf<String?>(null)
    private val openRequestsTrigger = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        handleIncomingIntent(intent)
        enableEdgeToEdge()

        val preferences = LovePreferences(applicationContext)

        @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this@MainActivity)
            val isWideLayout = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact
            val themePreset by preferences.themePresetFlow.collectAsStateWithLifecycle(
                initialValue = AmorThemePreset.ROSE_CLASSIC
            )
            val authSessionFlow = remember { Firebase.auth.authSessionFlow() }
            val initialAuthSession = remember {
                val cachedUser = Firebase.auth.currentUser
                if (cachedUser != null && cachedUser.uid.isNotBlank()) {
                    AuthSessionState.Authenticated(cachedUser)
                } else {
                    AuthSessionState.Loading
                }
            }
            val authSession by authSessionFlow
                .collectAsStateWithLifecycle(initialValue = initialAuthSession)

            val pendingInvite by inviteHandleState
            val openRequests by openRequestsTrigger

            AmorDiarioTheme(themePreset = themePreset) {
                when (val session = authSession) {
                    AuthSessionState.Loading -> {
                        RomanticBackground(themePreset = themePreset) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Verificando tu sesión...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }

                    AuthSessionState.Unauthenticated -> {
                        AuthScreen(
                            themePreset = themePreset,
                            isDark = themePreset.isDark,
                            onAuthSuccess = { /* AuthStateListener emits Authenticated automatically */ }
                        )
                    }

                    is AuthSessionState.Authenticated -> {
                        key(session.user.uid) {
                            AuthenticatedAmorApp(
                                user = session.user,
                                preferences = preferences,
                                themePreset = themePreset,
                                isWideLayout = isWideLayout,
                                pendingInviteHandle = pendingInvite,
                                openRequestsFromIntent = openRequests,
                                onConsumedInviteIntent = {
                                    inviteHandleState.value = null
                                    openRequestsTrigger.value = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(LoveNotificationManager.EXTRA_OPEN_REQUESTS, false)) {
            openRequestsTrigger.value = true
        }
        val data: Uri? = intent.data
        val userParam = data?.getQueryParameter("user") ?: data?.getQueryParameter("handle")
        if (!userParam.isNullOrBlank()) {
            inviteHandleState.value = userParam.trim()
        }
    }
}

@Composable
private fun AuthenticatedAmorApp(
    user: FirebaseUser,
    preferences: LovePreferences,
    themePreset: AmorThemePreset,
    isWideLayout: Boolean,
    pendingInviteHandle: String?,
    openRequestsFromIntent: Boolean,
    onConsumedInviteIntent: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: LoveViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                LoveViewModel(
                    repository = LoveRepository(context.applicationContext),
                    preferences = preferences,
                    notificationManager = LoveNotificationManager(context.applicationContext),
                    cupidoAiService = CupidoAiService(),
                    currentUserId = user.uid
                )
            }
        }
    )

    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val coupleRoom by viewModel.coupleRoom.collectAsStateWithLifecycle()
    val coupleMembers by viewModel.coupleMembers.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    val wishlistItems by viewModel.wishlistItems.collectAsStateWithLifecycle()
    val blindAnswers by viewModel.blindAnswers.collectAsStateWithLifecycle()
    val incomingRequests by viewModel.incomingRequests.collectAsStateWithLifecycle()
    val outgoingRequests by viewModel.outgoingRequests.collectAsStateWithLifecycle()
    val searchHandleResult by viewModel.searchHandleResult.collectAsStateWithLifecycle()
    val searchHandleLoading by viewModel.searchHandleLoading.collectAsStateWithLifecycle()
    val searchHandleError by viewModel.searchHandleError.collectAsStateWithLifecycle()
    val soundMuted by viewModel.soundMuted.collectAsStateWithLifecycle()
    val featuredMessage by viewModel.featuredMessage.collectAsStateWithLifecycle()
    val currentQuestion by viewModel.currentQuestion.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val notifHour by viewModel.notifHour.collectAsStateWithLifecycle()
    val notifMinute by viewModel.notifMinute.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val mapsDiscoveryState by viewModel.mapsDiscoveryState.collectAsStateWithLifecycle()
    val myWeather by viewModel.myWeather.collectAsStateWithLifecycle()
    val partnerWeather by viewModel.partnerWeather.collectAsStateWithLifecycle()
    val weatherLoading by viewModel.weatherLoading.collectAsStateWithLifecycle()
    val bgAnimationsEnabled by viewModel.bgAnimationsEnabled.collectAsStateWithLifecycle()
    val isInitializingAccount by viewModel.isInitializingAccount.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val roomErrorMessage by viewModel.roomErrorMessage.collectAsStateWithLifecycle()
    val heartTrigger by viewModel.heartTrigger.collectAsStateWithLifecycle()

    val selfStatus = remember(coupleMembers, user.uid) {
        coupleMembers.firstOrNull { it.userId == user.uid }
    }
    val partnerStatus = remember(coupleMembers, user.uid) {
        coupleMembers.firstOrNull { it.userId != user.uid }
    }

    var currentTab by remember { mutableStateOf(NavDestination.HOME) }
    var hubInitialTab by remember { mutableIntStateOf(0) }
    var showFriendRequests by remember { mutableStateOf(false) }
    var initialInviteQuery by remember { mutableStateOf("") }
    var showNoteItDialog by remember { mutableStateOf(false) }
    var showVideoCallDialog by remember { mutableStateOf(false) }
    var showWidgetCenter by remember { mutableStateOf(false) }
    var activeCallSession by remember { mutableStateOf<ActiveCallSession?>(null) }
    var dismissedIncomingCallMsgId by remember { mutableStateOf<String?>(null) }
    var cupidoAiMode by remember { mutableStateOf<CupidoAiMode?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    val soundManager = remember { GameSoundManager(context.applicationContext) }
    LaunchedEffect(soundMuted) {
        soundManager.setMuted(soundMuted)
    }
    DisposableEffect(Unit) {
        onDispose { soundManager.release() }
    }

    // Retrieve latest Firebase Auth user metadata without blocking offline startup
    LaunchedEffect(user.uid) {
        withTimeoutOrNull(4_000L) {
            try {
                user.reload().await()
            } catch (_: Exception) {
                // Non-fatal when offline or cached metadata is already sufficient
            }
        }
        viewModel.ensureInitializedIfNeeded()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, user.uid) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.ensureInitializedIfNeeded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Real-time Battery Observer synced to Firestore
    val hasSelfMemberDoc = coupleMembers.any { it.userId == user.uid }
    LaunchedEffect(coupleRoom?.id, hasSelfMemberDoc) {
        if (!coupleRoom?.id.isNullOrBlank() && hasSelfMemberDoc) {
            BatteryMonitor.observeBattery(context).collect { reading ->
                viewModel.updateBatteryReading(reading.percent, reading.isCharging)
            }
        }
    }

    // Deep-link / notification intent handler for invitations
    LaunchedEffect(pendingInviteHandle, openRequestsFromIntent) {
        if (!pendingInviteHandle.isNullOrBlank()) {
            initialInviteQuery = pendingInviteHandle
            showFriendRequests = true
            viewModel.searchUserByHandle(pendingInviteHandle)
            onConsumedInviteIntent()
        } else if (openRequestsFromIntent) {
            showFriendRequests = true
            onConsumedInviteIntent()
        }
    }

    val latestNoteIt = remember(memories) {
        memories.firstOrNull { it.memoryType == "noteit" && !it.imageBase64.isNullOrBlank() }
    }
    val latestNoteItImageBase64 = remember(memories, chatMessages) {
        memories.firstOrNull { it.memoryType == "noteit" && !it.imageBase64.isNullOrBlank() }?.imageBase64
            ?: chatMessages.lastOrNull { !it.imageBase64.isNullOrBlank() }?.imageBase64
    }
    val latestWhisper = remember(memories) {
        memories.firstOrNull { it.memoryType == "whisper" && !it.audioBase64.isNullOrBlank() }
    }

    val incomingCallMsg = remember(chatMessages, user.uid, dismissedIncomingCallMsgId) {
        val nowMs = System.currentTimeMillis()
        chatMessages.lastOrNull { msg ->
            val msgTs = msg.createdAt?.toDate()?.time ?: nowMs
            msg.senderUid != user.uid &&
                msg.msgType in setOf("video_call", "voice_call", "call_invite") &&
                msg.id != dismissedIncomingCallMsgId &&
                (nowMs - msgTs) < 180_000L
        }
    }

    fun syncWidgets(customImageBase64: String? = null) {
        val prof = profile
        val myName = prof?.boyfriendName ?: "Tú"
        val partnerName = prof?.girlfriendNickname?.ifBlank { prof.girlfriendName } ?: "Mi Amor"
        val daysTogether = max(1L, TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - (prof?.anniversaryMillis ?: System.currentTimeMillis())))
        val reunionTarget = coupleRoom?.reunionMillis ?: prof?.reunionMillis ?: System.currentTimeMillis()
        val daysToReunion = max(0L, TimeUnit.MILLISECONDS.toDays(reunionTarget - System.currentTimeMillis()))

        val moodStr = partnerStatus?.let { "${it.moodEmoji} ${it.displayName}: ${it.moodLabel}" }
            ?: "💞 Conectados con amor"
        val bothMoods = "${selfStatus?.moodEmoji ?: "🥰"} $myName: ${selfStatus?.moodLabel ?: "Feliz"} · ${partnerStatus?.moodEmoji ?: "💌"} $partnerName: ${partnerStatus?.moodLabel ?: "Pensando en ti"}"
        val weatherStr = partnerWeather?.let { "${it.weatherEmoji} ${it.cityLabel}: ${it.temperatureC.toInt()}°C" }
            ?: myWeather?.let { "${it.weatherEmoji} ${it.cityLabel}: ${it.temperatureC.toInt()}°C" }
            ?: "🌤️ Activen GPS para ver su clima real"

        val petComputed = PetLifecycleHelper.compute(coupleRoom, daysTogether)
        val petStatusLine = when (petComputed.status) {
            "deceased" -> "🕊️ ${petComputed.petName} · En el cielo"
            "runaway" -> "⚠️ ¡${petComputed.petName} escapó!"
            "hungry" -> "🍓 ${petComputed.petName} tiene hambre (${petComputed.effectiveHunger}%)"
            else -> "${petComputed.species.emoji} ${petComputed.petName} · Nv.${petComputed.level} ${petComputed.stage.badgeEmoji}"
        }
        val petTitle = "${petComputed.petName} · ${petComputed.stage.title} (Nv.${petComputed.level})"
        val petBars = "🍓 Pancita ${petComputed.effectiveHunger}% · 💖 Amor ${petComputed.effectiveHappiness}%"
        val caption = latestNoteIt?.title?.let { "🎨 $it" } ?: "💖 Toca para dibujar o enviar foto"

        AmorWidgetProvider.updateWidgetDataAndRefresh(
            context = context,
            coupleTitle = "💖 $myName & $partnerName",
            daysText = "❤️ $daysTogether días juntos",
            moodText = moodStr,
            weatherText = weatherStr,
            petStatusLine = petStatusLine,
            petEmoji = petComputed.species.emoji,
            petTitle = petTitle,
            petBars = petBars,
            reunionBadge = "✈️ ${daysToReunion}d",
            bothMoods = bothMoods,
            noteItCaption = caption,
            latestNoteItBase64 = customImageBase64 ?: latestNoteItImageBase64,
            exactDaysCount = daysTogether,
            anniversaryMillis = prof?.anniversaryMillis ?: 0L,
            reunionMillis = reunionTarget
        )
    }

    fun buildWearPayload(): WearSummaryPayload {
        val prof = profile
        val myName = prof?.boyfriendName ?: "Tú"
        val partnerName = prof?.girlfriendNickname?.ifBlank { prof.girlfriendName } ?: "Mi Amor"
        val daysTogether = max(
            1L,
            TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - (prof?.anniversaryMillis ?: System.currentTimeMillis()))
        )
        val reunionTarget = coupleRoom?.reunionMillis ?: prof?.reunionMillis ?: System.currentTimeMillis()
        val daysToReunion = max(0L, TimeUnit.MILLISECONDS.toDays(reunionTarget - System.currentTimeMillis()))
        val partnerMood = partnerStatus?.let { "${it.moodEmoji} ${it.moodLabel}" } ?: "💌 Conectados"
        val myMood = selfStatus?.let { "${it.moodEmoji} ${it.moodLabel}" } ?: "🥰 Feliz"
        val quickNote = partnerStatus?.moodNote?.takeIf { it.isNotBlank() }
            ?: latestNoteIt?.title
            ?: "Te pienso mucho hoy 💖"
        val petComputed = PetLifecycleHelper.compute(coupleRoom, daysTogether)
        val petSummary = "${petComputed.species.emoji} ${petComputed.petName} · Nv.${petComputed.level} · 🪙${petComputed.coins}"
        return WearSummaryPayload(
            coupleTitle = "$myName & $partnerName",
            daysTogether = daysTogether,
            daysToReunion = daysToReunion,
            partnerMood = partnerMood,
            myMood = myMood,
            quickNote = quickNote,
            petSummary = petSummary,
            themeKey = themePreset.key,
            whisperTitle = latestWhisper?.title.orEmpty(),
            whisperAudioBase64 = latestWhisper?.audioBase64?.takeIf { it.length <= 85_000 }.orEmpty(),
            whisperDurationSec = latestWhisper?.audioDurationSec ?: 0L
        )
    }

    LaunchedEffect(profile, coupleRoom, coupleMembers, myWeather, partnerWeather, latestNoteItImageBase64, latestNoteIt?.title, latestWhisper?.id, themePreset) {
        syncWidgets()
        PhoneWearSyncManager.pushSummaryToWatch(context, buildWearPayload())
    }

    LaunchedEffect(Unit) {
        WearActionBus.actions.collect { action ->
            when (action.type) {
                "mood" -> viewModel.updateMyMood(
                    emoji = action.emojiOrValue,
                    label = action.label,
                    note = "Enviado desde mi reloj ⌚"
                )
                "hug" -> viewModel.sendVirtualHug()
                "note" -> viewModel.sendChatMessage(
                    text = "⌚ Notita desde el reloj: ${action.label}",
                    stickerEmoji = action.emojiOrValue,
                    msgType = "text"
                )
            }
        }
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    BackHandler(enabled = currentTab != NavDestination.HOME) {
        currentTab = NavDestination.HOME
    }

    val distanceKm = remember(coupleMembers) { viewModel.computeDistanceKm() }

    fun pinSpecificWidget(option: AmorWidgetOption, customImageBase64: String? = null) {
        syncWidgets(customImageBase64)
        val providerClass = when (option) {
            AmorWidgetOption.DAYS_TOGETHER -> DaysTogetherWidgetProvider::class.java
            AmorWidgetOption.CLASSIC -> AmorWidgetProvider::class.java
            AmorWidgetOption.NOTEIT_FRAME -> NoteItPhotoWidgetProvider::class.java
            AmorWidgetOption.PET_AND_MOOD -> PetAndMoodWidgetProvider::class.java
        }
        val ok = AmorWidgetProvider.pinProvider(context, providerClass)
        Toast.makeText(
            context,
            if (ok) "Confirma añadir el widget \"${option.title}\" en tu pantalla."
            else "Mantén presionada tu pantalla de inicio y elige Widgets > Amor Diario.",
            Toast.LENGTH_LONG
        ).show()
    }

    fun startInAppCall(roomUrl: String, audioOnly: Boolean, sendInviteMessage: Boolean) {
        val prof = profile
        val myName = prof?.boyfriendName ?: "Tú"
        val partnerNick = prof?.girlfriendNickname?.ifBlank { prof.girlfriendName } ?: "Mi Amor"
        val safeUrl = roomUrl.ifBlank { buildCoupleVideoRoomUrl(prof?.coupleId.orEmpty()) }
        if (sendInviteMessage) {
            viewModel.sendChatMessage(
                text = if (audioOnly) {
                    "📞 ¡$myName te está llamando por voz dentro de Amor Diario! Toca para contestar 💞"
                } else {
                    "📹 ¡$myName abrió una videollamada dentro de Amor Diario! Toca para entrar 💞"
                },
                stickerEmoji = if (audioOnly) "📞" else "📹",
                msgType = if (audioOnly) "voice_call" else "video_call",
                mediaUrl = safeUrl
            )
        }
        activeCallSession = ActiveCallSession(
            roomUrl = safeUrl,
            audioOnly = audioOnly,
            partnerName = partnerNick
        )
    }

    RomanticBackground(themePreset = themePreset, animationsEnabled = bgAnimationsEnabled) {
        Box(modifier = Modifier.fillMaxSize()) {
            val useRail = isWideLayout

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                        ) {
                            NavDestination.entries.forEach { dest ->
                                NavigationBarItem(
                                    selected = currentTab == dest,
                                    onClick = { currentTab = dest },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                        ) {
                            NavDestination.entries.forEach { dest ->
                                NavigationRailItem(
                                    selected = currentTab == dest,
                                    onClick = { currentTab = dest },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = { Text(dest.label, maxLines = 1) },
                                    modifier = Modifier.testTag("rail_${dest.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        AnimatedVisibility(visible = !roomErrorMessage.isNullOrBlank()) {
                            val errMsg = roomErrorMessage.orEmpty()
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                tonalElevation = 4.dp,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Text(
                                            text = errMsg,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = {
                                                viewModel.prepareSignOut()
                                                signOut(credentialManager = credentialManager, scope = scope)
                                            }
                                        ) {
                                            Text("Cambiar cuenta")
                                        }
                                        Button(
                                            onClick = { viewModel.retryAccountAndRoomSetup() },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Reintentar")
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = incomingCallMsg != null && activeCallSession == null) {
                            val callMsg = incomingCallMsg
                            if (callMsg != null) {
                                val isAudioOnly = callMsg.msgType == "voice_call" || callMsg.msgType == "call_invite"
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    tonalElevation = 6.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(18.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (isAudioOnly) Icons.Default.Call else Icons.Default.Videocam,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = if (isAudioOnly) "📞 Llamada entrante de ${callMsg.senderName}" else "📹 Videollamada de ${callMsg.senderName}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Toca Contestar para unirte dentro de la app",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            TextButton(onClick = { dismissedIncomingCallMsgId = callMsg.id }) {
                                                Text("Omitir")
                                            }
                                            Button(
                                                onClick = {
                                                    dismissedIncomingCallMsgId = callMsg.id
                                                    startInAppCall(
                                                        roomUrl = callMsg.mediaUrl.orEmpty(),
                                                        audioOnly = isAudioOnly,
                                                        sendInviteMessage = false
                                                    )
                                                },
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("Contestar")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            val currentProfile = profile
                            val myName = currentProfile?.boyfriendName ?: "Tú"
                            val partnerNick = currentProfile?.girlfriendNickname
                                ?.ifBlank { currentProfile.girlfriendName }
                                ?: "Mi Amor"

                            when (currentTab) {
                                NavDestination.HOME -> HomeScreen(
                                    currentUserId = user.uid,
                                    profile = profile,
                                    coupleRoom = coupleRoom,
                                    coupleMembers = coupleMembers,
                                    memories = memories,
                                    recipes = recipes,
                                    wishlistItems = wishlistItems,
                                    blindAnswers = blindAnswers,
                                    incomingRequests = incomingRequests,
                                    featuredMessage = featuredMessage,
                                    distanceKm = distanceKm,
                                    myWeather = myWeather,
                                    partnerWeather = partnerWeather,
                                    weatherLoading = weatherLoading,
                                    latestNoteIt = latestNoteIt,
                                    themePreset = themePreset,
                                    isWideLayout = isWideLayout,
                                    isAccountLoading = isInitializingAccount,
                                    accountErrorMessage = roomErrorMessage,
                                    onOpenFriendRequests = { showFriendRequests = true },
                                    onToggleRelationshipMode = { nextMode -> viewModel.updateRelationshipMode(nextMode) },
                                    onOpenCupidoAi = { cupidoAiMode = CupidoAiMode.LOVE_LETTER },
                                    onOpenMoviesAi = { cupidoAiMode = CupidoAiMode.MOVIES_SERIES },
                                    onOpenSmartAi = { cupidoAiMode = CupidoAiMode.SMART_COACH },
                                    onOpenNoteItStudio = { showNoteItDialog = true },
                                    onOpenVideoCall = { showVideoCallDialog = true },
                                    onPinHomeWidget = { showWidgetCenter = true },
                                    onRefreshWeather = { viewModel.refreshRealWeather() },
                                    onSearchCityWeather = { query -> viewModel.searchCityWeather(query) },
                                    onLogDailyMood = { emoji, label, note, slot ->
                                        viewModel.updateMyMood(emoji, label, note, slot)
                                    },
                                    onSendVirtualHug = { viewModel.sendVirtualHug() },
                                    onNewSurpriseMessage = { viewModel.pickNewSurpriseMessage() },
                                    onSendLetterToChat = { letter ->
                                        val body = CoupleContentRepository.formatLoveText(letter.text, partnerNick, myName)
                                        viewModel.sendChatMessage(
                                            text = "[CARTA_ROMANTICA]: ${letter.emoji} ${letter.title}\n\n$body",
                                            stickerEmoji = letter.emoji,
                                            msgType = "letter"
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    onSaveLetterToJar = { letter ->
                                        val body = CoupleContentRepository.formatLoveText(letter.text, partnerNick, myName)
                                        viewModel.saveMemory(
                                            memoryType = "note",
                                            title = letter.title,
                                            body = body,
                                            category = letter.category.title,
                                            emoji = letter.emoji
                                        )
                                    },
                                    onUpdatePet = { species, petName, outfit, hDelta, eDelta, hungerDelta, fedNow, bonusXpDelta, forcedStatus, resetLifecycle, feedback ->
                                        viewModel.updatePet(
                                            species = species,
                                            petName = petName,
                                            outfit = outfit,
                                            happinessDelta = hDelta,
                                            energyDelta = eDelta,
                                            hungerDelta = hungerDelta,
                                            fedNow = fedNow,
                                            bonusXpDelta = bonusXpDelta,
                                            forcedStatus = forcedStatus,
                                            resetLifecycle = resetLifecycle,
                                            feedbackMessage = feedback
                                        )
                                    },
                                    onPurchaseOrEquipOutfit = { outfit ->
                                        viewModel.purchaseOrEquipPetOutfit(outfit)
                                    },
                                    onSubmitBlindAnswer = { dayKey, qId, qText, answerText ->
                                        viewModel.submitBlindQuestionAnswer(dayKey, qId, qText, answerText)
                                    },
                                    onShareBlindToChat = { summary ->
                                        viewModel.sendChatMessage(
                                            text = summary,
                                            stickerEmoji = "🔒",
                                            msgType = "quiz"
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    onNavigateToDistance = { currentTab = NavDestination.DISTANCE },
                                    onOpenHubTab = { tabIndex ->
                                        hubInitialTab = tabIndex
                                        currentTab = NavDestination.OUR_LOVE
                                    }
                                )

                                NavDestination.DISTANCE -> LongDistanceScreen(
                                    currentUserId = user.uid,
                                    profile = profile,
                                    coupleRoom = coupleRoom,
                                    coupleMembers = coupleMembers,
                                    memories = memories,
                                    distanceKm = distanceKm,
                                    myWeather = myWeather,
                                    partnerWeather = partnerWeather,
                                    weatherLoading = weatherLoading,
                                    mapsDiscoveryState = mapsDiscoveryState,
                                    onUpdateGpsLocation = { lat, lon, city ->
                                        viewModel.updateMyLocation(lat, lon, city)
                                    },
                                    onRefreshWeather = { viewModel.refreshRealWeather() },
                                    onSearchCityWeather = { query -> viewModel.searchCityWeather(query) },
                                    onUpdateMyMood = { emoji, label, note, slot ->
                                        viewModel.updateMyMood(emoji, label, note, slot)
                                    },
                                    onSendVirtualHug = { viewModel.sendVirtualHug() },
                                    onOpenDistanceDateAi = { cupidoAiMode = CupidoAiMode.DISTANCE_DATE },
                                    onDiscoverPlaces = { category -> viewModel.discoverCouplePlaces(category) },
                                    onSavePlanToMemory = { title, body ->
                                        viewModel.saveMemory("plan", title, body, emoji = "✈️")
                                    },
                                    onSaveSpotAsPlan = { title, details, category, emoji ->
                                        viewModel.saveSpotAsCouplePlan(title, details, category, emoji)
                                    },
                                    onShareSpotToChat = { chatText ->
                                        viewModel.sendChatMessage(
                                            text = chatText,
                                            stickerEmoji = "📍",
                                            msgType = "plan"
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    isWideLayout = isWideLayout
                                )

                                NavDestination.CHAT -> CoupleChatScreen(
                                    currentUserId = user.uid,
                                    profile = profile,
                                    messages = chatMessages,
                                    partnerStatus = partnerStatus,
                                    onSendMessage = { text, sticker, type, audioB64, audioSec, imageB64, mediaUrl ->
                                        viewModel.sendChatMessage(
                                            text = text,
                                            stickerEmoji = sticker,
                                            msgType = type,
                                            audioBase64 = audioB64,
                                            audioDurationSec = audioSec,
                                            imageBase64 = imageB64,
                                            mediaUrl = mediaUrl
                                        )
                                    },
                                    onToggleHeart = { msg -> viewModel.toggleMessageHeart(msg) },
                                    onReactMessage = { msg, emoji -> viewModel.reactToChatMessage(msg, emoji) },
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
                                    onPinNoteItWidget = { b64 ->
                                        pinSpecificWidget(AmorWidgetOption.NOTEIT_FRAME, customImageBase64 = b64)
                                    },
                                    onOpenCupidoAi = { cupidoAiMode = CupidoAiMode.LOVE_LETTER },
                                    onOpenNoteItStudio = { showNoteItDialog = true },
                                    onOpenVideoCall = { showVideoCallDialog = true },
                                    onJoinInAppCall = { roomUrl, audioOnly ->
                                        startInAppCall(roomUrl = roomUrl, audioOnly = audioOnly, sendInviteMessage = false)
                                    },
                                    isWideLayout = isWideLayout
                                )

                                NavDestination.GAMES -> CoupleGamesScreen(
                                    profile = profile,
                                    memories = memories,
                                    currentQuestion = currentQuestion,
                                    soundManager = soundManager,
                                    soundMuted = soundMuted,
                                    onToggleSoundMuted = { viewModel.toggleSoundMuted() },
                                    onNextQuestion = { viewModel.pickNextQuestion() },
                                    onShareQuizToChat = { summary ->
                                        viewModel.sendChatMessage(
                                            text = summary,
                                            stickerEmoji = "✨",
                                            msgType = "quiz"
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    onSaveQuizToJar = { title, body ->
                                        viewModel.saveMemory("quiz", title, body, emoji = "🎴")
                                    },
                                    onAddKaraokeSong = { title, playlist, body, youtubeUrl ->
                                        viewModel.saveMemory(
                                            memoryType = "karaoke",
                                            title = title,
                                            body = body,
                                            category = playlist,
                                            emoji = "🎤",
                                            mediaUrl = youtubeUrl
                                        )
                                    },
                                    onDeleteMemory = { id -> viewModel.deleteMemory(id) },
                                    onSendVoiceKaraokeToChat = { audioB64, sec, songTitle ->
                                        viewModel.sendChatMessage(
                                            text = "🎤 Dueto Karaoke: $songTitle (${sec}s)",
                                            stickerEmoji = "🎤",
                                            msgType = "voice",
                                            audioBase64 = audioB64,
                                            audioDurationSec = sec
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    onInviteKaraokeChat = { songTitle ->
                                        viewModel.sendChatMessage(
                                            text = "🎤 ¡Te invito a cantar \"$songTitle\" en nuestro Karaoke de pareja! 🎶",
                                            stickerEmoji = "🎤",
                                            msgType = "karaoke"
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    onOpenKaraokeAi = { cupidoAiMode = CupidoAiMode.KARAOKE_DUET },
                                    onCompleteWorkout = { title, summary, emoji ->
                                        viewModel.saveMemory("fitness", title, summary, emoji = emoji)
                                        viewModel.triggerHearts()
                                    },
                                    onCreateCustomWorkout = { title, durationMins, desc ->
                                        viewModel.saveMemory(
                                            memoryType = "fitness",
                                            title = title,
                                            body = desc,
                                            category = "custom",
                                            emoji = "🏋️",
                                            eventTimestamp = durationMins.toLong()
                                        )
                                    },
                                    onTriggerHearts = { viewModel.triggerHearts() },
                                    isWideLayout = isWideLayout
                                )

                                NavDestination.OUR_LOVE -> OurLoveHubScreen(
                                    currentUserId = user.uid,
                                    profile = profile,
                                    coupleRoom = coupleRoom,
                                    memories = memories,
                                    recipes = recipes,
                                    wishlistItems = wishlistItems,
                                    blindAnswers = blindAnswers,
                                    initialTab = hubInitialTab,
                                    isWideLayout = isWideLayout,
                                    onSendLetterToChat = { letter ->
                                        val body = CoupleContentRepository.formatLoveText(letter.text, partnerNick, myName)
                                        viewModel.sendChatMessage(
                                            text = "[CARTA_ROMANTICA]: ${letter.emoji} ${letter.title}\n\n$body",
                                            stickerEmoji = letter.emoji,
                                            msgType = "letter"
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    onSaveMemory = { type, title, body, emoji ->
                                        viewModel.saveMemory(type, title, body, emoji = emoji)
                                    },
                                    onDeleteMemory = { id -> viewModel.deleteMemory(id) },
                                    onAddRecipe = { title, ingredients, notes, emoji ->
                                        viewModel.saveRecipe(title, ingredients, notes, emoji)
                                    },
                                    onToggleRecipeStatus = { id, status ->
                                        viewModel.toggleRecipeStatus(id, status)
                                    },
                                    onDeleteRecipe = { id -> viewModel.deleteRecipe(id) },
                                    onAddWishlistItem = { title, details, category, emoji ->
                                        viewModel.saveWishlistItem(title, details, category, emoji)
                                    },
                                    onToggleWishlistStatus = { id, status ->
                                        viewModel.toggleWishlistStatus(id, status)
                                    },
                                    onDeleteWishlistItem = { id -> viewModel.deleteWishlistItem(id) },
                                    onSaveTastes = { csv -> viewModel.updateCoupleTastes(csv) },
                                    onSharePlanToChat = { planText ->
                                        viewModel.sendChatMessage(
                                            text = planText,
                                            stickerEmoji = "🗓️",
                                            msgType = "plan"
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    onOpenAiPlanner = { summary ->
                                        viewModel.askCupidoAi(CupidoAiMode.TASTE_PLANNER, summary)
                                        cupidoAiMode = CupidoAiMode.TASTE_PLANNER
                                    },
                                    onSendNoteItToChat = { title, imageB64 ->
                                        viewModel.sendChatMessage(
                                            text = title,
                                            stickerEmoji = "🎨",
                                            msgType = "noteit",
                                            imageBase64 = imageB64
                                        )
                                        syncWidgets(imageB64)
                                        currentTab = NavDestination.CHAT
                                    },
                                    onSaveNoteItToGallery = { title, caption, imageB64 ->
                                        viewModel.saveMemory(
                                            memoryType = "noteit",
                                            title = title,
                                            body = caption,
                                            emoji = "🎨",
                                            imageBase64 = imageB64
                                        )
                                    },
                                    onPinWidgetWithImage = { imageB64 ->
                                        pinSpecificWidget(AmorWidgetOption.NOTEIT_FRAME, customImageBase64 = imageB64)
                                    },
                                    onSaveHomeDate = { recipeTitle, movieTitle, ambience, notes ->
                                        viewModel.saveHomeDate(recipeTitle, movieTitle, ambience, notes)
                                    },
                                    onSaveVoiceWhisper = { title, moodHint, audioB64, durSec ->
                                        viewModel.saveVoiceWhisper(title, moodHint, audioB64, durSec)
                                    },
                                    onSaveSupportCapsule = { title, body, moodHint ->
                                        viewModel.saveSupportCapsule(title, body, moodHint)
                                    },
                                    onOpenSupportCapsule = { memory ->
                                        viewModel.openSupportCapsule(memory)
                                    }
                                )

                                NavDestination.SETTINGS -> SettingsScreen(
                                    profile = profile,
                                    selfStatus = selfStatus,
                                    themePreset = themePreset,
                                    relationshipMode = coupleRoom?.relationshipMode ?: "distance",
                                    soundMuted = soundMuted,
                                    bgAnimationsEnabled = bgAnimationsEnabled,
                                    notificationsEnabled = notificationsEnabled,
                                    notifHour = notifHour,
                                    notifMinute = notifMinute,
                                    userEmail = user.email,
                                    isWideLayout = isWideLayout,
                                    isAccountLoading = isInitializingAccount,
                                    accountErrorMessage = roomErrorMessage,
                                    onOpenFriendRequests = { showFriendRequests = true },
                                    onSelectThemePreset = { viewModel.setThemePreset(it) },
                                    onChangeRelationshipMode = { viewModel.updateRelationshipMode(it) },
                                    onToggleSoundMuted = { viewModel.setSoundMuted(it) },
                                    onToggleBgAnimations = { viewModel.setBgAnimationsEnabled(it) },
                                    onUpdateAvatar = { b64, url -> viewModel.updateMyAvatar(b64, url) },
                                    onRetryAccountSetup = { viewModel.retryAccountAndRoomSetup() },
                                    onSaveProfile = { myNameP, partnerNameP, nickP, annivP, reunionP ->
                                        viewModel.updateProfile(myNameP, partnerNameP, nickP, annivP, reunionP)
                                    },
                                    onSaveNotifications = { enabled, hour, minute ->
                                        viewModel.updateNotificationSettings(enabled, hour, minute)
                                    },
                                    onSendTestNotification = { viewModel.sendTestNotification() },
                                    onUpdateGpsLocation = { lat, lon, city ->
                                        viewModel.updateMyLocation(lat, lon, city)
                                    },
                                    onSyncWearNow = {
                                        scope.launch {
                                            val synced = PhoneWearSyncManager.pushSummaryToWatch(context, buildWearPayload())
                                            snackbarHostState.showSnackbar(
                                                if (synced) "⌚ Datos sincronizados con tu reloj Wear OS"
                                                else "⌚ No se detectó un reloj emparejado ahora; se sincronizará al conectar"
                                            )
                                        }
                                    },
                                    onSignOut = {
                                        viewModel.prepareSignOut()
                                        signOut(credentialManager = credentialManager, scope = scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            FloatingHeartsEffect(trigger = heartTrigger)
        }
    }

    if (showFriendRequests) {
        FriendRequestDialog(
            myHandle = profile?.handle.orEmpty(),
            memberCount = coupleRoom?.memberUids?.size ?: 1,
            partnerDisplayName = profile?.girlfriendName ?: "Mi Amor",
            currentMode = coupleRoom?.relationshipMode ?: "distance",
            initialSearchHandle = initialInviteQuery,
            searchResult = searchHandleResult,
            searchInProgress = searchHandleLoading,
            searchError = searchHandleError,
            incomingRequests = incomingRequests,
            outgoingRequests = outgoingRequests,
            onSearchByHandle = { query -> viewModel.searchUserByHandle(query) },
            onSendRequest = { target, mode -> viewModel.sendCoupleRequest(target, mode) },
            onRespondRequest = { req, accept, mode -> viewModel.respondToCoupleRequest(req, accept, mode) },
            onCancelOutgoingRequest = { id -> viewModel.cancelOutgoingRequest(id) },
            onDismiss = {
                showFriendRequests = false
                viewModel.clearHandleSearch()
            },
            isAccountLoading = isInitializingAccount,
            accountErrorMessage = roomErrorMessage,
            onRetryAccountSetup = { viewModel.retryAccountAndRoomSetup() }
        )
    }

    if (showNoteItDialog) {
        val noteItDrawings = remember(memories) { memories.filter { it.memoryType == "noteit" } }
        NoteItStudioDialog(
            savedDrawings = noteItDrawings,
            onSendNoteItToChat = { title, imageB64 ->
                viewModel.sendChatMessage(
                    text = title,
                    stickerEmoji = "🎨",
                    msgType = "noteit",
                    imageBase64 = imageB64
                )
                viewModel.saveMemory(
                    memoryType = "noteit",
                    title = title,
                    body = "NoteIt enviado al chat",
                    emoji = "🎨",
                    imageBase64 = imageB64
                )
                syncWidgets(imageB64)
                showNoteItDialog = false
                currentTab = NavDestination.CHAT
            },
            onSaveNoteItToGallery = { title, caption, imageB64 ->
                viewModel.saveMemory(
                    memoryType = "noteit",
                    title = title,
                    body = caption,
                    emoji = "🎨",
                    imageBase64 = imageB64
                )
            },
            onDeleteDrawing = { id -> viewModel.deleteMemory(id) },
            onPinWidgetWithImage = { imageB64 ->
                pinSpecificWidget(AmorWidgetOption.NOTEIT_FRAME, customImageBase64 = imageB64)
            },
            onDismiss = { showNoteItDialog = false }
        )
    }

    if (showVideoCallDialog) {
        val activeProf = profile
        val myName = activeProf?.boyfriendName ?: "Tú"
        val partnerName = activeProf?.girlfriendNickname?.ifBlank { activeProf.girlfriendName } ?: "Mi Amor"
        VideoCallDialog(
            coupleId = activeProf?.coupleId.orEmpty(),
            myName = myName,
            partnerName = partnerName,
            onStartInAppVideoCall = { roomUrl ->
                startInAppCall(roomUrl = roomUrl, audioOnly = false, sendInviteMessage = true)
            },
            onStartInAppVoiceCall = { roomUrl ->
                startInAppCall(roomUrl = roomUrl, audioOnly = true, sendInviteMessage = true)
            },
            onDismiss = { showVideoCallDialog = false }
        )
    }

    if (showWidgetCenter) {
        WidgetCenterDialog(
            onPinWidget = { option ->
                pinSpecificWidget(option)
                showWidgetCenter = false
            },
            onDismiss = { showWidgetCenter = false }
        )
    }

    activeCallSession?.let { callSession ->
        InAppCallScreen(
            session = callSession,
            myName = profile?.boyfriendName ?: "Tú",
            onHangUp = { activeCallSession = null }
        )
    }

    if (cupidoAiMode != null) {
        val activeMode = cupidoAiMode ?: CupidoAiMode.LOVE_LETTER
        CupidoAiDialog(
            aiState = aiState,
            initialMode = activeMode,
            onAskAi = { mode, ctx ->
                cupidoAiMode = mode
                viewModel.askCupidoAi(mode, ctx)
            },
            onSendToChat = { text ->
                val (msgType, emoji, formatted) = when (activeMode) {
                    CupidoAiMode.KARAOKE_DUET -> Triple("karaoke", "🎤", "🎤 Dueto Varka:\n\n$text")
                    CupidoAiMode.TASTE_PLANNER -> Triple("plan", "🗓️", "🗓️ Plan de Cita Varka:\n\n$text")
                    CupidoAiMode.MOVIES_SERIES -> Triple("plan", "🎬", "🎬 Pelis & Series Recomendadas:\n\n$text")
                    CupidoAiMode.SMART_COACH -> Triple("letter", "🧠", "[CARTA_ROMANTICA]: 🧠 Consejo Varka Pro\n\n$text")
                    else -> Triple("letter", "✨", "[CARTA_ROMANTICA]: ✨ Varka\n\n$text")
                }
                viewModel.sendChatMessage(
                    text = formatted,
                    stickerEmoji = emoji,
                    msgType = msgType
                )
                currentTab = NavDestination.CHAT
            },
            onSaveToJar = { title, body ->
                val memType = when (activeMode) {
                    CupidoAiMode.KARAOKE_DUET -> "karaoke"
                    CupidoAiMode.TASTE_PLANNER, CupidoAiMode.MOVIES_SERIES -> "plan"
                    else -> "note"
                }
                viewModel.saveMemory(memType, title, body, emoji = activeMode.emoji)
            },
            onReset = { viewModel.resetCupidoAi() },
            onDismiss = { cupidoAiMode = null }
        )
    }
}
