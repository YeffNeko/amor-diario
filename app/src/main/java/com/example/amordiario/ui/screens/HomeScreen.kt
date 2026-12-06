package com.example.amordiario.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleRecipeDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.CoupleWishlistItemDoc
import com.example.amordiario.data.FriendshipRequestDoc
import com.example.amordiario.data.LoveMessage
import com.example.amordiario.data.PetOutfit
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.ui.components.BlindDailyQuestionCard
import com.example.amordiario.ui.components.CouplePetCard
import com.example.amordiario.ui.components.CoupleRealWeatherCard
import com.example.amordiario.ui.components.DailyMoodTimelineCard
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.util.ImageAndDrawingCodec
import com.example.amordiario.util.RealWeatherData
import java.util.concurrent.TimeUnit
import kotlin.math.max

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
    weatherLoading: Boolean,
    latestNoteIt: CoupleMemoryDoc?,
    themePreset: AmorThemePreset,
    isWideLayout: Boolean = false,
    isAccountLoading: Boolean = false,
    accountErrorMessage: String? = null,
    onOpenFriendRequests: () -> Unit,
    onToggleRelationshipMode: (String) -> Unit,
    onOpenCupidoAi: () -> Unit,
    onOpenMoviesAi: () -> Unit,
    onOpenSmartAi: () -> Unit,
    onOpenNoteItStudio: () -> Unit,
    onOpenVideoCall: () -> Unit,
    onPinHomeWidget: () -> Unit,
    onRefreshWeather: () -> Unit,
    onSearchCityWeather: (String) -> Unit,
    onLogDailyMood: (emoji: String, label: String, note: String?, timeSlot: String) -> Unit,
    onSendVirtualHug: () -> Unit,
    onNewSurpriseMessage: () -> Unit,
    onSendLetterToChat: (LoveMessage) -> Unit,
    onSaveLetterToJar: (LoveMessage) -> Unit,
    onUpdatePet: (String, String, String, Long, Long, Long, Boolean, Long, String?, Boolean, String?) -> Unit,
    onPurchaseOrEquipOutfit: (PetOutfit) -> Unit,
    onSubmitBlindAnswer: (dayKey: String, questionId: String, questionText: String, answerText: String) -> Unit,
    onShareBlindToChat: (String) -> Unit,
    onNavigateToDistance: () -> Unit,
    onOpenHubTab: (tabIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val myName = profile?.boyfriendName ?: "Tú"
    val partnerName = profile?.girlfriendNickname?.ifBlank { profile.girlfriendName } ?: "Mi Amor"
    val partnerDisplay = profile?.girlfriendName ?: "Mi Amor"
    val myHandle = when {
        !profile?.handle.isNullOrBlank() -> profile!!.handle
        !accountErrorMessage.isNullOrBlank() -> "@Reintentar"
        isAccountLoading -> "@Sincronizando..."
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

    val heroCard: @Composable (Modifier) -> Unit = { cardModifier ->
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = cardModifier
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { onToggleRelationshipMode(if (isNearbyMode) "distance" else "nearby") },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                            modifier = Modifier.testTag("home_relationship_mode_chip")
                        ) {
                            Text(
                                text = if (isNearbyMode) "🏡 Modo: Cercana" else "🌍 Modo: A distancia",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = if (memberCount >= 2) "2/2 Conectados 💞" else "Solo tú · ${themePreset.emoji}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HeroStatItem(value = "$daysTogether", label = "Días Juntos", emoji = "❤️")
                        if (isNearbyMode) {
                            HeroStatItem(value = "$pendingWishes", label = "Deseos", emoji = "🌟")
                            HeroStatItem(value = "$pendingRecipes", label = "Recetas", emoji = "🍳")
                        } else {
                            HeroStatItem(value = "$daysToReunion", label = "Para Vernos", emoji = "✈️")
                            HeroStatItem(
                                value = distanceKm?.let { "${it.toInt()} km" } ?: "GPS",
                                label = "Distancia",
                                emoji = "📍"
                            )
                        }
                    }

                    Surface(
                        onClick = onNavigateToDistance,
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_distance_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(partnerStatus?.moodEmoji ?: "💞", fontSize = 22.sp)
                                Column {
                                    Text(
                                        text = partnerStatus?.let { "${it.displayName}: ${it.moodLabel}" }
                                            ?: "Estado y ánimo de pareja",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = partnerStatus?.cityLabel ?: "Toca para GPS y mapa",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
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
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.24f),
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
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "${targetBattery}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val noteItCard: @Composable (Modifier) -> Unit = { cardMod ->
        val latestBmp = remember(latestNoteIt?.imageBase64) {
            ImageAndDrawingCodec.decodeBase64ToBitmap(latestNoteIt?.imageBase64)
        }
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)),
            border = amorCardBorder(),
            modifier = cardMod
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
                    if (latestBmp != null) {
                        Image(
                            bitmap = latestBmp.asImageBitmap(),
                            contentDescription = latestNoteIt?.title ?: "Último NoteIt",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Text("🎨", fontSize = 26.sp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NoteIt y Widget 📲",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = latestNoteIt?.let { "Último: ${it.title}" }
                                ?: "Dibuja o edita fotos para su pantalla de inicio.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenNoteItStudio,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("home_open_noteit_button")
                    ) {
                        Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Dibujar / Foto")
                    }
                    OutlinedButton(
                        onClick = onPinHomeWidget,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("home_pin_widget_button")
                    ) {
                        Icon(Icons.Default.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Widgets")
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Clean Header Bar (Settings now lives cleanly in Navigation)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Amor Diario 💖",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$myName & $partnerDisplay",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = myHandle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    FilledTonalIconButton(
                        onClick = onOpenFriendRequests,
                        modifier = Modifier.testTag("home_link_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (incomingRequests.isNotEmpty()) {
                                    Badge { Text("${incomingRequests.size}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "Solicitudes y pareja")
                        }
                    }
                }
            }

            if (memberCount < 2 || incomingRequests.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = amorCardColors(
                            if (incomingRequests.isNotEmpty()) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                            }
                        ),
                        border = amorCardBorder(),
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
                                Text(if (incomingRequests.isNotEmpty()) "💌" else "💞", fontSize = 26.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (incomingRequests.isNotEmpty()) {
                                            "¡Tienes ${incomingRequests.size} solicitud(es) de vinculación!"
                                        } else {
                                            "Esperando pareja en tu sala"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (incomingRequests.isNotEmpty()) {
                                            "De ${incomingRequests.first().fromName} (${incomingRequests.first().fromHandle})"
                                        } else {
                                            "Tu ID único: $myHandle · Busca a tu amor o comparte tu enlace."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Button(
                                onClick = onOpenFriendRequests,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("home_search_invite_partner_button")
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (incomingRequests.isNotEmpty()) "Ver Solicitudes Recibidas" else "Buscar o invitar a mi amor",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Adaptive Hero + Pet Row on Wide Screens
            if (isWideLayout) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        heroCard(Modifier.weight(1.05f))
                        CouplePetCard(
                            coupleRoom = coupleRoom,
                            daysTogether = daysTogether,
                            onUpdatePet = onUpdatePet,
                            onPurchaseOrEquipOutfit = onPurchaseOrEquipOutfit,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                item {
                    heroCard(Modifier.fillMaxWidth())
                }
            }

            // Quick Actions Carousel
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isNearbyMode) {
                        FilledTonalButton(
                            onClick = onSendVirtualHug,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_virtual_hug_button")
                        ) {
                            Text("🫂 Abrazo Virtual")
                        }
                    } else {
                        FilledTonalButton(
                            onClick = onNavigateToDistance,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_nearby_places_button")
                        ) {
                            Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lugares Cerca 📍")
                        }
                    }
                    FilledTonalButton(
                        onClick = { onOpenHubTab(4) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_date_night_button")
                    ) {
                        Icon(Icons.Default.Nightlight, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cita en Casa 🕯️")
                    }
                    FilledTonalButton(
                        onClick = { onOpenHubTab(5) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_whispers_button")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Susurros 🎙️")
                    }
                    FilledTonalButton(
                        onClick = { onOpenHubTab(6) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_capsules_button")
                    ) {
                        Text("💊 Cápsulas")
                    }
                    FilledTonalButton(
                        onClick = onOpenVideoCall,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_video_call_button")
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Videollamada 📹")
                    }
                    FilledTonalButton(
                        onClick = onOpenCupidoAi,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_cupido_ai_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Varka")
                    }
                    FilledTonalButton(
                        onClick = onOpenMoviesAi,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_movies_ai_button")
                    ) {
                        Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pelis y Series 🎬")
                    }
                    FilledTonalButton(
                        onClick = onOpenSmartAi,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_smart_ai_button")
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Varka Pro 🧠")
                    }
                }
            }

            if (isWideLayout) {
                // Wide layout 2-column grid for Weather + Blind Question, and Mood + NoteIt/Recipes
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        BlindDailyQuestionCard(
                            currentUserId = currentUserId,
                            myName = myName,
                            partnerName = partnerName,
                            blindAnswers = blindAnswers,
                            onSubmitAnswer = onSubmitBlindAnswer,
                            onShareUnlockedToChat = onShareBlindToChat,
                            modifier = Modifier.weight(1f)
                        )
                        CoupleRealWeatherCard(
                            myName = myName,
                            partnerName = partnerName,
                            myWeather = myWeather,
                            partnerWeather = partnerWeather,
                            isLoading = weatherLoading,
                            showCitySearch = false,
                            onRefreshWeather = onRefreshWeather,
                            onSearchMyCity = onSearchCityWeather,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        DailyMoodTimelineCard(
                            currentUserId = currentUserId,
                            myName = myName,
                            partnerName = partnerName,
                            memories = memories,
                            compact = true,
                            onLogMood = onLogDailyMood,
                            modifier = Modifier.weight(1f)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            SharedRecipesAndWishlistHomeCard(
                                pendingRecipes = pendingRecipes,
                                pendingWishes = pendingWishes,
                                onOpenRecipes = { onOpenHubTab(1) },
                                onOpenWishlist = { onOpenHubTab(2) }
                            )
                            noteItCard(Modifier.fillMaxWidth())
                        }
                    }
                }
            } else {
                // Compact Handheld Layout
                if (!isNearbyMode) {
                    item {
                        CoupleRealWeatherCard(
                            myName = myName,
                            partnerName = partnerName,
                            myWeather = myWeather,
                            partnerWeather = partnerWeather,
                            isLoading = weatherLoading,
                            showCitySearch = false,
                            onRefreshWeather = onRefreshWeather,
                            onSearchMyCity = onSearchCityWeather
                        )
                    }
                    item {
                        SharedRecipesAndWishlistHomeCard(
                            pendingRecipes = pendingRecipes,
                            pendingWishes = pendingWishes,
                            onOpenRecipes = { onOpenHubTab(1) },
                            onOpenWishlist = { onOpenHubTab(2) }
                        )
                    }
                } else {
                    item {
                        SharedRecipesAndWishlistHomeCard(
                            pendingRecipes = pendingRecipes,
                            pendingWishes = pendingWishes,
                            onOpenRecipes = { onOpenHubTab(1) },
                            onOpenWishlist = { onOpenHubTab(2) }
                        )
                    }
                    item {
                        CoupleRealWeatherCard(
                            myName = myName,
                            partnerName = partnerName,
                            myWeather = myWeather,
                            partnerWeather = partnerWeather,
                            isLoading = weatherLoading,
                            showCitySearch = false,
                            onRefreshWeather = onRefreshWeather,
                            onSearchMyCity = onSearchCityWeather
                        )
                    }
                }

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

                item {
                    DailyMoodTimelineCard(
                        currentUserId = currentUserId,
                        myName = myName,
                        partnerName = partnerName,
                        memories = memories,
                        compact = true,
                        onLogMood = onLogDailyMood
                    )
                }

                item {
                    CouplePetCard(
                        coupleRoom = coupleRoom,
                        daysTogether = daysTogether,
                        onUpdatePet = onUpdatePet,
                        onPurchaseOrEquipOutfit = onPurchaseOrEquipOutfit
                    )
                }

                item {
                    noteItCard(Modifier.fillMaxWidth())
                }
            }

            // Daily Love Letter Card
            item {
                AnimatedContent(targetState = featuredMessage, label = "daily_card") { message ->
                    val formattedBody = CoupleContentRepository.formatLoveText(message.text, partnerName, myName)
                    val formattedSign = CoupleContentRepository.formatLoveText(message.signOff, partnerName, myName)

                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = amorCardColors(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)),
                        border = amorCardBorder(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(message.emoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Carta del Día",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = message.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                FilledTonalIconButton(
                                    onClick = onNewSurpriseMessage,
                                    modifier = Modifier.testTag("home_refresh_letter_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Otra carta")
                                }
                            }

                            Text(
                                text = formattedBody,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formattedSign,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { openLetterModal = true },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("home_read_letter_button")
                                ) {
                                    Text("Abrir")
                                }
                                Button(
                                    onClick = { onSendLetterToChat(message) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("home_send_letter_chat_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Al Chat")
                                }
                            }
                        }
                    }
                }
            }

            // Reunion Countdown Footer
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = amorCardColors(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f)),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f))
                        ) {
                            Icon(
                                Icons.Default.FlightTakeoff,
                                contentDescription = "Reencuentro",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (daysToReunion == 0L) "¡Hoy es el día del abrazo! 🫂" else "Faltan $daysToReunion días para vernos",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Toca la pestaña Logros 🏆 para ver sus hitos juntos",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (openLetterModal) {
        val formattedBody = CoupleContentRepository.formatLoveText(featuredMessage.text, partnerName, myName)
        val formattedSign = CoupleContentRepository.formatLoveText(featuredMessage.signOff, partnerName, myName)

        AlertDialog(
            onDismissRequest = { openLetterModal = false },
            icon = { Text(featuredMessage.emoji, fontSize = 32.sp) },
            title = { Text(featuredMessage.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(formattedBody, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = formattedSign,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSendLetterToChat(featuredMessage)
                    openLetterModal = false
                }) {
                    Text("Enviar al Chat 💌")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onSaveLetterToJar(featuredMessage)
                        openLetterModal = false
                    }) {
                        Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Al Frasco")
                    }
                    TextButton(onClick = { openLetterModal = false }) {
                        Text("Cerrar")
                    }
                }
            }
        )
    }
}

@Composable
private fun SharedRecipesAndWishlistHomeCard(
    pendingRecipes: Int,
    pendingWishes: Int,
    onOpenRecipes: () -> Unit,
    onOpenWishlist: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recetas y Lista de Deseos 🍳🌟",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenRecipes,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_open_recipes_button")
                ) {
                    Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Recetas ($pendingRecipes)")
                }
                Button(
                    onClick = onOpenWishlist,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("home_open_wishlist_button")
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Deseos ($pendingWishes)")
                }
            }
        }
    }
}

@Composable
private fun HeroStatItem(value: String, label: String, emoji: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 20.sp)
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        )
    }
}
