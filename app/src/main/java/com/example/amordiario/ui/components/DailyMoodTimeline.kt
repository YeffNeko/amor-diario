package com.example.amordiario.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun currentDaySlotLabel(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "☀️ Mañana"
        in 12..17 -> "🌤️ Tarde"
        in 18..20 -> "🌆 Tarde-Noche"
        else -> "🌙 Noche"
    }
}

private fun isSameLocalDay(tsMillis: Long): Boolean {
    if (tsMillis <= 0L) return true
    val nowCal = Calendar.getInstance()
    val targetCal = Calendar.getInstance().apply { timeInMillis = tsMillis }
    return nowCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR) &&
        nowCal.get(Calendar.DAY_OF_YEAR) == targetCal.get(Calendar.DAY_OF_YEAR)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyMoodTimelineCard(
    currentUserId: String,
    myName: String,
    partnerName: String,
    memories: List<CoupleMemoryDoc>,
    compact: Boolean = false,
    onLogMood: (emoji: String, label: String, note: String?, timeSlot: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val playSound = rememberPlaySound()
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    var selectedMood by remember { mutableStateOf(CoupleContentRepository.moodOptions[2]) }
    var quickNote by remember { mutableStateOf("") }

    val todayEntries = remember(memories) {
        memories.filter { mem ->
            mem.memoryType == "mood_log" &&
                isSameLocalDay(mem.eventTimestamp ?: mem.createdAt?.toDate()?.time ?: System.currentTimeMillis())
        }.sortedByDescending { it.eventTimestamp ?: it.createdAt?.toDate()?.time ?: 0L }
    }

    val myTodayEntries = remember(todayEntries, currentUserId) {
        todayEntries.filter { it.authorUid == currentUserId }
    }
    val partnerTodayEntries = remember(todayEntries, currentUserId) {
        todayEntries.filter { it.authorUid != currentUserId }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.50f)),
        border = amorCardBorder(),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.mood_timeline_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.mood_timeline_subtitle_fmt, myName, partnerName, currentDaySlotLabel()),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = AmorReadableBodyFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.mood_timeline_today_count_fmt, todayEntries.size),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Quick 1-tap mood logger row (saves both live mood & daily timeline entry)
            if (compact) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoupleContentRepository.moodOptions.forEach { option ->
                        FilterChip(
                            selected = selectedMood.label == option.label,
                            onClick = {
                                playSound(AppSoundEffect.SUCCESS)
                                selectedMood = option
                                onLogMood(option.emoji, option.label, null, currentDaySlotLabel())
                            },
                            label = { Text("${option.emoji} ${option.label}", maxLines = 1, fontFamily = AmorMetaSnasmFont) },
                            modifier = Modifier.testTag("home_mood_quick_${option.label}")
                        )
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CoupleContentRepository.moodOptions.forEach { option ->
                        FilterChip(
                            selected = selectedMood.label == option.label,
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                selectedMood = option
                            },
                            label = { Text("${option.emoji} ${option.label}", fontFamily = AmorMetaSnasmFont) },
                            modifier = Modifier.testTag("timeline_mood_chip_${option.label}")
                        )
                    }
                }
                OutlinedTextField(
                    value = quickNote,
                    onValueChange = { quickNote = it },
                    label = { Text(stringResource(R.string.mood_timeline_note_label)) },
                    placeholder = { Text(stringResource(R.string.mood_timeline_note_placeholder)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timeline_mood_note_input")
                )
                Button(
                    onClick = {
                        playSound(AppSoundEffect.SUCCESS)
                        onLogMood(
                            selectedMood.emoji,
                            selectedMood.label,
                            quickNote.trim().ifBlank { null },
                            currentDaySlotLabel()
                        )
                        quickNote = ""
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("timeline_mood_submit_button")
                ) {
                    Text(stringResource(R.string.mood_timeline_submit_fmt, selectedMood.emoji, selectedMood.label))
                }
            }

            // Side-by-side summary pills for today
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PartnerLatestMoodPill(
                    ownerName = myName,
                    latest = myTodayEntries.firstOrNull(),
                    timeFormatter = timeFormatter,
                    modifier = Modifier.weight(1f)
                )
                PartnerLatestMoodPill(
                    ownerName = partnerName,
                    latest = partnerTodayEntries.firstOrNull(),
                    timeFormatter = timeFormatter,
                    modifier = Modifier.weight(1f)
                )
            }

            val visibleEntries = if (compact) todayEntries.take(4) else todayEntries.take(12)
            if (visibleEntries.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.mood_timeline_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    visibleEntries.forEach { entry ->
                        val isMe = entry.authorUid == currentUserId
                        val ts = entry.eventTimestamp ?: entry.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                        val timeText = timeFormatter.format(Date(ts))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isMe) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(entry.emoji ?: "🥰", fontSize = 24.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isMe) myName else partnerName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = AmorMetaSnasmFont,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "· ${entry.category ?: currentDaySlotLabel()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = AmorMetaSnasmFont,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = AmorDisplayLetterFont,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (entry.body.isNotBlank() && entry.body != entry.title) {
                                        Text(
                                            text = entry.body,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = AmorReadableBodyFont,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = timeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun PartnerLatestMoodPill(
    ownerName: String,
    latest: CoupleMemoryDoc?,
    timeFormatter: SimpleDateFormat,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(latest?.emoji ?: "💌", fontSize = 22.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ownerName,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = latest?.title ?: "Sin registro hoy",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (latest != null) {
                    val ts = latest.eventTimestamp ?: latest.createdAt?.toDate()?.time
                    if (ts != null) {
                        Text(
                            text = timeFormatter.format(Date(ts)),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
