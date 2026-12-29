package com.example.amordiario.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.Language
import com.example.amordiario.R
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.AppFontPreset
import com.example.amordiario.data.AppLanguage
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.ColorAccentPreset
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.data.PetSpecies
import com.example.amordiario.data.ThemeCategory
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.data.UsernameAvailabilityState
import com.example.amordiario.data.UsernameHelper
import com.example.amordiario.ui.components.APP_VERSION_LABEL
import com.example.amordiario.ui.components.ContactSupportCard
import com.example.amordiario.ui.components.CustomPetCanvas
import com.example.amordiario.ui.components.EASTER_EGG_DEFAULT_KEYWORD
import com.example.amordiario.ui.components.EASTER_EGG_SECRET_TAP_COUNT
import com.example.amordiario.ui.components.EASTER_EGG_TAP_RESET_MS
import com.example.amordiario.ui.components.EasterEggSecretDialog
import com.example.amordiario.ui.components.PrivacyAndTermsDialog
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.components.amorControlShape
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.isDarkSurface
import com.example.amordiario.ui.components.isLiquidGlassTheme
import com.example.amordiario.ui.components.isPipBoyTerminalTheme
import com.example.amordiario.ui.components.isUniversalGlassTheme
import com.example.amordiario.ui.components.liquidGlassChrome
import com.example.amordiario.ui.components.liquidGlassSpecularBorder
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.fontFamilyForPreset
import com.example.amordiario.ui.theme.themePreviewSwatchColor
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.DistanceHelper
import com.example.amordiario.util.ImageAndDrawingCodec
import com.example.amordiario.util.LocalSoundManager
import com.example.amordiario.widget.AmorWidgetProvider
import com.example.amordiario.widget.DaysTogetherWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SettingsSection(
    val key: String,
    val label: String,
    val icon: ImageVector
) {
    PROFILE("perfil", "Perfil", Icons.Default.Person),
    APPEARANCE("estilo", "Estilo", Icons.Default.Palette),
    AUDIO_NOTIFS("sonido", "Sonido", Icons.Default.NotificationsActive),
    DEVICES("conexion", "Conexión", Icons.Default.Watch),
    APP("app", "App", Icons.Default.Info)
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun SettingsScreen(
    profile: UserProfileDoc?,
    coupleRoom: CoupleRoomDoc? = null,
    selfStatus: CoupleMemberStatusDoc? = null,
    cachedSelfAvatarBase64: String? = null,
    cachedSelfPhotoUrl: String? = null,
    themePreset: AmorThemePreset,
    colorAccent: ColorAccentPreset = ColorAccentPreset.THEME_DEFAULT,
    quietModeEnabled: Boolean = false,
    fontPreset: AppFontPreset = AppFontPreset.THEME_DEFAULT,
    appLanguage: AppLanguage = AppLanguage.ES,
    bondMode: BondMode = BondMode.COUPLE,
    relationshipMode: String,
    soundMuted: Boolean,
    soundVolume: Float = 0.75f,
    christmasMusicEnabled: Boolean = false,
    useSystemRingtone: Boolean = true,
    vibrationEnabled: Boolean = true,
    notificationSoundsEnabled: Boolean = true,
    bgAnimationsEnabled: Boolean = true,
    snowEnabled: Boolean = true,
    seasonalEffectsEnabled: Boolean = true,
    treeTabVisibility: com.example.amordiario.data.TreeTabVisibility = com.example.amordiario.data.TreeTabVisibility.AUTO_DECEMBER,
    navCapsuleConfig: com.example.amordiario.data.NavCapsuleConfig = com.example.amordiario.data.NavCapsuleConfig(),
    readReceiptsEnabled: Boolean = true,
    notificationsEnabled: Boolean,
    notifHour: Int,
    notifMinute: Int,
    specialDateLabel: String = "Cumpleaños especial",
    specialDateMillis: Long = 0L,
    userEmail: String?,
    isWideLayout: Boolean = false,
    isAccountLoading: Boolean = false,
    accountErrorMessage: String? = null,
    onOpenFriendRequests: () -> Unit,
    onSelectThemePreset: (AmorThemePreset) -> Unit,
    isDarkMode: Boolean = themePreset.isDark,
    onToggleDarkMode: (Boolean) -> Unit = {},
    onSelectColorAccent: (ColorAccentPreset) -> Unit = {},
    onToggleQuietMode: (Boolean) -> Unit = {},
    onSelectFontPreset: (AppFontPreset) -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onChangeBondMode: (BondMode) -> Unit = {},
    onChangeRelationshipMode: (String) -> Unit,
    onSavePetSelection: (speciesKey: String, petName: String, outfitKey: String) -> Unit = { _, _, _ -> },
    onOpenPetHub: () -> Unit = {},
    onToggleSoundMuted: (Boolean) -> Unit,
    onChangeSoundVolume: (Float) -> Unit = {},
    onToggleChristmasMusic: (Boolean) -> Unit = {},
    onToggleUseSystemRingtone: (Boolean) -> Unit = {},
    onToggleVibrationEnabled: (Boolean) -> Unit = {},
    onToggleNotificationSounds: (Boolean) -> Unit = {},
    onToggleBgAnimations: (Boolean) -> Unit = {},
    onToggleSnow: (Boolean) -> Unit = {},
    onToggleSeasonalEffects: (Boolean) -> Unit = {},
    onSelectTreeTabVisibility: (com.example.amordiario.data.TreeTabVisibility) -> Unit = {},
    onUpdateNavCapsuleConfig: (com.example.amordiario.data.NavCapsuleConfig) -> Unit = {},
    onToggleReadReceipts: (Boolean) -> Unit = {},
    onUpdateAvatar: (avatarBase64: String?, photoUrl: String?) -> Unit = { _, _ -> },
    onRetryAccountSetup: () -> Unit = {},
    usernameAvailability: UsernameAvailabilityState = UsernameAvailabilityState.Idle,
    isSavingUsername: Boolean = false,
    usernameSaveError: String? = null,
    onUsernameInputChanged: (String) -> Unit = {},
    onSaveNewUsername: (String) -> Unit = {},
    onReplayTutorial: () -> Unit = {},
    onSaveProfile: (String, String, String, Long, Long) -> Unit,
    onSaveSpecialDate: (label: String, millis: Long) -> Unit = { _, _ -> },
    onSaveNotifications: (Boolean, Int, Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onUpdateGpsLocation: (Double, Double, String) -> Unit,
    onSyncWearNow: () -> Unit,
    activePairCode: com.example.amordiario.data.ActivePairCodeState? = null,
    activePairCodeOwnerUid: String = "",
    pairCodeBusy: Boolean = false,
    pairCodeError: String? = null,
    pairCodeSuccess: String? = null,
    currentUserId: String = "",
    isCoupleLinked: Boolean = false,
    watchPaired: Boolean = false,
    watchConnectedNodes: Int = 0,
    watchLastSyncMs: Long = 0L,
    onGenerateWatchPairCode: () -> Unit = {},
    onRevokeWatchPairCode: () -> Unit = {},
    onUnlinkWatch: () -> Unit = {},
    onRefreshWatchStatus: () -> Unit = {},
    easterEggEnabled: Boolean = false,
    easterEggKeyword: String = EASTER_EGG_DEFAULT_KEYWORD,
    onToggleEasterEgg: (Boolean) -> Unit = {},
    onSaveEasterEggKeyword: (String) -> Unit = {},
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current
    val scope = rememberCoroutineScope()
    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val defaultYouLabel = stringResource(R.string.common_you)
    val defaultPartnerLabel = stringResource(R.string.common_my_love)
    val defaultNicknameLabel = stringResource(R.string.settings_default_nickname)

    var myName by remember(profile?.boyfriendName, defaultYouLabel) { mutableStateOf(profile?.boyfriendName ?: defaultYouLabel) }
    var partnerName by remember(profile?.girlfriendName, defaultPartnerLabel) { mutableStateOf(profile?.girlfriendName ?: defaultPartnerLabel) }
    var partnerNickname by remember(profile?.girlfriendNickname, defaultNicknameLabel) {
        mutableStateOf(profile?.girlfriendNickname ?: defaultNicknameLabel)
    }
    var anniversaryMillis by remember(profile?.anniversaryMillis) {
        mutableLongStateOf(
            com.example.amordiario.data.CalendarDateHelper.normalizeStoredDateToLocalNoon(
                profile?.anniversaryMillis ?: System.currentTimeMillis()
            )
        )
    }
    var reunionMillis by remember(profile?.reunionMillis) {
        mutableLongStateOf(
            com.example.amordiario.data.CalendarDateHelper.normalizeStoredDateToLocalNoon(
                profile?.reunionMillis ?: (System.currentTimeMillis() + 86_400_000L * 14L)
            )
        )
    }

    var selectedThemeCategory by remember { mutableStateOf<ThemeCategory?>(null) }
    var selectedSectionKey by rememberSaveable { mutableStateOf(SettingsSection.PROFILE.key) }
    val selectedSection = SettingsSection.entries.firstOrNull { it.key == selectedSectionKey }
        ?: SettingsSection.PROFILE
    var easterEggTapCount by remember { mutableIntStateOf(0) }
    var easterEggLastTapMs by remember { mutableLongStateOf(0L) }
    var showEasterEggDialog by remember { mutableStateOf(false) }

    val openEasterEggSecret = {
        soundManager?.play(AppSoundEffect.CHIP_SELECT)
        showEasterEggDialog = true
        Toast.makeText(context, "Encontraste un rincón secreto ✨", Toast.LENGTH_SHORT).show()
    }
    val onVersionSecretTap = {
        val now = System.currentTimeMillis()
        easterEggTapCount = if (now - easterEggLastTapMs > EASTER_EGG_TAP_RESET_MS) 1 else easterEggTapCount + 1
        easterEggLastTapMs = now
        if (easterEggTapCount >= EASTER_EGG_SECRET_TAP_COUNT) {
            easterEggTapCount = 0
            openEasterEggSecret()
        }
    }
    var showAnniversaryPicker by remember { mutableStateOf(false) }
    var showReunionPicker by remember { mutableStateOf(false) }
    var showSpecialDateDialog by remember { mutableStateOf(false) }
    var showSpecialDatePicker by remember { mutableStateOf(false) }
    var draftSpecialLabel by remember(specialDateLabel) { mutableStateOf(specialDateLabel) }
    var draftSpecialMillis by remember(specialDateMillis) {
        mutableLongStateOf(
            if (specialDateMillis > 0L) specialDateMillis
            else System.currentTimeMillis() + 86_400_000L * 30L
        )
    }
    var legalDialogMode by remember { mutableStateOf<Boolean?>(null) }
    var gpsLoading by remember { mutableStateOf(false) }
    var gpsStatusNote by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember(activeLocale) { SimpleDateFormat("dd MMM yyyy", activeLocale) }
    val rawHandle = profile?.effectiveHandleDisplay().orEmpty().trim()
    val currentNormalizedUsername = profile?.effectiveNormalizedUsername().orEmpty()
    val resolvedSelfAvatarBase64 = selfStatus?.avatarBase64?.takeIf { it.isNotBlank() }
        ?: cachedSelfAvatarBase64?.takeIf { it.isNotBlank() }
    val resolvedSelfPhotoUrl = selfStatus?.photoUrl?.takeIf { it.isNotBlank() }
        ?: cachedSelfPhotoUrl?.takeIf { it.isNotBlank() }
    val avatarBitmap = remember(resolvedSelfAvatarBase64) {
        ImageAndDrawingCodec.decodeBase64ToBitmap(resolvedSelfAvatarBase64)
    }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    val bmp = ImageAndDrawingCodec.decodeSampledBitmapFromUri(context, uri, maxDim = 256)
                    if (bmp != null) {
                        ImageAndDrawingCodec.encodeBitmapToBase64(
                            bitmap = bmp,
                            maxDim = 256,
                            maxBase64Chars = 110_000
                        )
                    } else null
                }
                if (!encoded.isNullOrBlank()) {
                    onUpdateAvatar(encoded, null)
                } else {
                    Toast.makeText(context, context.getString(R.string.settings_avatar_error), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val filteredThemes = remember(selectedThemeCategory) {
        AmorThemePreset.orderedGallery(selectedThemeCategory)
    }
    val isGlass = isLiquidGlassTheme()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSaveNotifications(true, notifHour, notifMinute)
            onSendTestNotification()
        }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                gpsLoading = true
                val loc = DistanceHelper.fetchCurrentLocation(context)
                if (loc != null) {
                    val city = DistanceHelper.resolveCityName(context, loc.latitude, loc.longitude)
                    onUpdateGpsLocation(loc.latitude, loc.longitude, city)
                    gpsStatusNote = context.getString(R.string.settings_gps_active_fmt, city)
                } else {
                    gpsStatusNote = context.getString(R.string.settings_gps_enable_retry)
                }
                gpsLoading = false
            }
        } else {
            gpsStatusNote = context.getString(R.string.settings_gps_denied)
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideLayout) 1040.dp else 640.dp),
            contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(
                                text = if (isPipBoyTerminalTheme()) "SYS // PREFERENCES" else "AMOR DIARIO · $APP_VERSION_LABEL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AmorMetaSnasmFont,
                                    letterSpacing = 1.4.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = onVersionSecretTap
                                    )
                                    .testTag("settings_version_eyebrow")
                            )
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(14.dp)
                                    .combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {},
                                        onLongClick = openEasterEggSecret
                                    )
                                    .testTag("settings_crystal_icon")
                            )
                        }
                        Text(
                            text = if (isPipBoyTerminalTheme()) "CONFIG // SYSTEM" else stringResource(R.string.settings_header_title),
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AmorDisplayLetterFont),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.settings_header_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Compact status summary strip
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDarkSurface()) 0.56f else 0.72f),
                            border = if (isUniversalGlassTheme()) liquidGlassSpecularBorder(0.75f) else amorCardBorder()
                        ) {
                            Text(
                                text = "${themePreset.emoji} ${themePreset.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDarkSurface()) 0.56f else 0.72f),
                            border = if (isUniversalGlassTheme()) liquidGlassSpecularBorder(0.75f) else amorCardBorder()
                        ) {
                            Text(
                                text = "${appLanguage.flagEmoji} ${appLanguage.badge}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isCoupleLinked) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDarkSurface()) 0.56f else 0.72f)
                            },
                            border = if (isUniversalGlassTheme()) liquidGlassSpecularBorder(0.75f) else amorCardBorder()
                        ) {
                            Text(
                                text = if (isCoupleLinked) "Vínculo conectado" else "Sin vincular",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCoupleLinked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Clean 5-category Cristal Moderno switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsSection.entries.forEach { section ->
                            val selected = selectedSection == section
                            Surface(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                    selectedSectionKey = section.key
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = when {
                                    selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDarkSurface()) 0.85f else 0.92f)
                                    isDarkSurface() -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)
                                    else -> Color.White.copy(alpha = 0.70f)
                                },
                                border = if (selected) {
                                    BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
                                } else if (isUniversalGlassTheme()) {
                                    liquidGlassSpecularBorder(0.78f)
                                } else {
                                    amorCardBorder()
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_section_${section.key}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = section.label,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = section.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Idioma (en categoría App)
            if (selectedSection == SettingsSection.APP) {
                item(key = "settings_app_lang") {
                    SettingsSectionLabel("Idioma y región")
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsLanguageCard(
                        appLanguage = appLanguage,
                        isGlass = isGlass,
                        onSelectLanguage = onSelectLanguage
                    )
                }
            }

            // ID & Relationship Mode (en categoría Perfil)
            if (selectedSection == SettingsSection.PROFILE) {
                item(key = "settings_profile_identity") {
                    SettingsSectionLabel("Identidad y vínculo")
                    Spacer(modifier = Modifier.height(6.dp))
                    if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SettingsIdentityCard(
                            rawHandle = rawHandle,
                            currentNormalizedUsername = currentNormalizedUsername,
                            isAccountLoading = isAccountLoading,
                            accountErrorMessage = accountErrorMessage,
                            usernameAvailability = usernameAvailability,
                            isSavingUsername = isSavingUsername,
                            usernameSaveError = usernameSaveError,
                            context = context,
                            onUsernameInputChanged = onUsernameInputChanged,
                            onSaveNewUsername = onSaveNewUsername,
                            onOpenFriendRequests = onOpenFriendRequests,
                            onRetryAccountSetup = onRetryAccountSetup,
                            modifier = Modifier.weight(1f)
                        )
                        SettingsModeCard(
                            bondMode = bondMode,
                            relationshipMode = relationshipMode,
                            onChangeBondMode = onChangeBondMode,
                            onChangeRelationshipMode = onChangeRelationshipMode,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SettingsModeCard(
                            bondMode = bondMode,
                            relationshipMode = relationshipMode,
                            onChangeBondMode = onChangeBondMode,
                            onChangeRelationshipMode = onChangeRelationshipMode
                        )
                        SettingsIdentityCard(
                            rawHandle = rawHandle,
                            currentNormalizedUsername = currentNormalizedUsername,
                            isAccountLoading = isAccountLoading,
                            accountErrorMessage = accountErrorMessage,
                            usernameAvailability = usernameAvailability,
                            isSavingUsername = isSavingUsername,
                            usernameSaveError = usernameSaveError,
                            context = context,
                            onUsernameInputChanged = onUsernameInputChanged,
                            onSaveNewUsername = onSaveNewUsername,
                            onOpenFriendRequests = onOpenFriendRequests,
                            onRetryAccountSetup = onRetryAccountSetup
                        )
                    }
                }
            }
            }

            // Theme Gallery (en categoría Estilo)
            if (selectedSection == SettingsSection.APPEARANCE) {
                item(key = "settings_style_themes") {
                    SettingsSectionLabel("Temas y apariencia")
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                    shape = amorCardShape(),
                    colors = amorCardColors(MaterialTheme.colorScheme.surface),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, contentDescription = stringResource(R.string.settings_themes_desc), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_themes_title_fmt, AmorThemePreset.entries.size),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.settings_themes_current_fmt, "${themePreset.emoji} ${themePreset.displayName} · ${themePreset.subtitle}"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Dedicated Dark Mode switch (>= 48dp touch target) preserving special themes like Pip-Boy
                        Surface(
                            shape = amorControlShape(),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isDarkMode) "🌙 Modo oscuro activo" else "☀️ Modo claro activo",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (themePreset == AmorThemePreset.FALLOUT_VAULT3) {
                                            "Tema Pip-Boy conserva su estética oscura retro"
                                        } else {
                                            "Sincronizado localmente y sin afectar tus temas especiales"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = isDarkMode || themePreset == AmorThemePreset.FALLOUT_VAULT3,
                                    onCheckedChange = { enabled ->
                                        soundManager?.play(AppSoundEffect.SWITCH_TOGGLE)
                                        onToggleDarkMode(enabled)
                                    },
                                    modifier = Modifier.testTag("settings_dark_mode_switch")
                                )
                            }
                        }

                        // Quick 1-tap toggle across the core Amor Diario visual modes
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                AmorThemePreset.ROSE_CLASSIC to stringResource(R.string.settings_theme_base),
                                AmorThemePreset.LIQUID_GLASS to "💧 Liquid Glass",
                                AmorThemePreset.FALLOUT_VAULT3 to "☢️ Pip-Boy",
                                AmorThemePreset.POKEDEX_TRAINER to "🔴 Pokédex"
                            ).forEach { (preset, shortTitle) ->
                                val active = themePreset == preset
                                FilterChip(
                                    selected = active,
                                    onClick = { onSelectThemePreset(preset) },
                                    shape = amorControlShape(),
                                    label = {
                                        Text(
                                            text = shortTitle,
                                            fontFamily = AmorMetaSnasmFont,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("theme_quick_${preset.key}")
                                )
                            }
                        }

                        // Highlighted "Especiales" section for Spider-Man inspired themes
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_specials_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_specials_count_fmt, AmorThemePreset.specialPresets.size),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AmorThemePreset.specialPresets.forEach { preset ->
                                    val selected = preset == themePreset
                                    val isSpider = preset == AmorThemePreset.SPIDER_VERSE_RED
                                    val cardBg = if (isSpider) Color(0xFF1E131B) else Color(0xFF101016)
                                    val accentBrush = if (isSpider) {
                                        Brush.linearGradient(
                                            listOf(Color(0xFFE62429), Color(0xFF2F6FE4))
                                        )
                                    } else {
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFFE8EDF2).copy(alpha = if (selected) 0.92f else 0.45f),
                                                Color(0xFF8B95A1).copy(alpha = if (selected) 0.65f else 0.25f)
                                            )
                                        )
                                    }
                                    val swatchBrush = if (isSpider) {
                                        Brush.linearGradient(listOf(Color(0xFFE62429), Color(0xFF2F6FE4)))
                                    } else {
                                        Brush.linearGradient(listOf(Color(0xFFE8EDF2), Color(0xFF15151B)))
                                    }
                                    Surface(
                                        onClick = { onSelectThemePreset(preset) },
                                        shape = amorSubcardShape(),
                                        color = cardBg,
                                        border = BorderStroke(if (selected) 2.dp else 1.2.dp, accentBrush),
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .heightIn(min = 64.dp)
                                            .testTag("theme_special_${preset.key}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(swatchBrush)
                                                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                                )
                                                Text(
                                                    text = preset.displayName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isSpider) Color(0xFFF8F4F5) else Color(0xFFF5F7FA),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            Text(
                                                text = if (selected) stringResource(R.string.settings_special_active) else preset.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSpider) Color(0xFFB8A3AA) else Color(0xFF8D96A0),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedThemeCategory == null,
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                    selectedThemeCategory = null
                                },
                                label = { Text(stringResource(R.string.settings_themes_all_fmt, AmorThemePreset.entries.size), fontFamily = AmorMetaSnasmFont) }
                            )
                            ThemeCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = selectedThemeCategory == cat,
                                    onClick = {
                                        soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                        selectedThemeCategory = if (selectedThemeCategory == cat) null else cat
                                    },
                                    label = { Text("${cat.emoji} ${cat.title}", fontFamily = AmorMetaSnasmFont) },
                                    modifier = Modifier.testTag("theme_cat_${cat.name.lowercase()}")
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filteredThemes.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { preset ->
                                        val selected = preset == themePreset
                                        val swatchColor = themePreviewSwatchColor(preset)
                                        val toneTag = when (preset) {
                                            AmorThemePreset.SPIDER_VERSE_RED,
                                            AmorThemePreset.SYMBIOTE_BLACK -> stringResource(R.string.settings_tone_special)
                                            AmorThemePreset.LIQUID_GLASS -> stringResource(R.string.settings_tone_glass)
                                            AmorThemePreset.POKEDEX_TRAINER -> stringResource(R.string.settings_tone_pokedex)
                                            else -> if (preset.isDark) stringResource(R.string.settings_tone_dark) else stringResource(R.string.settings_tone_light)
                                        }
                                        Surface(
                                            onClick = { onSelectThemePreset(preset) },
                                            shape = amorSubcardShape(),
                                            color = when {
                                                selected && isGlass -> Color.White.copy(alpha = 0.80f)
                                                selected -> MaterialTheme.colorScheme.primaryContainer
                                                isGlass -> Color.White.copy(alpha = 0.56f)
                                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                                            },
                                            border = when {
                                                preset == AmorThemePreset.SPIDER_VERSE_RED -> BorderStroke(
                                                    if (selected) 2.dp else 1.2.dp,
                                                    Brush.linearGradient(listOf(Color(0xFFE62429), Color(0xFF2F6FE4)))
                                                )
                                                preset == AmorThemePreset.SYMBIOTE_BLACK -> BorderStroke(
                                                    if (selected) 2.dp else 1.dp,
                                                    Color(0xFFE8EDF2).copy(alpha = if (selected) 0.85f else 0.34f)
                                                )
                                                selected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                                isGlass -> liquidGlassSpecularBorder(0.85f)
                                                else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .testTag("theme_preset_${preset.key}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(swatchColor)
                                                        .border(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                                                            CircleShape
                                                        )
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${preset.emoji} ${preset.displayName}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${preset.category.title} · $toneTag",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.settings_accent_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.settings_accent_active_fmt, "${colorAccent.emoji} ${colorAccent.displayName}"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ColorAccentPreset.entries.forEach { accent ->
                                    val selected = accent == colorAccent
                                    Surface(
                                        onClick = { onSelectColorAccent(accent) },
                                        shape = amorSubcardShape(),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = if (selected) {
                                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                        } else {
                                            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("color_accent_${accent.key}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(accent.swatchArgb))
                                                    .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), CircleShape)
                                            )
                                            Text(
                                                text = "${accent.emoji} ${accent.displayName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = amorSubcardShape(),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            border = amorCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DarkMode,
                                        contentDescription = stringResource(R.string.settings_quiet_mode_desc),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(stringResource(R.string.settings_quiet_mode_title), fontWeight = FontWeight.Bold)
                                        Text(
                                            text = stringResource(if (quietModeEnabled) R.string.settings_quiet_mode_on else R.string.settings_quiet_mode_off),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = quietModeEnabled,
                                    onCheckedChange = onToggleQuietMode,
                                    modifier = Modifier.testTag("settings_quiet_mode_switch")
                                )
                            }
                        }
                    }
                }
                }
            }

            // Font Picker (en categoría Estilo)
            if (selectedSection == SettingsSection.APPEARANCE) {
                item(key = "settings_style_fonts") {
                    SettingsSectionLabel("Tipografía")
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsFontPickerCard(
                        fontPreset = fontPreset,
                        isGlass = isGlass,
                        onSelectFontPreset = onSelectFontPreset
                    )
                }
            }

            // Shared Pet Selector (en categoría Perfil)
            if (selectedSection == SettingsSection.PROFILE) {
                item(key = "settings_profile_pet") {
                    SettingsSectionLabel("Mascota compartida")
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingsPetPickerCard(
                        coupleRoom = coupleRoom,
                        anniversaryMillis = anniversaryMillis,
                        onSavePetSelection = onSavePetSelection,
                        onOpenPetHub = onOpenPetHub
                    )
                }
            }

            // Profile card (en categoría Perfil) + controles agrupados por categoría
            item(key = "settings_section_content_${selectedSection.key}") {
                val profileCard: @Composable (Modifier) -> Unit = { cardMod ->
                    Card(
                        shape = amorCardShape(),
                        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
                        border = amorCardBorder(),
                        modifier = cardMod
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_story_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val profilePhotoUrl = resolvedSelfPhotoUrl
                                var photoLoadFailed by remember(profilePhotoUrl) { mutableStateOf(false) }
                                val avatarInitial = myName.trim().firstOrNull()?.uppercaseChar()?.toString()
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                ) {
                                    when {
                                        avatarBitmap != null -> {
                                            Image(
                                                bitmap = avatarBitmap.asImageBitmap(),
                                                contentDescription = stringResource(R.string.settings_avatar_desc),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        !profilePhotoUrl.isNullOrBlank() && !photoLoadFailed -> {
                                            AsyncImage(
                                                model = profilePhotoUrl,
                                                contentDescription = stringResource(R.string.settings_avatar_desc),
                                                contentScale = ContentScale.Crop,
                                                onError = { photoLoadFailed = true },
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        !avatarInitial.isNullOrBlank() -> {
                                            Text(
                                                text = avatarInitial,
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        else -> {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = stringResource(R.string.settings_avatar_default_desc),
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_photo_title),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                soundManager?.play(AppSoundEffect.TAP)
                                                avatarPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            shape = amorControlShape(),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("settings_pick_avatar_button")
                                        ) {
                                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(stringResource(R.string.settings_photo_change_btn), fontFamily = AmorMetaSnasmFont)
                                        }
                                        if (!selfStatus?.avatarBase64.isNullOrBlank()) {
                                            TextButton(
                                                onClick = {
                                                    soundManager?.play(AppSoundEffect.TAP)
                                                    onUpdateAvatar(null, null)
                                                },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("settings_restore_avatar_button")
                                            ) {
                                                Text(stringResource(R.string.settings_photo_restore_btn), fontFamily = AmorMetaSnasmFont)
                                            }
                                        }
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = myName,
                                onValueChange = { myName = it },
                                label = { Text(stringResource(R.string.settings_my_name_label)) },
                                singleLine = true,
                                shape = amorControlShape(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = partnerName,
                                onValueChange = { partnerName = it },
                                label = {
                                    Text(
                                        stringResource(
                                            if (bondMode == BondMode.FRIENDS) R.string.settings_friend_name_label
                                            else R.string.settings_partner_name_label
                                        )
                                    )
                                },
                                singleLine = true,
                                shape = amorControlShape(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = partnerNickname,
                                onValueChange = { partnerNickname = it },
                                label = {
                                    Text(
                                        stringResource(
                                            if (bondMode == BondMode.FRIENDS) R.string.settings_friend_nick_label
                                            else R.string.settings_partner_nick_label
                                        )
                                    )
                                },
                                singleLine = true,
                                shape = amorControlShape(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        soundManager?.play(AppSoundEffect.CARD_OPEN)
                                        showAnniversaryPicker = true
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = amorControlShape()
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(stringResource(R.string.settings_anniversary_btn), style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont))
                                        Text(
                                            com.example.amordiario.data.CalendarDateHelper.formatStoredDate(anniversaryMillis, "dd MMM yyyy", activeLocale),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        soundManager?.play(AppSoundEffect.CARD_OPEN)
                                        showReunionPicker = true
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = amorControlShape()
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(stringResource(R.string.settings_reunion_btn), style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont))
                                        Text(
                                            com.example.amordiario.data.CalendarDateHelper.formatStoredDate(reunionMillis, "dd MMM yyyy", activeLocale),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CARD_OPEN)
                                    showSpecialDateDialog = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_special_date_button"),
                                shape = amorControlShape()
                            ) {
                                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (specialDateMillis > 0L) {
                                        "🎂 $specialDateLabel (${com.example.amordiario.data.CalendarDateHelper.formatStoredDate(specialDateMillis, "dd MMM yyyy", activeLocale)})"
                                    } else {
                                        stringResource(R.string.settings_special_date_add)
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.TAP)
                                    onSaveProfile(myName, partnerName, partnerNickname, anniversaryMillis, reunionMillis)
                                },
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("save_profile_button")
                            ) {
                                Text(stringResource(R.string.settings_save_profile_btn), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                val controlsColumn: @Composable (Modifier) -> Unit = { colMod ->
                    Column(modifier = colMod, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (selectedSection == SettingsSection.AUDIO_NOTIFS) {
                            SettingsSectionLabel("Audio y música")
                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = if (soundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = stringResource(R.string.settings_sounds_desc),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(stringResource(R.string.settings_sounds_title), fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = stringResource(if (soundMuted) R.string.settings_sounds_muted else R.string.settings_sounds_active),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = !soundMuted,
                                    onCheckedChange = { enabled -> onToggleSoundMuted(!enabled) },
                                    modifier = Modifier.testTag("settings_game_sound_switch")
                                )
                            }
                        }

                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Volumen global",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${(soundVolume * 100f).toInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Slider(
                                    value = soundVolume.coerceIn(0f, 1f),
                                    onValueChange = { next -> onChangeSoundVolume(next.coerceIn(0f, 1f)) },
                                    enabled = !soundMuted,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_sound_volume_slider")
                                )
                            }
                        }

                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = "Música navideña",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Música navideña", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = if (christmasMusicEnabled && !soundMuted) {
                                                "Activa · Melodía suave local en bucle"
                                            } else if (christmasMusicEnabled) {
                                                "En pausa mientras los sonidos estén silenciados"
                                            } else {
                                                "Melodía navideña suave (sin internet)"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = christmasMusicEnabled,
                                    onCheckedChange = onToggleChristmasMusic,
                                    modifier = Modifier.testTag("settings_christmas_music_switch")
                                )
                            }
                        }

                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = stringResource(R.string.settings_read_receipts_desc),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(stringResource(R.string.settings_read_receipts_title), fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = stringResource(if (readReceiptsEnabled) R.string.settings_read_receipts_on else R.string.settings_read_receipts_off),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = readReceiptsEnabled,
                                    onCheckedChange = onToggleReadReceipts,
                                    modifier = Modifier.testTag("settings_read_receipts_switch")
                                )
                            }
                        }
                        }

                        if (selectedSection == SettingsSection.APPEARANCE) {
                            SettingsSectionLabel("Efectos visuales")
                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = stringResource(R.string.settings_bg_anim_desc),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .combinedClickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = {},
                                                onLongClick = openEasterEggSecret
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(stringResource(R.string.settings_bg_anim_title), fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = stringResource(if (bgAnimationsEnabled) R.string.settings_bg_anim_on else R.string.settings_bg_anim_off),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = bgAnimationsEnabled,
                                    onCheckedChange = onToggleBgAnimations,
                                    modifier = Modifier.testTag("settings_bg_animations_switch")
                                )
                            }
                        }

                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.AcUnit,
                                        contentDescription = stringResource(R.string.settings_snow_title),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(stringResource(R.string.settings_snow_title), fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = stringResource(if (snowEnabled) R.string.settings_snow_on else R.string.settings_snow_off),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = snowEnabled,
                                    onCheckedChange = onToggleSnow,
                                    modifier = Modifier.testTag("settings_snow_switch")
                                )
                            }
                        }

                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text("🎆", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(stringResource(R.string.settings_seasonal_title), fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = stringResource(
                                                if (seasonalEffectsEnabled) R.string.settings_seasonal_on
                                                else R.string.settings_seasonal_off
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = seasonalEffectsEnabled,
                                    onCheckedChange = onToggleSeasonalEffects,
                                    modifier = Modifier.testTag("settings_seasonal_switch")
                                )
                            }
                        }

                        SettingsSectionLabel("Barra de navegación")
                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder(),
                            modifier = Modifier.testTag("settings_tree_nav_selector")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Park,
                                        contentDescription = stringResource(R.string.settings_tree_nav_title),
                                        tint = Color(0xFF1F7A5C)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(stringResource(R.string.settings_tree_nav_title), fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = stringResource(R.string.settings_tree_nav_sub),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val options = listOf(
                                        com.example.amordiario.data.TreeTabVisibility.AUTO_DECEMBER to R.string.settings_tree_nav_auto,
                                        com.example.amordiario.data.TreeTabVisibility.ALWAYS_SHOW to R.string.settings_tree_nav_always,
                                        com.example.amordiario.data.TreeTabVisibility.HOME_ONLY to R.string.settings_tree_nav_home
                                    )
                                    options.forEach { (mode, labelRes) ->
                                        val selected = treeTabVisibility == mode
                                        Surface(
                                            onClick = { onSelectTreeTabVisibility(mode) },
                                            shape = amorControlShape(),
                                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("settings_tree_nav_${mode.key}")
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                                Text(
                                                    text = stringResource(labelRes),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        com.example.amordiario.ui.components.NavCapsuleCustomizerCard(
                            config = navCapsuleConfig,
                            showTreeInNav = com.example.amordiario.data.ChristmasLogic.shouldShowTreeInNav(treeTabVisibility),
                            bondMode = bondMode,
                            isDarkTheme = isDarkMode || quietModeEnabled || colorAccent == ColorAccentPreset.NIGHT_TRANQUIL,
                            isGlassTheme = isLiquidGlassTheme() && !(isDarkMode || quietModeEnabled),
                            isPipBoyTheme = themePreset == AmorThemePreset.FALLOUT_VAULT3,
                            isPokedexTheme = themePreset == AmorThemePreset.POKEDEX_TRAINER,
                            onUpdateConfig = onUpdateNavCapsuleConfig
                        )
                        }

                        if (selectedSection == SettingsSection.AUDIO_NOTIFS) {
                            SettingsSectionLabel("Tonos y notificaciones")
                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = Icons.Default.MusicNote,
                                            contentDescription = stringResource(R.string.settings_ringtone_desc),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(stringResource(R.string.settings_ringtone_title), fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = stringResource(if (useSystemRingtone) R.string.settings_ringtone_system else R.string.settings_ringtone_app),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = useSystemRingtone,
                                        onCheckedChange = onToggleUseSystemRingtone,
                                        modifier = Modifier.testTag("settings_system_ringtone_switch")
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = Icons.Default.Vibration,
                                            contentDescription = stringResource(R.string.settings_vibration_desc),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(stringResource(R.string.settings_vibration_title), fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = stringResource(if (vibrationEnabled) R.string.settings_vibration_on else R.string.settings_vibration_off),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = vibrationEnabled,
                                        onCheckedChange = onToggleVibrationEnabled,
                                        modifier = Modifier.testTag("settings_vibration_switch")
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = stringResource(R.string.settings_notif_sounds_desc),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(stringResource(R.string.settings_notif_sounds_title), fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = stringResource(if (notificationSoundsEnabled) R.string.settings_notif_sounds_on else R.string.settings_notif_sounds_off),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = notificationSoundsEnabled,
                                        onCheckedChange = onToggleNotificationSounds,
                                        modifier = Modifier.testTag("settings_notification_sounds_switch")
                                    )
                                }
                            }
                        }

                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                            border = amorCardBorder()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.NotificationsActive, contentDescription = stringResource(R.string.settings_notif_desc), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(stringResource(R.string.settings_notif_realtime_title), fontWeight = FontWeight.SemiBold)
                                            Text(stringResource(R.string.settings_notif_realtime_sub), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                Switch(
                                    checked = notificationsEnabled,
                                    onCheckedChange = { enabled ->
                                        soundManager?.play(AppSoundEffect.SWITCH_TOGGLE)
                                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onSaveNotifications(enabled, notifHour, notifMinute)
                                        }
                                    },
                                    modifier = Modifier.testTag("notifications_switch")
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.TAP)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onSendTestNotification()
                                    }
                                },
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("test_notification_button")
                            ) {
                                Text(stringResource(R.string.settings_test_notif_btn), fontFamily = AmorMetaSnasmFont)
                            }
                        }
                    }
                        }

                    if (selectedSection == SettingsSection.DEVICES) {
                        SettingsSectionLabel("Ubicación y reloj")
                    Card(
                        shape = amorSubcardShape(),
                        colors = amorCardColors(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)),
                        border = amorCardBorder()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = "GPS", tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.settings_gps_wear_title), fontWeight = FontWeight.SemiBold)
                            }
                            if (gpsStatusNote != null) {
                                Text(gpsStatusNote!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            OutlinedButton(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.TAP)
                                    gpsPermissionLauncher.launch(
                                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                    )
                                },
                                enabled = !gpsLoading,
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_gps_button")
                            ) {
                                Text(
                                    stringResource(if (gpsLoading) R.string.settings_gps_loading else R.string.settings_gps_update_btn),
                                    fontFamily = AmorMetaSnasmFont
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.TAP)
                                    onSyncWearNow()
                                    Toast.makeText(context, context.getString(R.string.settings_wear_synced_toast), Toast.LENGTH_SHORT).show()
                                },
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_sync_wear_button")
                            ) {
                                Icon(Icons.Default.Watch, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.settings_wear_sync_btn), fontFamily = AmorMetaSnasmFont)
                            }
                        }
                    }

                    // Watch pairing via 6-digit code (cache-first, UID-bound, 12s aligned timeout)
                    run {
                        var nowTickerMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
                        LaunchedEffect(activePairCode?.code, activePairCode?.expiresAtMillis) {
                            while (
                                activePairCode != null &&
                                com.example.amordiario.data.PairCodeHelper.remainingMillis(activePairCode.expiresAtMillis, nowTickerMs) > 0L
                            ) {
                                kotlinx.coroutines.delay(1000L)
                                nowTickerMs = System.currentTimeMillis()
                            }
                        }
                        val ownerMismatch = activePairCode != null &&
                            activePairCodeOwnerUid.isNotBlank() &&
                            currentUserId.isNotBlank() &&
                            activePairCodeOwnerUid != currentUserId
                        val remainingMs = activePairCode?.let {
                            com.example.amordiario.data.PairCodeHelper.remainingMillis(it.expiresAtMillis, nowTickerMs)
                        } ?: 0L
                        val codeExpired = activePairCode != null && remainingMs <= 0L
                        val syncLabel = remember(watchLastSyncMs, activeLocale) {
                            if (watchLastSyncMs > 0L) {
                                val fmt = SimpleDateFormat("HH:mm", activeLocale)
                                context.getString(R.string.watch_pair_last_sync_fmt, fmt.format(Date(watchLastSyncMs)))
                            } else {
                                context.getString(R.string.watch_pair_never_synced)
                            }
                        }

                        Card(
                            shape = amorSubcardShape(),
                            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = amorCardBorder(),
                            modifier = Modifier.testTag("settings_watch_pairing_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Watch, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.watch_pair_card_title),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.watch_pair_card_sub),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    shape = amorControlShape(),
                                    color = if (watchPaired) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = stringResource(
                                                if (watchPaired) R.string.watch_pair_status_linked
                                                else R.string.watch_pair_status_unlinked
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (watchPaired) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${stringResource(R.string.watch_pair_nodes_connected_fmt, watchConnectedNodes)} · $syncLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (activePairCode != null && !ownerMismatch) {
                                    val spacedCode = activePairCode.code.let {
                                        if (it.length == 6) "${it.substring(0, 3)} ${it.substring(3, 6)}" else it
                                    }
                                    Surface(
                                        shape = amorControlShape(),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = spacedCode,
                                                style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 3.sp),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (codeExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = if (codeExpired) {
                                                    stringResource(R.string.pair_code_expired)
                                                } else {
                                                    stringResource(
                                                        R.string.pair_code_countdown_fmt,
                                                        com.example.amordiario.data.PairCodeHelper.formatCountdown(remainingMs)
                                                    )
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (codeExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = {
                                                        soundManager?.play(AppSoundEffect.COPY_LINK)
                                                        val cb = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                                        cb?.setPrimaryClip(android.content.ClipData.newPlainText("pair_code", activePairCode.code))
                                                        Toast.makeText(
                                                            context,
                                                            context.getString(R.string.pair_code_copied_fmt, activePairCode.code),
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    },
                                                    shape = amorControlShape(),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("settings_copy_watch_code_button")
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(stringResource(R.string.pair_code_btn_copy), fontFamily = AmorMetaSnasmFont)
                                                }
                                                OutlinedButton(
                                                    enabled = !pairCodeBusy,
                                                    onClick = {
                                                        soundManager?.play(AppSoundEffect.TAP)
                                                        onRevokeWatchPairCode()
                                                    },
                                                    shape = amorControlShape(),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("settings_revoke_watch_code_button")
                                                ) {
                                                    Text(stringResource(R.string.watch_pair_btn_revoke), fontFamily = AmorMetaSnasmFont)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (ownerMismatch) {
                                    Text(
                                        text = stringResource(R.string.watch_pair_err_uid_mismatch),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                } else if (!pairCodeError.isNullOrBlank()) {
                                    Text(
                                        text = pairCodeError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                } else if (!pairCodeSuccess.isNullOrBlank()) {
                                    Text(
                                        text = pairCodeSuccess,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else if (!isCoupleLinked || currentUserId.isBlank()) {
                                    Text(
                                        text = stringResource(
                                            if (currentUserId.isBlank()) R.string.watch_pair_err_no_session
                                            else R.string.watch_pair_err_no_link
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        enabled = !pairCodeBusy && currentUserId.isNotBlank() && isCoupleLinked,
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.TAP)
                                            onGenerateWatchPairCode()
                                        },
                                        shape = amorControlShape(),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_generate_watch_code_button")
                                    ) {
                                        Text(
                                            text = stringResource(
                                                when {
                                                    !pairCodeError.isNullOrBlank() -> R.string.watch_pair_btn_retry
                                                    activePairCode == null -> R.string.pair_code_btn_generate
                                                    else -> R.string.pair_code_btn_regenerate
                                                }
                                            ),
                                            fontFamily = AmorMetaSnasmFont
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.TAP)
                                            onRefreshWatchStatus()
                                        },
                                        shape = amorControlShape(),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_refresh_watch_status_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.watch_pair_btn_refresh), modifier = Modifier.size(18.dp))
                                    }
                                }

                                if (watchPaired) {
                                    OutlinedButton(
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.TAP)
                                            onUnlinkWatch()
                                        },
                                        shape = amorControlShape(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_unlink_watch_button")
                                    ) {
                                        Text(stringResource(R.string.watch_pair_btn_unlink), fontFamily = AmorMetaSnasmFont)
                                    }
                                }
                            }
                        }
                    }

                    Card(
                        shape = amorSubcardShape(),
                        colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
                        border = amorCardBorder()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Widgets, contentDescription = stringResource(R.string.settings_widgets_desc), tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.settings_widgets_title), fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CARD_OPEN)
                                    val pinned = AmorWidgetProvider.pinProvider(
                                        context,
                                        DaysTogetherWidgetProvider::class.java
                                    )
                                    Toast.makeText(
                                        context,
                                        context.getString(
                                            if (pinned) R.string.settings_widget_days_pin_ok
                                            else R.string.settings_widget_days_pin_manual
                                        ),
                                        Toast.LENGTH_LONG
                                    ).show()
                                },
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_pin_days_widget_button")
                            ) {
                                Text(stringResource(R.string.settings_widget_pin_days_btn), fontFamily = AmorMetaSnasmFont)
                            }
                            OutlinedButton(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CARD_OPEN)
                                    val pinned = AmorWidgetProvider.pinToHomeScreen(context)
                                    Toast.makeText(
                                        context,
                                        context.getString(
                                            if (pinned) R.string.settings_widget_full_pin_ok
                                            else R.string.settings_widget_full_pin_manual
                                        ),
                                        Toast.LENGTH_LONG
                                    ).show()
                                },
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_pin_widget_button")
                            ) {
                                Text(stringResource(R.string.settings_widget_pin_full_btn), fontFamily = AmorMetaSnasmFont)
                            }
                        }
                    }
                    }
                    }
                }

                when (selectedSection) {
                    SettingsSection.PROFILE -> {
                        SettingsSectionLabel("Tu historia y datos")
                        Spacer(modifier = Modifier.height(6.dp))
                        profileCard(Modifier.fillMaxWidth())
                    }
                    SettingsSection.APPEARANCE,
                    SettingsSection.AUDIO_NOTIFS,
                    SettingsSection.DEVICES -> {
                        controlsColumn(Modifier.fillMaxWidth())
                    }
                    SettingsSection.APP -> Unit
                }
            }

            // Support, Tutorial, Privacy & Sign Out (en categoría App)
            if (selectedSection == SettingsSection.APP) {
            item(key = "settings_app_support") {
                SettingsSectionLabel("Ayuda y cuenta")
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onReplayTutorial,
                        shape = amorControlShape(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_replay_tutorial_button")
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_replay_tutorial), fontWeight = FontWeight.SemiBold)
                    }
                    ContactSupportCard()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                soundManager?.play(AppSoundEffect.CARD_OPEN)
                                legalDialogMode = false
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_privacy_button")
                        ) {
                            Icon(Icons.Default.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.settings_privacy_btn), fontFamily = AmorMetaSnasmFont)
                        }
                        OutlinedButton(
                            onClick = {
                                soundManager?.play(AppSoundEffect.CARD_OPEN)
                                legalDialogMode = true
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_terms_button")
                        ) {
                            Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.settings_terms_btn), fontFamily = AmorMetaSnasmFont)
                        }
                    }
                    if (!userEmail.isNullOrBlank()) {
                        Text(
                            text = stringResource(R.string.settings_google_session_fmt, userEmail),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = APP_VERSION_LABEL,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onVersionSecretTap
                            )
                            .testTag("settings_version_footer")
                    )
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = amorControlShape(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_sign_out_btn), fontWeight = FontWeight.Bold)
                    }
                }
            }
            }
        }
    }

    if (showEasterEggDialog) {
        EasterEggSecretDialog(
            enabled = easterEggEnabled,
            keyword = easterEggKeyword,
            onToggleEnabled = onToggleEasterEgg,
            onSaveKeyword = onSaveEasterEggKeyword,
            onDismiss = { showEasterEggDialog = false }
        )
    }

    if (showAnniversaryPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = com.example.amordiario.data.CalendarDateHelper.storedMillisToUtcPickerMillis(anniversaryMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showAnniversaryPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        anniversaryMillis = com.example.amordiario.data.CalendarDateHelper.utcPickerMillisToLocalNoon(it)
                    }
                    showAnniversaryPicker = false
                }) { Text(stringResource(R.string.common_accept)) }
            },
            dismissButton = {
                TextButton(onClick = { showAnniversaryPicker = false }) { Text(stringResource(R.string.common_cancel)) }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showReunionPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = com.example.amordiario.data.CalendarDateHelper.storedMillisToUtcPickerMillis(reunionMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showReunionPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        reunionMillis = com.example.amordiario.data.CalendarDateHelper.utcPickerMillisToLocalNoon(it)
                    }
                    showReunionPicker = false
                }) { Text(stringResource(R.string.common_accept)) }
            },
            dismissButton = {
                TextButton(onClick = { showReunionPicker = false }) { Text(stringResource(R.string.common_cancel)) }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showSpecialDateDialog) {
        val fallbackSpecialLabel = stringResource(R.string.settings_special_date_fallback)
        AlertDialog(
            onDismissRequest = { showSpecialDateDialog = false },
            title = { Text(stringResource(R.string.settings_special_date_dialog_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftSpecialLabel,
                        onValueChange = { draftSpecialLabel = it },
                        label = { Text(stringResource(R.string.settings_special_date_name_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { showSpecialDatePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            stringResource(
                                R.string.settings_special_date_pick_fmt,
                                com.example.amordiario.data.CalendarDateHelper.formatStoredDate(draftSpecialMillis, "dd MMM yyyy", activeLocale)
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSpecialDate(
                            draftSpecialLabel.trim().ifBlank { fallbackSpecialLabel },
                            com.example.amordiario.data.CalendarDateHelper.normalizeStoredDateToLocalNoon(draftSpecialMillis)
                        )
                        showSpecialDateDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.common_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSpecialDateDialog = false }) { Text(stringResource(R.string.common_cancel)) }
            }
        )
    }

    if (showSpecialDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = com.example.amordiario.data.CalendarDateHelper.storedMillisToUtcPickerMillis(draftSpecialMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showSpecialDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        draftSpecialMillis = com.example.amordiario.data.CalendarDateHelper.utcPickerMillisToLocalNoon(it)
                    }
                    showSpecialDatePicker = false
                }) { Text(stringResource(R.string.common_accept)) }
            },
            dismissButton = {
                TextButton(onClick = { showSpecialDatePicker = false }) { Text(stringResource(R.string.common_cancel)) }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (legalDialogMode != null) {
        PrivacyAndTermsDialog(
            initialTabIsTerms = legalDialogMode == true,
            onDismiss = { legalDialogMode = null }
        )
    }
}

@Composable
private fun SettingsIdentityCard(
    rawHandle: String,
    currentNormalizedUsername: String,
    isAccountLoading: Boolean,
    accountErrorMessage: String?,
    usernameAvailability: UsernameAvailabilityState,
    isSavingUsername: Boolean,
    usernameSaveError: String?,
    context: Context,
    onUsernameInputChanged: (String) -> Unit,
    onSaveNewUsername: (String) -> Unit,
    onOpenFriendRequests: () -> Unit,
    onRetryAccountSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val soundManager = LocalSoundManager.current
    val hasHandle = rawHandle.isNotBlank()
    val isError = !hasHandle && (!accountErrorMessage.isNullOrBlank() || !isAccountLoading)
    val syncingLabel = stringResource(R.string.settings_identity_syncing)
    val unavailableLabel = stringResource(R.string.settings_identity_unavailable)
    val displayHandle = when {
        hasHandle -> rawHandle
        isAccountLoading -> syncingLabel
        else -> unavailableLabel
    }
    var usernameDraft by remember(currentNormalizedUsername) {
        mutableStateOf(currentNormalizedUsername)
    }
    val normalizedPreview = remember(usernameDraft) {
        UsernameHelper.normalize(usernameDraft)
    }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)),
        border = amorCardBorder(),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            stringResource(R.string.settings_identity_title),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont)
                        )
                        Text(
                            text = displayHandle,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorMetaSnasmFont),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        if (isError) {
                            Text(
                                text = accountErrorMessage?.ifBlank { stringResource(R.string.settings_identity_load_error) }
                                    ?: stringResource(R.string.settings_identity_load_error),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                if (isError) {
                    IconButton(
                        onClick = onRetryAccountSetup,
                        modifier = Modifier.testTag("settings_retry_handle_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.settings_identity_retry_desc))
                    }
                } else {
                    IconButton(
                        enabled = hasHandle,
                        onClick = {
                            soundManager?.play(AppSoundEffect.COPY_LINK)
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("AmorHandle", rawHandle))
                            Toast.makeText(context, context.getString(R.string.settings_handle_copied_fmt, rawHandle), Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.settings_identity_copy_desc))
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.settings_username_change_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.settings_username_rules_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = usernameDraft,
                    onValueChange = { incoming ->
                        val cleaned = UsernameHelper.normalize(incoming)
                        usernameDraft = cleaned
                        onUsernameInputChanged(cleaned)
                    },
                    prefix = { Text("@", fontWeight = FontWeight.Bold) },
                    label = { Text(stringResource(R.string.settings_username_input_label)) },
                    placeholder = { Text(stringResource(R.string.settings_username_input_placeholder)) },
                    singleLine = true,
                    enabled = !isSavingUsername,
                    shape = amorControlShape(),
                    supportingText = {
                        Text(
                            text = if (normalizedPreview.isBlank()) {
                                stringResource(R.string.settings_username_preview_empty)
                            } else {
                                stringResource(R.string.settings_username_preview_fmt, normalizedPreview)
                            },
                            fontWeight = FontWeight.Medium
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_username_input")
                )

                when (usernameAvailability) {
                    UsernameAvailabilityState.Idle -> Unit
                    is UsernameAvailabilityState.Checking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                            Text(
                                text = stringResource(R.string.settings_username_checking_fmt, usernameAvailability.normalized),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    is UsernameAvailabilityState.Available -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.settings_username_available_fmt, usernameAvailability.normalized),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    is UsernameAvailabilityState.SameAsCurrent -> {
                        Text(
                            text = stringResource(R.string.settings_username_same_as_current),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is UsernameAvailabilityState.Taken -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.settings_username_taken_fmt, usernameAvailability.normalized),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    is UsernameAvailabilityState.Invalid -> {
                        Text(
                            text = usernameAvailability.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    is UsernameAvailabilityState.Error -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = usernameAvailability.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            TextButton(
                                onClick = { onUsernameInputChanged(usernameDraft) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_retry_username_check_button")
                            ) {
                                Text(stringResource(R.string.settings_username_retry_check))
                            }
                        }
                    }
                }

                val showDistinctSaveError = !usernameSaveError.isNullOrBlank() &&
                    usernameAvailability !is UsernameAvailabilityState.Taken &&
                    usernameAvailability !is UsernameAvailabilityState.Error
                AnimatedVisibility(visible = showDistinctSaveError) {
                    Text(
                        text = usernameSaveError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        soundManager?.play(AppSoundEffect.TAP)
                        onSaveNewUsername(usernameDraft)
                    },
                    enabled = !isSavingUsername &&
                        usernameAvailability is UsernameAvailabilityState.Available,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_save_username_button")
                ) {
                    if (isSavingUsername) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_username_saving))
                    } else {
                        Text(stringResource(R.string.settings_username_save_btn), fontWeight = FontWeight.Bold)
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenFriendRequests,
                shape = amorControlShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_friend_requests_button")
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.settings_manage_bond_btn), fontFamily = AmorMetaSnasmFont)
            }
        }
    }
}

@Composable
private fun SettingsModeCard(
    bondMode: BondMode,
    relationshipMode: String,
    onChangeBondMode: (BondMode) -> Unit,
    onChangeRelationshipMode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
        border = amorCardBorder(),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                stringResource(R.string.settings_bond_mode_title),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorDisplayLetterFont),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.settings_bond_mode_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = bondMode == BondMode.COUPLE,
                    onClick = { onChangeBondMode(BondMode.COUPLE) },
                    label = {
                        Text(
                            stringResource(R.string.settings_mode_couple),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_bond_couple")
                )
                FilterChip(
                    selected = bondMode == BondMode.FRIENDS,
                    onClick = { onChangeBondMode(BondMode.FRIENDS) },
                    label = {
                        Text(
                            stringResource(R.string.settings_mode_friends),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_bond_friends")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = relationshipMode != "nearby",
                    onClick = { onChangeRelationshipMode("distance") },
                    label = {
                        Text(
                            stringResource(R.string.settings_rel_distance),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_mode_distance")
                )
                FilterChip(
                    selected = relationshipMode == "nearby",
                    onClick = { onChangeRelationshipMode("nearby") },
                    label = {
                        Text(
                            stringResource(R.string.settings_rel_nearby),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_mode_nearby")
                )
            }
        }
    }
}

@Composable
private fun SettingsFontPickerCard(
    fontPreset: AppFontPreset,
    isGlass: Boolean,
    onSelectFontPreset: (AppFontPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface),
        border = amorCardBorder(),
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_font_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.TextFields, contentDescription = stringResource(R.string.settings_font_desc), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_font_title_fmt, AppFontPreset.entries.size),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorDisplayLetterFont),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.settings_font_active_fmt, "${fontPreset.emoji} ${fontPreset.displayName}"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppFontPreset.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { preset ->
                            val selected = preset == fontPreset
                            val previewFamily = fontFamilyForPreset(
                                preset,
                                fallback = MaterialTheme.typography.titleSmall.fontFamily ?: FontFamily.SansSerif
                            )
                            Surface(
                                onClick = { onSelectFontPreset(preset) },
                                shape = amorSubcardShape(),
                                color = when {
                                    selected && isGlass -> Color.White.copy(alpha = 0.82f)
                                    selected -> MaterialTheme.colorScheme.primaryContainer
                                    isGlass -> Color.White.copy(alpha = 0.56f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f)
                                },
                                border = when {
                                    selected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                    isGlass -> liquidGlassSpecularBorder(0.85f)
                                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("font_preset_${preset.key}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "${preset.emoji} ${preset.displayName}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = previewFamily),
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Amor Diario · Abc 123",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = previewFamily),
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = preset.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsLanguageCard(
    appLanguage: AppLanguage,
    isGlass: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface),
        border = amorCardBorder(),
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_language_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_language_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorDisplayLetterFont),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.settings_language_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == appLanguage
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLanguage(lang) },
                        label = {
                            Text(
                                text = "${lang.flagEmoji} ${lang.badge} · ${lang.nativeLabel}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("settings_language_${lang.code}")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsPetPickerCard(
    coupleRoom: CoupleRoomDoc?,
    anniversaryMillis: Long,
    onSavePetSelection: (speciesKey: String, petName: String, outfitKey: String) -> Unit,
    onOpenPetHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val soundManager = LocalSoundManager.current
    val daysTogether = remember(anniversaryMillis) {
        com.example.amordiario.data.CalendarDateHelper.daysTogether(anniversaryMillis)
    }
    val computed = remember(coupleRoom, daysTogether) {
        PetLifecycleHelper.compute(coupleRoom, daysTogether)
    }
    var selectedSpecies by remember(computed.species) { mutableStateOf(computed.species) }
    var petNameInput by remember(computed.petName) { mutableStateOf(computed.petName) }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface),
        border = amorCardBorder(),
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_pet_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CustomPetCanvas(
                    species = selectedSpecies,
                    outfit = computed.outfit,
                    stage = computed.stage,
                    status = if (computed.status == "deceased") "active" else computed.status,
                    sizeDp = 64.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Pets, contentDescription = stringResource(R.string.home_shortcut_pet), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = stringResource(R.string.settings_pet_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorDisplayLetterFont),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = stringResource(R.string.settings_pet_current_fmt, "${computed.species.emoji} ${computed.petName}", computed.level),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AmorMetaSnasmFont),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            OutlinedTextField(
                value = petNameInput,
                onValueChange = { petNameInput = it },
                label = { Text(stringResource(R.string.settings_pet_name_label)) },
                singleLine = true,
                shape = amorControlShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_pet_name_input")
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PetSpecies.entries.forEach { sp ->
                    val isSelected = sp == selectedSpecies
                    val isCurrent = sp == computed.species
                    val price = com.example.amordiario.data.PetEconomyHelper.priceOf(sp.key)
                    val badge = when {
                        isCurrent -> " · Activa"
                        price == 0 -> ""
                        else -> " · ${price}🪙"
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            soundManager?.play(AppSoundEffect.CHIP_SELECT)
                            val previousDefault = selectedSpecies.displayName
                            selectedSpecies = sp
                            if (petNameInput.isBlank() || petNameInput.equals(previousDefault, ignoreCase = true)) {
                                petNameInput = sp.displayName
                            }
                        },
                        label = {
                            Text(
                                text = "${sp.emoji} ${sp.displayName}$badge",
                                fontFamily = AmorMetaSnasmFont,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_pet_species_${sp.key}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        soundManager?.play(AppSoundEffect.TAP)
                        val finalName = petNameInput.trim().ifBlank { selectedSpecies.displayName }
                        onSavePetSelection(selectedSpecies.key, finalName, computed.outfit.key)
                    },
                    shape = amorControlShape(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_save_pet_button")
                ) {
                    Text(
                        text = stringResource(R.string.settings_pet_save_fmt, selectedSpecies.emoji),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenPetHub,
                    shape = amorControlShape(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_open_pet_hub_button")
                ) {
                    Text(
                        text = stringResource(R.string.settings_pet_view_btn),
                        fontFamily = AmorMetaSnasmFont,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
