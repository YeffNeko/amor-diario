package com.example.amordiario.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import com.example.amordiario.data.SleepRecordDoc
import com.example.amordiario.data.SpecialDateItem
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.ui.components.AmorGlassCard
import com.example.amordiario.ui.components.BlindDailyQuestionCard
import com.example.amordiario.ui.components.SleepSummaryBannerCard
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.components.amorControlShape
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.liquidGlassSpecularBorder
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.LocalSoundManager
import com.example.amordiario.util.RealWeatherData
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
    onSendLetterToChat: (LoveMessage) -> Unit,
    onSaveLetterToJar: (LoveMessage) -> Unit,
    onSubmitBlindAnswer: (dayKey: String, questionId: String, questionText: String, answerText: String) -> Unit,
    onShareBlindToChat: (String) -> Unit,
    onNavigateToDistance: () -> Unit,
    onOpenHubTab: (tabIndex: Int) -> Unit,
    sleepLogs: List<SleepRecordDoc> = emptyList(),
    upcomingSpecialDates: List<SpecialDateItem> = emptyList(),
    gentleStreak: GentleStreakSummary? = null,
    friendCount: Int = 0,
    showQuickGuide: Boolean = false,
    onDismissQuickGuide: () -> Unit = {},
    onSelectQuickMood: (emoji: String, label: String) -> Unit = { _, _ -> },
    onOpenFriendsSpace: () -> Unit = {},
    onOpenSleepLogger: () -> Unit = {},
    autoSleepState: com.example.amordiario.data.AutoSleepTrackerState = com.example.amordiario.data.AutoSleepTrackerState(),
    modifier: Modifier = Modifier
) {
    val soundManager = LocalSoundManager.current
    val isFriends = bondMode == BondMode.FRIENDS
    val isPipBoy = themePreset == AmorThemePreset.FALLOUT_VAULT3
    val isGlass = themePreset == AmorThemePreset.LIQUID_GLASS
    val myName = profile?.boyfriendName ?: "Tú"
    val partnerName = profile?.girlfriendNickname?.ifBlank { profile.girlfriendName }
        ?: if (isFriends) "Mejor Amig@" else "Mi Amor"
    val partnerDisplay = profile?.girlfriendName ?: if (isFriends) "Tu Amistad" else "Mi Amor"
    val resolvedHandle = profile?.effectiveHandleDisplay().orEmpty().trim()
    val myHandle = when {
        resolvedHandle.isNotBlank() -> resolvedHandle
        !accountErrorMessage.isNullOrBlank() -> "@Reintentar"
        isAccountLoading -> "@Sincronizando"
        else -> "@SinID"
    }

    val memberCount = coupleRoom?.memberUids?.size ?: 1
    val isNearbyMode = coupleRoom?.relationshipMode == "nearby"

    val daysTogether = remember(profile?.anniversaryMillis) {
        val start = profile?.anniversaryMillis ?: System.currentTimeMillis()
        max(1L, TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - start))
    }
    val daysToReunion = remember(coupleRoom?.reunionMillis, profile?.reunionMillis) {
        val target = coupleRoom?.reunionMillis ?: profile?.reunionMillis ?: System.currentTimeMillis()
        max(0L, TimeUnit.MILLISECONDS.toDays(target - System.currentTimeMillis()))
    }

    val selfStatus = coupleMembers.firstOrNull { it.userId == currentUserId }
    val partnerStatus = coupleMembers.firstOrNull { it.userId != currentUserId }
    var openLetterModal by remember { mutableStateOf(false) }

    val pendingRecipes = remember(recipes) { recipes.count { it.status != "completed" } }
    val pendingWishes = remember(wishlistItems) { wishlistItems.count { it.status != "completed" } }

    val pillShape = if (isPipBoy) RoundedCornerShape(2.dp) else RoundedCornerShape(999.dp)
    val headerPrimaryInk = if (isGlass) Color.White else MaterialTheme.colorScheme.onBackground
    val headerSubInk = when {
        isGlass -> Color(0xFFE0F2FE)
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
                                    text = if (isNearbyMode) "WISHES: $pendingWishes" else "REUNION: ${daysToReunion}D",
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
                                    text = if (isNearbyMode) "🏡 Cercana" else "🌍 A distancia",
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
                                        text = if (memberCount >= 2) "2/2 En línea" else "Sala privada",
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
                                        text = if (isFriends) "Días de amistad" else "Días juntos",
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
                                    label = if (isNearbyMode) "Deseos" else "Para vernos",
                                    value = if (isNearbyMode) "$pendingWishes" else "${daysToReunion} días",
                                    accent = MaterialTheme.colorScheme.secondary
                                )
                                GlassMiniMetricTile(
                                    label = if (isNearbyMode) "Recetas" else "Distancia",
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
                // Base / Pareja & Classic Themes: Clean Editorial Bento Card (no heavy gradient banner)
                AmorGlassCard(
                    shape = amorCardShape(),
                    containerColor = MaterialTheme.colorScheme.surface,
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (memberCount >= 2) Color(0xFF10B981) else MaterialTheme.colorScheme.primary)
                                )
                                Text(
                                    text = if (memberCount >= 2) "2/2 Conectados" else "Sala privada",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Surface(
                                onClick = { onToggleRelationshipMode(if (isNearbyMode) "distance" else "nearby") },
                                shape = pillShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                modifier = Modifier.testTag("home_relationship_mode_chip")
                            ) {
                                Text(
                                    text = if (isNearbyMode) "🏡 Cercana" else "🌍 A distancia",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.1f)) {
                                Text(
                                    text = "$daysTogether",
                                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = AmorDisplayLetterFont),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isFriends) "días de amistad" else "días juntos",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            VerticalDivider(
                                modifier = Modifier
                                    .height(54.dp)
                                    .padding(horizontal = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isNearbyMode) "Deseos" else "Encuentro",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (isNearbyMode) "$pendingWishes" else "${daysToReunion}d",
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmorMetaSnasmFont),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isNearbyMode) "Recetas" else "Distancia",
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

                        Surface(
                            onClick = onNavigateToDistance,
                            shape = amorSubcardShape(),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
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
                    label = if (isPipBoy) "[ ABRAZO ]" else "Abrazo",
                    isGlass = isGlass,
                    isPipBoy = isPipBoy,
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
                    label = if (isPipBoy) "[ LUGARES ]" else "Lugares",
                    isGlass = isGlass,
                    isPipBoy = isPipBoy,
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
                label = if (isPipBoy) "[ NOTEIT ]" else "NoteIt",
                isGlass = isGlass,
                isPipBoy = isPipBoy,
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
                label = if (isPipBoy) "[ LLAMADA ]" else "Llamada",
                isGlass = isGlass,
                isPipBoy = isPipBoy,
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

                    upcomingSpecialDates.take(3).forEach { dateItem ->
                        val countdown = when (dateItem.daysRemaining) {
                            0L -> "¡Hoy!"
                            1L -> "mañana"
                            else -> "en ${dateItem.daysRemaining}d"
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
                            MaterialTheme.colorScheme.surface.copy(alpha = if (isGlass) 0.65f else 0.92f)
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
                            contentDescription = "Espacio Amigos",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column {
                            Text(
                                text = "Espacio Amigos 🤝",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (friendCount > 0) {
                                    "$friendCount amistad(es) · Notas y saludos rápidos"
                                } else {
                                    "Tu rincón aparte para amistades cercanas"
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
                        Text("Abrir")
                    }
                }
            }
        }
    }

    val summaryAndHubCard: @Composable (Modifier) -> Unit = { cardMod ->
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
                            text = if (isPipBoy) "SYSTEM // HUB_ACCESS" else "Tu espacio y accesos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatCompactWeatherLine(myWeather, partnerWeather, myName, partnerName),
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
                            contentDescription = "Actualizar clima",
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
                        title = if (isPipBoy) "PET_UNIT" else "Mascota",
                        subtitle = "${petComputed.species.emoji} ${petComputed.petName} · Nv.${petComputed.level}",
                        onClick = { onOpenHubTab(1) },
                        isGlass = isGlass,
                        isPipBoy = isPipBoy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_open_pet_button")
                    )
                    HomeHubShortcutTile(
                        icon = { Icon(Icons.Default.Mail, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) },
                        title = if (isPipBoy) "DAILY_LOG" else if (isFriends) "Nota del día" else "Carta del día",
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
                        title = if (isPipBoy) "RECIPES" else "Recetas",
                        subtitle = "$pendingRecipes pendientes",
                        onClick = { onOpenHubTab(2) },
                        isGlass = isGlass,
                        isPipBoy = isPipBoy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_open_recipes_button")
                    )
                    HomeHubShortcutTile(
                        icon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.tertiary) },
                        title = if (isPipBoy) "WISH_LIST" else "Deseos",
                        subtitle = "$pendingWishes en lista",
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
                        Text(if (isPipBoy) "AUDIO" else "Susurros", maxLines = 1)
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
                        Text(if (isPipBoy) "WIDGETS" else "Widgets", maxLines = 1)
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
            contentPadding = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Theme-distinct Header Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Brand Logo Emblem
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(if (isPipBoy) RoundedCornerShape(6.dp) else RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        isGlass -> Color.White.copy(alpha = 0.28f)
                                        isPipBoy -> Color(0xFF0A2410)
                                        else -> Color(0xFF141126)
                                    }
                                )
                                .border(
                                    border = when {
                                        isGlass -> BorderStroke(1.2.dp, Color.White.copy(alpha = 0.85f))
                                        isPipBoy -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                        else -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                    },
                                    shape = if (isPipBoy) RoundedCornerShape(6.dp) else RoundedCornerShape(14.dp)
                                )
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_logo),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(if (isPipBoy) RoundedCornerShape(5.dp) else RoundedCornerShape(13.dp))
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isPipBoy) "AMOR DIARIO // HUD" else stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AmorDisplayLetterFont),
                                fontWeight = FontWeight.ExtraBold,
                                color = headerPrimaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isPipBoy) "${myName.uppercase()} <> ${partnerDisplay.uppercase()}" else "$myName & $partnerDisplay",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = headerSubInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    shape = pillShape,
                                    color = when {
                                        isGlass -> Color.White.copy(alpha = 0.24f)
                                        isPipBoy -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.82f)
                                    },
                                    border = when {
                                        isGlass -> BorderStroke(0.9.dp, Color.White.copy(alpha = 0.65f))
                                        isPipBoy -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                                        else -> null
                                    }
                                ) {
                                    Text(
                                        text = if (isPipBoy) bondMode.key.uppercase() else "${bondMode.emoji} ${bondMode.label}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                        fontWeight = FontWeight.Bold,
                                        color = if (isGlass) Color.White else if (isPipBoy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = pillShape,
                            color = when {
                                isGlass -> Color.White.copy(alpha = 0.26f)
                                isPipBoy -> Color(0xFF07160B)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = when {
                                isGlass -> BorderStroke(1.dp, Color.White.copy(alpha = 0.72f))
                                isPipBoy -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                                else -> BorderStroke(0.85.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            }
                        ) {
                            Text(
                                text = myHandle,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                fontWeight = FontWeight.SemiBold,
                                color = if (isGlass) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .widthIn(max = 116.dp)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            onClick = onOpenFriendRequests,
                            shape = if (isPipBoy) RoundedCornerShape(4.dp) else CircleShape,
                            color = when {
                                isGlass -> Color.White.copy(alpha = 0.30f)
                                isPipBoy -> Color(0xFF081B0D)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = when {
                                isGlass -> BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
                                isPipBoy -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                else -> BorderStroke(0.85.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            },
                            modifier = Modifier
                                .size(44.dp)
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
                                        contentDescription = "Solicitudes y vínculo",
                                        tint = if (isGlass) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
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

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenHubTab(1) },
                                    shape = amorControlShape(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("home_quick_guide_pet_button")
                                ) {
                                    Icon(Icons.Default.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.home_quick_guide_pet_btn), maxLines = 1)
                                }
                                Button(
                                    onClick = onDismissQuickGuide,
                                    shape = amorControlShape(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("home_quick_guide_dismiss_button")
                                ) {
                                    Text(stringResource(R.string.home_quick_guide_ok_btn), fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Conditional Connection Banner when unpaired or incoming requests exist
            if (memberCount < 2 || incomingRequests.isNotEmpty()) {
                item {
                    AmorGlassCard(
                        shape = amorCardShape(),
                        containerColor = if (incomingRequests.isNotEmpty()) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!isPipBoy) {
                                    Text(if (incomingRequests.isNotEmpty()) "💌" else bondMode.emoji, fontSize = 24.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (incomingRequests.isNotEmpty()) {
                                            "Tienes ${incomingRequests.size} solicitud(es) de conexión"
                                        } else if (isFriends) {
                                            "Invita a tu amistad a tu sala"
                                        } else {
                                            "Invita a tu pareja a tu sala"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (incomingRequests.isNotEmpty()) {
                                            "De ${incomingRequests.first().fromName} (${incomingRequests.first().fromHandle})"
                                        } else {
                                            "Tu ID: $myHandle · Compártelo para conectar."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Button(
                                onClick = onOpenFriendRequests,
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("home_search_invite_partner_button")
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (incomingRequests.isNotEmpty()) {
                                        "Ver solicitudes"
                                    } else if (isFriends) {
                                        "Conectar amistad"
                                    } else {
                                        "Conectar pareja"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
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
                            quickMoodAndDatesStrip()
                            quickActionRow()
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
                                onSubmitAnswer = onSubmitBlindAnswer,
                                onShareUnlockedToChat = onShareBlindToChat,
                                modifier = Modifier.fillMaxWidth()
                            )
                            wellnessAndFriendsRow()
                            summaryAndHubCard(Modifier.fillMaxWidth())
                        }
                    }
                }
            } else {
                item { heroCard(Modifier.fillMaxWidth()) }
                item { quickMoodAndDatesStrip() }
                item { quickActionRow() }
                item {
                    BlindDailyQuestionCard(
                        currentUserId = currentUserId,
                        myName = myName,
                        partnerName = partnerName,
                        blindAnswers = blindAnswers,
                        onSubmitAnswer = onSubmitBlindAnswer,
                        onShareUnlockedToChat = onShareBlindToChat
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
        val formattedBody = CoupleContentRepository.formatLoveText(featuredMessage.text, partnerName, myName)
        val formattedSign = CoupleContentRepository.formatLoveText(featuredMessage.signOff, partnerName, myName)

        AlertDialog(
            onDismissRequest = {
                soundManager?.play(AppSoundEffect.TAP)
                openLetterModal = false
            },
            shape = amorCardShape(),
            icon = { Text(featuredMessage.emoji, fontSize = 32.sp) },
            title = {
                Text(
                    featuredMessage.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmorDisplayLetterFont),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        formattedBody,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = AmorDisplayLetterFont)
                    )
                    Text(
                        text = formattedSign,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmorMetaSnasmFont),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onSendLetterToChat(featuredMessage)
                            openLetterModal = false
                        },
                        shape = amorControlShape(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                            .testTag("letter_modal_send_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enviar al Chat",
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
                            onClick = onNewSurpriseMessage,
                            shape = amorControlShape(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp)
                                .testTag("letter_modal_another_button")
                        ) {
                            Text("Otra", fontFamily = AmorMetaSnasmFont, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = {
                                onSaveLetterToJar(featuredMessage)
                                openLetterModal = false
                            },
                            shape = amorControlShape(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.25f)
                                .heightIn(min = 42.dp)
                                .testTag("letter_modal_save_jar_button")
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Al Frasco", fontFamily = AmorMetaSnasmFont, maxLines = 1, softWrap = false)
                        }
                        TextButton(
                            onClick = {
                                soundManager?.play(AppSoundEffect.TAP)
                                openLetterModal = false
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .testTag("letter_modal_close_button")
                        ) {
                            Text("Cerrar", fontFamily = AmorMetaSnasmFont, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        )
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
            Text(partnerStatus?.moodEmoji ?: bondMode.emoji, fontSize = 20.sp)
            Column {
                Text(
                    text = partnerStatus?.let { "${it.displayName}: ${it.moodLabel}" }
                        ?: if (isFriends) "Estado de tu amistad" else "Estado de pareja",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = partnerStatus?.cityLabel ?: "Toca para ver mapa y clima",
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
                        contentDescription = "Batería",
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileShape = when {
        isPipBoy -> RoundedCornerShape(4.dp)
        isGlass -> RoundedCornerShape(22.dp)
        else -> RoundedCornerShape(20.dp)
    }
    Surface(
        onClick = onClick,
        shape = tileShape,
        color = when {
            isGlass -> Color.White.copy(alpha = 0.60f)
            isPipBoy -> Color(0xFF06150A)
            else -> MaterialTheme.colorScheme.surface
        },
        border = when {
            isGlass -> liquidGlassSpecularBorder(0.92f)
            isPipBoy -> BorderStroke(1.3.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.85f))
            else -> BorderStroke(0.85.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        },
        modifier = modifier.heightIn(min = 72.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 8.dp),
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
                            if (isGlass) Color.White.copy(alpha = 0.72f)
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        )
                ) {
                    icon()
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isPipBoy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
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
            icon()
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
    partnerName: String
): String {
    val myPart = myWeather?.let { "${it.weatherEmoji} $myName ${it.temperatureC.roundToInt()}°C" }
    val partnerPart = partnerWeather?.let { "${it.weatherEmoji} $partnerName ${it.temperatureC.roundToInt()}°C" }
    return when {
        myPart != null && partnerPart != null -> "$myPart · $partnerPart"
        partnerPart != null -> "$partnerPart (${partnerWeather.cityLabel})"
        myPart != null -> "$myPart (${myWeather.cityLabel})"
        else -> "Clima en vivo y accesos directos a tu sala"
    }
}
