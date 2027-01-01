package com.example.amordiario.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.amordiario.ai.CupidoAiMode
import com.example.amordiario.ai.CupidoAiService
import com.example.amordiario.ai.GoogleMapsDiscoveryResult
import com.example.amordiario.ai.GroundedMapPlace
import com.example.amordiario.auth.AuthSessionState
import com.example.amordiario.auth.authSessionFlow
import com.example.amordiario.call.ActiveCallForegroundService
import com.example.amordiario.call.CallAudioManagerController
import com.example.amordiario.call.CallServiceActionBus
import com.example.amordiario.call.CallSessionUiState
import com.example.amordiario.call.CallStatus
import com.example.amordiario.call.CallToneAndVibrationController
import com.example.amordiario.call.CallType
import com.example.amordiario.call.CoupleCallDoc
import com.example.amordiario.call.WebRtcCallEngine
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.AppFontPreset
import com.example.amordiario.data.AppLanguage
import com.example.amordiario.data.AutoSleepTrackerState
import org.webrtc.SurfaceViewRenderer
import java.util.Locale
import com.example.amordiario.R
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.BondModeHelper
import com.example.amordiario.data.ChristmasGiftItem
import com.example.amordiario.data.ChristmasLogic
import com.example.amordiario.data.ChristmasTreeConfig
import com.example.amordiario.data.ColorAccentPreset
import android.content.res.Configuration
import androidx.annotation.StringRes
import com.example.amordiario.data.GiftRibbonColor
import com.example.amordiario.data.GiftWrapColor
import com.example.amordiario.data.TreeTabVisibility
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CustomRemindersConfig
import com.example.amordiario.data.CoupleQuestion
import com.example.amordiario.data.CoupleRecipeDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.CoupleWishlistItemDoc
import com.example.amordiario.data.FriendConnectionDoc
import com.example.amordiario.data.FriendNoteDoc
import com.example.amordiario.data.FriendshipRequestDoc
import com.example.amordiario.data.GentleStreakSummary
import com.example.amordiario.data.HandleHelper
import com.example.amordiario.data.LoveMessage
import com.example.amordiario.data.LovePreferences
import com.example.amordiario.data.LoveRepository
import com.example.amordiario.data.NavCapsuleConfig
import com.example.amordiario.data.NumericUidHelper
import com.example.amordiario.data.PendingChatMessage
import com.example.amordiario.data.PetGestureType
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.data.PetOutfit
import com.example.amordiario.data.RomanticSpotCategory
import com.example.amordiario.data.SurpriseEnvelopeLogic
import com.example.amordiario.data.SurpriseEnvelopeTheme
import com.example.amordiario.data.SurpriseOccasionType
import com.example.amordiario.data.SharedStreakLogic
import com.example.amordiario.data.SharedStreakSummary
import com.example.amordiario.data.SleepHelper
import com.example.amordiario.data.SleepQualityLevel
import com.example.amordiario.data.SleepRecordDoc
import com.example.amordiario.data.SpecialDateItem
import com.example.amordiario.data.ThinkingStatusLogic
import com.example.amordiario.data.UserHandleDoc
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.data.UsernameAvailabilityState
import com.example.amordiario.data.UsernameHelper
import com.example.amordiario.data.WeeklyGameLogic
import com.example.amordiario.data.WeeklyGoalSummary
import com.example.amordiario.data.WeeklyRhythmLogic
import com.example.amordiario.data.formatFirestoreErrorForUser
import com.example.amordiario.notifications.LoveNotificationManager
import com.example.amordiario.sleep.AutoSleepMonitor
import com.example.amordiario.sleep.HealthConnectAvailability
import com.example.amordiario.sleep.HealthConnectSleepReader
import com.example.amordiario.util.AmorHaptics
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.GameSoundEffect
import com.example.amordiario.util.DistanceHelper
import com.example.amordiario.util.NetworkStatusMonitor
import com.example.amordiario.util.RealWeatherData
import com.example.amordiario.util.RealWeatherService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.UUID
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.Calendar
import kotlin.math.abs

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

sealed interface MapsDiscoveryState {
    data object Idle : MapsDiscoveryState
    data object Loading : MapsDiscoveryState
    data class Success(val result: GoogleMapsDiscoveryResult, val categoryTitle: String) : MapsDiscoveryState
    data class Error(val message: String) : MapsDiscoveryState
}

@OptIn(ExperimentalCoroutinesApi::class)
class LoveViewModel(
    private val appContext: Context,
    private val repository: LoveRepository,
    private val preferences: LovePreferences,
    private val notificationManager: LoveNotificationManager,
    private val cupidoAiService: CupidoAiService,
    val currentUserId: String,
    private val auth: FirebaseAuth = Firebase.auth
) : ViewModel() {

    companion object {
        private const val TAG = "LoveViewModel"
        private const val STOP_TIMEOUT_MS = 5000L
        private const val CALL_RING_TIMEOUT_MS = 35_000L
        private const val INCOMING_RING_STALE_WINDOW_MS = 42_000L
        const val VARKA_FIVE_HOUR_WINDOW_MS = 5L * 60L * 60L * 1000L
        const val VARKA_MANUAL_COOLDOWN_MS = 8_000L
    }

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _roomErrorMessage = MutableStateFlow<String?>(null)
    val roomErrorMessage: StateFlow<String?> = _roomErrorMessage.asStateFlow()

    private val _isSigningOut = MutableStateFlow(false)
    private val _isAccountInitialized = MutableStateFlow(false)
    private val _isInitializingAccount = MutableStateFlow(true)
    val isInitializingAccount: StateFlow<Boolean> = _isInitializingAccount.asStateFlow()
    private val _seededUserProfile = MutableStateFlow<UserProfileDoc?>(null)
    private val initMutex = Mutex()
    private var hasAttemptedAutoRepair = false

    private val _heartTrigger = MutableStateFlow(0)
    val heartTrigger: StateFlow<Int> = _heartTrigger.asStateFlow()

    private val _varkaWindowNum = MutableStateFlow(System.currentTimeMillis() / VARKA_FIVE_HOUR_WINDOW_MS)
    val varkaWindowNum: StateFlow<Long> = _varkaWindowNum.asStateFlow()

    private val _varkaOffset = MutableStateFlow(0)
    private val _varkaLastSwitchMs = MutableStateFlow(0L)
    val varkaLastSwitchMs: StateFlow<Long> = _varkaLastSwitchMs.asStateFlow()

    private val _featuredMessage = MutableStateFlow(
        computeVarkaMessage(
            windowNum = _varkaWindowNum.value,
            offset = 0
        )
    )
    val featuredMessage: StateFlow<LoveMessage> = _featuredMessage.asStateFlow()

    private val _allPendingChatMessages = MutableStateFlow<List<PendingChatMessage>>(emptyList())
    private val pendingFlushMutex = Mutex()
    private val outboxPersistMutex = Mutex()

    private fun computeVarkaMessage(windowNum: Long, offset: Int): LoveMessage {
        val list = CoupleContentRepository.allMessages
        val size = list.size.coerceAtLeast(1)
        val base = ((windowNum % size.toLong()) + size.toLong()) % size.toLong()
        val idx = ((base + offset.coerceAtLeast(0).toLong()) % size.toLong()).toInt()
        return list[idx]
    }

    private val _currentQuestion = MutableStateFlow(CoupleContentRepository.allQuestions.first())
    val currentQuestion: StateFlow<CoupleQuestion> = _currentQuestion.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _mapsDiscoveryState = MutableStateFlow<MapsDiscoveryState>(MapsDiscoveryState.Idle)
    val mapsDiscoveryState: StateFlow<MapsDiscoveryState> = _mapsDiscoveryState.asStateFlow()

    private val _myWeather = MutableStateFlow<RealWeatherData?>(null)
    val myWeather: StateFlow<RealWeatherData?> = _myWeather.asStateFlow()

    private val _partnerWeather = MutableStateFlow<RealWeatherData?>(null)
    val partnerWeather: StateFlow<RealWeatherData?> = _partnerWeather.asStateFlow()

    private val _weatherLoading = MutableStateFlow(false)
    val weatherLoading: StateFlow<Boolean> = _weatherLoading.asStateFlow()

    // Search user by @Handle state
    private val _searchHandleResult = MutableStateFlow<UserHandleDoc?>(null)
    val searchHandleResult: StateFlow<UserHandleDoc?> = _searchHandleResult.asStateFlow()

    private val _searchHandleLoading = MutableStateFlow(false)
    val searchHandleLoading: StateFlow<Boolean> = _searchHandleLoading.asStateFlow()

    private val _searchHandleError = MutableStateFlow<String?>(null)
    val searchHandleError: StateFlow<String?> = _searchHandleError.asStateFlow()

    private val _unlinkBusy = MutableStateFlow(false)
    val unlinkBusy: StateFlow<Boolean> = _unlinkBusy.asStateFlow()

    private val _isResettingPairing = MutableStateFlow(false)
    val isResettingPairing: StateFlow<Boolean> = _isResettingPairing.asStateFlow()

    private val _watchConnectedNodes = MutableStateFlow(0)
    val watchConnectedNodes: StateFlow<Int> = _watchConnectedNodes.asStateFlow()

    // @username change & live availability check
    private val _usernameAvailability = MutableStateFlow<UsernameAvailabilityState>(UsernameAvailabilityState.Idle)
    val usernameAvailability: StateFlow<UsernameAvailabilityState> = _usernameAvailability.asStateFlow()

    private val _isSavingUsername = MutableStateFlow(false)
    val isSavingUsername: StateFlow<Boolean> = _isSavingUsername.asStateFlow()

    private val _usernameSaveError = MutableStateFlow<String?>(null)
    val usernameSaveError: StateFlow<String?> = _usernameSaveError.asStateFlow()

    // Onboarding tutorial & home quick guide
    private val _showTutorialModal = MutableStateFlow(false)
    val showTutorialModal: StateFlow<Boolean> = _showTutorialModal.asStateFlow()

    // Health Connect sleep status
    private val _healthConnectAvailability = MutableStateFlow(HealthConnectSleepReader.getAvailability(appContext))
    val healthConnectAvailability: StateFlow<HealthConnectAvailability> = _healthConnectAvailability.asStateFlow()

    private val _healthConnectGranted = MutableStateFlow(false)
    val healthConnectGranted: StateFlow<Boolean> = _healthConnectGranted.asStateFlow()

    private val _healthConnectSyncing = MutableStateFlow(false)
    val healthConnectSyncing: StateFlow<Boolean> = _healthConnectSyncing.asStateFlow()

    val isAccountInitialized: StateFlow<Boolean> = _isAccountInitialized.asStateFlow()

    private var usernameCheckJob: Job? = null
    private var aiJob: Job? = null
    private var mapsJob: Job? = null
    private var weatherJob: Job? = null
    private var fcmSyncJob: Job? = null
    @Volatile
    private var isFcmTokenSynced: Boolean = false
    @Volatile
    private var lastSyncedFcmToken: String = ""

    private var lastSentBatteryPct: Int? = null
    private var lastSentCharging: Boolean? = null
    private var lastSentBatteryCoupleId: String? = null
    private val completingRequestIds = mutableSetOf<String>()

    private var seededMessagesCoupleId: String? = null
    private var knownMessageIds: Set<String> = emptySet()
    private var seededMemoriesCoupleId: String? = null
    private var knownMemoryIds: Set<String> = emptySet()
    private var lastAppliedThemeSyncMs: Long = 0L
    private var lastAppliedCloudPrefsMs: Long = 0L
    private var seededBlindCoupleId: String? = null
    private var knownBlindIds: Set<String> = emptySet()
    private var seededMembersCoupleId: String? = null
    private var lastPartnerMoodKey: String? = null
    private var lastPartnerHugMillis: Long? = null
    private var lastPartnerHugNotifiedAtMs: Long = 0L
    private var lastTypingWriteMillis: Long = 0L
    private var typingAutoClearJob: Job? = null
    private var lastReadSentMillis: Long = 0L

    private val _soundEvents = MutableSharedFlow<AppSoundEffect>(extraBufferCapacity = 32)
    val soundEvents: SharedFlow<AppSoundEffect> = _soundEvents.asSharedFlow()

    private val _callUiState = MutableStateFlow(CallSessionUiState())
    val callUiState: StateFlow<CallSessionUiState> = _callUiState.asStateFlow()

    private val toneController = CallToneAndVibrationController(appContext.applicationContext)
    private val audioController = CallAudioManagerController(appContext.applicationContext)
    private var webRtcEngine: WebRtcCallEngine? = null
    private var activeCallDocJob: Job? = null
    private var activeCallIceJob: Job? = null
    private var ringTimeoutJob: Job? = null
    private var activeCallId: String? = null
    private var appliedRemoteOfferCallId: String? = null
    private var appliedRemoteAnswerCallId: String? = null
    private val processedIceIds = mutableSetOf<String>()
    private val endedCallIds = mutableSetOf<String>()
    private var pendingLocalRenderer: SurfaceViewRenderer? = null
    private var pendingRemoteRenderer: SurfaceViewRenderer? = null
    private var hasLoggedConnectedSummaryForCallId: String? = null

    val themePreset: StateFlow<AmorThemePreset> = preferences.themePresetFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AmorThemePreset.ROSE_CLASSIC)

    val colorAccent: StateFlow<ColorAccentPreset> = preferences.colorAccentPresetFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ColorAccentPreset.THEME_DEFAULT)

    val quietModeEnabled: StateFlow<Boolean> = preferences.quietModeEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val fontPreset: StateFlow<AppFontPreset> = preferences.fontPresetFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppFontPreset.THEME_DEFAULT)

    val appLanguage: StateFlow<AppLanguage> = preferences.appLanguageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppLanguage.ES)

    val isDarkMode: StateFlow<Boolean> = preferences.isDarkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val soundEnabled: StateFlow<Boolean> = preferences.soundEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val soundMuted: StateFlow<Boolean> = preferences.soundMutedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val soundVolume: StateFlow<Float> = preferences.soundVolumeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0.75f)

    val christmasMusicEnabled: StateFlow<Boolean> = preferences.christmasMusicEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val useSystemRingtone: StateFlow<Boolean> = preferences.useSystemRingtoneFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val vibrationEnabled: StateFlow<Boolean> = preferences.vibrationEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val notificationSoundsEnabled: StateFlow<Boolean> = preferences.notificationSoundsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val notificationsEnabled: StateFlow<Boolean> = preferences.notificationsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val bgAnimationsEnabled: StateFlow<Boolean> = preferences.bgAnimationsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val easterEggEnabled: StateFlow<Boolean> = preferences.easterEggEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val easterEggKeyword: StateFlow<String> = preferences.easterEggKeywordFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "tiramisu")

    val readReceiptsEnabled: StateFlow<Boolean> = preferences.readReceiptsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val notifHour: StateFlow<Int> = preferences.notifHourFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 9)

    val notifMinute: StateFlow<Int> = preferences.notifMinuteFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

    val customRemindersConfig: StateFlow<CustomRemindersConfig> = preferences.customRemindersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CustomRemindersConfig())

    val specialDateLabel: StateFlow<String> = preferences.specialDateLabelFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "Cumpleaños especial")

    val specialDateMillis: StateFlow<Long> = preferences.specialDateMillisFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0L)

    val watchPaired: StateFlow<Boolean> = preferences.watchPairedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val watchPairedUid: StateFlow<String> = preferences.watchPairedUidFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "")

    val watchPairedCoupleId: StateFlow<String> = preferences.watchPairedCoupleIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "")

    val watchLastSyncMs: StateFlow<Long> = preferences.watchLastSyncMsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0L)

    val hasSeenTutorial: StateFlow<Boolean?> = preferences.hasSeenTutorialFlow(currentUserId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val hasDismissedHomeGuide: StateFlow<Boolean?> = preferences.homeGuideDismissedFlow(currentUserId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val autoSleepState: StateFlow<AutoSleepTrackerState> = preferences.autoSleepStateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AutoSleepTrackerState())

    val nightReminderEnabled: StateFlow<Boolean> = preferences.nightReminderEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val snowEnabled: StateFlow<Boolean> = preferences.snowEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val seasonalEffectsEnabled: StateFlow<Boolean> = preferences.seasonalEffectsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val treeTabVisibility: StateFlow<TreeTabVisibility> = preferences.treeTabVisibilityFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TreeTabVisibility.AUTO_DECEMBER)

    val navCapsuleConfig: StateFlow<NavCapsuleConfig> = preferences.navCapsuleConfigFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), NavCapsuleConfig())

    val cachedChristmasTreeConfig: StateFlow<ChristmasTreeConfig> = preferences.cachedChristmasTreeConfigFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ChristmasTreeConfig())

    val cachedChristmasGifts: StateFlow<List<ChristmasGiftItem>> = preferences.cachedChristmasGiftsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val cachedWeeklyGoal: StateFlow<WeeklyGoalSummary?> = preferences.cachedWeeklyGoalFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val cachedCapsules: StateFlow<List<CoupleMemoryDoc>> = preferences.cachedCapsulesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    fun localWeekly3dScoresFlow(weekKey: String): Flow<Pair<Int, Int>> =
        preferences.game3dScoresFlow(weekKey)

    private val canObserveFirestore: Flow<Boolean> = combine(
        auth.authSessionFlow(),
        _isSigningOut,
        _isAccountInitialized
    ) { session, signingOut, accountReady ->
        session is AuthSessionState.Authenticated &&
            session.user.uid == currentUserId &&
            !signingOut &&
            accountReady
    }.distinctUntilChanged()

    val userProfile: StateFlow<UserProfileDoc?> = combine(
        canObserveFirestore.flatMapLatest { ready ->
            if (!ready) flowOf<UserProfileDoc?>(null)
            else repository.observeUserProfile(currentUserId)
                .catch { error ->
                    unwrapFirestoreError(tr(R.string.vm_err_load_profile), error, "perfil (users/$currentUserId)")
                    emit(null)
                }
        },
        _seededUserProfile
    ) { observed, seeded ->
        when {
            observed != null && (observed.username.isNotBlank() || observed.usernameLower.isNotBlank() || observed.handle.isNotBlank()) -> observed
            observed != null && seeded != null && (seeded.username.isNotBlank() || seeded.usernameLower.isNotBlank() || seeded.handle.isNotBlank()) ->
                observed.copy(
                    username = seeded.username,
                    usernameLower = seeded.usernameLower.ifBlank { seeded.username },
                    handle = seeded.handle,
                    handleKey = seeded.handleKey
                )
            observed != null -> observed
            else -> seeded
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val incomingRequests: StateFlow<List<FriendshipRequestDoc>> = canObserveFirestore
        .flatMapLatest { ready ->
            if (!ready) flowOf(emptyList())
            else repository.observeIncomingRequests(currentUserId)
                .catch { error ->
                    Log.w(TAG, "observeIncomingRequests error: ${error.message}")
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val outgoingRequests: StateFlow<List<FriendshipRequestDoc>> = canObserveFirestore
        .flatMapLatest { ready ->
            if (!ready) flowOf(emptyList())
            else repository.observeOutgoingRequests(currentUserId)
                .catch { error ->
                    Log.w(TAG, "observeOutgoingRequests error: ${error.message}")
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private var lastObservedCoupleId: String = ""

    private val activeCoupleIdFlow = combine(
        canObserveFirestore,
        userProfile.map { it?.coupleId.orEmpty().trim() }
    ) { ready, coupleId ->
        if (ready) coupleId else ""
    }.distinctUntilChanged()
        .onEach { nextId ->
            if (lastObservedCoupleId.isNotBlank() && lastObservedCoupleId != nextId) {
                viewModelScope.launch(Dispatchers.IO) {
                    runCatching {
                        preferences.clearSessionAndRoomCaches(
                            clearSelfAvatar = false,
                            clearPairState = nextId.isBlank()
                        )
                    }
                }
            }
            if (nextId.isNotBlank() || !_isSigningOut.value) {
                lastObservedCoupleId = nextId
            }
        }

    private var lastVerifiedCoupleRoom: CoupleRoomDoc? = null

    val coupleRoom: StateFlow<CoupleRoomDoc?> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) {
                lastVerifiedCoupleRoom = null
                flowOf(null)
            } else {
                repository.observeCoupleRoom(coupleId, currentUserId)
                    .onEach { room ->
                        if (room != null) lastVerifiedCoupleRoom = room
                    }
                    .catch { error ->
                        if (LoveRepository.isTransientFirestoreError(error)) {
                            Log.w(TAG, "Preserving active room couples/$coupleId during transient error: ${error.message}")
                            val cached = lastVerifiedCoupleRoom?.takeIf { it.id == coupleId }
                            if (cached != null) {
                                emit(cached)
                                return@catch
                            }
                        }
                        unwrapFirestoreError(tr(R.string.vm_err_open_room), error, "sala (couples/$coupleId)", attemptAutoRepair = true)
                        emit(lastVerifiedCoupleRoom?.takeIf { it.id == coupleId })
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val bondMode: StateFlow<BondMode> = combine(
        coupleRoom.map { BondModeHelper.extractBondMode(it?.coupleTastes) },
        preferences.bondModeFlow
    ) { syncedMode, localMode ->
        syncedMode ?: localMode
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), BondMode.COUPLE)

    val coupleMembers: StateFlow<List<CoupleMemberStatusDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeCoupleMembers(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError(tr(R.string.vm_err_load_members), error, "estados (couples/$coupleId/members)", attemptAutoRepair = true)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val chatMessages: StateFlow<List<CoupleChatMessageDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeChatMessages(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError(tr(R.string.vm_err_load_messages), error, "mensajes (couples/$coupleId/messages)", attemptAutoRepair = true)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val pendingChatMessages: StateFlow<List<PendingChatMessage>> = combine(
        _allPendingChatMessages,
        activeCoupleIdFlow
    ) { all, activeCoupleId ->
        if (activeCoupleId.isBlank()) emptyList()
        else all.filter { it.senderUid == currentUserId && it.coupleId == activeCoupleId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val memories: StateFlow<List<CoupleMemoryDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeMemories(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError(tr(R.string.vm_err_load_memories), error, "recuerdos (couples/$coupleId/memories)", attemptAutoRepair = true)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val cachedPartnerAvatarBase64: StateFlow<String?> = preferences.cachedPartnerAvatarBase64Flow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val cachedPartnerPhotoUrl: StateFlow<String?> = preferences.cachedPartnerPhotoUrlFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val cachedSelfAvatarBase64: StateFlow<String?> = preferences.cachedSelfAvatarBase64Flow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val cachedSelfPhotoUrl: StateFlow<String?> = preferences.cachedSelfPhotoUrlFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val chatBackgroundPath: StateFlow<String?> = preferences.chatBackgroundPathFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val chatBackgroundPreset: StateFlow<String> = preferences.chatBackgroundPresetFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), "default")

    val chatBackgroundUpdatedAtMs: StateFlow<Long> = preferences.chatBackgroundUpdatedAtMsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0L)

    val chatBackgroundAuthorName: StateFlow<String?> = preferences.chatBackgroundAuthorNameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    private val _localChatEdits = MutableStateFlow<Map<String, CoupleMemoryDoc>>(emptyMap())
    private val _pendingDeletedMessageIds = MutableStateFlow<Set<String>>(emptySet())
    val pendingDeletedMessageIds: StateFlow<Set<String>> = _pendingDeletedMessageIds.asStateFlow()

    val chatEdits: StateFlow<Map<String, CoupleMemoryDoc>> = combine(memories, _localChatEdits) { mems, local ->
        val remote = mems
            .filter { it.memoryType == "tastes" && it.category == "chat_edit" && it.title.isNotBlank() }
            .associateBy { it.title }
        remote + local.filter { (msgId, localDoc) ->
            val remDoc = remote[msgId]
            remDoc == null || (localDoc.eventTimestamp ?: 0L) > (remDoc.eventTimestamp ?: 0L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    val recipes: StateFlow<List<CoupleRecipeDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeRecipes(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError(tr(R.string.vm_err_load_recipes), error, "recetas (couples/$coupleId/recipes)", attemptAutoRepair = true)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val wishlistItems: StateFlow<List<CoupleWishlistItemDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeWishlist(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError(tr(R.string.vm_err_load_wishlist), error, "deseos (couples/$coupleId/wishlist)", attemptAutoRepair = true)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val blindAnswers: StateFlow<List<BlindQuestionAnswerDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeBlindQuestionAnswers(coupleId, currentUserId)
                .catch { error ->
                    Log.w(TAG, "observeBlindQuestionAnswers error: ${error.message}")
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val coupleCalls: StateFlow<List<CoupleCallDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeCoupleCalls(coupleId, currentUserId)
                .catch { error ->
                    Log.w(TAG, "observeCoupleCalls error: ${error.message}")
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val sleepLogs: StateFlow<List<SleepRecordDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeSleepLogs(coupleId, currentUserId)
                .catch { error ->
                    Log.w(TAG, "observeSleepLogs error: ${error.message}")
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val friendConnections: StateFlow<List<FriendConnectionDoc>> = canObserveFirestore
        .flatMapLatest { ready ->
            if (!ready) flowOf(emptyList())
            else repository.observeFriendConnections(currentUserId)
                .catch { error ->
                    Log.w(TAG, "observeFriendConnections error: ${error.message}")
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _selectedFriendConnectionId = MutableStateFlow<String?>(null)

    val selectedFriendConnection: StateFlow<FriendConnectionDoc?> = combine(
        friendConnections,
        _selectedFriendConnectionId
    ) { list, selectedId ->
        list.firstOrNull { it.id == selectedId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val selectedFriendNotes: StateFlow<List<FriendNoteDoc>> = combine(
        canObserveFirestore,
        selectedFriendConnection.map { it?.id.orEmpty() }
    ) { ready, connId ->
        if (ready) connId else ""
    }.distinctUntilChanged()
        .flatMapLatest { connId ->
            if (connId.isBlank()) flowOf(emptyList())
            else repository.observeFriendNotes(connId, currentUserId)
                .catch { error ->
                    Log.w(TAG, "observeFriendNotes error: ${error.message}")
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val upcomingSpecialDates: StateFlow<List<SpecialDateItem>> = combine(
        userProfile,
        coupleRoom,
        specialDateLabel,
        specialDateMillis
    ) { profile, room, customLabel, customMillis ->
        buildUpcomingSpecialDates(
            anniversaryMillis = profile?.anniversaryMillis,
            reunionMillis = room?.reunionMillis ?: profile?.reunionMillis,
            customLabel = customLabel,
            customMillis = customMillis
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val gentleStreakSummary: StateFlow<GentleStreakSummary> = combine(
        preferences.gentleStreakDaysFlow,
        chatMessages,
        memories,
        sleepLogs
    ) { storedDays, messages, mems, sleeps ->
        computeGentleStreakSummary(storedDays, messages, mems, sleeps)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        GentleStreakSummary(
            activeDaysStreak = 0,
            activeLast7Days = 0,
            activeToday = false,
            headline = "Racha amable 🌱",
            supportiveSubtitle = "Cada detalle suma a su ritmo"
        )
    )

    val sharedStreakSummary: StateFlow<SharedStreakSummary> = combine(
        combine(
            coupleMembers,
            blindAnswers,
            chatMessages
        ) { members, answers, msgs -> Triple(members, answers, msgs) },
        combine(
            memories,
            sleepLogs,
            preferences.gentleStreakDaysFlow
        ) { mems, sleeps, storedDays -> Triple(mems, sleeps, storedDays) }
    ) { (members, answers, msgs), (mems, sleeps, storedDays) ->
        val partnerUid = members.firstOrNull { it.userId != currentUserId }?.userId.orEmpty()
        SharedStreakLogic.computeSharedStreak(
            myUid = currentUserId,
            partnerUid = partnerUid,
            blindAnswers = answers,
            messages = msgs,
            memories = mems,
            sleeps = sleeps,
            storedGentleDays = storedDays
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        SharedStreakSummary(sharedDaysStreak = 0L, mutualQuestionStreak = 0L, activeTodayByBoth = false)
    )

    init {
        viewModelScope.launch {
            auth.authSessionFlow()
                .map { session ->
                    session is AuthSessionState.Authenticated &&
                        session.user.uid == currentUserId &&
                        !_isSigningOut.value
                }
                .distinctUntilChanged()
                .collect { isAuthed ->
                    if (isAuthed) {
                        initializeSessionAndRoom()
                    } else {
                        _isAccountInitialized.value = false
                    }
                }
        }

        // Restore persisted offline chat outbox & Varka rotation state
        viewModelScope.launch {
            val rawOutbox = preferences.getChatOutboxJson()
            val restored = PendingChatMessage.decodeList(rawOutbox)
            if (restored.isNotEmpty()) {
                _allPendingChatMessages.value = restored
            }
            val (savedWindow, savedOffset, savedSwitchMs) = preferences.readVarkaState()
            val nowWindow = System.currentTimeMillis() / VARKA_FIVE_HOUR_WINDOW_MS
            val effectiveOffset = if (savedWindow == nowWindow) savedOffset else 0
            _varkaWindowNum.value = nowWindow
            _varkaOffset.value = effectiveOffset
            _varkaLastSwitchMs.value = savedSwitchMs
            _featuredMessage.value = computeVarkaMessage(nowWindow, effectiveOffset)
        }

        // Prune outbox entries as soon as Firestore echoes their stable document ID
        viewModelScope.launch {
            chatMessages.collect { serverList ->
                if (serverList.isEmpty() || _allPendingChatMessages.value.isEmpty()) return@collect
                val serverIds = serverList.mapTo(mutableSetOf()) { it.id }
                val remaining = _allPendingChatMessages.value.filterNot { it.id in serverIds }
                if (remaining.size != _allPendingChatMessages.value.size) {
                    _allPendingChatMessages.value = remaining
                    persistOutboxAsync(remaining)
                }
            }
        }

        // Auto-flush queued offline chat messages when connectivity returns
        viewModelScope.launch {
            NetworkStatusMonitor.observeIsOnline(appContext)
                .distinctUntilChanged()
                .collect { online ->
                    if (online && _allPendingChatMessages.value.any { it.senderUid == currentUserId }) {
                        flushPendingChatMessages()
                    }
                }
        }

        // Complete sender-side linking automatically when recipient accepts a friendshipRequest
        viewModelScope.launch {
            outgoingRequests.collect { list ->
                val accepted = list.firstOrNull { it.status == "accepted" && it.coupleId.isNotBlank() }
                if (accepted != null && completingRequestIds.add(accepted.id)) {
                    try {
                        val res = repository.completeAcceptedFriendshipRequest(accepted)
                        if (res.isSuccess && !res.getOrNull().isNullOrBlank()) {
                            triggerHearts()
                            _statusBanner.value = tr(R.string.vm_banner_request_accepted_fmt, accepted.toName)
                        }
                    } finally {
                        completingRequestIds.remove(accepted.id)
                    }
                }
            }
        }

        // Notify in real time when a new incoming friend request arrives (respecting Ajustes -> Sonido)
        viewModelScope.launch {
            incomingRequests.collect { list ->
                val latest = list.firstOrNull { it.status == "pending" } ?: return@collect
                val lastReqId = preferences.lastNotifiedRequestIdFlow.first()
                if (latest.id.isNotBlank() && latest.id != lastReqId) {
                    preferences.setLastNotifiedRequestId(latest.id)
                    if (!notificationsEnabled.value) return@collect
                    val modeLabel = if (latest.relationshipMode == "nearby") "Cercana" else "A distancia"
                    notificationManager.showFriendRequestNotification(
                        requestId = latest.id,
                        fromName = latest.fromName,
                        fromHandle = latest.fromHandle,
                        modeLabel = modeLabel
                    )
                }
            }
        }

        // Keep memberUids synced onto self status doc when partner joins and clear resolved room errors
        viewModelScope.launch {
            coupleRoom.collect { room ->
                if (room != null) {
                    _roomErrorMessage.value = null
                    if (room.id.isNotBlank() && room.memberUids.size == 2) {
                        val myDoc = coupleMembers.value.firstOrNull { it.userId == currentUserId }
                        if (myDoc == null || myDoc.memberUids != room.memberUids) {
                            repository.syncMemberListOnSelfStatus(room.id, room.memberUids)
                        }
                    }
                }
            }
        }

        // Keep anniversary date & partner name cached for background daily/anniversary workers
        viewModelScope.launch {
            userProfile.collect { prof ->
                if (prof != null) {
                    val annivMs = prof.anniversaryMillis ?: 0L
                    val pName = prof.girlfriendNickname.ifBlank { prof.girlfriendName }
                    runCatching {
                        preferences.updateCustomReminderProfileCache(annivMs, pName)
                    }
                }
            }
        }

        // Keep real weather synced whenever partner coordinates update
        viewModelScope.launch {
            coupleMembers
                .map { list ->
                    val self = list.firstOrNull { it.userId == currentUserId }
                    val partner = list.firstOrNull { it.userId != currentUserId }
                    listOf(self?.latitude, self?.longitude, self?.cityLabel, partner?.latitude, partner?.longitude, partner?.cityLabel)
                }
                .distinctUntilChanged()
                .collect {
                    refreshRealWeather()
                }
        }

        // Couple-ID filtered incoming message notifications + sounds (suppressing initial history flood)
        viewModelScope.launch {
            chatMessages.collect { list ->
                val activeCoupleId = userProfile.value?.coupleId.orEmpty()
                if (activeCoupleId.isBlank()) return@collect
                val ids = list.mapNotNull { it.id.takeIf { id -> id.isNotBlank() } }.toSet()
                if (seededMessagesCoupleId != activeCoupleId) {
                    seededMessagesCoupleId = activeCoupleId
                    knownMessageIds = ids
                    list.lastOrNull()?.id?.takeIf { it.isNotBlank() }?.let {
                        preferences.setLastNotifiedMessageId(it)
                    }
                    return@collect
                }

                val newPartnerMsgs = list.filter {
                    it.id.isNotBlank() &&
                        it.id !in knownMessageIds &&
                        it.senderUid.isNotBlank() &&
                        it.senderUid != currentUserId &&
                        it.coupleId == activeCoupleId
                }
                knownMessageIds = knownMessageIds + ids
                val latest = newPartnerMsgs.lastOrNull() ?: return@collect
                if (latest.senderUid == currentUserId) return@collect

                val isIncomingLetter = latest.msgType == "letter" || latest.messageText.startsWith("[CARTA_ROMANTICA]:")
                val effect = when {
                    latest.msgType == "hug" -> GameSoundEffect.HEARTBEAT
                    latest.msgType == "voice" -> GameSoundEffect.WHISPER
                    isIncomingLetter -> GameSoundEffect.LETTER_RECEIVED
                    else -> GameSoundEffect.MSG_RECEIVED
                }
                emitSound(effect)

                if (notificationsEnabled.value) {
                    val lastNotified = preferences.lastNotifiedMessageIdFlow.first()
                    if (latest.id != lastNotified) {
                        preferences.setLastNotifiedMessageId(latest.id)
                        if (latest.msgType == "hug") {
                            val now = System.currentTimeMillis()
                            if ((now - lastPartnerHugNotifiedAtMs) <= 6_000L) {
                                return@collect
                            }
                            lastPartnerHugNotifiedAtMs = now
                        }
                        val preview = when (latest.msgType) {
                            "voice" -> "🎙️ Nota de voz (${latest.audioDurationSec ?: 0}s)"
                            "letter" -> "💌 Te envió una dedicatoria"
                            "quiz" -> "✨ Compartió un duelo de preguntas"
                            "hug" -> "🫂 ¡Te envió un Abrazo Virtual!"
                            "call_invite", "voice_call" -> "📞 Actividad de llamada en Amor Diario"
                            "video_call" -> "📹 Actividad de videollamada en Amor Diario"
                            "noteit" -> "🎨 Te envió un dibujo/foto NoteIt"
                            "karaoke" -> "🎤 Te invitó a cantar en Karaoke"
                            "plan" -> "🗓️ Te compartió un plan"
                            "fitness" -> "💪 ¡Completó un reto contigo!"
                            else -> latest.messageText.ifBlank { latest.stickerEmoji ?: "Nuevo mensaje" }
                        }
                        notificationManager.showPartnerMessageNotification(
                            coupleId = latest.coupleId,
                            targetCoupleIdFilter = activeCoupleId,
                            senderName = latest.senderName,
                            previewText = preview
                        )
                    }
                }
            }
        }

        // Real-time notifications & soft sounds for whispers, capsules, NoteIts, plans & notes
        viewModelScope.launch {
            memories.collect { list ->
                val activeCoupleId = userProfile.value?.coupleId.orEmpty()
                if (activeCoupleId.isBlank()) return@collect

                val remoteTreeCfg = ChristmasLogic.extractTreeConfig(list)
                if (remoteTreeCfg != null) {
                    runCatching { preferences.cacheChristmasTreeConfig(remoteTreeCfg) }
                }
                val remoteGifts = ChristmasLogic.extractGifts(list)
                if (remoteGifts.isNotEmpty()) {
                    runCatching { preferences.cacheChristmasGifts(remoteGifts) }
                }
                val remoteCapsules = list.filter {
                    it.memoryType == "capsule" &&
                        !ChristmasLogic.isChristmasGiftMemory(it) &&
                        !SurpriseEnvelopeLogic.isSurpriseEnvelope(it)
                }
                if (remoteCapsules.isNotEmpty()) {
                    runCatching { preferences.cacheCapsules(remoteCapsules) }
                }

                val safeUid = currentUserId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80).ifBlank { "user" }
                val themeDocId = "theme_cfg_$safeUid"
                val remoteThemeMem = list.firstOrNull {
                    it.id == themeDocId || (it.category == "user_theme_config" && it.authorUid == currentUserId)
                }
                if (remoteThemeMem != null && remoteThemeMem.body.isNotBlank()) {
                    runCatching {
                        val json = org.json.JSONObject(remoteThemeMem.body)
                        val remoteMs = json.optLong("updatedAtMs", remoteThemeMem.eventTimestamp ?: 0L)
                        if (remoteMs > lastAppliedThemeSyncMs) {
                            lastAppliedThemeSyncMs = remoteMs
                            val presetKey = json.optString("themePreset", "")
                            if (presetKey.isNotBlank()) {
                                AmorThemePreset.fromKey(presetKey)?.let { remotePreset ->
                                    if (remotePreset != themePreset.value) preferences.setThemePreset(remotePreset)
                                }
                            }
                            val accentKey = json.optString("colorAccentPreset", "")
                            if (accentKey.isNotBlank()) {
                                val remoteAccent = ColorAccentPreset.fromKey(accentKey)
                                if (remoteAccent != colorAccent.value) preferences.setColorAccentPreset(remoteAccent)
                            }
                            if (json.has("quietModeEnabled")) {
                                val remoteQuiet = json.optBoolean("quietModeEnabled", false)
                                if (remoteQuiet != quietModeEnabled.value) preferences.setQuietModeEnabled(remoteQuiet)
                            }
                            val fontKey = json.optString("fontPreset", "")
                            if (fontKey.isNotBlank()) {
                                val remoteFont = AppFontPreset.fromKey(fontKey)
                                if (remoteFont != fontPreset.value) preferences.setFontPreset(remoteFont)
                            }
                        }
                    }
                }

                val latestBgMem = list
                    .filter { it.category == "chat_bg_config" && it.memoryType == "tastes" }
                    .maxByOrNull { mem ->
                        runCatching {
                            org.json.JSONObject(mem.body).optLong("updatedAtMs", mem.eventTimestamp ?: 0L)
                        }.getOrDefault(mem.eventTimestamp ?: 0L)
                    }
                if (latestBgMem != null) {
                    runCatching {
                        val json = if (latestBgMem.body.trim().startsWith("{")) {
                            org.json.JSONObject(latestBgMem.body)
                        } else {
                            org.json.JSONObject()
                        }
                        val remoteMs = json.optLong("updatedAtMs", latestBgMem.eventTimestamp ?: 0L)
                        val localMs = chatBackgroundUpdatedAtMs.value
                        if (remoteMs > localMs) {
                            val rawPreset = json.optString("preset", latestBgMem.title).trim().lowercase()
                            val cleanPreset = when (rawPreset) {
                                "night", "sunset", "mesh", "custom" -> rawPreset
                                else -> "default"
                            }
                            val authorName = json.optString("authorName", "").takeIf { it.isNotBlank() }
                            if (cleanPreset == "custom" && !latestBgMem.imageBase64.isNullOrBlank()) {
                                val savedPath = withContext(Dispatchers.IO) {
                                    runCatching {
                                        val bytes = android.util.Base64.decode(
                                            latestBgMem.imageBase64.replace(Regex("\\s+"), ""),
                                            android.util.Base64.DEFAULT
                                        )
                                        val decoded = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                            ?: return@runCatching null
                                        decoded.recycle()
                                        val dest = File(appContext.filesDir, "chat_bg.jpg")
                                        val tmp = File(appContext.filesDir, "chat_bg.tmp")
                                        tmp.writeBytes(bytes)
                                        if (!tmp.renameTo(dest)) {
                                            tmp.copyTo(dest, overwrite = true)
                                            tmp.delete()
                                        }
                                        dest.absolutePath
                                    }.getOrNull()
                                }
                                if (!savedPath.isNullOrBlank()) {
                                    preferences.setChatBackgroundConfig("custom", remoteMs, authorName, savedPath)
                                } else {
                                    preferences.setChatBackgroundConfig("default", remoteMs, authorName, null)
                                }
                            } else {
                                withContext(Dispatchers.IO) {
                                    runCatching { File(appContext.filesDir, "chat_bg.jpg").delete() }
                                }
                                val fallbackPreset = if (cleanPreset == "custom") "default" else cleanPreset
                                preferences.setChatBackgroundConfig(fallbackPreset, remoteMs, authorName, null)
                            }
                        }
                    }
                }

                val ids = list.mapNotNull { it.id.takeIf { id -> id.isNotBlank() } }.toSet()
                if (seededMemoriesCoupleId != activeCoupleId) {
                    seededMemoriesCoupleId = activeCoupleId
                    knownMemoryIds = ids
                    return@collect
                }
                val newItems = list.filter {
                    it.id.isNotBlank() &&
                        it.id !in knownMemoryIds &&
                        it.authorUid != currentUserId &&
                        it.coupleId == activeCoupleId &&
                        !ChristmasLogic.isTreeConfigMemory(it) &&
                        it.category != "user_theme_config" &&
                        it.category != "chat_edit" &&
                        it.category != "chat_bg_config"
                }
                knownMemoryIds = knownMemoryIds + ids
                val newest = newItems.firstOrNull() ?: return@collect
                val partnerName = coupleMembers.value.firstOrNull { it.userId != currentUserId }?.displayName
                    ?: userProfile.value?.girlfriendNickname?.ifBlank { userProfile.value?.girlfriendName }
                    ?: "Tu Amor"

                when (newest.memoryType) {
                    "whisper" -> {
                        emitSound(GameSoundEffect.WHISPER)
                        if (notificationsEnabled.value) {
                            notificationManager.showActivityNotification(
                                coupleId = activeCoupleId,
                                targetCoupleIdFilter = activeCoupleId,
                                tagKey = "mem_${newest.id}",
                                title = "🎙️ Nuevo susurro de $partnerName",
                                body = "${newest.title} (${newest.audioDurationSec ?: 1}s)"
                            )
                        }
                    }
                    "capsule", "note", "noteit", "plan", "home_date" -> {
                        emitSound(
                            when (newest.memoryType) {
                                "capsule", "note" -> GameSoundEffect.LETTER_RECEIVED
                                else -> GameSoundEffect.MSG_RECEIVED
                            }
                        )
                        if (notificationsEnabled.value) {
                            val isXmasGift = ChristmasLogic.isChristmasGiftMemory(newest)
                            val isSurpriseEnv = SurpriseEnvelopeLogic.isSurpriseEnvelope(newest)
                            notificationManager.showActivityNotification(
                                coupleId = activeCoupleId,
                                targetCoupleIdFilter = activeCoupleId,
                                tagKey = "mem_${newest.id}",
                                title = when {
                                    isXmasGift -> "🎁 Regalo de Navidad de $partnerName"
                                    isSurpriseEnv -> tr(R.string.envelopes_notif_title_fmt, partnerName)
                                    else -> "${newest.emoji ?: "💌"} Nuevo recuerdo de $partnerName"
                                },
                                body = newest.title
                            )
                        }
                    }
                    ThinkingStatusLogic.MEMORY_TYPE_EPHEMERAL -> {
                        val isThinking = newest.category == ThinkingStatusLogic.CATEGORY_THINKING_NOW &&
                            (newest.eventTimestamp ?: 0L) > System.currentTimeMillis()
                        val isBlindReact = newest.category?.startsWith(ThinkingStatusLogic.CATEGORY_BLIND_REACT_PREFIX) == true
                        if (isThinking) {
                            emitSound(GameSoundEffect.HEARTBEAT)
                            if (notificationsEnabled.value) {
                                notificationManager.showActivityNotification(
                                    coupleId = activeCoupleId,
                                    targetCoupleIdFilter = activeCoupleId,
                                    tagKey = "think_${newest.authorUid}",
                                    title = "${newest.emoji ?: "💭"} $partnerName está pensando en ti",
                                    body = newest.title
                                )
                            }
                        } else if (isBlindReact) {
                            emitSound(GameSoundEffect.CHIP_SELECT)
                        }
                    }
                }
            }
        }

        // Real-time notifications for Blind Daily Question answers
        viewModelScope.launch {
            blindAnswers.collect { list ->
                val activeCoupleId = userProfile.value?.coupleId.orEmpty()
                if (activeCoupleId.isBlank()) return@collect
                val ids = list.mapNotNull { it.id.takeIf { id -> id.isNotBlank() } }.toSet()
                if (seededBlindCoupleId != activeCoupleId) {
                    seededBlindCoupleId = activeCoupleId
                    knownBlindIds = ids
                    return@collect
                }
                val newAnswer = list.firstOrNull {
                    it.id.isNotBlank() && it.id !in knownBlindIds && it.authorUid != currentUserId
                }
                knownBlindIds = knownBlindIds + ids
                if (newAnswer != null) {
                    emitSound(GameSoundEffect.SUCCESS)
                    if (notificationsEnabled.value) {
                        notificationManager.showActivityNotification(
                            coupleId = activeCoupleId,
                            targetCoupleIdFilter = activeCoupleId,
                            tagKey = "blind_${newAnswer.id}",
                            title = "🔒 ${newAnswer.authorName} respondió la pregunta del día",
                            body = "Responde la tuya o entra para desbloquear ambas respuestas 💞"
                        )
                    }
                }
            }
        }

        // Real-time notifications & heartbeat sound for partner mood updates and hugs
        viewModelScope.launch {
            coupleMembers.collect { members ->
                val activeCoupleId = userProfile.value?.coupleId.orEmpty()
                if (activeCoupleId.isBlank()) return@collect
                val selfMember = members.firstOrNull {
                    it.userId.isNotBlank() && it.userId == currentUserId
                }
                val prof = userProfile.value
                val profB64 = prof?.avatarBase64?.takeIf { it.isNotBlank() }
                val profUrl = prof?.photoUrl?.takeIf { it.isNotBlank() }
                if (selfMember != null && (!selfMember.avatarBase64.isNullOrBlank() || !selfMember.photoUrl.isNullOrBlank())) {
                    runCatching { preferences.cacheSelfAvatar(selfMember.avatarBase64, selfMember.photoUrl) }
                } else if (profB64 != null || profUrl != null) {
                    runCatching { preferences.cacheSelfAvatar(profB64, profUrl) }
                    if (selfMember != null &&
                        ((selfMember.avatarBase64.isNullOrBlank() && profB64 != null) ||
                            (selfMember.photoUrl.isNullOrBlank() && profUrl != null))
                    ) {
                        runCatching {
                            repository.updateMyAvatar(
                                coupleId = activeCoupleId,
                                avatarBase64 = selfMember.avatarBase64?.takeIf { it.isNotBlank() } ?: profB64,
                                photoUrl = selfMember.photoUrl?.takeIf { it.isNotBlank() } ?: profUrl
                            )
                        }
                    }
                }
                val partner = members.firstOrNull {
                    it.userId.isNotBlank() && it.userId != currentUserId
                } ?: return@collect
                if (!partner.avatarBase64.isNullOrBlank() || !partner.photoUrl.isNullOrBlank()) {
                    runCatching { preferences.cachePartnerAvatar(partner.avatarBase64, partner.photoUrl) }
                }
                val moodKey = "${partner.moodEmoji}|${partner.moodLabel}|${partner.moodNote.orEmpty()}"
                val hugMillis = partner.lastHugAt?.toDate()?.time ?: 0L

                if (seededMembersCoupleId != activeCoupleId) {
                    seededMembersCoupleId = activeCoupleId
                    lastPartnerMoodKey = moodKey
                    lastPartnerHugMillis = hugMillis
                    return@collect
                }

                val prevHug = lastPartnerHugMillis ?: 0L
                if (hugMillis > prevHug && hugMillis > 0L) {
                    lastPartnerHugMillis = hugMillis
                    val now = System.currentTimeMillis()
                    if ((now - lastPartnerHugNotifiedAtMs) > 6_000L) {
                        lastPartnerHugNotifiedAtMs = now
                        emitSound(GameSoundEffect.HEARTBEAT)
                        if (notificationsEnabled.value) {
                            notificationManager.showActivityNotification(
                                coupleId = activeCoupleId,
                                targetCoupleIdFilter = activeCoupleId,
                                tagKey = "hug_$hugMillis",
                                title = "💓 Latido y abrazo de ${partner.displayName}",
                                body = "Te mandó un abrazo gigante ahora mismo 🫂"
                            )
                        }
                    }
                }

                if (moodKey != lastPartnerMoodKey) {
                    lastPartnerMoodKey = moodKey
                    if (notificationsEnabled.value) {
                        notificationManager.showActivityNotification(
                            coupleId = activeCoupleId,
                            targetCoupleIdFilter = activeCoupleId,
                            tagKey = "mood_${System.currentTimeMillis() / 10000L}",
                            title = "${partner.moodEmoji} Estado de ${partner.displayName}",
                            body = partner.moodNote?.takeIf { it.isNotBlank() }
                                ?.let { "${partner.moodLabel} — \"$it\"" }
                                ?: partner.moodLabel
                        )
                    }
                }
            }
        }

        // Observe real-time incoming calls on /couples/{coupleId}/calls
        viewModelScope.launch {
            coupleCalls.collect { calls ->
                handleIncomingCallsSnapshot(calls)
            }
        }

        // Listen for hangup requests from active call notification
        viewModelScope.launch {
            CallServiceActionBus.hangupRequests.collect {
                hangUpCall()
            }
        }

        // Keep live ringtone, vibration, haptics, and notification preferences synced immediately
        viewModelScope.launch {
            combine(
                preferences.useSystemRingtoneFlow,
                preferences.vibrationEnabledFlow,
                preferences.notificationSoundsEnabledFlow,
                preferences.quietModeEnabledFlow,
                preferences.soundMutedFlow
            ) { sysRingtone, vibEnabled, notifSounds, quietMode, muted ->
                listOf(sysRingtone, vibEnabled, notifSounds, quietMode, muted)
            }.collect { flags ->
                val sysRingtone = flags[0]
                val vibEnabled = flags[1]
                val notifSounds = flags[2]
                val quietMode = flags[3]
                val muted = flags[4]
                toneController.useSystemRingtone = sysRingtone
                toneController.vibrationEnabled = vibEnabled && !quietMode
                toneController.silentMode = muted || quietMode
                AmorHaptics.enabled = vibEnabled && !quietMode
                notificationManager.syncAudioPreferences(
                    soundsEnabled = notifSounds && !muted,
                    vibEnabled = vibEnabled,
                    quietMode = quietMode
                )
            }
        }

        // Observe owner-only cloud preferences (users/{uid}/preferences/app) across linked and unlinked accounts
        viewModelScope.launch {
            canObserveFirestore.flatMapLatest { ready ->
                if (!ready) flowOf(null)
                else repository.observeUserPreferences(currentUserId)
            }.collect { remote ->
                if (remote == null) return@collect
                val remoteMs = remote.updatedAt?.toDate()?.time ?: 0L
                if (lastAppliedCloudPrefsMs > 0L && remoteMs <= lastAppliedCloudPrefsMs) {
                    return@collect
                }
                lastAppliedCloudPrefsMs = maxOf(remoteMs, 1L)
                remote.themePreset?.takeIf { it.isNotBlank() }?.let { key ->
                    AmorThemePreset.fromKey(key)?.let { remotePreset ->
                        if (remotePreset != themePreset.value) {
                            preferences.setThemePreset(remotePreset)
                        }
                    }
                }
                remote.colorAccent?.takeIf { it.isNotBlank() }?.let { key ->
                    val remoteAccent = ColorAccentPreset.fromKey(key)
                    if (remoteAccent != colorAccent.value) {
                        preferences.setColorAccentPreset(remoteAccent)
                    }
                }
                remote.fontPreset?.takeIf { it.isNotBlank() }?.let { key ->
                    val remoteFont = AppFontPreset.fromKey(key)
                    if (remoteFont != fontPreset.value) {
                        preferences.setFontPreset(remoteFont)
                    }
                }
                remote.appLanguage?.takeIf { it.isNotBlank() }?.let { code ->
                    val remoteLang = AppLanguage.fromCode(code)
                    if (remoteLang != appLanguage.value) {
                        preferences.setAppLanguage(remoteLang)
                    }
                }
                remote.quietMode?.let { remoteQuiet ->
                    if (remoteQuiet != quietModeEnabled.value) {
                        preferences.setQuietModeEnabled(remoteQuiet)
                    }
                }
            }
        }
    }

    private fun emitSound(effect: AppSoundEffect) {
        if (soundEnabled.value) {
            _soundEvents.tryEmit(effect)
        }
    }

    fun prepareSignOut() {
        _isSigningOut.value = true
        _isAccountInitialized.value = false
        _isInitializingAccount.value = false
        _seededUserProfile.value = null
        _roomErrorMessage.value = null
        _searchHandleResult.value = null
        _searchHandleError.value = null
        _aiState.value = AiUiState.Idle
        _mapsDiscoveryState.value = MapsDiscoveryState.Idle
        fcmSyncJob?.cancel()
        fcmSyncJob = null
        isFcmTokenSynced = false
        lastSyncedFcmToken = ""
        seededMessagesCoupleId = null
        knownMessageIds = emptySet()
        seededMemoriesCoupleId = null
        knownMemoryIds = emptySet()
        seededBlindCoupleId = null
        knownBlindIds = emptySet()
        seededMembersCoupleId = null
        lastPartnerMoodKey = null
        lastPartnerHugMillis = null
        lastTypingWriteMillis = 0L
        lastReadSentMillis = 0L
        lastObservedCoupleId = ""
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                preferences.clearSessionAndRoomCaches(
                    clearSelfAvatar = true,
                    clearPairState = true
                )
            }
        }
        teardownLocalCallResources(endedCallId = activeCallId)
    }

    fun ensureInitializedIfNeeded() {
        viewModelScope.launch {
            if (auth.currentUser?.uid == currentUserId && !_isSigningOut.value) {
                if (!_isAccountInitialized.value && !initMutex.isLocked) {
                    initializeSessionAndRoom(forceRefreshToken = false)
                } else if (_isAccountInitialized.value && !isFcmTokenSynced && fcmSyncJob?.isActive != true) {
                    syncFcmTokenSafely()
                }
            }
        }
    }

    fun retryAccountAndRoomSetup() {
        viewModelScope.launch {
            if (auth.currentUser?.uid == currentUserId && !_isSigningOut.value) {
                hasAttemptedAutoRepair = false
                initializeSessionAndRoom(forceRefreshToken = true)
            } else {
                _isInitializingAccount.value = false
                _roomErrorMessage.value = tr(R.string.vm_err_need_google_room)
            }
        }
    }

    private suspend fun initializeSessionAndRoom(forceRefreshToken: Boolean = false) {
        initMutex.withLock {
            _isInitializingAccount.value = true
            _roomErrorMessage.value = null
            try {
                val initResult = withTimeout(15_000L) {
                    repository.ensureUserInitialized(forceRefreshToken = forceRefreshToken)
                }
                if (initResult.isSuccess) {
                    _seededUserProfile.value = initResult.getOrNull()
                    _isAccountInitialized.value = true
                    _roomErrorMessage.value = null
                    syncFcmTokenSafely()
                    viewModelScope.launch(Dispatchers.IO) {
                        syncPendingAutoSleepIfPossible()
                    }
                } else {
                    _isAccountInitialized.value = false
                    val err = initResult.exceptionOrNull()
                    val friendly = if (err != null) {
                        fmtErr(err, R.string.vm_err_prepare_room)
                    } else {
                        "No se pudo inicializar tu cuenta en la nube."
                    }
                    _roomErrorMessage.value = friendly
                    _statusBanner.value = friendly
                }
            } catch (_: TimeoutCancellationException) {
                _isAccountInitialized.value = false
                val msg = "La conexión con Firebase tardó demasiado al cargar tu perfil. Toca Reintentar."
                _roomErrorMessage.value = msg
                _statusBanner.value = msg
            } finally {
                _isInitializingAccount.value = false
            }
        }
    }

    private fun syncFcmTokenSafely() {
        if (isFcmTokenSynced || fcmSyncJob?.isActive == true) return
        fcmSyncJob = viewModelScope.launch(Dispatchers.IO) {
            if (!repository.isPlayServicesAvailable()) {
                Log.d(TAG, "FCM registration skipped: Google Play Services unavailable.")
                return@launch
            }
            val backoffMs = longArrayOf(0L, 2_000L, 5_000L, 10_000L)
            for (waitMs in backoffMs) {
                if (waitMs > 0L) delay(waitMs)
                if (_isSigningOut.value || auth.currentUser?.uid != currentUserId) return@launch
                try {
                    val token = withTimeoutOrNull(8_000L) {
                        FirebaseMessaging.getInstance().token.await()
                    }
                    if (!token.isNullOrBlank()) {
                        if (token == lastSyncedFcmToken) {
                            isFcmTokenSynced = true
                            return@launch
                        }
                        val writeResult = repository.syncMyFcmToken(token)
                        if (writeResult.isSuccess) {
                            lastSyncedFcmToken = token
                            isFcmTokenSynced = true
                            Log.d(TAG, "FCM token synced to Firestore")
                            return@launch
                        } else {
                            Log.d(TAG, "FCM token Firestore sync deferred: ${writeResult.exceptionOrNull()?.message}")
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    val msg = e.message.orEmpty()
                    val isRetryable = e is java.io.IOException ||
                        "SERVICE_NOT_AVAILABLE" in msg ||
                        "MISSING_INSTANCEID_SERVICE" in msg ||
                        "FCM Registration failed" in msg ||
                        "PHONE_REGISTRATION_ERROR" in msg ||
                        "AUTHENTICATION_FAILED" in msg ||
                        "TOO_MANY_REGISTRATIONS" in msg ||
                        "INTERNAL_SERVER_ERROR" in msg ||
                        "TIMEOUT" in msg
                    if (isRetryable) {
                        Log.d(TAG, "FCM token registration deferred for safe retry: $msg")
                    } else {
                        Log.d(TAG, "FCM token registration bypassed safely: $msg")
                        return@launch
                    }
                }
            }
        }
    }

    private fun unwrapFirestoreError(
        prefix: String,
        error: Throwable,
        sourceLabel: String? = null,
        attemptAutoRepair: Boolean = false
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        if (_isSigningOut.value || auth.currentUser?.uid != currentUserId) {
            Log.d(TAG, "Ignoring Firestore error because user signed out or switched: ${root.message}")
            return
        }
        Log.w(TAG, "$prefix [$sourceLabel]: ${root.message}", root)
        if (attemptAutoRepair &&
            firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
            !hasAttemptedAutoRepair
        ) {
            hasAttemptedAutoRepair = true
            Log.w(TAG, "Triggering one-shot room self-repair after PERMISSION_DENIED on $sourceLabel")
            viewModelScope.launch {
                _isAccountInitialized.value = false
                initializeSessionAndRoom(forceRefreshToken = true)
            }
            return
        }
        val ctx = localizedCtx()
        val isLinkedPair = (coupleRoom.value?.memberUids?.size ?: 0) >= 2
        val friendly = formatFirestoreErrorForUser(
            exception = root,
            defaultMessage = ctx.getString(R.string.vm_err_retry_suffix_fmt, prefix),
            sourceLabel = sourceLabel,
            context = ctx,
            isLinkedPair = isLinkedPair
        )
        _roomErrorMessage.value = friendly
        _statusBanner.value = friendly
    }

    fun clearRoomError() {
        _roomErrorMessage.value = null
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    private fun localizedCtx(): Context {
        val locale = Locale.forLanguageTag(appLanguage.value.code)
        val config = Configuration(appContext.resources.configuration).apply {
            setLocale(locale)
            setLocales(android.os.LocaleList(locale))
        }
        return appContext.createConfigurationContext(config)
    }

    private fun tr(@StringRes resId: Int, vararg args: Any): String {
        val localized = localizedCtx()
        return if (args.isEmpty()) {
            localized.getString(resId)
        } else {
            localized.getString(resId, *args)
        }
    }

    private fun fmtErr(
        error: Throwable,
        @StringRes fallbackRes: Int,
        sourceLabel: String? = null
    ): String {
        val ctx = localizedCtx()
        val isLinkedPair = (coupleRoom.value?.memberUids?.size ?: 0) >= 2
        return formatFirestoreErrorForUser(
            exception = error,
            defaultMessage = ctx.getString(fallbackRes),
            sourceLabel = sourceLabel,
            context = ctx,
            isLinkedPair = isLinkedPair
        )
    }

    fun triggerHearts() {
        _heartTrigger.value = _heartTrigger.value + 1
    }

    private fun syncUserThemeConfigToCloud(
        themePresetKey: String = themePreset.value.key,
        colorAccentKey: String = colorAccent.value.key,
        quietEnabled: Boolean = quietModeEnabled.value,
        fontPresetKey: String = fontPreset.value.key,
        appLanguageCode: String = appLanguage.value.code
    ) {
        if (currentUserId.isBlank()) return
        val nowMs = System.currentTimeMillis()
        lastAppliedThemeSyncMs = nowMs
        lastAppliedCloudPrefsMs = nowMs
        viewModelScope.launch {
            repository.saveUserPreferences(
                uid = currentUserId,
                themePreset = themePresetKey,
                colorAccent = colorAccentKey,
                fontPreset = fontPresetKey,
                appLanguage = appLanguageCode,
                quietMode = quietEnabled
            )
        }
    }

    fun setThemePreset(preset: AmorThemePreset) {
        emitSound(AppSoundEffect.CHIP_SELECT)
        viewModelScope.launch {
            preferences.setThemePreset(preset)
            syncUserThemeConfigToCloud(themePresetKey = preset.key)
        }
    }

    fun setColorAccentPreset(accent: ColorAccentPreset) {
        emitSound(AppSoundEffect.CHIP_SELECT)
        viewModelScope.launch {
            preferences.setColorAccentPreset(accent)
            val nextQuiet = if (accent == ColorAccentPreset.NIGHT_TRANQUIL && !quietModeEnabled.value) {
                preferences.setQuietModeEnabled(true)
                true
            } else {
                quietModeEnabled.value
            }
            syncUserThemeConfigToCloud(colorAccentKey = accent.key, quietEnabled = nextQuiet)
            _statusBanner.value = tr(R.string.vm_banner_accent_fmt, accent.emoji, accent.displayName)
        }
    }

    fun setQuietModeEnabled(enabled: Boolean) {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            preferences.setQuietModeEnabled(enabled)
            syncUserThemeConfigToCloud(quietEnabled = enabled)
            _statusBanner.value = if (enabled) {
                "Modo Tranquilo activado 🌙 (colores suaves)"
            } else {
                "Modo Tranquilo desactivado ✨"
            }
        }
    }

    fun setUseSystemRingtone(enabled: Boolean) {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            preferences.setUseSystemRingtone(enabled)
            _statusBanner.value = if (enabled) {
                "Tono de llamada del sistema activado 📱"
            } else {
                "Tono suave integrado activado 🎶"
            }
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            preferences.setVibrationEnabled(enabled)
            _statusBanner.value = if (enabled) {
                "Vibración activada 📳"
            } else {
                "Vibración desactivada"
            }
        }
    }

    fun setNotificationSoundsEnabled(enabled: Boolean) {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            preferences.setNotificationSoundsEnabled(enabled)
            _statusBanner.value = if (enabled) {
                "Sonidos de notificaciones activados 🔔"
            } else {
                "Modo silencioso de notificaciones activado 🔕"
            }
        }
    }

    fun saveSpecialDate(label: String, millis: Long) {
        viewModelScope.launch {
            preferences.setSpecialDate(label, millis)
            emitSound(AppSoundEffect.SUCCESS)
            _statusBanner.value = tr(R.string.vm_banner_special_date_fmt, label.trim())
        }
    }

    fun setFontPreset(preset: AppFontPreset) {
        emitSound(AppSoundEffect.CHIP_SELECT)
        viewModelScope.launch {
            preferences.setFontPreset(preset)
            syncUserThemeConfigToCloud(fontPresetKey = preset.key)
            _statusBanner.value = tr(R.string.vm_banner_font_fmt, preset.emoji, preset.displayName)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        emitSound(AppSoundEffect.CHIP_SELECT)
        viewModelScope.launch {
            preferences.setAppLanguage(language)
            syncUserThemeConfigToCloud(appLanguageCode = language.code)
            val langCfg = Configuration(appContext.resources.configuration).apply {
                val loc = Locale.forLanguageTag(language.code)
                setLocale(loc)
                setLocales(android.os.LocaleList(loc))
            }
            _statusBanner.value = appContext.createConfigurationContext(langCfg)
                .getString(R.string.vm_banner_language_fmt, language.flagEmoji, language.nativeLabel, language.badge)
        }
    }

    fun toggleDarkMode() {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            val current = themePreset.value
            val next = if (current == AmorThemePreset.FALLOUT_VAULT3) {
                AmorThemePreset.ROSE_CLASSIC
            } else if (current.isDark) {
                AmorThemePreset.ROSE_CLASSIC
            } else {
                AmorThemePreset.STARRY_NIGHT
            }
            preferences.setThemePreset(next)
            syncUserThemeConfigToCloud(themePresetKey = next.key)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            val current = themePreset.value
            preferences.setDarkMode(enabled)
            val resolvedPreset = when {
                current == AmorThemePreset.FALLOUT_VAULT3 && enabled -> AmorThemePreset.FALLOUT_VAULT3
                current.isDark != enabled -> if (enabled) AmorThemePreset.STARRY_NIGHT else AmorThemePreset.ROSE_CLASSIC
                else -> current
            }
            syncUserThemeConfigToCloud(themePresetKey = resolvedPreset.key)
        }
    }

    fun toggleSoundMuted() {
        setSoundEnabled(!soundEnabled.value)
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setSoundEnabled(enabled)
            if (enabled) {
                _soundEvents.tryEmit(AppSoundEffect.SWITCH_TOGGLE)
            }
        }
    }

    fun setSoundMuted(muted: Boolean) {
        setSoundEnabled(!muted)
    }

    fun setSoundVolume(volume: Float) {
        viewModelScope.launch {
            preferences.setSoundVolume(volume.coerceIn(0f, 1f))
        }
    }

    fun setChristmasMusicEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setChristmasMusicEnabled(enabled)
            if (enabled) {
                _soundEvents.tryEmit(AppSoundEffect.SWITCH_TOGGLE)
            }
        }
    }

    fun updateNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            preferences.setNotificationSettings(enabled, hour, minute)
            _statusBanner.value = tr(R.string.vm_banner_notif_saved)
        }
    }

    fun sendTestNotification() {
        val coupleId = userProfile.value?.coupleId ?: "AMOR-TEST"
        notificationManager.showPartnerMessageNotification(
            coupleId = coupleId,
            targetCoupleIdFilter = coupleId,
            senderName = userProfile.value?.girlfriendNickname ?: "Tu Pareja",
            previewText = "¡Te amo muchísimo! Prueba de notificación filtrada por ID ($coupleId) 💌"
        )
    }

    fun saveCustomRemindersConfig(config: CustomRemindersConfig) {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            val prof = userProfile.value
            val merged = config.copy(
                anniversaryDateMillis = prof?.anniversaryMillis?.takeIf { it > 0L } ?: config.anniversaryDateMillis,
                partnerDisplayName = prof?.girlfriendNickname?.ifBlank { prof.girlfriendName }
                    ?.takeIf { it.isNotBlank() } ?: config.partnerDisplayName
            )
            preferences.saveCustomReminders(merged)
            com.example.amordiario.notifications.CustomReminderScheduler.syncSchedules(appContext, merged)
            _statusBanner.value = "Recordatorios personalizados guardados."
        }
    }

    fun sendTestDailyReminder(config: CustomRemindersConfig) {
        emitSound(AppSoundEffect.TAP)
        val prof = userProfile.value
        val merged = config.copy(
            anniversaryDateMillis = prof?.anniversaryMillis?.takeIf { it > 0L } ?: config.anniversaryDateMillis,
            partnerDisplayName = prof?.girlfriendNickname?.ifBlank { prof.girlfriendName }
                ?.takeIf { it.isNotBlank() } ?: config.partnerDisplayName
        )
        val (title, body) = com.example.amordiario.notifications.CustomReminderFormatter.buildDailyNotificationContent(merged)
        notificationManager.showCustomDailyNotification(title, body)
        _statusBanner.value = "Vista previa de mensaje diario enviada."
    }

    fun sendTestAnniversaryReminder(config: CustomRemindersConfig) {
        emitSound(AppSoundEffect.TAP)
        val prof = userProfile.value
        val merged = config.copy(
            anniversaryDateMillis = prof?.anniversaryMillis?.takeIf { it > 0L } ?: config.anniversaryDateMillis,
            partnerDisplayName = prof?.girlfriendNickname?.ifBlank { prof.girlfriendName }
                ?.takeIf { it.isNotBlank() } ?: config.partnerDisplayName
        )
        val payload = com.example.amordiario.notifications.CustomReminderFormatter.buildAnniversaryNotificationContent(
            config = merged,
            forcePreview = true
        ) ?: return
        notificationManager.showAnniversaryReminderNotification(payload.first, payload.second)
        _statusBanner.value = "Vista previa de aniversario enviada."
    }

    fun onUsernameInputChanged(raw: String) {
        _usernameSaveError.value = null
        usernameCheckJob?.cancel()
        val normalized = UsernameHelper.normalize(raw)
        if (normalized.isBlank()) {
            _usernameAvailability.value = UsernameAvailabilityState.Idle
            return
        }
        val validationError = UsernameHelper.validationError(normalized)
        if (validationError != null) {
            _usernameAvailability.value = UsernameAvailabilityState.Invalid(validationError)
            return
        }
        val currentNorm = userProfile.value?.effectiveNormalizedUsername().orEmpty()
        if (normalized == currentNorm) {
            _usernameAvailability.value = UsernameAvailabilityState.SameAsCurrent(normalized)
            return
        }
        _usernameAvailability.value = UsernameAvailabilityState.Checking(normalized)
        usernameCheckJob = viewModelScope.launch {
            delay(450L)
            val result = repository.checkUsernameAvailability(normalized)
            _usernameAvailability.value = result.getOrElse { err ->
                UsernameAvailabilityState.Error(
                    fmtErr(err, R.string.vm_err_check_username_offline)
                )
            }
        }
    }

    fun saveNewUsername(raw: String) {
        val normalized = UsernameHelper.normalize(raw)
        val validationError = UsernameHelper.validationError(normalized)
        if (validationError != null) {
            emitSound(AppSoundEffect.ERROR)
            _usernameAvailability.value = UsernameAvailabilityState.Invalid(validationError)
            _usernameSaveError.value = validationError
            return
        }
        val currentNorm = userProfile.value?.effectiveNormalizedUsername().orEmpty()
        if (normalized == currentNorm) {
            emitSound(AppSoundEffect.TAP)
            _usernameAvailability.value = UsernameAvailabilityState.SameAsCurrent(normalized)
            return
        }
        usernameCheckJob?.cancel()
        viewModelScope.launch {
            _isSavingUsername.value = true
            _usernameSaveError.value = null
            val fallbackName = userProfile.value?.boyfriendName ?: "Tú"
            val result = repository.changeUsernameAtomically(normalized, fallbackName)
            _isSavingUsername.value = false
            if (result.isSuccess) {
                val savedUsername = result.getOrThrow()
                val savedHandleDisplay = "@$savedUsername"
                val baseProfile = _seededUserProfile.value ?: userProfile.value
                if (baseProfile != null) {
                    _seededUserProfile.value = baseProfile.copy(
                        username = savedUsername,
                        usernameLower = savedUsername,
                        handle = savedUsername,
                        handleKey = HandleHelper.normalizeHandleKey(savedUsername).ifBlank { savedUsername }
                    )
                }
                _usernameAvailability.value = UsernameAvailabilityState.SameAsCurrent(savedUsername)
                _usernameSaveError.value = null
                emitSound(AppSoundEffect.HANDLE_SAVED)
                _statusBanner.value = tr(R.string.vm_banner_handle_updated_fmt, savedHandleDisplay)
            } else {
                val err = result.exceptionOrNull()
                val msg = when {
                    err is IllegalStateException || err is IllegalArgumentException ->
                        err.message ?: "No se pudo cambiar tu @usuario."
                    err != null -> fmtErr(err, R.string.vm_err_update_username)
                    else -> "No se pudo actualizar tu @usuario."
                }
                emitSound(AppSoundEffect.ERROR)
                _usernameSaveError.value = msg
                if (msg.contains("ocupado", ignoreCase = true) ||
                    msg.contains("pertenezca a otra cuenta", ignoreCase = true)
                ) {
                    _usernameAvailability.value = UsernameAvailabilityState.Taken(normalized)
                } else {
                    _usernameAvailability.value = UsernameAvailabilityState.Error(msg)
                }
            }
        }
    }

    fun openTutorial() {
        _showTutorialModal.value = true
    }

    fun completeTutorial() {
        _showTutorialModal.value = false
        viewModelScope.launch {
            preferences.markTutorialSeen(currentUserId)
        }
    }

    fun dismissHomeQuickGuide() {
        viewModelScope.launch {
            preferences.dismissHomeGuide(currentUserId)
        }
    }

    fun searchUserByHandle(query: String, fallbackHandle: String = "") {
        viewModelScope.launch {
            _searchHandleLoading.value = true
            _searchHandleError.value = null
            _searchHandleResult.value = null
            val rawTrimmed = query.trim()
            val normalizedNumUid = NumericUidHelper.normalizeNumericUid(rawTrimmed)
            val isDirectUid = normalizedNumUid != null || LoveRepository.isValidDirectUidInput(rawTrimmed)
            val displayQuery = when {
                normalizedNumUid != null -> normalizedNumUid
                isDirectUid -> rawTrimmed
                else -> {
                    val cleanUsername = UsernameHelper.normalize(rawTrimmed)
                    if (cleanUsername.isNotBlank()) "@$cleanUsername" else HandleHelper.formatHandleDisplay(rawTrimmed).ifBlank { rawTrimmed }
                }
            }
            val result = repository.resolveTarget(rawTrimmed, fallbackHandle)
            _searchHandleLoading.value = false
            if (result.isSuccess) {
                val resolved = result.getOrNull()
                if (resolved == null) {
                    emitSound(AppSoundEffect.ERROR)
                    _searchHandleError.value = if (isDirectUid) {
                        "No encontramos ningún usuario con el UID $displayQuery. Verifica los 9 dígitos o usa su @usuario."
                    } else {
                        "No encontramos a nadie con el usuario $displayQuery."
                    }
                } else {
                    emitSound(AppSoundEffect.SUCCESS)
                    _searchHandleResult.value = resolved.doc
                    if (resolved.usedFallback) {
                        _statusBanner.value = "No encontramos ese UID numérico, pero ubicamos a ${resolved.doc.handle}."
                    }
                }
            } else {
                val err = result.exceptionOrNull()
                emitSound(AppSoundEffect.ERROR)
                _searchHandleError.value = when (err) {
                    is IllegalArgumentException -> err.message ?: "No pudimos buscar ese @usuario o UID."
                    null -> "No pudimos buscar ese @usuario o UID."
                    else -> fmtErr(err, R.string.vm_err_search_username)
                }
            }
        }
    }

    fun clearHandleSearch() {
        _searchHandleResult.value = null
        _searchHandleError.value = null
    }

    fun unlinkPartner() {
        if (_unlinkBusy.value) return
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            .orEmpty()
        val hasStalePartner = !userProfile.value?.partnerUid.isNullOrBlank() ||
            !userProfile.value?.partnerHandle.isNullOrBlank()
        if (coupleId.isBlank() && !hasStalePartner) return
        val partnerUid = userProfile.value?.partnerUid?.takeIf { it.isNotBlank() }
            ?: coupleMembers.value.firstOrNull { it.userId.isNotBlank() && it.userId != currentUserId }?.userId
            .orEmpty()
        viewModelScope.launch {
            _unlinkBusy.value = true
            try {
                val res = repository.unlinkPartner(coupleId = coupleId, partnerUid = partnerUid)
                if (res.isSuccess) {
                    seededMessagesCoupleId = null
                    seededMembersCoupleId = ""
                    lastPartnerMoodKey = null
                    lastPartnerHugMillis = null
                    _seededUserProfile.value = _seededUserProfile.value?.copy(
                        coupleId = "",
                        partnerUid = "",
                        partnerHandle = "",
                        partnerLoveId = ""
                    )
                    runCatching { preferences.cachePartnerAvatar(null, null) }
                    com.example.amordiario.widget.AmorWidgetProvider.clearSessionData(appContext)
                    emitSound(AppSoundEffect.TAP)
                    _statusBanner.value = "Vínculo con tu pareja eliminado correctamente."
                } else {
                    emitSound(AppSoundEffect.ERROR)
                    val err = res.exceptionOrNull()
                    _statusBanner.value = if (err != null) {
                        "No se pudo desvincular (se mantuvo tu estado actual): ${fmtErr(err, R.string.vm_err_update_status)}"
                    } else {
                        "No se pudo desvincular la pareja. Verifica tu conexión."
                    }
                }
            } finally {
                _unlinkBusy.value = false
            }
        }
    }

    fun sendCoupleRequest(target: UserHandleDoc, mode: String) {
        viewModelScope.launch {
            val prof = userProfile.value
            val senderHandle = prof?.effectiveNormalizedUsername()?.ifBlank { "uid:${currentUserId.take(8)}" }
                ?: "uid:${currentUserId.take(8)}"
            val senderName = prof?.boyfriendName?.ifBlank { "Tú" } ?: "Tú"
            val res = repository.sendFriendshipRequest(
                targetHandleDoc = target,
                senderHandle = senderHandle,
                senderName = senderName,
                relationshipMode = mode
            )
            if (res.isSuccess) {
                emitSound(AppSoundEffect.MSG_SENT)
                triggerHearts()
                _searchHandleResult.value = null
                _searchHandleError.value = null
                _statusBanner.value = tr(R.string.vm_banner_request_sent_fmt, target.displayName, target.handle)
            } else {
                val err = res.exceptionOrNull()
                emitSound(AppSoundEffect.ERROR)
                _searchHandleError.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_send_request)
                } else {
                    "No se pudo enviar la solicitud."
                }
            }
        }
    }

    fun respondToCoupleRequest(request: FriendshipRequestDoc, accept: Boolean, mode: String) {
        viewModelScope.launch {
            val myName = userProfile.value?.boyfriendName ?: "Tú"
            val res = repository.respondToFriendshipRequest(
                request = request,
                accept = accept,
                selectedMode = mode,
                myDisplayName = myName
            )
            if (res.isSuccess) {
                if (accept) {
                    emitSound(AppSoundEffect.FRIEND_ACCEPT)
                    triggerHearts()
                    _statusBanner.value = "Solicitud aceptada. Esperando confirmación de ${request.fromName.ifBlank { "tu pareja" }} para completar el vínculo."
                } else {
                    emitSound(AppSoundEffect.FRIEND_REJECT)
                    _statusBanner.value = tr(R.string.vm_banner_request_declined_fmt, request.fromHandle)
                }
            } else {
                val err = res.exceptionOrNull()
                emitSound(AppSoundEffect.ERROR)
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_process_request)
                } else {
                    "No se pudo procesar la solicitud."
                }
            }
        }
    }

    fun cancelOutgoingRequest(requestId: String) {
        viewModelScope.launch {
            val res = repository.cancelOutgoingRequest(requestId)
            if (res.isSuccess) {
                emitSound(AppSoundEffect.TAP)
                _statusBanner.value = tr(R.string.vm_banner_request_cancelled)
            } else {
                val err = res.exceptionOrNull()
                emitSound(AppSoundEffect.ERROR)
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_cancel_request)
                } else {
                    "No se pudo cancelar la solicitud."
                }
            }
        }
    }

    fun refreshWatchConnectionStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            val count = com.example.amordiario.wear.PhoneWearSyncManager.checkConnectedWatchNodes(appContext)
            _watchConnectedNodes.value = count
        }
    }

    fun markWatchSynced() {
        viewModelScope.launch(Dispatchers.IO) {
            val uid = currentUserId.orEmpty()
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
                .orEmpty()
            val now = System.currentTimeMillis()
            if (coupleId.isNotBlank() && uid.isNotBlank()) {
                preferences.saveWatchLinkState(paired = true, ownerUid = uid, coupleId = coupleId, syncedAtMs = now)
            } else {
                preferences.saveWatchLastSyncMs(now)
            }
            refreshWatchConnectionStatus()
        }
    }

    fun unlinkWatchFromPhone() {
        viewModelScope.launch(Dispatchers.IO) {
            preferences.clearWatchLinkState()
            com.example.amordiario.wear.PhoneWearSyncManager.sendWatchUnlink(appContext)
            _watchConnectedNodes.value = com.example.amordiario.wear.PhoneWearSyncManager.checkConnectedWatchNodes(appContext)
            _statusBanner.value = tr(R.string.watch_pair_unlinked_ok)
            emitSound(AppSoundEffect.TAP)
        }
    }

    fun resetPairingCompletely(onDone: () -> Unit = {}) {
        if (_unlinkBusy.value || _isResettingPairing.value) return
        viewModelScope.launch {
            _unlinkBusy.value = true
            _isResettingPairing.value = true
            try {
                val activeCoupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                    ?: userProfile.value?.coupleId.orEmpty().trim()
                val myLoveId = userProfile.value?.myLoveId.orEmpty().trim()

                // 1. Unlink in Firestore FIRST while authenticated (respecting firestore.rules)
                val remoteRes = repository.unlinkPartner(
                    coupleId = activeCoupleId,
                    myLoveId = myLoveId,
                    clearAllRequests = true
                )
                if (remoteRes.isFailure) {
                    emitSound(AppSoundEffect.ERROR)
                    val err = remoteRes.exceptionOrNull()
                    _statusBanner.value = if (err != null) {
                        fmtErr(err, R.string.vm_err_update_status)
                    } else {
                        "No se pudo reiniciar el vínculo en la nube. Verifica tu conexión."
                    }
                    return@launch
                }

                // 2. Clear in-memory pairing & room state
                seededMessagesCoupleId = null
                knownMessageIds = emptySet()
                seededMemoriesCoupleId = null
                knownMemoryIds = emptySet()
                seededBlindCoupleId = null
                knownBlindIds = emptySet()
                seededMembersCoupleId = null
                lastPartnerMoodKey = null
                lastPartnerHugMillis = null
                lastObservedCoupleId = ""
                lastVerifiedCoupleRoom = null
                _seededUserProfile.value = _seededUserProfile.value?.copy(
                    coupleId = "",
                    partnerUid = "",
                    partnerHandle = "",
                    partnerLoveId = ""
                )
                _roomErrorMessage.value = null
                _searchHandleResult.value = null
                _searchHandleError.value = null

                // 3. Clear DataStore, local SharedPrefs, cached bg/avatar files, notifications, widget & Wear OS
                withContext(Dispatchers.IO) {
                    runCatching { preferences.resetAllLocalStateForNewPairing() }
                    runCatching { File(appContext.filesDir, "chat_bg.jpg").delete() }
                    runCatching { File(appContext.filesDir, "chat_bg.tmp").delete() }
                    runCatching { notificationManager.cancelAllNotifications() }
                    runCatching { com.example.amordiario.widget.AmorWidgetProvider.clearSessionData(appContext) }
                    runCatching { com.example.amordiario.wear.PhoneWearSyncManager.sendWatchReset(appContext) }
                }
                _watchConnectedNodes.value = withContext(Dispatchers.IO) {
                    com.example.amordiario.wear.PhoneWearSyncManager.checkConnectedWatchNodes(appContext)
                }
                _statusBanner.value = "Vínculo, caché y reloj reiniciados. Listo para vincular a una persona nueva."
                emitSound(AppSoundEffect.TAP)
                onDone()
            } finally {
                _unlinkBusy.value = false
                _isResettingPairing.value = false
            }
        }
    }

    fun updateRelationshipMode(mode: String) {
        emitSound(AppSoundEffect.CHIP_SELECT)
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        viewModelScope.launch {
            val res = repository.updateRelationshipMode(coupleId, mode)
            if (res.isSuccess) {
                val label = tr(if (mode == "nearby") R.string.vm_banner_rel_mode_nearby else R.string.vm_banner_rel_mode_distance)
                _statusBanner.value = tr(R.string.vm_banner_rel_mode_updated_fmt, label)
            } else {
                val err = res.exceptionOrNull()
                emitSound(AppSoundEffect.ERROR)
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_banner_rel_mode_failed)
                } else {
                    tr(R.string.vm_banner_rel_mode_failed)
                }
            }
        }
    }

    fun updateBatteryReading(percent: Int, isCharging: Boolean) {
        if (auth.currentUser?.uid != currentUserId || _isSigningOut.value || !_isAccountInitialized.value) return
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val hasMemberDoc = coupleMembers.value.any { it.userId == currentUserId }
        if (!hasMemberDoc) return

        val prevPct = lastSentBatteryPct
        val sameRoom = lastSentBatteryCoupleId == coupleId
        val unchanged = sameRoom &&
            lastSentCharging == isCharging &&
            prevPct != null &&
            abs(prevPct - percent) < 3
        if (unchanged) return

        lastSentBatteryPct = percent
        lastSentCharging = isCharging
        lastSentBatteryCoupleId = coupleId

        viewModelScope.launch {
            repository.updateMyBattery(coupleId, percent, isCharging)
        }
    }

    fun updateProfile(
        myName: String,
        partnerName: String,
        partnerNickname: String,
        anniversaryMillis: Long,
        reunionMillis: Long
    ) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        viewModelScope.launch {
            val result = repository.updateProfile(
                myName = myName,
                partnerName = partnerName,
                partnerNickname = partnerNickname,
                anniversaryMillis = anniversaryMillis,
                reunionMillis = reunionMillis,
                coupleId = coupleId
            )
            _statusBanner.value = if (result.isSuccess) {
                emitSound(AppSoundEffect.SUCCESS)
                triggerHearts()
                "Perfil de pareja actualizado ❤️"
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                if (err != null) fmtErr(err, R.string.vm_err_save_profile)
                else "Error al guardar perfil"
            }
        }
    }

    fun updatePet(
        species: String,
        petName: String,
        outfit: String,
        happinessDelta: Long = 0L,
        energyDelta: Long = 0L,
        hungerDelta: Long = 0L,
        fedNow: Boolean = false,
        bonusXpDelta: Long = 0L,
        forcedStatus: String? = null,
        resetLifecycle: Boolean = false,
        feedbackMessage: String? = null
    ) {
        viewModelScope.launch {
            if (auth.currentUser?.uid != currentUserId || _isSigningOut.value) {
                emitSound(AppSoundEffect.ERROR)
                _statusBanner.value = tr(R.string.vm_banner_signin_for_pet)
                return@launch
            }
            var coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            if (coupleId == null) {
                val initRes = repository.ensureUserInitialized()
                coupleId = initRes.getOrNull()?.coupleId?.takeIf { it.isNotBlank() }
            }
            if (coupleId == null) {
                emitSound(AppSoundEffect.ERROR)
                _statusBanner.value = tr(R.string.vm_banner_room_connecting)
                return@launch
            }
            val nowMs = System.currentTimeMillis()
            val currentRoom = coupleRoom.value
            val daysTogether = userProfile.value?.anniversaryMillis?.let {
                ((nowMs - it) / 86_400_000L).coerceAtLeast(1L)
            } ?: 1L
            val computed = PetLifecycleHelper.compute(currentRoom, daysTogether, nowMs)

            val newHappiness: Long
            val newEnergy: Long
            val newHunger: Long
            val newBonusXp: Long
            val newFedAt: Long?
            val newStatus: String?

            if (resetLifecycle) {
                newHappiness = 90L
                newEnergy = 90L
                newHunger = 90L
                newBonusXp = 0L
                newFedAt = nowMs
                newStatus = "active"
            } else {
                newHappiness = (computed.effectiveHappiness.toLong() + happinessDelta).coerceIn(5L, 100L)
                newEnergy = (computed.effectiveEnergy.toLong() + energyDelta).coerceIn(5L, 100L)
                val baseHunger = computed.effectiveHunger.toLong()
                newHunger = if (fedNow) {
                    (baseHunger + hungerDelta).coerceIn(45L, 100L)
                } else {
                    (baseHunger + hungerDelta).coerceIn(5L, 100L)
                }
                newBonusXp = ((currentRoom?.petStageBonusXp ?: 0L) + bonusXpDelta).coerceIn(0L, 100000L)
                newFedAt = if (fedNow) nowMs else null
                newStatus = forcedStatus ?: if (fedNow) "active" else null
            }

            val result = repository.updatePet(
                coupleId = coupleId,
                species = species,
                petName = petName,
                outfit = outfit,
                happiness = newHappiness,
                energy = newEnergy,
                hunger = newHunger,
                lastFedAtMillis = newFedAt,
                lastCaredAtMillis = nowMs,
                stageBonusXp = newBonusXp,
                petStatus = newStatus
            )
            if (result.isSuccess) {
                val coinReward = when {
                    resetLifecycle -> 0L
                    fedNow -> 8L
                    bonusXpDelta >= 5L -> 8L
                    bonusXpDelta > 0L -> 5L
                    else -> 0L
                }
                if (coinReward > 0L) {
                    repository.awardPetCoins(coupleId, coinReward)
                }
                if (happinessDelta > 0L || energyDelta > 0L || hungerDelta > 0L || resetLifecycle) {
                    triggerHearts()
                }
                if (!feedbackMessage.isNullOrBlank()) {
                    emitSound(AppSoundEffect.SUCCESS)
                    _statusBanner.value = feedbackMessage
                } else {
                    emitSound(AppSoundEffect.TAP)
                }
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_update_pet)
                } else {
                    "No se pudo actualizar la mascota"
                }
            }
        }
    }

    fun purchaseOrEquipPetOutfit(outfit: PetOutfit) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        viewModelScope.launch {
            val res = repository.purchaseOrEquipOutfit(
                coupleId = coupleId,
                outfitKey = outfit.key,
                priceCoins = outfit.priceCoins.toLong()
            )
            if (res.isSuccess) {
                val newlyPurchased = res.getOrNull() == true
                emitSound(AppSoundEffect.SUCCESS)
                triggerHearts()
                _statusBanner.value = if (newlyPurchased) {
                    "¡Compraste y equipaste ${outfit.displayName} ${outfit.emoji}! 🛍️✨"
                } else {
                    "¡Equipaste ${outfit.displayName} ${outfit.emoji}! 🐾"
                }
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_equip_accessory)
                } else {
                    "No se pudo equipar el accesorio"
                }
            }
        }
    }

    fun unlockOrSwitchPet(
        speciesKey: String,
        petName: String,
        outfitKey: String,
        opId: String = com.example.amordiario.data.PetEconomyHelper.newOpId(),
        onDone: ((Boolean, String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            if (auth.currentUser?.uid != currentUserId || _isSigningOut.value) {
                val msg = tr(R.string.vm_banner_signin_for_pet)
                emitSound(AppSoundEffect.ERROR)
                _statusBanner.value = msg
                onDone?.invoke(false, msg)
                return@launch
            }
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            if (coupleId == null) {
                val pending = com.example.amordiario.data.PetEconomyHelper.decodePendingOps(
                    preferences.getPendingPetOpsJson()
                ).toMutableList()
                if (pending.none { it.opId == opId }) {
                    pending.add(
                        com.example.amordiario.data.PendingPetOp(
                            opId = opId,
                            speciesKey = speciesKey.trim().lowercase(),
                            petName = petName.trim().take(40),
                            outfitKey = outfitKey.trim().lowercase().ifBlank { "crown" },
                            createdAtMs = System.currentTimeMillis()
                        )
                    )
                    preferences.savePendingPetOpsJson(
                        com.example.amordiario.data.PetEconomyHelper.encodePendingOps(pending)
                    )
                }
                val msg = "Sin conexión: cambio guardado en cola para sincronizar (${opId.takeLast(6)})."
                emitSound(AppSoundEffect.TAP)
                _statusBanner.value = msg
                onDone?.invoke(false, msg)
                return@launch
            }

            val memberUids = coupleRoom.value?.memberUids.orEmpty()
            val res = repository.unlockOrSwitchPet(
                coupleId = coupleId,
                memberUids = memberUids,
                speciesKey = speciesKey,
                petName = petName,
                outfitKey = outfitKey,
                opId = opId
            )
            val tx = res.getOrNull()
            when {
                tx is com.example.amordiario.data.PetTxResult.Success -> {
                    val sp = com.example.amordiario.data.PetSpecies.entries.firstOrNull { it.key == tx.snapshot.activePetId }
                        ?: com.example.amordiario.data.PetSpecies.CHICK
                    val cleanName = petName.trim().ifBlank { sp.displayName }
                    val pending = com.example.amordiario.data.PetEconomyHelper.decodePendingOps(
                        preferences.getPendingPetOpsJson()
                    ).filterNot { it.opId == opId }
                    preferences.savePendingPetOpsJson(
                        com.example.amordiario.data.PetEconomyHelper.encodePendingOps(pending)
                    )
                    emitSound(AppSoundEffect.SUCCESS)
                    triggerHearts()
                    val msg = when {
                        tx.alreadyProcessed -> "Cambio ya sincronizado: $cleanName (${sp.displayName})."
                        tx.newlyUnlocked -> "¡Desbloqueaste a ${sp.displayName} ${sp.emoji} por ${tx.chargedCoins} monedas y ahora es $cleanName! 🐾"
                        else -> "¡Activaste a $cleanName (${sp.displayName}) ${sp.emoji}! 🐾"
                    }
                    _statusBanner.value = msg
                    onDone?.invoke(true, msg)
                }
                tx is com.example.amordiario.data.PetTxResult.InsufficientCoins -> {
                    val msg = "Necesitas ${tx.needed} monedas 🪙 (tienes ${tx.have})."
                    emitSound(AppSoundEffect.ERROR)
                    _statusBanner.value = msg
                    onDone?.invoke(false, msg)
                }
                tx is com.example.amordiario.data.PetTxResult.InvalidSpecies -> {
                    val msg = "Mascota no válida."
                    emitSound(AppSoundEffect.ERROR)
                    _statusBanner.value = msg
                    onDone?.invoke(false, msg)
                }
                else -> {
                    val err = res.exceptionOrNull()
                    val errText = err?.message.orEmpty().lowercase()
                    val looksTransient = errText.contains("unavailable") || errText.contains("offline") ||
                        errText.contains("network") || errText.contains("timeout")
                    if (looksTransient) {
                        val pending = com.example.amordiario.data.PetEconomyHelper.decodePendingOps(
                            preferences.getPendingPetOpsJson()
                        ).toMutableList()
                        if (pending.none { it.opId == opId }) {
                            pending.add(
                                com.example.amordiario.data.PendingPetOp(
                                    opId = opId,
                                    speciesKey = speciesKey.trim().lowercase(),
                                    petName = petName.trim().take(40),
                                    outfitKey = outfitKey.trim().lowercase().ifBlank { "crown" },
                                    createdAtMs = System.currentTimeMillis()
                                )
                            )
                            preferences.savePendingPetOpsJson(
                                com.example.amordiario.data.PetEconomyHelper.encodePendingOps(pending)
                            )
                        }
                    }
                    val msg = if (looksTransient) {
                        "No se pudo guardar ahora; se revirtió el cambio y quedó en cola."
                    } else if (err != null) {
                        fmtErr(err, R.string.vm_err_update_pet)
                    } else {
                        "No se pudo guardar la mascota; se revirtió el cambio."
                    }
                    emitSound(AppSoundEffect.ERROR)
                    _statusBanner.value = msg
                    onDone?.invoke(false, msg)
                }
            }
        }
    }

    fun flushPendingPetOps() {
        viewModelScope.launch {
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
                ?: return@launch
            val pending = com.example.amordiario.data.PetEconomyHelper.decodePendingOps(
                preferences.getPendingPetOpsJson()
            )
            if (pending.isEmpty()) return@launch
            val memberUids = coupleRoom.value?.memberUids.orEmpty()
            val remaining = mutableListOf<com.example.amordiario.data.PendingPetOp>()
            for (op in pending) {
                val res = repository.unlockOrSwitchPet(
                    coupleId = coupleId,
                    memberUids = memberUids,
                    speciesKey = op.speciesKey,
                    petName = op.petName,
                    outfitKey = op.outfitKey,
                    opId = op.opId
                )
                if (res.isFailure) {
                    remaining.add(op)
                }
            }
            preferences.savePendingPetOpsJson(
                com.example.amordiario.data.PetEconomyHelper.encodePendingOps(remaining)
            )
        }
    }

    fun setBondMode(mode: BondMode) {
        emitSound(AppSoundEffect.CHIP_SELECT)
        viewModelScope.launch {
            preferences.setBondMode(mode)
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            if (!coupleId.isNullOrBlank()) {
                val encoded = BondModeHelper.encode(mode, coupleRoom.value?.coupleTastes.orEmpty())
                repository.updateCoupleTastes(coupleId, encoded)
            }
            _statusBanner.value = tr(R.string.vm_banner_active_mode_fmt, mode.emoji, mode.label)
        }
    }

    fun updateCoupleTastes(tastesCsv: String) {
        viewModelScope.launch {
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
                ?: return@launch
            val encoded = BondModeHelper.encode(bondMode.value, tastesCsv)
            val result = repository.updateCoupleTastes(coupleId, encoded)
            _statusBanner.value = if (result.isSuccess) {
                emitSound(AppSoundEffect.SUCCESS)
                triggerHearts()
                "¡Gustos guardados en la nube! ✨"
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                if (err != null) fmtErr(err, R.string.vm_err_save_tastes)
                else "Error al guardar gustos"
            }
        }
    }

    fun saveRecipe(title: String, ingredients: String, notes: String?, emoji: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        viewModelScope.launch {
            val res = repository.saveRecipe(coupleId, members, title, ingredients, notes, emoji)
            if (res.isSuccess) {
                emitSound(AppSoundEffect.SUCCESS)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_recipe_saved)
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_save_recipe) else null
            }
        }
    }

    fun toggleRecipeStatus(recipeId: String, currentStatus: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || recipeId.isBlank()) return
        viewModelScope.launch {
            val res = repository.toggleRecipeStatus(coupleId, recipeId, currentStatus)
            if (res.isSuccess && currentStatus != "completed") {
                emitSound(AppSoundEffect.SUCCESS)
                repository.awardPetCoins(coupleId, 12L)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_recipe_cooked)
            } else if (res.isSuccess) {
                emitSound(AppSoundEffect.SWITCH_TOGGLE)
            } else if (res.isFailure) {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_update_recipe) else null
            }
        }
    }

    fun deleteRecipe(recipeId: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || recipeId.isBlank()) return
        viewModelScope.launch {
            val res = repository.deleteRecipe(coupleId, recipeId)
            if (res.isSuccess) {
                emitSound(AppSoundEffect.TAP)
            } else if (res.isFailure) {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_delete_recipe) else null
            }
        }
    }

    fun saveWishlistItem(title: String, details: String?, category: String, emoji: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        viewModelScope.launch {
            val res = repository.saveWishlistItem(coupleId, members, title, details, category, emoji)
            if (res.isSuccess) {
                emitSound(AppSoundEffect.SUCCESS)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_wish_added)
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_save_wish) else null
            }
        }
    }

    fun toggleWishlistStatus(itemId: String, currentStatus: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || itemId.isBlank()) return
        viewModelScope.launch {
            val res = repository.toggleWishlistStatus(coupleId, itemId, currentStatus)
            if (res.isSuccess && currentStatus != "completed") {
                emitSound(AppSoundEffect.SUCCESS)
                repository.awardPetCoins(coupleId, 15L)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_wish_done)
            } else if (res.isSuccess) {
                emitSound(AppSoundEffect.SWITCH_TOGGLE)
            } else if (res.isFailure) {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_update_wish) else null
            }
        }
    }

    fun deleteWishlistItem(itemId: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || itemId.isBlank()) return
        viewModelScope.launch {
            val res = repository.deleteWishlistItem(coupleId, itemId)
            if (res.isSuccess) {
                emitSound(AppSoundEffect.TAP)
            } else if (res.isFailure) {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_delete_wish) else null
            }
        }
    }

    fun discoverCouplePlaces(category: RomanticSpotCategory) {
        emitSound(AppSoundEffect.CHIP_SELECT)
        mapsJob?.cancel()
        val selfStatus = coupleMembers.value.firstOrNull { it.userId == currentUserId }
        val cityLabel = selfStatus?.cityLabel?.takeIf { it.isNotBlank() }
        val ideas = CoupleContentRepository.spotsForCategory(category.id)
        val places = ideas.map { idea ->
            val query = CoupleContentRepository.buildCoupleMapsQuery(idea.mapsSearchTerms, cityLabel)
            GroundedMapPlace(
                title = "${idea.emoji} ${idea.title} · ${idea.spotType}",
                uri = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}",
                placeId = idea.id
            )
        }
        val locationLabel = cityLabel ?: "tu ubicación"
        _mapsDiscoveryState.value = MapsDiscoveryState.Success(
            result = GoogleMapsDiscoveryResult(
                summaryText = "Sugerencias seleccionadas de ${category.title.lowercase()} cerca de $locationLabel para ir en pareja:",
                places = places
            ),
            categoryTitle = category.title
        )
    }

    fun saveSpotAsCouplePlan(title: String, details: String, category: String, emoji: String) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        viewModelScope.launch {
            val wishRes = repository.saveWishlistItem(
                coupleId = coupleId,
                memberUids = members,
                title = title,
                details = details,
                category = category,
                emoji = emoji
            )
            val memRes = repository.saveMemory(
                coupleId = coupleId,
                memberUids = members,
                memoryType = "plan",
                title = title,
                body = details,
                category = category,
                emoji = emoji,
                eventTimestamp = System.currentTimeMillis()
            )
            if (wishRes.isSuccess || memRes.isSuccess) {
                emitSound(AppSoundEffect.SUCCESS)
                repository.awardPetCoins(coupleId, 8L)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_place_saved)
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = wishRes.exceptionOrNull() ?: memRes.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_save_plan) else null
            }
        }
    }

    fun updateMyMood(emoji: String, label: String, note: String?, timeSlot: String? = null) {
        emitSound(AppSoundEffect.CHIP_SELECT)
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val selfStatus = coupleMembers.value.firstOrNull { it.userId == currentUserId }
        val displayName = userProfile.value?.boyfriendName ?: "Tú"

        viewModelScope.launch {
            val result = repository.updateMyMoodAndLocation(
                coupleId = coupleId,
                memberUids = members,
                displayName = displayName,
                moodEmoji = emoji,
                moodLabel = label,
                moodNote = note,
                latitude = selfStatus?.latitude,
                longitude = selfStatus?.longitude,
                cityLabel = selfStatus?.cityLabel,
                locationShared = selfStatus?.locationShared ?: false
            )
            if (result.isSuccess) {
                recordGentleConnectionDay()
                repository.saveMemory(
                    coupleId = coupleId,
                    memberUids = members,
                    memoryType = "mood_log",
                    title = label,
                    body = note?.trim()?.takeIf { it.isNotBlank() } ?: label,
                    category = timeSlot,
                    emoji = emoji,
                    eventTimestamp = System.currentTimeMillis()
                )
                repository.awardPetCoins(coupleId, 6L)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_mood_saved_fmt, emoji, label)
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_update_status)
                } else {
                    "No se pudo actualizar estado"
                }
            }
        }
    }

    fun updateMyLocation(latitude: Double, longitude: Double, cityLabel: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val selfStatus = coupleMembers.value.firstOrNull { it.userId == currentUserId }
        val displayName = userProfile.value?.boyfriendName ?: "Tú"

        viewModelScope.launch {
            val result = repository.updateMyMoodAndLocation(
                coupleId = coupleId,
                memberUids = members,
                displayName = displayName,
                moodEmoji = selfStatus?.moodEmoji ?: "🥰",
                moodLabel = selfStatus?.moodLabel ?: "Feliz contigo",
                moodNote = selfStatus?.moodNote,
                latitude = latitude,
                longitude = longitude,
                cityLabel = cityLabel,
                locationShared = true,
                locationUpdatedAtMillis = System.currentTimeMillis()
            )
            if (result.isSuccess) {
                triggerHearts()
                emitSound(GameSoundEffect.SUCCESS)
                _statusBanner.value = tr(R.string.vm_banner_gps_updated_fmt, cityLabel)
            } else {
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_save_gps)
                } else {
                    "Error al guardar GPS"
                }
            }
        }
    }

    fun setPresenceOnline(online: Boolean) {
        if (auth.currentUser?.uid != currentUserId || _isSigningOut.value || !_isAccountInitialized.value) return
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        if (coupleMembers.value.none { it.userId == currentUserId }) return
        viewModelScope.launch {
            repository.updateMyPresence(
                coupleId = coupleId,
                onlineNow = online,
                lastActiveAtMillis = System.currentTimeMillis(),
                typingUntilMillis = if (!online) 0L else null,
                readReceiptsEnabled = readReceiptsEnabled.value
            )
        }
    }

    fun setTypingActive(active: Boolean) {
        typingAutoClearJob?.cancel()
        typingAutoClearJob = null
        if (auth.currentUser?.uid != currentUserId || _isSigningOut.value || !_isAccountInitialized.value) return
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        if (coupleMembers.value.none { it.userId == currentUserId }) return
        val now = System.currentTimeMillis()
        if (active) {
            typingAutoClearJob = viewModelScope.launch {
                delay(3500L)
                typingAutoClearJob = null
                setTypingActive(false)
            }
            if (now - lastTypingWriteMillis < 2000L) return
            lastTypingWriteMillis = now
        } else {
            if (lastTypingWriteMillis == 0L) return
            lastTypingWriteMillis = 0L
        }
        viewModelScope.launch {
            repository.updateMyPresence(
                coupleId = coupleId,
                onlineNow = true,
                lastActiveAtMillis = now,
                typingUntilMillis = if (active) now + 5000L else 0L
            )
        }
    }

    fun markChatAsRead(latestTimestampMillis: Long) {
        if (!readReceiptsEnabled.value || latestTimestampMillis <= lastReadSentMillis) return
        if (auth.currentUser?.uid != currentUserId || _isSigningOut.value || !_isAccountInitialized.value) return
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        if (coupleMembers.value.none { it.userId == currentUserId }) return
        lastReadSentMillis = latestTimestampMillis
        viewModelScope.launch {
            repository.updateMyPresence(
                coupleId = coupleId,
                lastReadChatMillis = latestTimestampMillis,
                readReceiptsEnabled = true
            )
        }
    }

    fun setReadReceiptsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setReadReceiptsEnabled(enabled)
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            if (!coupleId.isNullOrBlank() && coupleMembers.value.any { it.userId == currentUserId }) {
                repository.updateMyPresence(
                    coupleId = coupleId,
                    readReceiptsEnabled = enabled
                )
            }
        }
    }

    fun sendVirtualHug() {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val senderName = userProfile.value?.boyfriendName ?: "Tú"
        val isFriends = bondMode.value == BondMode.FRIENDS

        viewModelScope.launch {
            repository.sendVirtualHug(coupleId)
            repository.sendChatMessage(
                coupleId = coupleId,
                memberUids = members,
                senderName = senderName,
                messageText = if (isFriends) {
                    "¡Te envié un Abrazo Virtual y buena vibra! 🫂🤝"
                } else {
                    "¡Te envié un Abrazo Virtual enorme a través de la distancia! 🫂💞"
                },
                stickerEmoji = "🫂",
                msgType = "hug"
            )
            emitSound(GameSoundEffect.HEARTBEAT)
            triggerHearts()
            _statusBanner.value = if (isFriends) {
                "🫂 Abrazo Virtual enviado a tu amistad"
            } else {
                "🫂 Abrazo Virtual enviado a tu pareja"
            }
        }
    }

    fun sendQuickAffectionFromWatch(emoji: String = "💖", note: String = "") {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val senderName = userProfile.value?.boyfriendName ?: "Tú"
        val cleanEmoji = emoji.ifBlank { "💖" }
        val cleanNote = note.trim()

        viewModelScope.launch {
            repository.sendVirtualHug(coupleId)
            repository.sendChatMessage(
                coupleId = coupleId,
                memberUids = members,
                senderName = senderName,
                messageText = if (cleanNote.isNotBlank()) {
                    "⌚ $cleanEmoji $cleanNote"
                } else {
                    "⌚ $cleanEmoji Toque de cariño desde el reloj"
                },
                stickerEmoji = cleanEmoji,
                msgType = "hug"
            )
            emitSound(GameSoundEffect.HEARTBEAT)
            triggerHearts()
            _statusBanner.value = tr(R.string.vm_banner_affection_watch_fmt, cleanEmoji)
        }
    }

    private fun persistOutboxAsync(items: List<PendingChatMessage>) {
        viewModelScope.launch {
            outboxPersistMutex.withLock {
                preferences.saveChatOutboxJson(PendingChatMessage.encodeList(items))
            }
        }
    }

    private suspend fun upsertOutboxEntry(item: PendingChatMessage) {
        val next = (_allPendingChatMessages.value.filterNot { it.id == item.id } + item).takeLast(30)
        _allPendingChatMessages.value = next
        outboxPersistMutex.withLock {
            preferences.saveChatOutboxJson(PendingChatMessage.encodeList(next))
        }
    }

    private suspend fun removeOutboxEntry(msgId: String) {
        val next = _allPendingChatMessages.value.filterNot { it.id == msgId }
        if (next.size != _allPendingChatMessages.value.size) {
            _allPendingChatMessages.value = next
            outboxPersistMutex.withLock {
                preferences.saveChatOutboxJson(PendingChatMessage.encodeList(next))
            }
        }
    }

    private suspend fun deliverPendingChatEntry(
        entry: PendingChatMessage,
        silentErrorBanner: Boolean = false
    ): Boolean {
        val online = NetworkStatusMonitor.isCurrentlyOnline(appContext)
        if (!online) {
            upsertOutboxEntry(entry.copy(status = PendingChatMessage.STATUS_OFFLINE))
            if (!silentErrorBanner) {
                _statusBanner.value = tr(R.string.chat_outbox_saved_offline)
            }
            return false
        }
        upsertOutboxEntry(entry.copy(status = PendingChatMessage.STATUS_PENDING))
        val members = coupleRoom.value?.memberUids?.ifEmpty { listOf(currentUserId) } ?: listOf(currentUserId)
        val result = repository.sendChatMessage(
            coupleId = entry.coupleId,
            memberUids = members,
            senderName = entry.senderName,
            messageText = entry.messageText,
            stickerEmoji = entry.stickerEmoji,
            msgType = entry.msgType,
            audioBase64 = entry.audioBase64,
            audioDurationSec = entry.audioDurationSec,
            imageBase64 = entry.imageBase64,
            mediaUrl = entry.mediaUrl,
            replyToId = entry.replyToId,
            replyToSenderName = entry.replyToSenderName,
            replyToPreview = entry.replyToPreview,
            messageId = entry.id
        )
        return if (result.isSuccess) {
            removeOutboxEntry(entry.id)
            recordGentleConnectionDay()
            val isLetterSent = entry.msgType == "letter" || entry.messageText.startsWith("[CARTA_ROMANTICA]:")
            emitSound(
                when {
                    entry.msgType == "hug" -> GameSoundEffect.HEARTBEAT
                    entry.msgType == "voice" -> GameSoundEffect.WHISPER
                    isLetterSent -> GameSoundEffect.LETTER_SENT
                    else -> GameSoundEffect.MSG_SENT
                }
            )
            if (entry.msgType != "text") {
                triggerHearts()
            }
            true
        } else {
            upsertOutboxEntry(entry.copy(status = PendingChatMessage.STATUS_FAILED))
            if (!silentErrorBanner) {
                emitSound(GameSoundEffect.ERROR)
                _statusBanner.value = tr(R.string.chat_outbox_retry_hint)
            }
            false
        }
    }

    fun sendChatMessage(
        text: String,
        stickerEmoji: String? = null,
        msgType: String = "text",
        audioBase64: String? = null,
        audioDurationSec: Long? = null,
        imageBase64: String? = null,
        mediaUrl: String? = null,
        replyToId: String? = null,
        replyToSenderName: String? = null,
        replyToPreview: String? = null
    ) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val senderName = userProfile.value?.boyfriendName ?: "Tú"
        setTypingActive(false)
        val msgId = UUID.randomUUID().toString().replace("-", "").take(24)
        val pending = PendingChatMessage(
            id = msgId,
            coupleId = coupleId,
            senderUid = currentUserId,
            senderName = senderName,
            messageText = text,
            stickerEmoji = stickerEmoji,
            msgType = msgType,
            audioBase64 = audioBase64,
            audioDurationSec = audioDurationSec,
            imageBase64 = imageBase64,
            mediaUrl = mediaUrl,
            replyToId = replyToId,
            replyToSenderName = replyToSenderName,
            replyToPreview = replyToPreview,
            createdAtMs = System.currentTimeMillis(),
            status = PendingChatMessage.STATUS_PENDING
        )
        viewModelScope.launch {
            deliverPendingChatEntry(pending, silentErrorBanner = false)
        }
    }

    fun retryPendingChatMessage(msgId: String) {
        val entry = _allPendingChatMessages.value.firstOrNull { it.id == msgId } ?: return
        viewModelScope.launch {
            val ok = deliverPendingChatEntry(entry, silentErrorBanner = false)
            if (ok) {
                _statusBanner.value = tr(R.string.chat_outbox_sent_ok)
            }
        }
    }

    fun discardPendingChatMessage(msgId: String) {
        viewModelScope.launch {
            removeOutboxEntry(msgId)
        }
    }

    fun flushPendingChatMessages() {
        val activeCoupleId = userProfile.value?.coupleId.orEmpty()
        if (activeCoupleId.isBlank()) return
        if (!NetworkStatusMonitor.isCurrentlyOnline(appContext)) return
        viewModelScope.launch {
            if (!pendingFlushMutex.tryLock()) return@launch
            try {
                val queue = _allPendingChatMessages.value.filter {
                    it.senderUid == currentUserId && it.coupleId == activeCoupleId
                }
                var sentCount = 0
                for (item in queue) {
                    if (!NetworkStatusMonitor.isCurrentlyOnline(appContext)) break
                    if (deliverPendingChatEntry(item, silentErrorBanner = true)) {
                        sentCount += 1
                    }
                }
                if (sentCount > 0) {
                    _statusBanner.value = tr(R.string.chat_outbox_flushed_fmt, sentCount)
                }
            } finally {
                pendingFlushMutex.unlock()
            }
        }
    }

    fun playWhisperCueSound() {
        emitSound(GameSoundEffect.WHISPER)
    }

    fun playHeartbeatSound() {
        emitSound(GameSoundEffect.HEARTBEAT)
    }

    fun toggleMessageHeart(msg: CoupleChatMessageDoc) {
        val current = msg.reactionEmoji ?: if (msg.heartReaction) "❤️" else null
        reactToChatMessage(msg, if (current == null) "❤️" else current)
    }

    fun reactToChatMessage(msg: CoupleChatMessageDoc, emoji: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || msg.id.isBlank()) return
        val currentEmoji = msg.reactionEmoji ?: if (msg.heartReaction) "❤️" else null
        val nextEmoji = if (currentEmoji == emoji) null else emoji
        viewModelScope.launch {
            val result = repository.reactToChatMessage(coupleId, msg.id, nextEmoji)
            if (result.isSuccess) {
                when (nextEmoji) {
                    "❤️", "🫂", "🥰" -> emitSound(GameSoundEffect.HEARTBEAT)
                    null -> emitSound(GameSoundEffect.TAP)
                    else -> emitSound(GameSoundEffect.CHAT_REACTION)
                }
            } else {
                emitSound(GameSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_react_message) else null
            }
        }
    }

    fun voteChatPoll(pollId: String, optionIndex: Int) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || pollId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val safePoll = pollId.replace(Regex("[^a-zA-Z0-9_-]"), "").take(48)
        val safeUid = currentUserId.replace(Regex("[^a-zA-Z0-9_-]"), "").take(48)
        val docId = "pollvote_${safePoll}_$safeUid"
        val knownExists = memories.value.any { it.id == docId }
        viewModelScope.launch {
            val result = repository.voteChatPoll(
                coupleId = coupleId,
                memberUids = members,
                pollId = pollId,
                optionIndex = optionIndex,
                knownExists = knownExists
            )
            if (result.isSuccess) {
                emitSound(GameSoundEffect.CHIP_SELECT)
            } else {
                emitSound(GameSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_react_message) else null
            }
        }
    }

    fun editChatMessage(msg: CoupleChatMessageDoc, newText: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || msg.id.isBlank()) return
        if (msg.senderUid != currentUserId) {
            emitSound(GameSoundEffect.ERROR)
            _statusBanner.value = "Solo puedes editar tus propios mensajes."
            return
        }
        val cleanText = newText.trim().take(4000)
        if (cleanText.isBlank()) {
            emitSound(GameSoundEffect.ERROR)
            _statusBanner.value = "El mensaje no puede estar vacío."
            return
        }
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val editedAt = System.currentTimeMillis()
        val prevLocal = _localChatEdits.value[msg.id]
        val optimistic = CoupleMemoryDoc(
            id = "cedit_${msg.id.take(110)}",
            coupleId = coupleId,
            authorUid = currentUserId,
            memberUids = members,
            memoryType = "tastes",
            title = msg.id,
            body = cleanText,
            category = "chat_edit",
            eventTimestamp = editedAt
        )
        _localChatEdits.value = _localChatEdits.value + (msg.id to optimistic)
        viewModelScope.launch {
            val editKnownExists = memories.value.any { it.id == "cedit_${msg.id.take(110)}" }
            val result = repository.editChatMessage(
                coupleId = coupleId,
                memberUids = members,
                messageId = msg.id,
                newText = cleanText,
                editedAtMillis = editedAt,
                knownExists = editKnownExists
            )
            if (result.isSuccess) {
                emitSound(GameSoundEffect.SUCCESS)
            } else {
                _localChatEdits.value = if (prevLocal != null) {
                    _localChatEdits.value + (msg.id to prevLocal)
                } else {
                    _localChatEdits.value - msg.id
                }
                emitSound(GameSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                _statusBanner.value = err?.let { fmtErr(it, R.string.vm_err_send_message) }
                    ?: "No se pudo editar el mensaje"
            }
        }
    }

    fun deleteChatMessage(msg: CoupleChatMessageDoc) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || msg.id.isBlank()) return
        if (msg.senderUid != currentUserId) {
            emitSound(GameSoundEffect.ERROR)
            _statusBanner.value = "Solo puedes borrar tus propios mensajes."
            return
        }
        _pendingDeletedMessageIds.value = _pendingDeletedMessageIds.value + msg.id
        viewModelScope.launch {
            val result = repository.deleteChatMessage(coupleId, msg.id)
            if (result.isSuccess) {
                _localChatEdits.value = _localChatEdits.value - msg.id
                emitSound(GameSoundEffect.CHIP_SELECT)
            } else {
                _pendingDeletedMessageIds.value = _pendingDeletedMessageIds.value - msg.id
                emitSound(GameSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                _statusBanner.value = err?.let { fmtErr(it, R.string.vm_err_send_message) }
                    ?: "No se pudo borrar el mensaje"
            }
        }
    }

    fun updateMyAvatar(avatarBase64: String?, photoUrl: String? = auth.currentUser?.photoUrl?.toString()) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
        val cleanB64 = avatarBase64?.trim()?.ifBlank { null }
        if (cleanB64 != null && cleanB64.length > 120_000) {
            emitSound(GameSoundEffect.ERROR)
            _statusBanner.value = "La foto es demasiado grande (máximo 120 KB en base64). Elige otra."
            return
        }
        val resolvedPhotoUrl = if (cleanB64 == null && photoUrl.isNullOrBlank()) {
            auth.currentUser?.photoUrl?.toString()?.take(500)?.ifBlank { null }
        } else {
            photoUrl?.take(500)?.ifBlank { null }
        }
        viewModelScope.launch {
            val result = repository.updateMyAvatar(coupleId, cleanB64, resolvedPhotoUrl)
            if (result.isSuccess) {
                runCatching { preferences.cacheSelfAvatar(cleanB64, resolvedPhotoUrl) }
                _seededUserProfile.value = _seededUserProfile.value?.copy(
                    avatarBase64 = cleanB64,
                    photoUrl = resolvedPhotoUrl
                )
                emitSound(GameSoundEffect.SUCCESS)
                triggerHearts()
                _statusBanner.value = if (cleanB64 != null) {
                    "Tu foto de perfil se actualizó 📸💖"
                } else {
                    "Foto de perfil restaurada ✨"
                }
            } else {
                emitSound(GameSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_update_photo) else null
            }
        }
    }

    fun setChatBackgroundPreset(preset: String) {
        val cleanPreset = when (preset.trim().lowercase()) {
            "night", "sunset", "mesh" -> preset.trim().lowercase()
            else -> "default"
        }
        val now = System.currentTimeMillis()
        val selfName = coupleMembers.value.firstOrNull { it.userId == currentUserId }?.displayName
            ?: userProfile.value?.boyfriendName?.takeIf { it.isNotBlank() }
            ?: "Tú"
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching { File(appContext.filesDir, "chat_bg.jpg").delete() }
            }
            preferences.setChatBackgroundConfig(cleanPreset, now, selfName, null)
            val coupleId = userProfile.value?.coupleId.orEmpty()
            if (coupleId.isNotBlank()) {
                val safeUid = currentUserId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80).ifBlank { "user" }
                val knownExists = memories.value.any { it.id == "chatbg_$safeUid" }
                val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
                val res = repository.saveChatBgConfig(
                    coupleId = coupleId,
                    memberUids = members,
                    preset = cleanPreset,
                    imageBase64 = null,
                    updatedAtMillis = now,
                    authorName = selfName,
                    knownExists = knownExists
                )
                if (res.isFailure) {
                    emitSound(GameSoundEffect.ERROR)
                    _statusBanner.value = "Guardado localmente; error al sincronizar fondo"
                    return@launch
                }
            }
            emitSound(if (cleanPreset == "default") GameSoundEffect.TAP else GameSoundEffect.SUCCESS)
            _statusBanner.value = if (cleanPreset == "default") "Fondo del chat restaurado" else "Fondo del chat actualizado"
        }
    }

    fun setChatBackgroundFromUri(uri: Uri) {
        val now = System.currentTimeMillis()
        val selfName = coupleMembers.value.firstOrNull { it.userId == currentUserId }?.displayName
            ?: userProfile.value?.boyfriendName?.takeIf { it.isNotBlank() }
            ?: "Tú"
        viewModelScope.launch {
            val savedResult = withContext(Dispatchers.IO) {
                runCatching {
                    val rawBytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: return@runCatching null
                    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
                    var sample = 1
                    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                    while (maxDim / sample > 960) sample *= 2
                    val decoded = android.graphics.BitmapFactory.decodeByteArray(
                        rawBytes,
                        0,
                        rawBytes.size,
                        android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                    ) ?: return@runCatching null

                    val attempts = listOf(720 to 74, 640 to 62, 540 to 54, 480 to 46)
                    var bestBytes: ByteArray? = null
                    var bestB64 = ""
                    for ((maxSide, quality) in attempts) {
                        val scale = minOf(1f, maxSide.toFloat() / maxOf(decoded.width, decoded.height).coerceAtLeast(1))
                        val w = (decoded.width * scale).toInt().coerceAtLeast(1)
                        val h = (decoded.height * scale).toInt().coerceAtLeast(1)
                        val scaled = if (w == decoded.width && h == decoded.height) decoded else android.graphics.Bitmap.createScaledBitmap(decoded, w, h, true)
                        val baos = java.io.ByteArrayOutputStream()
                        scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, baos)
                        if (scaled !== decoded) scaled.recycle()
                        val bytes = baos.toByteArray()
                        val b64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                        if (b64.length <= 220_000) {
                            bestBytes = bytes
                            bestB64 = b64
                            break
                        }
                        if (bestBytes == null || b64.length < bestB64.length) {
                            bestBytes = bytes
                            bestB64 = b64
                        }
                    }
                    decoded.recycle()
                    val finalBytes = bestBytes ?: return@runCatching null
                    val dest = File(appContext.filesDir, "chat_bg.jpg")
                    val tmp = File(appContext.filesDir, "chat_bg.tmp")
                    tmp.writeBytes(finalBytes)
                    if (!tmp.renameTo(dest)) {
                        tmp.copyTo(dest, overwrite = true)
                        tmp.delete()
                    }
                    dest.absolutePath to bestB64.takeIf { it.length <= 240_000 }
                }.getOrNull()
            }
            if (savedResult != null) {
                val (savedPath, b64) = savedResult
                preferences.setChatBackgroundConfig("custom", now, selfName, savedPath)
                val coupleId = userProfile.value?.coupleId.orEmpty()
                if (coupleId.isNotBlank() && !b64.isNullOrBlank()) {
                    val safeUid = currentUserId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80).ifBlank { "user" }
                    val knownExists = memories.value.any { it.id == "chatbg_$safeUid" }
                    val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
                    val res = repository.saveChatBgConfig(
                        coupleId = coupleId,
                        memberUids = members,
                        preset = "custom",
                        imageBase64 = b64,
                        updatedAtMillis = now,
                        authorName = selfName,
                        knownExists = knownExists
                    )
                    if (res.isFailure) {
                        emitSound(GameSoundEffect.ERROR)
                        _statusBanner.value = "Foto guardada localmente; error al sincronizar"
                        return@launch
                    }
                }
                emitSound(GameSoundEffect.SUCCESS)
                _statusBanner.value = "Fondo del chat actualizado y sincronizado"
            } else {
                emitSound(GameSoundEffect.ERROR)
                _statusBanner.value = "No se pudo guardar el fondo del chat"
            }
        }
    }

    fun clearChatBackground() {
        setChatBackgroundPreset("default")
    }

    fun setBgAnimationsEnabled(enabled: Boolean) {
        emitSound(GameSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            preferences.setBgAnimationsEnabled(enabled)
        }
    }

    fun setEasterEggEnabled(enabled: Boolean) {
        emitSound(GameSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            preferences.setEasterEggEnabled(enabled)
        }
    }

    fun setEasterEggKeyword(keyword: String) {
        viewModelScope.launch {
            preferences.setEasterEggKeyword(keyword)
        }
    }

    fun saveMemory(
        memoryType: String,
        title: String,
        body: String,
        category: String? = null,
        emoji: String? = "💌",
        eventTimestamp: Long? = null,
        imageBase64: String? = null,
        mediaUrl: String? = null
    ) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)

        viewModelScope.launch {
            val result = repository.saveMemory(
                coupleId = coupleId,
                memberUids = members,
                memoryType = memoryType,
                title = title,
                body = body,
                category = category,
                emoji = emoji,
                eventTimestamp = eventTimestamp,
                imageBase64 = imageBase64,
                mediaUrl = mediaUrl
            )
            if (result.isSuccess) {
                emitSound(GameSoundEffect.SUCCESS)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_memory_saved)
            } else {
                emitSound(GameSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_save_memory) else null
            }
        }
    }

    fun deleteMemory(memoryId: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || memoryId.isBlank()) return
        viewModelScope.launch {
            val result = repository.deleteMemory(coupleId, memoryId)
            if (result.isSuccess) {
                emitSound(GameSoundEffect.TAP)
            } else {
                emitSound(GameSoundEffect.ERROR)
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_delete_memory) else null
            }
        }
    }

    fun submitBlindQuestionAnswer(
        dayKey: String,
        questionId: String,
        questionText: String,
        answerText: String
    ) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val authorName = userProfile.value?.boyfriendName ?: "Tú"
        viewModelScope.launch {
            val res = repository.submitBlindQuestionAnswer(
                coupleId = coupleId,
                memberUids = members,
                authorName = authorName,
                dayKey = dayKey,
                questionId = questionId,
                questionText = questionText,
                answerText = answerText
            )
            if (res.isSuccess) {
                emitSound(GameSoundEffect.SUCCESS)
                repository.awardPetCoins(coupleId, 12L)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_blind_saved)
            } else {
                emitSound(GameSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_save_answer) else null
            }
        }
    }

    fun publishThinkingStatus(
        message: String,
        emoji: String = "💭",
        durationHours: Long = ThinkingStatusLogic.DEFAULT_DURATION_HOURS
    ) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val cleanMsg = message.trim().take(160)
        if (cleanMsg.isBlank()) return
        val knownExists = memories.value.any { it.id == ThinkingStatusLogic.thinkingDocId(currentUserId) }
        viewModelScope.launch {
            val res = repository.publishThinkingStatus(
                coupleId = coupleId,
                memberUids = members,
                emoji = emoji,
                message = cleanMsg,
                durationHours = durationHours,
                knownExists = knownExists
            )
            if (res.isSuccess) {
                _roomErrorMessage.value = null
                recordGentleConnectionDay()
                emitSound(GameSoundEffect.HEARTBEAT)
                triggerHearts()
                _statusBanner.value = "${emoji.ifBlank { "💭" }} $cleanMsg (${durationHours.coerceIn(1L, 12L)}h)"
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_update_status, "memories") else null
            }
        }
    }

    fun clearThinkingStatus() {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val knownExists = memories.value.any { it.id == ThinkingStatusLogic.thinkingDocId(currentUserId) }
        viewModelScope.launch {
            val res = repository.clearThinkingStatus(coupleId, knownExists = knownExists)
            if (res.isSuccess) {
                _roomErrorMessage.value = null
                emitSound(AppSoundEffect.TAP)
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_update_status, "memories") else null
            }
        }
    }

    fun reactToBlindAnswer(
        dayKey: String,
        questionId: String,
        questionPreview: String,
        emoji: String,
        label: String
    ) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        viewModelScope.launch {
            val res = repository.saveBlindQuestionReaction(
                coupleId = coupleId,
                memberUids = members,
                dayKey = dayKey,
                questionId = questionId,
                questionPreview = questionPreview,
                emoji = emoji,
                label = label
            )
            if (res.isSuccess) {
                recordGentleConnectionDay()
                emitSound(GameSoundEffect.CHIP_SELECT)
                triggerHearts()
                _statusBanner.value = "$emoji $label"
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_send_reaction) else null
            }
        }
    }

    fun saveHomeDate(recipeTitle: String, movieTitle: String, ambience: String, notes: String) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val summary = buildString {
            append("🍳 Receta: $recipeTitle\n")
            append("🎬 Peli/Serie: $movieTitle\n")
            append("✨ Ambiente: $ambience")
            if (notes.isNotBlank()) append("\n💌 Nota: ${notes.trim()}")
        }
        viewModelScope.launch {
            val res = repository.saveMemory(
                coupleId = coupleId,
                memberUids = members,
                memoryType = "home_date",
                title = "Cita en Casa: $recipeTitle",
                body = summary,
                category = ambience,
                emoji = "🕯️",
                eventTimestamp = System.currentTimeMillis()
            )
            if (res.isSuccess) {
                emitSound(GameSoundEffect.SUCCESS)
                repository.awardPetCoins(coupleId, 15L)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_date_night_saved)
            } else {
                emitSound(GameSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_save_date_night) else null
            }
        }
    }

    fun saveVoiceWhisper(title: String, moodHint: String?, audioBase64: String, durationSec: Long) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val authorName = userProfile.value?.boyfriendName ?: "Tú"
        viewModelScope.launch {
            val res = repository.saveMemory(
                coupleId = coupleId,
                memberUids = members,
                memoryType = "whisper",
                title = title.trim().ifBlank { "Susurro de $authorName" },
                body = "🎙️ Susurro de $authorName (${durationSec}s)${moodHint?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""}",
                category = authorName,
                emoji = "🎙️",
                eventTimestamp = System.currentTimeMillis(),
                audioBase64 = audioBase64,
                audioDurationSec = durationSec.coerceIn(1L, 15L)
            )
            if (res.isSuccess) {
                emitSound(GameSoundEffect.WHISPER)
                repository.awardPetCoins(coupleId, 10L)
                triggerHearts()
                _statusBanner.value = tr(R.string.vm_banner_whisper_saved)
            } else {
                emitSound(GameSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) fmtErr(err, R.string.vm_err_save_whisper) else null
            }
        }
    }

    fun saveSupportCapsule(
        title: String,
        body: String,
        moodHint: String,
        unlockAtMillis: Long? = null
    ) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val authorName = userProfile.value?.boyfriendName ?: "Tú"
        val nowMs = System.currentTimeMillis()
        val validUnlock = unlockAtMillis?.takeIf { it > nowMs + 60_000L }
        val isTimed = validUnlock != null
        viewModelScope.launch {
            val res = repository.saveMemory(
                coupleId = coupleId,
                memberUids = members,
                memoryType = "capsule",
                title = title.trim().ifBlank {
                    if (isTimed) "Carta para abrir después ⏳" else "Para cuando necesites ánimo 💛"
                },
                body = body.trim(),
                category = WeeklyRhythmLogic.packCapsuleCategory(moodHint, authorName, isTimed),
                emoji = if (isTimed) "⏳" else "💊",
                eventTimestamp = validUnlock ?: nowMs
            )
            if (res.isSuccess) {
                recordGentleConnectionDay()
                emitSound(GameSoundEffect.SUCCESS)
                repository.awardPetCoins(coupleId, 10L)
                triggerHearts()
                _statusBanner.value = if (isTimed) {
                    "⏳ ¡Carta del tiempo sellada hasta su fecha! (+10 🪙)"
                } else {
                    "¡Cápsula de apoyo sellada con amor! 💊💛 (+10 🪙)"
                }
            } else {
                val localCapsule = CoupleMemoryDoc(
                    id = "local_cap_$nowMs",
                    coupleId = coupleId,
                    authorUid = currentUserId,
                    memoryType = "capsule",
                    title = title.trim().ifBlank {
                        if (isTimed) "Carta para abrir después ⏳" else "Para cuando necesites ánimo 💛"
                    },
                    body = body.trim(),
                    category = WeeklyRhythmLogic.packCapsuleCategory(moodHint, authorName, isTimed),
                    emoji = if (isTimed) "⏳" else "💊",
                    eventTimestamp = validUnlock ?: nowMs
                )
                runCatching {
                    preferences.cacheCapsules((listOf(localCapsule) + cachedCapsules.value).distinctBy { it.id })
                }
                emitSound(GameSoundEffect.ALERT)
                _statusBanner.value = appContext.getString(R.string.capsule_saved_offline_banner)
            }
        }
    }

    fun cacheWeeklyGoalIfHigher(goal: WeeklyGoalSummary) {
        val current = cachedWeeklyGoal.value
        val shouldStore = current == null ||
            current.weekKey != goal.weekKey ||
            goal.totalProgress > current.totalProgress ||
            goal.myContributions != current.myContributions ||
            goal.partnerContributions != current.partnerContributions
        if (!shouldStore || (goal.totalProgress == 0 && current?.weekKey == goal.weekKey)) return
        viewModelScope.launch {
            runCatching { preferences.cacheWeeklyGoal(goal) }
        }
    }

    fun openSupportCapsule(memory: CoupleMemoryDoc) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        if (memory.id.isBlank()) return
        val nowMs = System.currentTimeMillis()
        if (WeeklyRhythmLogic.isCapsuleTimeLocked(memory, nowMs)) {
            emitSound(AppSoundEffect.ALERT)
            val remaining = WeeklyRhythmLogic.formatDurationCompact(
                WeeklyRhythmLogic.capsuleRemainingMillis(memory, nowMs)
            )
            _statusBanner.value = tr(R.string.vm_banner_capsule_locked_fmt, remaining)
            return
        }
        viewModelScope.launch {
            val openedLocal = memory.copy(openedAtMillis = nowMs, openedByUid = currentUserId)
            runCatching {
                val updated = cachedCapsules.value.map { if (it.id == memory.id) openedLocal else it }
                    .ifEmpty { listOf(openedLocal) }
                preferences.cacheCapsules(updated)
            }
            if (!memory.id.startsWith("local_cap_")) {
                val res = repository.markCapsuleOpened(coupleId, memory.id)
                if (res.isSuccess) {
                    recordGentleConnectionDay()
                }
            }
            emitSound(GameSoundEffect.CARD_OPEN)
            triggerHearts()
            _statusBanner.value = tr(R.string.vm_banner_capsule_opened)
        }
    }

    fun saveSurpriseEnvelope(
        title: String,
        body: String,
        theme: SurpriseEnvelopeTheme,
        occasion: SurpriseOccasionType,
        hideDateHint: Boolean
    ) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val cleanBody = body.trim()
        if (cleanBody.isBlank()) return
        val nowMs = System.currentTimeMillis()
        val anniversaryMs = userProfile.value?.anniversaryMillis ?: 0L
        val picked = SurpriseEnvelopeLogic.pickRandomSpecialDate(
            occasion = occasion,
            nowMillis = nowMs,
            anniversaryMillis = anniversaryMs
        )
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val cleanTitle = title.trim().ifBlank { tr(R.string.envelopes_default_title) }
        val category = SurpriseEnvelopeLogic.packCategory(theme, occasion, hideDateHint)
        val locale = appContext.resources.configuration.locales[0] ?: Locale.getDefault()
        val dateText = java.text.SimpleDateFormat("dd MMM yyyy", locale)
            .format(java.util.Date(picked.unlockAtMillis))

        viewModelScope.launch {
            val res = repository.saveMemory(
                coupleId = coupleId,
                memberUids = members,
                memoryType = SurpriseEnvelopeLogic.MEMORY_TYPE,
                title = cleanTitle.take(160),
                body = cleanBody.take(4000),
                category = category,
                emoji = theme.emoji,
                eventTimestamp = picked.unlockAtMillis
            )
            if (res.isSuccess) {
                recordGentleConnectionDay()
                emitSound(GameSoundEffect.SUCCESS)
                repository.awardPetCoins(coupleId, 15L)
                triggerHearts()
                _statusBanner.value = if (hideDateHint) {
                    tr(R.string.envelopes_sealed_mystery_banner)
                } else {
                    tr(R.string.envelopes_sealed_date_banner_fmt, dateText)
                }
            } else {
                emitSound(GameSoundEffect.ALERT)
                _statusBanner.value = tr(R.string.capsule_saved_offline_banner)
            }
        }
    }

    fun openSurpriseEnvelope(memory: CoupleMemoryDoc) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        if (memory.id.isBlank() || !SurpriseEnvelopeLogic.isSurpriseEnvelope(memory)) return
        val nowMs = System.currentTimeMillis()
        if (!SurpriseEnvelopeLogic.isUnlocked(memory, nowMs)) {
            emitSound(AppSoundEffect.ALERT)
            val daysLeft = SurpriseEnvelopeLogic.remainingDays(memory, nowMs)
            val meta = SurpriseEnvelopeLogic.parseCategory(memory.category)
            _statusBanner.value = if (meta.hideDateHint) {
                tr(R.string.envelopes_locked_toast)
            } else {
                tr(R.string.envelopes_locked_banner_fmt, daysLeft.toInt())
            }
            return
        }
        if (SurpriseEnvelopeLogic.isOpened(memory)) return
        viewModelScope.launch {
            val res = repository.markCapsuleOpened(coupleId, memory.id)
            if (res.isSuccess) {
                recordGentleConnectionDay()
                emitSound(GameSoundEffect.CARD_OPEN)
                triggerHearts()
                _statusBanner.value = tr(R.string.envelopes_opened_banner)
            } else {
                emitSound(GameSoundEffect.ALERT)
            }
        }
    }

    fun setSnowEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setSnowEnabled(enabled)
            emitSound(GameSoundEffect.CHIP_SELECT)
        }
    }

    fun setSeasonalEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setSeasonalEffectsEnabled(enabled)
            emitSound(GameSoundEffect.CHIP_SELECT)
        }
    }

    fun setTreeTabVisibility(visibility: TreeTabVisibility) {
        viewModelScope.launch {
            preferences.setTreeTabVisibility(visibility)
            emitSound(GameSoundEffect.CHIP_SELECT)
        }
    }

    fun setNavCapsuleConfig(config: NavCapsuleConfig) {
        viewModelScope.launch {
            preferences.setNavCapsuleConfig(config)
            emitSound(GameSoundEffect.CHIP_SELECT)
        }
    }

    fun saveChristmasTreeConfig(config: ChristmasTreeConfig) {
        val stamped = config.copy(updatedAtMillis = System.currentTimeMillis())
        viewModelScope.launch {
            runCatching { preferences.cacheChristmasTreeConfig(stamped) }
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            if (coupleId == null) {
                emitSound(GameSoundEffect.SUCCESS)
                return@launch
            }
            val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
            val res = repository.saveChristmasTreeConfig(coupleId, members, stamped)
            if (res.isSuccess) {
                emitSound(GameSoundEffect.SUCCESS)
                triggerHearts()
                _statusBanner.value = appContext.getString(R.string.xmas_tree_saved_banner)
            } else {
                emitSound(GameSoundEffect.ALERT)
                _statusBanner.value = appContext.getString(R.string.xmas_tree_saved_offline)
            }
        }
    }

    fun sendChristmasGift(
        titleHint: String,
        letterBody: String,
        wrapColor: GiftWrapColor,
        ribbonColor: GiftRibbonColor
    ) {
        val cleanHint = titleHint.trim().ifBlank { appContext.getString(R.string.xmas_gift_default_hint) }
        val cleanBody = letterBody.trim()
        if (cleanBody.isBlank()) return
        val nowMs = System.currentTimeMillis()
        val serverOffset = ChristmasLogic.estimateServerOffsetMillis(memories.value, nowMs)
        val unlockMs = ChristmasLogic.dec25UnlockMillis(nowMs + serverOffset)

        viewModelScope.launch {
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            val localGiftId = "local_${nowMs}"
            val optimistic = ChristmasGiftItem(
                id = localGiftId,
                authorUid = currentUserId,
                titleHint = cleanHint,
                letterBody = cleanBody,
                wrapColor = wrapColor,
                ribbonColor = ribbonColor,
                unlockAtMillis = unlockMs,
                openedAtMillis = null,
                openedByUid = null,
                createdAtMillis = nowMs
            )
            if (coupleId == null) {
                val updated = listOf(optimistic) + cachedChristmasGifts.value
                runCatching { preferences.cacheChristmasGifts(updated) }
                emitSound(GameSoundEffect.ALERT)
                _statusBanner.value = appContext.getString(R.string.xmas_gift_saved_offline)
                return@launch
            }
            val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
            val res = repository.saveChristmasGift(
                coupleId = coupleId,
                memberUids = members,
                titleHint = cleanHint,
                letterBody = cleanBody,
                wrapColor = wrapColor,
                ribbonColor = ribbonColor,
                unlockAtMillis = unlockMs
            )
            if (res.isSuccess) {
                val savedId = res.getOrDefault(localGiftId)
                val updated = (listOf(optimistic.copy(id = savedId)) + cachedChristmasGifts.value)
                    .distinctBy { it.id }
                runCatching { preferences.cacheChristmasGifts(updated) }
                recordGentleConnectionDay()
                emitSound(GameSoundEffect.SUCCESS)
                triggerHearts()
                _statusBanner.value = appContext.getString(R.string.xmas_gift_sent_banner)
            } else {
                val updated = listOf(optimistic) + cachedChristmasGifts.value
                runCatching { preferences.cacheChristmasGifts(updated) }
                emitSound(GameSoundEffect.ALERT)
                _statusBanner.value = appContext.getString(R.string.xmas_gift_saved_offline)
            }
        }
    }

    fun openChristmasGift(gift: ChristmasGiftItem): Boolean {
        val nowMs = System.currentTimeMillis()
        val serverOffset = ChristmasLogic.estimateServerOffsetMillis(memories.value, nowMs)
        val effectiveNow = nowMs + serverOffset
        if (!ChristmasLogic.isChristmasGiftUnlocked(gift, effectiveNow)) {
            emitSound(GameSoundEffect.ALERT)
            return false
        }
        if (gift.isOpened) {
            emitSound(GameSoundEffect.CARD_OPEN)
            return true
        }
        viewModelScope.launch {
            val updated = cachedChristmasGifts.value.map {
                if (it.id == gift.id) it.copy(openedAtMillis = effectiveNow, openedByUid = currentUserId) else it
            }
            runCatching { preferences.cacheChristmasGifts(updated) }
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            if (coupleId != null && !gift.id.startsWith("local_")) {
                repository.markCapsuleOpened(coupleId, gift.id)
            }
            emitSound(GameSoundEffect.SUCCESS)
            triggerHearts()
        }
        return true
    }

    fun refreshRealWeather() {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            val self = coupleMembers.value.firstOrNull { it.userId == currentUserId }
            val partner = coupleMembers.value.firstOrNull { it.userId != currentUserId }
            val hasAnyCoords = (self?.latitude != null && self.longitude != null) ||
                (partner?.latitude != null && partner.longitude != null)
            if (!hasAnyCoords) return@launch

            emitSound(GameSoundEffect.TAP)
            _weatherLoading.value = true
            try {
                if (self?.latitude != null && self.longitude != null) {
                    _myWeather.value = RealWeatherService.fetchWeatherByCoords(
                        self.latitude,
                        self.longitude,
                        self.cityLabel ?: "Tu ciudad"
                    )
                }
                if (partner?.latitude != null && partner.longitude != null) {
                    _partnerWeather.value = RealWeatherService.fetchWeatherByCoords(
                        partner.latitude,
                        partner.longitude,
                        partner.cityLabel ?: (partner.displayName.ifBlank { "Su ciudad" })
                    )
                }
                emitSound(GameSoundEffect.SUCCESS)
            } finally {
                _weatherLoading.value = false
            }
        }
    }

    fun searchCityWeather(cityQuery: String) {
        emitSound(GameSoundEffect.TAP)
        viewModelScope.launch {
            _weatherLoading.value = true
            try {
                val geo = RealWeatherService.geocodeCity(cityQuery)
                if (geo == null) {
                    emitSound(GameSoundEffect.ERROR)
                    _statusBanner.value = tr(R.string.vm_banner_city_not_found_fmt, cityQuery)
                    return@launch
                }
                val (lat, lon, resolvedCity) = geo
                val weather = RealWeatherService.fetchWeatherByCoords(lat, lon, resolvedCity)
                if (weather != null) {
                    _myWeather.value = weather
                }
                updateMyLocation(lat, lon, resolvedCity)
            } finally {
                _weatherLoading.value = false
            }
        }
    }

    fun pickNewSurpriseMessage() {
        val now = System.currentTimeMillis()
        val elapsed = now - _varkaLastSwitchMs.value
        if (elapsed < VARKA_MANUAL_COOLDOWN_MS) {
            return
        }
        val nowWindow = now / VARKA_FIVE_HOUR_WINDOW_MS
        val nextOffset = if (nowWindow == _varkaWindowNum.value) _varkaOffset.value + 1 else 1
        _varkaWindowNum.value = nowWindow
        _varkaOffset.value = nextOffset
        _varkaLastSwitchMs.value = now
        _featuredMessage.value = computeVarkaMessage(nowWindow, nextOffset)
        emitSound(GameSoundEffect.FLIP)
        triggerHearts()
        viewModelScope.launch {
            preferences.saveVarkaState(nowWindow, nextOffset, now)
        }
    }

    fun pickNextQuestion() {
        val candidates = CoupleContentRepository.allQuestions.filter { it.id != _currentQuestion.value.id }
        if (candidates.isNotEmpty()) {
            _currentQuestion.value = candidates.random()
            emitSound(GameSoundEffect.FLIP)
        }
    }

    fun computeDistanceKm(): Double? {
        val self = coupleMembers.value.firstOrNull { it.userId == currentUserId }
        val partner = coupleMembers.value.firstOrNull { it.userId != currentUserId }
        val lat1 = self?.latitude ?: return null
        val lon1 = self.longitude ?: return null
        val lat2 = partner?.latitude ?: return null
        val lon2 = partner.longitude ?: return null
        return DistanceHelper.calculateHaversineKm(lat1, lon1, lat2, lon2)
    }

    fun askCupidoAi(mode: CupidoAiMode, userContext: String) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            emitSound(GameSoundEffect.AI_START)
            _aiState.value = AiUiState.Loading
            try {
                val prof = userProfile.value
                val myName = prof?.boyfriendName ?: "Tú"
                val partnerName = prof?.girlfriendNickname?.ifBlank { prof.girlfriendName } ?: "Mi Amor"
                val partnerStatus = coupleMembers.value.firstOrNull { it.userId != currentUserId }
                val myStatus = coupleMembers.value.firstOrNull { it.userId == currentUserId }
                val partnerMood = partnerStatus?.let { "${it.moodEmoji} ${it.moodLabel}".trim() }?.takeIf { it.isNotBlank() }
                val myMood = myStatus?.let { "${it.moodEmoji} ${it.moodLabel}".trim() }?.takeIf { it.isNotBlank() }
                val distKm = computeDistanceKm()?.toInt()
                val daysTogether = prof?.anniversaryMillis?.let {
                    ((System.currentTimeMillis() - it) / 86_400_000L).coerceAtLeast(1L)
                }

                var finalBuffer = ""
                cupidoAiService.streamCupidoPrompt(
                    mode = mode,
                    userContext = userContext,
                    myName = myName,
                    partnerName = partnerName,
                    partnerMood = partnerMood,
                    myMood = myMood,
                    distanceKm = distKm,
                    coupleTastes = BondModeHelper.cleanTastes(coupleRoom.value?.coupleTastes),
                    daysTogether = daysTogether,
                    bondMode = bondMode.value
                ).collect { chunkedText ->
                    val clean = CupidoAiService.sanitizeVarkaOutput(chunkedText, isStreaming = true)
                    if (clean.isNotBlank()) {
                        finalBuffer = clean
                        _aiState.value = AiUiState.Streaming(clean)
                    }
                }
                val finalClean = CupidoAiService.sanitizeVarkaOutput(finalBuffer, isStreaming = false)
                if (finalClean.isNotBlank() && !CupidoAiService.isTruncatedOrInvalidOutput(finalBuffer, finalClean)) {
                    emitSound(GameSoundEffect.AI_READY)
                    _aiState.value = AiUiState.Success(finalClean)
                } else {
                    emitSound(GameSoundEffect.ERROR)
                    _aiState.value = AiUiState.Error("Varka no devolvió una respuesta completa. Toca Reintentar ✨")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Varka AI timed out", e)
                emitSound(GameSoundEffect.ERROR)
                _aiState.value = AiUiState.Error("Varka tardó un poquito más de lo normal. Intenta de nuevo ✨")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Varka AI error", e)
                emitSound(GameSoundEffect.ERROR)
                _aiState.value = AiUiState.Error(cupidoAiService.sanitizeAiErrorSpanish(e))
            }
        }
    }

    fun resetCupidoAi() {
        aiJob?.cancel()
        _aiState.value = AiUiState.Idle
    }

    private fun handleIncomingCallsSnapshot(calls: List<CoupleCallDoc>) {
        if (_isSigningOut.value || !_isAccountInitialized.value) return
        val nowMs = System.currentTimeMillis()
        for (call in calls) {
            if (call.id.isBlank() || call.id in endedCallIds) continue
            val status = call.parsedStatus
            if (status == CallStatus.RINGING && call.calleeId == currentUserId) {
                val ageMs = if (call.createdAtMillis > 0L) (nowMs - call.createdAtMillis).coerceAtLeast(0L) else 0L
                if (ageMs > INCOMING_RING_STALE_WINDOW_MS) {
                    endedCallIds.add(call.id)
                    notificationManager.cancelIncomingCallNotification(call.id)
                    viewModelScope.launch {
                        repository.terminateCall(call.coupleId, call.id, CallStatus.MISSED, "stale_ring_cleanup")
                    }
                    continue
                }
                if (activeCallId == null) {
                    engageIncomingCall(call)
                    break
                } else if (activeCallId != call.id) {
                    endedCallIds.add(call.id)
                    notificationManager.cancelIncomingCallNotification(call.id)
                    viewModelScope.launch {
                        repository.terminateCall(call.coupleId, call.id, CallStatus.DECLINED, "busy")
                    }
                }
            }
        }
    }

    private fun engageIncomingCall(call: CoupleCallDoc) {
        val partnerMember = coupleMembers.value.firstOrNull { it.userId == call.callerId }
            ?: coupleMembers.value.firstOrNull { it.userId != currentUserId }
        val partnerName = partnerMember?.displayName?.takeIf { it.isNotBlank() }
            ?: call.callerName.takeIf { it.isNotBlank() }
            ?: userProfile.value?.girlfriendNickname?.takeIf { it.isNotBlank() }
            ?: "Tu Vínculo"

        activeCallId = call.id
        appliedRemoteOfferCallId = null
        appliedRemoteAnswerCallId = null
        processedIceIds.clear()

        val callType = call.parsedCallType
        _callUiState.value = CallSessionUiState(
            callId = call.id,
            coupleId = call.coupleId,
            callerId = call.callerId,
            calleeId = call.calleeId,
            partnerUid = call.callerId,
            partnerName = partnerName,
            partnerPhotoUrl = partnerMember?.photoUrl,
            partnerAvatarBase64 = partnerMember?.avatarBase64,
            callType = callType,
            status = CallStatus.RINGING,
            isOutgoing = false,
            isMuted = false,
            isSpeakerOn = (callType == CallType.VIDEO),
            isFrontCamera = true,
            isCameraEnabled = (callType == CallType.VIDEO),
            isMediaConnected = false,
            connectedAtMillis = 0L,
            statusDetail = "${callType.label} entrante"
        )

        toneController.startIncomingRingtoneAndVibration()
        startRingTimeoutWatcher(coupleId = call.coupleId, callId = call.id, timeoutMs = 40_000L, reason = "incoming_timeout")
        startWatchingActiveCall(coupleId = call.coupleId, callId = call.id, memberUids = call.memberUids, isOutgoing = false)
    }

    fun startCall(callType: CallType) {
        if (auth.currentUser?.uid != currentUserId || _isSigningOut.value) {
            _statusBanner.value = tr(R.string.vm_banner_signin_for_calls)
            return
        }
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: run {
                _statusBanner.value = tr(R.string.vm_banner_room_preparing)
                return
            }
        val partnerMember = coupleMembers.value.firstOrNull { it.userId != currentUserId && it.userId.isNotBlank() }
        val partnerUid = partnerMember?.userId?.takeIf { it.isNotBlank() }
            ?: coupleRoom.value?.memberUids?.firstOrNull { it != currentUserId && it.isNotBlank() }
            ?: userProfile.value?.partnerUid?.takeIf { it.isNotBlank() }

        if (partnerUid.isNullOrBlank() || partnerUid == currentUserId) {
            _statusBanner.value = tr(R.string.vm_banner_link_before_calls)
            return
        }
        if (activeCallId != null) {
            _statusBanner.value = tr(R.string.vm_banner_call_active)
            return
        }

        val myName = userProfile.value?.boyfriendName?.takeIf { it.isNotBlank() } ?: "Tú"
        val partnerName = partnerMember?.displayName?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.girlfriendNickname?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.girlfriendName?.takeIf { it.isNotBlank() }
            ?: "Tu Vínculo"
        val members = listOf(currentUserId, partnerUid).distinct()

        appliedRemoteOfferCallId = null
        appliedRemoteAnswerCallId = null
        processedIceIds.clear()

        viewModelScope.launch {
            val isVideo = callType == CallType.VIDEO
            val tempCallPlaceholder = "pending_${System.currentTimeMillis()}"
            activeCallId = tempCallPlaceholder

            _callUiState.value = CallSessionUiState(
                callId = tempCallPlaceholder,
                coupleId = coupleId,
                callerId = currentUserId,
                calleeId = partnerUid,
                partnerUid = partnerUid,
                partnerName = partnerName,
                partnerPhotoUrl = partnerMember?.photoUrl,
                partnerAvatarBase64 = partnerMember?.avatarBase64,
                callType = callType,
                status = CallStatus.RINGING,
                isOutgoing = true,
                isMuted = false,
                isSpeakerOn = isVideo,
                isFrontCamera = true,
                isCameraEnabled = isVideo,
                isMediaConnected = false,
                connectedAtMillis = 0L,
                statusDetail = "Llamando..."
            )

            audioController.configureForCall(speakerByDefault = isVideo)
            ActiveCallForegroundService.start(appContext, partnerName, isVideo)
            toneController.startOutgoingDialbackTone()

            val createdRes = repository.createOutgoingCall(
                coupleId = coupleId,
                callerName = myName,
                calleeId = partnerUid,
                calleeName = partnerName,
                memberUids = members,
                callType = callType
            )

            val createdCall = createdRes.getOrNull()
            if (createdCall == null) {
                val err = createdRes.exceptionOrNull()
                teardownLocalCallResources(endedCallId = tempCallPlaceholder)
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_start_call)
                } else {
                    "No se pudo iniciar la llamada."
                }
                return@launch
            }

            if (activeCallId != tempCallPlaceholder) {
                repository.terminateCall(coupleId, createdCall.id, CallStatus.ENDED, "cancelled_before_start")
                return@launch
            }

            activeCallId = createdCall.id
            _callUiState.value = _callUiState.value.copy(callId = createdCall.id)

            initWebRtcEngine(coupleId = coupleId, callId = createdCall.id, memberUids = members, isVideo = isVideo)
            startWatchingActiveCall(coupleId = coupleId, callId = createdCall.id, memberUids = members, isOutgoing = true)
            startRingTimeoutWatcher(coupleId = coupleId, callId = createdCall.id, timeoutMs = CALL_RING_TIMEOUT_MS, reason = "timeout_35s")

            webRtcEngine?.createOffer(
                onOfferCreated = { offerSdp ->
                    viewModelScope.launch {
                        if (activeCallId == createdCall.id) {
                            repository.updateCallOfferSdp(coupleId, createdCall.id, offerSdp)
                        }
                    }
                },
                onError = { reason ->
                    viewModelScope.launch {
                        _statusBanner.value = reason
                        hangUpCall()
                    }
                }
            )
        }
    }

    fun stopIncomingRingtoneImmediate() {
        toneController.stopAll()
    }

    fun acceptIncomingCall() {
        val current = _callUiState.value
        val callId = current.callId.takeIf { it.isNotBlank() } ?: return
        val coupleId = current.coupleId.takeIf { it.isNotBlank() } ?: return
        if (current.isOutgoing || current.status != CallStatus.RINGING) return

        toneController.stopAll()
        ringTimeoutJob?.cancel()
        ringTimeoutJob = null
        notificationManager.cancelIncomingCallNotification(callId)

        val isVideo = current.callType == CallType.VIDEO
        val members = listOf(current.callerId, current.calleeId).filter { it.isNotBlank() }.distinct()

        _callUiState.value = current.copy(
            status = CallStatus.CONNECTING,
            statusDetail = "Conectando..."
        )

        audioController.configureForCall(speakerByDefault = isVideo)
        ActiveCallForegroundService.start(appContext, current.partnerName, isVideo)
        initWebRtcEngine(coupleId = coupleId, callId = callId, memberUids = members, isVideo = isVideo)

        viewModelScope.launch {
            val acceptRes = repository.acceptIncomingCall(coupleId, callId)
            if (acceptRes.isFailure) {
                teardownLocalCallResources(endedCallId = callId)
                _statusBanner.value = tr(R.string.vm_banner_call_unavailable)
                return@launch
            }
            val latestDoc = coupleCalls.value.firstOrNull { it.id == callId }
            val offerSdp = latestDoc?.offerSdp
            if (!offerSdp.isNullOrBlank() && appliedRemoteOfferCallId != callId) {
                applyOfferAsCallee(coupleId = coupleId, callId = callId, offerSdp = offerSdp)
            }
        }
    }

    fun declineIncomingCall() {
        val current = _callUiState.value
        val callId = current.callId.takeIf { it.isNotBlank() } ?: return
        val coupleId = current.coupleId
        toneController.stopAll()
        ringTimeoutJob?.cancel()
        ringTimeoutJob = null
        notificationManager.cancelIncomingCallNotification(callId)
        teardownLocalCallResources(endedCallId = callId)

        if (coupleId.isNotBlank() && !callId.startsWith("pending_")) {
            viewModelScope.launch {
                repository.terminateCall(coupleId, callId, CallStatus.DECLINED, "declined_by_callee")
                repository.cleanupCallIceCandidates(coupleId, callId)
            }
        }
    }

    fun hangUpCall() {
        val current = _callUiState.value
        val callId = activeCallId ?: current.callId.takeIf { it.isNotBlank() }
        val coupleId = current.coupleId
        val wasConnected = current.status == CallStatus.CONNECTED || current.isMediaConnected
        val connectedAt = current.connectedAtMillis
        val callType = current.callType
        val wasOutgoingRinging = current.isOutgoing && current.status == CallStatus.RINGING

        toneController.stopAll()
        ringTimeoutJob?.cancel()
        ringTimeoutJob = null
        if (!callId.isNullOrBlank()) {
            notificationManager.cancelIncomingCallNotification(callId)
        }
        teardownLocalCallResources(endedCallId = callId)

        if (!callId.isNullOrBlank() && coupleId.isNotBlank() && !callId.startsWith("pending_")) {
            viewModelScope.launch {
                val targetStatus = if (wasOutgoingRinging) CallStatus.ENDED else CallStatus.ENDED
                val reason = if (wasOutgoingRinging) "cancelled_by_caller" else "hangup"
                repository.terminateCall(coupleId, callId, targetStatus, reason)
                repository.cleanupCallIceCandidates(coupleId, callId)

                if (wasConnected && connectedAt > 0L && hasLoggedConnectedSummaryForCallId != callId) {
                    hasLoggedConnectedSummaryForCallId = callId
                    val durationSec = ((System.currentTimeMillis() - connectedAt) / 1000L).coerceAtLeast(1L)
                    val mins = durationSec / 60L
                    val secs = durationSec % 60L
                    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
                    val emoji = if (callType == CallType.VIDEO) "📹" else "📞"
                    val label = if (callType == CallType.VIDEO) "Videollamada" else "Llamada de voz"
                    val myName = userProfile.value?.boyfriendName?.takeIf { it.isNotBlank() } ?: "Tú"
                    val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
                    repository.sendChatMessage(
                        coupleId = coupleId,
                        memberUids = members,
                        senderName = myName,
                        messageText = "$emoji $label finalizada · Duración $formatted",
                        stickerEmoji = emoji,
                        msgType = "text"
                    )
                }
            }
        }
    }

    fun toggleCallMute() {
        val nextMuted = !_callUiState.value.isMuted
        _callUiState.value = _callUiState.value.copy(isMuted = nextMuted)
        audioController.setMicMuted(nextMuted)
        webRtcEngine?.setMicEnabled(!nextMuted)
    }

    fun toggleCallSpeaker() {
        val nextSpeaker = !_callUiState.value.isSpeakerOn
        _callUiState.value = _callUiState.value.copy(isSpeakerOn = nextSpeaker)
        audioController.setSpeakerphoneOn(nextSpeaker)
    }

    fun toggleCallCamera() {
        if (_callUiState.value.callType != CallType.VIDEO) return
        val nextEnabled = !_callUiState.value.isCameraEnabled
        _callUiState.value = _callUiState.value.copy(isCameraEnabled = nextEnabled)
        webRtcEngine?.setCameraEnabled(nextEnabled)
    }

    fun switchCallCamera() {
        if (_callUiState.value.callType != CallType.VIDEO) return
        webRtcEngine?.switchCamera { isFront ->
            _callUiState.value = _callUiState.value.copy(isFrontCamera = isFront)
        }
    }

    fun attachLocalVideoRenderer(renderer: SurfaceViewRenderer) {
        pendingLocalRenderer = renderer
        webRtcEngine?.attachLocalRenderer(renderer, mirror = _callUiState.value.isFrontCamera)
    }

    fun detachLocalVideoRenderer(renderer: SurfaceViewRenderer) {
        if (pendingLocalRenderer === renderer) pendingLocalRenderer = null
        webRtcEngine?.detachLocalRenderer(renderer)
    }

    fun attachRemoteVideoRenderer(renderer: SurfaceViewRenderer) {
        pendingRemoteRenderer = renderer
        webRtcEngine?.attachRemoteRenderer(renderer)
    }

    fun detachRemoteVideoRenderer(renderer: SurfaceViewRenderer) {
        if (pendingRemoteRenderer === renderer) pendingRemoteRenderer = null
        webRtcEngine?.detachRemoteRenderer(renderer)
    }

    fun notifyOpenedFromCallNotification(callId: String) {
        if (callId.isBlank()) return
        notificationManager.cancelIncomingCallNotification(callId)
        val match = coupleCalls.value.firstOrNull { it.id == callId }
        if (match != null && match.parsedStatus == CallStatus.RINGING && match.calleeId == currentUserId && activeCallId == null) {
            engageIncomingCall(match)
        }
    }

    private fun initWebRtcEngine(
        coupleId: String,
        callId: String,
        memberUids: List<String>,
        isVideo: Boolean
    ) {
        webRtcEngine?.dispose()
        val engine = WebRtcCallEngine(
            context = appContext,
            isVideoCall = isVideo,
            onLocalIceCandidate = { sdpMid, sdpMLineIndex, sdpCandidate ->
                viewModelScope.launch {
                    if (activeCallId == callId) {
                        repository.sendCallIceCandidate(
                            coupleId = coupleId,
                            callId = callId,
                            memberUids = memberUids,
                            sdpMid = sdpMid,
                            sdpMLineIndex = sdpMLineIndex,
                            sdpCandidate = sdpCandidate
                        )
                    }
                }
            },
            onMediaConnected = {
                viewModelScope.launch {
                    if (activeCallId == callId) {
                        toneController.stopAll()
                        ringTimeoutJob?.cancel()
                        ringTimeoutJob = null
                        val current = _callUiState.value
                        val connectedTs = if (current.connectedAtMillis > 0L) current.connectedAtMillis else System.currentTimeMillis()
                        _callUiState.value = current.copy(
                            status = CallStatus.CONNECTED,
                            isMediaConnected = true,
                            connectedAtMillis = connectedTs,
                            statusDetail = "Conectado"
                        )
                        repository.markCallConnected(coupleId, callId)
                    }
                }
            },
            onMediaFailure = { reason ->
                viewModelScope.launch {
                    if (activeCallId == callId) {
                        _statusBanner.value = reason
                        hangUpCall()
                    }
                }
            }
        )
        webRtcEngine = engine
        pendingLocalRenderer?.let { engine.attachLocalRenderer(it, mirror = _callUiState.value.isFrontCamera) }
        pendingRemoteRenderer?.let { engine.attachRemoteRenderer(it) }
    }

    private fun applyOfferAsCallee(coupleId: String, callId: String, offerSdp: String) {
        val engine = webRtcEngine ?: return
        appliedRemoteOfferCallId = callId
        engine.applyRemoteOfferAndCreateAnswer(
            offerSdp = offerSdp,
            onAnswerCreated = { answerSdp ->
                viewModelScope.launch {
                    if (activeCallId == callId) {
                        repository.updateCallAnswerAndConnecting(coupleId, callId, answerSdp)
                    }
                }
            },
            onError = { reason ->
                viewModelScope.launch {
                    if (activeCallId == callId) {
                        _statusBanner.value = reason
                        hangUpCall()
                    }
                }
            }
        )
    }

    private fun startWatchingActiveCall(
        coupleId: String,
        callId: String,
        memberUids: List<String>,
        isOutgoing: Boolean
    ) {
        activeCallDocJob?.cancel()
        activeCallDocJob = viewModelScope.launch {
            repository.observeCallDocument(coupleId, callId, currentUserId).collect { doc ->
                if (activeCallId != callId) return@collect
                if (doc == null) return@collect

                val status = doc.parsedStatus
                if (status.isTerminal) {
                    toneController.stopAll()
                    ringTimeoutJob?.cancel()
                    ringTimeoutJob = null
                    notificationManager.cancelIncomingCallNotification(callId)
                    val endMsg = when (status) {
                        CallStatus.DECLINED -> "Llamada rechazada"
                        CallStatus.MISSED -> if (isOutgoing) "Sin respuesta" else "Llamada perdida"
                        else -> "Llamada finalizada"
                    }
                    teardownLocalCallResources(endedCallId = callId)
                    _statusBanner.value = endMsg
                    return@collect
                }

                if (isOutgoing) {
                    if (status == CallStatus.CONNECTING || status == CallStatus.CONNECTED) {
                        toneController.stopAll()
                        ringTimeoutJob?.cancel()
                        ringTimeoutJob = null
                        if (_callUiState.value.status == CallStatus.RINGING) {
                            _callUiState.value = _callUiState.value.copy(
                                status = status,
                                statusDetail = if (status == CallStatus.CONNECTED) "Conectado" else "Conectando..."
                            )
                        }
                    }
                    val answerSdp = doc.answerSdp
                    if (!answerSdp.isNullOrBlank() && appliedRemoteAnswerCallId != callId) {
                        appliedRemoteAnswerCallId = callId
                        toneController.stopAll()
                        ringTimeoutJob?.cancel()
                        ringTimeoutJob = null
                        webRtcEngine?.applyRemoteAnswer(answerSdp) { reason ->
                            viewModelScope.launch {
                                _statusBanner.value = reason
                                hangUpCall()
                            }
                        }
                    }
                } else {
                    val offerSdp = doc.offerSdp
                    if (!offerSdp.isNullOrBlank() &&
                        status == CallStatus.CONNECTING &&
                        webRtcEngine != null &&
                        appliedRemoteOfferCallId != callId
                    ) {
                        applyOfferAsCallee(coupleId = coupleId, callId = callId, offerSdp = offerSdp)
                    }
                }
            }
        }

        activeCallIceJob?.cancel()
        activeCallIceJob = viewModelScope.launch {
            repository.observeCallIceCandidates(coupleId, callId, currentUserId).collect { candidates ->
                if (activeCallId != callId) return@collect
                for (cand in candidates) {
                    if (cand.senderUid != currentUserId && cand.id.isNotBlank() && processedIceIds.add(cand.id)) {
                        webRtcEngine?.addRemoteIceCandidate(
                            sdpMid = cand.sdpMid,
                            sdpMLineIndex = cand.sdpMLineIndex,
                            sdpCandidate = cand.sdpCandidate
                        )
                    }
                }
            }
        }
    }

    private fun startRingTimeoutWatcher(
        coupleId: String,
        callId: String,
        timeoutMs: Long,
        reason: String
    ) {
        ringTimeoutJob?.cancel()
        ringTimeoutJob = viewModelScope.launch {
            delay(timeoutMs)
            if (activeCallId == callId &&
                (_callUiState.value.status == CallStatus.RINGING)
            ) {
                toneController.stopAll()
                notificationManager.cancelIncomingCallNotification(callId)
                val wasOutgoing = _callUiState.value.isOutgoing
                teardownLocalCallResources(endedCallId = callId)
                repository.terminateCall(coupleId, callId, CallStatus.MISSED, reason)
                repository.cleanupCallIceCandidates(coupleId, callId)
                _statusBanner.value = tr(if (wasOutgoing) R.string.vm_err_call_no_answer else R.string.vm_err_call_missed)
            }
        }
    }

    private fun teardownLocalCallResources(endedCallId: String? = null) {
        endedCallId?.takeIf { it.isNotBlank() }?.let { endedCallIds.add(it) }
        activeCallId = null
        appliedRemoteOfferCallId = null
        appliedRemoteAnswerCallId = null
        processedIceIds.clear()

        ringTimeoutJob?.cancel()
        ringTimeoutJob = null
        activeCallDocJob?.cancel()
        activeCallDocJob = null
        activeCallIceJob?.cancel()
        activeCallIceJob = null

        toneController.stopAll()
        audioController.restoreNormalAudio()
        webRtcEngine?.dispose()
        webRtcEngine = null
        ActiveCallForegroundService.stop(appContext)
        _callUiState.value = CallSessionUiState()
    }

    override fun onCleared() {
        teardownLocalCallResources(endedCallId = activeCallId)
        toneController.release()
        super.onCleared()
    }

    // =========================================================================
    // Gentle Streak, Upcoming Dates, Pet Gestures, Friends Space & Sleep Logs
    // =========================================================================

    private fun recordGentleConnectionDay() {
        viewModelScope.launch {
            preferences.recordGentleStreakDay(CoupleContentRepository.currentDayKey())
        }
    }

    fun selectQuickMood(emoji: String, label: String) {
        updateMyMood(emoji = emoji, label = label, note = null, timeSlot = null)
    }

    fun interactWithPet(gesture: PetGestureType, reactionMessage: String) {
        recordGentleConnectionDay()
        if (vibrationEnabled.value && !quietModeEnabled.value) {
            when (gesture) {
                PetGestureType.DOUBLE_TAP -> AmorHaptics.performHeartbeatPulse(appContext)
                PetGestureType.LONG_PRESS -> AmorHaptics.performWhisperFeedback(appContext)
                PetGestureType.TAP -> AmorHaptics.performSoftTap(appContext)
            }
        }
        emitSound(
            when (gesture) {
                PetGestureType.DOUBLE_TAP -> GameSoundEffect.HEARTBEAT
                PetGestureType.LONG_PRESS -> GameSoundEffect.WHISPER
                PetGestureType.TAP -> GameSoundEffect.SUCCESS
            }
        )
        val room = coupleRoom.value ?: return
        val happinessGain = when (gesture) {
            PetGestureType.DOUBLE_TAP -> 4L
            PetGestureType.LONG_PRESS -> 5L
            PetGestureType.TAP -> 2L
        }
        val xpGain = when (gesture) {
            PetGestureType.DOUBLE_TAP -> 3L
            PetGestureType.LONG_PRESS -> 4L
            PetGestureType.TAP -> 2L
        }
        updatePet(
            species = room.petSpecies,
            petName = room.petName,
            outfit = room.petOutfit,
            happinessDelta = happinessGain,
            energyDelta = 1L,
            bonusXpDelta = xpGain,
            feedbackMessage = null
        )
    }

    fun addFriendConnection(name: String, emoji: String, handleOrEmpty: String?) {
        viewModelScope.launch {
            val res = repository.addFriendConnection(name, emoji, handleOrEmpty)
            if (res.isSuccess) {
                val created = res.getOrNull()
                if (created != null) {
                    _selectedFriendConnectionId.value = created.id
                }
                recordGentleConnectionDay()
                emitSound(AppSoundEffect.FRIEND_ACCEPT)
                _statusBanner.value = tr(R.string.vm_banner_friend_added_fmt, created?.friendName ?: tr(R.string.vm_banner_friend_default))
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_add_friend)
                } else {
                    "No se pudo agregar a esa amistad."
                }
            }
        }
    }

    fun selectFriendConnection(connection: FriendConnectionDoc) {
        emitSound(AppSoundEffect.CHIP_SELECT)
        _selectedFriendConnectionId.value = connection.id
    }

    fun sendFriendQuickAction(
        connection: FriendConnectionDoc,
        noteType: String,
        emoji: String,
        text: String
    ) {
        val myName = userProfile.value?.boyfriendName ?: "Tú"
        viewModelScope.launch {
            val res = repository.sendFriendNoteOrReaction(
                connection = connection,
                senderName = myName,
                noteType = noteType,
                emoji = emoji,
                text = text
            )
            if (res.isSuccess) {
                recordGentleConnectionDay()
                emitSound(AppSoundEffect.MSG_SENT)
                if (noteType != "note") {
                    _statusBanner.value = tr(R.string.vm_banner_sent_to_friend_fmt, emoji, connection.friendName)
                }
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_send_note)
                } else {
                    "No se pudo enviar la nota."
                }
            }
        }
    }

    fun removeFriendConnection(connectionId: String) {
        viewModelScope.launch {
            val res = repository.removeFriendConnection(connectionId)
            if (res.isSuccess) {
                emitSound(AppSoundEffect.FRIEND_REJECT)
                if (_selectedFriendConnectionId.value == connectionId) {
                    _selectedFriendConnectionId.value = null
                }
                _statusBanner.value = tr(R.string.vm_banner_friend_removed)
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_remove_friend)
                } else {
                    "No se pudo quitar la amistad."
                }
            }
        }
    }

    fun setAutoSleepEnabled(enabled: Boolean) {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            preferences.setAutoSleepEnabled(enabled)
            val nightEnabled = preferences.isNightReminderEnabled()
            AutoSleepMonitor.syncSchedule(appContext, enabled || nightEnabled)
            _statusBanner.value = if (enabled) {
                "Auto-registro de sueño nocturno activado 🌙"
            } else {
                "Auto-registro de sueño pausado"
            }
        }
    }

    fun setAutoSleepWindow(startMinutes: Int, endMinutes: Int) {
        emitSound(AppSoundEffect.TAP)
        viewModelScope.launch {
            preferences.setAutoSleepWindow(startMinutes, endMinutes)
            AutoSleepMonitor.scheduleNextWindDownCheck(appContext)
            val normStart = ((startMinutes % 1440) + 1440) % 1440
            val normEnd = ((endMinutes % 1440) + 1440) % 1440
            _statusBanner.value = tr(R.string.vm_banner_sleep_window_fmt, SleepHelper.formatClockMinutes(normStart), SleepHelper.formatClockMinutes(normEnd))
        }
    }

    fun setNightReminderEnabled(enabled: Boolean) {
        emitSound(AppSoundEffect.SWITCH_TOGGLE)
        viewModelScope.launch {
            preferences.setNightReminderEnabled(enabled)
            val autoEnabled = preferences.readAutoSleepState().enabled
            AutoSleepMonitor.syncSchedule(appContext, enabled || autoEnabled)
            AutoSleepMonitor.scheduleNextWindDownCheck(appContext)
        }
    }

    fun syncPendingAutoSleepIfPossible() {
        if (auth.currentUser?.uid != currentUserId || _isSigningOut.value) return
        viewModelScope.launch(Dispatchers.IO) {
            refreshHealthConnectStatusInternal()
            runCatching {
                AutoSleepMonitor.syncHealthConnectSleep(appContext)
                repository.syncPendingAutoSleep(preferences)
            }
        }
    }

    fun refreshHealthConnectStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            refreshHealthConnectStatusInternal()
        }
    }

    private suspend fun refreshHealthConnectStatusInternal() {
        val avail = HealthConnectSleepReader.getAvailability(appContext)
        _healthConnectAvailability.value = avail
        _healthConnectGranted.value = if (avail == HealthConnectAvailability.AVAILABLE) {
            HealthConnectSleepReader.hasSleepPermission(appContext)
        } else {
            false
        }
    }

    fun syncSleepFromHealthConnect() {
        if (_healthConnectSyncing.value) return
        emitSound(AppSoundEffect.TAP)
        viewModelScope.launch(Dispatchers.IO) {
            _healthConnectSyncing.value = true
            try {
                refreshHealthConnectStatusInternal()
                val hcSession = HealthConnectSleepReader.readLatestSleepSession(appContext)
                if (hcSession != null) {
                    val synced = AutoSleepMonitor.syncHealthConnectSleep(appContext)
                    if (synced) {
                        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
                        if (!coupleId.isNullOrBlank()) {
                            val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
                            val myName = userProfile.value?.boyfriendName ?: "Tú"
                            val hcNote = if (hcSession.fromWatch) {
                                SleepHelper.AUTO_NOTE_HEALTH_CONNECT_WATCH
                            } else {
                                SleepHelper.AUTO_NOTE_HEALTH_CONNECT
                            }
                            repository.saveSleepRecord(
                                coupleId = coupleId,
                                memberUids = members,
                                authorName = myName,
                                dayKey = hcSession.dayKey,
                                bedTimeMinutes = hcSession.bedTimeMinutes,
                                wakeTimeMinutes = hcSession.wakeTimeMinutes,
                                note = hcNote,
                                skipIfManualExists = true
                            )
                        }
                        emitSound(AppSoundEffect.SLEEP_LOG)
                        val dur = SleepHelper.formatDuration(hcSession.durationMinutes)
                        _statusBanner.value = if (hcSession.fromWatch) {
                            "⌚ Health Connect sincronizado: $dur"
                        } else {
                            "🌙 Health Connect sincronizado: $dur"
                        }
                    } else {
                        _statusBanner.value = tr(R.string.vm_banner_sleep_up_to_date)
                    }
                } else {
                    repository.syncPendingAutoSleep(preferences)
                    emitSound(AppSoundEffect.ALERT)
                    _statusBanner.value = if (_healthConnectGranted.value) {
                        "Sin sesión nueva en Health Connect; respaldo por sensores/manual activo."
                    } else {
                        "Conecta Health Connect o usa el respaldo automático/manual."
                    }
                }
            } finally {
                _healthConnectSyncing.value = false
            }
        }
    }

    fun recordWeekly3DGameScore(forMe: Boolean, pointsEarned: Int, currentDisplayedScore: Int) {
        if (pointsEarned <= 0) return
        val weekKey = WeeklyGameLogic.currentWeekKey()
        viewModelScope.launch(Dispatchers.IO) {
            val (nextMine, _) = preferences.addGame3dScore(
                weekKey = weekKey,
                forMe = forMe,
                delta = pointsEarned,
                floorMinScore = currentDisplayedScore
            )
            if (forMe && auth.currentUser?.uid == currentUserId && !_isSigningOut.value) {
                val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                    ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
                    ?: return@launch
                val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
                val myName = userProfile.value?.boyfriendName ?: "Tú"
                repository.saveWeekly3DGameScore(
                    coupleId = coupleId,
                    memberUids = members,
                    weekKey = weekKey,
                    authorName = myName,
                    newTotalScore = nextMine
                )
            }
        }
    }

    fun saveTurnGameState(gameKey: String, title: String, jsonBody: String, emoji: String) {
        if (auth.currentUser?.uid != currentUserId || _isSigningOut.value) return
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val docId = com.example.amordiario.data.TurnGameSync.docIdFor(gameKey)
        val knownExists = memories.value.any { it.id == docId }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveTurnGameState(
                coupleId = coupleId,
                memberUids = members,
                gameKey = gameKey,
                title = title,
                jsonBody = jsonBody,
                emoji = emoji,
                knownExists = knownExists
            )
        }
    }

    fun saveSleepRecord(bedMinutes: Int, wakeMinutes: Int, note: String?) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: run {
                emitSound(AppSoundEffect.ERROR)
                _statusBanner.value = tr(R.string.vm_banner_room_connecting)
                return
            }
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val myName = userProfile.value?.boyfriendName ?: "Tú"
        val dayKey = CoupleContentRepository.currentDayKey()

        viewModelScope.launch {
            val res = repository.saveSleepRecord(
                coupleId = coupleId,
                memberUids = members,
                authorName = myName,
                dayKey = dayKey,
                bedTimeMinutes = bedMinutes,
                wakeTimeMinutes = wakeMinutes,
                note = note
            )
            if (res.isSuccess) {
                val saved = res.getOrNull()
                preferences.markManualSleepDayKey(saved?.dayKey ?: dayKey)
                preferences.recordSleepBedtimeHistory(
                    dayKey = saved?.dayKey ?: dayKey,
                    bedTimeMinutes = bedMinutes,
                    loggedAtMillis = saved?.loggedAtMillis ?: System.currentTimeMillis()
                )
                AutoSleepMonitor.triggerWindDownRescheduleAsync(appContext)
                recordGentleConnectionDay()
                emitSound(AppSoundEffect.SLEEP_LOG)
                val durationLabel = saved?.let { SleepHelper.formatDuration(it.durationMinutes) }.orEmpty()
                val quality = saved?.let { SleepQualityLevel.fromKey(it.qualityKey) }
                _statusBanner.value = if (quality != null) {
                    "${quality.emoji} Descanso registrado: $durationLabel (${quality.label})"
                } else {
                    "Descanso registrado 🌙"
                }
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_save_sleep)
                } else {
                    "No se pudo guardar tu registro de sueño."
                }
            }
        }
    }

    fun deleteSleepRecord(logId: String) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        viewModelScope.launch {
            val res = repository.deleteSleepRecord(coupleId, logId)
            if (res.isSuccess) {
                emitSound(AppSoundEffect.TAP)
                _statusBanner.value = tr(R.string.vm_banner_sleep_deleted)
            } else {
                emitSound(AppSoundEffect.ERROR)
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    fmtErr(err, R.string.vm_err_delete_record)
                } else {
                    "No se pudo eliminar el registro."
                }
            }
        }
    }

    private fun buildUpcomingSpecialDates(
        anniversaryMillis: Long?,
        reunionMillis: Long?,
        customLabel: String,
        customMillis: Long
    ): List<SpecialDateItem> {
        val list = mutableListOf<SpecialDateItem>()
        val dateFmt = SimpleDateFormat("dd MMM", Locale("es", "ES"))
        val nowCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStart = nowCal.timeInMillis

        fun nextAnnualOccurrenceMillis(originMillis: Long): Long {
            val originCal = Calendar.getInstance().apply { timeInMillis = originMillis }
            val nextCal = Calendar.getInstance().apply {
                timeInMillis = todayStart
                set(Calendar.MONTH, originCal.get(Calendar.MONTH))
                set(Calendar.DAY_OF_MONTH, originCal.get(Calendar.DAY_OF_MONTH).coerceAtMost(getActualMaximum(Calendar.DAY_OF_MONTH)))
            }
            if (nextCal.timeInMillis < todayStart) {
                nextCal.add(Calendar.YEAR, 1)
            }
            return nextCal.timeInMillis
        }

        if (anniversaryMillis != null && anniversaryMillis > 0L) {
            val nextAnniv = nextAnnualOccurrenceMillis(anniversaryMillis)
            val days = ((nextAnniv - todayStart) / 86_400_000L).coerceAtLeast(0L)
            list.add(
                SpecialDateItem(
                    id = "anniversary",
                    label = "Aniversario",
                    emoji = "💍",
                    daysRemaining = days,
                    dateFormatted = dateFmt.format(Date(nextAnniv))
                )
            )
        }

        if (reunionMillis != null && reunionMillis >= todayStart) {
            val reunionCal = Calendar.getInstance().apply {
                timeInMillis = reunionMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val days = ((reunionCal.timeInMillis - todayStart) / 86_400_000L).coerceAtLeast(0L)
            list.add(
                SpecialDateItem(
                    id = "reunion",
                    label = "Reencuentro",
                    emoji = "✈️",
                    daysRemaining = days,
                    dateFormatted = dateFmt.format(Date(reunionMillis))
                )
            )
        }

        if (customMillis > 0L) {
            val nextCustom = nextAnnualOccurrenceMillis(customMillis)
            val days = ((nextCustom - todayStart) / 86_400_000L).coerceAtLeast(0L)
            list.add(
                SpecialDateItem(
                    id = "custom_special",
                    label = customLabel.ifBlank { "Fecha especial" },
                    emoji = "🎂",
                    daysRemaining = days,
                    dateFormatted = dateFmt.format(Date(nextCustom))
                )
            )
        }

        return list.sortedBy { it.daysRemaining }
    }

    private fun computeGentleStreakSummary(
        storedDays: Set<String>,
        messages: List<CoupleChatMessageDoc>,
        memories: List<CoupleMemoryDoc>,
        sleeps: List<SleepRecordDoc>
    ): GentleStreakSummary {
        val activeDays = storedDays.toMutableSet()
        messages.forEach { msg ->
            if (msg.senderUid == currentUserId) {
                msg.createdAt?.toDate()?.time?.let { activeDays.add(CoupleContentRepository.currentDayKey(it)) }
            }
        }
        memories.forEach { mem ->
            if (mem.authorUid == currentUserId) {
                val ts = mem.eventTimestamp ?: mem.createdAt?.toDate()?.time
                if (ts != null) activeDays.add(CoupleContentRepository.currentDayKey(ts))
            }
        }
        sleeps.forEach { log ->
            if (log.userId == currentUserId && log.dayKey.length == 10) {
                activeDays.add(log.dayKey)
            }
        }

        val cal = Calendar.getInstance()
        val todayKey = CoupleContentRepository.currentDayKey(cal.timeInMillis)
        val activeToday = todayKey in activeDays

        var last7Count = 0
        for (i in 0 until 7) {
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -i) }
            if (CoupleContentRepository.currentDayKey(c.timeInMillis) in activeDays) {
                last7Count++
            }
        }

        // Gentle consecutive streak: starts from today if active today, or yesterday if not yet today (never resets mid-day!)
        var consecutive = 0
        val cursor = Calendar.getInstance()
        if (!activeToday) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (consecutive < 90) {
            val key = CoupleContentRepository.currentDayKey(cursor.timeInMillis)
            if (key in activeDays) {
                consecutive++
                cursor.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }

        val headline = when {
            consecutive >= 7 -> "Racha amable: $consecutive días 🌱✨"
            consecutive >= 2 -> "Racha amable: $consecutive días 🌱"
            activeToday -> "Conectados hoy 🌱"
            else -> "Racha amable 🌱"
        }
        val subtitle = when {
            activeToday && consecutive >= 2 -> "$last7Count de los últimos 7 días compartiendo con calma"
            activeToday -> "Ya sumaste un detalle bonito hoy 💚"
            last7Count > 0 -> "$last7Count días esta semana · Tómense su propio ritmo"
            else -> "Un saludo, ánimo o abrazo ya cuenta hoy"
        }

        return GentleStreakSummary(
            activeDaysStreak = consecutive,
            activeLast7Days = last7Count,
            activeToday = activeToday,
            headline = headline,
            supportiveSubtitle = subtitle
        )
    }
}
