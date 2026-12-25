package com.example.amordiario.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.NightReminderMode
import com.example.amordiario.data.NightWindDownState
import com.example.amordiario.data.SleepHelper
import com.example.amordiario.data.WeeklyGoalSummary
import com.example.amordiario.data.WeeklyMomentsRecap
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect

@Composable
fun WeeklyGoalBannerCard(
    goal: WeeklyGoalSummary,
    myName: String,
    partnerName: String,
    activeDaysCount: Int,
    onOpenRecap: () -> Unit,
    onOpenCapsules: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val playSound = rememberPlaySound()

    AmorGlassCard(
        shape = amorCardShape(),
        containerColor = if (goal.isCompleted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_goal_banner_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (goal.isCompleted) Icons.Default.Verified else Icons.Default.AutoAwesome,
                        contentDescription = stringResource(R.string.weekly_goal_card_title),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.weekly_goal_card_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(
                                R.string.weekly_goal_breakdown_fmt,
                                goal.questionsPoints,
                                goal.gamesAndDynamicsPoints
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = stringResource(
                            R.string.weekly_goal_progress_fmt,
                            goal.totalProgress,
                            goal.weeklyTarget
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { goal.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            if (goal.isCompleted) {
                Text(
                    text = stringResource(R.string.weekly_goal_completed_badge),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            R.string.weekly_goal_contribs_fmt,
                            myName,
                            goal.myContributions,
                            partnerName,
                            goal.partnerContributions
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AmorMetaSnasmFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.weekly_recap_subtitle_fmt, stringResource(R.string.weekly_label_this_week), activeDaysCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (onOpenCapsules != null) {
                        IconButton(
                            onClick = {
                                playSound(AppSoundEffect.CARD_OPEN)
                                onOpenCapsules()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("weekly_goal_capsules_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassBottom,
                                contentDescription = stringResource(R.string.weekly_goal_capsule_btn_desc),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            playSound(AppSoundEffect.CARD_OPEN)
                            onOpenRecap()
                        },
                        shape = amorControlShape(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("weekly_goal_recap_button")
                    ) {
                        Text(
                            text = stringResource(R.string.weekly_goal_recap_btn),
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NightWindDownBannerCard(
    windDownState: NightWindDownState,
    onOpenSleepLogger: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (windDownState.mode != NightReminderMode.ACTIVE_WIND_DOWN) return
    val playSound = rememberPlaySound()

    AmorGlassCard(
        shape = amorCardShape(),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.58f),
        modifier = modifier
            .fillMaxWidth()
            .testTag("night_wind_down_banner_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bedtime,
                        contentDescription = stringResource(R.string.sleep_night_banner_title),
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.sleep_night_banner_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (windDownState.minutesUntilBedtime > 0) {
                                stringResource(
                                    R.string.sleep_night_banner_soon_fmt,
                                    windDownState.bedtimeLabel,
                                    windDownState.minutesUntilBedtime
                                )
                            } else {
                                stringResource(
                                    R.string.sleep_night_banner_now_fmt,
                                    windDownState.bedtimeLabel
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorReadableBodyFont,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = {
                        playSound(AppSoundEffect.CARD_OPEN)
                        onOpenSleepLogger()
                    },
                    shape = amorControlShape(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("night_wind_down_log_btn")
                ) {
                    Text(
                        text = stringResource(R.string.sleep_night_log_btn),
                        fontFamily = AmorMetaSnasmFont,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            val latestMins = windDownState.latestSleepDurationMinutes
            if (!windDownState.hasSleepDataPermission && !windDownState.hasRecentSleepLog) {
                Text(
                    text = stringResource(R.string.sleep_night_fallback_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (latestMins != null) {
                Text(
                    text = stringResource(
                        R.string.sleep_night_latest_fmt,
                        SleepHelper.formatDuration(latestMins)
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun WeeklyMomentsRecapDialog(
    recap: WeeklyMomentsRecap,
    myName: String,
    partnerName: String,
    onOpenCapsules: () -> Unit,
    onDismiss: () -> Unit
) {
    val playSound = rememberPlaySound()

    AlertDialog(
        onDismissRequest = {
            playSound(AppSoundEffect.TAP)
            onDismiss()
        },
        shape = amorCardShape(),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.weekly_recap_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = stringResource(
                        R.string.weekly_recap_subtitle_fmt,
                        stringResource(R.string.weekly_label_this_week),
                        recap.activeDaysCount
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = amorSubcardShape(),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.weekly_goal_card_title),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(
                                    R.string.weekly_goal_progress_fmt,
                                    recap.weeklyGoal.totalProgress,
                                    recap.weeklyGoal.weeklyTarget
                                ),
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { recap.weeklyGoal.progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Text(
                            text = stringResource(R.string.weekly_recap_streak_fmt, recap.sharedStreakDays),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = stringResource(
                                R.string.weekly_goal_contribs_fmt,
                                myName,
                                recap.weeklyGoal.myContributions,
                                partnerName,
                                recap.weeklyGoal.partnerContributions
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecapStatTile(
                        emoji = "💬",
                        value = "${recap.questionsAnsweredCount}",
                        label = stringResource(R.string.weekly_recap_stat_questions),
                        subLabel = stringResource(R.string.weekly_recap_stat_wildcards_fmt, recap.wildcardAnsweredCount),
                        modifier = Modifier.weight(1f)
                    )
                    RecapStatTile(
                        emoji = "💎",
                        value = "${recap.gamesAndDynamicsCount}",
                        label = stringResource(R.string.weekly_recap_stat_games),
                        subLabel = stringResource(R.string.weekly_recap_stat_3d_fmt, recap.game3dScoreCombined),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecapStatTile(
                        emoji = "💌",
                        value = "${recap.memoriesAndLettersCount}",
                        label = stringResource(R.string.weekly_recap_stat_memories),
                        subLabel = null,
                        modifier = Modifier.weight(1f)
                    )
                    RecapStatTile(
                        emoji = "🌙",
                        value = "${recap.sleepNightsCount}",
                        label = stringResource(R.string.weekly_recap_stat_sleep),
                        subLabel = null,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    shape = amorSubcardShape(),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.weekly_recap_stat_capsules_fmt,
                                recap.unlockedCapsulesCount,
                                recap.pendingTimedCapsulesCount
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(
                                R.string.weekly_recap_stat_moods_fmt,
                                recap.moodsSharedCount
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.weekly_recap_highlights_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )

                if (recap.highlights.isEmpty()) {
                    Text(
                        text = stringResource(R.string.weekly_recap_highlights_empty),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = AmorReadableBodyFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        recap.highlights.forEach { hl ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = amorCardBorder(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(hl.emoji, fontSize = 18.sp)
                                    Text(
                                        text = hl.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    playSound(AppSoundEffect.CARD_OPEN)
                    onDismiss()
                    onOpenCapsules()
                },
                shape = amorControlShape(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("weekly_recap_open_capsules_button")
            ) {
                Text(stringResource(R.string.weekly_recap_open_capsules), maxLines = 1)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    playSound(AppSoundEffect.TAP)
                    onDismiss()
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("weekly_recap_close_button")
            ) {
                Text(stringResource(R.string.varka_dialog_close))
            }
        }
    )
}

@Composable
private fun RecapStatTile(
    emoji: String,
    value: String,
    label: String,
    subLabel: String?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = amorSubcardShape(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
        border = amorCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(emoji, fontSize = 18.sp)
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subLabel.isNullOrBlank()) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
