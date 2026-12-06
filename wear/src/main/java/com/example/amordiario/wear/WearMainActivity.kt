package com.example.amordiario.wear

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.File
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

class WearMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WearStateStore.load(applicationContext)
        WearStateStore.syncFromDataLayer(applicationContext)

        setContent {
            val snapshot by WearStateStore.snapshot.collectAsStateWithLifecycle()
            var statusNote by remember { mutableStateOf<String?>(null) }

            val wearColors = remember(snapshot.themeKey) {
                wearColorSchemeForTheme(snapshot.themeKey)
            }

            MaterialTheme(colorScheme = wearColors) {
                WearAmorWatchApp(
                    snapshot = snapshot,
                    statusNote = statusNote,
                    onSendQuickAction = { type, emoji, label ->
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

    override fun onResume() {
        super.onResume()
        WearStateStore.syncFromDataLayer(applicationContext)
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
    onSendQuickAction: (type: String, emoji: String, label: String) -> Unit
) {
    val context = LocalContext.current
    val whisperPlayer = remember(context) { WearWhisperPlayer(context.applicationContext) }
    var isPlayingWhisper by remember { mutableStateOf(false) }
    var whisperError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(snapshot.whisperAudioBase64) {
        onDispose {
            whisperPlayer.stop()
            isPlayingWhisper = false
        }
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
                item {
                    ListHeader(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec)
                    ) {
                        Text(
                            text = snapshot.coupleTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Days Together & Reunion Countdown Card
                item {
                    Card(
                        onClick = { onSendQuickAction("hug", "🫂", "Abrazo desde el reloj") },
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
                        }
                    }
                }

                // Partner Mood & Quick Note Card
                item {
                    Card(
                        onClick = { onSendQuickAction("mood", "🥰", "Feliz contigo") },
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Pareja: ${snapshot.partnerMood}",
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

                // Pet Status Card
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

                // Voice Whisper Playback Card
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
                                            whisperError = "No se pudo reproducir el susurro"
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
                                        imageVector = when {
                                            isPlayingWhisper -> Icons.Default.Stop
                                            else -> Icons.Default.PlayArrow
                                        },
                                        contentDescription = if (isPlayingWhisper) "Detener susurro" else "Reproducir susurro",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (isPlayingWhisper) "Detener susurro" else "Susurro (${snapshot.whisperDurationSec.coerceAtLeast(1L)}s)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            color = MaterialTheme.colorScheme.primary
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
                        Text("Envío rápido")
                    }
                }

                item {
                    Button(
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
                        onClick = { onSendQuickAction("hug", "🫂", "Abrazo desde el reloj") },
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec)
                    ) {
                        Text("🫂 Enviar Abrazo", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                item {
                    FilledTonalButton(
                        onClick = { onSendQuickAction("note", "💌", "Te amo mucho") },
                        transformation = SurfaceTransformation(transformationSpec),
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Enviar notita"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec)
                    ) {
                        Text("💌 Notita: Te amo", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
