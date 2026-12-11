package com.example.amordiario.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.amordiario.R
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.VoiceNotePlayer
import com.example.amordiario.util.VoiceNoteRecorder
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun VoiceWhispersSection(
    savedMemories: List<CoupleMemoryDoc>,
    onSaveWhisper: (title: String, moodHint: String?, audioBase64: String, durationSec: Long) -> Unit,
    onDeleteWhisper: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playSound = rememberPlaySound()
    val recorder = remember { VoiceNoteRecorder(context) }
    val player = remember { VoiceNotePlayer(context) }

    var isRecording by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var playingId by remember { mutableStateOf<String?>(null) }
    var pendingAudio by remember { mutableStateOf<Pair<String, Long>?>(null) }
    var title by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("Buenos días ☀️") }

    val tags = remember { listOf("Buenos días ☀️", "Te extraño 🥺", "Buenas noches 🌙", "Ánimo 💛", "Sorpresa 💌") }
    val whispers = remember(savedMemories) {
        savedMemories.filter { it.memoryType == "whisper" && !it.audioBase64.isNullOrBlank() }
    }
    val config = LocalConfiguration.current
    val dateFmt = remember(config) { SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()) }

    DisposableEffect(Unit) {
        onDispose {
            recorder.stopSilently()
            player.stop()
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            elapsedSec = 0
            while (isRecording && elapsedSec < 15) {
                delay(1000L)
                elapsedSec += 1
            }
            if (isRecording) {
                isRecording = false
                pendingAudio = recorder.stopAndEncodeBase64()
                if (pendingAudio == null) {
                    Toast.makeText(context, "No se pudo guardar el audio.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingAudio = null
            if (recorder.startRecording()) {
                isRecording = true
            } else {
                Toast.makeText(context, "No se pudo iniciar el micrófono.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Permiso de micrófono necesario para grabar susurros.", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.whisper_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.whisper_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorReadableBodyFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tags.forEach { tag ->
                        FilterChip(
                            selected = selectedTag == tag,
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                selectedTag = tag
                            },
                            label = { Text(tag, maxLines = 1, fontFamily = AmorMetaSnasmFont) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.whisper_field_title)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isRecording) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.whisper_recording_fmt, elapsedSec),
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            LinearProgressIndicator(
                                progress = { (elapsedSec / 15f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isRecording) {
                                playSound(AppSoundEffect.TAP)
                                isRecording = false
                                pendingAudio = recorder.stopAndEncodeBase64()
                            } else {
                                playSound(AppSoundEffect.TAP)
                                val hasMic = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasMic) {
                                    pendingAudio = null
                                    if (recorder.startRecording()) isRecording = true
                                } else {
                                    micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = if (isRecording) {
                            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("whisper_record_button")
                    ) {
                        Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isRecording) stringResource(R.string.whisper_stop_fmt, elapsedSec)
                            else stringResource(R.string.whisper_record_btn)
                        )
                    }
                }

                val readyAudio = pendingAudio
                if (readyAudio != null && !isRecording) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = {
                                    playSound(AppSoundEffect.TAP)
                                    if (playingId == "draft") {
                                        player.stop()
                                        playingId = null
                                    } else {
                                        playingId = "draft"
                                        player.playBase64("draft", readyAudio.first) { playingId = null }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(if (playingId == "draft") Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = "Escuchar borrador")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.whisper_test_fmt, readyAudio.second), fontFamily = AmorMetaSnasmFont)
                            }

                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.SUCCESS)
                                    player.stop()
                                    playingId = null
                                    onSaveWhisper(
                                        title.ifBlank { selectedTag },
                                        selectedTag,
                                        readyAudio.first,
                                        readyAudio.second
                                    )
                                    pendingAudio = null
                                    title = ""
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("whisper_save_button")
                            ) {
                                Text(stringResource(R.string.whisper_save_btn))
                            }
                        }
                    }
                }
            }
        }

        if (whispers.isEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🎙️", fontSize = 32.sp)
                    Text(stringResource(R.string.whisper_empty_title), fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.whisper_empty_body),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = AmorReadableBodyFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Text(
                stringResource(R.string.whisper_saved_title_fmt, whispers.size),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            whispers.forEach { w ->
                val isPlaying = playingId == w.id
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            FilledTonalIconButton(
                                onClick = {
                                    playSound(AppSoundEffect.TAP)
                                    if (isPlaying) {
                                        player.stop()
                                        playingId = null
                                    } else {
                                        val b64 = w.audioBase64 ?: return@FilledTonalIconButton
                                        playingId = w.id
                                        player.playBase64(w.id, b64) { playingId = null }
                                    }
                                },
                                modifier = Modifier.testTag("whisper_play_${w.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Detener susurro" else "Reproducir susurro"
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(w.title, style = MaterialTheme.typography.titleSmall, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${w.audioDurationSec ?: 5}s · ${w.category ?: "Susurro"} · ${w.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "Hoy"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = AmorMetaSnasmFont,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = {
                            playSound(AppSoundEffect.TAP)
                            if (isPlaying) {
                                player.stop()
                                playingId = null
                            }
                            onDeleteWhisper(w.id)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.whisper_delete_desc))
                        }
                    }
                }
            }
        }
    }
}
