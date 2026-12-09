package com.example.amordiario.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemberStatusDoc
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.RomanticSpotCategory
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.ui.MapsDiscoveryState
import com.example.amordiario.ui.components.CoupleRealWeatherCard
import com.example.amordiario.ui.components.DailyMoodTimelineCard
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.components.amorControlShape
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.currentDaySlotLabel
import com.example.amordiario.ui.components.isLiquidGlassTheme
import com.example.amordiario.ui.components.liquidGlassSpecularBorder
import com.example.amordiario.ui.components.rememberPlaySound
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.DistanceHelper
import com.example.amordiario.util.RealWeatherData
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LongDistanceScreen(
    currentUserId: String,
    profile: UserProfileDoc?,
    coupleRoom: CoupleRoomDoc?,
    coupleMembers: List<CoupleMemberStatusDoc>,
    memories: List<CoupleMemoryDoc>,
    distanceKm: Double?,
    myWeather: RealWeatherData?,
    partnerWeather: RealWeatherData?,
    weatherLoading: Boolean,
    mapsDiscoveryState: MapsDiscoveryState,
    onUpdateGpsLocation: (Double, Double, String) -> Unit,
    onRefreshWeather: () -> Unit,
    onSearchCityWeather: (String) -> Unit,
    onUpdateMyMood: (String, String, String?, String?) -> Unit,
    onSendVirtualHug: () -> Unit,
    onDiscoverPlaces: (RomanticSpotCategory) -> Unit,
    onSavePlanToMemory: (title: String, body: String) -> Unit,
    onSaveSpotAsPlan: (title: String, details: String, category: String, emoji: String) -> Unit,
    onShareSpotToChat: (String) -> Unit,
    onOpenDistanceDateAi: () -> Unit,
    bondMode: BondMode = BondMode.COUPLE,
    isWideLayout: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playSound = rememberPlaySound()
    val scope = rememberCoroutineScope()

    val selfStatus = coupleMembers.firstOrNull { it.userId == currentUserId }
    val partnerStatus = coupleMembers.firstOrNull { it.userId != currentUserId }

    var selectedEmoji by remember(selfStatus?.moodEmoji) {
        mutableStateOf(selfStatus?.moodEmoji ?: "🥰")
    }
    var selectedLabel by remember(selfStatus?.moodLabel) {
        mutableStateOf(selfStatus?.moodLabel ?: "Feliz contigo")
    }
    var moodNote by remember(selfStatus?.moodNote) {
        mutableStateOf(selfStatus?.moodNote.orEmpty())
    }
    var gpsLoading by remember { mutableStateOf(false) }
    var gpsError by remember { mutableStateOf<String?>(null) }

    var simulatedKmSlider by remember { mutableFloatStateOf(450f) }
    var selectedSpotCategory by remember {
        mutableStateOf(CoupleContentRepository.romanticSpotCategories.first())
    }

    val daysToReunion = remember(coupleRoom?.reunionMillis, profile?.reunionMillis) {
        val target = coupleRoom?.reunionMillis ?: profile?.reunionMillis ?: System.currentTimeMillis()
        max(0L, TimeUnit.MILLISECONDS.toDays(target - System.currentTimeMillis()))
    }

    fun triggerGpsRead() {
        scope.launch {
            gpsLoading = true
            gpsError = null
            val location = DistanceHelper.fetchCurrentLocation(context)
            if (location != null) {
                val city = DistanceHelper.resolveCityName(context, location.latitude, location.longitude)
                onUpdateGpsLocation(location.latitude, location.longitude, city)
            } else {
                gpsError = "No pudimos leer tu ubicación. Verifica que el GPS del teléfono esté encendido."
            }
            gpsLoading = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            triggerGpsRead()
        } else {
            gpsError = "Necesitamos permiso de ubicación para calcular los kilómetros y buscar lugares en Google Maps."
        }
    }

    fun openExternalUrl(url: String) {
        try {
            val parsed = Uri.parse(url.trim())
            val scheme = parsed.scheme?.lowercase().orEmpty()
            if (scheme != "https" && scheme != "geo") {
                gpsError = "El enlace externo no tiene un formato seguro compatible."
                return
            }
            val intent = Intent(Intent.ACTION_VIEW, parsed)
            context.startActivity(intent)
        } catch (_: Exception) {
            gpsError = "No encontramos un navegador o app de mapas disponible para abrir este enlace."
        }
    }

    fun openGoogleMapsSearch(query: String) {
        val lat = selfStatus?.latitude
        val lon = selfStatus?.longitude
        val localizedQuery = CoupleContentRepository.buildCoupleMapsQuery(query, selfStatus?.cityLabel)
        val encoded = Uri.encode(localizedQuery)
        val uri = if (lat != null && lon != null) {
            Uri.parse("geo:$lat,$lon?q=${Uri.encode(query)}")
        } else {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
        }
        val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }
        try {
            if (mapIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapIntent)
            } else {
                openExternalUrl("https://www.google.com/maps/search/?api=1&query=$encoded")
            }
        } catch (_: Exception) {
            openExternalUrl("https://www.google.com/maps/search/?api=1&query=$encoded")
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideLayout) 1040.dp else 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                val isGlass = isLiquidGlassTheme()
                Column {
                    Text(
                        text = "Distancia, Viajes y Mapa 🌍",
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isGlass) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (bondMode == BondMode.FRIENDS) {
                            "GPS real, estimación de viaje y lugares geniales para salir con Google Maps"
                        } else {
                            "GPS real, estimación de boletos de avión/bus y lugares románticos con Google Maps"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isGlass) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // GPS Distance Radar Card
            item {
                Card(
                    shape = amorCardShape(),
                    colors = amorCardColors(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Distancia GPS",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )

                        Text(
                            text = when {
                                distanceKm != null -> {
                                    if (distanceKm < 1.0) "¡Están a menos de 1 km! 💖"
                                    else "${String.format(Locale.US, "%.1f", distanceKm)} km de distancia"
                                }
                                selfStatus?.locationShared == true && partnerStatus?.locationShared != true ->
                                    "Esperando que tu pareja active su GPS 📍"
                                else -> "Activen el GPS para medir su distancia"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CityPillCard(
                                title = "Tu ubicación",
                                city = selfStatus?.cityLabel ?: "Sin activar",
                                batteryPercent = selfStatus?.batteryPercent,
                                isCharging = selfStatus?.charging == true,
                                modifier = Modifier.weight(1f)
                            )
                            CityPillCard(
                                title = partnerStatus?.displayName ?: (profile?.girlfriendName ?: "Tu Pareja"),
                                city = partnerStatus?.cityLabel ?: "Sin compartir",
                                batteryPercent = partnerStatus?.batteryPercent,
                                isCharging = partnerStatus?.charging == true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        AnimatedVisibility(visible = gpsError != null) {
                            Text(
                                text = gpsError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }

                        Button(
                            onClick = {
                                playSound(AppSoundEffect.TAP)
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasFine || hasCoarse) {
                                    triggerGpsRead()
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            enabled = !gpsLoading,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("distance_activate_gps_button")
                        ) {
                            if (gpsLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ubicando por GPS...")
                            } else {
                                Icon(Icons.Default.MyLocation, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (selfStatus?.locationShared == true) "Actualizar Mi GPS 📍" else "Activar GPS y Medir Distancia 📍",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Real Weather Card with manual city search
            item {
                CoupleRealWeatherCard(
                    myName = selfStatus?.displayName ?: (profile?.boyfriendName ?: "Tú"),
                    partnerName = partnerStatus?.displayName ?: (profile?.girlfriendNickname?.ifBlank { profile.girlfriendName } ?: "Tu Pareja"),
                    myWeather = myWeather,
                    partnerWeather = partnerWeather,
                    isLoading = weatherLoading,
                    showCitySearch = true,
                    onRefreshWeather = onRefreshWeather,
                    onSearchMyCity = onSearchCityWeather
                )
            }

            // Travel Ticket Estimator (Plane & Bus based on couple cities / GPS distance)
            item {
                val effectiveKm = distanceKm ?: simulatedKmSlider.toDouble()
                val busHours = (effectiveKm / 72.0).coerceAtLeast(0.4)
                val flightHours = (effectiveKm / 780.0 + 1.5)
                val busLowUsd = max(6, (effectiveKm * 0.045).roundToInt())
                val busHighUsd = max(12, (effectiveKm * 0.085).roundToInt())
                val flightLowUsd = max(45, (45 + effectiveKm * 0.095).roundToInt())
                val flightHighUsd = max(90, (95 + effectiveKm * 0.175).roundToInt())

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Estimación de Viaje y Boletos ✈️🚌",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (distanceKm != null) {
                                "Calculado entre ${selfStatus?.cityLabel ?: "tu ciudad"} y ${partnerStatus?.cityLabel ?: "su ciudad"} (${effectiveKm.roundToInt()} km reales por GPS)."
                            } else {
                                "Sin GPS de ambos aún — estimación rápida para ${effectiveKm.roundToInt()} km (mueve el control o activen GPS):"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (distanceKm == null) {
                            Slider(
                                value = simulatedKmSlider,
                                onValueChange = { simulatedKmSlider = it },
                                valueRange = 50f..5000f
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Autobús", fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = if (effectiveKm > 2800.0) {
                                            "Distancia larga (>2,800 km)"
                                        } else {
                                            "~${String.format(Locale.US, "%.1f", busHours)} h viaje"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = AmorMetaSnasmFont
                                    )
                                    Text(
                                        text = "$$busLowUsd – $$busHighUsd USD",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Flight, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Avión", fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = "~${String.format(Locale.US, "%.1f", flightHours)} h con traslado",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = AmorMetaSnasmFont
                                    )
                                    Text(
                                        text = "$$flightLowUsd – $$flightHighUsd USD",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    playSound(AppSoundEffect.OPEN_LINK)
                                    val origin = selfStatus?.cityLabel ?: "my location"
                                    val dest = partnerStatus?.cityLabel ?: "airport"
                                    openExternalUrl(
                                        "https://www.google.com/maps/dir/?api=1&origin=${Uri.encode(origin)}&destination=${Uri.encode(dest)}&travelmode=transit"
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_transit_route_button")
                            ) {
                                Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ruta en Maps", fontFamily = AmorMetaSnasmFont)
                            }
                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.SUCCESS)
                                    val origin = selfStatus?.cityLabel ?: "Tu ciudad"
                                    val dest = partnerStatus?.cityLabel ?: "Ciudad de tu pareja"
                                    onSavePlanToMemory(
                                        "Viaje de Reencuentro ($origin → $dest)",
                                        "Distancia: ${effectiveKm.roundToInt()} km | Bus est.: $$busLowUsd-$$busHighUsd USD | Vuelo est.: $$flightLowUsd-$$flightHighUsd USD"
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_travel_budget_button")
                            ) {
                                Text("Guardar Meta ✈️")
                            }
                        }
                    }
                }
            }

            // Google Maps Romantic Places & Scenic Views Explorer (Local Curated Catalog + Direct Google Maps)
            item {
                val curatedIdeas = remember(selectedSpotCategory.id) {
                    CoupleContentRepository.spotsForCategory(selectedSpotCategory.id)
                }
                val activeLocationLabel = selfStatus?.cityLabel
                    ?.takeIf { it.isNotBlank() && !it.equals("Sin activar", ignoreCase = true) }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = amorCardColors(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, contentDescription = "Google Maps Lugares", tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Google Maps: Lugares y Paisajes 🌄",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = AmorDisplayLetterFont,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (activeLocationLabel != null) {
                                        if (bondMode == BondMode.FRIENDS) "Planes recomendados cerca de $activeLocationLabel" else "Sitios bonitos para pareja cerca de $activeLocationLabel"
                                    } else {
                                        "Miradores, cafés acogedores, paseos y rincones para fotos"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CoupleContentRepository.romanticSpotCategories.forEach { cat ->
                                FilterChip(
                                    selected = selectedSpotCategory == cat,
                                    onClick = {
                                        playSound(AppSoundEffect.CHIP_SELECT)
                                        selectedSpotCategory = cat
                                        onDiscoverPlaces(cat)
                                    },
                                    label = { Text("${cat.emoji} ${cat.title}", fontFamily = AmorMetaSnasmFont) },
                                    modifier = Modifier.testTag("maps_cat_${cat.id}")
                                )
                            }
                        }

                        Text(
                            text = selectedSpotCategory.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.OPEN_LINK)
                                    onDiscoverPlaces(selectedSpotCategory)
                                    openGoogleMapsSearch(selectedSpotCategory.mapsQuery)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("discover_google_maps_button")
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Buscar con Maps")
                            }
                            OutlinedButton(
                                onClick = {
                                    playSound(AppSoundEffect.CARD_OPEN)
                                    onDiscoverPlaces(selectedSpotCategory)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("launch_google_maps_app_button")
                            ) {
                                Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ver Ideas ✨", fontFamily = AmorMetaSnasmFont)
                            }
                        }

                        // Curated Local Couple Spot Cards (always available offline/online without quota limits)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Ideas recomendadas · ${selectedSpotCategory.title}",
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            curatedIdeas.forEach { idea ->
                                val citySuffix = activeLocationLabel?.let { " cerca de $it" }.orEmpty()
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                    tonalElevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${idea.emoji} ${idea.title}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontFamily = AmorDisplayLetterFont,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    text = idea.spotType,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontFamily = AmorMetaSnasmFont,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = idea.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "📷 ${idea.photoTip}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    playSound(AppSoundEffect.OPEN_LINK)
                                                    openGoogleMapsSearch(idea.mapsSearchTerms)
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("spot_open_maps_${idea.id}")
                                            ) {
                                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Maps", style = MaterialTheme.typography.labelMedium, fontFamily = AmorMetaSnasmFont, maxLines = 1)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    playSound(AppSoundEffect.SUCCESS)
                                                    onSaveSpotAsPlan(
                                                        "${idea.emoji} ${idea.title}$citySuffix",
                                                        "${idea.description}\n📷 ${idea.photoTip} (${selectedSpotCategory.title})",
                                                        selectedSpotCategory.title,
                                                        idea.emoji
                                                    )
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1.15f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("spot_save_plan_${idea.id}")
                                            ) {
                                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Guardar plan", style = MaterialTheme.typography.labelMedium, fontFamily = AmorMetaSnasmFont, maxLines = 1)
                                            }
                                            Button(
                                                onClick = {
                                                    playSound(AppSoundEffect.MSG_SENT)
                                                    val query = CoupleContentRepository.buildCoupleMapsQuery(
                                                        idea.mapsSearchTerms,
                                                        activeLocationLabel
                                                    )
                                                    val mapsLink = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}"
                                                    onShareSpotToChat(
                                                        "📍 Propuesta de lugar bonito (${selectedSpotCategory.title}): ${idea.emoji} ${idea.title}$citySuffix\n" +
                                                            "${idea.description}\n🗺️ Abrir en Maps: $mapsLink\n\n¿Elegimos este lugar para nuestra cita? 💕"
                                                    )
                                                },
                                                shape = amorControlShape(),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("spot_share_chat_${idea.id}")
                                            ) {
                                                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Al Chat", style = MaterialTheme.typography.labelMedium, fontFamily = AmorMetaSnasmFont, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (mapsDiscoveryState is MapsDiscoveryState.Success) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "🗺️ Accesos directos a Google Maps (${mapsDiscoveryState.categoryTitle})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = mapsDiscoveryState.result.summaryText,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    mapsDiscoveryState.result.places.forEach { place ->
                                        TextButton(
                                            onClick = {
                                                playSound(AppSoundEffect.OPEN_LINK)
                                                openExternalUrl(place.uri)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "📌 ${place.title}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontFamily = AmorMetaSnasmFont,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                Icons.Default.OpenInNew,
                                                contentDescription = "Abrir en Google Maps",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Virtual Hug + Reunion Countdown
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        shape = amorSubcardShape(),
                        colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                        border = amorCardBorder(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = "$daysToReunion días",
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Para volver a vernos",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Card(
                        shape = amorSubcardShape(),
                        colors = amorCardColors(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)),
                        border = amorCardBorder(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🫂", fontSize = 24.sp)
                            Text(
                                text = "Abrazo Virtual",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.HEARTBEAT)
                                    onSendVirtualHug()
                                },
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("send_virtual_hug_button")
                            ) {
                                Text("Enviar 🫂")
                            }
                        }
                    }
                }
            }

            // Partner live mood reaction card
            item {
                Card(
                    shape = amorCardShape(),
                    colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(partnerStatus?.moodEmoji ?: "💌", fontSize = 42.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Cómo se siente ${partnerStatus?.displayName ?: (profile?.girlfriendName ?: "tu pareja")}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (partnerStatus?.batteryPercent != null) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (partnerStatus.charging == true) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                                                contentDescription = "Batería de pareja",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "${partnerStatus.batteryPercent}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = AmorMetaSnasmFont,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = partnerStatus?.moodLabel ?: "Aún sin conectar o sin actualizar estado",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.Bold
                            )
                            if (!partnerStatus?.moodNote.isNullOrBlank()) {
                                Text(
                                    text = "\"${partnerStatus?.moodNote}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // My Mood & Feelings Reaction Picker
            item {
                Card(
                    shape = amorCardShape(),
                    colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (bondMode == BondMode.FRIENDS) "¿Cómo va tu ánimo hoy? ✨" else "¿Cómo te sientes hoy hacia tu pareja? 💞",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CoupleContentRepository.moodOptions.forEach { option ->
                                FilterChip(
                                    selected = selectedLabel == option.label,
                                    onClick = {
                                        playSound(AppSoundEffect.CHIP_SELECT)
                                        selectedEmoji = option.emoji
                                        selectedLabel = option.label
                                    },
                                    label = { Text("${option.emoji} ${option.label}", fontFamily = AmorMetaSnasmFont) },
                                    modifier = Modifier.testTag("mood_chip_${option.label}")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = moodNote,
                            onValueChange = { moodNote = it },
                            label = { Text("Nota rápida para tu pareja (opcional)") },
                            placeholder = { Text("Ej. Escuchando nuestra canción...") },
                            singleLine = true,
                            shape = amorControlShape(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mood_note_input")
                        )

                        Button(
                            onClick = {
                                playSound(AppSoundEffect.SUCCESS)
                                onUpdateMyMood(selectedEmoji, selectedLabel, moodNote, currentDaySlotLabel())
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("save_my_mood_button")
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Compartir Estado: $selectedEmoji $selectedLabel")
                        }
                    }
                }
            }

            // Full Daily Mood Timeline for Both Partners
            item {
                DailyMoodTimelineCard(
                    currentUserId = currentUserId,
                    myName = selfStatus?.displayName ?: (profile?.boyfriendName ?: "Tú"),
                    partnerName = partnerStatus?.displayName
                        ?: (profile?.girlfriendNickname?.ifBlank { profile.girlfriendName } ?: "Tu Pareja"),
                    memories = memories,
                    compact = false,
                    onLogMood = { emoji, label, note, slot ->
                        onUpdateMyMood(emoji, label, note, slot)
                    }
                )
            }

            // Varka Distance Date Ideas Shortcut
            item {
                OutlinedButton(
                    onClick = {
                        playSound(AppSoundEffect.AI_START)
                        onOpenDistanceDateAi()
                    },
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("distance_ai_date_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (bondMode == BondMode.FRIENDS) {
                            "Pedir a Varka un Plan a Distancia ✨"
                        } else {
                            "Pedir a Varka una Cita a Distancia ✨"
                        },
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CityPillCard(
    title: String,
    city: String,
    batteryPercent: Long? = null,
    isCharging: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = amorSubcardShape(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (batteryPercent != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                            contentDescription = "Batería",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${batteryPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Text(
                text = city,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
        }
    }
}
