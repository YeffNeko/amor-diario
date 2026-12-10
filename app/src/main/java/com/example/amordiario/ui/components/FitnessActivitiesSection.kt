package com.example.amordiario.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.FitnessChallenge
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun FitnessActivitiesSection(
    savedMemories: List<CoupleMemoryDoc>,
    onCompleteWorkout: (title: String, summary: String, emoji: String) -> Unit,
    onCreateCustomChallenge: (title: String, durationMinutes: Int, description: String) -> Unit
) {
    val context = LocalContext.current
    val playSound = rememberPlaySound()
    val completedSessions = remember(savedMemories) {
        savedMemories.filter { it.memoryType == "fitness" && it.category != "custom" }
    }
    val customChallenges = remember(savedMemories) {
        savedMemories.filter { it.memoryType == "fitness" && it.category == "custom" }.map {
            val mins = (it.eventTimestamp ?: 15L).toInt().coerceIn(1, 180)
            FitnessChallenge(
                id = it.id,
                title = it.title,
                durationMinutes = mins,
                kcalEstimate = mins * 6,
                description = it.body,
                emoji = it.emoji ?: "🏋️"
            )
        }
    }
    val challenges = remember(customChallenges) {
        CoupleContentRepository.fitnessChallenges + customChallenges
    }

    var activeChallenge by remember { mutableStateOf(challenges.first()) }
    var totalSeconds by remember(activeChallenge.id) { mutableIntStateOf(activeChallenge.durationMinutes * 60) }
    var remainingSeconds by remember(activeChallenge.id) { mutableIntStateOf(activeChallenge.durationMinutes * 60) }
    var timerRunning by remember(activeChallenge.id) { mutableStateOf(false) }
    var showCreateCustom by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning, activeChallenge.id) {
        while (timerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
        if (timerRunning && remainingSeconds == 0) {
            timerRunning = false
            onCompleteWorkout(
                activeChallenge.title,
                context.getString(
                    R.string.fitness_auto_complete_fmt,
                    activeChallenge.durationMinutes,
                    activeChallenge.kcalEstimate
                ),
                activeChallenge.emoji
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.fitness_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    stringResource(R.string.fitness_subtitle_fmt, completedSessions.size),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = {
                    playSound(AppSoundEffect.CARD_OPEN)
                    showCreateCustom = true
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.fitness_btn_challenge), fontFamily = AmorMetaSnasmFont)
            }
        }

        // Active Workout Timer Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.58f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(activeChallenge.emoji, fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(activeChallenge.title, style = MaterialTheme.typography.titleMedium, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.ExtraBold)
                        Text(
                            stringResource(
                                R.string.fitness_duration_kcal_fmt,
                                activeChallenge.durationMinutes,
                                activeChallenge.kcalEstimate
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                Text(activeChallenge.description, style = MaterialTheme.typography.bodyMedium, fontFamily = AmorReadableBodyFont)

                val mins = remainingSeconds / 60
                val secs = remainingSeconds % 60
                val progress = if (totalSeconds > 0) (totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat() else 0f

                Text(
                    text = String.format(Locale.US, "%02d:%02d", mins, secs),
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            timerRunning = !timerRunning
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("fitness_timer_toggle")
                    ) {
                        Icon(if (timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            stringResource(
                                if (timerRunning) R.string.fitness_btn_pause else R.string.fitness_btn_start
                            )
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            playSound(AppSoundEffect.SUCCESS)
                            timerRunning = false
                            remainingSeconds = activeChallenge.durationMinutes * 60
                            onCompleteWorkout(
                                activeChallenge.title,
                                context.getString(
                                    R.string.fitness_manual_complete_fmt,
                                    activeChallenge.durationMinutes,
                                    activeChallenge.kcalEstimate
                                ),
                                activeChallenge.emoji
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("fitness_complete_button")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.fitness_btn_done), fontFamily = AmorMetaSnasmFont)
                    }
                }
            }
        }

        // Routines catalog (including saved custom challenges)
        challenges.forEach { item ->
            Card(
                onClick = {
                    playSound(AppSoundEffect.CHIP_SELECT)
                    activeChallenge = item
                    totalSeconds = item.durationMinutes * 60
                    remainingSeconds = item.durationMinutes * 60
                    timerRunning = false
                },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (activeChallenge.id == item.id) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(item.emoji, fontSize = 26.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(R.string.fitness_duration_kcal_fmt, item.durationMinutes, item.kcalEstimate),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorMetaSnasmFont
                        )
                    }
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    if (showCreateCustom) {
        var title by remember { mutableStateOf("") }
        var minutesText by remember { mutableStateOf("15") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = {
                playSound(AppSoundEffect.TAP)
                showCreateCustom = false
            },
            title = { Text(stringResource(R.string.fitness_new_dialog_title), fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(stringResource(R.string.fitness_new_name_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = minutesText,
                        onValueChange = { minutesText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(stringResource(R.string.fitness_new_minutes_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(stringResource(R.string.fitness_new_desc_label)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val mins = minutesText.toIntOrNull()?.coerceIn(1, 180) ?: 15
                    if (title.isNotBlank()) {
                        playSound(AppSoundEffect.SUCCESS)
                        val cleanTitle = title.trim()
                        val cleanDesc = desc.trim().ifBlank { context.getString(R.string.fitness_new_default_desc) }
                        onCreateCustomChallenge(cleanTitle, mins, cleanDesc)
                        activeChallenge = FitnessChallenge(
                            id = "custom_${System.currentTimeMillis()}",
                            title = cleanTitle,
                            durationMinutes = mins,
                            kcalEstimate = mins * 6,
                            description = cleanDesc,
                            emoji = "🏋️"
                        )
                        totalSeconds = mins * 60
                        remainingSeconds = mins * 60
                        timerRunning = false
                        showCreateCustom = false
                    } else {
                        playSound(AppSoundEffect.ERROR)
                    }
                }) { Text(stringResource(R.string.fitness_new_use_btn)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    playSound(AppSoundEffect.TAP)
                    showCreateCustom = false
                }) { Text(stringResource(R.string.common_cancel), fontFamily = AmorMetaSnasmFont) }
            }
        )
    }
}
