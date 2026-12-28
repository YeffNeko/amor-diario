package com.example.amordiario.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.amordiario.R
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.WeeklyRhythmLogic
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class CapsuleLockPreset {
    MOOD_ONLY,
    ONE_HOUR,
    TOMORROW,
    ONE_WEEK,
    ONE_MONTH,
    CUSTOM
}

@Composable
fun SupportCapsuleSection(
    currentUserId: String,
    partnerName: String,
    savedMemories: List<CoupleMemoryDoc>,
    onCreateCapsule: (title: String, body: String, moodHint: String, unlockAtMillis: Long?) -> Unit,
    onOpenCapsule: (CoupleMemoryDoc) -> Unit,
    onDeleteCapsule: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playSound = rememberPlaySound()
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }
    var lockPreset by remember { mutableStateOf(CapsuleLockPreset.MOOD_ONLY) }
    var selectedUnlockMillis by remember { mutableStateOf<Long?>(null) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(15_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val capsules = remember(savedMemories) {
        savedMemories.filter {
            it.memoryType == "capsule" &&
                !com.example.amordiario.data.ChristmasLogic.isChristmasGiftMemory(it) &&
                !com.example.amordiario.data.SurpriseEnvelopeLogic.isSurpriseEnvelope(it)
        }
    }
    val config = LocalConfiguration.current
    val activeLocale = config.locales[0] ?: Locale.getDefault()
    val dateFmt = remember(activeLocale) { SimpleDateFormat("dd MMM yyyy", activeLocale) }
    val dateTimeFmt = remember(activeLocale) { SimpleDateFormat("dd MMM yyyy · HH:mm", activeLocale) }

    fun launchCustomDateTimePicker() {
        val baseCal = Calendar.getInstance().apply {
            timeInMillis = selectedUnlockMillis?.takeIf { it > System.currentTimeMillis() }
                ?: (System.currentTimeMillis() + 86_400_000L)
        }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val pickedCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        pickedCal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        pickedCal.set(Calendar.MINUTE, minute)
                        pickedCal.set(Calendar.SECOND, 0)
                        pickedCal.set(Calendar.MILLISECOND, 0)
                        val minFuture = System.currentTimeMillis() + 60_000L
                        selectedUnlockMillis = pickedCal.timeInMillis.coerceAtLeast(minFuture)
                        lockPreset = CapsuleLockPreset.CUSTOM
                    },
                    baseCal.get(Calendar.HOUR_OF_DAY),
                    baseCal.get(Calendar.MINUTE),
                    true
                ).show()
            },
            baseCal.get(Calendar.YEAR),
            baseCal.get(Calendar.MONTH),
            baseCal.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis() - 60_000L
        }.show()
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.50f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (selectedUnlockMillis != null) "⏳" else "💊", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.capsule_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.capsule_subtitle_fmt, partnerName),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorReadableBodyFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.capsule_field_when)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text(stringResource(R.string.capsule_field_body)) },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it },
                    label = { Text(stringResource(R.string.capsule_field_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.capsule_lock_mode_label),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presetItems = listOf(
                        CapsuleLockPreset.MOOD_ONLY to R.string.capsule_mode_mood,
                        CapsuleLockPreset.ONE_HOUR to R.string.capsule_mode_1h,
                        CapsuleLockPreset.TOMORROW to R.string.capsule_mode_tomorrow,
                        CapsuleLockPreset.ONE_WEEK to R.string.capsule_mode_1w,
                        CapsuleLockPreset.ONE_MONTH to R.string.capsule_mode_1m,
                        CapsuleLockPreset.CUSTOM to R.string.capsule_mode_custom
                    )
                    presetItems.forEach { (preset, labelRes) ->
                        FilterChip(
                            selected = lockPreset == preset,
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                val now = System.currentTimeMillis()
                                when (preset) {
                                    CapsuleLockPreset.MOOD_ONLY -> {
                                        lockPreset = preset
                                        selectedUnlockMillis = null
                                    }
                                    CapsuleLockPreset.ONE_HOUR -> {
                                        lockPreset = preset
                                        selectedUnlockMillis = now + 3_600_000L
                                    }
                                    CapsuleLockPreset.TOMORROW -> {
                                        lockPreset = preset
                                        selectedUnlockMillis = now + 86_400_000L
                                    }
                                    CapsuleLockPreset.ONE_WEEK -> {
                                        lockPreset = preset
                                        selectedUnlockMillis = now + 7L * 86_400_000L
                                    }
                                    CapsuleLockPreset.ONE_MONTH -> {
                                        lockPreset = preset
                                        selectedUnlockMillis = now + 30L * 86_400_000L
                                    }
                                    CapsuleLockPreset.CUSTOM -> {
                                        launchCustomDateTimePicker()
                                    }
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("capsule_lock_preset_${preset.name.lowercase()}"),
                            label = {
                                Text(
                                    text = stringResource(labelRes),
                                    fontFamily = AmorMetaSnasmFont,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        )
                    }
                }

                val unlockTarget = selectedUnlockMillis
                if (unlockTarget != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(
                                R.string.capsule_unlock_selected_fmt,
                                dateTimeFmt.format(Date(unlockTarget))
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (body.isNotBlank()) {
                            playSound(AppSoundEffect.HEARTBEAT)
                            onCreateCapsule(title, body, hint, selectedUnlockMillis)
                            title = ""
                            body = ""
                            hint = ""
                            lockPreset = CapsuleLockPreset.MOOD_ONLY
                            selectedUnlockMillis = null
                        }
                    },
                    enabled = body.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("capsule_create_button")
                ) {
                    Icon(
                        imageVector = if (selectedUnlockMillis != null) Icons.Default.HourglassBottom else Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        stringResource(
                            if (selectedUnlockMillis != null) R.string.capsule_seal_timed_btn
                            else R.string.capsule_seal_btn
                        )
                    )
                }
            }
        }

        if (capsules.isEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("⏳", fontSize = 32.sp)
                    Text(stringResource(R.string.capsule_empty_title), fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.capsule_empty_body),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = AmorReadableBodyFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Text(
                stringResource(R.string.capsule_saved_title_fmt, capsules.size),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            capsules.forEach { cap ->
                val isAuthor = cap.authorUid == currentUserId
                val isOpened = cap.openedAtMillis != null
                val isTimed = WeeklyRhythmLogic.isTimedCapsule(cap)
                val unlockAt = WeeklyRhythmLogic.capsuleUnlockMillis(cap)
                val isTimeLocked = WeeklyRhythmLogic.isCapsuleTimeLocked(cap, nowMillis)
                val remainingStr = WeeklyRhythmLogic.formatDurationCompact(
                    WeeklyRhythmLogic.capsuleRemainingMillis(cap, nowMillis)
                )
                val categoryLabel = WeeklyRhythmLogic.extractCapsuleCategoryLabel(cap)

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOpened) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.50f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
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
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = when {
                                        isOpened -> Icons.Default.LockOpen
                                        isTimed -> Icons.Default.HourglassBottom
                                        else -> Icons.Default.Lock
                                    },
                                    contentDescription = stringResource(
                                        if (isOpened) R.string.capsule_opened_icon_desc
                                        else R.string.capsule_locked_icon_desc
                                    ),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(cap.title, style = MaterialTheme.typography.titleSmall, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                                    val openedAt = cap.openedAtMillis
                                    val statusSuffix = when {
                                        openedAt != null -> stringResource(R.string.capsule_opened_on_fmt, dateFmt.format(Date(openedAt)))
                                        isTimeLocked && unlockAt != null -> stringResource(
                                            R.string.capsule_timelock_status_fmt,
                                            dateTimeFmt.format(Date(unlockAt)),
                                            remainingStr
                                        )
                                        isTimed && !isTimeLocked -> stringResource(R.string.capsule_timelock_ready)
                                        isAuthor -> stringResource(R.string.capsule_sealed_for_fmt, partnerName)
                                        else -> stringResource(R.string.capsule_sealed_for_you)
                                    }
                                    Text(
                                        text = "$categoryLabel · $statusSuffix",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (isAuthor) {
                                IconButton(
                                    onClick = {
                                        playSound(AppSoundEffect.TAP)
                                        onDeleteCapsule(cap.id)
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.capsule_delete_desc))
                                }
                            }
                        }

                        if (isOpened || (isAuthor && !isTimeLocked)) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = cap.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = AmorReadableBodyFont,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else if (isAuthor && isTimeLocked && unlockAt != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.capsule_author_timelock_preview_fmt,
                                            dateTimeFmt.format(Date(unlockAt)),
                                            remainingStr
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = cap.body,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = AmorReadableBodyFont
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isTimeLocked) {
                                        stringResource(R.string.capsule_timelock_blocked_fmt, remainingStr)
                                    } else {
                                        stringResource(R.string.capsule_locked_banner)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.CARD_OPEN)
                                    onOpenCapsule(cap)
                                },
                                enabled = !isTimeLocked,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_capsule_${cap.id}")
                            ) {
                                Text(
                                    text = if (isTimeLocked) {
                                        stringResource(R.string.capsule_timelock_blocked_fmt, remainingStr)
                                    } else {
                                        stringResource(R.string.capsule_open_btn)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

