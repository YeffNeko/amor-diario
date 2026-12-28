package com.example.amordiario.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.SurpriseEnvelopeLogic
import com.example.amordiario.data.SurpriseEnvelopeTheme
import com.example.amordiario.data.SurpriseOccasionType
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SurpriseEnvelopesSection(
    currentUserId: String,
    partnerName: String,
    savedMemories: List<CoupleMemoryDoc>,
    onSealEnvelope: (
        title: String,
        body: String,
        theme: SurpriseEnvelopeTheme,
        occasion: SurpriseOccasionType,
        hideDateHint: Boolean
    ) -> Unit,
    onOpenEnvelope: (CoupleMemoryDoc) -> Unit,
    onDeleteEnvelope: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playSound = rememberPlaySound()
    val isDark = isDarkSurface()
    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val dateFmt = remember(activeLocale) { SimpleDateFormat("dd MMM yyyy", activeLocale) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var selectedTheme by remember { mutableStateOf(SurpriseEnvelopeTheme.ROSE_GOLD) }
    var selectedOccasion by remember { mutableStateOf(SurpriseOccasionType.MYSTERY_DAY) }
    var hideDateHint by remember { mutableStateOf(true) }

    val envelopes = remember(savedMemories) {
        savedMemories
            .filter { SurpriseEnvelopeLogic.isSurpriseEnvelope(it) }
            .sortedWith(
                compareBy<CoupleMemoryDoc> { mem ->
                    when {
                        SurpriseEnvelopeLogic.isUnlocked(mem, nowMillis) && !SurpriseEnvelopeLogic.isOpened(mem) -> 0
                        !SurpriseEnvelopeLogic.isUnlocked(mem, nowMillis) -> 1
                        else -> 2
                    }
                }.thenBy { it.eventTimestamp ?: Long.MAX_VALUE }
            )
    }

    val readyCount = remember(envelopes, nowMillis) {
        envelopes.count { SurpriseEnvelopeLogic.isUnlocked(it, nowMillis) && !SurpriseEnvelopeLogic.isOpened(it) }
    }
    val sealedCount = remember(envelopes, nowMillis) {
        envelopes.count { !SurpriseEnvelopeLogic.isUnlocked(it, nowMillis) }
    }
    val openedCount = remember(envelopes) {
        envelopes.count { SurpriseEnvelopeLogic.isOpened(it) }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Hero summary header
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = amorCardColors(MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.72f)),
            border = amorCardBorder(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (readyCount > 0) Icons.Default.Drafts else Icons.Default.Mail,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.envelopes_hero_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = stringResource(R.string.envelopes_hero_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = AmorReadableBodyFont
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EnvelopeStatPill(
                        label = stringResource(R.string.envelopes_stat_sealed),
                        count = sealedCount,
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    EnvelopeStatPill(
                        label = stringResource(R.string.envelopes_stat_ready),
                        count = readyCount,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    EnvelopeStatPill(
                        label = stringResource(R.string.envelopes_stat_opened),
                        count = openedCount,
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Composer Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.92f else 0.96f)),
            border = amorCardBorder(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.envelopes_composer_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text(stringResource(R.string.envelopes_title_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("envelope_title_input")
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(2500) },
                    label = { Text(stringResource(R.string.envelopes_body_label, partnerName)) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("envelope_body_input")
                )

                Text(
                    text = stringResource(R.string.envelopes_occasion_label),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SurpriseOccasionType.entries.forEach { occ ->
                        FilterChip(
                            selected = selectedOccasion == occ,
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                selectedOccasion = occ
                            },
                            label = {
                                Text(
                                    text = "${occ.emoji} ${occasionLabel(occ)}",
                                    fontFamily = AmorMetaSnasmFont,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("envelope_occasion_${occ.key}")
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.envelopes_seal_color_label),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SurpriseEnvelopeTheme.entries.forEach { theme ->
                        val isSelected = selectedTheme == theme
                        val sealColor = Color(theme.waxHex)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(sealColor.copy(alpha = if (isSelected) 0.24f else 0.10f))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) sealColor else sealColor.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    playSound(AppSoundEffect.TAP)
                                    selectedTheme = theme
                                }
                                .testTag("envelope_theme_${theme.key}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(sealColor)
                            ) {
                                Text(theme.emoji, fontSize = 14.sp)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (hideDateHint) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.envelopes_hide_date_toggle),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorReadableBodyFont
                        )
                    }
                    Switch(
                        checked = hideDateHint,
                        onCheckedChange = {
                            playSound(AppSoundEffect.TAP)
                            hideDateHint = it
                        },
                        modifier = Modifier.testTag("envelope_hide_date_switch")
                    )
                }

                val bodyRequiredText = stringResource(R.string.envelopes_body_required)
                Button(
                    onClick = {
                        if (body.isBlank()) {
                            playSound(AppSoundEffect.ALERT)
                            Toast.makeText(context, bodyRequiredText, Toast.LENGTH_SHORT).show()
                        } else {
                            playSound(AppSoundEffect.SUCCESS)
                            onSealEnvelope(
                                title.trim(),
                                body.trim(),
                                selectedTheme,
                                selectedOccasion,
                                hideDateHint
                            )
                            title = ""
                            body = ""
                        }
                    },
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("envelope_seal_button")
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.envelopes_seal_btn),
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Envelopes list
        if (envelopes.isEmpty()) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                border = amorCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("💌", fontSize = 36.sp)
                    Text(
                        text = stringResource(R.string.envelopes_empty_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.envelopes_empty_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        fontFamily = AmorReadableBodyFont
                    )
                }
            }
        } else {
            envelopes.forEach { envelope ->
                SurpriseEnvelopeCard(
                    envelope = envelope,
                    isAuthor = envelope.authorUid == currentUserId,
                    partnerName = partnerName,
                    nowMillis = nowMillis,
                    isDark = isDark,
                    dateFmt = dateFmt,
                    onOpen = {
                        playSound(AppSoundEffect.CARD_OPEN)
                        onOpenEnvelope(envelope)
                    },
                    onLockedTap = {
                        playSound(AppSoundEffect.ALERT)
                        Toast.makeText(
                            context,
                            context.getString(R.string.envelopes_locked_toast),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onDelete = {
                        playSound(AppSoundEffect.TAP)
                        onDeleteEnvelope(envelope.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun EnvelopeStatPill(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = AmorMetaSnasmFont,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SurpriseEnvelopeCard(
    envelope: CoupleMemoryDoc,
    isAuthor: Boolean,
    partnerName: String,
    nowMillis: Long,
    isDark: Boolean,
    dateFmt: SimpleDateFormat,
    onOpen: () -> Unit,
    onLockedTap: () -> Unit,
    onDelete: () -> Unit
) {
    val meta = remember(envelope.category) { SurpriseEnvelopeLogic.parseCategory(envelope.category) }
    val isOpened = SurpriseEnvelopeLogic.isOpened(envelope)
    val isUnlocked = SurpriseEnvelopeLogic.isUnlocked(envelope, nowMillis)
    val daysLeft = SurpriseEnvelopeLogic.remainingDays(envelope, nowMillis)
    val waxColor = Color(meta.theme.waxHex)
    val paperColor = Color(if (isDark) meta.theme.paperDarkHex else meta.theme.paperLightHex)
    val textColor = if (isDark) Color(0xFFF8FAFC) else Color(0xFF231620)
    val subTextColor = if (isDark) Color(0xFFCBD5E1) else Color(0xFF5A4350)

    val unlockMs = SurpriseEnvelopeLogic.unlockMillis(envelope)
    val showExactDate = !meta.hideDateHint || isUnlocked

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = paperColor,
        tonalElevation = if (isUnlocked && !isOpened) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isUnlocked && !isOpened) 2.dp else 1.2.dp,
                color = waxColor.copy(alpha = if (isUnlocked && !isOpened) 0.90f else 0.42f),
                shape = RoundedCornerShape(22.dp)
            )
            .clip(RoundedCornerShape(22.dp))
            .clickable {
                if (isUnlocked) onOpen() else onLockedTap()
            }
            .testTag("envelope_card_${envelope.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Envelope flap graphic header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val flapColor = waxColor.copy(alpha = if (isOpened) 0.14f else 0.22f)
                    val flapPath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w / 2f, if (isOpened) h * 0.34f else h * 0.88f)
                        close()
                    }
                    drawPath(flapPath, color = flapColor)
                    val creasePath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w / 2f, if (isOpened) h * 0.34f else h * 0.88f)
                        lineTo(w, 0f)
                    }
                    drawPath(
                        creasePath,
                        color = waxColor.copy(alpha = 0.50f),
                        style = Stroke(width = 3f, cap = StrokeCap.Round)
                    )
                    if (!isOpened) {
                        drawLine(
                            color = waxColor.copy(alpha = 0.16f),
                            start = Offset(0f, h),
                            end = Offset(w * 0.42f, h * 0.58f),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = waxColor.copy(alpha = 0.16f),
                            start = Offset(w, h),
                            end = Offset(w * 0.58f, h * 0.58f),
                            strokeWidth = 2f
                        )
                    }
                }

                // Centered wax seal badge
                Surface(
                    shape = CircleShape,
                    color = if (isUnlocked) waxColor else waxColor.copy(alpha = 0.88f),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(42.dp)
                        .align(Alignment.Center)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isOpened) {
                            Icon(
                                imageVector = Icons.Default.MarkEmailRead,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (isUnlocked) {
                            Text("✨", fontSize = 18.sp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (isAuthor) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag("delete_envelope_${envelope.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.envelopes_delete_desc),
                            tint = subTextColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${meta.occasion.emoji} ${occasionLabel(meta.occasion)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold,
                        color = waxColor
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = waxColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = when {
                                isOpened -> stringResource(R.string.envelopes_badge_opened)
                                isUnlocked -> stringResource(R.string.envelopes_badge_ready)
                                meta.hideDateHint -> stringResource(R.string.envelopes_badge_mystery)
                                else -> stringResource(R.string.envelopes_badge_days_left, daysLeft)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            color = waxColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = envelope.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )

                Text(
                    text = when {
                        isAuthor -> stringResource(R.string.envelopes_author_tag, partnerName)
                        else -> stringResource(R.string.envelopes_recipient_tag, partnerName)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = subTextColor,
                    fontFamily = AmorMetaSnasmFont
                )

                if (!isUnlocked) {
                    val lockedText = if (showExactDate && unlockMs != null) {
                        stringResource(R.string.envelopes_locked_until_fmt, dateFmt.format(Date(unlockMs)))
                    } else {
                        stringResource(R.string.envelopes_locked_mystery_body)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = waxColor.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = waxColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lockedText,
                                style = MaterialTheme.typography.bodySmall,
                                color = subTextColor,
                                fontFamily = AmorReadableBodyFont
                            )
                        }
                    }
                } else if (!isOpened) {
                    Button(
                        onClick = onOpen,
                        shape = amorControlShape(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = waxColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("open_envelope_${envelope.id}")
                    ) {
                        Icon(Icons.Default.Drafts, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.envelopes_open_btn),
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isOpened,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) Color(0x26FFFFFF) else Color(0xCCFFFFFF),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = envelope.body,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = AmorReadableBodyFont,
                                color = textColor,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        val openedMs = envelope.openedAtMillis
                        if (openedMs != null && openedMs > 0L) {
                            Text(
                                text = stringResource(R.string.envelopes_opened_on_fmt, dateFmt.format(Date(openedMs))),
                                style = MaterialTheme.typography.labelSmall,
                                color = subTextColor,
                                fontFamily = AmorMetaSnasmFont
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun occasionLabel(occasion: SurpriseOccasionType): String {
    return when (occasion) {
        SurpriseOccasionType.MYSTERY_DAY -> stringResource(R.string.envelopes_occ_mystery)
        SurpriseOccasionType.WEEKEND_ESCAPE -> stringResource(R.string.envelopes_occ_weekend)
        SurpriseOccasionType.MONTHLY_TWINKLE -> stringResource(R.string.envelopes_occ_monthly)
        SurpriseOccasionType.STELLAR_DATE -> stringResource(R.string.envelopes_occ_stellar)
        SurpriseOccasionType.MILESTONE -> stringResource(R.string.envelopes_occ_milestone)
    }
}
