package com.example.amordiario.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.AutoSleepTrackerState
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.SleepHelper
import com.example.amordiario.data.SleepQualityLevel
import com.example.amordiario.data.SleepRecordDoc
import com.example.amordiario.sleep.HealthConnectAvailability
import com.example.amordiario.sleep.HealthConnectSleepReader
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect

@Composable
private fun SleepQualityLevel.localizedLabel(): String = when (this) {
    SleepQualityLevel.SHORT -> stringResource(R.string.sleep_quality_short)
    SleepQualityLevel.LIGHT -> stringResource(R.string.sleep_quality_light)
    SleepQualityLevel.FULL -> stringResource(R.string.sleep_quality_full)
}

@Composable
private fun SleepQualityLevel.localizedMessage(): String = when (this) {
    SleepQualityLevel.SHORT -> stringResource(R.string.sleep_quality_short_msg)
    SleepQualityLevel.LIGHT -> stringResource(R.string.sleep_quality_light_msg)
    SleepQualityLevel.FULL -> stringResource(R.string.sleep_quality_full_msg)
}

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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bedtime,
                        contentDescription = stringResource(R.string.sleep_icon_desc),
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.sleep_banner_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                myLatestSleep?.isFromWatch() == true ->
                                    stringResource(R.string.sleep_source_watch)
                                myLatestSleep?.isHealthConnect() == true ->
                                    stringResource(R.string.sleep_source_hc)
                                autoSleepEnabled && lastAutoSummary.isNotBlank() ->
                                    stringResource(R.string.sleep_auto_active_fmt, lastAutoSummary)
                                autoSleepEnabled ->
                                    stringResource(R.string.sleep_auto_active_default)
                                else ->
                                    stringResource(R.string.sleep_log_today_hint)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = {
                        playSound(AppSoundEffect.CARD_OPEN)
                        onOpenSleepLogger()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_sleep_logger_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = stringResource(
                            if (myLatestSleep == null) R.string.sleep_btn_register else R.string.sleep_btn_update
                        ),
                        fontFamily = AmorMetaSnasmFont
                    )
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
                    emptyLabel = stringResource(R.string.sleep_empty_mine),
                    modifier = Modifier.weight(1f)
                )
                SleepPartnerMiniPill(
                    name = partnerName.ifBlank {
                        stringResource(
                            if (isFriendsMode) R.string.sleep_partner_fallback_friend
                            else R.string.sleep_partner_fallback_couple
                        )
                    },
                    record = partnerLatestSleep,
                    emptyLabel = stringResource(R.string.sleep_empty_partner),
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
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (record != null && quality != null) {
                Text(
                    text = "${quality.emoji} ${SleepHelper.formatDuration(record.durationMinutes)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.ExtraBold
                )
                val sourceTag = when {
                    record.isFromWatch() -> stringResource(R.string.sleep_source_watch)
                    record.isHealthConnect() -> stringResource(R.string.sleep_source_hc)
                    record.isAutoDetected() -> stringResource(R.string.sleep_source_auto)
                    else -> null
                }
                Text(
                    text = if (sourceTag != null) "${quality.localizedLabel()} · $sourceTag" else quality.localizedLabel(),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
    onUpdateSleepWindow: (startMinutes: Int, endMinutes: Int) -> Unit = { _, _ -> },
    healthConnectAvailability: HealthConnectAvailability = HealthConnectAvailability.UNAVAILABLE,
    healthConnectGranted: Boolean = false,
    healthConnectSyncing: Boolean = false,
    onRefreshHealthConnectStatus: () -> Unit = {},
    onSyncHealthConnect: () -> Unit = {},
    nightReminderEnabled: Boolean = true,
    onToggleNightReminder: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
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

    val hcPermissionLauncher = rememberLauncherForActivityResult(
        contract = HealthConnectSleepReader.requestPermissionsContract()
    ) { granted ->
        onRefreshHealthConnectStatus()
        if (granted.containsAll(HealthConnectSleepReader.requiredPermissions)) {
            onSyncHealthConnect()
        }
    }

    LaunchedEffect(Unit) {
        onRefreshHealthConnectStatus()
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
        // 1. Primary source: Health Connect + Watch sync card
        AmorGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("health_connect_sleep_card"),
            shape = amorCardShape()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (healthConnectGranted) Icons.Default.CheckCircle else Icons.Default.Watch,
                        contentDescription = stringResource(R.string.sleep_hc_card_title),
                        tint = if (healthConnectGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.sleep_hc_card_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                healthConnectAvailability == HealthConnectAvailability.AVAILABLE && healthConnectGranted ->
                                    stringResource(R.string.sleep_hc_status_connected)
                                healthConnectAvailability == HealthConnectAvailability.AVAILABLE ->
                                    stringResource(R.string.sleep_hc_status_needs_permission)
                                healthConnectAvailability == HealthConnectAvailability.UPDATE_REQUIRED ->
                                    stringResource(R.string.sleep_hc_status_update_required)
                                else ->
                                    stringResource(R.string.sleep_hc_status_unavailable)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                when {
                    healthConnectAvailability == HealthConnectAvailability.AVAILABLE && healthConnectGranted -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.TAP)
                                    onSyncHealthConnect()
                                },
                                enabled = !healthConnectSyncing,
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("health_connect_sync_button")
                            ) {
                                if (healthConnectSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.sleep_hc_btn_syncing), fontFamily = AmorMetaSnasmFont)
                                } else {
                                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.sleep_hc_btn_sync), fontFamily = AmorMetaSnasmFont)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    playSound(AppSoundEffect.CARD_OPEN)
                                    runCatching {
                                        context.startActivity(HealthConnectSleepReader.buildManagePermissionsIntent(context))
                                    }
                                },
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("health_connect_manage_button")
                            ) {
                                Text(stringResource(R.string.sleep_hc_btn_manage), fontFamily = AmorMetaSnasmFont)
                            }
                        }
                    }

                    healthConnectAvailability == HealthConnectAvailability.AVAILABLE -> {
                        Button(
                            onClick = {
                                playSound(AppSoundEffect.CARD_OPEN)
                                runCatching {
                                    hcPermissionLauncher.launch(HealthConnectSleepReader.requiredPermissions)
                                }.onFailure {
                                    runCatching {
                                        context.startActivity(HealthConnectSleepReader.buildManagePermissionsIntent(context))
                                    }
                                }
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("health_connect_connect_button")
                        ) {
                            Icon(Icons.Default.Bedtime, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.sleep_hc_btn_connect), fontFamily = AmorMetaSnasmFont)
                        }
                    }

                    healthConnectAvailability == HealthConnectAvailability.UPDATE_REQUIRED -> {
                        OutlinedButton(
                            onClick = {
                                playSound(AppSoundEffect.OPEN_LINK)
                                runCatching {
                                    context.startActivity(HealthConnectSleepReader.buildInstallOrUpdateIntent(context))
                                }.onFailure {
                                    runCatching {
                                        context.startActivity(Intent(context, com.example.amordiario.PermissionsRationaleActivity::class.java))
                                    }
                                }
                            },
                            shape = amorControlShape(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("health_connect_install_button")
                        ) {
                            Text(stringResource(R.string.sleep_hc_btn_install), fontFamily = AmorMetaSnasmFont)
                        }
                    }
                }
            }
        }

        // 2. Fallback automatic sleep tracker by inactivity & timestamps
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
                            text = stringResource(R.string.sleep_auto_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.sleep_auto_desc),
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
                            label = stringResource(R.string.sleep_auto_window_start),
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
                            label = stringResource(R.string.sleep_auto_window_end),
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
                            text = stringResource(R.string.sleep_auto_last_detected_fmt, autoSleepState.lastDetectedSummary),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                val windDownPreview = remember(
                    autoSleepState.windowStartMinutes,
                    autoSleepState.windowCustomized,
                    autoSleepState.recentActivityMillis,
                    nightReminderEnabled,
                    sleepLogs,
                    currentUserId,
                    healthConnectGranted
                ) {
                    com.example.amordiario.data.WeeklyRhythmLogic.evaluateNightWindDown(
                        nowMillis = System.currentTimeMillis(),
                        windowStartMinutes = autoSleepState.windowStartMinutes,
                        nightReminderEnabled = nightReminderEnabled,
                        sleepLogs = sleepLogs,
                        currentUserId = currentUserId,
                        healthConnectGranted = healthConnectGranted,
                        recentActivityMillis = autoSleepState.recentActivityMillis,
                        windowCustomized = autoSleepState.windowCustomized
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.sleep_night_toggle_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = AmorDisplayLetterFont,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(
                                        R.string.sleep_night_toggle_desc_fmt,
                                        windDownPreview.bedtimeLabel
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = nightReminderEnabled,
                                onCheckedChange = { enabled ->
                                    playSound(AppSoundEffect.SWITCH_TOGGLE)
                                    onToggleNightReminder(enabled)
                                },
                                modifier = Modifier.testTag("sleep_night_reminder_switch")
                            )
                        }

                        Text(
                            text = when (windDownPreview.mode) {
                                com.example.amordiario.data.NightReminderMode.ACTIVE_WIND_DOWN ->
                                    stringResource(R.string.sleep_night_status_active)
                                com.example.amordiario.data.NightReminderMode.DAYTIME_STANDBY ->
                                    stringResource(R.string.sleep_night_status_standby)
                                com.example.amordiario.data.NightReminderMode.DISABLED ->
                                    stringResource(R.string.sleep_night_status_off)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (!healthConnectGranted || healthConnectAvailability != HealthConnectAvailability.AVAILABLE) {
                            Text(
                                text = stringResource(R.string.sleep_night_fallback_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3. Manual adjustment / logging card
        AmorGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = amorCardShape()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.sleep_log_header_fmt, todayKey),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.sleep_log_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val napLabel = stringResource(R.string.sleep_preset_nap)
                    listOf(
                        napLabel to (14 * 60 to 15 * 60 + 30),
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
                        title = stringResource(R.string.sleep_bedtime_label),
                        minutesOfDay = bedMinutes,
                        onAdjust = { delta -> bedMinutes = (bedMinutes + delta + 1440) % 1440 },
                        testTagPrefix = "bed_time",
                        modifier = Modifier.weight(1f)
                    )
                    SleepClockStepperCard(
                        title = stringResource(R.string.sleep_waketime_label),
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
                                text = "${SleepHelper.formatDuration(durationMinutes)} · ${quality.localizedLabel()}",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = quality.localizedMessage(),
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
                    label = { Text(stringResource(R.string.sleep_note_label)) },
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
                    Text(stringResource(R.string.sleep_save_btn))
                }
            }
        }

        // 4. Recent sleep logs (Both users)
        AmorGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = amorCardShape()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.sleep_recent_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (sleepLogs.isEmpty()) {
                    Text(
                        text = stringResource(R.string.sleep_recent_empty),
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
                                        val modeTag = when {
                                            item.isFromWatch() -> stringResource(R.string.sleep_source_watch)
                                            item.isHealthConnect() -> stringResource(R.string.sleep_source_hc)
                                            item.isAutoDetected() -> stringResource(R.string.sleep_source_auto)
                                            else -> stringResource(R.string.sleep_source_manual)
                                        }
                                        Text(
                                            text = "${item.dayKey} · ${SleepHelper.formatClockMinutes(item.bedTimeMinutes)} → ${SleepHelper.formatClockMinutes(item.wakeTimeMinutes)} (${itemQuality.localizedLabel()} · $modeTag)",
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
                                                contentDescription = stringResource(R.string.sleep_delete_desc)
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
                    contentPadding = PaddingValues(horizontal = 10.dp)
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
                    contentPadding = PaddingValues(horizontal = 10.dp)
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
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("-1h", fontFamily = AmorMetaSnasmFont)
                }
                OutlinedButton(
                    onClick = { onStepHours(1) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("${testTagPrefix}_plus"),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("+1h", fontFamily = AmorMetaSnasmFont)
                }
            }
        }
    }
}
