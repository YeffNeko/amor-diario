package com.example.amordiario.ui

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
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleQuestion
import com.example.amordiario.data.CoupleRecipeDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.CoupleWishlistItemDoc
import com.example.amordiario.data.FriendshipRequestDoc
import com.example.amordiario.data.HandleHelper
import com.example.amordiario.data.LoveMessage
import com.example.amordiario.data.LovePreferences
import com.example.amordiario.data.LoveRepository
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.data.PetOutfit
import com.example.amordiario.data.RomanticSpotCategory
import com.example.amordiario.data.UserHandleDoc
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.data.formatFirestoreErrorForUser
import com.example.amordiario.notifications.LoveNotificationManager
import com.example.amordiario.util.DistanceHelper
import com.example.amordiario.util.RealWeatherData
import com.example.amordiario.util.RealWeatherService
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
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

    private val _featuredMessage = MutableStateFlow(
        CoupleContentRepository.allMessages[
            Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % CoupleContentRepository.allMessages.size
        ]
    )
    val featuredMessage: StateFlow<LoveMessage> = _featuredMessage.asStateFlow()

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

    private var aiJob: Job? = null
    private var mapsJob: Job? = null
    private var weatherJob: Job? = null

    private var lastSentBatteryPct: Int? = null
    private var lastSentCharging: Boolean? = null
    private var lastSentBatteryCoupleId: String? = null
    private val completingRequestIds = mutableSetOf<String>()

    val themePreset: StateFlow<AmorThemePreset> = preferences.themePresetFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AmorThemePreset.ROSE_CLASSIC)

    val isDarkMode: StateFlow<Boolean> = preferences.isDarkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val soundMuted: StateFlow<Boolean> = preferences.soundMutedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val notificationsEnabled: StateFlow<Boolean> = preferences.notificationsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val bgAnimationsEnabled: StateFlow<Boolean> = preferences.bgAnimationsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    val notifHour: StateFlow<Int> = preferences.notifHourFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 9)

    val notifMinute: StateFlow<Int> = preferences.notifMinuteFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0)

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
                    unwrapFirestoreError("No pudimos cargar tu perfil", error, "perfil (users/$currentUserId)")
                    emit(null)
                }
        },
        _seededUserProfile
    ) { observed, seeded ->
        when {
            observed != null && observed.handle.isNotBlank() -> observed
            observed != null && seeded != null && seeded.handle.isNotBlank() ->
                observed.copy(handle = seeded.handle, handleKey = seeded.handleKey)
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

    private val activeCoupleIdFlow = combine(
        canObserveFirestore,
        userProfile.map { it?.coupleId.orEmpty() }
    ) { ready, coupleId ->
        if (ready) coupleId else ""
    }.distinctUntilChanged()

    val coupleRoom: StateFlow<CoupleRoomDoc?> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(null)
            else repository.observeCoupleRoom(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError("No pudimos abrir tu sala de pareja", error, "sala de pareja (couples/$coupleId)", attemptAutoRepair = true)
                    emit(null)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val coupleMembers: StateFlow<List<CoupleMemberStatusDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeCoupleMembers(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError("No pudimos cargar los estados de pareja", error, "estados (couples/$coupleId/members)", attemptAutoRepair = true)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val chatMessages: StateFlow<List<CoupleChatMessageDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeChatMessages(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError("No pudimos cargar los mensajes", error, "mensajes (couples/$coupleId/messages)", attemptAutoRepair = true)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val memories: StateFlow<List<CoupleMemoryDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeMemories(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError("No pudimos cargar tus recuerdos", error, "recuerdos (couples/$coupleId/memories)", attemptAutoRepair = true)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val recipes: StateFlow<List<CoupleRecipeDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeRecipes(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError("No pudimos cargar las recetas", error, "recetas (couples/$coupleId/recipes)", attemptAutoRepair = true)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val wishlistItems: StateFlow<List<CoupleWishlistItemDoc>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId.isBlank()) flowOf(emptyList())
            else repository.observeWishlist(coupleId, currentUserId)
                .catch { error ->
                    unwrapFirestoreError("No pudimos cargar la lista de deseos", error, "deseos (couples/$coupleId/wishlist)", attemptAutoRepair = true)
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

        // Complete sender-side linking automatically when recipient accepts a friendshipRequest
        viewModelScope.launch {
            outgoingRequests.collect { list ->
                val accepted = list.firstOrNull { it.status == "accepted" && it.coupleId.isNotBlank() }
                if (accepted != null && completingRequestIds.add(accepted.id)) {
                    try {
                        val res = repository.completeAcceptedFriendshipRequest(accepted)
                        if (res.isSuccess && !res.getOrNull().isNullOrBlank()) {
                            triggerHearts()
                            _statusBanner.value = "¡${accepted.toName} aceptó tu solicitud! Ya están vinculados 💞"
                        }
                    } finally {
                        completingRequestIds.remove(accepted.id)
                    }
                }
            }
        }

        // Notify in real time when a new incoming friend request arrives
        viewModelScope.launch {
            incomingRequests.collect { list ->
                val latest = list.firstOrNull { it.status == "pending" } ?: return@collect
                val lastReqId = preferences.lastNotifiedRequestIdFlow.first()
                if (latest.id.isNotBlank() && latest.id != lastReqId) {
                    preferences.setLastNotifiedRequestId(latest.id)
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

        // Couple-ID filtered incoming message notifications
        viewModelScope.launch {
            chatMessages.collect { list ->
                val latest = list.lastOrNull() ?: return@collect
                val activeCoupleId = userProfile.value?.coupleId.orEmpty()
                if (activeCoupleId.isBlank()) return@collect
                if (latest.senderUid != currentUserId && latest.coupleId == activeCoupleId) {
                    val lastNotified = preferences.lastNotifiedMessageIdFlow.first()
                    if (latest.id.isNotBlank() && latest.id != lastNotified) {
                        preferences.setLastNotifiedMessageId(latest.id)
                        val preview = when (latest.msgType) {
                            "voice" -> "🎙️ Nota de voz (${latest.audioDurationSec ?: 0}s)"
                            "letter" -> "💌 Te envió una carta romántica"
                            "quiz" -> "✨ Compartió un duelo de preguntas"
                            "hug" -> "🫂 ¡Te envió un abrazo virtual!"
                            "call_invite", "voice_call" -> "📞 ¡Te está llamando por voz en la app!"
                            "video_call" -> "📹 ¡Te invita a videollamada en pareja!"
                            "noteit" -> "🎨 Te envió un dibujo/foto NoteIt"
                            "karaoke" -> "🎤 Te invitó a cantar en Karaoke"
                            "plan" -> "🗓️ Te compartió un plan de cita"
                            "fitness" -> "💪 ¡Completó un reto físico contigo!"
                            else -> latest.messageText.ifBlank { latest.stickerEmoji ?: "Nuevo mensaje de amor" }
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
    }

    fun prepareSignOut() {
        _isSigningOut.value = true
        _isAccountInitialized.value = false
        _isInitializingAccount.value = false
        _seededUserProfile.value = null
        _roomErrorMessage.value = null
    }

    fun ensureInitializedIfNeeded() {
        viewModelScope.launch {
            if (auth.currentUser?.uid == currentUserId &&
                !_isSigningOut.value &&
                !_isAccountInitialized.value &&
                !initMutex.isLocked
            ) {
                initializeSessionAndRoom(forceRefreshToken = false)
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
                _roomErrorMessage.value = "Falta iniciar sesión con Google para abrir tu sala de pareja."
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
                } else {
                    _isAccountInitialized.value = false
                    val err = initResult.exceptionOrNull()
                    val friendly = if (err != null) {
                        formatFirestoreErrorForUser(err, "No se pudo preparar tu sala de pareja en la nube.")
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
        viewModelScope.launch {
            try {
                val token = FirebaseMessaging.getInstance().token.await()
                if (!token.isNullOrBlank()) {
                    repository.syncMyFcmToken(token)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "FCM token sync skipped: ${e.message}")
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
        val friendly = formatFirestoreErrorForUser(root, "$prefix. Intenta de nuevo.", sourceLabel)
        _roomErrorMessage.value = friendly
        _statusBanner.value = friendly
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun triggerHearts() {
        _heartTrigger.value = _heartTrigger.value + 1
    }

    fun setThemePreset(preset: AmorThemePreset) {
        viewModelScope.launch {
            preferences.setThemePreset(preset)
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val next = if (themePreset.value.isDark) {
                AmorThemePreset.ROSE_CLASSIC
            } else {
                AmorThemePreset.STARRY_NIGHT
            }
            preferences.setThemePreset(next)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setDarkMode(enabled)
        }
    }

    fun toggleSoundMuted() {
        viewModelScope.launch {
            preferences.setSoundMuted(!soundMuted.value)
        }
    }

    fun setSoundMuted(muted: Boolean) {
        viewModelScope.launch {
            preferences.setSoundMuted(muted)
        }
    }

    fun updateNotificationSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            preferences.setNotificationSettings(enabled, hour, minute)
            _statusBanner.value = "Preferencias de notificación guardadas"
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

    fun searchUserByHandle(query: String) {
        viewModelScope.launch {
            _searchHandleLoading.value = true
            _searchHandleError.value = null
            _searchHandleResult.value = null
            val formatted = HandleHelper.formatHandleDisplay(query)
            val result = repository.searchUserByHandle(formatted)
            _searchHandleLoading.value = false
            if (result.isSuccess) {
                val found = result.getOrNull()
                if (found == null) {
                    _searchHandleError.value = "No encontramos a nadie con el ID $formatted."
                } else if (found.ownerUid == currentUserId) {
                    _searchHandleError.value = "Ese es tu propio ID (${found.handle}). Busca el ID de tu pareja."
                } else {
                    _searchHandleResult.value = found
                }
            } else {
                val err = result.exceptionOrNull()
                _searchHandleError.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "No pudimos buscar ese ID.")
                } else {
                    "No pudimos buscar ese ID."
                }
            }
        }
    }

    fun clearHandleSearch() {
        _searchHandleResult.value = null
        _searchHandleError.value = null
    }

    fun sendCoupleRequest(target: UserHandleDoc, mode: String) {
        viewModelScope.launch {
            val prof = userProfile.value
            val senderHandle = prof?.handle?.ifBlank { "@Amor26" } ?: "@Amor26"
            val senderName = prof?.boyfriendName?.ifBlank { "Tú" } ?: "Tú"
            val res = repository.sendFriendshipRequest(
                targetHandleDoc = target,
                senderHandle = senderHandle,
                senderName = senderName,
                relationshipMode = mode
            )
            if (res.isSuccess) {
                triggerHearts()
                _searchHandleResult.value = null
                _searchHandleError.value = null
                _statusBanner.value = "Solicitud enviada a ${target.displayName} (${target.handle}) 💌"
            } else {
                val err = res.exceptionOrNull()
                _searchHandleError.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "No se pudo enviar la solicitud.")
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
                    triggerHearts()
                    _statusBanner.value = "¡Vinculados con ${request.fromName}! Su sala compartida está lista 💞"
                } else {
                    _statusBanner.value = "Solicitud de ${request.fromHandle} rechazada."
                }
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "No se pudo procesar la solicitud.")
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
                _statusBanner.value = "Solicitud cancelada."
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "No se pudo cancelar la solicitud.")
                } else {
                    "No se pudo cancelar la solicitud."
                }
            }
        }
    }

    fun updateRelationshipMode(mode: String) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        viewModelScope.launch {
            val res = repository.updateRelationshipMode(coupleId, mode)
            if (res.isSuccess) {
                val label = if (mode == "nearby") "Cercana 🏡" else "A distancia 🌍"
                _statusBanner.value = "Modalidad de pareja actualizada: $label"
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "No se pudo cambiar la modalidad")
                } else {
                    "No se pudo cambiar la modalidad"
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
                triggerHearts()
                "Perfil de pareja actualizado ❤️"
            } else {
                val err = result.exceptionOrNull()
                if (err != null) formatFirestoreErrorForUser(err, "Error al guardar perfil")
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
                _statusBanner.value = "Inicia sesión con Google para cuidar a tu mascota."
                return@launch
            }
            var coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            if (coupleId == null) {
                val initRes = repository.ensureUserInitialized()
                coupleId = initRes.getOrNull()?.coupleId?.takeIf { it.isNotBlank() }
            }
            if (coupleId == null) {
                _statusBanner.value = "Conectando tu sala de pareja, intenta en un segundo."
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
                    _statusBanner.value = feedbackMessage
                }
            } else {
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "No se pudo actualizar la mascota")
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
                triggerHearts()
                _statusBanner.value = if (newlyPurchased) {
                    "¡Compraste y equipaste ${outfit.displayName} ${outfit.emoji}! 🛍️✨"
                } else {
                    "¡Equipaste ${outfit.displayName} ${outfit.emoji}! 🐾"
                }
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "No se pudo equipar el accesorio")
                } else {
                    "No se pudo equipar el accesorio"
                }
            }
        }
    }

    fun updateCoupleTastes(tastesCsv: String) {
        viewModelScope.launch {
            val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
                ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
                ?: return@launch
            val result = repository.updateCoupleTastes(coupleId, tastesCsv)
            _statusBanner.value = if (result.isSuccess) {
                triggerHearts()
                "¡Gustos de pareja actualizados! 💕"
            } else {
                val err = result.exceptionOrNull()
                if (err != null) formatFirestoreErrorForUser(err, "Error al guardar gustos")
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
                triggerHearts()
                _statusBanner.value = "Receta guardada en su diario 🍳"
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo guardar la receta") else null
            }
        }
    }

    fun toggleRecipeStatus(recipeId: String, currentStatus: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || recipeId.isBlank()) return
        viewModelScope.launch {
            val res = repository.toggleRecipeStatus(coupleId, recipeId, currentStatus)
            if (res.isSuccess && currentStatus != "completed") {
                repository.awardPetCoins(coupleId, 12L)
                triggerHearts()
                _statusBanner.value = "¡Receta cocinada juntos! +12 🪙"
            } else if (res.isFailure) {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo actualizar la receta") else null
            }
        }
    }

    fun deleteRecipe(recipeId: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || recipeId.isBlank()) return
        viewModelScope.launch {
            val res = repository.deleteRecipe(coupleId, recipeId)
            if (res.isFailure) {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo eliminar la receta") else null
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
                triggerHearts()
                _statusBanner.value = "¡Deseo agregado a su lista compartida! 🌟"
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo guardar el deseo") else null
            }
        }
    }

    fun toggleWishlistStatus(itemId: String, currentStatus: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || itemId.isBlank()) return
        viewModelScope.launch {
            val res = repository.toggleWishlistStatus(coupleId, itemId, currentStatus)
            if (res.isSuccess && currentStatus != "completed") {
                repository.awardPetCoins(coupleId, 15L)
                triggerHearts()
                _statusBanner.value = "¡Deseo cumplido en pareja! +15 🪙"
            } else if (res.isFailure) {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo actualizar el deseo") else null
            }
        }
    }

    fun deleteWishlistItem(itemId: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || itemId.isBlank()) return
        viewModelScope.launch {
            val res = repository.deleteWishlistItem(coupleId, itemId)
            if (res.isFailure) {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo eliminar el deseo") else null
            }
        }
    }

    fun discoverCouplePlaces(category: RomanticSpotCategory) {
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
                repository.awardPetCoins(coupleId, 8L)
                triggerHearts()
                _statusBanner.value = "¡Lugar guardado en sus Planes y Lista de Deseos! 📍💖 (+8 🪙)"
            } else {
                val err = wishRes.exceptionOrNull() ?: memRes.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo guardar el plan") else null
            }
        }
    }

    fun updateMyMood(emoji: String, label: String, note: String?, timeSlot: String? = null) {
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
                _statusBanner.value = "Ánimo del día guardado: $emoji $label (+6 🪙)"
            } else {
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "No se pudo actualizar estado")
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
                locationShared = true
            )
            if (result.isSuccess) {
                triggerHearts()
                _statusBanner.value = "Ubicación GPS actualizada ($cityLabel) 📍"
            } else {
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "Error al guardar GPS")
                } else {
                    "Error al guardar GPS"
                }
            }
        }
    }

    fun sendVirtualHug() {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val partnerUid = members.firstOrNull { it != currentUserId } ?: currentUserId
        val senderName = userProfile.value?.boyfriendName ?: "Tú"

        viewModelScope.launch {
            repository.sendVirtualHug(coupleId, partnerUid)
            repository.sendChatMessage(
                coupleId = coupleId,
                memberUids = members,
                senderName = senderName,
                messageText = "¡Te envié un abrazo virtual enorme a través de la distancia! 🫂💖",
                stickerEmoji = "🫂",
                msgType = "hug"
            )
            triggerHearts()
            _statusBanner.value = "¡Abrazo virtual enviado a tu pareja! 🫂"
        }
    }

    fun sendChatMessage(
        text: String,
        stickerEmoji: String? = null,
        msgType: String = "text",
        audioBase64: String? = null,
        audioDurationSec: Long? = null,
        imageBase64: String? = null,
        mediaUrl: String? = null
    ) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank()) return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val senderName = userProfile.value?.boyfriendName ?: "Tú"

        viewModelScope.launch {
            val result = repository.sendChatMessage(
                coupleId = coupleId,
                memberUids = members,
                senderName = senderName,
                messageText = text,
                stickerEmoji = stickerEmoji,
                msgType = msgType,
                audioBase64 = audioBase64,
                audioDurationSec = audioDurationSec,
                imageBase64 = imageBase64,
                mediaUrl = mediaUrl
            )
            if (result.isSuccess) {
                triggerHearts()
            } else {
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) {
                    formatFirestoreErrorForUser(err, "No se pudo enviar el mensaje")
                } else {
                    "No se pudo enviar el mensaje"
                }
            }
        }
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
            if (result.isFailure) {
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo reaccionar al mensaje") else null
            }
        }
    }

    fun updateMyAvatar(avatarBase64: String?, photoUrl: String? = auth.currentUser?.photoUrl?.toString()) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val resolvedPhotoUrl = if (avatarBase64 == null && photoUrl.isNullOrBlank()) {
            auth.currentUser?.photoUrl?.toString()?.take(500)?.ifBlank { null }
        } else {
            photoUrl?.take(500)?.ifBlank { null }
        }
        viewModelScope.launch {
            val result = repository.updateMyAvatar(coupleId, avatarBase64, resolvedPhotoUrl)
            if (result.isSuccess) {
                triggerHearts()
                _statusBanner.value = if (avatarBase64 != null) {
                    "Tu foto de perfil se actualizó 📸💖"
                } else {
                    "Foto de perfil restaurada ✨"
                }
            } else {
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo actualizar tu foto") else null
            }
        }
    }

    fun setBgAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setBgAnimationsEnabled(enabled)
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
                triggerHearts()
                _statusBanner.value = "¡Guardado en sus recuerdos compartidos! ✨"
            } else {
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo guardar el recuerdo") else null
            }
        }
    }

    fun deleteMemory(memoryId: String) {
        val coupleId = userProfile.value?.coupleId.orEmpty()
        if (coupleId.isBlank() || memoryId.isBlank()) return
        viewModelScope.launch {
            val result = repository.deleteMemory(coupleId, memoryId)
            if (result.isFailure) {
                val err = result.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo eliminar el recuerdo") else null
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
                repository.awardPetCoins(coupleId, 12L)
                triggerHearts()
                _statusBanner.value = "¡Respuesta guardada! Se desbloquea cuando ambos respondan 🔒✨ (+12 🪙)"
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo guardar la respuesta") else null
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
                repository.awardPetCoins(coupleId, 15L)
                triggerHearts()
                _statusBanner.value = "¡Cita en Casa guardada en su historial! 🕯️🍿 (+15 🪙)"
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo guardar la cita") else null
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
                repository.awardPetCoins(coupleId, 10L)
                triggerHearts()
                _statusBanner.value = "¡Susurro guardado en su Rincón de Voz! 🎙️💞 (+10 🪙)"
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo guardar el susurro") else null
            }
        }
    }

    fun saveSupportCapsule(title: String, body: String, moodHint: String) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        val members = coupleRoom.value?.memberUids ?: listOf(currentUserId)
        val authorName = userProfile.value?.boyfriendName ?: "Tú"
        viewModelScope.launch {
            val res = repository.saveMemory(
                coupleId = coupleId,
                memberUids = members,
                memoryType = "capsule",
                title = title.trim().ifBlank { "Para cuando necesites ánimo 💛" },
                body = body.trim(),
                category = moodHint.trim().ifBlank { "De $authorName" },
                emoji = "💊",
                eventTimestamp = System.currentTimeMillis()
            )
            if (res.isSuccess) {
                repository.awardPetCoins(coupleId, 10L)
                triggerHearts()
                _statusBanner.value = "¡Cápsula de apoyo sellada con amor! 💊💛 (+10 🪙)"
            } else {
                val err = res.exceptionOrNull()
                _statusBanner.value = if (err != null) formatFirestoreErrorForUser(err, "No se pudo sellar la cápsula") else null
            }
        }
    }

    fun openSupportCapsule(memory: CoupleMemoryDoc) {
        val coupleId = coupleRoom.value?.id?.takeIf { it.isNotBlank() }
            ?: userProfile.value?.coupleId?.takeIf { it.isNotBlank() }
            ?: return
        if (memory.id.isBlank()) return
        viewModelScope.launch {
            val res = repository.markCapsuleOpened(coupleId, memory.id)
            if (res.isSuccess) {
                triggerHearts()
                _statusBanner.value = "💛 Abriste una cápsula de cariño para ti"
            }
        }
    }

    fun refreshRealWeather() {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            val self = coupleMembers.value.firstOrNull { it.userId == currentUserId }
            val partner = coupleMembers.value.firstOrNull { it.userId != currentUserId }
            val hasAnyCoords = (self?.latitude != null && self.longitude != null) ||
                (partner?.latitude != null && partner.longitude != null)
            if (!hasAnyCoords) return@launch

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
            } finally {
                _weatherLoading.value = false
            }
        }
    }

    fun searchCityWeather(cityQuery: String) {
        viewModelScope.launch {
            _weatherLoading.value = true
            try {
                val geo = RealWeatherService.geocodeCity(cityQuery)
                if (geo == null) {
                    _statusBanner.value = "No encontramos la ciudad \"$cityQuery\". Intenta con otra."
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
        val candidates = CoupleContentRepository.allMessages.filter { it.id != _featuredMessage.value.id }
        if (candidates.isNotEmpty()) {
            _featuredMessage.value = candidates.random()
            triggerHearts()
        }
    }

    fun pickNextQuestion() {
        val candidates = CoupleContentRepository.allQuestions.filter { it.id != _currentQuestion.value.id }
        if (candidates.isNotEmpty()) {
            _currentQuestion.value = candidates.random()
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
            _aiState.value = AiUiState.Loading
            try {
                val prof = userProfile.value
                val myName = prof?.boyfriendName ?: "Tú"
                val partnerName = prof?.girlfriendNickname?.ifBlank { prof.girlfriendName } ?: "Mi Amor"
                val partnerStatus = coupleMembers.value.firstOrNull { it.userId != currentUserId }
                val partnerMood = partnerStatus?.let { "${it.moodEmoji} ${it.moodLabel}" }
                val distKm = computeDistanceKm()?.toInt()
                val daysTogether = prof?.anniversaryMillis?.let {
                    ((System.currentTimeMillis() - it) / 86_400_000L).coerceAtLeast(1L)
                }
                val weatherSummary = buildString {
                    _myWeather.value?.let { append("${it.cityLabel}: ${it.temperatureC.toInt()}°C (${it.conditionLabel})") }
                    _partnerWeather.value?.let {
                        if (isNotEmpty()) append(" | ")
                        append("$partnerName en ${it.cityLabel}: ${it.temperatureC.toInt()}°C (${it.conditionLabel})")
                    }
                }.takeIf { it.isNotBlank() }

                var finalBuffer = ""
                cupidoAiService.streamCupidoPrompt(
                    mode = mode,
                    userContext = userContext,
                    myName = myName,
                    partnerName = partnerName,
                    partnerMood = partnerMood,
                    distanceKm = distKm,
                    coupleTastes = coupleRoom.value?.coupleTastes,
                    weatherSummary = weatherSummary,
                    daysTogether = daysTogether
                ).collect { chunkedText ->
                    if (chunkedText.isNotBlank()) {
                        finalBuffer = chunkedText
                        _aiState.value = AiUiState.Streaming(chunkedText)
                    }
                }
                if (finalBuffer.isNotBlank()) {
                    _aiState.value = AiUiState.Success(finalBuffer)
                } else {
                    _aiState.value = AiUiState.Error("Varka no devolvió texto. Intenta nuevamente ✨")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Varka AI timed out", e)
                _aiState.value = AiUiState.Error("Varka tardó un poquito más de lo normal. Intenta de nuevo ✨")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Varka AI error", e)
                _aiState.value = AiUiState.Error(cupidoAiService.sanitizeAiErrorSpanish(e))
            }
        }
    }

    fun resetCupidoAi() {
        aiJob?.cancel()
        _aiState.value = AiUiState.Idle
    }
}
