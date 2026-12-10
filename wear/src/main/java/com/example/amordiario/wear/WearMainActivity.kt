package com.example.amordiario.wear

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import java.io.File
import kotlin.math.roundToInt

private enum class WearSection {
    SUMMARY,
    DISTANCE,
    CHAT,
    MOODS,
    DAILY_QUESTION,
    SLEEP
}

class WearMainActivity : ComponentActivity() {
    private val requestedSectionState = mutableStateOf<WearSection?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WearStateStore.load(applicationContext)
        WearStateStore.syncFromDataLayer(applicationContext)
        handleTileSectionIntent(intent)

        setContent {
            val snapshot by WearStateStore.snapshot.collectAsStateWithLifecycle()
            var statusNote by remember { mutableStateOf<String?>(null) }
            val requestedSection by requestedSectionState

            val wearColors = remember(snapshot.themeKey) {
                wearColorSchemeForTheme(snapshot.themeKey)
            }

            MaterialTheme(colorScheme = wearColors) {
                WearAmorWatchApp(
                    snapshot = snapshot,
                    statusNote = statusNote,
                    requestedSection = requestedSection,
                    onConsumedRequestedSection = { requestedSectionState.value = null },
                    onSendQuickAction = { type, emoji, label ->
                        if (type == "heartbeat" || type == "hug") {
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
                                "✓ Enviado: $emoji $label"
                            } else {
                                "Guardado en reloj (sin teléfono cerca)"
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
            "DISTANCE" -> WearSection.DISTANCE
            "CHAT" -> WearSection.CHAT
            "MOODS" -> WearSection.MOODS
            "DAILY_QUESTION" -> WearSection.DAILY_QUESTION
            "SLEEP" -> WearSection.SLEEP
            else -> WearSection.SUMMARY
        }
    }
}

private fun wearColorSchemeForTheme(themeKey: String): ColorScheme {
    return when (themeKey) {
        "fallout_vault3" -> ColorScheme(
            primary = Color(0xFF4AF626),
            onPrimary = Color(0xFF062100),
            primaryContainer = Color(0xFF134B07),
            onPrimaryContainer = Color(0xFFAAFF8C),
            secondary = Color(0xFF9DF07A),
            surfaceContainer = Color(0xFF102010),
            onSurface = Color(0xFFD6FFD0),
            onSurfaceVariant = Color(0xFF8ECC84)
        )
        "pokedex_trainer" -> ColorScheme(
            primary = Color(0xFFFF3B4E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF42101A),
            onPrimaryContainer = Color(0xFFFFD6DC),
            secondary = Color(0xFF00E5FF),
            surfaceContainer = Color(0xFF121926),
            onSurface = Color(0xFFF3F7FF),
            onSurfaceVariant = Color(0xFF9AC8E2)
        )
        "fallout_vault4" -> ColorScheme(
            primary = Color(0xFFF6C62A),
            onPrimary = Color(0xFF2B2100),
            primaryContainer = Color(0xFF124170),
            onPrimaryContainer = Color(0xFFD8ECFF),
            secondary = Color(0xFF6BB7FF),
            surfaceContainer = Color(0xFF10253A),
            onSurface = Color(0xFFEFF6FF),
            onSurfaceVariant = Color(0xFFB3CCE6)
        )
        "minecraft_craft" -> ColorScheme(
            primary = Color(0xFF5EC95E),
            onPrimary = Color(0xFF072B07),
            primaryContainer = Color(0xFF1C4E22),
            onPrimaryContainer = Color(0xFFC2FFC2),
            secondary = Color(0xFF56E0E8),
            surfaceContainer = Color(0xFF1B2B1E),
            onSurface = Color(0xFFEAF7EB),
            onSurfaceVariant = Color(0xFFA9D0AC)
        )
        "fortnite_pulse" -> ColorScheme(
            primary = Color(0xFFFF49B8),
            onPrimary = Color(0xFF330021),
            primaryContainer = Color(0xFF3E1978),
            onPrimaryContainer = Color(0xFFF3D9FF),
            secondary = Color(0xFF33F2FF),
            surfaceContainer = Color(0xFF1E133D),
            onSurface = Color(0xFFF7F2FF),
            onSurfaceVariant = Color(0xFFC5B4EA)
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
        else -> ColorScheme(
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
    private var mediaPlayer: MediaPlayer? = null

    fun playBase64(base64Audio: String, onFinished: () -> Unit, onError: () -> Unit): Boolean {
        stop()
        return try {
            val bytes = Base64.decode(base64Audio, Base64.DEFAULT)
            if (bytes.isEmpty()) {
                onError()
                return false
            }
            val tmpFile = File(context.cacheDir, "wear_whisper.m4a")
            tmpFile.writeBytes(bytes)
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
            true
        } catch (_: Throwable) {
            stop()
            onError()
            false
        }
    }

    fun stop() {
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
}

@Composable
private fun WearAmorWatchApp(
    snapshot: WearCoupleSnapshot,
    statusNote: String?,
    requestedSection: WearSection?,
    onConsumedRequestedSection: () -> Unit,
    onSendQuickAction: (type: String, emoji: String, label: String) -> Unit
) {
    val context = LocalContext.current
    val whisperPlayer = remember(context) { WearWhisperPlayer(context.applicationContext) }
    var isPlayingWhisper by remember { mutableStateOf(false) }
    var whisperError by remember { mutableStateOf<String?>(null) }
    var currentSection by remember { mutableStateOf(WearSection.SUMMARY) }

    LaunchedEffect(requestedSection) {
        if (requestedSection != null) {
            currentSection = requestedSection
            onConsumedRequestedSection()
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

    val distanceLabel = remember(snapshot.distanceKm) {
        if (snapshot.distanceKm >= 0.0) {
            if (snapshot.distanceKm < 1.0) "${(snapshot.distanceKm * 1000).roundToInt()} m entre ustedes"
            else "${snapshot.distanceKm.roundToInt()} km entre ustedes"
        } else {
            "GPS pendiente en teléfono"
        }
    }

    val recentMsgs = remember(snapshot.recentMessagesCompact) {
        snapshot.recentMessageLines()
    }

    val selfLocTs = snapshot.selfLocationUpdatedAtMillis.takeIf { it > 0L } ?: snapshot.locationUpdatedAtMillis
    val partnerLocTs = snapshot.partnerLocationUpdatedAtMillis.takeIf { it > 0L } ?: snapshot.locationUpdatedAtMillis
    val statusTs = snapshot.partnerStatusUpdatedAtMillis.takeIf { it > 0L } ?: snapshot.updatedAtMillis

    val selfLocTimeText = remember(selfLocTs) {
        WearStateStore.formatRelativeTimeEs(selfLocTs)
    }
    val partnerLocTimeText = remember(partnerLocTs) {
        WearStateStore.formatRelativeTimeEs(partnerLocTs)
    }
    val statusFreshnessText = remember(statusTs) {
        WearStateStore.formatRelativeTimeEs(statusTs)
    }

    AppScaffold {
        val columnState = rememberTransformingLazyColumnState()
        val transformationSpec = rememberTransformationSpec()

        ScreenScaffold(scrollState = columnState) { contentPadding ->
            TransformingLazyColumn(
                state = columnState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                    contentDescription = "Volver"
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .transformedHeight(this, transformationSpec)
                        ) {
                            Text("Volver al inicio", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                when (currentSection) {
                    WearSection.SUMMARY -> {
                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = snapshot.coupleTitle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${snapshot.partnerPresenceLabel.ifBlank { "Conectados 💞" }} · $statusFreshnessText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                onClick = { onSendQuickAction("heartbeat", "💓", "Latido rápido desde reloj") },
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
                                            contentDescription = "Días juntos",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${snapshot.daysTogether} días juntos",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FlightTakeoff,
                                            contentDescription = "Cuenta regresiva",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = "Reencuentro en ${snapshot.daysToReunion}d",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "Toca para enviar un latido 💓",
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
                                        text = if (snapshot.bondMode == "friends") "Vínculo: ${snapshot.partnerMood}" else "Pareja: ${snapshot.partnerMood}",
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
                                        text = "Tú: ${snapshot.myMood}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                        contentDescription = "Mascota",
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
                                            val started = whisperPlayer.playBase64(
                                                base64Audio = snapshot.whisperAudioBase64,
                                                onFinished = { isPlayingWhisper = false },
                                                onError = {
                                                    isPlayingWhisper = false
                                                    whisperError = "No se pudo reproducir"
                                                }
                                            )
                                            isPlayingWhisper = started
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
                                                contentDescription = if (isPlayingWhisper) "Detener" else "Reproducir",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = if (isPlayingWhisper) "Detener susurro" else "Susurro (${snapshot.whisperDurationSec.coerceAtLeast(1L)}s)",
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
                                                text = snapshot.whisperTitle.ifBlank { "Nota de voz de tu amor" },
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

                        item {
                            ListHeader(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec),
                                transformation = SurfaceTransformation(transformationSpec)
                            ) {
                                Text("Secciones del reloj")
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.DISTANCE },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.Default.LocationOn, contentDescription = "Distancia") },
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
                                icon = { Icon(Icons.Default.ChatBubble, contentDescription = "Chat") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = if (recentMsgs.isNotEmpty()) "Chat (${recentMsgs.size} recientes)" else "Chat y respuestas",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.MOODS },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.Default.Mood, contentDescription = "Ánimo y Latidos") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("Latidos y Ánimo", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.DAILY_QUESTION },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Pregunta del Día") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("Pregunta del Día", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { currentSection = WearSection.SLEEP },
                                transformation = SurfaceTransformation(transformationSpec),
                                icon = { Icon(Icons.Default.Bedtime, contentDescription = "Sueño") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text(
                                    text = if (snapshot.mySleepSummary.isNotBlank()) {
                                        "Sueño · ${snapshot.mySleepSummary}"
                                    } else {
                                        "Sueño y descanso"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        item {
                            Text(
                                text = "Amor Diario v${snapshot.appVersion.ifBlank { "7.3.G" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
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
                                Text("Distancia en vivo 📍")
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
                                        text = "Tú (${snapshot.selfCity.ifBlank { "GPS" }}): $selfLocTimeText",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Pareja (${snapshot.partnerCity.ifBlank { "GPS" }}): $partnerLocTimeText",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Estado pareja: $statusFreshnessText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = { onSendQuickAction("heartbeat", "💓", "Latido a la distancia") },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("💓 Latido a la distancia", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                    Text("Chat reciente 💬")
                                    Text(
                                        text = snapshot.partnerPresenceLabel.ifBlank { "Conectados" },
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
                                        text = "Sin mensajes recientes sincronizados aún.",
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
                                Text("Respuestas rápidas")
                            }
                        }

                        val replies = listOf(
                            "💖" to "Te amo 💖",
                            "🏃" to "Ya voy 🏃",
                            "🥰" to "¿Cómo estás? 🥰",
                            "🥺" to "Te extraño 🥺"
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
                                Text("Latidos y Ánimo 💓")
                            }
                        }

                        item {
                            Button(
                                onClick = { onSendQuickAction("heartbeat", "💓", "Latido rápido") },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("💓 Latido rápido", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { onSendQuickAction("hug", "🫂", "Abrazo desde el reloj") },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("🫂 Abrazo fuerte", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { onSendQuickAction("mood", "🥰", "Feliz contigo") },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("🥰 Feliz contigo", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { onSendQuickAction("mood", "🥺", "Te extraño") },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("🥺 Te extraño", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { onSendQuickAction("mood", "☕", "Pensando en ti") },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("☕ Pensando en ti", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                Text("Pregunta del Día 🔒")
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
                                            "Abre Amor Diario en tu teléfono para sincronizar la pregunta de hoy."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = if (snapshot.myQuestionAnswered) "Tú: ✓ Respondida" else "Tú: ⏳ Pendiente",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (snapshot.myQuestionAnswered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (snapshot.partnerQuestionAnswered) "Pareja: ✓ Respondida" else "Pareja: ⏳ Esperando",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (snapshot.partnerQuestionAnswered) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (!snapshot.myQuestionAnswered) {
                            item {
                                Text(
                                    text = "Respóndela en tu teléfono para desbloquear ambas respuestas 💌",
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
                                Text("Sueño y Descanso 🌙")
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
                                        text = "Tú: ${snapshot.mySleepSummary.ifBlank { "Sin registro aún" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Vínculo: ${snapshot.partnerSleepSummary.ifBlank { "Pendiente" }}",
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
                                }
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { onSendQuickAction("mood", "😴", "Descansando ahora") },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("😴 Voy a dormir", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        item {
                            FilledTonalButton(
                                onClick = { onSendQuickAction("mood", "☀️", "Ya desperté") },
                                transformation = SurfaceTransformation(transformationSpec),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .transformedHeight(this, transformationSpec)
                            ) {
                                Text("☀️ Ya desperté", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                }
            }
        }
    }
}
