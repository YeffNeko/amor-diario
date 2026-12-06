package com.example.amordiario.ui.components

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.util.DistanceHelper
import com.example.amordiario.widget.AmorWidgetProvider
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    profile: UserProfileDoc?,
    themePreset: AmorThemePreset,
    relationshipMode: String,
    soundMuted: Boolean,
    notificationsEnabled: Boolean,
    notifHour: Int,
    notifMinute: Int,
    userEmail: String?,
    onSelectThemePreset: (AmorThemePreset) -> Unit,
    onChangeRelationshipMode: (String) -> Unit,
    onToggleSoundMuted: (Boolean) -> Unit,
    onSaveProfile: (String, String, String, Long, Long) -> Unit,
    onSaveNotifications: (Boolean, Int, Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onUpdateGpsLocation: (Double, Double, String) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var myName by remember(profile?.boyfriendName) { mutableStateOf(profile?.boyfriendName ?: "Tú") }
    var partnerName by remember(profile?.girlfriendName) { mutableStateOf(profile?.girlfriendName ?: "Mi Amor") }
    var partnerNickname by remember(profile?.girlfriendNickname) {
        mutableStateOf(profile?.girlfriendNickname ?: "Mi Vida")
    }
    var anniversaryMillis by remember(profile?.anniversaryMillis) {
        mutableLongStateOf(profile?.anniversaryMillis ?: System.currentTimeMillis())
    }
    var reunionMillis by remember(profile?.reunionMillis) {
        mutableLongStateOf(profile?.reunionMillis ?: (System.currentTimeMillis() + 86_400_000L * 14L))
    }

    var showAnniversaryPicker by remember { mutableStateOf(false) }
    var showReunionPicker by remember { mutableStateOf(false) }
    var legalDialogMode by remember { mutableStateOf<Boolean?>(null) }
    var gpsLoading by remember { mutableStateOf(false) }
    var gpsStatusNote by remember { mutableStateOf<String?>(null) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale("es", "ES")) }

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
                    gpsStatusNote = "GPS activo en $city"
                } else {
                    gpsStatusNote = "Activa la ubicación del dispositivo e intenta otra vez."
                }
                gpsLoading = false
            }
        } else {
            gpsStatusNote = "Permiso de ubicación denegado."
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Configuración y Pareja ⚙️",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar ajustes")
                    }
                }

                // Unique @Handle Badge
                val myHandle = profile?.handle?.ifBlank { "@Generando..." } ?: "@Generando..."
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
                    )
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
                            Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Tu ID de Usuario Único", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = myHandle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("AmorHandle", myHandle))
                            Toast.makeText(context, "ID copiado: $myHandle", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copiar ID")
                        }
                    }
                }

                // 5-Theme Selector
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, contentDescription = "Temas", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Tema de Amor Diario", fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${themePreset.emoji} ${themePreset.displayName} · ${themePreset.subtitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AmorThemePreset.entries.forEach { preset ->
                                val selected = preset == themePreset
                                val swatchColor = when (preset) {
                                    AmorThemePreset.ROSE_CLASSIC -> Color(0xFFD81B60)
                                    AmorThemePreset.STARRY_NIGHT -> Color(0xFF1F0C36)
                                    AmorThemePreset.LAVENDER -> Color(0xFF7B43B8)
                                    AmorThemePreset.SUNSET -> Color(0xFFC84B31)
                                    AmorThemePreset.MINT -> Color(0xFF007B66)
                                }
                                Surface(
                                    onClick = { onSelectThemePreset(preset) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = if (selected) {
                                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                    } else {
                                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                    },
                                    modifier = Modifier.testTag("theme_preset_${preset.key}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                        )
                                        Text(
                                            text = "${preset.emoji} ${preset.displayName}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Couple Relationship Mode (Virtual / Long Distance vs Nearby)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Modalidad de Pareja 💞", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Adapta la pantalla de Inicio según si están a distancia o viven cerca.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = relationshipMode != "nearby",
                                onClick = { onChangeRelationshipMode("distance") },
                                label = { Text("🌍 A distancia") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_mode_distance")
                            )
                            FilterChip(
                                selected = relationshipMode == "nearby",
                                onClick = { onChangeRelationshipMode("nearby") },
                                label = { Text("🏡 Cercana") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_mode_nearby")
                            )
                        }
                    }
                }

                // Game Sound Effects Switch
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (soundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Efectos de sonido en juegos",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Sonidos en Juegos 🎮", fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (soundMuted) "Silenciados" else "Efectos SoundPool activos",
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

                // Couple Profile
                Text("Datos de Nuestra Historia", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = myName,
                    onValueChange = { myName = it },
                    label = { Text("Tu nombre") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = partnerName,
                    onValueChange = { partnerName = it },
                    label = { Text("Nombre de tu pareja") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = partnerNickname,
                    onValueChange = { partnerNickname = it },
                    label = { Text("Apodo cariñoso") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showAnniversaryPicker = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Aniversario", style = MaterialTheme.typography.labelSmall)
                            Text(dateFormatter.format(Date(anniversaryMillis)), fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = { showReunionPicker = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Próximo Encuentro", style = MaterialTheme.typography.labelSmall)
                            Text(dateFormatter.format(Date(reunionMillis)), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = {
                        onSaveProfile(myName, partnerName, partnerNickname, anniversaryMillis, reunionMillis)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_profile_button")
                ) {
                    Text("Guardar Perfil ❤️", fontWeight = FontWeight.SemiBold)
                }

                HorizontalDivider()

                // Notifications
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    contentDescription = "Notificaciones",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Alertas de Solicitudes y Chat", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "Tu ID: $myHandle",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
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
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSendTestNotification()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_notification_button")
                        ) {
                            Text("Probar Notificación de Pareja 💌")
                        }
                    }
                }

                // GPS quick activation
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = "GPS",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GPS para Distancia y Clima", fontWeight = FontWeight.SemiBold)
                        }
                        if (gpsStatusNote != null) {
                            Text(
                                text = gpsStatusNote!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                gpsPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            enabled = !gpsLoading,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_gps_button")
                        ) {
                            Text(if (gpsLoading) "Obteniendo GPS..." else "Activar GPS y Actualizar Ciudad 📍")
                        }
                    }
                }

                // Home Screen Widget setup
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Widgets,
                                contentDescription = "Widget de Amor",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Widget para Pantalla de Inicio 📲", fontWeight = FontWeight.SemiBold)
                        }
                        Text(
                            text = "Muestra días juntos, ánimo de tu pareja, clima real y su último dibujo NoteIt en tu pantalla.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                val pinned = AmorWidgetProvider.pinToHomeScreen(context)
                                Toast.makeText(
                                    context,
                                    if (pinned) "Confirma añadir el widget en tu pantalla."
                                    else "Añádelo desde Widgets de tu lanzador (Amor Diario).",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_pin_widget_button")
                        ) {
                            Text("Fijar Widget en Pantalla de Inicio 📲")
                        }
                    }
                }

                ContactSupportCard()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { legalDialogMode = false },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_privacy_button")
                    ) {
                        Icon(Icons.Default.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Privacidad", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { legalDialogMode = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_terms_button")
                    ) {
                        Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Términos", style = MaterialTheme.typography.labelMedium)
                    }
                }

                HorizontalDivider()

                if (!userEmail.isNullOrBlank()) {
                    Text(
                        text = "Sesión Google: $userEmail",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        onSignOut()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cerrar Sesión")
                }
            }
        }
    }

    if (showAnniversaryPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = anniversaryMillis)
        DatePickerDialog(
            onDismissRequest = { showAnniversaryPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { anniversaryMillis = it }
                    showAnniversaryPicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showAnniversaryPicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showReunionPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = reunionMillis)
        DatePickerDialog(
            onDismissRequest = { showReunionPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { reunionMillis = it }
                    showReunionPicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showReunionPicker = false }) { Text("Cancelar") }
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
