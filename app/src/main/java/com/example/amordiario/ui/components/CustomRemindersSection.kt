package com.example.amordiario.ui.components

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.amordiario.data.CalendarDateHelper
import com.example.amordiario.data.CustomRemindersConfig
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import java.util.Locale

private val ANNIVERSARY_LEAD_OPTIONS = listOf(
    0 to "El mismo día",
    1 to "1 día antes",
    3 to "3 días antes",
    7 to "7 días antes",
    14 to "14 días antes",
    30 to "30 días antes"
)

private fun formatClock(hour: Int, minute: Int): String =
    String.format(Locale.getDefault(), "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomRemindersSection(
    config: CustomRemindersConfig,
    anniversaryMillis: Long,
    partnerDisplayName: String,
    onEnsureNotificationPermission: () -> Boolean,
    onSaveConfig: (CustomRemindersConfig) -> Unit,
    onTestDailyReminder: (CustomRemindersConfig) -> Unit,
    onTestAnniversaryReminder: (CustomRemindersConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var dailyEnabled by remember(config.dailyEnabled) { mutableStateOf(config.dailyEnabled) }
    var dailyHour by remember(config.dailyHour) { mutableIntStateOf(config.dailyHour) }
    var dailyMinute by remember(config.dailyMinute) { mutableIntStateOf(config.dailyMinute) }
    var dailyTitle by remember(config.dailyTitle) { mutableStateOf(config.dailyTitle) }
    var dailyMessage by remember(config.dailyMessage) { mutableStateOf(config.dailyMessage) }

    var annivEnabled by remember(config.anniversaryEnabled) { mutableStateOf(config.anniversaryEnabled) }
    var annivDaysBefore by remember(config.anniversaryDaysBefore) { mutableIntStateOf(config.anniversaryDaysBefore) }
    var annivHour by remember(config.anniversaryHour) { mutableIntStateOf(config.anniversaryHour) }
    var annivMinute by remember(config.anniversaryMinute) { mutableIntStateOf(config.anniversaryMinute) }
    var annivMessage by remember(config.anniversaryMessage) { mutableStateOf(config.anniversaryMessage) }

    fun currentDraft() = config.copy(
        dailyEnabled = dailyEnabled,
        dailyHour = dailyHour,
        dailyMinute = dailyMinute,
        dailyTitle = dailyTitle,
        dailyMessage = dailyMessage,
        anniversaryEnabled = annivEnabled,
        anniversaryDaysBefore = annivDaysBefore,
        anniversaryHour = annivHour,
        anniversaryMinute = annivMinute,
        anniversaryMessage = annivMessage,
        anniversaryDateMillis = if (anniversaryMillis > 0L) anniversaryMillis else config.anniversaryDateMillis,
        partnerDisplayName = partnerDisplayName.ifBlank { config.partnerDisplayName }
    )

    val annivCountdown = remember(anniversaryMillis) {
        if (anniversaryMillis > 0L) CalendarDateHelper.computeAnniversaryCountdown(anniversaryMillis) else null
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Custom Daily Message Card
        Card(
            shape = amorSubcardShape(),
            colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
            border = amorCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            imageVector = Icons.Default.Message,
                            contentDescription = "Mensaje diario personalizado",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Mensaje diario personalizado",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (dailyEnabled) "Programado a las ${formatClock(dailyHour, dailyMinute)}" else "Desactivado",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = dailyEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && !onEnsureNotificationPermission()) {
                                return@Switch
                            }
                            dailyEnabled = enabled
                            onSaveConfig(currentDraft().copy(dailyEnabled = enabled))
                        },
                        modifier = Modifier.testTag("custom_daily_switch")
                    )
                }

                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, min ->
                                dailyHour = hourOfDay
                                dailyMinute = min
                            },
                            dailyHour,
                            dailyMinute,
                            true
                        ).show()
                    },
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("custom_daily_time_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hora del mensaje: ${formatClock(dailyHour, dailyMinute)}")
                }

                OutlinedTextField(
                    value = dailyTitle,
                    onValueChange = { if (it.length <= 80) dailyTitle = it },
                    label = { Text("Título opcional") },
                    placeholder = { Text("💌 Mensaje diario · Amor Diario") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_daily_title_input")
                )

                OutlinedTextField(
                    value = dailyMessage,
                    onValueChange = { if (it.length <= 240) dailyMessage = it },
                    label = { Text("Mensaje diario personalizado") },
                    placeholder = { Text("Buenos días, {nombre}. ¡Ya van {dias} días juntos! 💖") },
                    minLines = 2,
                    maxLines = 4,
                    supportingText = {
                        Text("Variables: {nombre}, {dias}. Si queda vacío, rota frases románticas.")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_daily_message_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (onEnsureNotificationPermission()) {
                                onTestDailyReminder(currentDraft())
                            }
                        },
                        shape = amorControlShape(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("custom_daily_test_button")
                    ) {
                        Text("Probar", fontFamily = AmorMetaSnasmFont, maxLines = 1)
                    }
                    Button(
                        onClick = { onSaveConfig(currentDraft()) },
                        shape = amorControlShape(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("custom_daily_save_button")
                    ) {
                        Text("Guardar", fontFamily = AmorMetaSnasmFont, maxLines = 1)
                    }
                }
            }
        }

        // 2. Anniversary Reminder Card
        Card(
            shape = amorSubcardShape(),
            colors = amorCardColors(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)),
            border = amorCardBorder()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            imageVector = Icons.Default.Cake,
                            contentDescription = "Recordatorio de aniversario",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Recordatorio de aniversario",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = when {
                                    !annivEnabled -> "Desactivado"
                                    annivCountdown?.isToday == true -> "¡Hoy es su aniversario #${annivCountdown.upcomingYearNumber}! 🎉"
                                    annivCountdown != null -> "Faltan ${annivCountdown.daysRemaining} días · Aviso a las ${formatClock(annivHour, annivMinute)}"
                                    else -> "Aviso a las ${formatClock(annivHour, annivMinute)} (configura tu fecha)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = annivEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && !onEnsureNotificationPermission()) {
                                return@Switch
                            }
                            annivEnabled = enabled
                            onSaveConfig(currentDraft().copy(anniversaryEnabled = enabled))
                        },
                        modifier = Modifier.testTag("custom_anniversary_switch")
                    )
                }

                Text(
                    text = "Avisar con anticipación (además del mismo día):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ANNIVERSARY_LEAD_OPTIONS.forEach { (days, label) ->
                        FilterChip(
                            selected = annivDaysBefore == days,
                            onClick = { annivDaysBefore = days },
                            label = { Text(label) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("anniv_days_chip_$days")
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, min ->
                                annivHour = hourOfDay
                                annivMinute = min
                            },
                            annivHour,
                            annivMinute,
                            true
                        ).show()
                    },
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("custom_anniversary_time_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hora del recordatorio: ${formatClock(annivHour, annivMinute)}")
                }

                OutlinedTextField(
                    value = annivMessage,
                    onValueChange = { if (it.length <= 240) annivMessage = it },
                    label = { Text("Mensaje personalizado") },
                    placeholder = { Text("En {faltan} días cumplimos {años} año(s) juntos, {nombre} 💖") },
                    minLines = 2,
                    maxLines = 4,
                    supportingText = {
                        Text("Variables: {nombre}, {dias}, {faltan}, {años}.")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_anniversary_message_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (onEnsureNotificationPermission()) {
                                onTestAnniversaryReminder(currentDraft())
                            }
                        },
                        shape = amorControlShape(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("custom_anniversary_test_button")
                    ) {
                        Text("Probar", fontFamily = AmorMetaSnasmFont, maxLines = 1)
                    }
                    Button(
                        onClick = { onSaveConfig(currentDraft()) },
                        shape = amorControlShape(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("custom_anniversary_save_button")
                    ) {
                        Text("Guardar", fontFamily = AmorMetaSnasmFont, maxLines = 1)
                    }
                }
            }
        }
    }
}
