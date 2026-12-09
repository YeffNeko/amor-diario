package com.example.amordiario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.data.AutoSleepTrackerState
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.SleepHelper
import com.example.amordiario.data.SleepQualityLevel
import com.example.amordiario.data.SleepRecordDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect

@Composable
fun SleepSummaryBannerCard(
    myLatestSleep: SleepRecordDoc?,
    partnerLatestSleep: SleepRecordDoc?,
    myName: String,
    partnerName: String,
    isFriendsMode: Boolean,
    onOpenSleepLogger: () -> Unit,
    autoSleepEnabled: Boolean = true,
    lastAutoSummary: String = "",
    modifier: Modifier = Modifier
) {
    val playSound = rememberPlaySound()
    AmorGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_sleep_summary_card"),
        shape = amorCardShape()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bedtime,
                    contentDescription = "Horas de sueño",
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Column {
                    Text(
                        text = "Horas de sueño 🌙",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            autoSleepEnabled && lastAutoSummary.isNotBlank() ->
                                "🤖 Auto activo · $lastAutoSummary"
                            autoSleepEnabled ->
                                "🤖 Detección automática nocturna activa"
                            else ->
                                "Registra cómo descansaron hoy"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    playSound(AppSoundEffect.CARD_OPEN)
                    onOpenSleepLogger()
                },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_sleep_logger_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (myLatestSleep == null) "Registrar" else "Actualizar", fontFamily = AmorMetaSnasmFont)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SleepPartnerMiniPill(
                name = myName,
                record = myLatestSleep,
                emptyLabel = "Sin registro hoy",
                modifier = Modifier.weight(1f)
            )
            SleepPartnerMiniPill(
                name = partnerName.ifBlank { if (isFriendsMode) "Amistad" else "Tu Pareja" },
                record = partnerLatestSleep,
                emptyLabel = "Aún sin dato",
                modifier = Modifier.weight(1f)
            )
        }
        }
    }
}

@Composable
private fun SleepPartnerMiniPill(
    name: String,
    record: SleepRecordDoc?,
    emptyLabel: String,
    modifier: Modifier = Modifier
) {
    val quality = record?.let { SleepQualityLevel.fromKey(it.qualityKey) }
    val bgColor = when (quality) {
        SleepQualityLevel.FULL -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        SleepQualityLevel.LIGHT -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        SleepQualityLevel.SHORT -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
        null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.Bold
            )
            if (record != null && quality != null) {
                Text(
                    text = "${quality.emoji} ${SleepHelper.formatDuration(record.durationMinutes)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (record.isAutoDetected()) "${quality.label} · 🤖 Auto" else quality.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = emptyLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SleepTrackerPanel(
    sleepLogs: List<SleepRecordDoc>,
    currentUserId: String,
    myName: String,
    partnerName: String,
    onSaveSleep: (bedMinutes: Int, wakeMinutes: Int, note: String?) -> Unit,
    onDeleteSleep: (logId: String) -> Unit,
    autoSleepState: AutoSleepTrackerState = AutoSleepTrackerState(),
    onToggleAutoSleep: (Boolean) -> Unit = {},
    onUpdateSleepWindow: (startMinutes: Int, endMinutes: Int) -> Unit = { _, _ -> }
) {
    val myLatest = remember(sleepLogs, currentUserId) {
        sleepLogs.firstOrNull { it.userId == currentUserId }
    }
    var bedMinutes by remember(myLatest?.bedTimeMinutes) {
        mutableIntStateOf(myLatest?.bedTimeMinutes ?: (23 * 60))
    }
    var wakeMinutes by remember(myLatest?.wakeTimeMinutes) {
        mutableIntStateOf(myLatest?.wakeTimeMinutes ?: (7 * 60))
    }
    var note by remember(myLatest?.note) {
        mutableStateOf(
            myLatest?.note
                ?.takeUnless { it.startsWith(SleepHelper.AUTO_NOTE_PREFIX) }
                .orEmpty()
        )
    }

    val durationMinutes = SleepHelper.computeDurationMinutes(bedMinutes, wakeMinutes)
    val quality = SleepHelper.evaluateQuality(durationMinutes)
    val todayKey = remember { CoupleContentRepository.currentDayKey() }
    val playSound = rememberPlaySound()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sleep_tracker_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AmorGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = amorCardShape()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Detección automática 🤖🌙",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Detecta descanso largo del teléfono, ignora pausas menores a 30 min y lo guarda sin duplicar el día.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = autoSleepState.enabled,
                        onCheckedChange = { enabled ->
                            playSound(AppSoundEffect.SWITCH_TOGGLE)
                            onToggleAutoSleep(enabled)
                        },
                        modifier = Modifier.testTag("auto_sleep_switch")
                    )
                }

                if (autoSleepState.enabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AutoSleepWindowStepper(
                            label = "Ventana inicio",
                            minutesOfDay = autoSleepState.windowStartMinutes,
                            testTagPrefix = "auto_sleep_start",
                            onStepHours = { deltaH ->
                                playSound(AppSoundEffect.TAP)
                                onUpdateSleepWindow(
                                    (autoSleepState.windowStartMinutes + deltaH * 60 + 1440) % 1440,
                                    autoSleepState.windowEndMinutes
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        AutoSleepWindowStepper(
                            label = "Ventana fin",
                            minutesOfDay = autoSleepState.windowEndMinutes,
                            testTagPrefix = "auto_sleep_end",
                            onStepHours = { deltaH ->
                                playSound(AppSoundEffect.TAP)
                                onUpdateSleepWindow(
                                    autoSleepState.windowStartMinutes,
                                    (autoSleepState.windowEndMinutes + deltaH * 60 + 1440) % 1440
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (autoSleepState.lastDetectedSummary.isNotBlank()) {
                        Text(
                            text = "Último descanso detectado: ${autoSleepState.lastDetectedSummary}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        AmorGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = amorCardShape()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Registrar horas de sueño ($todayKey)",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ajusta hora de dormir y despertar o elige un atajo rápido.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))
            // Quick duration presets anchored from wakeMinutes or standard 23:00 bedtime
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Siesta 1h 30m" to (14 * 60 to 15 * 60 + 30),
                    "6h (01:00→07:00)" to (1 * 60 to 7 * 60),
                    "7h (00:00→07:00)" to (0 to 7 * 60),
                    "8h (23:00→07:00)" to (23 * 60 to 7 * 60),
                    "9h (22:30→07:30)" to (22 * 60 + 30 to 7 * 60 + 30)
                ).forEachIndexed { idx, (label, pair) ->
                    FilterChip(
                        selected = (bedMinutes == pair.first && wakeMinutes == pair.second),
                        onClick = {
                            playSound(AppSoundEffect.CHIP_SELECT)
                            bedMinutes = pair.first
                            wakeMinutes = pair.second
                        },
                        modifier = Modifier.testTag("sleep_preset_$idx"),
                        label = { Text(label, fontFamily = AmorMetaSnasmFont) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SleepClockStepperCard(
                    title = "Dormí a las",
                    minutesOfDay = bedMinutes,
                    onAdjust = { delta -> bedMinutes = (bedMinutes + delta + 1440) % 1440 },
                    testTagPrefix = "bed_time",
                    modifier = Modifier.weight(1f)
                )
                SleepClockStepperCard(
                    title = "Desperté a las",
                    minutesOfDay = wakeMinutes,
                    onAdjust = { delta -> wakeMinutes = (wakeMinutes + delta + 1440) % 1440 },
                    testTagPrefix = "wake_time",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(quality.emoji, fontSize = 26.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${SleepHelper.formatDuration(durationMinutes)} · ${quality.label}",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = quality.gentleMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(180) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sleep_note_input"),
                label = { Text("Nota opcional (ej. soñé bonito, mucho calor)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    playSound(AppSoundEffect.SLEEP_LOG)
                    onSaveSleep(bedMinutes, wakeMinutes, note.trim().ifBlank { null })
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_sleep_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Guardar mi descanso 🌙")
            }
            }
        }

        // Recent sleep logs (Both users)
        AmorGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = amorCardShape()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Resumen reciente de ambos",
                style = MaterialTheme.typography.titleSmall,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (sleepLogs.isEmpty()) {
                Text(
                    text = "Aún no hay registros de sueño guardados. Guarda el de hoy arriba para verlo aquí.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sleepLogs.take(8).forEach { item ->
                        val itemQuality = SleepQualityLevel.fromKey(item.qualityKey)
                        val isMine = item.userId == currentUserId
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(itemQuality.emoji, fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${if (isMine) myName else partnerName.ifBlank { item.authorName }} · ${SleepHelper.formatDuration(item.durationMinutes)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val modeTag = if (item.isAutoDetected()) "🤖 Auto" else "✍️ Manual"
                                    Text(
                                        text = "${item.dayKey} · ${SleepHelper.formatClockMinutes(item.bedTimeMinutes)} → ${SleepHelper.formatClockMinutes(item.wakeTimeMinutes)} (${itemQuality.label} · $modeTag)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    item.note?.takeIf { it.isNotBlank() }?.let { safeNote ->
                                        Text(
                                            text = "\"$safeNote\"",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                if (isMine && item.id.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            playSound(AppSoundEffect.TAP)
                                            onDeleteSleep(item.id)
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Eliminar registro de sueño"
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
    }
}

@Composable
private fun SleepClockStepperCard(
    title: String,
    minutesOfDay: Int,
    onAdjust: (Int) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val playSound = rememberPlaySound()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = AmorMetaSnasmFont,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = SleepHelper.formatClockMinutes(minutesOfDay),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.ExtraBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        onAdjust(-30)
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("${testTagPrefix}_minus"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
                ) {
                    Text("-30m", fontFamily = AmorMetaSnasmFont)
                }
                OutlinedButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        onAdjust(30)
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("${testTagPrefix}_plus"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
                ) {
                    Text("+30m", fontFamily = AmorMetaSnasmFont)
                }
            }
        }
    }
}

@Composable
private fun AutoSleepWindowStepper(
    label: String,
    minutesOfDay: Int,
    testTagPrefix: String,
    onStepHours: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = AmorMetaSnasmFont,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = SleepHelper.formatClockMinutes(minutesOfDay),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { onStepHours(-1) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("${testTagPrefix}_minus"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
                ) {
                    Text("-1h", fontFamily = AmorMetaSnasmFont)
                }
                OutlinedButton(
                    onClick = { onStepHours(1) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("${testTagPrefix}_plus"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
                ) {
                    Text("+1h", fontFamily = AmorMetaSnasmFont)
                }
            }
        }
    }
}
