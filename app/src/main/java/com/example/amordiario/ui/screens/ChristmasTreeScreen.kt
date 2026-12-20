package com.example.amordiario.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.ChristmasGiftItem
import com.example.amordiario.data.ChristmasLightsStyle
import com.example.amordiario.data.ChristmasLogic
import com.example.amordiario.data.ChristmasOrnamentStyle
import com.example.amordiario.data.ChristmasStarStyle
import com.example.amordiario.data.ChristmasTreeConfig
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.GiftCountdown
import com.example.amordiario.data.GiftRibbonColor
import com.example.amordiario.data.GiftWrapColor
import com.example.amordiario.ui.components.AmorGlassCard
import com.example.amordiario.ui.components.SnowfallOverlay
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.components.amorControlShape
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.rememberPlaySound
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChristmasTreeScreen(
    currentUserId: String,
    myName: String,
    partnerName: String,
    memories: List<CoupleMemoryDoc>,
    cachedTreeConfig: ChristmasTreeConfig,
    cachedGifts: List<ChristmasGiftItem>,
    snowEnabled: Boolean,
    quietModeEnabled: Boolean,
    isOnline: Boolean,
    isWideLayout: Boolean = false,
    onSaveTreeConfig: (ChristmasTreeConfig) -> Unit,
    onSendGift: (titleHint: String, letterBody: String, wrapColor: GiftWrapColor, ribbonColor: GiftRibbonColor) -> Unit,
    onOpenGift: (ChristmasGiftItem) -> Boolean,
    onDeleteGift: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val playSound = rememberPlaySound()
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val serverOffset = remember(memories, nowMillis) {
        ChristmasLogic.estimateServerOffsetMillis(memories, nowMillis)
    }
    val effectiveNow = nowMillis + serverOffset
    val seasonUnlockMs = remember(effectiveNow) {
        ChristmasLogic.dec25UnlockMillis(effectiveNow)
    }
    val seasonCountdown = remember(seasonUnlockMs, effectiveNow) {
        ChristmasLogic.computeCountdown(seasonUnlockMs, effectiveNow)
    }

    val treeConfig = remember(memories, cachedTreeConfig) {
        val remote = ChristmasLogic.extractTreeConfig(memories)
        when {
            remote != null && remote.updatedAtMillis >= cachedTreeConfig.updatedAtMillis -> remote
            cachedTreeConfig.updatedAtMillis > 0L -> cachedTreeConfig
            remote != null -> remote
            else -> ChristmasTreeConfig()
        }
    }

    val allGifts = remember(memories, cachedGifts, effectiveNow) {
        val remote = ChristmasLogic.extractGifts(memories, effectiveNow)
        if (remote.isNotEmpty()) {
            val remoteIds = remote.map { it.id }.toSet()
            val pendingLocal = cachedGifts.filter { it.id.startsWith("local_") && it.id !in remoteIds }
            (pendingLocal + remote).sortedWith(
                compareBy<ChristmasGiftItem> { it.isOpened }.thenByDescending { it.createdAtMillis }
            )
        } else {
            cachedGifts
        }
    }
    val (gifts, archivedGifts) = remember(allGifts, effectiveNow) {
        ChristmasLogic.splitCurrentAndArchivedGifts(allGifts, effectiveNow)
    }

    val defaultBaseLabel = remember(myName, partnerName) {
        "$myName & $partnerName"
    }
    val displayBaseMessage = treeConfig.baseMessage.ifBlank { defaultBaseLabel }

    var showCustomizeDialog by remember { mutableStateOf(false) }
    var showSendGiftDialog by remember { mutableStateOf(false) }
    var showArchivedGifts by remember { mutableStateOf(false) }
    var lockedGiftPreview by remember { mutableStateOf<ChristmasGiftItem?>(null) }
    var openedGiftReveal by remember { mutableStateOf<ChristmasGiftItem?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isWideLayout) Modifier.widthIn(max = 760.dp).align(Alignment.TopCenter)
                    else Modifier
                )
                .testTag("christmas_tree_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + Dec 25 Countdown Card
            item(key = "xmas_header") {
                AmorGlassCard(
                    shape = amorCardShape(),
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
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
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFD62839).copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, Color(0xFFFFD166).copy(alpha = 0.6f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Park,
                                        contentDescription = stringResource(R.string.nav_christmas_tree_full),
                                        tint = Color(0xFF1F7A5C),
                                        modifier = Modifier.padding(10.dp).size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.xmas_screen_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = AmorDisplayLetterFont,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.xmas_screen_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (!isOnline) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = amorCardBorder()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudOff,
                                            contentDescription = stringResource(R.string.xmas_offline_badge),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.xmas_offline_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = AmorMetaSnasmFont
                                        )
                                    }
                                }
                            }
                        }

                        // Countdown banner
                        Surface(
                            shape = amorSubcardShape(),
                            color = if (seasonCountdown.isUnlocked) {
                                Color(0xFF1F7A5C).copy(alpha = 0.20f)
                            } else {
                                Color(0xFFD62839).copy(alpha = 0.14f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (seasonCountdown.isUnlocked) Color(0xFF2A9D8F).copy(alpha = 0.55f)
                                else Color(0xFFFFD166).copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (seasonCountdown.isUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (seasonCountdown.isUnlocked) Color(0xFF2A9D8F) else Color(0xFFD62839),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (seasonCountdown.isUnlocked) {
                                            stringResource(R.string.xmas_gifts_unlocked_banner)
                                        } else {
                                            stringResource(R.string.xmas_countdown_label)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (!seasonCountdown.isUnlocked) {
                                    Text(
                                        text = stringResource(
                                            R.string.xmas_countdown_fmt,
                                            seasonCountdown.days,
                                            seasonCountdown.hours,
                                            seasonCountdown.minutes
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFD62839),
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.testTag("xmas_countdown_text")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Tree Stage + Gifts Under the Tree
            item(key = "xmas_tree_stage") {
                AmorGlassCard(
                    shape = amorCardShape(),
                    containerColor = Color(0xFF0E1B2B).copy(alpha = 0.94f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF0B1528),
                                        Color(0xFF13263E),
                                        Color(0xFF1B2B3A)
                                    )
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ChristmasTreeCanvas(
                            config = treeConfig,
                            animateLights = !quietModeEnabled,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(290.dp)
                                .testTag("christmas_tree_canvas")
                        )

                        // Gift boxes placed beneath the tree
                        if (gifts.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                gifts.take(8).forEach { gift ->
                                    val unlocked = ChristmasLogic.isChristmasGiftUnlocked(gift, effectiveNow)
                                    MiniGiftBoxTile(
                                        gift = gift,
                                        isUnlocked = unlocked,
                                        animateReady = unlocked && !gift.isOpened && !quietModeEnabled,
                                        onClick = {
                                            playSound(AppSoundEffect.TAP)
                                            if (unlocked) {
                                                if (onOpenGift(gift)) {
                                                    openedGiftReveal = gift.copy(openedAtMillis = gift.openedAtMillis ?: effectiveNow)
                                                }
                                            } else {
                                                lockedGiftPreview = gift
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // Couple name / message plaque at tree base
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF231812).copy(alpha = 0.88f),
                            border = BorderStroke(1.2.dp, Color(0xFFFFD166).copy(alpha = 0.72f)),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = "✨ $displayBaseMessage ✨",
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFE599),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }

                        // Primary actions
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    playSound(AppSoundEffect.CARD_OPEN)
                                    showCustomizeDialog = true
                                },
                                shape = amorControlShape(),
                                border = BorderStroke(1.dp, Color(0xFFFFD166).copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("xmas_customize_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD166),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.xmas_customize_btn),
                                    color = Color(0xFFFFF4D1),
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.CARD_OPEN)
                                    showSendGiftDialog = true
                                },
                                shape = amorControlShape(),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("xmas_send_gift_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.xmas_send_gift_btn),
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Gifts list header
            item(key = "xmas_gifts_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.xmas_gifts_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.xmas_gifts_count_fmt, gifts.size),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = AmorMetaSnasmFont,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (gifts.isEmpty()) {
                item(key = "xmas_gifts_empty") {
                    AmorGlassCard(shape = amorSubcardShape()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CardGiftcard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = stringResource(R.string.xmas_gifts_empty_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.xmas_gifts_empty_sub),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(gifts, key = { it.id }) { gift ->
                    val unlocked = ChristmasLogic.isChristmasGiftUnlocked(gift, effectiveNow)
                    val countdown = ChristmasLogic.computeCountdown(gift.unlockAtMillis, effectiveNow)
                    val fromLabel = if (gift.authorUid == currentUserId) {
                        stringResource(R.string.xmas_gift_from_you)
                    } else {
                        stringResource(R.string.xmas_gift_from_partner_fmt, partnerName)
                    }
                    ChristmasGiftRowCard(
                        gift = gift,
                        fromLabel = fromLabel,
                        isUnlocked = unlocked,
                        countdown = countdown,
                        canDelete = gift.authorUid == currentUserId,
                        onTap = {
                            playSound(AppSoundEffect.TAP)
                            if (unlocked) {
                                if (onOpenGift(gift)) {
                                    openedGiftReveal = gift.copy(openedAtMillis = gift.openedAtMillis ?: effectiveNow)
                                }
                            } else {
                                lockedGiftPreview = gift
                            }
                        },
                        onDelete = {
                            playSound(AppSoundEffect.TAP)
                            onDeleteGift(gift.id)
                        }
                    )
                }
            }

            if (archivedGifts.isNotEmpty()) {
                item(key = "xmas_archive_toggle") {
                    Surface(
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            showArchivedGifts = !showArchivedGifts
                        },
                        shape = amorSubcardShape(),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = amorCardBorder(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("xmas_archive_toggle")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.xmas_archive_title_fmt, archivedGifts.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = if (showArchivedGifts) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = stringResource(
                                    if (showArchivedGifts) R.string.xmas_archive_hide else R.string.xmas_archive_show
                                ),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (showArchivedGifts) {
                    items(archivedGifts, key = { "arch_${it.id}" }) { gift ->
                        val fromLabel = if (gift.authorUid == currentUserId) {
                            stringResource(R.string.xmas_gift_from_you)
                        } else {
                            stringResource(R.string.xmas_gift_from_partner_fmt, partnerName)
                        }
                        val cd = ChristmasLogic.computeCountdown(gift.unlockAtMillis, effectiveNow)
                        ChristmasGiftRowCard(
                            gift = gift,
                            fromLabel = fromLabel,
                            isUnlocked = true,
                            countdown = cd,
                            canDelete = gift.authorUid == currentUserId,
                            onTap = {
                                playSound(AppSoundEffect.TAP)
                                openedGiftReveal = gift
                            },
                            onDelete = {
                                playSound(AppSoundEffect.TAP)
                                onDeleteGift(gift.id)
                            }
                        )
                    }
                }
            }

            item(key = "xmas_bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
        // Gentle winter snowfall layered non-interactively over the tree stage and cards
        SnowfallOverlay(
            enabled = snowEnabled && !quietModeEnabled,
            flakeCount = 32,
            tintColor = Color.White.copy(alpha = 0.75f)
        )
    }

    if (showCustomizeDialog) {
        CustomizeChristmasTreeDialog(
            initialConfig = treeConfig,
            defaultBaseMessage = defaultBaseLabel,
            onSave = { updated ->
                onSaveTreeConfig(updated)
                showCustomizeDialog = false
            },
            onDismiss = { showCustomizeDialog = false }
        )
    }

    if (showSendGiftDialog) {
        SendChristmasGiftDialog(
            partnerName = partnerName,
            onSend = { hint, body, wrap, ribbon ->
                onSendGift(hint, body, wrap, ribbon)
                showSendGiftDialog = false
            },
            onDismiss = { showSendGiftDialog = false }
        )
    }

    lockedGiftPreview?.let { gift ->
        val cd = ChristmasLogic.computeCountdown(gift.unlockAtMillis, effectiveNow)
        LockedChristmasGiftDialog(
            gift = gift,
            countdown = cd,
            onDismiss = { lockedGiftPreview = null }
        )
    }

    openedGiftReveal?.let { gift ->
        val fromLabel = if (gift.authorUid == currentUserId) {
            stringResource(R.string.xmas_gift_from_you)
        } else {
            stringResource(R.string.xmas_gift_from_partner_fmt, partnerName)
        }
        OpenChristmasGiftDialog(
            gift = gift,
            fromLabel = fromLabel,
            onDismiss = { openedGiftReveal = null }
        )
    }
}

@Composable
private fun ChristmasTreeCanvas(
    config: ChristmasTreeConfig,
    animateLights: Boolean,
    modifier: Modifier = Modifier
) {
    val twinkle = if (animateLights) {
        val transition = rememberInfiniteTransition(label = "tree_lights")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "tree_twinkle"
        )
        value
    } else {
        0.5f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Subtle warm moon glow behind the tree
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(config.starStyle.colorArgb).copy(alpha = 0.24f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.12f),
                radius = h * 0.26f
            ),
            radius = h * 0.26f,
            center = Offset(cx, h * 0.12f)
        )

        // Snow floor drift under tree
        drawOval(
            color = Color(0xFFEBF5FF).copy(alpha = 0.85f),
            topLeft = Offset(cx - w * 0.36f, h * 0.85f),
            size = Size(w * 0.72f, h * 0.13f)
        )
        drawOval(
            color = Color.White.copy(alpha = 0.92f),
            topLeft = Offset(cx - w * 0.26f, h * 0.86f),
            size = Size(w * 0.52f, h * 0.10f)
        )

        // Trunk
        val trunkW = w * 0.085f
        val trunkH = h * 0.14f
        drawRoundRect(
            color = Color(0xFF5D3A22),
            topLeft = Offset(cx - trunkW * 0.5f, h * 0.78f),
            size = Size(trunkW, trunkH),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Layered pine tiers (bottom -> top)
        val tiers = listOf(
            Triple(0.81f, 0.36f, Color(0xFF145A43)),
            Triple(0.67f, 0.30f, Color(0xFF196B50)),
            Triple(0.52f, 0.24f, Color(0xFF1E7E5E)),
            Triple(0.37f, 0.18f, Color(0xFF238F6B))
        )
        tiers.forEachIndexed { idx, (bottomYFrac, halfWFrac, tierColor) ->
            val topYFrac = bottomYFrac - (0.28f - idx * 0.015f)
            val path = Path().apply {
                moveTo(cx, h * topYFrac)
                lineTo(cx - w * halfWFrac, h * bottomYFrac)
                quadraticTo(cx, h * (bottomYFrac + 0.045f), cx + w * halfWFrac, h * bottomYFrac)
                close()
            }
            drawPath(path = path, color = tierColor)
            // Soft snow edge highlight on bottom arc
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * halfWFrac * 0.92f, h * (bottomYFrac - 0.005f))
                    quadraticTo(cx, h * (bottomYFrac + 0.036f), cx + w * halfWFrac * 0.92f, h * (bottomYFrac - 0.005f))
                },
                color = Color.White.copy(alpha = 0.28f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }

        // Curved light garlands
        val lightColors = config.lightsStyle.hexColors.map { Color(it) }
        val garlandRows = listOf(
            Triple(0.33f, 0.11f, 4),
            Triple(0.46f, 0.18f, 6),
            Triple(0.60f, 0.24f, 7),
            Triple(0.73f, 0.31f, 9)
        )
        garlandRows.forEachIndexed { rowIdx, (yFrac, spreadFrac, count) ->
            val y = h * yFrac
            val wire = Path().apply {
                moveTo(cx - w * spreadFrac, y)
                quadraticTo(cx, y + h * 0.055f, cx + w * spreadFrac, y)
            }
            drawPath(
                path = wire,
                color = Color(0xFF1F2D27).copy(alpha = 0.55f),
                style = Stroke(width = 2.5f)
            )
            for (i in 0 until count) {
                val t = if (count <= 1) 0.5f else i.toFloat() / (count - 1).toFloat()
                val bx = (cx - w * spreadFrac) + (w * spreadFrac * 2f) * t
                val by = y + (4f * t * (1f - t)) * (h * 0.055f)
                val baseColor = lightColors[(i + rowIdx) % lightColors.size]
                val pulse = 0.55f + 0.45f * sin(twinkle + i * 0.9f + rowIdx * 1.1f)
                drawCircle(
                    color = baseColor.copy(alpha = 0.26f * pulse),
                    radius = 15f,
                    center = Offset(bx, by)
                )
                drawCircle(
                    color = baseColor.copy(alpha = (0.72f + 0.28f * pulse).coerceIn(0f, 1f)),
                    radius = 6.2f,
                    center = Offset(bx, by)
                )
            }
        }

        // Ornaments / baubles
        val ornPrimary = Color(config.ornamentStyle.primaryArgb)
        val ornSecondary = Color(config.ornamentStyle.secondaryArgb)
        val ornamentOffsets = listOf(
            Offset(-0.08f, 0.39f), Offset(0.09f, 0.42f),
            Offset(-0.15f, 0.54f), Offset(0.00f, 0.51f), Offset(0.16f, 0.56f),
            Offset(-0.21f, 0.69f), Offset(-0.07f, 0.66f), Offset(0.09f, 0.68f), Offset(0.22f, 0.72f),
            Offset(-0.14f, 0.78f), Offset(0.02f, 0.77f), Offset(0.17f, 0.79f)
        )
        ornamentOffsets.forEachIndexed { i, frac ->
            val ox = cx + frac.x * w
            val oy = frac.y * h
            val col = if (i % 2 == 0) ornPrimary else ornSecondary
            val r = if (i % 3 == 0) 9.5f else 8f
            drawCircle(color = col, radius = r, center = Offset(ox, oy))
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = r * 0.30f,
                center = Offset(ox - r * 0.30f, oy - r * 0.30f)
            )
        }

        // Topper star
        drawTreeTopper(
            style = config.starStyle,
            cx = cx,
            cy = h * 0.135f,
            outerRadius = h * 0.068f,
            glowAlpha = 0.25f + 0.18f * ((sin(twinkle) + 1f) * 0.5f)
        )
    }
}

private fun DrawScope.drawTreeTopper(
    style: ChristmasStarStyle,
    cx: Float,
    cy: Float,
    outerRadius: Float,
    glowAlpha: Float
) {
    val color = Color(style.colorArgb)
    drawCircle(
        color = color.copy(alpha = glowAlpha),
        radius = outerRadius * 1.9f,
        center = Offset(cx, cy)
    )
    when (style) {
        ChristmasStarStyle.CLASSIC_GOLD -> {
            val path = Path()
            val inner = outerRadius * 0.44f
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) outerRadius else inner
                val angle = -PI / 2.0 + i * PI / 5.0
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = color)
        }
        ChristmasStarStyle.MOON_CRESCENT -> {
            drawCircle(color = color, radius = outerRadius * 0.85f, center = Offset(cx, cy))
            drawCircle(
                color = Color(0xFF0E1D33),
                radius = outerRadius * 0.68f,
                center = Offset(cx + outerRadius * 0.34f, cy - outerRadius * 0.16f)
            )
        }
        ChristmasStarStyle.DIAMOND_ICE -> {
            val path = Path().apply {
                moveTo(cx, cy - outerRadius)
                lineTo(cx + outerRadius * 0.72f, cy)
                lineTo(cx, cy + outerRadius)
                lineTo(cx - outerRadius * 0.72f, cy)
                close()
            }
            drawPath(path, color = color)
            drawPath(path, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = 2.5f))
        }
        ChristmasStarStyle.LOVE_HEART -> {
            val half = outerRadius * 0.92f
            val path = Path().apply {
                moveTo(cx, cy + half * 0.78f)
                cubicTo(cx - half * 1.25f, cy + half * 0.08f, cx - half * 1.0f, cy - half * 0.88f, cx, cy - half * 0.28f)
                cubicTo(cx + half * 1.0f, cy - half * 0.88f, cx + half * 1.25f, cy + half * 0.08f, cx, cy + half * 0.78f)
                close()
            }
            drawPath(path, color = color)
        }
    }
}

@Composable
private fun MiniGiftBoxTile(
    gift: ChristmasGiftItem,
    isUnlocked: Boolean,
    animateReady: Boolean = false,
    onClick: () -> Unit
) {
    val wrap = Color(gift.wrapColor.boxArgb)
    val wrapDark = Color(gift.wrapColor.darkShadeArgb)
    val ribbon = Color(gift.ribbonColor.ribbonArgb)

    val readyWiggle = if (animateReady) {
        val transition = rememberInfiniteTransition(label = "ready_gift_${gift.id}")
        val angle by transition.animateFloat(
            initialValue = -4.5f,
            targetValue = 4.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ready_gift_angle"
        )
        angle
    } else {
        0f
    }

    val readyScale = if (animateReady) {
        val transition = rememberInfiniteTransition(label = "ready_gift_scale_${gift.id}")
        val sc by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 740, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ready_gift_sc"
        )
        sc
    } else {
        1f
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("xmas_tree_gift_box_${gift.id}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.graphicsLayer {
                rotationZ = readyWiggle
                scaleX = readyScale
                scaleY = readyScale
            }
        ) {
            Canvas(modifier = Modifier.size(48.dp)) {
                val w = size.width
                val h = size.height
                // Box body
                drawRoundRect(
                    color = wrapDark,
                    topLeft = Offset(w * 0.10f, h * 0.34f),
                    size = Size(w * 0.80f, h * 0.60f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Lid
                drawRoundRect(
                    color = wrap,
                    topLeft = Offset(w * 0.05f, h * 0.22f),
                    size = Size(w * 0.90f, h * 0.20f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Vertical ribbon
                drawRect(
                    color = ribbon,
                    topLeft = Offset(w * 0.42f, h * 0.22f),
                    size = Size(w * 0.16f, h * 0.72f)
                )
                // Bow loops
                drawCircle(
                    color = ribbon,
                    radius = w * 0.12f,
                    center = Offset(w * 0.38f, h * 0.18f),
                    style = Stroke(width = 4f)
                )
                drawCircle(
                    color = ribbon,
                    radius = w * 0.12f,
                    center = Offset(w * 0.62f, h * 0.18f),
                    style = Stroke(width = 4f)
                )
            }
            if (!isUnlocked) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F172A).copy(alpha = 0.88f),
                    modifier = Modifier.align(Alignment.BottomEnd).size(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFFFFD166),
                        modifier = Modifier.padding(3.dp)
                    )
                }
            }
        }
        Text(
            text = gift.titleHint,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFF5F8FF),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 68.dp)
        )
    }
}

@Composable
private fun ChristmasGiftRowCard(
    gift: ChristmasGiftItem,
    fromLabel: String,
    isUnlocked: Boolean,
    countdown: GiftCountdown,
    canDelete: Boolean,
    onTap: () -> Unit,
    onDelete: () -> Unit
) {
    val wrap = Color(gift.wrapColor.boxArgb)
    val ribbon = Color(gift.ribbonColor.ribbonArgb)

    AmorGlassCard(
        shape = amorSubcardShape(),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTap)
            .testTag("xmas_gift_row_${gift.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(wrap)
                    .border(2.dp, ribbon, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        gift.isOpened -> Icons.Default.LockOpen
                        isUnlocked -> Icons.Default.CardGiftcard
                        else -> Icons.Default.Lock
                    },
                    contentDescription = null,
                    tint = ribbon,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = gift.titleHint,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = fromLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        gift.isOpened -> stringResource(R.string.xmas_gift_status_opened)
                        isUnlocked -> stringResource(R.string.xmas_gift_status_ready)
                        else -> stringResource(
                            R.string.xmas_gift_status_locked_fmt,
                            countdown.days,
                            countdown.hours,
                            countdown.minutes
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isUnlocked) Color(0xFF1F7A5C) else Color(0xFFD62839)
                )
            }
            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.xmas_gift_delete_desc),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomizeChristmasTreeDialog(
    initialConfig: ChristmasTreeConfig,
    defaultBaseMessage: String,
    onSave: (ChristmasTreeConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val playSound = rememberPlaySound()
    var lights by remember { mutableStateOf(initialConfig.lightsStyle) }
    var ornaments by remember { mutableStateOf(initialConfig.ornamentStyle) }
    var star by remember { mutableStateOf(initialConfig.starStyle) }
    var baseMsg by remember { mutableStateOf(initialConfig.baseMessage.ifBlank { defaultBaseMessage }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = amorCardShape(),
        title = {
            Text(
                text = stringResource(R.string.xmas_customize_title),
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(stringResource(R.string.xmas_customize_lights), fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChristmasLightsStyle.entries.forEach { opt ->
                        val selected = lights == opt
                        Surface(
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                lights = opt
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(opt.hexColors.first()))
                                )
                                Text(lightsLabel(opt), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                Text(stringResource(R.string.xmas_customize_ornaments), fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChristmasOrnamentStyle.entries.forEach { opt ->
                        val selected = ornaments == opt
                        Surface(
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                ornaments = opt
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(opt.primaryArgb))
                                )
                                Text(ornamentLabel(opt), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                Text(stringResource(R.string.xmas_customize_star), fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChristmasStarStyle.entries.forEach { opt ->
                        val selected = star == opt
                        Surface(
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                star = opt
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(opt.colorArgb),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(starLabel(opt), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = baseMsg,
                    onValueChange = { baseMsg = it.take(60) },
                    label = { Text(stringResource(R.string.xmas_customize_base_label)) },
                    placeholder = { Text(defaultBaseMessage) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("xmas_base_message_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ChristmasTreeConfig(
                            lightsStyle = lights,
                            ornamentStyle = ornaments,
                            starStyle = star,
                            baseMessage = baseMsg.trim(),
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp).testTag("xmas_customize_save_btn")
            ) {
                Text(stringResource(R.string.xmas_customize_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.varka_dialog_close))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SendChristmasGiftDialog(
    partnerName: String,
    onSend: (titleHint: String, letterBody: String, wrap: GiftWrapColor, ribbon: GiftRibbonColor) -> Unit,
    onDismiss: () -> Unit
) {
    val playSound = rememberPlaySound()
    var hint by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var wrap by remember { mutableStateOf(GiftWrapColor.CRIMSON) }
    var ribbon by remember { mutableStateOf(GiftRibbonColor.GOLD) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = amorCardShape(),
        title = {
            Text(
                text = stringResource(R.string.xmas_send_gift_title_fmt, partnerName),
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live mini gift box preview
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(64.dp)) {
                        val w = size.width
                        val h = size.height
                        drawRoundRect(
                            color = Color(wrap.darkShadeArgb),
                            topLeft = Offset(w * 0.12f, h * 0.36f),
                            size = Size(w * 0.76f, h * 0.56f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawRoundRect(
                            color = Color(wrap.boxArgb),
                            topLeft = Offset(w * 0.06f, h * 0.24f),
                            size = Size(w * 0.88f, h * 0.18f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawRect(
                            color = Color(ribbon.ribbonArgb),
                            topLeft = Offset(w * 0.42f, h * 0.24f),
                            size = Size(w * 0.16f, h * 0.68f)
                        )
                        drawCircle(
                            color = Color(ribbon.ribbonArgb),
                            radius = w * 0.12f,
                            center = Offset(w * 0.38f, h * 0.19f),
                            style = Stroke(width = 4.5f)
                        )
                        drawCircle(
                            color = Color(ribbon.ribbonArgb),
                            radius = w * 0.12f,
                            center = Offset(w * 0.62f, h * 0.19f),
                            style = Stroke(width = 4.5f)
                        )
                    }
                }

                Text(stringResource(R.string.xmas_gift_lock_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it.take(60) },
                    label = { Text(stringResource(R.string.xmas_gift_hint_label)) },
                    placeholder = { Text(stringResource(R.string.xmas_gift_hint_placeholder)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("xmas_gift_hint_input")
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(2000) },
                    label = { Text(stringResource(R.string.xmas_gift_letter_label)) },
                    placeholder = { Text(stringResource(R.string.xmas_gift_letter_placeholder)) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("xmas_gift_body_input")
                )

                Text(stringResource(R.string.xmas_gift_wrap_label), fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GiftWrapColor.entries.forEach { color ->
                        val selected = wrap == color
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(color.boxArgb))
                                .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.5f), CircleShape)
                                .clickable {
                                    playSound(AppSoundEffect.CHIP_SELECT)
                                    wrap = color
                                }
                        )
                    }
                }

                Text(stringResource(R.string.xmas_gift_ribbon_label), fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GiftRibbonColor.entries.forEach { color ->
                        val selected = ribbon == color
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(color.ribbonArgb))
                                .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.25f), CircleShape)
                                .clickable {
                                    playSound(AppSoundEffect.CHIP_SELECT)
                                    ribbon = color
                                }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSend(hint, body, wrap, ribbon) },
                enabled = body.trim().isNotEmpty(),
                modifier = Modifier.heightIn(min = 48.dp).testTag("xmas_gift_send_confirm")
            ) {
                Text(stringResource(R.string.xmas_send_gift_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.varka_dialog_close))
            }
        }
    )
}

@Composable
private fun LockedChristmasGiftDialog(
    gift: ChristmasGiftItem,
    countdown: GiftCountdown,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = amorCardShape(),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFD62839))
                Text(gift.titleHint, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.xmas_gift_locked_dialog_body),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = AmorReadableBodyFont,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = amorSubcardShape(),
                    color = Color(0xFFD62839).copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color(0xFFFFD166).copy(alpha = 0.7f))
                ) {
                    Text(
                        text = stringResource(
                            R.string.xmas_countdown_fmt,
                            countdown.days,
                            countdown.hours,
                            countdown.minutes
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFD62839),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.varka_dialog_close))
            }
        }
    )
}

private data class GiftSparkleParticle(
    val angleRad: Float,
    val distanceFactor: Float,
    val sizePx: Float,
    val colorIndex: Int
)

@Composable
private fun OpenChristmasGiftDialog(
    gift: ChristmasGiftItem,
    fromLabel: String,
    onDismiss: () -> Unit
) {
    var replayToken by remember(gift.id) { mutableStateOf(0) }
    val shakeAnim = remember(gift.id) { Animatable(0f) }
    val lidProgress = remember(gift.id) { Animatable(0f) }
    val burstProgress = remember(gift.id) { Animatable(0f) }
    val letterProgress = remember(gift.id) { Animatable(0f) }

    val sparkles = remember(gift.id) {
        List(14) { i ->
            val angle = (i.toFloat() / 14f) * (2f * PI.toFloat()) - (PI.toFloat() / 2f)
            GiftSparkleParticle(
                angleRad = angle,
                distanceFactor = 0.72f + (i % 3) * 0.16f,
                sizePx = 5f + (i % 3) * 2.4f,
                colorIndex = i % 3
            )
        }
    }

    LaunchedEffect(gift.id, replayToken) {
        shakeAnim.snapTo(0f)
        lidProgress.snapTo(0f)
        burstProgress.snapTo(0f)
        letterProgress.snapTo(0f)

        // Stage 1: Anticipation wiggle on the gift box
        shakeAnim.animateTo(-7f, tween(80, easing = FastOutSlowInEasing))
        shakeAnim.animateTo(7f, tween(90, easing = FastOutSlowInEasing))
        shakeAnim.animateTo(-4f, tween(80, easing = FastOutSlowInEasing))
        shakeAnim.animateTo(0f, tween(70, easing = FastOutSlowInEasing))

        // Stage 2: Lid pops open with spring + warm golden burst + sparkles
        launch {
            lidProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing)
            )
        }
        delay(140L)

        // Stage 3: Letter rises smoothly out of the open box
        letterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessVeryLow
            )
        )
    }

    val wrap = Color(gift.wrapColor.boxArgb)
    val wrapDark = Color(gift.wrapColor.darkShadeArgb)
    val ribbon = Color(gift.ribbonColor.ribbonArgb)
    val goldGlow = Color(0xFFFFD166)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = amorCardShape(),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.xmas_gift_opened_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = AmorMetaSnasmFont,
                    color = Color(0xFFD62839),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = gift.titleHint,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Animated unwrapping stage
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .testTag("xmas_gift_open_animation")
                        .clickable { replayToken++ }
                ) {
                    Canvas(modifier = Modifier.size(144.dp)) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        val cy = h * 0.56f
                        val lidP = lidProgress.value
                        val burstP = burstProgress.value
                        val shake = shakeAnim.value

                        // Soft warm radial burst behind open box
                        if (burstP > 0.01f) {
                            val glowAlpha = (1f - burstP * 0.55f).coerceIn(0f, 1f) * 0.55f
                            val glowRadius = w * (0.20f + burstP * 0.42f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        goldGlow.copy(alpha = glowAlpha),
                                        ribbon.copy(alpha = glowAlpha * 0.45f),
                                        Color.Transparent
                                    ),
                                    center = Offset(cx, cy - h * 0.06f),
                                    radius = glowRadius
                                ),
                                radius = glowRadius,
                                center = Offset(cx, cy - h * 0.06f)
                            )

                            // Sparkling confetti dots
                            sparkles.forEach { sp ->
                                val dist = w * 0.42f * sp.distanceFactor * burstP
                                val px = cx + kotlin.math.cos(sp.angleRad) * dist
                                val py = (cy - h * 0.12f) + kotlin.math.sin(sp.angleRad) * dist * 0.85f
                                val dotColor = when (sp.colorIndex) {
                                    0 -> goldGlow
                                    1 -> ribbon
                                    else -> Color(0xFFFFF8E1)
                                }
                                drawCircle(
                                    color = dotColor.copy(alpha = (1f - burstP * 0.45f).coerceIn(0f, 1f)),
                                    radius = sp.sizePx * (1.1f - burstP * 0.35f),
                                    center = Offset(px, py)
                                )
                            }
                        }

                        // Gift box body
                        rotate(degrees = shake, pivot = Offset(cx, h * 0.85f)) {
                            val boxLeft = w * 0.25f
                            val boxTop = h * 0.50f
                            val boxW = w * 0.50f
                            val boxH = h * 0.38f

                            drawRoundRect(
                                color = wrapDark,
                                topLeft = Offset(boxLeft, boxTop),
                                size = Size(boxW, boxH),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                            // Soft highlight inside open rim
                            if (lidP > 0.05f) {
                                drawRect(
                                    color = goldGlow.copy(alpha = (lidP * 0.65f).coerceIn(0f, 0.65f)),
                                    topLeft = Offset(boxLeft + 6f, boxTop),
                                    size = Size(boxW - 12f, h * 0.05f)
                                )
                            }
                            // Vertical ribbon
                            drawRect(
                                color = ribbon,
                                topLeft = Offset(cx - boxW * 0.10f, boxTop),
                                size = Size(boxW * 0.20f, boxH)
                            )

                            // Animated lid lifting up & tilting open
                            val lidLiftY = -lidP * h * 0.26f
                            val lidShiftX = lidP * w * 0.12f
                            val lidTilt = -lidP * 24f
                            rotate(
                                degrees = lidTilt,
                                pivot = Offset(boxLeft + lidShiftX, boxTop + lidLiftY)
                            ) {
                                val lidLeft = w * 0.21f + lidShiftX
                                val lidTop = h * 0.40f + lidLiftY
                                val lidW = w * 0.58f
                                val lidH = h * 0.12f

                                drawRoundRect(
                                    color = wrap,
                                    topLeft = Offset(lidLeft, lidTop),
                                    size = Size(lidW, lidH),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                                drawRect(
                                    color = ribbon,
                                    topLeft = Offset(lidLeft + lidW * 0.40f, lidTop),
                                    size = Size(lidW * 0.20f, lidH)
                                )
                                // Bow loops on lid
                                drawCircle(
                                    color = ribbon,
                                    radius = w * 0.068f,
                                    center = Offset(lidLeft + lidW * 0.37f, lidTop - h * 0.025f),
                                    style = Stroke(width = 6f)
                                )
                                drawCircle(
                                    color = ribbon,
                                    radius = w * 0.068f,
                                    center = Offset(lidLeft + lidW * 0.63f, lidTop - h * 0.025f),
                                    style = Stroke(width = 6f)
                                )
                            }
                        }
                    }
                }

                // Rising letter reveal card
                val lp = letterProgress.value
                Surface(
                    shape = amorSubcardShape(),
                    color = wrap.copy(alpha = 0.12f),
                    border = BorderStroke(1.2.dp, ribbon.copy(alpha = 0.78f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = lp.coerceIn(0f, 1f)
                            translationY = (1f - lp) * 38f
                            val sc = 0.86f + 0.14f * lp
                            scaleX = sc
                            scaleY = sc
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = gift.letterBody,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = AmorReadableBodyFont
                        )
                        Text(
                            text = "— $fromLabel",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = { replayToken++ },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("xmas_gift_replay_button")
            ) {
                Text(stringResource(R.string.xmas_gift_replay_btn))
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.varka_dialog_close))
            }
        }
    )
}

@Composable
private fun lightsLabel(style: ChristmasLightsStyle): String = when (style) {
    ChristmasLightsStyle.WARM_GOLD -> stringResource(R.string.xmas_lights_warm_gold)
    ChristmasLightsStyle.CANDY_RED_GREEN -> stringResource(R.string.xmas_lights_candy)
    ChristmasLightsStyle.WINTER_BLUE -> stringResource(R.string.xmas_lights_winter_blue)
    ChristmasLightsStyle.PASTEL_MAGIC -> stringResource(R.string.xmas_lights_pastel)
    ChristmasLightsStyle.RAINBOW -> stringResource(R.string.xmas_lights_rainbow)
}

@Composable
private fun ornamentLabel(style: ChristmasOrnamentStyle): String = when (style) {
    ChristmasOrnamentStyle.CLASSIC_RED -> stringResource(R.string.xmas_ornament_red)
    ChristmasOrnamentStyle.GOLDEN_STAR -> stringResource(R.string.xmas_ornament_gold)
    ChristmasOrnamentStyle.SNOW_WHITE -> stringResource(R.string.xmas_ornament_snow)
    ChristmasOrnamentStyle.ROSE_HEART -> stringResource(R.string.xmas_ornament_rose)
    ChristmasOrnamentStyle.EMERALD_JEWEL -> stringResource(R.string.xmas_ornament_emerald)
}

@Composable
private fun starLabel(style: ChristmasStarStyle): String = when (style) {
    ChristmasStarStyle.CLASSIC_GOLD -> stringResource(R.string.xmas_star_gold)
    ChristmasStarStyle.MOON_CRESCENT -> stringResource(R.string.xmas_star_moon)
    ChristmasStarStyle.DIAMOND_ICE -> stringResource(R.string.xmas_star_ice)
    ChristmasStarStyle.LOVE_HEART -> stringResource(R.string.xmas_star_heart)
}
