package com.example.amordiario

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
import com.example.amordiario.call.CallType
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.AnimalSoundChatPayload
import com.example.amordiario.data.AppFontPreset
import com.example.amordiario.data.AppLanguage
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.ColorAccentPreset
import com.example.amordiario.data.CoupleChatMessageDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.LovePreferences
import com.example.amordiario.data.LoveRepository
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.data.SleepHelper
import com.example.amordiario.data.SleepQualityLevel
import com.example.amordiario.data.UsernameHelper
import com.example.amordiario.data.WeeklyGameLogic
import com.example.amordiario.notifications.LoveNotificationManager
import com.example.amordiario.ui.AiUiState
import com.example.amordiario.ui.LoveViewModel
import com.example.amordiario.ui.components.AmorEntrySplashOverlay
import com.example.amordiario.ui.components.AuthScreen
import com.example.amordiario.ui.components.CupidoAiDialog
import com.example.amordiario.ui.components.LiveTranslateDialog
import com.example.amordiario.ui.components.FloatingHeartsEffect
import com.example.amordiario.ui.components.FriendRequestDialog
import com.example.amordiario.ui.components.InAppCallScreen
import com.example.amordiario.ui.components.NoteItStudioDialog
import com.example.amordiario.ui.components.OnboardingTutorialOverlay
import com.example.amordiario.ui.components.RomanticBackground
import com.example.amordiario.ui.components.SleepTrackerPanel
import com.example.amordiario.ui.components.VideoCallDialog
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorControlShape
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.isDarkSurface
import com.example.amordiario.ui.components.isLiquidGlassTheme
import com.example.amordiario.ui.components.isPipBoyTerminalTheme
import com.example.amordiario.ui.components.liquidGlassChrome
import com.example.amordiario.ui.components.liquidGlassSpecularBorder
import com.example.amordiario.ui.components.AmorNavCapsule3D
import com.example.amordiario.ui.components.AmorNavPolicy
import com.example.amordiario.ui.components.AmorNavRail3D
import com.example.amordiario.ui.components.NavDestination
import com.example.amordiario.ui.screens.AmorChatScreen92
import com.example.amordiario.ui.screens.CoupleGamesScreen
import com.example.amordiario.ui.screens.FriendsSpaceScreen
import com.example.amordiario.ui.screens.HomeScreen
import com.example.amordiario.ui.screens.LongDistanceScreen
import com.example.amordiario.ui.screens.OurLoveHubScreen
import com.example.amordiario.ui.screens.SettingsScreen
import com.example.amordiario.ui.theme.AmorDiarioTheme
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AmorHaptics
import com.example.amordiario.util.AnimalSoundPlayer
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.BatteryMonitor
import com.example.amordiario.util.GameSoundEffect
import com.example.amordiario.util.LocalSoundManager
import com.example.amordiario.util.SoundManager
import com.example.amordiario.wear.PhoneWearSyncManager
import com.example.amordiario.wear.WearActionBus
import com.example.amordiario.wear.WearSummaryPayload
import com.example.amordiario.widget.AmorWidgetOption
import com.example.amordiario.widget.AmorWidgetProvider
import com.example.amordiario.widget.AnniversaryCountdownGlanceReceiver
import com.example.amordiario.widget.CoupleDaysGlanceReceiver
import com.example.amordiario.widget.DaysTogetherWidgetProvider
import com.example.amordiario.widget.DistanceMessageGlanceReceiver
import com.example.amordiario.widget.FavoriteAnimalSoundsGlanceReceiver
import com.example.amordiario.widget.LatestMoodGlanceReceiver
import com.example.amordiario.widget.NoteItPhotoWidgetProvider
import com.example.amordiario.widget.PetAndMoodWidgetProvider
import com.example.amordiario.widget.PhotoLoveCounterWidgetProvider
import com.example.amordiario.widget.QuickHeartbeatGlanceReceiver
import com.example.amordiario.widget.WidgetCenterDialog
import com.example.amordiario.widget.WidgetPreviewData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

private fun Context.withAppLocale(language: AppLanguage): Context {
    val locale = Locale.forLanguageTag(language.code)
    Locale.setDefault(locale)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    config.setLocales(android.os.LocaleList(locale))
    val localized = createConfigurationContext(config)
    return object : ContextWrapper(this) {
        override fun getResources(): Resources = localized.resources
    }
}

class MainActivity : ComponentActivity() {

    private val inviteHandleState = mutableStateOf<String?>(null)
    private val openInviteLinkSoundTrigger = mutableStateOf(false)
    private val openRequestsTrigger = mutableStateOf(false)
    private val openTabTrigger = mutableStateOf<NavDestination?>(null)
    private val openHubTabTrigger = mutableStateOf<Int?>(null)
    private val openCallIdTrigger = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        handleIncomingIntent(intent)

        val preferences = LovePreferences(applicationContext)

        @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this@MainActivity)
            val isWideLayout = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact
            val rootScope = rememberCoroutineScope()
            var startupReady by remember { mutableStateOf(false) }
            var showEntrySplash by rememberSaveable { mutableStateOf(true) }
            var welcomeChimePlayed by rememberSaveable { mutableStateOf(false) }

            val soundManager = remember { SoundManager(applicationContext) }
            val rootLifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(rootLifecycleOwner) {
                val obs = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                            soundManager.stopAll()
                        }
                        else -> Unit
                    }
                }
                rootLifecycleOwner.lifecycle.addObserver(obs)
                onDispose {
                    rootLifecycleOwner.lifecycle.removeObserver(obs)
                    soundManager.release()
                }
            }

            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    runCatching { Firebase.auth.currentUser }
                    runCatching { preferences.themePresetFlow.first() }
                    runCatching { preferences.colorAccentPresetFlow.first() }
                    runCatching { preferences.quietModeEnabledFlow.first() }
                    runCatching { preferences.fontPresetFlow.first() }
                    runCatching { preferences.bgAnimationsEnabledFlow.first() }
                    runCatching { preferences.soundEnabledFlow.first() }
                    runCatching { preferences.soundVolumeFlow.first() }
                    runCatching { preferences.appLanguageFlow.first() }
                }
                startupReady = true
            }

            val themePreset by preferences.themePresetFlow.collectAsStateWithLifecycle(
                initialValue = AmorThemePreset.ROSE_CLASSIC
            )
            val colorAccent by preferences.colorAccentPresetFlow.collectAsStateWithLifecycle(
                initialValue = ColorAccentPreset.THEME_DEFAULT
            )
            val quietModeEnabled by preferences.quietModeEnabledFlow.collectAsStateWithLifecycle(
                initialValue = false
            )
            val fontPreset by preferences.fontPresetFlow.collectAsStateWithLifecycle(
                initialValue = AppFontPreset.THEME_DEFAULT
            )
            val splashAnimationsEnabled by preferences.bgAnimationsEnabledFlow.collectAsStateWithLifecycle(
                initialValue = true
            )
            val soundEnabled by preferences.soundEnabledFlow.collectAsStateWithLifecycle(
                initialValue = true
            )
            val soundVolume by preferences.soundVolumeFlow.collectAsStateWithLifecycle(
                initialValue = 0.75f
            )
            val appLanguage by preferences.appLanguageFlow.collectAsStateWithLifecycle(
                initialValue = AppLanguage.ES
            )

            LaunchedEffect(soundEnabled, soundVolume) {
                soundManager.setSoundEnabled(soundEnabled)
                soundManager.setVolume(soundVolume)
                AnimalSoundPlayer.getInstance(applicationContext).setAudioPrefs(
                    enabled = soundEnabled,
                    volumeLevel = soundVolume
                )
            }

            LaunchedEffect(startupReady) {
                if (startupReady && !welcomeChimePlayed) {
                    welcomeChimePlayed = true
                    soundManager.play(AppSoundEffect.WELCOME)
                }
            }

            val openInviteSound by openInviteLinkSoundTrigger
            LaunchedEffect(openInviteSound, startupReady) {
                if (startupReady && openInviteSound) {
                    soundManager.play(AppSoundEffect.OPEN_LINK)
                    openInviteLinkSoundTrigger.value = false
                }
            }

            val localizedContext = remember(appLanguage) {
                this@MainActivity.withAppLocale(appLanguage)
            }
            val localizedConfig = remember(localizedContext) {
                localizedContext.resources.configuration
            }

            val authSessionFlow = remember(startupReady) {
                if (startupReady) Firebase.auth.authSessionFlow() else null
            }
            val initialAuthSession = remember(startupReady) {
                if (!startupReady) {
                    AuthSessionState.Loading
                } else {
                    val cachedUser = Firebase.auth.currentUser
                    if (cachedUser != null && cachedUser.uid.isNotBlank()) {
                        AuthSessionState.Authenticated(cachedUser)
                    } else {
                        AuthSessionState.Loading
                    }
                }
            }
            val authSession by (authSessionFlow ?: kotlinx.coroutines.flow.flowOf(AuthSessionState.Loading))
                .collectAsStateWithLifecycle(initialValue = initialAuthSession)

            val pendingInvite by inviteHandleState
            val openRequests by openRequestsTrigger
            val openTab by openTabTrigger
            val openHubTab by openHubTabTrigger
            val openCallId by openCallIdTrigger

            LaunchedEffect(startupReady, authSession) {
                if (startupReady && authSession == AuthSessionState.Unauthenticated) {
                    withContext(Dispatchers.IO) {
                        AmorWidgetProvider.clearSessionData(this@MainActivity)
                    }
                }
            }

            CompositionLocalProvider(
                LocalSoundManager provides soundManager,
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedConfig
            ) {
                AmorDiarioTheme(
                    themePreset = themePreset,
                    fontPreset = fontPreset,
                    colorAccent = colorAccent,
                    quietMode = quietModeEnabled
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (startupReady) {
                            when (val session = authSession) {
                                AuthSessionState.Loading -> {
                                    RomanticBackground(
                                        themePreset = themePreset,
                                        colorAccent = colorAccent,
                                        quietMode = quietModeEnabled
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text(
                                                    text = stringResource(R.string.auth_checking_session),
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
                                        onSelectThemePreset = { preset ->
                                            soundManager.play(AppSoundEffect.CHIP_SELECT)
                                            rootScope.launch { preferences.setThemePreset(preset) }
                                        },
                                        onAuthSuccess = { /* AuthStateListener emits Authenticated automatically */ }
                                    )
                                }

                                is AuthSessionState.Authenticated -> {
                                    key(session.user.uid) {
                                        AuthenticatedAmorApp(
                                            user = session.user,
                                            preferences = preferences,
                                            soundManager = soundManager,
                                            appLanguage = appLanguage,
                                            onSelectLanguage = { lang ->
                                                soundManager.play(AppSoundEffect.CHIP_SELECT)
                                                rootScope.launch { preferences.setAppLanguage(lang) }
                                            },
                                            themePreset = themePreset,
                                            colorAccent = colorAccent,
                                            quietModeEnabled = quietModeEnabled,
                                            fontPreset = fontPreset,
                                            isWideLayout = isWideLayout,
                                            pendingInviteHandle = pendingInvite,
                                            openRequestsFromIntent = openRequests,
                                            openTabFromIntent = openTab,
                                            openHubTabFromIntent = openHubTab,
                                            openCallIdFromIntent = openCallId,
                                            onConsumedInviteIntent = {
                                                inviteHandleState.value = null
                                                openRequestsTrigger.value = false
                                            },
                                            onConsumedTabIntent = {
                                                openTabTrigger.value = null
                                                openHubTabTrigger.value = null
                                            },
                                            onConsumedCallIntent = {
                                                openCallIdTrigger.value = null
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        if (showEntrySplash) {
                            AmorEntrySplashOverlay(
                                themePreset = themePreset,
                                animationsEnabled = splashAnimationsEnabled,
                                canDismiss = startupReady,
                                onFinished = { showEntrySplash = false }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val appContext = applicationContext
        lifecycleScope.launch(Dispatchers.IO) {
            val prefs = LovePreferences(appContext)
            val enabled = runCatching { prefs.soundEnabledFlow.first() }.getOrDefault(true)
            val volume = runCatching { prefs.soundVolumeFlow.first() }.getOrDefault(0.75f)
            AnimalSoundPlayer.getInstance(appContext).setAudioPrefs(
                enabled = enabled,
                volumeLevel = volume
            )
        }
    }

    override fun onDestroy() {
        AnimalSoundPlayer.getInstance(applicationContext).stop()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if ((intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return

        if (intent.getBooleanExtra(LoveNotificationManager.EXTRA_OPEN_REQUESTS, false)) {
            openRequestsTrigger.value = true
            intent.removeExtra(LoveNotificationManager.EXTRA_OPEN_REQUESTS)
        }
        when (intent.getStringExtra(AmorWidgetProvider.EXTRA_OPEN_TAB)?.lowercase()) {
            "chat" -> openTabTrigger.value = NavDestination.CHAT
            "distance", "map" -> openTabTrigger.value = NavDestination.DISTANCE
            "pet", "mascota" -> {
                openHubTabTrigger.value = 1
                openTabTrigger.value = NavDestination.OUR_LOVE
            }
            "our_love", "pareja" -> openTabTrigger.value = NavDestination.OUR_LOVE
            "games", "sounds", "sonidos" -> openTabTrigger.value = NavDestination.GAMES
        }
        intent.removeExtra(AmorWidgetProvider.EXTRA_OPEN_TAB)

        val openCallId = intent.getStringExtra(LoveNotificationManager.EXTRA_OPEN_CALL_ID)
        if (!openCallId.isNullOrBlank()) {
            openCallIdTrigger.value = openCallId.trim()
            intent.removeExtra(LoveNotificationManager.EXTRA_OPEN_CALL_ID)
        }

        val data: Uri? = intent.data
        val isSupportedInviteLink = data != null &&
            data.scheme.equals("amordiario", ignoreCase = true) &&
            data.host.equals("invite", ignoreCase = true)
        if (isSupportedInviteLink) {
            val rawUserParam = data?.getQueryParameter("user") ?: data?.getQueryParameter("handle")
            val normalized = UsernameHelper.normalize(rawUserParam.orEmpty())
            if (UsernameHelper.isValidFormat(normalized)) {
                inviteHandleState.value = "@$normalized"
            } else if (!rawUserParam.isNullOrBlank()) {
                inviteHandleState.value = rawUserParam.trim().take(32)
            }
            openInviteLinkSoundTrigger.value = true
            intent.data = null
        }
    }
}

@Composable
private fun AuthenticatedAmorApp(
    user: FirebaseUser,
    preferences: LovePreferences,
    soundManager: SoundManager,
    appLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    themePreset: AmorThemePreset,
    colorAccent: ColorAccentPreset,
    quietModeEnabled: Boolean,
    fontPreset: AppFontPreset,
    isWideLayout: Boolean,
    pendingInviteHandle: String?,
    openRequestsFromIntent: Boolean,
    openTabFromIntent: NavDestination?,
    openHubTabFromIntent: Int?,
    openCallIdFromIntent: String?,
    onConsumedInviteIntent: () -> Unit,
    onConsumedTabIntent: () -> Unit,
    onConsumedCallIntent: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: LoveViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                LoveViewModel(
                    appContext = context.applicationContext,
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
    val pendingChatMessages by viewModel.pendingChatMessages.collectAsStateWithLifecycle()
    val varkaLastSwitchMs by viewModel.varkaLastSwitchMs.collectAsStateWithLifecycle()
    val cachedPartnerAvatarBase64 by viewModel.cachedPartnerAvatarBase64.collectAsStateWithLifecycle()
    val cachedPartnerPhotoUrl by viewModel.cachedPartnerPhotoUrl.collectAsStateWithLifecycle()
    val cachedSelfAvatarBase64 by viewModel.cachedSelfAvatarBase64.collectAsStateWithLifecycle()
    val cachedSelfPhotoUrl by viewModel.cachedSelfPhotoUrl.collectAsStateWithLifecycle()
    val chatBackgroundPath by viewModel.chatBackgroundPath.collectAsStateWithLifecycle()
    val chatBackgroundPreset by viewModel.chatBackgroundPreset.collectAsStateWithLifecycle()
    val chatBackgroundAuthorName by viewModel.chatBackgroundAuthorName.collectAsStateWithLifecycle()
    val chatEdits by viewModel.chatEdits.collectAsStateWithLifecycle()
    val pendingDeletedMessageIds by viewModel.pendingDeletedMessageIds.collectAsStateWithLifecycle()
    val visibleChatMessages = remember(chatMessages, pendingDeletedMessageIds) {
        if (pendingDeletedMessageIds.isEmpty()) chatMessages
        else chatMessages.filter { it.id !in pendingDeletedMessageIds }
    }
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    val wishlistItems by viewModel.wishlistItems.collectAsStateWithLifecycle()
    val blindAnswers by viewModel.blindAnswers.collectAsStateWithLifecycle()
    val incomingRequests by viewModel.incomingRequests.collectAsStateWithLifecycle()
    val outgoingRequests by viewModel.outgoingRequests.collectAsStateWithLifecycle()
    val searchHandleResult by viewModel.searchHandleResult.collectAsStateWithLifecycle()
    val searchHandleLoading by viewModel.searchHandleLoading.collectAsStateWithLifecycle()
    val searchHandleError by viewModel.searchHandleError.collectAsStateWithLifecycle()
    val unlinkBusy by viewModel.unlinkBusy.collectAsStateWithLifecycle()
    val watchPaired by viewModel.watchPaired.collectAsStateWithLifecycle()
    val watchConnectedNodes by viewModel.watchConnectedNodes.collectAsStateWithLifecycle()
    val watchLastSyncMs by viewModel.watchLastSyncMs.collectAsStateWithLifecycle()
    val soundMuted by viewModel.soundMuted.collectAsStateWithLifecycle()
    val soundVolume by viewModel.soundVolume.collectAsStateWithLifecycle()
    val christmasMusicEnabled by viewModel.christmasMusicEnabled.collectAsStateWithLifecycle()
    val featuredMessage by viewModel.featuredMessage.collectAsStateWithLifecycle()
    val currentQuestion by viewModel.currentQuestion.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val notifHour by viewModel.notifHour.collectAsStateWithLifecycle()
    val notifMinute by viewModel.notifMinute.collectAsStateWithLifecycle()
    val customRemindersConfig by viewModel.customRemindersConfig.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val mapsDiscoveryState by viewModel.mapsDiscoveryState.collectAsStateWithLifecycle()
    val myWeather by viewModel.myWeather.collectAsStateWithLifecycle()
    val partnerWeather by viewModel.partnerWeather.collectAsStateWithLifecycle()
    val weatherLoading by viewModel.weatherLoading.collectAsStateWithLifecycle()
    val bgAnimationsEnabled by viewModel.bgAnimationsEnabled.collectAsStateWithLifecycle()
    val easterEggEnabled by viewModel.easterEggEnabled.collectAsStateWithLifecycle()
    val easterEggKeyword by viewModel.easterEggKeyword.collectAsStateWithLifecycle()
    val readReceiptsEnabled by viewModel.readReceiptsEnabled.collectAsStateWithLifecycle()
    val useSystemRingtone by viewModel.useSystemRingtone.collectAsStateWithLifecycle()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsStateWithLifecycle()
    val notificationSoundsEnabled by viewModel.notificationSoundsEnabled.collectAsStateWithLifecycle()
    val specialDateLabel by viewModel.specialDateLabel.collectAsStateWithLifecycle()
    val specialDateMillis by viewModel.specialDateMillis.collectAsStateWithLifecycle()
    val sleepLogs by viewModel.sleepLogs.collectAsStateWithLifecycle()
    val autoSleepState by viewModel.autoSleepState.collectAsStateWithLifecycle()
    val healthConnectAvailability by viewModel.healthConnectAvailability.collectAsStateWithLifecycle()
    val healthConnectGranted by viewModel.healthConnectGranted.collectAsStateWithLifecycle()
    val healthConnectSyncing by viewModel.healthConnectSyncing.collectAsStateWithLifecycle()
    val nightReminderEnabled by viewModel.nightReminderEnabled.collectAsStateWithLifecycle()
    val snowEnabled by viewModel.snowEnabled.collectAsStateWithLifecycle()
    val seasonalEffectsEnabled by viewModel.seasonalEffectsEnabled.collectAsStateWithLifecycle()
    val treeTabVisibility by viewModel.treeTabVisibility.collectAsStateWithLifecycle()
    val navCapsuleConfig by viewModel.navCapsuleConfig.collectAsStateWithLifecycle()
    val visibleNavDestinations = remember(navCapsuleConfig) {
        AmorNavPolicy.visibleDestinations(showTree = false, navCapsuleConfig)
    }
    val cachedWeeklyGoal by viewModel.cachedWeeklyGoal.collectAsStateWithLifecycle()
    val cachedCapsules by viewModel.cachedCapsules.collectAsStateWithLifecycle()
    val activeWeekKey = remember { WeeklyGameLogic.currentWeekKey() }
    val localWeekly3dScores by viewModel.localWeekly3dScoresFlow(activeWeekKey).collectAsStateWithLifecycle(initialValue = 0 to 0)
    val friendConnections by viewModel.friendConnections.collectAsStateWithLifecycle()
    val selectedFriendConnection by viewModel.selectedFriendConnection.collectAsStateWithLifecycle()
    val selectedFriendNotes by viewModel.selectedFriendNotes.collectAsStateWithLifecycle()
    val upcomingSpecialDates by viewModel.upcomingSpecialDates.collectAsStateWithLifecycle()
    val gentleStreakSummary by viewModel.gentleStreakSummary.collectAsStateWithLifecycle()
    val sharedStreakSummary by viewModel.sharedStreakSummary.collectAsStateWithLifecycle()
    val bondMode by viewModel.bondMode.collectAsStateWithLifecycle()
    val callUiState by viewModel.callUiState.collectAsStateWithLifecycle()
    val isInitializingAccount by viewModel.isInitializingAccount.collectAsStateWithLifecycle()
    val isAccountInitialized by viewModel.isAccountInitialized.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val roomErrorMessage by viewModel.roomErrorMessage.collectAsStateWithLifecycle()
    val heartTrigger by viewModel.heartTrigger.collectAsStateWithLifecycle()
    val usernameAvailability by viewModel.usernameAvailability.collectAsStateWithLifecycle()
    val isSavingUsername by viewModel.isSavingUsername.collectAsStateWithLifecycle()
    val usernameSaveError by viewModel.usernameSaveError.collectAsStateWithLifecycle()
    val hasSeenTutorial by viewModel.hasSeenTutorial.collectAsStateWithLifecycle()
    val hasDismissedHomeGuide by viewModel.hasDismissedHomeGuide.collectAsStateWithLifecycle()
    val showTutorialModal by viewModel.showTutorialModal.collectAsStateWithLifecycle()

    val selfStatus = remember(coupleMembers, user.uid) {
        coupleMembers.firstOrNull { it.userId == user.uid }
    }
    val partnerStatus = remember(coupleMembers, user.uid, profile?.partnerUid) {
        val linkedPartnerUid = profile?.partnerUid?.trim().orEmpty()
        if (linkedPartnerUid.isNotBlank()) {
            coupleMembers.firstOrNull { it.userId == linkedPartnerUid }
                ?: coupleMembers.firstOrNull { it.userId != user.uid }
        } else {
            coupleMembers.firstOrNull { it.userId != user.uid }
        }
    }

    var currentTab by remember { mutableStateOf(NavDestination.HOME) }
    LaunchedEffect(visibleNavDestinations) {
        if (currentTab !in visibleNavDestinations) {
            currentTab = visibleNavDestinations.firstOrNull() ?: NavDestination.HOME
        }
    }
    var hubInitialTab by remember { mutableIntStateOf(0) }
    var showFriendRequests by remember { mutableStateOf(false) }
    var showFriendsSpace by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var initialInviteQuery by remember { mutableStateOf("") }
    var showNoteItDialog by remember { mutableStateOf(false) }
    var showVideoCallDialog by remember { mutableStateOf(false) }
    var showWidgetCenter by remember { mutableStateOf(false) }
    var pendingOutgoingCallType by remember { mutableStateOf<CallType?>(null) }
    var cupidoAiMode by remember { mutableStateOf<CupidoAiMode?>(null) }
    var showLiveTranslate by remember { mutableStateOf(false) }
    var showSendInvasionDialog by remember { mutableStateOf(false) }
    var isAppForeground by remember { mutableStateOf(true) }
    var seenInvasionIds by remember(user.uid) {
        mutableStateOf(com.example.amordiario.data.ScreenInvasionEngine.loadSeenIds(context))
    }
    var lastInvasionSentAtMs by remember { mutableStateOf(0L) }
    val activePartnerUid = partnerStatus?.userId?.takeIf { it.isNotBlank() } ?: profile?.partnerUid.orEmpty()
    val isCoupleLinked = activePartnerUid.isNotBlank() && (coupleRoom?.memberUids?.size ?: 0) >= 2
    val remoteHistoryDoc = remember(memories) {
        memories.firstOrNull { it.id == com.example.amordiario.data.ChallengeHistoryEngine.DOC_ID }
    }
    var challengeHistory by remember(coupleRoom?.id) {
        mutableStateOf(
            remoteHistoryDoc?.body?.let { com.example.amordiario.data.ChallengeHistoryEngine.fromJson(it) }
                ?: com.example.amordiario.data.ChallengeHistoryEngine.loadCache(context)
        )
    }
    LaunchedEffect(remoteHistoryDoc?.body, remoteHistoryDoc?.eventTimestamp) {
        if (remoteHistoryDoc != null) {
            val parsed = com.example.amordiario.data.ChallengeHistoryEngine.fromJson(remoteHistoryDoc.body)
            if (parsed.updatedAtMs >= challengeHistory.updatedAtMs) {
                challengeHistory = parsed
                com.example.amordiario.data.ChallengeHistoryEngine.saveCache(context, parsed)
            }
        }
    }
    val activeInvasion = remember(memories, user.uid, activePartnerUid, seenInvasionIds, isCoupleLinked) {
        if (!isCoupleLinked) null
        else {
            val raw = memories.firstOrNull { it.id == com.example.amordiario.data.ScreenInvasionEngine.DOC_ID }?.body
            val ev = com.example.amordiario.data.ScreenInvasionEngine.fromJson(raw)
            if (ev != null && !seenInvasionIds.contains(ev.eventId) && ev.isValidFor(user.uid, activePartnerUid)) ev else null
        }
    }
    LaunchedEffect(activeInvasion?.eventId, isAppForeground) {
        if (activeInvasion != null && isAppForeground) {
            soundManager.play(if (activeInvasion.kind == "love_tap") AppSoundEffect.HEARTBEAT else AppSoundEffect.CHIP_SELECT)
        }
    }
    fun sendInvasion(sticker: String, label: String, reaction: String, kind: String = "invasion") {
        if (!isCoupleLinked) return
        val now = System.currentTimeMillis()
        if (now - lastInvasionSentAtMs < com.example.amordiario.data.ScreenInvasionEngine.COOLDOWN_MS) return
        lastInvasionSentAtMs = now
        val ev = com.example.amordiario.data.ScreenInvasionEngine.createEvent(
            senderUid = user.uid,
            targetUid = activePartnerUid,
            sticker = sticker,
            label = label,
            reaction = reaction,
            kind = kind,
            nowMs = now
        )
        viewModel.saveTurnGameState(
            com.example.amordiario.data.ScreenInvasionEngine.GAME_KEY,
            if (kind == "love_tap") "Cariño enviado" else "Invasión de pantalla",
            ev.toJson(),
            ev.sticker
        )
        soundManager.play(if (kind == "love_tap") AppSoundEffect.HEARTBEAT else AppSoundEffect.MSG_SENT)
    }
    fun recordMatchHistoryIfCompleted(gameKey: String, jsonBody: String) {
        try {
            val obj = org.json.JSONObject(jsonBody)
            var entryId = ""
            var winnerUid = ""
            var actorUid = obj.optString("actorUid", obj.optString("lastActorUid", user.uid))
            var summary = ""
            when (gameKey) {
                com.example.amordiario.data.TurnGameSync.GAME_TTT,
                com.example.amordiario.data.TurnGameSync.GAME_C4 -> {
                    val w = if (obj.isNull("winnerUid")) "" else obj.optString("winnerUid", "")
                    if (w.isBlank()) return
                    val round = obj.optInt("round", 1)
                    entryId = "${gameKey}_r${round}_${w.take(6)}"
                    winnerUid = w
                    summary = "Ronda $round"
                }
                com.example.amordiario.data.TurnGameSync.GAME_RPS -> {
                    if (!obj.optBoolean("revealed", false)) return
                    val w = if (obj.isNull("lastRoundWinnerUid")) "" else obj.optString("lastRoundWinnerUid", "")
                    if (w.isBlank()) return
                    val round = obj.optInt("round", 1)
                    entryId = "rps_r${round}_${w.take(6)}"
                    winnerUid = w
                    summary = "Ronda $round"
                }
                com.example.amordiario.data.TurnGameSync.GAME_KISS -> {
                    val scores = obj.optJSONObject("scores") ?: return
                    val myScore = scores.optInt(user.uid, 0)
                    val pScore = if (activePartnerUid.isNotBlank()) scores.optInt(activePartnerUid, 0) else 0
                    val total = myScore + pScore
                    if (total == 0 || total % 5 != 0) return
                    val w = when {
                        myScore > pScore -> user.uid
                        pScore > myScore -> activePartnerUid.ifBlank { "DRAW" }
                        else -> "DRAW"
                    }
                    entryId = "kiss_t${total}_r${obj.optInt("round", 1)}"
                    winnerUid = w
                    actorUid = obj.optString("senderUid", user.uid)
                    summary = "$myScore-$pScore 💋"
                }
                else -> return
            }
            val updated = com.example.amordiario.data.ChallengeHistoryEngine.recordResult(
                current = challengeHistory,
                entryId = entryId,
                mode = gameKey,
                winnerUid = winnerUid,
                actorUid = actorUid,
                summary = summary,
                partnerUid = activePartnerUid
            ) ?: return
            challengeHistory = updated
            com.example.amordiario.data.ChallengeHistoryEngine.saveCache(context, updated)
            viewModel.saveTurnGameState(
                com.example.amordiario.data.ChallengeHistoryEngine.GAME_KEY,
                "Historial de retos",
                updated.toJson(),
                "🏆"
            )
        } catch (_: Exception) {
            // ignore malformed JSON
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.soundEvents.collect { effect ->
            soundManager.play(effect)
            when (effect) {
                GameSoundEffect.MSG_SENT,
                GameSoundEffect.MSG_RECEIVED -> AmorHaptics.performSoftTap(context)
                GameSoundEffect.WHISPER -> AmorHaptics.performWhisperFeedback(context)
                GameSoundEffect.HEARTBEAT -> AmorHaptics.performHeartbeatPulse(context)
                else -> Unit
            }
        }
    }

    LaunchedEffect(openTabFromIntent, openHubTabFromIntent) {
        if (openTabFromIntent != null || openHubTabFromIntent != null) {
            if (openHubTabFromIntent != null) {
                hubInitialTab = openHubTabFromIntent
            }
            if (openTabFromIntent != null) {
                currentTab = openTabFromIntent
            }
            onConsumedTabIntent()
        }
    }

    var requestedNotificationPerm by rememberSaveable { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission response handled silently; in-app notifications work if granted */ }

    LaunchedEffect(openCallIdFromIntent) {
        val targetCallId = openCallIdFromIntent
        if (!targetCallId.isNullOrBlank()) {
            viewModel.notifyOpenedFromCallNotification(targetCallId)
            onConsumedCallIntent()
        }
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val callType = pendingOutgoingCallType
        pendingOutgoingCallType = null
        if (callType != null) {
            val micOk = results[Manifest.permission.RECORD_AUDIO] == true ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            val camOk = callType == CallType.VOICE ||
                results[Manifest.permission.CAMERA] == true ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            if (micOk && camOk) {
                viewModel.startCall(callType)
            } else {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(
                            if (callType == CallType.VIDEO) R.string.main_call_perm_video
                            else R.string.main_call_perm_voice
                        )
                    )
                }
            }
        }
    }

    fun launchCallWithPermissions(callType: CallType) {
        val required = if (callType == CallType.VIDEO) {
            arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
        } else {
            arrayOf(Manifest.permission.RECORD_AUDIO)
        }
        val granted = required.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (granted) {
            viewModel.startCall(callType)
        } else {
            pendingOutgoingCallType = callType
            callPermissionLauncher.launch(required)
        }
    }

    LaunchedEffect(notificationsEnabled) {
        if (notificationsEnabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !requestedNotificationPerm &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            delay(550L)
            requestedNotificationPerm = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Initialize user profile & couple room asynchronously when authenticated
    LaunchedEffect(user.uid) {
        viewModel.ensureInitializedIfNeeded()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, user.uid) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isAppForeground = true
                    viewModel.ensureInitializedIfNeeded()
                    viewModel.setPresenceOnline(true)
                    viewModel.refreshHealthConnectStatus()
                    viewModel.refreshWatchConnectionStatus()
                    scope.launch(Dispatchers.IO) {
                        runCatching {
                            com.example.amordiario.sleep.AutoSleepMonitor.onAppResumed(context)
                        }
                        viewModel.syncPendingAutoSleepIfPossible()
                    }
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isAppForeground = false
                    viewModel.setPresenceOnline(false)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.setPresenceOnline(false)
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

    fun formatWearPresenceLabel(partner: CoupleMemberStatusDoc?): String {
        if (partner == null) return "Esperando conexión"
        val now = System.currentTimeMillis()
        val typingUntil = partner.typingUntilMillis ?: 0L
        if (typingUntil > now) return "Escribiendo... ✍️"
        val lastActive = partner.lastActiveAtMillis ?: 0L
        if (partner.onlineNow == true && (lastActive == 0L || (now - lastActive) < 120_000L)) {
            return "En línea ahora 🟢"
        }
        return if (lastActive > 0L) {
            val mins = ((now - lastActive).coerceAtLeast(0L)) / 60_000L
            when {
                mins < 1L -> "En línea hace un momento"
                mins < 60L -> "Últ. vez hace $mins min"
                else -> {
                    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(lastActive))
                    "Últ. vez $timeStr"
                }
            }
        } else {
            "Conectados 💞"
        }
    }

    fun syncWidgets(customImageBase64: String? = null) {
        val prof = profile
        val myName = selfStatus?.displayName?.takeIf { it.isNotBlank() }
            ?: prof?.boyfriendName?.takeIf { it.isNotBlank() }
            ?: "Tú"
        val partnerName = prof?.girlfriendNickname?.takeIf { it.isNotBlank() }
            ?: partnerStatus?.displayName?.takeIf { it.isNotBlank() && it != myName }
            ?: prof?.girlfriendName?.takeIf { it.isNotBlank() && it != myName }
            ?: "Mi Amor"
        val daysTogether = com.example.amordiario.data.CalendarDateHelper.daysTogether(prof?.anniversaryMillis ?: System.currentTimeMillis())
        val reunionTarget = coupleRoom?.reunionMillis ?: prof?.reunionMillis ?: 0L
        val signedReunion = com.example.amordiario.data.CalendarDateHelper.signedDaysUntilReunion(reunionTarget.takeIf { it > 0L })
        val daysToReunion = (signedReunion ?: 0L).coerceAtLeast(0L)
        val hasCouple = (coupleRoom?.memberUids?.size ?: 0) >= 2 || !prof?.partnerUid.isNullOrBlank()

        val myInitials = myName.trim().split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "TÚ" }
        val partnerInitials = partnerName.trim().split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "❤️" }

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

        val partnerWhisper = memories.firstOrNull {
            it.memoryType == "whisper" && it.authorUid != user.uid && !it.audioBase64.isNullOrBlank()
        }
        val partnerMsg = chatMessages.lastOrNull { it.senderUid != user.uid } ?: chatMessages.lastOrNull()
        val partnerWhisperTs = partnerWhisper?.createdAt?.toDate()?.time ?: partnerWhisper?.eventTimestamp ?: 0L
        val partnerMsgTs = partnerMsg?.createdAt?.toDate()?.time ?: 0L

        val (lastSender, lastPreview, lastMsgAt) = if (partnerWhisper != null && partnerWhisperTs >= partnerMsgTs) {
            Triple(
                partnerWhisper.category?.ifBlank { partnerName } ?: partnerName,
                "🎙️ Susurro: ${partnerWhisper.title.ifBlank { "Nota de voz" }}",
                partnerWhisperTs
            )
        } else if (partnerMsg != null) {
            val senderLabel = if (partnerMsg.senderUid == user.uid) "Tú" else partnerMsg.senderName.ifBlank { partnerName }
            val previewText = when (partnerMsg.msgType) {
                "voice" -> "🎙️ Nota de voz (${partnerMsg.audioDurationSec ?: 1L}s)"
                "noteit" -> "🎨 NoteIt: ${partnerMsg.messageText.ifBlank { "Dibujo" }}"
                "hug" -> "🫂 ¡Te envió un abrazo y latido!"
                "letter" -> "💌 Carta romántica"
                else -> partnerMsg.messageText
                    .removePrefix("[CARTA_ROMANTICA]:")
                    .removePrefix("[DUELO_PREGUNTAS]:")
                    .trim()
                    .ifBlank { partnerMsg.stickerEmoji ?: "💬 Mensaje nuevo" }
            }.take(72)
            Triple(senderLabel, previewText, partnerMsgTs)
        } else {
            Triple("", "", 0L)
        }

        val distKm = viewModel.computeDistanceKm() ?: -1.0
        val locUpdatedAt = maxOf(
            partnerStatus?.locationUpdatedAtMillis ?: 0L,
            selfStatus?.locationUpdatedAtMillis ?: 0L
        )

        viewModel.flushPendingPetOps()
        AmorWidgetProvider.updateWidgetDataAndRefresh(
            context = context,
            coupleTitle = "💖 $myName & $partnerName",
            daysText = "❤️ $daysTogether ${if (daysTogether == 1L) "día" else "días"} juntos",
            moodText = moodStr,
            weatherText = weatherStr,
            petStatusLine = petStatusLine,
            petEmoji = petComputed.species.emoji,
            petTitle = petTitle,
            petBars = petBars,
            reunionBadge = when {
                signedReunion == null -> "✈️ —"
                signedReunion < 0L -> "✈️ Pasada"
                signedReunion == 0L -> "💞 ¡Hoy!"
                else -> "✈️ ${signedReunion}d"
            },
            bothMoods = bothMoods,
            noteItCaption = caption,
            latestNoteItBase64 = customImageBase64 ?: latestNoteItImageBase64,
            exactDaysCount = daysTogether,
            anniversaryMillis = prof?.anniversaryMillis ?: 0L,
            reunionMillis = reunionTarget,
            isLoggedIn = true,
            hasCouple = hasCouple,
            myInitials = myInitials,
            partnerInitials = partnerInitials,
            partnerName = partnerName,
            partnerLastSeen = formatWearPresenceLabel(partnerStatus),
            partnerAvatarBase64 = partnerStatus?.avatarBase64,
            selfAvatarBase64 = selfStatus?.avatarBase64,
            distanceKm = distKm,
            selfCity = selfStatus?.cityLabel.orEmpty(),
            partnerCity = partnerStatus?.cityLabel.orEmpty(),
            locationUpdatedAtMillis = locUpdatedAt,
            lastMessageSender = lastSender,
            lastMessagePreview = lastPreview,
            lastMessageAtMillis = lastMsgAt,
            themeKey = themePreset.key,
            bondMode = bondMode.key,
            selfName = myName,
            selfMoodEmoji = selfStatus?.moodEmoji ?: "🥰",
            selfMoodLabel = selfStatus?.moodLabel ?: "Feliz",
            selfMoodNote = selfStatus?.moodNote.orEmpty(),
            selfMoodAtMillis = selfStatus?.updatedAt?.toDate()?.time ?: 0L,
            partnerMoodEmoji = partnerStatus?.moodEmoji ?: "💌",
            partnerMoodLabel = partnerStatus?.moodLabel ?: "Pensando en ti",
            partnerMoodNote = partnerStatus?.moodNote.orEmpty(),
            partnerMoodAtMillis = partnerStatus?.updatedAt?.toDate()?.time ?: 0L
        )
    }

    fun compactWearMessages(messages: List<CoupleChatMessageDoc>, myUid: String): String {
        if (messages.isEmpty()) return ""
        return messages.takeLast(4).joinToString("\n") { msg ->
            val who = if (msg.senderUid == myUid) "Tú" else msg.senderName.ifBlank { "Amor" }.substringBefore(" ")
            val body = when (msg.msgType) {
                "voice" -> "🎤 Audio (${msg.audioDurationSec ?: 1L}s)"
                "noteit" -> "🎨 NoteIt: ${msg.messageText.ifBlank { "Dibujo" }}"
                "hug" -> "🫂 Abrazo Virtual"
                "letter" -> "💌 Carta romántica"
                else -> msg.messageText.ifBlank { msg.stickerEmoji ?: "" }
            }.replace("\n", " ").trim().take(52)
            "$who: $body"
        }
    }

    fun buildWearPayload(): WearSummaryPayload {
        val prof = profile
        val myName = selfStatus?.displayName?.takeIf { it.isNotBlank() }
            ?: prof?.boyfriendName?.takeIf { it.isNotBlank() }
            ?: "Tú"
        val partnerName = prof?.girlfriendNickname?.takeIf { it.isNotBlank() }
            ?: partnerStatus?.displayName?.takeIf { it.isNotBlank() && it != myName }
            ?: prof?.girlfriendName?.takeIf { it.isNotBlank() && it != myName }
            ?: "Mi Amor"
        val daysTogether = com.example.amordiario.data.CalendarDateHelper.daysTogether(prof?.anniversaryMillis ?: System.currentTimeMillis())
        val reunionTarget = coupleRoom?.reunionMillis ?: prof?.reunionMillis ?: 0L
        val daysToReunion = com.example.amordiario.data.CalendarDateHelper.daysUntilReunion(reunionTarget.takeIf { it > 0L })
        val partnerMood = partnerStatus?.let { "${it.moodEmoji} ${it.moodLabel}" } ?: "💌 Conectados"
        val myMood = selfStatus?.let { "${it.moodEmoji} ${it.moodLabel}" } ?: "🥰 Feliz"
        val quickNote = partnerStatus?.moodNote?.takeIf { it.isNotBlank() }
            ?: latestNoteIt?.title
            ?: "Te pienso mucho hoy 💖"
        val petComputed = PetLifecycleHelper.compute(coupleRoom, daysTogether)
        val petSummary = "${petComputed.species.emoji} ${petComputed.petName} · Nv.${petComputed.level} · 🪙${petComputed.coins}"
        val distKm = viewModel.computeDistanceKm() ?: -1.0
        val dayKey = CoupleContentRepository.currentDayKey()
        val dailyQ = CoupleContentRepository.getDailyBlindQuestion(dayKey)
        val todayAnswers = blindAnswers.filter { it.dayKey == dayKey && it.questionId == dailyQ.id }
        val myAnswered = todayAnswers.any { it.authorUid == user.uid }
        val partnerAnswered = todayAnswers.any { it.authorUid != user.uid }
        val selfLocTs = selfStatus?.locationUpdatedAtMillis ?: 0L
        val partnerLocTs = partnerStatus?.locationUpdatedAtMillis ?: 0L
        val partnerStatusTs = partnerStatus?.lastActiveAtMillis
            ?: partnerStatus?.updatedAt?.toDate()?.time
            ?: 0L
        val myLatestSleep = sleepLogs.firstOrNull { it.userId == user.uid }
        val partnerLatestSleep = sleepLogs.firstOrNull { it.userId != user.uid }
        val mySleepSummary = myLatestSleep?.let {
            val q = SleepQualityLevel.fromKey(it.qualityKey)
            "${q.emoji} ${SleepHelper.formatDuration(it.durationMinutes)} · ${SleepHelper.formatClockMinutes(it.bedTimeMinutes)}→${SleepHelper.formatClockMinutes(it.wakeTimeMinutes)}"
        }.orEmpty()
        val partnerSleepSummary = partnerLatestSleep?.let {
            val q = SleepQualityLevel.fromKey(it.qualityKey)
            "${q.emoji} ${SleepHelper.formatDuration(it.durationMinutes)}"
        }.orEmpty()
        val sleepSourceLabel = when {
            myLatestSleep == null -> ""
            myLatestSleep.isFromWatch() -> context.getString(R.string.sleep_source_watch)
            myLatestSleep.isHealthConnect() -> context.getString(R.string.sleep_source_hc)
            myLatestSleep.isAutoDetected() -> context.getString(R.string.sleep_source_auto)
            else -> context.getString(R.string.sleep_source_manual)
        }

        val nowMs = System.currentTimeMillis()
        val partnerThinking = com.example.amordiario.data.ThinkingStatusLogic.resolveActiveThinkingStatus(
            memories = memories,
            excludeAuthorUid = user.uid,
            nowMillis = nowMs
        )
        val myThinking = com.example.amordiario.data.ThinkingStatusLogic.resolveActiveThinkingStatus(
            memories = memories,
            targetAuthorUid = user.uid,
            nowMillis = nowMs
        )
        val todayWildcardCount = blindAnswers.count {
            it.dayKey == dayKey && com.example.amordiario.data.ThinkingStatusLogic.isWildcardQuestionId(it.questionId)
        }
        val weeklyRecap = com.example.amordiario.data.WeeklyRhythmLogic.computeWeeklyRhythmRecap(
            myUid = user.uid,
            partnerUid = partnerStatus?.userId ?: prof?.partnerUid.orEmpty(),
            myName = myName,
            partnerName = partnerName,
            blindAnswers = blindAnswers,
            memories = memories,
            messages = chatMessages,
            sleepLogs = sleepLogs,
            sharedStreakDays = sharedStreakSummary.sharedDaysStreak,
            local3dMyScore = localWeekly3dScores.first,
            local3dPartnerScore = localWeekly3dScores.second,
            nowMillis = nowMs
        )
        val windDownState = com.example.amordiario.data.WeeklyRhythmLogic.evaluateNightWindDown(
            nowMillis = nowMs,
            windowStartMinutes = autoSleepState.windowStartMinutes,
            nightReminderEnabled = nightReminderEnabled,
            sleepLogs = sleepLogs,
            currentUserId = user.uid,
            healthConnectGranted = healthConnectGranted,
            recentActivityMillis = autoSleepState.recentActivityMillis,
            windowCustomized = autoSleepState.windowCustomized
        )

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
            whisperDurationSec = latestWhisper?.audioDurationSec ?: 0L,
            distanceKm = distKm,
            selfCity = selfStatus?.cityLabel.orEmpty(),
            partnerCity = partnerStatus?.cityLabel.orEmpty(),
            locationUpdatedAtMillis = maxOf(partnerLocTs, selfLocTs),
            selfLocationUpdatedAtMillis = selfLocTs,
            partnerLocationUpdatedAtMillis = partnerLocTs,
            partnerStatusUpdatedAtMillis = partnerStatusTs,
            partnerPresenceLabel = formatWearPresenceLabel(partnerStatus),
            dailyQuestionText = "✨ ${dailyQ.question}",
            myQuestionAnswered = myAnswered,
            partnerQuestionAnswered = partnerAnswered,
            recentMessagesCompact = compactWearMessages(chatMessages, user.uid),
            appVersion = BuildConfig.VERSION_NAME,
            bondMode = bondMode.key,
            mySleepSummary = mySleepSummary,
            partnerSleepSummary = partnerSleepSummary,
            sleepSourceLabel = sleepSourceLabel,
            sharedStreak = sharedStreakSummary.sharedDaysStreak,
            thinkingText = partnerThinking?.let { "${it.emoji} ${it.message}" }.orEmpty(),
            thinkingExpiresAtMillis = partnerThinking?.expiresAtMillis ?: 0L,
            myThinkingText = myThinking?.let { "${it.emoji} ${it.message}" }.orEmpty(),
            myThinkingExpiresAtMillis = myThinking?.expiresAtMillis ?: 0L,
            wildcardAnsweredCount = todayWildcardCount,
            weeklyGoalDone = weeklyRecap.weeklyGoal.totalProgress,
            weeklyGoalTarget = weeklyRecap.weeklyGoal.weeklyTarget,
            weeklyActiveDays = weeklyRecap.activeDaysCount,
            windDownActive = windDownState.mode == com.example.amordiario.data.NightReminderMode.ACTIVE_WIND_DOWN,
            coupleId = coupleRoom?.id?.takeIf { it.isNotBlank() }
                ?: profile?.coupleId.orEmpty().trim()
        )
    }

    LaunchedEffect(
        profile,
        coupleRoom,
        coupleMembers,
        chatMessages,
        memories,
        blindAnswers,
        sleepLogs,
        localWeekly3dScores,
        nightReminderEnabled,
        healthConnectGranted,
        myWeather,
        partnerWeather,
        latestNoteItImageBase64,
        latestNoteIt?.title,
        latestWhisper?.id,
        sharedStreakSummary,
        themePreset,
        bondMode
    ) {
        withContext(Dispatchers.IO) {
            if (viewModel.isResettingPairing.value) return@withContext
            syncWidgets()
            if (profile != null || coupleRoom != null) {
                PhoneWearSyncManager.pushSummaryToWatch(context, buildWearPayload())
            }
        }
    }

    LaunchedEffect(Unit) {
        WearActionBus.actions.collect { action ->
            when (action.type) {
                "reset_pairing" -> {
                    viewModel.resetPairingCompletely {
                        scope.launch {
                            signOut(credentialManager = credentialManager, scope = scope)
                        }
                    }
                }
                "sync_now" -> {
                    if (!viewModel.isResettingPairing.value) {
                        scope.launch(Dispatchers.IO) {
                            PhoneWearSyncManager.pushSummaryToWatch(context, buildWearPayload())
                        }
                    }
                }
                "thinking" -> viewModel.publishThinkingStatus(
                    message = action.label.ifBlank { context.getString(R.string.thinking_preset_miss) },
                    emoji = action.emojiOrValue.ifBlank { "💭" }
                )
                "affection" -> viewModel.sendQuickAffectionFromWatch(
                    emoji = action.emojiOrValue,
                    note = action.label
                )
                "mood" -> viewModel.updateMyMood(
                    emoji = action.emojiOrValue,
                    label = action.label,
                    note = context.getString(R.string.wear_sent_from_watch_note)
                )
                "hug", "heartbeat" -> viewModel.sendVirtualHug()
                "note" -> viewModel.sendChatMessage(
                    text = context.getString(R.string.wear_note_from_watch_fmt, action.label),
                    stickerEmoji = action.emojiOrValue,
                    msgType = "text"
                )
                "reply" -> viewModel.sendChatMessage(
                    text = action.label,
                    stickerEmoji = action.emojiOrValue.ifBlank { null },
                    msgType = "text"
                )
            }
        }
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            val looksAlert = msg.contains("no ", ignoreCase = true) ||
                msg.contains("error", ignoreCase = true) ||
                msg.contains("couldn't", ignoreCase = true) ||
                msg.contains("could not", ignoreCase = true) ||
                msg.contains("failed", ignoreCase = true) ||
                msg.contains("offline", ignoreCase = true) ||
                msg.contains("unavailable", ignoreCase = true) ||
                msg.contains("sin conexión", ignoreCase = true) ||
                msg.contains("ocupad", ignoreCase = true) ||
                msg.contains("inválid", ignoreCase = true)
            if (looksAlert) {
                soundManager.play(AppSoundEffect.ALERT)
            }
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    BackHandler(enabled = currentTab != NavDestination.HOME) {
        soundManager.playTab(NavDestination.HOME.name)
        currentTab = NavDestination.HOME
    }

    val distanceKm = remember(coupleMembers) { viewModel.computeDistanceKm() }

    fun openCupidoAi(mode: CupidoAiMode) {
        soundManager.play(AppSoundEffect.CARD_OPEN)
        if (cupidoAiMode != mode && aiState !is AiUiState.Idle) {
            viewModel.resetCupidoAi()
        }
        cupidoAiMode = mode
    }

    fun pinSpecificWidget(option: AmorWidgetOption, customImageBase64: String? = null) {
        soundManager.play(AppSoundEffect.CARD_OPEN)
        scope.launch(Dispatchers.IO) {
            syncWidgets(customImageBase64)
        }
        val providerClass = when (option) {
            AmorWidgetOption.PHOTO_LOVE_COUNTER -> PhotoLoveCounterWidgetProvider::class.java
            AmorWidgetOption.GLANCE_COUPLE_DAYS -> CoupleDaysGlanceReceiver::class.java
            AmorWidgetOption.GLANCE_ANNIVERSARY_COUNTDOWN -> AnniversaryCountdownGlanceReceiver::class.java
            AmorWidgetOption.GLANCE_LATEST_MOOD -> LatestMoodGlanceReceiver::class.java
            AmorWidgetOption.GLANCE_DISTANCE_MSG -> DistanceMessageGlanceReceiver::class.java
            AmorWidgetOption.GLANCE_HEARTBEAT -> QuickHeartbeatGlanceReceiver::class.java
            AmorWidgetOption.GLANCE_ANIMAL_SOUNDS -> FavoriteAnimalSoundsGlanceReceiver::class.java
            AmorWidgetOption.DAYS_TOGETHER -> DaysTogetherWidgetProvider::class.java
            AmorWidgetOption.CLASSIC -> AmorWidgetProvider::class.java
            AmorWidgetOption.NOTEIT_FRAME -> NoteItPhotoWidgetProvider::class.java
            AmorWidgetOption.PET_AND_MOOD -> PetAndMoodWidgetProvider::class.java
        }
        val ok = AmorWidgetProvider.pinProvider(context, providerClass)
        Toast.makeText(
            context,
            if (ok) context.getString(R.string.main_widget_pin_confirm_fmt, context.getString(option.titleRes))
            else context.getString(R.string.main_widget_pin_manual),
            Toast.LENGTH_LONG
        ).show()
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val hideNavForLandscapeChat = isLandscape && currentTab == NavDestination.CHAT
    val isDarkTheme = isDarkSurface() || themePreset.isDark || colorAccent == ColorAccentPreset.NIGHT_TRANQUIL || quietModeEnabled
    val isGlassTheme = isLiquidGlassTheme() && !isDarkTheme
    val isPipBoyTheme = themePreset == AmorThemePreset.FALLOUT_VAULT3
    val isPokedexTheme = themePreset == AmorThemePreset.POKEDEX_TRAINER

    DisposableEffect(context, isDarkTheme) {
        var ctx: Context? = context
        var activity: ComponentActivity? = null
        while (ctx != null && activity == null) {
            activity = ctx as? ComponentActivity
            ctx = (ctx as? ContextWrapper)?.baseContext
        }
        activity?.let { act ->
            val barStyle = if (isDarkTheme) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                )
            }
            act.enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                act.window.isNavigationBarContrastEnforced = false
                act.window.isStatusBarContrastEnforced = false
            }
        }
        onDispose {}
    }

    RomanticBackground(
        themePreset = themePreset,
        colorAccent = colorAccent,
        quietMode = quietModeEnabled,
        animationsEnabled = bgAnimationsEnabled && !quietModeEnabled
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val useRail = isWideLayout
            val density = androidx.compose.ui.platform.LocalDensity.current
            val isChatEdgeToEdge = !showFriendsSpace && currentTab == NavDestination.CHAT
            val isImeOpen = WindowInsets.ime.getBottom(density) > 0
            val showFloatingChatNav = isChatEdgeToEdge && !useRail && !hideNavForLandscapeChat
            var chatNavOverlayHeight by remember { mutableStateOf(0.dp) }

            Scaffold(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!isChatEdgeToEdge && !useRail && !hideNavForLandscapeChat) {
                        AmorNavCapsule3D(
                            destinations = visibleNavDestinations,
                            currentTab = if (showFriendsSpace) null else currentTab,
                            bondMode = bondMode,
                            isDarkTheme = isDarkTheme,
                            isGlassTheme = isGlassTheme,
                            isPipBoyTheme = isPipBoyTheme,
                            isPokedexTheme = isPokedexTheme,
                            config = navCapsuleConfig,
                            onSelectTab = { dest ->
                                if (showFriendsSpace || currentTab != dest) {
                                    soundManager.playTab(dest.name)
                                }
                                showFriendsSpace = false
                                currentTab = dest
                            }
                        )
                    }
                }
            ) { innerPadding ->
                val layoutDir = androidx.compose.ui.platform.LocalLayoutDirection.current
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = innerPadding.calculateStartPadding(layoutDir),
                            end = innerPadding.calculateEndPadding(layoutDir),
                            top = if (isChatEdgeToEdge) 0.dp else innerPadding.calculateTopPadding(),
                            bottom = if (isChatEdgeToEdge) 0.dp else innerPadding.calculateBottomPadding()
                        )
                ) {
                    if (useRail && !hideNavForLandscapeChat) {
                        AmorNavRail3D(
                            destinations = visibleNavDestinations,
                            currentTab = if (showFriendsSpace) null else currentTab,
                            bondMode = bondMode,
                            isDarkTheme = isDarkTheme,
                            isGlassTheme = isGlassTheme,
                            isPipBoyTheme = isPipBoyTheme,
                            isPokedexTheme = isPokedexTheme,
                            config = navCapsuleConfig,
                            onSelectTab = { dest ->
                                if (showFriendsSpace || currentTab != dest) {
                                    soundManager.playTab(dest.name)
                                }
                                showFriendsSpace = false
                                currentTab = dest
                            }
                        )
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        AnimatedVisibility(visible = !roomErrorMessage.isNullOrBlank()) {
                            val errMsg = roomErrorMessage.orEmpty()
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                tonalElevation = 4.dp,
                                shape = amorSubcardShape(),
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
                                    @OptIn(ExperimentalLayoutApi::class)
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TextButton(
                                            onClick = {
                                                soundManager.play(AppSoundEffect.TAP)
                                                viewModel.clearRoomError()
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("room_error_dismiss_button")
                                        ) {
                                            Text("Cerrar", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        TextButton(
                                            onClick = {
                                                soundManager.play(AppSoundEffect.TAP)
                                                viewModel.prepareSignOut()
                                                scope.launch {
                                                    withContext(Dispatchers.IO) {
                                                        AmorWidgetProvider.clearSessionData(context)
                                                    }
                                                    signOut(credentialManager = credentialManager, scope = scope)
                                                }
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.main_switch_account),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                soundManager.play(AppSoundEffect.TAP)
                                                viewModel.retryAccountAndRoomSetup()
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.varka_dialog_retry),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            val currentProfile = profile
                            val myName = currentProfile?.boyfriendName ?: stringResource(R.string.common_you)
                            val partnerNick = currentProfile?.girlfriendNickname
                                ?.ifBlank { currentProfile.girlfriendName }
                                ?: stringResource(R.string.common_my_love)

                            val lastReadSelf = selfStatus?.lastReadChatMillis ?: 0L
                            val latestPartnerMsgMillis = chatMessages.lastOrNull { it.senderUid != user.uid }?.createdAt?.toDate()?.time ?: 0L
                            val hasUnreadPartnerMsg = latestPartnerMsgMillis > lastReadSelf

                            if (showFriendsSpace) {
                                FriendsSpaceScreen(
                                    friends = friendConnections,
                                    selectedFriend = selectedFriendConnection,
                                    notes = selectedFriendNotes,
                                    currentUserId = user.uid,
                                    isOnline = checkNetworkOnline(context),
                                    onSelectFriend = { viewModel.selectFriendConnection(it) },
                                    onAddFriend = { name, emoji, handle ->
                                        viewModel.addFriendConnection(name, emoji, handle)
                                    },
                                    onSendQuickAction = { conn, noteType, emoji, text ->
                                        viewModel.sendFriendQuickAction(conn, noteType, emoji, text)
                                    },
                                    onRemoveFriend = { connId ->
                                        viewModel.removeFriendConnection(connId)
                                    },
                                    onBack = { showFriendsSpace = false }
                                )
                            } else {
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = {
                                    (fadeIn(tween(180)) + slideInHorizontally(tween(180)) { it / 24 })
                                        .togetherWith(fadeOut(tween(130)) + slideOutHorizontally(tween(130)) { -it / 24 })
                                },
                                label = "main_tab_transition"
                            ) { activeTab ->
                                when (activeTab) {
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
                                    latestNoteIt = latestNoteIt,
                                    themePreset = themePreset,
                                    bondMode = bondMode,
                                    isWideLayout = isWideLayout,
                                    isAccountLoading = isInitializingAccount,
                                    accountErrorMessage = roomErrorMessage,
                                    onRequestCoupleResync = { viewModel.retryAccountAndRoomSetup() },
                                    onOpenFriendRequests = {
                                        soundManager.play(AppSoundEffect.CARD_OPEN)
                                        showFriendRequests = true
                                    },
                                    onToggleRelationshipMode = { nextMode -> viewModel.updateRelationshipMode(nextMode) },
                                    onOpenCupidoAi = { openCupidoAi(CupidoAiMode.LOVE_LETTER) },
                                    onOpenMoviesAi = { openCupidoAi(CupidoAiMode.MOVIES_SERIES) },
                                    onOpenNoteItStudio = {
                                        soundManager.play(AppSoundEffect.CARD_OPEN)
                                        showNoteItDialog = true
                                    },
                                    onOpenVideoCall = {
                                        soundManager.play(AppSoundEffect.CARD_OPEN)
                                        showVideoCallDialog = true
                                    },
                                    onPinHomeWidget = {
                                        soundManager.play(AppSoundEffect.CARD_OPEN)
                                        showWidgetCenter = true
                                    },
                                    onRefreshWeather = { viewModel.refreshRealWeather() },
                                    onLogDailyMood = { emoji, label, note, slot ->
                                        viewModel.updateMyMood(emoji, label, note, slot)
                                    },
                                    onSendVirtualHug = {
                                        AmorHaptics.performHeartbeatPulse(context)
                                        viewModel.sendVirtualHug()
                                    },
                                    onNewSurpriseMessage = { viewModel.pickNewSurpriseMessage() },
                                    varkaLastSwitchMs = varkaLastSwitchMs,
                                    soundMuted = soundMuted,
                                    onSendLetterToChat = { letter ->
                                        viewModel.triggerHearts()
                                        val body = CoupleContentRepository.formatLoveText(letter.text, partnerNick, myName)
                                        viewModel.sendChatMessage(
                                            text = "[CARTA_ROMANTICA]: ${letter.emoji} ${letter.title}\n\n$body",
                                            stickerEmoji = letter.emoji,
                                            msgType = "letter"
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    onSaveLetterToJar = { letter ->
                                        viewModel.triggerHearts()
                                        val body = CoupleContentRepository.formatLoveText(letter.text, partnerNick, myName)
                                        viewModel.saveMemory(
                                            memoryType = "note",
                                            title = letter.title,
                                            body = body,
                                            category = letter.category.title,
                                            emoji = letter.emoji
                                        )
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
                                    onNavigateToDistance = {
                                        soundManager.playTab(NavDestination.DISTANCE.name)
                                        currentTab = NavDestination.DISTANCE
                                    },
                                    onOpenHubTab = { tabIndex ->
                                        soundManager.playTab(NavDestination.OUR_LOVE.name)
                                        hubInitialTab = tabIndex
                                        currentTab = NavDestination.OUR_LOVE
                                    },
                                    sleepLogs = sleepLogs,
                                    upcomingSpecialDates = upcomingSpecialDates,
                                    gentleStreak = gentleStreakSummary,
                                    sharedStreak = sharedStreakSummary,
                                    friendCount = friendConnections.size,
                                    showQuickGuide = hasDismissedHomeGuide == false,
                                    onDismissQuickGuide = {
                                        soundManager.play(AppSoundEffect.TAP)
                                        viewModel.dismissHomeQuickGuide()
                                    },
                                    onSelectQuickMood = { emoji, label ->
                                        viewModel.selectQuickMood(emoji, label)
                                    },
                                    onOpenFriendsSpace = {
                                        soundManager.play(AppSoundEffect.CARD_OPEN)
                                        showFriendsSpace = true
                                    },
                                    onOpenSleepLogger = {
                                        soundManager.play(AppSoundEffect.CARD_OPEN)
                                        showSleepDialog = true
                                    },
                                    autoSleepState = autoSleepState,
                                    onPublishThinkingStatus = { msg, emoji, durationHours ->
                                        viewModel.publishThinkingStatus(msg, emoji, durationHours)
                                    },
                                    onClearThinkingStatus = {
                                        viewModel.clearThinkingStatus()
                                    },
                                    onReactToBlindAnswer = { dKey, qId, qText, emoji, label ->
                                        viewModel.reactToBlindAnswer(dKey, qId, qText, emoji, label)
                                    },
                                    chatMessages = chatMessages,
                                    localWeekly3dScores = localWeekly3dScores,
                                    nightReminderEnabled = nightReminderEnabled,
                                    healthConnectGranted = healthConnectGranted,
                                    snowEnabled = false,
                                    quietModeEnabled = quietModeEnabled,
                                    cachedWeeklyGoalFallback = cachedWeeklyGoal,
                                    onWeeklyGoalComputed = { goal -> viewModel.cacheWeeklyGoalIfHigher(goal) },
                                    onOpenChristmasTree = {
                                        currentTab = NavDestination.HOME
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
                                    onSendVirtualHug = {
                                        AmorHaptics.performHeartbeatPulse(context)
                                        viewModel.sendVirtualHug()
                                    },
                                    onOpenDistanceDateAi = { openCupidoAi(CupidoAiMode.DISTANCE_DATE) },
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
                                    bondMode = bondMode,
                                    isWideLayout = isWideLayout
                                )

                                NavDestination.CHAT -> AmorChatScreen92(
                                    currentUserId = user.uid,
                                    profile = profile,
                                    messages = visibleChatMessages,
                                    partnerStatus = partnerStatus,
                                    selfStatus = selfStatus,
                                    cachedPartnerAvatarBase64 = cachedPartnerAvatarBase64,
                                    cachedPartnerPhotoUrl = cachedPartnerPhotoUrl,
                                    cachedSelfAvatarBase64 = cachedSelfAvatarBase64,
                                    cachedSelfPhotoUrl = cachedSelfPhotoUrl,
                                    chatBackgroundPath = chatBackgroundPath,
                                    chatBackgroundPreset = chatBackgroundPreset,
                                    chatBackgroundAuthorName = chatBackgroundAuthorName,
                                    chatEdits = chatEdits,
                                    memories = memories,
                                    readReceiptsEnabled = readReceiptsEnabled,
                                    pendingMessages = pendingChatMessages,
                                    viewModel = viewModel,
                                    soundEnabled = !soundMuted,
                                    soundVolume = soundVolume,
                                    bondMode = bondMode,
                                    isWideLayout = isWideLayout,
                                    isLandscape = isLandscape,
                                    topInsetPadding = innerPadding.calculateTopPadding(),
                                    bottomInsetPadding = if (showFloatingChatNav) chatNavOverlayHeight else 0.dp,
                                    onPinNoteItWidget = { b64 ->
                                        pinSpecificWidget(AmorWidgetOption.NOTEIT_FRAME, customImageBase64 = b64)
                                    },
                                    onOpenCupidoAi = { openCupidoAi(CupidoAiMode.LOVE_LETTER) },
                                    onOpenLiveTranslate = { showLiveTranslate = true },
                                    onOpenNoteItStudio = { showNoteItDialog = true },
                                    onOpenVideoCall = { showVideoCallDialog = true },
                                    onStartCall = { audioOnly ->
                                        launchCallWithPermissions(if (audioOnly) CallType.VOICE else CallType.VIDEO)
                                    },
                                    easterEggEnabled = easterEggEnabled,
                                    easterEggKeyword = easterEggKeyword
                                )

                                NavDestination.TREE -> {
                                    LaunchedEffect(Unit) {
                                        currentTab = NavDestination.HOME
                                    }
                                }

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
                                    onOpenKaraokeAi = { openCupidoAi(CupidoAiMode.KARAOKE_DUET) },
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
                                    bondMode = bondMode,
                                    currentUserId = user.uid,
                                    partnerUid = partnerStatus?.userId ?: profile?.partnerUid.orEmpty(),
                                    localWeeklyScores = localWeekly3dScores,
                                    onAddWeekly3DPoints = { forMe, delta, currentDisplayed ->
                                        viewModel.recordWeekly3DGameScore(forMe, delta, currentDisplayed)
                                    },
                                    onSaveTurnGame = { gameKey, title, jsonBody, emoji ->
                                        viewModel.saveTurnGameState(gameKey, title, jsonBody, emoji)
                                        recordMatchHistoryIfCompleted(gameKey, jsonBody)
                                    },
                                    blindAnswers = blindAnswers,
                                    chatMessages = chatMessages,
                                    sleepLogs = sleepLogs,
                                    sharedStreakDays = sharedStreakSummary.sharedDaysStreak,
                                    onOpenCapsules = {
                                        soundManager.playTab(NavDestination.OUR_LOVE.name)
                                        hubInitialTab = 7
                                        currentTab = NavDestination.OUR_LOVE
                                    },
                                    onSendAnimalSoundToChat = { sound ->
                                        val encoded = AnimalSoundChatPayload(
                                            soundId = sound.id,
                                            displayName = sound.name,
                                            emoji = sound.emoji
                                        ).encode()
                                        viewModel.sendChatMessage(
                                            text = encoded,
                                            stickerEmoji = sound.emoji,
                                            msgType = "text"
                                        )
                                        currentTab = NavDestination.CHAT
                                    },
                                    isWideLayout = isWideLayout
                                )

                                NavDestination.OUR_LOVE -> OurLoveHubScreen(
                                    currentUserId = user.uid,
                                    profile = profile,
                                    coupleRoom = coupleRoom,
                                    memories = remember(memories, cachedCapsules) {
                                        com.example.amordiario.data.WeeklyRhythmLogic.mergeCapsulesWithCache(
                                            liveMemories = memories,
                                            cachedCapsules = cachedCapsules
                                        )
                                    },
                                    recipes = recipes,
                                    wishlistItems = wishlistItems,
                                    blindAnswers = blindAnswers,
                                    bondMode = bondMode,
                                    initialTab = hubInitialTab,
                                    isWideLayout = isWideLayout,
                                    myAvatarBase64 = selfStatus?.avatarBase64?.takeIf { it.isNotBlank() }
                                        ?: profile?.avatarBase64?.takeIf { it.isNotBlank() }
                                        ?: cachedSelfAvatarBase64?.takeIf { it.isNotBlank() },
                                    myPhotoUrl = selfStatus?.photoUrl?.takeIf { it.isNotBlank() }
                                        ?: profile?.photoUrl?.takeIf { it.isNotBlank() }
                                        ?: cachedSelfPhotoUrl?.takeIf { it.isNotBlank() }
                                        ?: user.photoUrl?.toString()?.takeIf { it.isNotBlank() },
                                    partnerAvatarBase64 = partnerStatus?.avatarBase64?.takeIf { it.isNotBlank() }
                                        ?: cachedPartnerAvatarBase64?.takeIf { it.isNotBlank() },
                                    partnerPhotoUrl = partnerStatus?.photoUrl?.takeIf { it.isNotBlank() }
                                        ?: cachedPartnerPhotoUrl?.takeIf { it.isNotBlank() },
                                    unlinkBusy = unlinkBusy,
                                    onOpenPairing = { showFriendRequests = true },
                                    onUnlinkPartner = { viewModel.unlinkPartner() },
                                    onSendLetterToChat = { letter ->
                                        viewModel.triggerHearts()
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
                                        scope.launch(Dispatchers.IO) {
                                            syncWidgets(imageB64)
                                        }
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
                                    onSavePet91State = { jsonBody ->
                                        viewModel.saveTurnGameState(
                                            com.example.amordiario.data.Pet91Engine.GAME_KEY,
                                            "Estado Mascota 9.1",
                                            jsonBody,
                                            "🐾"
                                        )
                                    },
                                    partnerUid = activePartnerUid,
                                    onSavePetCoopState = { jsonBody ->
                                        viewModel.saveTurnGameState(
                                            com.example.amordiario.data.PetCoopWeeklyEngine.GAME_KEY,
                                            "Reto Semanal Mascota",
                                            jsonBody,
                                            "✨"
                                        )
                                    },
                                    onSendPetReactionToRoom = { emoji, label, message ->
                                        sendInvasion(emoji, label, message, "love_tap")
                                    },
                                    challengeHistory = challengeHistory,
                                    onOpenInvasion = { showSendInvasionDialog = true },
                                    onSaveHomeDate = { recipeTitle, movieTitle, ambience, notes ->
                                        viewModel.saveHomeDate(recipeTitle, movieTitle, ambience, notes)
                                    },
                                    onSaveVoiceWhisper = { title, moodHint, audioB64, durSec ->
                                        AmorHaptics.performWhisperFeedback(context)
                                        viewModel.saveVoiceWhisper(title, moodHint, audioB64, durSec)
                                    },
                                    onSaveSupportCapsule = { title, body, moodHint, unlockAtMillis ->
                                        viewModel.saveSupportCapsule(title, body, moodHint, unlockAtMillis)
                                    },
                                    onOpenSupportCapsule = { memory ->
                                        viewModel.openSupportCapsule(memory)
                                    },
                                    onSealSurpriseEnvelope = { title, body, theme, occasion, hideDateHint ->
                                        viewModel.saveSurpriseEnvelope(title, body, theme, occasion, hideDateHint)
                                    },
                                    onOpenSurpriseEnvelope = { memory ->
                                        viewModel.openSurpriseEnvelope(memory)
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
                                    onUnlockOrSwitchPet = { speciesKey, petName, outfitKey, opId, onDone ->
                                        viewModel.unlockOrSwitchPet(
                                            speciesKey = speciesKey,
                                            petName = petName,
                                            outfitKey = outfitKey,
                                            opId = opId,
                                            onDone = onDone
                                        )
                                    },
                                    sleepLogs = sleepLogs,
                                    hasUnreadNoteOrMessage = hasUnreadPartnerMsg,
                                    partnerMoodEmoji = partnerStatus?.moodEmoji,
                                    onPetGesture = { gesture, line ->
                                        viewModel.interactWithPet(gesture, line)
                                    },
                                    onSaveSleep = { bedMin, wakeMin, note ->
                                        viewModel.saveSleepRecord(bedMin, wakeMin, note)
                                    },
                                    onDeleteSleep = { logId ->
                                        viewModel.deleteSleepRecord(logId)
                                    },
                                    autoSleepState = autoSleepState,
                                    onToggleAutoSleep = { enabled ->
                                        viewModel.setAutoSleepEnabled(enabled)
                                    },
                                    onUpdateSleepWindow = { startMin, endMin ->
                                        viewModel.setAutoSleepWindow(startMin, endMin)
                                    },
                                    healthConnectAvailability = healthConnectAvailability,
                                    healthConnectGranted = healthConnectGranted,
                                    healthConnectSyncing = healthConnectSyncing,
                                    onRefreshHealthConnectStatus = { viewModel.refreshHealthConnectStatus() },
                                    onSyncHealthConnect = { viewModel.syncSleepFromHealthConnect() },
                                    nightReminderEnabled = nightReminderEnabled,
                                    onToggleNightReminder = { enabled ->
                                        viewModel.setNightReminderEnabled(enabled)
                                    }
                                )

                                NavDestination.SETTINGS -> SettingsScreen(
                                    profile = profile,
                                    coupleRoom = coupleRoom,
                                    selfStatus = selfStatus,
                                    cachedSelfAvatarBase64 = cachedSelfAvatarBase64,
                                    cachedSelfPhotoUrl = cachedSelfPhotoUrl,
                                    themePreset = themePreset,
                                    colorAccent = colorAccent,
                                    quietModeEnabled = quietModeEnabled,
                                    fontPreset = fontPreset,
                                    appLanguage = appLanguage,
                                    bondMode = bondMode,
                                    relationshipMode = coupleRoom?.relationshipMode ?: "distance",
                                    soundMuted = soundMuted,
                                    soundVolume = soundVolume,
                                    christmasMusicEnabled = false,
                                    useSystemRingtone = useSystemRingtone,
                                    vibrationEnabled = vibrationEnabled,
                                    notificationSoundsEnabled = notificationSoundsEnabled,
                                    bgAnimationsEnabled = bgAnimationsEnabled,
                                    snowEnabled = false,
                                    seasonalEffectsEnabled = false,
                                    treeTabVisibility = treeTabVisibility,
                                    navCapsuleConfig = navCapsuleConfig,
                                    readReceiptsEnabled = readReceiptsEnabled,
                                    notificationsEnabled = notificationsEnabled,
                                    notifHour = notifHour,
                                    notifMinute = notifMinute,
                                    customRemindersConfig = customRemindersConfig,
                                    specialDateLabel = specialDateLabel,
                                    specialDateMillis = specialDateMillis,
                                    userEmail = user.email,
                                    isWideLayout = isWideLayout,
                                    isAccountLoading = isInitializingAccount,
                                    accountErrorMessage = roomErrorMessage,
                                    onOpenFriendRequests = {
                                        soundManager.play(AppSoundEffect.CARD_OPEN)
                                        showFriendRequests = true
                                    },
                                    onSelectThemePreset = { viewModel.setThemePreset(it) },
                                    isDarkMode = themePreset.isDark,
                                    onToggleDarkMode = { viewModel.setDarkMode(it) },
                                    onSelectColorAccent = { viewModel.setColorAccentPreset(it) },
                                    onToggleQuietMode = { viewModel.setQuietModeEnabled(it) },
                                    onSelectFontPreset = { viewModel.setFontPreset(it) },
                                    onSelectLanguage = onSelectLanguage,
                                    onChangeBondMode = { viewModel.setBondMode(it) },
                                    onChangeRelationshipMode = { viewModel.updateRelationshipMode(it) },
                                    onSavePetSelection = { speciesKey, petName, outfitKey ->
                                        viewModel.unlockOrSwitchPet(
                                            speciesKey = speciesKey,
                                            petName = petName,
                                            outfitKey = outfitKey
                                        )
                                    },
                                    onOpenPetHub = {
                                        soundManager.playTab(NavDestination.OUR_LOVE.name)
                                        hubInitialTab = 1
                                        currentTab = NavDestination.OUR_LOVE
                                    },
                                    onToggleSoundMuted = { viewModel.setSoundMuted(it) },
                                    onChangeSoundVolume = { viewModel.setSoundVolume(it) },
                                    onToggleChristmasMusic = { },
                                    onToggleUseSystemRingtone = { viewModel.setUseSystemRingtone(it) },
                                    onToggleVibrationEnabled = { viewModel.setVibrationEnabled(it) },
                                    onToggleNotificationSounds = { viewModel.setNotificationSoundsEnabled(it) },
                                    onToggleBgAnimations = { viewModel.setBgAnimationsEnabled(it) },
                                    easterEggEnabled = easterEggEnabled,
                                    easterEggKeyword = easterEggKeyword,
                                    onToggleEasterEgg = { viewModel.setEasterEggEnabled(it) },
                                    onSaveEasterEggKeyword = { viewModel.setEasterEggKeyword(it) },
                                    onToggleSnow = { viewModel.setSnowEnabled(it) },
                                    onToggleSeasonalEffects = { viewModel.setSeasonalEffectsEnabled(it) },
                                    onSelectTreeTabVisibility = { viewModel.setTreeTabVisibility(it) },
                                    onUpdateNavCapsuleConfig = { viewModel.setNavCapsuleConfig(it) },
                                    onToggleReadReceipts = { viewModel.setReadReceiptsEnabled(it) },
                                    onUpdateAvatar = { b64, url -> viewModel.updateMyAvatar(b64, url) },
                                    onRetryAccountSetup = {
                                        soundManager.play(AppSoundEffect.TAP)
                                        viewModel.retryAccountAndRoomSetup()
                                    },
                                    usernameAvailability = usernameAvailability,
                                    isSavingUsername = isSavingUsername,
                                    usernameSaveError = usernameSaveError,
                                    onUsernameInputChanged = { viewModel.onUsernameInputChanged(it) },
                                    onSaveNewUsername = { viewModel.saveNewUsername(it) },
                                    onReplayTutorial = {
                                        soundManager.play(AppSoundEffect.CARD_OPEN)
                                        viewModel.openTutorial()
                                    },
                                    onSaveProfile = { myNameP, partnerNameP, nickP, annivP, reunionP ->
                                        viewModel.updateProfile(myNameP, partnerNameP, nickP, annivP, reunionP)
                                    },
                                    onSaveSpecialDate = { label, millis ->
                                        viewModel.saveSpecialDate(label, millis)
                                    },
                                    onSaveNotifications = { enabled, hour, minute ->
                                        viewModel.updateNotificationSettings(enabled, hour, minute)
                                    },
                                    onSendTestNotification = { viewModel.sendTestNotification() },
                                    onSaveCustomReminders = { viewModel.saveCustomRemindersConfig(it) },
                                    onTestDailyReminder = { viewModel.sendTestDailyReminder(it) },
                                    onTestAnniversaryReminder = { viewModel.sendTestAnniversaryReminder(it) },
                                    onUpdateGpsLocation = { lat, lon, city ->
                                        viewModel.updateMyLocation(lat, lon, city)
                                    },
                                    onSyncWearNow = {
                                        soundManager.play(AppSoundEffect.TAP)
                                        scope.launch {
                                            val synced = PhoneWearSyncManager.pushSummaryToWatch(context, buildWearPayload())
                                            if (synced) viewModel.markWatchSynced()
                                            soundManager.play(if (synced) AppSoundEffect.SUCCESS else AppSoundEffect.ALERT)
                                            snackbarHostState.showSnackbar(
                                                context.getString(
                                                    if (synced) R.string.main_wear_synced_ok
                                                    else R.string.main_wear_synced_pending
                                                )
                                            )
                                        }
                                    },
                                    currentUserId = user.uid,
                                    isCoupleLinked = isCoupleLinked,
                                    isPairPending = !isCoupleLinked && (
                                        !profile?.coupleId.isNullOrBlank() ||
                                            !profile?.partnerUid.isNullOrBlank() ||
                                            !profile?.partnerHandle.isNullOrBlank()
                                        ),
                                    partnerDisplayName = profile?.girlfriendName.orEmpty(),
                                    partnerHandle = profile?.partnerHandle.orEmpty(),
                                    unlinkBusy = unlinkBusy,
                                    onUnlinkPartner = { viewModel.unlinkPartner() },
                                    watchPaired = watchPaired,
                                    watchConnectedNodes = watchConnectedNodes,
                                    watchLastSyncMs = watchLastSyncMs,
                                    onUnlinkWatch = { viewModel.unlinkWatchFromPhone() },
                                    onRefreshWatchStatus = { viewModel.refreshWatchConnectionStatus() },
                                    onResetPairing = {
                                        soundManager.play(AppSoundEffect.TAP)
                                        viewModel.resetPairingCompletely {
                                            scope.launch {
                                                signOut(credentialManager = credentialManager, scope = scope)
                                            }
                                        }
                                    },
                                    onSignOut = {
                                        soundManager.play(AppSoundEffect.TAP)
                                        viewModel.prepareSignOut()
                                        scope.launch {
                                            withContext(Dispatchers.IO) {
                                                AmorWidgetProvider.clearSessionData(context)
                                            }
                                            signOut(credentialManager = credentialManager, scope = scope)
                                        }
                                    }
                                )
                            }
                            }
                            }

                            if (!showFriendsSpace && currentTab in setOf(
                                    NavDestination.HOME,
                                    NavDestination.DISTANCE,
                                    NavDestination.OUR_LOVE
                                ) && !callUiState.isActive
                            ) {
                                val isPipBoy = isPipBoyTerminalTheme()
                                val varkaShape = when {
                                    isPipBoy -> RoundedCornerShape(10.dp)
                                    isPokedexTheme -> RoundedCornerShape(14.dp)
                                    else -> RoundedCornerShape(999.dp)
                                }
                                val varkaBg = when {
                                    isGlassTheme -> Color.White.copy(alpha = 0.78f)
                                    isPipBoy -> MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                                    isPokedexTheme -> Color(0xFF131B29).copy(alpha = 0.96f)
                                    else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
                                }
                                val varkaContent = when {
                                    isGlassTheme -> MaterialTheme.colorScheme.onSurface
                                    isPipBoy -> MaterialTheme.colorScheme.primary
                                    isPokedexTheme -> Color(0xFF00E5FF)
                                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                                }
                                Surface(
                                    onClick = { openCupidoAi(CupidoAiMode.SMART_COACH) },
                                    shape = varkaShape,
                                    color = varkaBg,
                                    contentColor = varkaContent,
                                    shadowElevation = if (isGlassTheme) 2.dp else 4.dp,
                                    border = amorCardBorder() ?: BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(
                                            end = 16.dp,
                                            bottom = if (currentTab == NavDestination.OUR_LOVE) 86.dp else 14.dp
                                        )
                                        .let { mod ->
                                            if (isGlassTheme) mod.liquidGlassChrome(varkaShape) else mod
                                        }
                                        .testTag("floating_varka_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = stringResource(R.string.main_varka_fab_desc),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = when {
                                                isPipBoy -> "VARKA_AI"
                                                isPokedexTheme -> "VARKA DEX"
                                                else -> "Varka"
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showFloatingChatNav && !isImeOpen,
                enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 2 },
                exit = fadeOut(tween(120)) + slideOutVertically(tween(160)) { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { sz ->
                        val measuredDp = with(density) { sz.height.toDp() }
                        if (measuredDp > 0.dp && measuredDp != chatNavOverlayHeight) {
                            chatNavOverlayHeight = measuredDp
                        }
                    }
            ) {
                AmorNavCapsule3D(
                    destinations = visibleNavDestinations,
                    currentTab = if (showFriendsSpace) null else currentTab,
                    bondMode = bondMode,
                    isDarkTheme = isDarkTheme,
                    isGlassTheme = isGlassTheme,
                    isPipBoyTheme = isPipBoyTheme,
                    isPokedexTheme = isPokedexTheme,
                    config = navCapsuleConfig,
                    onSelectTab = { dest ->
                        if (showFriendsSpace || currentTab != dest) {
                            soundManager.playTab(dest.name)
                        }
                        showFriendsSpace = false
                        currentTab = dest
                    }
                )
            }

            FloatingHeartsEffect(trigger = heartTrigger)

            val overlayPartnerName = profile?.let { it.girlfriendNickname.ifBlank { it.girlfriendName } }
                ?.takeIf { it.isNotBlank() } ?: stringResource(R.string.common_my_love)
            com.example.amordiario.ui.components.ScreenInvasionOverlay(
                event = activeInvasion,
                partnerName = overlayPartnerName,
                isAppForeground = isAppForeground && cupidoAiMode == null && !showFriendRequests && !showVideoCallDialog,
                onDismiss = {
                    val id = activeInvasion?.eventId ?: return@ScreenInvasionOverlay
                    seenInvasionIds = com.example.amordiario.data.ScreenInvasionEngine.markSeen(context, id)
                    soundManager.play(AppSoundEffect.TAP)
                },
                onReturnInvasion = {
                    val id = activeInvasion?.eventId ?: return@ScreenInvasionOverlay
                    seenInvasionIds = com.example.amordiario.data.ScreenInvasionEngine.markSeen(context, id)
                    sendInvasion("🐙", "¡Te devolví la invasión!", "¡Ahí va de vuelta!", "invasion")
                },
                onSendLoveTap = {
                    val id = activeInvasion?.eventId ?: return@ScreenInvasionOverlay
                    seenInvasionIds = com.example.amordiario.data.ScreenInvasionEngine.markSeen(context, id)
                    viewModel.triggerHearts()
                    sendInvasion("💖", "¡Cariño enviado!", "Te mandó un toque de cariño", "love_tap")
                }
            )
        }
    }

    if (showSendInvasionDialog) {
        val remMs = (com.example.amordiario.data.ScreenInvasionEngine.COOLDOWN_MS - (System.currentTimeMillis() - lastInvasionSentAtMs)).coerceAtLeast(0L)
        val dialogPartnerName = profile?.let { it.girlfriendNickname.ifBlank { it.girlfriendName } }
            ?.takeIf { it.isNotBlank() } ?: stringResource(R.string.common_my_love)
        com.example.amordiario.ui.components.SendInvasionDialog(
            partnerName = dialogPartnerName,
            isLinked = isCoupleLinked,
            cooldownRemainingSec = ((remMs + 999L) / 1000L).toInt(),
            onSend = { sticker, label, reaction ->
                sendInvasion(sticker, label, reaction, "invasion")
            },
            onDismiss = { showSendInvasionDialog = false }
        )
    }

    if (showFriendRequests) {
        FriendRequestDialog(
            myHandle = profile?.effectiveHandleDisplay().orEmpty(),
            memberCount = coupleRoom?.memberUids?.size ?: 1,
            partnerDisplayName = profile?.girlfriendName ?: stringResource(R.string.common_my_love),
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
            onRetryAccountSetup = { viewModel.retryAccountAndRoomSetup() },
            myUid = user.uid,
            myDisplayName = selfStatus?.displayName?.takeIf { it.isNotBlank() }
                ?: profile?.boyfriendName?.takeIf { it.isNotBlank() }
                ?: user.displayName
                ?: "Tú",
            myAvatarBase64 = selfStatus?.avatarBase64?.takeIf { it.isNotBlank() }
                ?: profile?.avatarBase64?.takeIf { it.isNotBlank() }
                ?: cachedSelfAvatarBase64?.takeIf { it.isNotBlank() },
            myPhotoUrl = selfStatus?.photoUrl?.takeIf { it.isNotBlank() }
                ?: profile?.photoUrl?.takeIf { it.isNotBlank() }
                ?: cachedSelfPhotoUrl?.takeIf { it.isNotBlank() }
                ?: user.photoUrl?.toString()?.takeIf { it.isNotBlank() },
            partnerHandle = profile?.partnerHandle.orEmpty(),
            unlinkBusy = unlinkBusy,
            onUnlinkPartner = { viewModel.unlinkPartner() }
        )
    }

    if (showNoteItDialog) {
        val noteItDrawings = remember(memories) {
            memories
                .filter { it.memoryType == "noteit" && !it.imageBase64.isNullOrBlank() }
                .sortedByDescending { it.eventTimestamp ?: it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
                .distinctBy { it.id }
        }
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
                scope.launch(Dispatchers.IO) {
                    syncWidgets(imageB64)
                }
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
        val partnerName = partnerStatus?.displayName?.ifBlank { null }
            ?: activeProf?.girlfriendNickname?.ifBlank { activeProf.girlfriendName }
            ?: stringResource(R.string.main_your_bond)
        VideoCallDialog(
            partnerName = partnerName,
            onStartInAppVideoCall = { launchCallWithPermissions(CallType.VIDEO) },
            onStartInAppVoiceCall = { launchCallWithPermissions(CallType.VOICE) },
            onDismiss = { showVideoCallDialog = false }
        )
    }

    if (showWidgetCenter) {
        val prof = profile
        val myName = prof?.boyfriendName ?: "Tú"
        val partnerName = prof?.girlfriendNickname?.ifBlank { prof.girlfriendName } ?: "Mi Amor"
        val hasCouple = (coupleRoom?.memberUids?.size ?: 0) >= 2 || !prof?.partnerUid.isNullOrBlank()
        val anniversaryMillis = prof?.anniversaryMillis ?: 0L
        val exactDays = if (anniversaryMillis > 0L) {
            com.example.amordiario.data.CalendarDateHelper.daysTogether(anniversaryMillis)
        } else 1L
        val reunionTarget = coupleRoom?.reunionMillis ?: prof?.reunionMillis ?: 0L
        val signedReunion = com.example.amordiario.data.CalendarDateHelper.signedDaysUntilReunion(
            reunionTarget.takeIf { it > 0L }
        )
        val previewData = WidgetPreviewData(
            isLoggedIn = true,
            hasCouple = hasCouple,
            coupleTitle = "$myName & $partnerName",
            exactDays = exactDays,
            sinceText = if (anniversaryMillis > 0L) {
                "Desde ${com.example.amordiario.data.CalendarDateHelper.formatStoredDate(anniversaryMillis, "dd MMM yyyy", java.util.Locale("es", "ES"))}"
            } else {
                if (bondMode.key == "friends") "Nuestra amistad" else "Nuestra historia"
            },
            reunionBadge = when {
                signedReunion == null -> "✈️ —"
                signedReunion < 0L -> "✈️ Pasada"
                signedReunion == 0L -> "💞 ¡Hoy!"
                else -> "✈️ ${signedReunion}d"
            },
            partnerMood = partnerStatus?.let { "${it.moodEmoji} ${it.displayName}: ${it.moodLabel}" }
                ?: "💞 Conectados con amor",
            myInitials = myName.trim().split(" ").filter { it.isNotBlank() }.take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }.ifBlank { "TÚ" },
            partnerInitials = partnerName.trim().split(" ").filter { it.isNotBlank() }.take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }.ifBlank { "❤️" },
            selfAvatarBase64 = selfStatus?.avatarBase64,
            partnerAvatarBase64 = partnerStatus?.avatarBase64,
            themeKey = themePreset.key,
            bondMode = bondMode.key
        )
        WidgetCenterDialog(
            previewData = previewData,
            onPinWidget = { option ->
                pinSpecificWidget(option)
                showWidgetCenter = false
            },
            onDismiss = { showWidgetCenter = false }
        )
    }

    if (callUiState.isActive) {
        InAppCallScreen(
            state = callUiState,
            onAcceptCall = { viewModel.acceptIncomingCall() },
            onDeclineCall = { viewModel.declineIncomingCall() },
            onHangUp = { viewModel.hangUpCall() },
            onStopRingtoneImmediate = { viewModel.stopIncomingRingtoneImmediate() },
            onToggleMute = { viewModel.toggleCallMute() },
            onToggleSpeaker = { viewModel.toggleCallSpeaker() },
            onToggleCamera = { viewModel.toggleCallCamera() },
            onSwitchCamera = { viewModel.switchCallCamera() },
            onAttachLocalRenderer = { viewModel.attachLocalVideoRenderer(it) },
            onDetachLocalRenderer = { viewModel.detachLocalVideoRenderer(it) },
            onAttachRemoteRenderer = { viewModel.attachRemoteVideoRenderer(it) },
            onDetachRemoteRenderer = { viewModel.detachRemoteVideoRenderer(it) }
        )
    }

    if (cupidoAiMode != null) {
        val activeMode = cupidoAiMode ?: CupidoAiMode.LOVE_LETTER
        CupidoAiDialog(
            aiState = aiState,
            initialMode = activeMode,
            bondMode = bondMode,
            onModeSelected = { selectedMode ->
                cupidoAiMode = selectedMode
            },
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
            onDismiss = {
                viewModel.resetCupidoAi()
                cupidoAiMode = null
            },
            onOpenLiveTranslate = { showLiveTranslate = true }
        )
    }

    if (showLiveTranslate) {
        LiveTranslateDialog(
            onSendToChat = { translated ->
                viewModel.sendChatMessage(
                    text = translated,
                    stickerEmoji = "🌐",
                    msgType = "text"
                )
                currentTab = NavDestination.CHAT
            },
            onDismiss = { showLiveTranslate = false }
        )
    }

    if (showSleepDialog) {
        val activeProf = profile
        val myName = activeProf?.boyfriendName ?: stringResource(R.string.common_you)
        val partnerNick = activeProf?.girlfriendNickname
            ?.ifBlank { activeProf.girlfriendName }
            ?: stringResource(R.string.sleep_partner_fallback_couple)
        AlertDialog(
            onDismissRequest = {
                soundManager.play(AppSoundEffect.TAP)
                showSleepDialog = false
            },
            title = { Text(stringResource(R.string.sleep_dialog_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    SleepTrackerPanel(
                        sleepLogs = sleepLogs,
                        currentUserId = user.uid,
                        myName = myName,
                        partnerName = partnerNick,
                        onSaveSleep = { bedMin, wakeMin, note ->
                            viewModel.saveSleepRecord(bedMin, wakeMin, note)
                        },
                        onDeleteSleep = { logId ->
                            viewModel.deleteSleepRecord(logId)
                        },
                        autoSleepState = autoSleepState,
                        onToggleAutoSleep = { enabled ->
                            viewModel.setAutoSleepEnabled(enabled)
                        },
                        onUpdateSleepWindow = { startMin, endMin ->
                            viewModel.setAutoSleepWindow(startMin, endMin)
                        },
                        healthConnectAvailability = healthConnectAvailability,
                        healthConnectGranted = healthConnectGranted,
                        healthConnectSyncing = healthConnectSyncing,
                        onRefreshHealthConnectStatus = { viewModel.refreshHealthConnectStatus() },
                        onSyncHealthConnect = { viewModel.syncSleepFromHealthConnect() },
                        nightReminderEnabled = nightReminderEnabled,
                        onToggleNightReminder = { enabled ->
                            viewModel.setNightReminderEnabled(enabled)
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    soundManager.play(AppSoundEffect.TAP)
                    showSleepDialog = false
                }) {
                    Text(stringResource(R.string.varka_dialog_close))
                }
            }
        )
    }

    if (!callUiState.isActive && (showTutorialModal || (isAccountInitialized && hasSeenTutorial == false))) {
        OnboardingTutorialOverlay(
            onComplete = {
                soundManager.play(AppSoundEffect.SUCCESS)
                viewModel.completeTutorial()
            }
        )
    }
}

private fun checkNetworkOnline(context: android.content.Context): Boolean {
    val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
        ?: return true
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
}


