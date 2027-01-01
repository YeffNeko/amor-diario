package com.example.amordiario.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush as UiBrush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleRecipeDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.CoupleWishlistItemDoc
import com.example.amordiario.data.FriendshipRequestDoc
import com.example.amordiario.data.GentleStreakSummary
import com.example.amordiario.data.LoveMessage
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.data.SharedStreakSummary
import com.example.amordiario.data.SleepRecordDoc
import com.example.amordiario.data.SpecialDateItem
import com.example.amordiario.data.ThinkingStatusLogic
import com.example.amordiario.data.ThinkingStatusState
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.data.WeeklyRhythmLogic
import com.example.amordiario.ui.components.AmorGlassCard
import com.example.amordiario.ui.components.BlindDailyQuestionCard
import com.example.amordiario.ui.components.NightWindDownBannerCard
import com.example.amordiario.ui.components.SleepSummaryBannerCard
import com.example.amordiario.ui.components.WeeklyGoalBannerCard
import com.example.amordiario.ui.components.WeeklyMomentsRecapDialog
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.components.amorControlShape
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.isLiquidGlassTheme
import com.example.amordiario.ui.components.liquidGlassSpecularBorder
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.LocalSoundManager
import com.example.amordiario.util.RealWeatherData
import kotlinx.coroutines.delay
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    currentUserId: String,
    profile: UserProfileDoc?,
    coupleRoom: CoupleRoomDoc?,
    coupleMembers: List<CoupleMemberStatusDoc>,
    memories: List<CoupleMemoryDoc>,
    recipes: List<CoupleRecipeDoc>,
    wishlistItems: List<CoupleWishlistItemDoc>,
    blindAnswers: List<BlindQuestionAnswerDoc>,
    incomingRequests: List<FriendshipRequestDoc>,
    featuredMessage: LoveMessage,
    distanceKm: Double?,
    myWeather: RealWeatherData?,
    partnerWeather: RealWeatherData?,
    latestNoteIt: CoupleMemoryDoc?,
    themePreset: AmorThemePreset,
    bondMode: BondMode = BondMode.COUPLE,
    isWideLayout: Boolean = false,
    isAccountLoading: Boolean = false,
    accountErrorMessage: String? = null,
    onOpenFriendRequests: () -> Unit,
    onToggleRelationshipMode: (String) -> Unit,
    onOpenCupidoAi: () -> Unit = {},
    onOpenMoviesAi: () -> Unit = {},
    onOpenNoteItStudio: () -> Unit,
    onOpenVideoCall: () -> Unit,
    onPinHomeWidget: () -> Unit,
    onRefreshWeather: () -> Unit,
    onLogDailyMood: (emoji: String, label: String, note: String?, timeSlot: String) -> Unit,
    onSendVirtualHug: () -> Unit,
    onNewSurpriseMessage: () -> Unit,
    varkaLastSwitchMs: Long = 0L,
    soundMuted: Boolean = false,
    onSendLetterToChat: (LoveMessage) -> Unit,
    onSaveLetterToJar: (LoveMessage) -> Unit,
    onSubmitBlindAnswer: (dayKey: String, questionId: String, questionText: String, answerText: String) -> Unit,
    onShareBlindToChat: (String) -> Unit,
    onNavigateToDistance: () -> Unit,
    onOpenHubTab: (tabIndex: Int) -> Unit,
    sleepLogs: List<SleepRecordDoc> = emptyList(),
    upcomingSpecialDates: List<SpecialDateItem> = emptyList(),
    gentleStreak: GentleStreakSummary? = null,
    sharedStreak: SharedStreakSummary? = null,
    friendCount: Int = 0,
    showQuickGuide: Boolean = false,
    onDismissQuickGuide: () -> Unit = {},
    onSelectQuickMood: (emoji: String, label: String) -> Unit = { _, _ -> },
    onOpenFriendsSpace: () -> Unit = {},
    onOpenSleepLogger: () -> Unit = {},
    autoSleepState: com.example.amordiario.data.AutoSleepTrackerState = com.example.amordiario.data.AutoSleepTrackerState(),
    onPublishThinkingStatus: (message: String, emoji: String, durationHours: Long) -> Unit = { _, _, _ -> },
    onClearThinkingStatus: () -> Unit = {},
    onReactToBlindAnswer: (dayKey: String, questionId: String, questionText: String, emoji: String, label: String) -> Unit = { _, _, _, _, _ -> },
    chatMessages: List<CoupleChatMessageDoc> = emptyList(),
    localWeekly3dScores: Pair<Int, Int> = 0 to 0,
    nightReminderEnabled: Boolean = true,
    healthConnectGranted: Boolean = false,
    snowEnabled: Boolean = true,
    quietModeEnabled: Boolean = false,
    cachedWeeklyGoalFallback: com.example.amordiario.data.WeeklyGoalSummary? = null,
    onWeeklyGoalComputed: (com.example.amordiario.data.WeeklyGoalSummary) -> Unit = {},
    onOpenChristmasTree: () -> Unit = {},
    onRequestCoupleResync: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val soundManager = LocalSoundManager.current
    val isFriends = bondMode == BondMode.FRIENDS
    val isPipBoy = themePreset == AmorThemePreset.FALLOUT_VAULT3
    val isPokedex = themePreset == AmorThemePreset.POKEDEX_TRAINER
    val isGlass = isLiquidGlassTheme()
    val myName = profile?.boyfriendName ?: stringResource(R.string.common_you)
    val partnerName = profile?.girlfriendNickname?.ifBlank { profile.girlfriendName }
        ?: stringResource(if (isFriends) R.string.common_best_friend else R.string.common_my_love)
    val partnerDisplay = profile?.girlfriendName
        ?: stringResource(if (isFriends) R.string.common_your_friend else R.string.common_my_love)
    val confirmedCoupleId = profile?.coupleId?.takeIf { it.isNotBlank() }
        ?: coupleRoom?.id?.takeIf { it.isNotBlank() }
        .orEmpty()
    val coupleLinkStatus = com.example.amordiario.ui.components.CoupleLinkStateResolver.resolve(
        confirmedCoupleId = confirmedCoupleId,
        partnerUid = profile?.partnerUid,
        roomMemberUids = coupleRoom?.memberUids.orEmpty(),
        hasOtherMemberDoc = coupleMembers.any { it.userId.isNotBlank() && it.userId != currentUserId },
        isAccountLoading = isAccountLoading,
        accountErrorMessage = accountErrorMessage,
        hasLoadedRoomDoc = coupleRoom != null
    )
    val isCoupleConfirmed = coupleLinkStatus == com.example.amordiario.ui.components.CoupleLinkUiStatus.CONNECTED
    val memberCount = if (isCoupleConfirmed) {
        maxOf(2, coupleRoom?.memberUids?.size ?: 2)
    } else {
        coupleRoom?.memberUids?.size ?: 1
    }

    var autoResyncFired by remember(currentUserId) { mutableStateOf(false) }
    LaunchedEffect(currentUserId, confirmedCoupleId, coupleRoom == null, profile == null, isAccountLoading) {
        val needsResync = currentUserId.isNotBlank() &&
            !isAccountLoading &&
            !autoResyncFired &&
            (profile == null || (confirmedCoupleId.isNotBlank() && coupleRoom == null))
        if (needsResync) {
            kotlinx.coroutines.delay(1_200L)
            if (profile == null || (confirmedCoupleId.isNotBlank() && coupleRoom == null)) {
                autoResyncFired = true
                onRequestCoupleResync()
            }
        }
    }

    val resolvedHandle = profile?.effectiveHandleDisplay().orEmpty().trim()
    val myHandle = when {
        resolvedHandle.isNotBlank() -> resolvedHandle
        isCoupleConfirmed -> "@${myName.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "conectado" }}"
        !accountErrorMessage.isNullOrBlank() -> stringResource(R.string.home_handle_retry)
        isAccountLoading && profile == null -> stringResource(R.string.settings_identity_syncing)
        else -> stringResource(R.string.home_handle_no_id)
    }

    val isNearbyMode = coupleRoom?.relationshipMode == "nearby"

    val effectiveAnniversaryMillis = remember(profile?.anniversaryMillis, coupleRoom?.createdAt) {
        profile?.anniversaryMillis
            ?: coupleRoom?.createdAt?.toDate()?.time
    }
    val daysTogether = remember(effectiveAnniversaryMillis) {
        val start = effectiveAnniversaryMillis ?: System.currentTimeMillis()
        com.example.amordiario.data.CalendarDateHelper.daysTogether(start).coerceAtLeast(1L)
    }
    val signedReunionDays = remember(coupleRoom?.reunionMillis, profile?.reunionMillis) {
        val target = coupleRoom?.reunionMillis ?: profile?.reunionMillis
        com.example.amordiario.data.CalendarDateHelper.signedDaysUntilReunion(target)
    }
    val daysToReunion = (signedReunionDays ?: 0L).coerceAtLeast(0L)

    val selfStatus = coupleMembers.firstOrNull { it.userId == currentUserId }
    val partnerStatus = coupleMembers.firstOrNull { it.userId != currentUserId }
    var openLetterModal by remember { mutableStateOf(false) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val partnerThinking = remember(memories, currentUserId, nowMillis) {
        ThinkingStatusLogic.resolveActiveThinkingStatus(
            memories = memories,
            excludeAuthorUid = currentUserId,
            nowMillis = nowMillis
        )
    }
    val myThinking = remember(memories, currentUserId, nowMillis) {
        ThinkingStatusLogic.resolveActiveThinkingStatus(
            memories = memories,
            targetAuthorUid = currentUserId,
            nowMillis = nowMillis
        )
    }
    var showThinkingDialog by remember { mutableStateOf(false) }
    var showWeeklyRecapDialog by remember { mutableStateOf(false) }
    var customThinkingNote by remember { mutableStateOf("") }
    var selectedThinkingHours by remember { mutableLongStateOf(ThinkingStatusLogic.DEFAULT_DURATION_HOURS) }

    val partnerUidResolved = partnerStatus?.userId ?: profile?.partnerUid.orEmpty()
    val weeklyRecap = remember(
        currentUserId,
        partnerUidResolved,
        myName,
        partnerName,
        blindAnswers,
        memories,
        chatMessages,
        sleepLogs,
        sharedStreak,
        localWeekly3dScores,
        cachedWeeklyGoalFallback,
        coupleMembers,
        nowMillis
    ) {
        WeeklyRhythmLogic.computeWeeklyRhythmRecap(
            myUid = currentUserId,
            partnerUid = partnerUidResolved,
            myName = myName,
            partnerName = partnerName,
            blindAnswers = blindAnswers,
            memories = memories,
            messages = chatMessages,
            sleepLogs = sleepLogs,
            sharedStreakDays = sharedStreak?.sharedDaysStreak ?: 0L,
            local3dMyScore = localWeekly3dScores.first,
            local3dPartnerScore = localWeekly3dScores.second,
            cachedGoalFallback = cachedWeeklyGoalFallback,
            memberMoodUpdatedAtMillis = coupleMembers.mapNotNull { it.updatedAt?.toDate()?.time },
            nowMillis = nowMillis
        )
    }

    LaunchedEffect(weeklyRecap.weeklyGoal) {
        if (weeklyRecap.weeklyGoal.totalProgress > 0) {
            onWeeklyGoalComputed(weeklyRecap.weeklyGoal)
        }
    }

    val windDownState = remember(
        nowMillis,
        autoSleepState.windowStartMinutes,
        autoSleepState.windowCustomized,
        autoSleepState.recentActivityMillis,
        nightReminderEnabled,
        sleepLogs,
        currentUserId,
        healthConnectGranted
    ) {
        WeeklyRhythmLogic.evaluateNightWindDown(
            nowMillis = nowMillis,
            windowStartMinutes = autoSleepState.windowStartMinutes,
            nightReminderEnabled = nightReminderEnabled,
            sleepLogs = sleepLogs,
            currentUserId = currentUserId,
            healthConnectGranted = healthConnectGranted,
            recentActivityMillis = autoSleepState.recentActivityMillis,
            windowCustomized = autoSleepState.windowCustomized
        )
    }

    val pendingRecipes = remember(recipes) { recipes.count { it.status != "completed" } }
    val pendingWishes = remember(wishlistItems) { wishlistItems.count { it.status != "completed" } }

    val pillShape = when {
        isPipBoy -> RoundedCornerShape(2.dp)
        isPokedex -> RoundedCornerShape(topStart = 12.dp, topEnd = 4.dp, bottomEnd = 12.dp, bottomStart = 4.dp)
        else -> RoundedCornerShape(topStart = 14.dp, topEnd = 4.dp, bottomEnd = 14.dp, bottomStart = 4.dp)
    }
    val headerPrimaryInk = MaterialTheme.colorScheme.onBackground
    val headerSubInk = when {
        isGlass -> MaterialTheme.colorScheme.onSurfaceVariant
        isPipBoy -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val heroCard: @Composable (Modifier) -> Unit = { cardModifier ->
        when {
            isPipBoy -> {
                // Sharp Phosphor CRT Telemetry HUD (zero character art, zero cute emojis)
                Card(
                    shape = RoundedCornerShape(4.dp),
                    colors = amorCardColors(Color(0xFF061309)),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = cardModifier
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "[ TELEMETRY // ${if (memberCount >= 2) "2/2 SYNC" else "SOLO_NODE"} ]",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                onClick = { onToggleRelationshipMode(if (isNearbyMode) "distance" else "nearby") },
                                shape = RoundedCornerShape(2.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)),
                                modifier = Modifier.testTag("home_relationship_mode_chip")
                            ) {
                                Text(
                                    text = if (isNearbyMode) "MODE:NEAR" else "MODE:DIST",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(2.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = if (isFriends) "DAYS_FRIEND_LOG" else "DAYS_LINKED_LOG",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = daysTogether.toString().padStart(3, '0'),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = when {
                                        isNearbyMode -> "WISHES: $pendingWishes"
                                        signedReunionDays == null -> "REUNION: —"
                                        signedReunionDays < 0L -> "REUNION: PAST"
                                        signedReunionDays == 0L -> "REUNION: TODAY"
                                        else -> "REUNION: ${signedReunionDays}D"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isNearbyMode) {
                                        "RECIPES: $pendingRecipes"
                                    } else {
                                        "DIST: ${distanceKm?.let { "${it.roundToInt()}KM" } ?: "GPS_WAIT"}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Surface(
                            onClick = onNavigateToDistance,
                            shape = RoundedCornerShape(2.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_distance_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "> ${partnerStatus?.let { "${it.displayName.uppercase()} :: ${it.moodLabel.uppercase()}" } ?: "AWAITING_PARTNER_SIGNAL"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = partnerStatus?.cityLabel?.uppercase() ?: "OPEN MAP // WEATHER TELEMETRY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val targetBattery = partnerStatus?.batteryPercent ?: selfStatus?.batteryPercent
                                if (targetBattery != null) {
                                    Surface(
                                        shape = RoundedCornerShape(2.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.testTag("home_battery_badge")
                                    ) {
                                        Text(
                                            text = "PWR ${targetBattery}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            isPokedex -> {
                // Pokédex Visor HUD Hero Card (Crimson + Electric Cyan scanner aesthetic)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = amorCardColors(Color(0xFF121926)),
                    border = BorderStroke(
                        1.6.dp,
                        UiBrush.linearGradient(listOf(Color(0xFFFF3B4E), Color(0xFF00E5FF)))
                    ),
                    modifier = cardModifier
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF00E5FF))
                                        .border(1.5.dp, Color.White, CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF3B4E))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFD447))
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "DEX // ${if (memberCount >= 2) "2/2 SYNC" else "FICHA"}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                                    color = Color(0xFF00E5FF),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                onClick = { onToggleRelationshipMode(if (isNearbyMode) "distance" else "nearby") },
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFF3B4E).copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, Color(0xFFFF3B4E)),
                                modifier = Modifier.testTag("home_relationship_mode_chip")
                            ) {
                                Text(
                                    text = stringResource(if (isNearbyMode) R.string.home_mode_nearby else R.string.home_mode_distance),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFDCE0),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0D1420))
                                .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = stringResource(
                                        when {
                                            isFriends && daysTogether == 1L -> R.string.home_day_friends
                                            isFriends -> R.string.home_days_friends
                                            daysTogether == 1L -> R.string.home_day_couple
                                            else -> R.string.home_days_couple
                                        }
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                                    color = Color(0xFFA9C3DE)
                                )
                                Text(
                                    text = daysTogether.toString().padStart(3, '0'),
                                    style = MaterialTheme.typography.displayMedium.copy(fontFamily = AmorDisplayLetterFont),
                                    color = Color(0xFF00E5FF),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = when {
                                        isNearbyMode -> stringResource(R.string.home_pokedex_wishes_fmt, pendingWishes)
                                        signedReunionDays == null -> "REENCUENTRO: —"
                                        signedReunionDays < 0L -> "REENCUENTRO: PASADA"
                                        signedReunionDays == 0L -> "REENCUENTRO: HOY"
                                        else -> stringResource(R.string.home_pokedex_reunion_fmt, daysToReunion)
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                                    color = Color(0xFFFFD447),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isNearbyMode) {
                                        stringResource(R.string.home_pokedex_recipes_fmt, pendingRecipes)
                                    } else {
                                        stringResource(
                                            R.string.home_pokedex_dist_fmt,
                                            distanceKm?.let { "${it.roundToInt()} km" } ?: "GPS"
                                        )
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                                    color = Color(0xFFFF3B4E),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            onClick = onNavigateToDistance,
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1A2436),
                            border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_distance_banner")
                        ) {
                            PartnerPulseRowContent(
                                partnerStatus = partnerStatus,
                                selfStatus = selfStatus,
                                bondMode = bondMode,
                                isFriends = isFriends,
                                pillShape = pillShape,
                                accentBadgeColor = Color(0xFF0F1724)
                            )
                        }
                    }
                }
            }

            isGlass -> {
                // Translucent Frosted iOS Liquid Glass Bento Showcase (aurora shines behind!)
                AmorGlassCard(
                    shape = RoundedCornerShape(28.dp),
                    modifier = cardModifier
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { onToggleRelationshipMode(if (isNearbyMode) "distance" else "nearby") },
                                shape = pillShape,
                                color = Color.White.copy(alpha = 0.65f),
                                border = liquidGlassSpecularBorder(0.95f),
                                modifier = Modifier.testTag("home_relationship_mode_chip")
                            ) {
                                Text(
                                    text = if (isNearbyMode) {
                                        "🏡 " + stringResource(R.string.home_mode_nearby)
                                    } else {
                                        "🌍 " + stringResource(R.string.home_mode_distance)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            Surface(
                                shape = pillShape,
                                color = Color.White.copy(alpha = 0.56f),
                                border = liquidGlassSpecularBorder(0.85f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (memberCount >= 2) Color(0xFF10B981) else MaterialTheme.colorScheme.primary)
                                    )
                                    Text(
                                        text = stringResource(
                                            if (memberCount >= 2) R.string.home_status_online_2_2 else R.string.home_status_private_room
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color.White.copy(alpha = 0.52f),
                                border = liquidGlassSpecularBorder(0.90f),
                                modifier = Modifier.weight(1.15f)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "$daysTogether",
                                        style = MaterialTheme.typography.displayMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(
                                            when {
                                                isFriends && daysTogether == 1L -> R.string.home_day_friends
                                                isFriends -> R.string.home_days_friends
                                                daysTogether == 1L -> R.string.home_day_couple
                                                else -> R.string.home_days_couple
                                            }
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlassMiniMetricTile(
                                    label = stringResource(if (isNearbyMode) R.string.home_metric_wishes else R.string.home_reunion_title),
                                    value = when {
                                        isNearbyMode -> "$pendingWishes"
                                        signedReunionDays == null -> "—"
                                        signedReunionDays < 0L -> "Pasada"
                                        signedReunionDays == 0L -> "¡Hoy!"
                                        else -> stringResource(R.string.home_days_long_fmt, daysToReunion)
                                    },
                                    accent = MaterialTheme.colorScheme.secondary
                                )
                                GlassMiniMetricTile(
                                    label = stringResource(if (isNearbyMode) R.string.home_metric_recipes else R.string.home_metric_distance),
                                    value = if (isNearbyMode) "$pendingRecipes" else (distanceKm?.let { "${it.roundToInt()} km" } ?: "GPS"),
                                    accent = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }

                        Surface(
                            onClick = onNavigateToDistance,
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.60f),
                            border = liquidGlassSpecularBorder(0.90f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_distance_banner")
                        ) {
                            PartnerPulseRowContent(
                                partnerStatus = partnerStatus,
                                selfStatus = selfStatus,
                                bondMode = bondMode,
                                isFriends = isFriends,
                                pillShape = pillShape,
                                accentBadgeColor = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            else -> {
                // Base / Pareja & Classic Themes: Warm Editorial Bento Card with subtle ambient glow
                AmorGlassCard(
                    shape = amorCardShape(),
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = cardModifier
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                UiBrush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.06f),
                                        Color.Transparent
                                    ),
                                    radius = 520f
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = pillShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (memberCount >= 2) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary)
                                        )
                                        Text(
                                            text = stringResource(
                                                if (memberCount >= 2) R.string.home_status_connected_2_2 else R.string.home_status_private_room
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { onToggleRelationshipMode(if (isNearbyMode) "distance" else "nearby") },
                                    shape = pillShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.80f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_relationship_mode_chip")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (isNearbyMode) {
                                                "🏡 " + stringResource(R.string.home_mode_nearby)
                                            } else {
                                                "🌍 " + stringResource(R.string.home_mode_distance)
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.12f)) {
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "$daysTogether",
                                            style = MaterialTheme.typography.displayLarge.copy(
                                                fontFamily = AmorDisplayLetterFont,
                                                letterSpacing = (-1.5).sp
                                            ),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .padding(bottom = 12.dp)
                                                .size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = stringResource(
                                            when {
                                                isFriends && daysTogether == 1L -> R.string.home_day_friends
                                                isFriends -> R.string.home_days_friends
                                                daysTogether == 1L -> R.string.home_day_couple
                                                else -> R.string.home_days_couple
                                            }
                                        ),
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                VerticalDivider(
                                    modifier = Modifier
                                        .height(64.dp)
                                        .padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = amorSubcardShape(),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = stringResource(if (isNearbyMode) R.string.home_metric_wishes else R.string.home_metric_reunion),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = when {
                                                    isNearbyMode -> "$pendingWishes"
                                                    signedReunionDays == null -> "—"
                                                    signedReunionDays < 0L -> "Pasada"
                                                    signedReunionDays == 0L -> "¡Hoy!"
                                                    else -> stringResource(R.string.home_days_short_fmt, daysToReunion)
                                                },
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmorMetaSnasmFont),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = amorSubcardShape(),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = stringResource(if (isNearbyMode) R.string.home_metric_recipes else R.string.home_metric_distance),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = if (isNearbyMode) "$pendingRecipes" else (distanceKm?.let { "${it.roundToInt()} km" } ?: "GPS"),
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmorMetaSnasmFont),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                onClick = onNavigateToDistance,
                                shape = amorSubcardShape(),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f),
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_distance_banner")
                            ) {
                                PartnerPulseRowContent(
                                    partnerStatus = partnerStatus,
                                    selfStatus = selfStatus,
                                    bondMode = bondMode,
                                    isFriends = isFriends,
                                    pillShape = pillShape,
                                    accentBadgeColor = MaterialTheme.colorScheme.surface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val quickActionRow: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!isNearbyMode) {
                BentoQuickActionTile(
                    icon = {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = if (isPipBoy) "[ ABRAZO ]" else stringResource(R.string.home_action_virtual_hug),
                    isGlass = isGlass,
                    isPipBoy = isPipBoy,
                    isPokedex = isPokedex,
                    onClick = onSendVirtualHug,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_virtual_hug_button")
                )
            } else {
                BentoQuickActionTile(
                    icon = {
                        Icon(
                            Icons.Default.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = if (isPipBoy) "[ LUGARES ]" else stringResource(R.string.home_action_places),
                    isGlass = isGlass,
                    isPipBoy = isPipBoy,
                    isPokedex = isPokedex,
                    onClick = onNavigateToDistance,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_nearby_places_button")
                )
            }

            BentoQuickActionTile(
                icon = {
                    Icon(
                        Icons.Default.Brush,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = if (isPipBoy) "[ NOTEIT ]" else stringResource(R.string.home_action_noteit),
                isGlass = isGlass,
                isPipBoy = isPipBoy,
                isPokedex = isPokedex,
                onClick = onOpenNoteItStudio,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_open_noteit_button")
            )

            BentoQuickActionTile(
                icon = {
                    Icon(
                        Icons.Default.Videocam,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = if (isPipBoy) "[ LLAMADA ]" else stringResource(R.string.home_action_call),
                isGlass = isGlass,
                isPipBoy = isPipBoy,
                isPokedex = isPokedex,
                onClick = onOpenVideoCall,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_video_call_button")
            )
        }
    }

    val quickMoodAndDatesStrip: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (upcomingSpecialDates.isNotEmpty() || gentleStreak != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (gentleStreak != null) {
                        Surface(
                            shape = pillShape,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
                            border = amorCardBorder(),
                            modifier = Modifier.testTag("home_gentle_streak_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = gentleStreak.headline,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "· ${gentleStreak.activeLast7Days}/7d",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    if (sharedStreak != null && sharedStreak.sharedDaysStreak > 0L) {
                        Surface(
                            shape = pillShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.82f),
                            border = amorCardBorder(),
                            modifier = Modifier.testTag("home_shared_streak_pill")
                        ) {
                            Text(
                                text = stringResource(R.string.home_shared_streak_fmt, sharedStreak.sharedDaysStreak),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    upcomingSpecialDates.take(3).forEach { dateItem ->
                        val countdown = when (dateItem.daysRemaining) {
                            0L -> stringResource(R.string.common_today_excl)
                            1L -> stringResource(R.string.home_countdown_tomorrow)
                            else -> stringResource(R.string.home_countdown_in_days_fmt, dateItem.daysRemaining)
                        }
                        Surface(
                            shape = pillShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = if (isGlass) 0.72f else 0.94f),
                            border = amorCardBorder(),
                            modifier = Modifier.testTag("home_special_date_${dateItem.id}")
                        ) {
                            Text(
                                text = "${dateItem.emoji} ${dateItem.label} · $countdown",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            ThinkingOfYouStatusCard(
                partnerName = partnerName,
                partnerThinking = partnerThinking,
                myThinking = myThinking,
                nowMillis = nowMillis,
                isGlass = isGlass,
                isPipBoy = isPipBoy,
                isPokedex = isPokedex,
                onOpenCustomDialog = {
                    soundManager?.play(AppSoundEffect.CARD_OPEN)
                    customThinkingNote = myThinking?.message.orEmpty()
                    showThinkingDialog = true
                },
                onQuickPublish = { msg, emoji ->
                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                    onPublishThinkingStatus(msg, emoji, ThinkingStatusLogic.DEFAULT_DURATION_HOURS)
                },
                onClearMyThinking = {
                    soundManager?.play(AppSoundEffect.TAP)
                    onClearThinkingStatus()
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoupleContentRepository.moodOptions.take(6).forEachIndexed { idx, mood ->
                    val isCurrent = selfStatus?.moodLabel.equals(mood.label, ignoreCase = true)
                    Surface(
                        onClick = { onSelectQuickMood(mood.emoji, mood.label) },
                        shape = pillShape,
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isGlass) 0.68f else 0.72f)
                        },
                        border = if (isCurrent) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            amorCardBorder()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_quick_mood_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(mood.emoji, fontSize = 15.sp)
                            Text(
                                text = mood.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Daily quick mood note synced in real time (couples/{id}/members/{uid}.moodNote)
            var moodNoteDraft by remember(selfStatus?.moodNote) {
                mutableStateOf(selfStatus?.moodNote.orEmpty())
            }
            val currentMoodEmoji = selfStatus?.moodEmoji?.takeIf { it.isNotBlank() } ?: "🥰"
            val currentMoodLabel = selfStatus?.moodLabel?.takeIf { it.isNotBlank() } ?: "Feliz"
            val slotHour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
            val currentSlot = when {
                slotHour < 12 -> "Mañana"
                slotHour < 19 -> "Tarde"
                else -> "Noche"
            }

            Surface(
                shape = amorCardShape(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = if (isGlass) 0.72f else 0.96f),
                border = amorCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nota rápida diaria",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$currentMoodEmoji $currentSlot",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (!partnerStatus?.moodNote.isNullOrBlank()) {
                        Surface(
                            shape = amorSubcardShape(),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${partnerStatus?.moodEmoji ?: "💌"} ${partnerStatus?.displayName ?: "Tu pareja"}: \"${partnerStatus?.moodNote}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isGlass) 0.52f else 0.60f),
                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            androidx.compose.foundation.text.BasicTextField(
                                value = moodNoteDraft,
                                onValueChange = { if (it.length <= 160) moodNoteDraft = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp)
                                    .testTag("home_mood_note_input"),
                                decorationBox = { innerTextField ->
                                    if (moodNoteDraft.isEmpty()) {
                                        Text(
                                            text = "¿Cómo te sientes hoy?",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }
                        Surface(
                            onClick = {
                                soundManager?.play(AppSoundEffect.SUCCESS)
                                onLogDailyMood(
                                    currentMoodEmoji,
                                    currentMoodLabel,
                                    moodNoteDraft.trim().ifBlank { null },
                                    currentSlot
                                )
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_mood_note_save_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Guardar nota diaria",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val myLatestSleep = remember(sleepLogs, currentUserId) {
        sleepLogs.firstOrNull { it.userId == currentUserId }
    }
    val partnerLatestSleep = remember(sleepLogs, currentUserId) {
        sleepLogs.firstOrNull { it.userId != currentUserId }
    }

    val wellnessAndFriendsRow: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            NightWindDownBannerCard(
                windDownState = windDownState,
                onOpenSleepLogger = onOpenSleepLogger
            )

            WeeklyGoalBannerCard(
                goal = weeklyRecap.weeklyGoal,
                myName = myName,
                partnerName = partnerName,
                activeDaysCount = weeklyRecap.activeDaysCount,
                onOpenRecap = { showWeeklyRecapDialog = true },
                onOpenCapsules = { onOpenHubTab(7) }
            )

            SleepSummaryBannerCard(
                myLatestSleep = myLatestSleep,
                partnerLatestSleep = partnerLatestSleep,
                myName = myName,
                partnerName = partnerName,
                isFriendsMode = isFriends,
                onOpenSleepLogger = onOpenSleepLogger,
                autoSleepEnabled = autoSleepState.enabled,
                lastAutoSummary = autoSleepState.lastDetectedSummary
            )

            AmorGlassCard(
                shape = amorCardShape(),
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = stringResource(R.string.friends_space_title),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.friends_space_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (friendCount > 0) {
                                    stringResource(R.string.home_friends_count_fmt, friendCount)
                                } else {
                                    stringResource(R.string.home_friends_empty_sub)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenFriendsSpace,
                        shape = amorControlShape(),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_open_friends_space_button")
                    ) {
                        Text(stringResource(R.string.home_btn_open))
                    }
                }
            }
        }
    }

    val summaryAndHubCard: @Composable (Modifier) -> Unit = { cardMod ->
        val weatherFallback = stringResource(R.string.home_weather_fallback)
        AmorGlassCard(
            shape = amorCardShape(),
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = cardMod.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPipBoy) "SYSTEM // HUB_ACCESS" else stringResource(R.string.home_hub_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatCompactWeatherLine(myWeather, partnerWeather, myName, partnerName, weatherFallback),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onRefreshWeather,
                        modifier = Modifier.testTag("refresh_real_weather_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.home_weather_refresh_desc),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                val petComputed = remember(coupleRoom, daysTogether) {
                    PetLifecycleHelper.compute(coupleRoom, daysTogether)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeHubShortcutTile(
                        icon = { Icon(Icons.Default.Pets, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) },
                        title = if (isPipBoy) "PET_UNIT" else stringResource(R.string.home_shortcut_pet),
                        subtitle = stringResource(
                            R.string.home_pet_level_fmt,
                            petComputed.species.emoji,
                            petComputed.petName,
                            petComputed.level
                        ),
                        onClick = { onOpenHubTab(1) },
                        isGlass = isGlass,
                        isPipBoy = isPipBoy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_open_pet_button")
                    )
                    HomeHubShortcutTile(
                        icon = { Icon(Icons.Default.Mail, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) },
                        title = if (isPipBoy) "DAILY_LOG" else stringResource(
                            if (isFriends) R.string.home_shortcut_daily_note else R.string.home_shortcut_daily_letter
                        ),
                        subtitle = featuredMessage.title,
                        onClick = {
                            soundManager?.play(AppSoundEffect.CARD_OPEN)
                            openLetterModal = true
                        },
                        isGlass = isGlass,
                        isPipBoy = isPipBoy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_read_letter_button")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeHubShortcutTile(
                        icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary) },
                        title = if (isPipBoy) "RECIPES" else stringResource(R.string.home_shortcut_recipes),
                        subtitle = stringResource(R.string.home_pending_fmt, pendingRecipes),
                        onClick = { onOpenHubTab(2) },
                        isGlass = isGlass,
                        isPipBoy = isPipBoy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_open_recipes_button")
                    )
                    HomeHubShortcutTile(
                        icon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.tertiary) },
                        title = if (isPipBoy) "WISH_LIST" else stringResource(R.string.home_shortcut_wishes),
                        subtitle = stringResource(R.string.home_wishes_count_fmt, pendingWishes),
                        onClick = { onOpenHubTab(3) },
                        isGlass = isGlass,
                        isPipBoy = isPipBoy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_open_wishlist_button")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenHubTab(6) },
                        shape = amorControlShape(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("home_whispers_button")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPipBoy) "AUDIO" else stringResource(R.string.home_shortcut_whispers), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onPinHomeWidget,
                        shape = amorControlShape(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("home_pin_widget_button")
                    ) {
                        Icon(Icons.Default.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPipBoy) "WIDGETS" else stringResource(R.string.home_shortcut_widgets), maxLines = 1)
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideLayout) 1040.dp else 640.dp),
            contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Clean 2-Row Theme-Distinct Header Bar (prevents title/username/handle clipping & overlap)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Brand Logo Emblem
                            val emblemShape = when {
                                isPipBoy -> RoundedCornerShape(6.dp)
                                isPokedex -> RoundedCornerShape(12.dp)
                                else -> RoundedCornerShape(14.dp)
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(emblemShape)
                                    .background(
                                        when {
                                            isGlass -> Color.White.copy(alpha = 0.28f)
                                            isPipBoy -> Color(0xFF0A2410)
                                            isPokedex -> Color(0xFF141D2D)
                                            else -> Color(0xFF141126)
                                        }
                                    )
                                    .border(
                                        border = when {
                                            isGlass -> BorderStroke(1.2.dp, Color.White.copy(alpha = 0.85f))
                                            isPipBoy -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                            isPokedex -> BorderStroke(
                                                1.4.dp,
                                                UiBrush.linearGradient(listOf(Color(0xFFFF3B4E), Color(0xFF00E5FF)))
                                            )
                                            else -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                        },
                                        shape = emblemShape
                                    )
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_logo),
                                    contentDescription = stringResource(R.string.app_name),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(if (isPipBoy) RoundedCornerShape(5.dp) else if (isPokedex) RoundedCornerShape(10.dp) else RoundedCornerShape(13.dp))
                                )
                            }

                            Text(
                                text = when {
                                    isPipBoy -> "AMOR DIARIO // HUD"
                                    isPokedex -> "Amor Diario · DEX"
                                    else -> stringResource(R.string.app_name)
                                },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = AmorDisplayLetterFont,
                                    fontSize = 21.sp
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = headerPrimaryInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = pillShape,
                                color = when {
                                    isGlass -> Color.White.copy(alpha = 0.24f)
                                    isPipBoy -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    isPokedex -> Color(0xFFFF3B4E).copy(alpha = 0.22f)
                                    else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.82f)
                                },
                                border = when {
                                    isGlass -> BorderStroke(0.9.dp, Color.White.copy(alpha = 0.65f))
                                    isPipBoy -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                                    isPokedex -> BorderStroke(1.dp, Color(0xFFFF3B4E).copy(alpha = 0.85f))
                                    else -> null
                                }
                            ) {
                                val bondChipLabel = stringResource(
                                    if (bondMode == BondMode.FRIENDS) R.string.home_bond_friends_chip else R.string.home_bond_couple_chip
                                )
                                Text(
                                    text = if (isPipBoy) bondMode.key.uppercase() else "${bondMode.emoji} $bondChipLabel",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isGlass -> Color.White
                                        isPipBoy -> MaterialTheme.colorScheme.primary
                                        isPokedex -> Color(0xFFFFDCE0)
                                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                onClick = onOpenFriendRequests,
                                shape = if (isPipBoy) RoundedCornerShape(4.dp) else if (isPokedex) RoundedCornerShape(12.dp) else CircleShape,
                                color = when {
                                    isGlass -> Color.White.copy(alpha = 0.30f)
                                    isPipBoy -> Color(0xFF081B0D)
                                    isPokedex -> Color(0xFF141D2D)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = when {
                                    isGlass -> BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
                                    isPipBoy -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                    isPokedex -> BorderStroke(1.2.dp, Color(0xFF00E5FF))
                                    else -> BorderStroke(0.85.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_link_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    BadgedBox(
                                        badge = {
                                            if (incomingRequests.isNotEmpty()) {
                                                Badge { Text("${incomingRequests.size}") }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.PersonAdd,
                                            contentDescription = stringResource(R.string.home_requests_desc),
                                            tint = when {
                                                isGlass -> Color.White
                                                isPokedex -> Color(0xFF00E5FF)
                                                else -> MaterialTheme.colorScheme.primary
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val hourOfDay = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
                    val timeGreeting = when {
                        hourOfDay < 12 -> "Buenos días"
                        hourOfDay < 19 -> "Buenas tardes"
                        else -> "Buenas noches"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            if (!isPipBoy && !isPokedex) {
                                Text(
                                    text = "$timeGreeting, $myName",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (isPipBoy) "${myName.uppercase()} <> ${partnerDisplay.uppercase()}" else "$myName & $partnerDisplay",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = headerSubInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = pillShape,
                            color = when {
                                isGlass -> Color.White.copy(alpha = 0.26f)
                                isPipBoy -> Color(0xFF07160B)
                                isPokedex -> Color(0xFF141D2D)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = when {
                                isGlass -> BorderStroke(1.dp, Color.White.copy(alpha = 0.72f))
                                isPipBoy -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                                isPokedex -> BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.75f))
                                else -> BorderStroke(0.85.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            }
                        ) {
                            Text(
                                text = myHandle,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                fontWeight = FontWeight.SemiBold,
                                color = when {
                                    isGlass -> Color.White
                                    isPokedex -> Color(0xFF00E5FF)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .widthIn(max = 190.dp)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // 1.5 Non-intrusive Quick Guide Banner (dismissible per user)
            if (showQuickGuide) {
                item(key = "home_quick_guide") {
                    AmorGlassCard(
                        shape = amorCardShape(),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (isGlass) 0.58f else 0.72f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_quick_guide_banner")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isPipBoy) "QUICK_GUIDE // TIPS" else stringResource(R.string.home_quick_guide_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = onDismissQuickGuide,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("home_quick_guide_close_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.home_quick_guide_close_desc),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = stringResource(R.string.home_quick_guide_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenHubTab(1) },
                                    shape = amorControlShape(),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_quick_guide_pet_button")
                                ) {
                                    Icon(Icons.Default.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.home_quick_guide_pet_btn),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = onDismissQuickGuide,
                                    shape = amorControlShape(),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_quick_guide_dismiss_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_quick_guide_ok_btn),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Release 9.2 CoupleLinkBanner92: shown strictly when unlinked or requests waiting
            if (incomingRequests.isNotEmpty() || coupleLinkStatus != com.example.amordiario.ui.components.CoupleLinkUiStatus.HYDRATING) {
                item {
                    com.example.amordiario.ui.components.CoupleLinkBanner92(
                        status = coupleLinkStatus,
                        bondMode = bondMode,
                        isPipBoy = isPipBoy,
                        partnerName = partnerName,
                        myHandle = myHandle,
                        incomingRequests = incomingRequests,
                        onOpenFriendRequests = onOpenFriendRequests
                    )
                }
            }

            // 3. Hero Card + Quick Strip + Today Focus
            if (isWideLayout) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            heroCard(Modifier.fillMaxWidth())
                            quickActionRow()
                            quickMoodAndDatesStrip()
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BlindDailyQuestionCard(
                                currentUserId = currentUserId,
                                myName = myName,
                                partnerName = partnerName,
                                blindAnswers = blindAnswers,
                                memories = memories,
                                onSubmitAnswer = onSubmitBlindAnswer,
                                onShareUnlockedToChat = onShareBlindToChat,
                                onReactToAnswer = onReactToBlindAnswer,
                                modifier = Modifier.fillMaxWidth()
                            )
                            wellnessAndFriendsRow()
                            summaryAndHubCard(Modifier.fillMaxWidth())
                        }
                    }
                }
            } else {
                item { heroCard(Modifier.fillMaxWidth()) }
                item { quickActionRow() }
                item { quickMoodAndDatesStrip() }
                item {
                    BlindDailyQuestionCard(
                        currentUserId = currentUserId,
                        myName = myName,
                        partnerName = partnerName,
                        blindAnswers = blindAnswers,
                        memories = memories,
                        onSubmitAnswer = onSubmitBlindAnswer,
                        onShareUnlockedToChat = onShareBlindToChat,
                        onReactToAnswer = onReactToBlindAnswer
                    )
                }
                item { wellnessAndFriendsRow() }
                item { summaryAndHubCard(Modifier.fillMaxWidth()) }
            }

            // Bottom breathing space above floating Varka pill
            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (openLetterModal) {
        val context = LocalContext.current
        var modalNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
        var isSpeakingVarka by remember { mutableStateOf(false) }
        var ttsReady by remember { mutableStateOf(false) }
        val varkaTts = remember(context) {
            var engine: TextToSpeech? = null
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    runCatching { engine?.language = Locale("es", "MX") }
                    ttsReady = true
                }
            }
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    isSpeakingVarka = true
                }
                override fun onDone(utteranceId: String?) {
                    isSpeakingVarka = false
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    isSpeakingVarka = false
                }
            })
            engine
        }
        DisposableEffect(Unit) {
            onDispose {
                runCatching {
                    varkaTts.stop()
                    varkaTts.shutdown()
                }
            }
        }
        LaunchedEffect(soundMuted) {
            if (soundMuted && isSpeakingVarka) {
                runCatching { varkaTts.stop() }
                isSpeakingVarka = false
            }
        }
        LaunchedEffect(openLetterModal) {
            while (true) {
                modalNowMs = System.currentTimeMillis()
                delay(1000L)
            }
        }

        val cleanBody = remember(featuredMessage.text, partnerName, myName) {
            CoupleContentRepository.formatLoveText(featuredMessage.text, partnerName, myName)
                .replace("**", "")
                .trim()
        }
        val formattedSign = remember(featuredMessage.signOff, partnerName, myName) {
            CoupleContentRepository.formatLoveText(featuredMessage.signOff, partnerName, myName)
                .replace("**", "")
                .trim()
        }
        val speechResIds = remember {
            listOf(
                R.string.varka_speech_0,
                R.string.varka_speech_1,
                R.string.varka_speech_2,
                R.string.varka_speech_3,
                R.string.varka_speech_4,
                R.string.varka_speech_5,
                R.string.varka_speech_6,
                R.string.varka_speech_7
            )
        }
        val speechIdx = remember(featuredMessage.id) {
            ((featuredMessage.id.hashCode() and 0x7fffffff) % speechResIds.size)
        }
        val varkaSpeechLine = stringResource(speechResIds[speechIdx])

        val fiveHourMs = 5L * 60L * 60L * 1000L
        val nextRotateInMs = fiveHourMs - (modalNowMs % fiveHourMs)
        val rotateHours = nextRotateInMs / 3_600_000L
        val rotateMins = (nextRotateInMs % 3_600_000L) / 60_000L

        val cooldownRemainingMs = (8_000L - (modalNowMs - varkaLastSwitchMs)).coerceAtLeast(0L)
        val cooldownSec = ((cooldownRemainingMs + 999L) / 1000L).toInt()
        val isSwitchCooldown = cooldownRemainingMs > 0L

        AlertDialog(
            onDismissRequest = {
                soundManager?.play(AppSoundEffect.TAP)
                runCatching { varkaTts.stop() }
                isSpeakingVarka = false
                openLetterModal = false
            },
            shape = amorCardShape(),
            icon = { Text(featuredMessage.emoji, fontSize = 32.sp) },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        featuredMessage.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmorDisplayLetterFont),
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = stringResource(R.string.varka_next_rotation_fmt, rotateHours.toInt(), rotateMins.toInt()),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = "“$varkaSpeechLine”",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AmorMetaSnasmFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    Text(
                        cleanBody,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = AmorDisplayLetterFont)
                    )
                    Text(
                        text = formattedSign,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = {
                            if (soundMuted) {
                                soundManager?.play(AppSoundEffect.TAP)
                                return@OutlinedButton
                            }
                            if (isSpeakingVarka) {
                                runCatching { varkaTts.stop() }
                                isSpeakingVarka = false
                            } else if (ttsReady) {
                                soundManager?.play(AppSoundEffect.TAP)
                                val spoken = "$varkaSpeechLine. $cleanBody"
                                runCatching {
                                    varkaTts.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, "varka_${featuredMessage.id}")
                                }
                            }
                        },
                        enabled = !soundMuted && ttsReady,
                        shape = amorControlShape(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("letter_modal_tts_button")
                    ) {
                        Icon(
                            imageVector = when {
                                soundMuted -> Icons.AutoMirrored.Filled.VolumeOff
                                isSpeakingVarka -> Icons.Default.Stop
                                else -> Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                when {
                                    soundMuted -> R.string.varka_tts_muted
                                    isSpeakingVarka -> R.string.varka_tts_stop
                                    else -> R.string.varka_tts_listen
                                }
                            ),
                            fontFamily = AmorMetaSnasmFont,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            runCatching { varkaTts.stop() }
                            isSpeakingVarka = false
                            onSendLetterToChat(featuredMessage)
                            openLetterModal = false
                        },
                        shape = amorControlShape(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("letter_modal_send_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.home_letter_send_chat),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                runCatching { varkaTts.stop() }
                                isSpeakingVarka = false
                                onNewSurpriseMessage()
                            },
                            enabled = !isSwitchCooldown,
                            shape = amorControlShape(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .heightIn(min = 48.dp)
                                .testTag("letter_modal_another_button")
                        ) {
                            Text(
                                text = if (isSwitchCooldown) {
                                    stringResource(R.string.varka_cooldown_fmt, cooldownSec)
                                } else {
                                    stringResource(R.string.home_letter_another)
                                },
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching { varkaTts.stop() }
                                isSpeakingVarka = false
                                onSaveLetterToJar(featuredMessage)
                                openLetterModal = false
                            },
                            shape = amorControlShape(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .heightIn(min = 48.dp)
                                .testTag("letter_modal_save_jar_button")
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.home_letter_to_jar), fontFamily = AmorMetaSnasmFont, maxLines = 1, softWrap = false)
                        }
                        TextButton(
                            onClick = {
                                soundManager?.play(AppSoundEffect.TAP)
                                runCatching { varkaTts.stop() }
                                isSpeakingVarka = false
                                openLetterModal = false
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("letter_modal_close_button")
                        ) {
                            Text(stringResource(R.string.varka_dialog_close), fontFamily = AmorMetaSnasmFont, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        )
    }

    if (showThinkingDialog) {
        AlertDialog(
            onDismissRequest = {
                soundManager?.play(AppSoundEffect.TAP)
                showThinkingDialog = false
            },
            shape = amorCardShape(),
            title = {
                Text(
                    text = stringResource(R.string.thinking_dialog_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmorDisplayLetterFont),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = customThinkingNote,
                        onValueChange = { customThinkingNote = it.take(140) },
                        label = { Text(stringResource(R.string.thinking_dialog_input_label)) },
                        singleLine = true,
                        shape = amorControlShape(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_thinking_dialog_input")
                    )
                    Text(
                        text = stringResource(R.string.thinking_dialog_duration_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThinkingStatusLogic.durationOptionsHours.forEach { hours ->
                            val selected = selectedThinkingHours == hours
                            Surface(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                    selectedThinkingHours = hours
                                },
                                shape = amorControlShape(),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                },
                                border = if (selected) {
                                    BorderStroke(1.3.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    amorCardBorder()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("home_thinking_duration_${hours}h")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stringResource(R.string.thinking_duration_hours_fmt, hours),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                val defaultMiss = stringResource(R.string.thinking_preset_miss)
                Button(
                    onClick = {
                        val finalMsg = customThinkingNote.trim().ifBlank { defaultMiss }
                        soundManager?.play(AppSoundEffect.SUCCESS)
                        onPublishThinkingStatus(finalMsg, "💭", selectedThinkingHours)
                        showThinkingDialog = false
                    },
                    shape = amorControlShape(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_thinking_dialog_submit")
                ) {
                    Text(stringResource(R.string.thinking_dialog_send_btn), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        soundManager?.play(AppSoundEffect.TAP)
                        showThinkingDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    if (showWeeklyRecapDialog) {
        WeeklyMomentsRecapDialog(
            recap = weeklyRecap,
            myName = myName,
            partnerName = partnerName,
            onOpenCapsules = { onOpenHubTab(7) },
            onDismiss = { showWeeklyRecapDialog = false }
        )
    }
}

@Composable
private fun ThinkingOfYouStatusCard(
    partnerName: String,
    partnerThinking: ThinkingStatusState?,
    myThinking: ThinkingStatusState?,
    nowMillis: Long,
    isGlass: Boolean,
    isPipBoy: Boolean,
    isPokedex: Boolean,
    onOpenCustomDialog: () -> Unit,
    onQuickPublish: (message: String, emoji: String) -> Unit,
    onClearMyThinking: () -> Unit
) {
    @Composable
    fun formatExpiry(state: ThinkingStatusState): String {
        val (hrs, mins) = state.remainingHoursAndMinutes(nowMillis)
        return if (hrs > 0L) {
            stringResource(R.string.thinking_expires_hm_fmt, hrs, mins)
        } else {
            stringResource(R.string.thinking_expires_m_fmt, mins.coerceAtLeast(1L))
        }
    }

    AmorGlassCard(
        shape = amorCardShape(),
        containerColor = if (isGlass) {
            Color.White.copy(alpha = 0.56f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_thinking_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isPipBoy) "TEMP_SIGNAL // THINKING_OF_YOU"
                        else if (isPokedex) "DEX // PENSANDO EN TI 💭"
                        else stringResource(R.string.thinking_card_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.thinking_card_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenCustomDialog,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_thinking_open_dialog_btn")
                ) {
                    Text(
                        text = stringResource(R.string.thinking_card_action_open),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }

            if (partnerThinking != null) {
                Surface(
                    shape = amorSubcardShape(),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    border = amorCardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_partner_thinking_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.thinking_partner_badge_fmt,
                                partnerName,
                                partnerThinking.emoji,
                                partnerThinking.message
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatExpiry(partnerThinking),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (myThinking != null) {
                Surface(
                    shape = amorSubcardShape(),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = amorCardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_self_thinking_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, top = 6.dp, end = 6.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    R.string.thinking_self_badge_fmt,
                                    myThinking.emoji,
                                    myThinking.message
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatExpiry(myThinking),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        TextButton(
                            onClick = onClearMyThinking,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_thinking_clear_btn")
                        ) {
                            Text(stringResource(R.string.thinking_clear_btn))
                        }
                    }
                }
            } else if (partnerThinking == null) {
                Text(
                    text = stringResource(R.string.thinking_empty_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThinkingStatusLogic.presets.forEach { preset ->
                    val label = when (preset.key) {
                        "miss" -> stringResource(R.string.thinking_preset_miss)
                        "busy" -> stringResource(R.string.thinking_preset_busy)
                        "hug" -> stringResource(R.string.thinking_preset_hug)
                        else -> stringResource(R.string.thinking_preset_soon)
                    }
                    Surface(
                        onClick = { onQuickPublish(label, preset.emoji) },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        border = amorCardBorder(),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_thinking_preset_${preset.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(preset.emoji)
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassMiniMetricTile(
    label: String,
    value: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.50f),
        border = liquidGlassSpecularBorder(0.85f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}

@Composable
private fun PartnerPulseRowContent(
    partnerStatus: CoupleMemberStatusDoc?,
    selfStatus: CoupleMemberStatusDoc?,
    bondMode: BondMode,
    isFriends: Boolean,
    pillShape: androidx.compose.ui.graphics.Shape,
    accentBadgeColor: Color
) {
    Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentBadgeColor.copy(alpha = 0.90f))
                    .border(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), CircleShape)
            ) {
                Text(partnerStatus?.moodEmoji ?: bondMode.emoji, fontSize = 19.sp)
            }
            Column {
                Text(
                    text = partnerStatus?.let { "${it.displayName}: ${it.moodLabel}" }
                        ?: stringResource(
                            if (isFriends) R.string.home_partner_mood_friends else R.string.home_partner_mood_couple
                        ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = partnerStatus?.moodNote?.takeIf { it.isNotBlank() }?.let { "“$it”" }
                        ?: partnerStatus?.cityLabel
                        ?: stringResource(R.string.home_tap_map_weather),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val targetBattery = partnerStatus?.batteryPercent ?: selfStatus?.batteryPercent
        val targetCharging = if (partnerStatus?.batteryPercent != null) {
            partnerStatus.charging == true
        } else {
            selfStatus?.charging == true
        }
        if (targetBattery != null) {
            Surface(
                shape = pillShape,
                color = accentBadgeColor,
                modifier = Modifier.testTag("home_battery_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (targetCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                        contentDescription = stringResource(R.string.home_battery_desc),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${targetBattery}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoQuickActionTile(
    icon: @Composable () -> Unit,
    label: String,
    isGlass: Boolean,
    isPipBoy: Boolean,
    isPokedex: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileShape = when {
        isPipBoy -> RoundedCornerShape(4.dp)
        isPokedex -> RoundedCornerShape(14.dp)
        isGlass -> RoundedCornerShape(22.dp)
        else -> RoundedCornerShape(20.dp)
    }
    Surface(
        onClick = onClick,
        shape = tileShape,
        color = when {
            isGlass -> Color.White.copy(alpha = 0.60f)
            isPipBoy -> Color(0xFF06150A)
            isPokedex -> Color(0xFF131B29)
            else -> MaterialTheme.colorScheme.surface
        },
        border = when {
            isGlass -> liquidGlassSpecularBorder(0.92f)
            isPipBoy -> BorderStroke(1.3.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.85f))
            isPokedex -> BorderStroke(
                1.2.dp,
                UiBrush.linearGradient(listOf(Color(0xFFFF3B4E), Color(0xFF00E5FF)))
            )
            else -> BorderStroke(0.85.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        },
        modifier = modifier.heightIn(min = 72.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!isPipBoy) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isGlass -> Color.White.copy(alpha = 0.72f)
                                isPokedex -> Color(0xFF1E2A3E)
                                else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            }
                        )
                ) {
                    icon()
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                fontWeight = FontWeight.Bold,
                color = if (isPipBoy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeHubShortcutTile(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isGlass: Boolean,
    isPipBoy: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = amorSubcardShape(),
        color = when {
            isGlass -> Color.White.copy(alpha = 0.52f)
            isPipBoy -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.60f)
        },
        border = amorCardBorder(),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isGlass -> Color.White.copy(alpha = 0.72f)
                            isPipBoy -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        }
                    )
            ) {
                icon()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun formatCompactWeatherLine(
    myWeather: RealWeatherData?,
    partnerWeather: RealWeatherData?,
    myName: String,
    partnerName: String,
    fallbackText: String
): String {
    val myPart = myWeather?.let { "${it.weatherEmoji} $myName ${it.temperatureC.roundToInt()}°C" }
    val partnerPart = partnerWeather?.let { "${it.weatherEmoji} $partnerName ${it.temperatureC.roundToInt()}°C" }
    return when {
        myPart != null && partnerPart != null -> "$myPart · $partnerPart"
        partnerPart != null -> "$partnerPart (${partnerWeather.cityLabel})"
        myPart != null -> "$myPart (${myWeather.cityLabel})"
        else -> fallbackText
    }
}
