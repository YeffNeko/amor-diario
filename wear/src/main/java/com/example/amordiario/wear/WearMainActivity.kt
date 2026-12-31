package com.example.amordiario.wear

import android.Manifest
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class WearSection {
    SUMMARY,
    STATUS,
    DISTANCE,
    CHAT,
    MOODS,
    DAILY_QUESTION,
    SLEEP,
    LINK_STATUS
}

class WearMainActivity : ComponentActivity() {
    private val requestedSectionState = mutableStateOf<WearSection?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WearLinkNotificationHelper.ensureChannel(applicationContext)
        WearStateStore.load(applicationContext)
        WearStateStore.syncFromDataLayer(applicationContext)
        handleTileSectionIntent(intent)

        setContent {
            val snapshot by WearStateStore.snapshot.collectAsStateWithLifecycle()
            var statusNote by remember { mutableStateOf<String?>(null) }
            var isSyncing by remember { mutableStateOf(false) }
            val requestedSection by requestedSectionState

            val wearColors = remember(snapshot.themeKey) {
                wearColorSchemeForTheme(snapshot.themeKey)
            }

            MaterialTheme(colorScheme = wearColors) {
                WearAmorWatchApp(
                    snapshot = snapshot,
                    statusNote = statusNote,
                    isSyncing = isSyncing,
                    requestedSection = requestedSection,
                    onConsumedRequestedSection = { requestedSectionState.value = null },
                    onSendQuickAffection = {
                        WearHaptics.performHeartbeatPulse(applicationContext)
                        WearStateStore.sendQuickAffection(
                            context = applicationContext,
                            label = getString(R.string.wear_shortcut_affection)
                        ) { ok ->
                            statusNote = getString(
                                if (ok) R.string.wear_affection_sent
                                else R.string.wear_affection_saved_offline
                            )
                        }
                    },
                    onForceSync = {
                        WearHaptics.performSoftTap(applicationContext)
                        isSyncing = true
                        WearStateStore.requestInstantSync(applicationContext) { ok ->
                            isSyncing = false
                            statusNote = getString(
                                if (ok) R.string.wear_sync_requested
                                else R.string.wear_sync_offline_fallback
                            )
                        }
                    },
                    onSendThinkingOfYou = {
                        WearHaptics.performSoftTap(applicationContext)
                        WearStateStore.sendThinkingOfYou(
                            context = applicationContext,
                            emoji = "💭",
                            label = getString(R.string.wear_mood_thinking_label),
                            durationHours = 4L
                        ) { ok ->
                            statusNote = getString(
                                if (ok) R.string.wear_thinking_sent
                                else R.string.wear_thinking_saved_offline
                            )
                        }
                    },
                    onSendQuickAction = { type, emoji, label ->
                        if (type == "heartbeat" || type == "hug" || type == "affection") {
                            WearHaptics.performHeartbeatPulse(applicationContext)
                        } else {
                            WearHaptics.performSoftTap(applicationContext)
                        }
                        if (type == "mood") {
                            WearStateStore.updateLocalMyMood(applicationContext, "$emoji $label")
                        }
                        WearStateStore.sendActionToPhone(
                            context = applicationContext,
                            type = type,
                            emojiOrValue = emoji,
                            label = label
                        ) { ok ->
                            statusNote = if (ok) {
                                getString(R.string.wear_action_sent_fmt, emoji, label)
                            } else {
                                getString(R.string.wear_action_offline)
                            }
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleTileSectionIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        WearStateStore.syncFromDataLayer(applicationContext)
    }

    private fun handleTileSectionIntent(intent: Intent?) {
        val raw = intent?.getStringExtra("wear_section") ?: return
        requestedSectionState.value = when (raw.uppercase()) {
            "STATUS" -> WearSection.STATUS
            "DISTANCE" -> WearSection.DISTANCE
            "CHAT" -> WearSection.CHAT
            "MOODS" -> WearSection.MOODS
            "DAILY_QUESTION" -> WearSection.DAILY_QUESTION
            "SLEEP" -> WearSection.SLEEP
            "LINK_STATUS", "DIRECT_SYNC" -> WearSection.LINK_STATUS
            else -> WearSection.SUMMARY
        }
    }
}

private fun wearColorSchemeForTheme(themeKey: String): ColorScheme {
    // Normalized 20-preset palette mirror (dark AMOLED-optimized contrast for Wear OS)
    return when (themeKey) {
        "starry_night" -> ColorScheme(
            primary = Color(0xFFFF80AB),
            onPrimary = Color(0xFF5E002B),
            primaryContainer = Color(0xFF860040),
            onPrimaryContainer = Color(0xFFFFD9E2),
            secondary = Color(0xFFFFB3B4),
            surfaceContainer = Color(0xFF261C3B),
            onSurface = Color(0xFFF5E6EC),
            onSurfaceVariant = Color(0xFFD6C2C9)
        )
        "lavender" -> ColorScheme(
            primary = Color(0xFFD0A8FF),
            onPrimary = Color(0xFF320066),
            primaryContainer = Color(0xFF4F2487),
            onPrimaryContainer = Color(0xFFEFDBFF),
            secondary = Color(0xFFF2B3DC),
            surfaceContainer = Color(0xFF221A30),
            onSurface = Color(0xFFF3ECFF),
            onSurfaceVariant = Color(0xFFCBBCD9)
        )
        "sunset" -> ColorScheme(
            primary = Color(0xFFFFAD87),
            onPrimary = Color(0xFF4F1800),
            primaryContainer = Color(0xFF782C0B),
            onPrimaryContainer = Color(0xFFFFDAD2),
            secondary = Color(0xFFFFCE78),
            surfaceContainer = Color(0xFF2B1C19),
            onSurface = Color(0xFFFFF0EB),
            onSurfaceVariant = Color(0xFFD9C0B8)
        )
        "mint" -> ColorScheme(
            primary = Color(0xFF6EE7C8),
            onPrimary = Color(0xFF00382C),
            primaryContainer = Color(0xFF0B5A49),
            onPrimaryContainer = Color(0xFFA9F2DF),
            secondary = Color(0xFF9AD9C6),
            surfaceContainer = Color(0xFF132622),
            onSurface = Color(0xFFE7F9F4),
            onSurfaceVariant = Color(0xFFB3CEC6)
        )
        "fallout_vault3" -> ColorScheme(
            primary = Color(0xFF39FF14),
            onPrimary = Color(0xFF021A03),
            primaryContainer = Color(0xFF0E3814),
            onPrimaryContainer = Color(0xFFC5FFBA),
            secondary = Color(0xFF8CFF66),
            surfaceContainer = Color(0xFF0F2114),
            onSurface = Color(0xFFD2FFD0),
            onSurfaceVariant = Color(0xFF8AE688)
        )
        "pokedex_trainer" -> ColorScheme(
            primary = Color(0xFFFF3B4E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF6B0F1B),
            onPrimaryContainer = Color(0xFFFFDCE0),
            secondary = Color(0xFF00E5FF),
            surfaceContainer = Color(0xFF1D273A),
            onSurface = Color(0xFFF3F7FF),
            onSurfaceVariant = Color(0xFFA9C3DE)
        )
        "fallout_vault4" -> ColorScheme(
            primary = Color(0xFF5DAEFF),
            onPrimary = Color(0xFF002247),
            primaryContainer = Color(0xFF164A88),
            onPrimaryContainer = Color(0xFFD7E9FF),
            secondary = Color(0xFFF6C945),
            surfaceContainer = Color(0xFF223045),
            onSurface = Color(0xFFE5EDF8),
            onSurfaceVariant = Color(0xFFB4C3D8)
        )
        "minecraft_craft" -> ColorScheme(
            primary = Color(0xFF6CD65A),
            onPrimary = Color(0xFF0A2E04),
            primaryContainer = Color(0xFF1F4E17),
            onPrimaryContainer = Color(0xFFCDEFC2),
            secondary = Color(0xFF56E0E8),
            surfaceContainer = Color(0xFF1B2B1E),
            onSurface = Color(0xFFEAF7EB),
            onSurfaceVariant = Color(0xFFA9D0AC)
        )
        "fortnite_pulse" -> ColorScheme(
            primary = Color(0xFFB975FF),
            onPrimary = Color(0xFF280054),
            primaryContainer = Color(0xFF56189A),
            onPrimaryContainer = Color(0xFFF0DBFF),
            secondary = Color(0xFF00E5FF),
            surfaceContainer = Color(0xFF291D4D),
            onSurface = Color(0xFFF2EBFF),
            onSurfaceVariant = Color(0xFFC8BBE8)
        )
        "champagne_wedding" -> ColorScheme(
            primary = Color(0xFFEBC68B),
            onPrimary = Color(0xFF332004),
            primaryContainer = Color(0xFF5C421C),
            onPrimaryContainer = Color(0xFFF7E4C7),
            secondary = Color(0xFFF3A6BA),
            surfaceContainer = Color(0xFF29221A),
            onSurface = Color(0xFFF8F0E5),
            onSurfaceVariant = Color(0xFFD4C4B2)
        )
        "vintage_letters" -> ColorScheme(
            primary = Color(0xFFF08FA4),
            onPrimary = Color(0xFF450718),
            primaryContainer = Color(0xFF6B1E32),
            onPrimaryContainer = Color(0xFFFAD8DF),
            secondary = Color(0xFFDEC0A0),
            surfaceContainer = Color(0xFF2C201B),
            onSurface = Color(0xFFF7ECE1),
            onSurfaceVariant = Color(0xFFD2BEB0)
        )
        "pastel_kitties" -> ColorScheme(
            primary = Color(0xFFFF9DB9),
            onPrimary = Color(0xFF45041B),
            primaryContainer = Color(0xFF70243C),
            onPrimaryContainer = Color(0xFFFFDCE5),
            secondary = Color(0xFFFFBE94),
            surfaceContainer = Color(0xFF2B1F22),
            onSurface = Color(0xFFFFF0EC),
            onSurfaceVariant = Color(0xFFD9C0C3)
        )
        "cotton_bunnies" -> ColorScheme(
            primary = Color(0xFF9AC0FF),
            onPrimary = Color(0xFF0A2151),
            primaryContainer = Color(0xFF224280),
            onPrimaryContainer = Color(0xFFD9E5FF),
            secondary = Color(0xFFFFA6CA),
            surfaceContainer = Color(0xFF1D2333),
            onSurface = Color(0xFFECF2FF),
            onSurfaceVariant = Color(0xFFB8C4DB)
        )
        "honey_bears" -> ColorScheme(
            primary = Color(0xFFF5B773),
            onPrimary = Color(0xFF361900),
            primaryContainer = Color(0xFF633A0D),
            onPrimaryContainer = Color(0xFFFFDFC0),
            secondary = Color(0xFFD9B694),
            surfaceContainer = Color(0xFF2A2016),
            onSurface = Color(0xFFFBF0E3),
            onSurfaceVariant = Color(0xFFD4C1AB)
        )
        "beach_sunset" -> ColorScheme(
            primary = Color(0xFF56DCF0),
            onPrimary = Color(0xFF00242A),
            primaryContainer = Color(0xFF06515E),
            onPrimaryContainer = Color(0xFFB8F0F8),
            secondary = Color(0xFFFFA98A),
            surfaceContainer = Color(0xFF13262B),
            onSurface = Color(0xFFEAF7FA),
            onSurfaceVariant = Color(0xFFAECBD1)
        )
        "aurora_borealis" -> ColorScheme(
            primary = Color(0xFF38F2B0),
            onPrimary = Color(0xFF002B1C),
            primaryContainer = Color(0xFF0B523B),
            onPrimaryContainer = Color(0xFFB6FFE2),
            secondary = Color(0xFF7B9DFF),
            surfaceContainer = Color(0xFF192E45),
            onSurface = Color(0xFFE0F4F5),
            onSurfaceVariant = Color(0xFFA2C2CF)
        )
        "cherry_garden" -> ColorScheme(
            primary = Color(0xFFFF98BE),
            onPrimary = Color(0xFF45001E),
            primaryContainer = Color(0xFF6E1E3D),
            onPrimaryContainer = Color(0xFFFFD8E6),
            secondary = Color(0xFF9CD4AC),
            surfaceContainer = Color(0xFF291D23),
            onSurface = Color(0xFFFCEEF3),
            onSurfaceVariant = Color(0xFFD9BFC9)
        )
        "mountain_cabin" -> ColorScheme(
            primary = Color(0xFFFF984F),
            onPrimary = Color(0xFF3D1700),
            primaryContainer = Color(0xFF6B320B),
            onPrimaryContainer = Color(0xFFFFDFCB),
            secondary = Color(0xFF7FD19C),
            surfaceContainer = Color(0xFF302821),
            onSurface = Color(0xFFF4ECE5),
            onSurfaceVariant = Color(0xFFD0C2B5)
        )
        "liquid_glass" -> ColorScheme(
            primary = Color(0xFF56CCF2),
            onPrimary = Color(0xFF002538),
            primaryContainer = Color(0xFF10496B),
            onPrimaryContainer = Color(0xFFD6F3FF),
            secondary = Color(0xFFB39DFF),
            surfaceContainer = Color(0xFF102438),
            onSurface = Color(0xFFEAF7FF),
            onSurfaceVariant = Color(0xFFAAD2EB)
        )
        else -> ColorScheme( // rose_classic default
            primary = Color(0xFFFF7AA2),
            onPrimary = Color(0xFF3E001A),
            primaryContainer = Color(0xFF6B1538),
            onPrimaryContainer = Color(0xFFFFD9E3),
            secondary = Color(0xFFFFB59E),
            surfaceContainer = Color(0xFF271721),
            onSurface = Color(0xFFFFEFF4),
            onSurfaceVariant = Color(0xFFE0BEC9)
        )
    }
}

private class WearWhisperPlayer(private val context: Context) {
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var mediaPlayer: MediaPlayer? = null
    private var activeJob: Job? = null

    fun playBase64(
        base64Audio: String,
        onStarted: () -> Unit = {},
        onFinished: () -> Unit,
        onError: () -> Unit
    ) {
        stop()
        activeJob = ioScope.launch {
            val bytes = WearMediaCache.decodeAudioBytes(base64Audio)
            if (bytes == null || bytes.isEmpty()) {
                withContext(Dispatchers.Main) { onError() }
                return@launch
            }
            val tmpFile = runCatching {
                File(context.cacheDir, "wear_whisper.m4a").apply { writeBytes(bytes) }
            }.getOrNull()
            if (tmpFile == null) {
                withContext(Dispatchers.Main) { onError() }
                return@launch
            }
            withContext(Dispatchers.Main) {
                try {
                    mediaPlayer = MediaPlayer().apply {
                        setDataSource(tmpFile.absolutePath)
                        setOnCompletionListener {
                            stop()
                            onFinished()
                        }
                        setOnErrorListener { _, _, _ ->
                            stop()
                            onError()
                            true
                        }
                        prepare()
                        start()
                    }
                    onStarted()
                } catch (_: Throwable) {
                    stop()
                    onError()
                }
            }
        }
    }

    fun stop() {
        activeJob?.cancel()
        activeJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Throwable) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Throwable) {
        }
        mediaPlayer = null
    }

    fun release() {
        stop()
        ioScope.cancel()
    }
}

@Composable
private fun WearAmorWatchApp(
    snapshot: WearCoupleSnapshot,
    statusNote: String?,
    isSyncing: Boolean,
    requestedSection: WearSection?,
    onConsumedRequestedSection: () -> Unit,
    onSendQuickAffection: () -> Unit,
    onForceSync: () -> Unit,
    onSendThinkingOfYou: () -> Unit,
    onSendQuickAction: (type: String, emoji: String, label: String) -> Unit
) {
    val context = LocalContext.current
    val watchScope = rememberCoroutineScope()
    val whisperPlayer = remember(context) { WearWhisperPlayer(context.applicationContext) }
    var isPlayingWhisper by remember { mutableStateOf(false) }
    var whisperError by remember { mutableStateOf<String?>(null) }
    var currentSection by remember { mutableStateOf(WearSection.SUMMARY) }
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    LaunchedEffect(requestedSection) {
        if (requestedSection != null) {
            currentSection = requestedSection
            onConsumedRequestedSection()
        }
    }

    DisposableEffect(whisperPlayer) {
        onDispose {
            whisperPlayer.release()
            isPlayingWhisper = false
        }
    }

    DisposableEffect(snapshot.whisperAudioBase64) {
        onDispose {
            whisperPlayer.stop()
            isPlayingWhisper = false
        }
    }

    BackHandler(enabled = currentSection != WearSection.SUMMARY) {
        currentSection = WearSection.SUMMARY
    }

    val distanceLabel = remember(snapshot.distanceKm, context) {
        if (snapshot.distanceKm >= 0.0) {
            if (snapshot.distanceKm < 1.0) {
                context.getString(R.string.wear_distance_meters_fmt, (snapshot.distanceKm * 1000).roundToInt())
            } else {
                context.getString(R.string.wear_distance_km_fmt, snapshot.distanceKm.roundToInt())
            }
        } else {
            context.getString(R.string.wear_distance_pending)
        }
    }

    val recentMsgs = remember(snapshot.recentMessagesCompact) {
        snapshot.recentMessageLines()
    }

    val selfLocTs = snapshot.selfLocationUpdatedAtMillis.takeIf { it > 0L } ?: snapshot.locationUpdatedAtMillis
    val partnerLocTs = snapshot.partnerLocationUpdatedAtMillis.takeIf { it > 0L } ?: snapshot.locationUpdatedAtMillis
    val statusTs = snapshot.partnerStatusUpdatedAtMillis.takeIf { it > 0L } ?: snapshot.updatedAtMillis

    val selfLocTimeText = remember(selfLocTs, context) {
        WearStateStore.formatRelativeTime(context, selfLocTs)
    }
    val partnerLocTimeText = remember(partnerLocTs, context) {
        WearStateStore.formatRelativeTime(context, partnerLocTs)
    }
    val statusFreshnessText = remember(statusTs, context) {
        WearStateStore.formatRelativeTime(context, statusTs)
    }
    val lastSyncText = remember(snapshot.updatedAtMillis, context) {
        WearStateStore.formatRelativeTime(context, snapshot.updatedAtMillis)
    }
    val streakLabel = if (snapshot.sharedStreak > 0L) {
        stringResource(R.string.wear_shared_streak_fmt, snapshot.sharedStreak)
    } else {
        stringResource(R.string.wear_shared_streak_start)
    }
    val partnerRolePrefix = stringResource(
        if (snapshot.bondMode == "friends") R.string.wear_role_friends else R.string.wear_role_couple
    )
    val isOfflineOrUnsynced = snapshot.updatedAtMillis <= 0L
    val activePartnerThinking = remember(snapshot.thinkingText, snapshot.thinkingExpiresAtMillis, nowMillis) {
        snapshot.activePartnerThinkingText(nowMillis)
    }
    val activeMyThinking = remember(snapshot.myThinkingText, snapshot.myThinkingExpiresAtMillis, nowMillis) {
        snapshot.activeMyThinkingText(nowMillis)
    }

    var linkLocalNote by remember { mutableStateOf<String?>(null) }
    var hasLinkNotifPermission by remember {
        mutableStateOf(WearLinkNotificationHelper.hasNotificationPermission(context))
    }
    val linkNotifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLinkNotifPermission = granted
        linkLocalNote = context.getString(
            if (granted) R.string.wear_link_notif_enabled_note
            else R.string.wear_link_notif_denied_note
        )
    }

    val layoutDirection = LocalLayoutDirection.current
    val heroDateText = remember(nowMillis) {
        SimpleDateFormat("EEE d MMM", Locale.getDefault())
            .format(Date(nowMillis))
            .uppercase(Locale.getDefault())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AppScaffold {
            val columnState = rememberTransformingLazyColumnState()
            val transformationSpec = rememberTransformationSpec()

            ScreenScaffold(scrollState = columnState) { contentPadding ->
                val safeContentPadding = PaddingValues(
                    start = maxOf(contentPadding.calculateLeftPadding(layoutDirection), 12.dp),
                    top = maxOf(contentPadding.calculateTopPadding(), 24.dp),
                    end = maxOf(contentPadding.calculateRightPadding(layoutDirection), 12.dp),
                    bottom = maxOf(contentPadding.calculateBottomPadding(), 32.dp)
                )
                TransformingLazyColumn(
                    state = columnState,
                    contentPadding = safeContentPadding,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (currentSection != WearSection.SUMMARY) {
                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.SUMMARY },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.wear_back)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(R.string.wear_back_home),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    when (currentSection) {
                        WearSection.SUMMARY -> {
                            item {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 2.dp, start = 8.dp, end = 8.dp)
                                ) {
                                    Text(
                                        text = heroDateText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isOfflineOrUnsynced) MaterialTheme.colorScheme.onSurfaceVariant
                                                    else MaterialTheme.colorScheme.primary
                                                )
                                        )
                                        Text(
                                            text = snapshot.coupleTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${snapshot.partnerPresenceLabel.ifBlank { stringResource(R.string.wear_connected_default) }} · $statusFreshnessText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            item {
                                Card(
                                    onClick = { currentSection = WearSection.STATUS },
                                    transformation = SurfaceTransformation(transformationSpec),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .transformedHeight(this, transformationSpec)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = snapshot.daysTogether.coerceAtLeast(1L).toString(),
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontSize = 26.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = stringResource(R.string.wear_days_label_short),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(bottom = 3.dp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.84f)
                                                .height(1.dp)
                                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f))
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = "🔥 ${snapshot.sharedStreak.coerceAtLeast(0L)}d",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = stringResource(R.string.wear_streak_label_short),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = "✈ ${snapshot.daysToReunion.coerceAtLeast(0L)}d",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = stringResource(R.string.wear_reunion_label_short),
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

                        // Quick shortcuts block (Quick Affection, Instant Sync, Couple Status)
                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_shortcuts_header))
                            }
                        }

                        item {
                            Button(
                                onClick = onSendQuickAffection,
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = stringResource(R.string.wear_shortcut_affection)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(R.string.wear_shortcut_affection),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = onForceSync,
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = stringResource(R.string.wear_shortcut_sync)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(
                                        if (isSyncing) R.string.wear_shortcut_syncing
                                        else R.string.wear_shortcut_sync
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = onSendThinkingOfYou,
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Mood,
                                        contentDescription = stringResource(R.string.wear_shortcut_thinking)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(R.string.wear_shortcut_thinking),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.STATUS },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Whatshot,
                                        contentDescription = stringResource(R.string.wear_shortcut_status)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(R.string.wear_shortcut_status),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (!statusNote.isNullOrBlank()) {
                            item {
                                Text(
                                    text = statusNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (activePartnerThinking.isNotBlank() || activeMyThinking.isNotBlank()) {
                            item {
                                Card(
                                    onClick = { currentSection = WearSection.STATUS },
                                    transformation = SurfaceTransformation(transformationSpec),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .transformedHeight(this, transformationSpec)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (activePartnerThinking.isNotBlank()) {
                                            Text(
                                                text = stringResource(
                                                    R.string.wear_thinking_partner_title,
                                                    partnerRolePrefix
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "💭 $activePartnerThinking",
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = WearStateStore.formatThinkingRemaining(
                                                    context,
                                                    snapshot.thinkingExpiresAtMillis,
                                                    nowMillis
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        if (activeMyThinking.isNotBlank()) {
                                            Text(
                                                text = stringResource(
                                                    R.string.wear_thinking_you_title,
                                                    activeMyThinking
                                                ),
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

                        // Shared streak & days together card
                        item {
                            Card(
                                onClick = { currentSection = WearSection.STATUS },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = stringResource(R.string.wear_days_together_fmt, snapshot.daysTogether),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = streakLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.secondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.wear_weekly_goal_fmt,
                                            snapshot.weeklyGoalDone,
                                            snapshot.weeklyGoalTarget,
                                            snapshot.weeklyActiveDays
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FlightTakeoff,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = stringResource(R.string.wear_reunion_in_fmt, snapshot.daysToReunion),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.wear_tap_heartbeat_hint),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                onClick = { currentSection = WearSection.MOODS },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "$partnerRolePrefix: ${snapshot.partnerMood}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "“${snapshot.quickNote}”",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.wear_mood_you_fmt, snapshot.myMood),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(R.string.wear_quick_mood_title),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                WearQuickMoods.ALL.chunked(3).forEach { rowMoods ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        rowMoods.forEach { mood ->
                                            val label = stringResource(mood.labelResId)
                                            val isSelected = WearQuickMoods.isSelectedMood(snapshot.myMood, mood.emoji)
                                            val btnModifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .semantics { contentDescription = label }
                                            if (isSelected) {
                                                Button(
                                                    onClick = { onSendQuickAction("mood", mood.emoji, label) },
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = btnModifier
                                                ) {
                                                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = mood.emoji,
                                                            fontSize = 18.sp,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            } else {
                                                FilledTonalButton(
                                                    onClick = { onSendQuickAction("mood", mood.emoji, label) },
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = btnModifier
                                                ) {
                                                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = mood.emoji,
                                                            fontSize = 18.sp,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (!statusNote.isNullOrBlank()) {
                                    Text(
                                        text = statusNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                onClick = {},
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Pets,
                                        contentDescription = stringResource(R.string.wear_pet_desc),
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = snapshot.petSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (snapshot.whisperAudioBase64.isNotBlank()) {
                            item {
                                Card(
                                    onClick = {
                                        if (isPlayingWhisper) {
                                            whisperPlayer.stop()
                                            isPlayingWhisper = false
                                        } else {
                                            whisperError = null
                                            isPlayingWhisper = true
                                            whisperPlayer.playBase64(
                                                base64Audio = snapshot.whisperAudioBase64,
                                                onStarted = { isPlayingWhisper = true },
                                                onFinished = { isPlayingWhisper = false },
                                                onError = {
                                                    isPlayingWhisper = false
                                                    whisperError = context.getString(R.string.wear_whisper_error)
                                                }
                                            )
                                        }
                                    },
                                    transformation = SurfaceTransformation(transformationSpec),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .transformedHeight(this, transformationSpec)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingWhisper) Icons.Default.Stop else Icons.Default.PlayArrow,
                                                contentDescription = stringResource(if (isPlayingWhisper) R.string.wear_stop else R.string.wear_play),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = if (isPlayingWhisper) {
                                                    stringResource(R.string.wear_whisper_stop)
                                                } else {
                                                    stringResource(R.string.wear_whisper_play_fmt, snapshot.whisperDurationSec.coerceAtLeast(1L))
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.GraphicEq,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                            Text(
                                                text = snapshot.whisperTitle.ifBlank { stringResource(R.string.wear_whisper_fallback) },
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (!whisperError.isNullOrBlank()) {
                                            Text(
                                                text = whisperError.orEmpty(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_sections_header))
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.DISTANCE },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(distanceLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.CHAT },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.Default.ChatBubble, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = if (recentMsgs.isNotEmpty()) {
                                        stringResource(R.string.wear_chat_recent_count_fmt, recentMsgs.size)
                                    } else {
                                        stringResource(R.string.wear_chat_and_replies)
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.MOODS },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.Default.Mood, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(R.string.wear_moods_and_heartbeats),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.DAILY_QUESTION },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(R.string.wear_daily_question),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.SLEEP },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.Default.Bedtime, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = if (snapshot.mySleepSummary.isNotBlank()) {
                                        stringResource(R.string.wear_sleep_prefix_fmt, snapshot.mySleepSummary)
                                    } else {
                                        stringResource(R.string.wear_sleep_title)
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = {
                                    linkLocalNote = null
                                    currentSection = WearSection.LINK_STATUS
                                },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.Default.Sync, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = if (snapshot.isPairLinked) "Sala vinculada" else "Sincronizar sala",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            Text(
                                text = "Amor Diario v${snapshot.appVersion.ifBlank { "9.5" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }

                    WearSection.STATUS -> {
                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_status_header))
                            }
                        }

                        item {
                            Card(
                                onClick = {},
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = streakLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "$partnerRolePrefix: ${snapshot.partnerMood}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = stringResource(R.string.wear_mood_you_fmt, snapshot.myMood),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (activePartnerThinking.isNotBlank()) {
                                        Text(
                                            text = "💭 $activePartnerThinking · ${WearStateStore.formatThinkingRemaining(context, snapshot.thinkingExpiresAtMillis, nowMillis)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (activeMyThinking.isNotBlank()) {
                                        Text(
                                            text = "${stringResource(R.string.wear_thinking_you_title, activeMyThinking)} · ${WearStateStore.formatThinkingRemaining(context, snapshot.myThinkingExpiresAtMillis, nowMillis)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Text(
                                        text = stringResource(
                                            if (snapshot.myQuestionAnswered && snapshot.partnerQuestionAnswered) {
                                                R.string.wear_status_today_both
                                            } else {
                                                R.string.wear_status_today_waiting
                                            }
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.wear_weekly_goal_fmt,
                                            snapshot.weeklyGoalDone,
                                            snapshot.weeklyGoalTarget,
                                            snapshot.weeklyActiveDays
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (snapshot.windDownActive) {
                                        Text(
                                            text = stringResource(R.string.wear_wind_down_active),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Text(
                                        text = if (isOfflineOrUnsynced) {
                                            stringResource(R.string.wear_offline_notice)
                                        } else {
                                            stringResource(R.string.wear_last_sync_fmt, lastSyncText)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = onSendQuickAffection,
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(R.string.wear_shortcut_affection),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = onForceSync,
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(
                                        if (isSyncing) R.string.wear_shortcut_syncing
                                        else R.string.wear_shortcut_sync
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (!statusNote.isNullOrBlank()) {
                            item {
                                Text(
                                    text = statusNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    WearSection.DISTANCE -> {
                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_distance_header))
                            }
                        }

                        item {
                            Card(
                                onClick = {},
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = distanceLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.wear_distance_you_fmt,
                                            snapshot.selfCity.ifBlank { "GPS" },
                                            selfLocTimeText
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.wear_distance_partner_fmt,
                                            snapshot.partnerCity.ifBlank { "GPS" },
                                            partnerLocTimeText
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.wear_partner_status_age_fmt, statusFreshnessText),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        item {
                            val distHeartLabel = stringResource(R.string.wear_btn_distance_heartbeat)
                            Button(
                                onClick = { onSendQuickAction("heartbeat", "💓", distHeartLabel) },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(distHeartLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    WearSection.CHAT -> {
                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(stringResource(R.string.wear_chat_header))
                                    Text(
                                        text = snapshot.partnerPresenceLabel.ifBlank { stringResource(R.string.wear_connected_default) },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (recentMsgs.isEmpty()) {
                            item {
                                Card(
                                    onClick = {},
                                    transformation = SurfaceTransformation(transformationSpec),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .transformedHeight(this, transformationSpec)
                                ) {
                                    Text(
                                        text = stringResource(R.string.wear_chat_empty),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            recentMsgs.forEach { line ->
                                item {
                                    Card(
                                        onClick = {},
                                        transformation = SurfaceTransformation(transformationSpec),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .transformedHeight(this, transformationSpec)
                                    ) {
                                        Text(
                                            text = line,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_chat_quick_replies))
                            }
                        }

                        val replies = listOf(
                            "💖" to context.getString(R.string.wear_reply_love),
                            "🏃" to context.getString(R.string.wear_reply_onway),
                            "🥰" to context.getString(R.string.wear_reply_howareyou),
                            "🥺" to context.getString(R.string.wear_reply_missyou)
                        )
                        replies.forEach { (emoji, label) ->
                            item {
                                FilledTonalButton(
                                    onClick = { onSendQuickAction("reply", emoji, label) },
                                    transformation = SurfaceTransformation(transformationSpec),
                                    icon = { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = label) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .transformedHeight(this, transformationSpec)
                                ) {
                                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }

                        if (!statusNote.isNullOrBlank()) {
                            item {
                                Text(
                                    text = statusNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    WearSection.MOODS -> {
                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_moods_header))
                            }
                        }

                        item {
                            val hbLabel = stringResource(R.string.wear_mood_heartbeat_label)
                            Button(
                                onClick = { onSendQuickAction("heartbeat", "💓", hbLabel) },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("💓 $hbLabel", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            val hugLabel = stringResource(R.string.wear_mood_hug_label)
                            FilledTonalButton(
                                onClick = { onSendQuickAction("hug", "🫂", hugLabel) },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_mood_hug_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        WearQuickMoods.ALL.forEach { mood ->
                            item(key = "mood_${mood.id}") {
                                val label = stringResource(mood.labelResId)
                                val isSelected = WearQuickMoods.isSelectedMood(snapshot.myMood, mood.emoji)
                                val modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                                if (isSelected) {
                                    Button(
                                        onClick = { onSendQuickAction("mood", mood.emoji, label) },
                                        transformation = SurfaceTransformation(transformationSpec),
                                        modifier = modifier
                                    ) {
                                        Text("${mood.emoji} $label", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                } else {
                                    FilledTonalButton(
                                        onClick = { onSendQuickAction("mood", mood.emoji, label) },
                                        transformation = SurfaceTransformation(transformationSpec),
                                        modifier = modifier
                                    ) {
                                        Text("${mood.emoji} $label", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        if (!statusNote.isNullOrBlank()) {
                            item {
                                Text(
                                    text = statusNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    WearSection.DAILY_QUESTION -> {
                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_question_header))
                            }
                        }

                        item {
                            Card(
                                onClick = {},
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        text = snapshot.dailyQuestionText.ifBlank {
                                            stringResource(R.string.wear_question_sync_hint)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = streakLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(
                                            if (snapshot.myQuestionAnswered) R.string.wear_question_you_done
                                            else R.string.wear_question_you_pending
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (snapshot.myQuestionAnswered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = stringResource(
                                            if (snapshot.partnerQuestionAnswered) R.string.wear_question_partner_done
                                            else R.string.wear_question_partner_pending
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (snapshot.partnerQuestionAnswered) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (snapshot.wildcardAnsweredCount > 0) {
                                        Text(
                                            text = stringResource(
                                                R.string.wear_question_wildcard_fmt,
                                                snapshot.wildcardAnsweredCount
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        if (!snapshot.myQuestionAnswered) {
                            item {
                                Text(
                                    text = stringResource(R.string.wear_question_phone_prompt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    WearSection.SLEEP -> {
                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_sleep_header))
                            }
                        }

                        item {
                            Card(
                                onClick = {},
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = stringResource(
                                            R.string.wear_sleep_you_fmt,
                                            snapshot.mySleepSummary.ifBlank { stringResource(R.string.wear_sleep_none) }
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.wear_sleep_partner_fmt,
                                            snapshot.partnerSleepSummary.ifBlank { stringResource(R.string.wear_sleep_pending) }
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (snapshot.sleepSourceLabel.isNotBlank()) {
                                        Text(
                                            text = snapshot.sleepSourceLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (snapshot.windDownActive) {
                                        Text(
                                            text = stringResource(R.string.wear_wind_down_active),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            val goingLabel = stringResource(R.string.wear_sleep_going_label)
                            FilledTonalButton(
                                onClick = { onSendQuickAction("mood", "😴", goingLabel) },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_sleep_going_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            val wokeLabel = stringResource(R.string.wear_sleep_woke_label)
                            FilledTonalButton(
                                onClick = { onSendQuickAction("mood", "☀️", wokeLabel) },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(stringResource(R.string.wear_sleep_woke_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        if (!statusNote.isNullOrBlank()) {
                            item {
                                Text(
                                    text = statusNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    WearSection.LINK_STATUS -> {
                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 24.dp, start = 12.dp, end = 12.dp)
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = "Sala vinculada",
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }

                        item {
                            Card(
                                onClick = {},
                                transformation = SurfaceTransformation(transformationSpec),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (snapshot.isPairLinked) "Conectada por Data Layer" else "Sin vincular",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (snapshot.isPairLinked) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = snapshot.lastPairedCoupleId.ifBlank { "Abre Amor Diario en el móvil para sincronizar tu sala." },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (snapshot.isPairLinked) {
                                        Text(
                                            text = "Última sync: $lastSyncText",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = {
                                    WearHaptics.performHeartbeatPulse(context)
                                    linkLocalNote = "Sincronizando con el móvil…"
                                    onForceSync()
                                },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.Default.Sync, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = "Sincronizar con móvil",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (!linkLocalNote.isNullOrBlank()) {
                            item {
                                Text(
                                    text = linkLocalNote.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasLinkNotifPermission) {
                            item {
                                FilledTonalButton(
                                    onClick = {
                                        WearHaptics.performSoftTap(context)
                                        linkNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    transformation = SurfaceTransformation(transformationSpec),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp)
                                        .transformedHeight(this, transformationSpec)
                                ) {
                                    Text(
                                        text = stringResource(R.string.wear_link_notif_enable_btn),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (snapshot.isPairLinked) {
                            item {
                                FilledTonalButton(
                                    onClick = {
                                        WearHaptics.performSoftTap(context)
                                        WearStateStore.clearLocalPairLink(context)
                                        linkLocalNote = "Reloj desvinculado localmente."
                                    },
                                    transformation = SurfaceTransformation(transformationSpec),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp)
                                        .transformedHeight(this, transformationSpec)
                                ) {
                                    Text(
                                        text = "Desvincular reloj",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = {
                                    WearHaptics.performHeartbeatPulse(context)
                                    WearStateStore.deleteSummaryDataItem(context)
                                    WearStateStore.resetAllState(context)
                                    WearStateStore.sendActionToPhone(
                                        context = context,
                                        type = "reset_pairing",
                                        emojiOrValue = "",
                                        label = "Reiniciar desde reloj"
                                    ) { sent ->
                                        linkLocalNote = if (sent) {
                                            context.getString(R.string.wear_reset_pairing_done)
                                        } else {
                                            "Reloj reiniciado. Abre la app del teléfono para confirmar la desvinculación."
                                        }
                                    }
                                },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp)
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = stringResource(R.string.wear_reset_pairing_btn),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(28.dp))
                        }
                    }
                }
            }
        }
    }
    }
}
