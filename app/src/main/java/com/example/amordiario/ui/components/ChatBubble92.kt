package com.example.amordiario.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.AnimalSoundChatPayload
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import kotlin.math.abs

enum class ChatDeliveryState {
    SENDING,
    SENT,
    DELIVERED,
    SEEN,
    FAILED
}

/**
 * Pure layout & status helpers for Amor Diario 9.2 WhatsApp-style chat bubbles.
 */
object ChatBubble92Policy {
    fun resolveDeliveryState(
        isPendingOutbox: Boolean,
        isFailedOutbox: Boolean,
        isLocalId: Boolean,
        hasServerTimestamp: Boolean,
        isSeenByPartner: Boolean
    ): ChatDeliveryState = when {
        isFailedOutbox -> ChatDeliveryState.FAILED
        isPendingOutbox || isLocalId -> ChatDeliveryState.SENDING
        isSeenByPartner -> ChatDeliveryState.SEEN
        hasServerTimestamp -> ChatDeliveryState.DELIVERED
        else -> ChatDeliveryState.SENT
    }

    fun shouldShowTail(isGroupedWithPrev: Boolean, isVarka: Boolean): Boolean =
        !isGroupedWithPrev && !isVarka

    fun shouldShowSenderHeader(isMine: Boolean, isVarka: Boolean, isGroupedWithPrev: Boolean): Boolean =
        isVarka || (!isMine && !isGroupedWithPrev)

    fun formatAudioDuration(seconds: Long?): String {
        val safe = (seconds ?: 0L).coerceAtLeast(0L)
        val mins = safe / 60L
        val secs = safe % 60L
        return "$mins:${secs.toString().padStart(2, '0')}"
    }

    fun estimatedAnimalSoundDurationSec(soundId: String): Long {
        val key = soundId.trim().lowercase()
        return when (key) {
            "lobo", "elefante", "delfin", "aguila", "grillo" -> 3L
            "leon", "tigre", "oso", "caballo", "vaca" -> 3L
            else -> 2L + (abs(key.hashCode()) % 2)
        }
    }

    fun resolvePartnerSubtitle(
        isPartnerTyping: Boolean,
        isPartnerOnline: Boolean,
        onlineLabel: String,
        typingLabel: String,
        lastSeenLabel: String?,
        isCoupleConfirmed: Boolean,
        roomFallbackLabel: String
    ): String = when {
        isPartnerTyping -> typingLabel
        isPartnerOnline -> onlineLabel
        !lastSeenLabel.isNullOrBlank() -> lastSeenLabel
        isCoupleConfirmed -> roomFallbackLabel
        else -> roomFallbackLabel
    }
}

/**
 * WhatsApp-inspired rounded bubble shape with an optional subtle top corner tail
 * on the sender's side for the first message of a consecutive group.
 */
class WhatsAppTailBubbleShape(
    private val isMine: Boolean,
    private val showTail: Boolean,
    private val cornerRadiusDp: Float = 18f,
    private val tailWidthDp: Float = 5.5f,
    private val tailHeightDp: Float = 7.5f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline = with(density) {
        val r = cornerRadiusDp.dp.toPx().coerceAtMost(minOf(size.width, size.height) / 2f)
        val tw = if (showTail) tailWidthDp.dp.toPx() else 0f
        val th = if (showTail) tailHeightDp.dp.toPx() else 0f

        val path = Path()
        if (!showTail) {
            path.addRoundRect(
                RoundRect(
                    rect = Rect(0f, 0f, size.width, size.height),
                    cornerRadius = CornerRadius(r, r)
                )
            )
        } else if (isMine) {
            val bodyRight = (size.width - tw).coerceAtLeast(r * 2f)
            path.moveTo(r, 0f)
            path.lineTo(size.width - 2f, 0f)
            path.quadraticTo(size.width, 0f, size.width - 1.5f, 3f)
            path.lineTo(bodyRight, th)
            path.lineTo(bodyRight, size.height - r)
            path.quadraticTo(bodyRight, size.height, bodyRight - r, size.height)
            path.lineTo(r, size.height)
            path.quadraticTo(0f, size.height, 0f, size.height - r)
            path.lineTo(0f, r)
            path.quadraticTo(0f, 0f, r, 0f)
            path.close()
        } else {
            val bodyLeft = tw.coerceAtMost(size.width / 4f)
            path.moveTo(2f, 0f)
            path.lineTo(size.width - r, 0f)
            path.quadraticTo(size.width, 0f, size.width, r)
            path.lineTo(size.width, size.height - r)
            path.quadraticTo(size.width, size.height, size.width - r, size.height)
            path.lineTo(bodyLeft + r, size.height)
            path.quadraticTo(bodyLeft, size.height, bodyLeft, size.height - r)
            path.lineTo(bodyLeft, th)
            path.lineTo(1.5f, 3f)
            path.quadraticTo(0f, 0f, 2f, 0f)
            path.close()
        }
        Outline.Generic(path)
    }
}

/**
 * Low-opacity repeating doodle/texture wallpaper adapted cleanly to light and dark
 * 9.2 Material 3 themes. Lightweight vector Canvas with zero bitmap allocation.
 */
@Composable
fun WhatsAppDoodleBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val themePreset = LocalAmorThemePreset.current
    val baseColor = when (themePreset) {
        AmorThemePreset.SPIDER_VERSE_RED -> Color(0xFF12060A)
        AmorThemePreset.SYMBIOTE_BLACK -> Color(0xFF050507)
        else -> if (isDark) {
            androidx.compose.ui.graphics.lerp(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surface,
                0.36f
            )
        } else {
            androidx.compose.ui.graphics.lerp(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.background,
                0.42f
            )
        }
    }

    if (themePreset == AmorThemePreset.SPIDER_VERSE_RED) {
        // Static lightweight vector spiderweb pattern (4%-8% opacity) respecting reduced motion
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(baseColor)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val topRightWeb = buildCornerWebPath(
                        origin = Offset(w, 0f),
                        startAngleDeg = 92f,
                        endAngleDeg = 178f,
                        maxRadius = minOf(w, h) * 0.62f,
                        rings = 6,
                        spokes = 7
                    )
                    val bottomLeftWeb = buildCornerWebPath(
                        origin = Offset(0f, h),
                        startAngleDeg = -88f,
                        endAngleDeg = -2f,
                        maxRadius = minOf(w, h) * 0.56f,
                        rings = 6,
                        spokes = 7
                    )
                    val midWeb = buildFullSpiderWebPath(
                        center = Offset(w * 0.16f, h * 0.34f),
                        maxRadius = minOf(w, h) * 0.24f,
                        rings = 4,
                        spokes = 10
                    )
                    val lowerMidWeb = buildFullSpiderWebPath(
                        center = Offset(w * 0.86f, h * 0.68f),
                        maxRadius = minOf(w, h) * 0.22f,
                        rings = 4,
                        spokes = 10
                    )
                    onDrawBehind {
                        drawPath(topRightWeb, color = Color(0xFFE62429).copy(alpha = 0.075f), style = Stroke(1.2.dp.toPx()))
                        drawPath(bottomLeftWeb, color = Color(0xFF2F6FE4).copy(alpha = 0.07f), style = Stroke(1.1.dp.toPx()))
                        drawPath(midWeb, color = Color(0xFFF8F4F5).copy(alpha = 0.048f), style = Stroke(0.95.dp.toPx()))
                        drawPath(lowerMidWeb, color = Color(0xFFE62429).copy(alpha = 0.05f), style = Stroke(0.95.dp.toPx()))
                    }
                }
        )
        return
    }

    if (themePreset == AmorThemePreset.SYMBIOTE_BLACK) {
        // Static minimalist dark symbiote vein/web texture (4%-7% opacity) for high-contrast OLED
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(baseColor)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val primaryVeins = buildSymbioteVeinPath(w, h)
                    val subtleCornerWeb = buildCornerWebPath(
                        origin = Offset(0f, 0f),
                        startAngleDeg = 4f,
                        endAngleDeg = 86f,
                        maxRadius = minOf(w, h) * 0.48f,
                        rings = 5,
                        spokes = 6
                    )
                    onDrawBehind {
                        drawPath(primaryVeins, color = Color(0xFFE8EDF2).copy(alpha = 0.058f), style = Stroke(1.2.dp.toPx(), cap = StrokeCap.Round))
                        drawPath(subtleCornerWeb, color = Color(0xFF8B95A1).copy(alpha = 0.046f), style = Stroke(0.95.dp.toPx()))
                    }
                }
        )
        return
    }

    val doodleColor = if (isDark) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.065f)
    }
    val accentDoodleColor = if (isDark) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.07f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
    }

    val bgBrush = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(
                androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surface, 0.25f),
                androidx.compose.ui.graphics.lerp(baseColor, MaterialTheme.colorScheme.surfaceVariant, 0.18f),
                androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.background, baseColor, 0.55f)
            )
        } else {
            listOf(
                baseColor,
                androidx.compose.ui.graphics.lerp(baseColor, MaterialTheme.colorScheme.surface, 0.35f),
                baseColor
            )
        }
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        val cell = 66.dp.toPx()
        val stroke = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round)
        val cols = (size.width / cell).toInt() + 2
        val rows = (size.height / cell).toInt() + 2

        for (row in 0..rows) {
            for (col in 0..cols) {
                val ox = col * cell + if (row % 2 == 1) cell * 0.45f else 0f
                val oy = row * cell
                val variant = (row * 3 + col) % 5
                when (variant) {
                    0 -> {
                        // Tiny outline heart
                        val s = 6.dp.toPx()
                        val heart = Path().apply {
                            moveTo(ox, oy + s * 0.7f)
                            cubicTo(ox - s * 1.3f, oy - s * 0.3f, ox - s * 0.6f, oy - s * 1.2f, ox, oy - s * 0.45f)
                            cubicTo(ox + s * 0.6f, oy - s * 1.2f, ox + s * 1.3f, oy - s * 0.3f, ox, oy + s * 0.7f)
                        }
                        drawPath(heart, color = doodleColor, style = stroke)
                    }
                    1 -> {
                        // Tiny four-point sparkle
                        val s = 5.5.dp.toPx()
                        drawLine(accentDoodleColor, Offset(ox - s, oy), Offset(ox + s, oy), strokeWidth = stroke.width, cap = StrokeCap.Round)
                        drawLine(accentDoodleColor, Offset(ox, oy - s), Offset(ox, oy + s), strokeWidth = stroke.width, cap = StrokeCap.Round)
                    }
                    2 -> {
                        // Soft mini chat bubble outline
                        val bw = 13.dp.toPx()
                        val bh = 9.dp.toPx()
                        drawRoundRect(
                            color = accentDoodleColor,
                            topLeft = Offset(ox - bw / 2f, oy - bh / 2f),
                            size = Size(bw, bh),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                            style = stroke
                        )
                    }
                    3 -> {
                        // Tiny musical note
                        val r = 2.6.dp.toPx()
                        drawCircle(doodleColor, radius = r, center = Offset(ox - 2.dp.toPx(), oy + 4.dp.toPx()), style = stroke)
                        drawLine(doodleColor, Offset(ox + 0.5.dp.toPx(), oy + 4.dp.toPx()), Offset(ox + 0.5.dp.toPx(), oy - 6.dp.toPx()), strokeWidth = stroke.width, cap = StrokeCap.Round)
                        drawLine(doodleColor, Offset(ox + 0.5.dp.toPx(), oy - 6.dp.toPx()), Offset(ox + 5.dp.toPx(), oy - 3.5.dp.toPx()), strokeWidth = stroke.width, cap = StrokeCap.Round)
                    }
                    else -> {
                        // Subtle dotted constellation trio
                        drawCircle(doodleColor, radius = 1.8.dp.toPx(), center = Offset(ox - 4.dp.toPx(), oy - 2.dp.toPx()))
                        drawCircle(accentDoodleColor, radius = 1.4.dp.toPx(), center = Offset(ox + 4.dp.toPx(), oy + 2.dp.toPx()))
                        drawCircle(doodleColor, radius = 1.2.dp.toPx(), center = Offset(ox, oy + 6.dp.toPx()))
                    }
                }
            }
        }
    }
}

/**
 * Centered floating pill divider for "Hoy", "Ayer", or formatted chat dates.
 */
@Composable
fun WhatsAppDatePill(
    label: String,
    isPipBoy: Boolean,
    isGlass: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val isDark = isDarkSurface()
        val useGlass = isUniversalGlassTheme()
        Surface(
            shape = if (isPipBoy) RoundedCornerShape(4.dp) else RoundedCornerShape(999.dp),
            color = when {
                isGlass -> Color.White.copy(alpha = 0.72f)
                useGlass && isDark -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)
                useGlass -> Color.White.copy(alpha = 0.68f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)
            },
            shadowElevation = if (isGlass || useGlass) 0.dp else 1.dp,
            border = when {
                useGlass -> liquidGlassSpecularBorder(alphaScale = 0.72f)
                else -> BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
            }
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AmorMetaSnasmFont,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.35.sp
                ),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.88f),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
        }
    }
}

/**
 * WhatsApp-style inline bottom-right timestamp + delivery checkmarks inside bubbles.
 */
@Composable
fun WhatsAppMetaInlineRow(
    timeText: String,
    editedLabel: String?,
    isMine: Boolean,
    deliveryState: ChatDeliveryState,
    sentDesc: String,
    seenDesc: String,
    failedDesc: String,
    modifier: Modifier = Modifier
) {
    val themePreset = LocalAmorThemePreset.current
    val mutedColor = when {
        themePreset == AmorThemePreset.SPIDER_VERSE_RED && isMine ->
            Color(0xFFF8F4F5).copy(alpha = 0.78f)
        themePreset == AmorThemePreset.SYMBIOTE_BLACK ->
            Color(0xFF8D96A0).copy(alpha = 0.92f)
        isDarkSurface() -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.84f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f)
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (!editedLabel.isNullOrBlank()) {
            Text(
                text = editedLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AmorMetaSnasmFont,
                    fontSize = 9.5.sp
                ),
                color = mutedColor
            )
        }
        Text(
            text = timeText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = AmorMetaSnasmFont,
                fontSize = 10.sp,
                fontFeatureSettings = "tnum"
            ),
            color = mutedColor
        )
        if (isMine) {
            Icon(
                imageVector = when (deliveryState) {
                    ChatDeliveryState.FAILED -> Icons.Default.ErrorOutline
                    ChatDeliveryState.SENDING -> Icons.Default.Schedule
                    ChatDeliveryState.SENT -> Icons.Default.Done
                    ChatDeliveryState.DELIVERED,
                    ChatDeliveryState.SEEN -> Icons.Default.DoneAll
                },
                contentDescription = when (deliveryState) {
                    ChatDeliveryState.FAILED -> failedDesc
                    ChatDeliveryState.SEEN -> seenDesc
                    else -> sentDesc
                },
                tint = when {
                    deliveryState == ChatDeliveryState.FAILED -> MaterialTheme.colorScheme.error
                    deliveryState == ChatDeliveryState.SEEN && themePreset == AmorThemePreset.SPIDER_VERSE_RED ->
                        Color(0xFF6AA8FF)
                    deliveryState == ChatDeliveryState.SEEN -> MaterialTheme.colorScheme.primary
                    else -> mutedColor
                },
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/**
 * Compact reaction badge resting neatly right underneath a WhatsApp bubble.
 */
@Composable
fun WhatsAppQuickReactionPill(
    emoji: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = emoji.isNotBlank(),
        enter = scaleIn() + fadeIn(),
        exit = scaleOut() + fadeOut(),
        modifier = modifier
    ) {
        val useGlass = isUniversalGlassTheme()
        val isDark = isDarkSurface()
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(999.dp),
            color = when {
                useGlass && isDark -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
                useGlass -> Color.White.copy(alpha = 0.84f)
                else -> MaterialTheme.colorScheme.surface
            },
            shadowElevation = if (useGlass) 1.dp else 2.dp,
            border = if (useGlass) liquidGlassSpecularBorder(alphaScale = 0.78f)
            else BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.20f))
        ) {
            Text(
                text = emoji,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * 3D animal sound styled like a clean WhatsApp voice/audio note:
 * circular play/pause control, waveform progress track with scrub dot, duration,
 * compact 3D animal medallion, and quick resend tap.
 */
@Composable
fun WhatsAppAnimalSoundNote(
    payload: AnimalSoundChatPayload,
    accentColor: Color,
    soundLabel: String,
    isPlaying: Boolean,
    isLoading: Boolean,
    progress: Float,
    errorMessage: String? = null,
    onTogglePlay: () -> Unit,
    onResend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeProgress = if (isPlaying) progress.coerceIn(0f, 1f) else 0f
    val hasError = !errorMessage.isNullOrBlank()
    val totalSec = ChatBubble92Policy.estimatedAnimalSoundDurationSec(payload.soundId)
    val elapsedSec = if (isPlaying) (safeProgress * totalSec).toLong() else totalSec

    val barHeights = rememberWaveformPattern(payload.soundId)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .widthIn(min = 216.dp, max = 276.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onTogglePlay)
            .padding(vertical = 2.dp)
    ) {
        val buttonFg = if (hasError) {
            MaterialTheme.colorScheme.onError
        } else {
            MaterialTheme.colorScheme.onPrimary
        }
        FilledIconButton(
            onClick = onTogglePlay,
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = if (hasError) MaterialTheme.colorScheme.error else accentColor,
                contentColor = buttonFg
            ),
            modifier = Modifier
                .size(48.dp)
                .testTag("chat_animal_sound_play_${payload.soundId}")
        ) {
            when {
                isLoading -> CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = buttonFg,
                    strokeWidth = 2.dp
                )
                hasError -> Icon(Icons.Default.Replay, contentDescription = "Reintentar sonido")
                isPlaying -> Icon(Icons.Default.Pause, contentDescription = "Pausar sonido")
                else -> Icon(Icons.Default.PlayArrow, contentDescription = "Reproducir sonido")
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = payload.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "· $soundLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // Clean WhatsApp-like waveform progress bar with playhead dot
            val trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
            ) {
                val count = barHeights.size
                val slotW = size.width / count
                val barW = (slotW * 0.48f).coerceAtLeast(2.dp.toPx())
                val centerY = size.height / 2f
                barHeights.forEachIndexed { idx, frac ->
                    val fracPos = idx.toFloat() / (count - 1).coerceAtLeast(1)
                    val filled = fracPos <= safeProgress && isPlaying
                    val h = (size.height * frac).coerceAtLeast(3.dp.toPx())
                    val x = idx * slotW + (slotW - barW) / 2f
                    drawRoundRect(
                        color = if (filled) accentColor else trackColor,
                        topLeft = Offset(x, centerY - h / 2f),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
                val dotX = (size.width * safeProgress).coerceIn(5.dp.toPx(), size.width - 5.dp.toPx())
                drawCircle(
                    color = accentColor,
                    radius = 5.dp.toPx(),
                    center = Offset(dotX, centerY)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        isLoading -> "Cargando…"
                        hasError -> errorMessage.orEmpty()
                        else -> ChatBubble92Policy.formatAudioDuration(elapsedSec)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AmorMetaSnasmFont,
                        fontSize = 10.5.sp
                    ),
                    color = if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (hasError) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (hasError) "Reintentar" else "Audio 3D",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AmorMetaSnasmFont,
                        fontSize = 10.sp
                    ),
                    fontWeight = if (hasError) FontWeight.Bold else FontWeight.Normal,
                    color = if (hasError) MaterialTheme.colorScheme.error else accentColor.copy(alpha = 0.88f)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Depth3DAnimalBadge(
                emoji = payload.emoji,
                accentColor = accentColor,
                isActive = isPlaying,
                size = 38.dp
            )
            IconButton(
                onClick = onResend,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("chat_animal_sound_resend_${payload.soundId}")
            ) {
                Icon(
                    imageVector = Icons.Default.Replay,
                    contentDescription = "Reenviar ${payload.displayName}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun rememberWaveformPattern(seed: String): List<Float> {
    val base = listOf(0.28f, 0.56f, 0.42f, 0.84f, 0.66f, 0.36f, 0.78f, 0.94f, 0.52f, 0.40f, 0.88f, 0.60f, 0.34f, 0.72f, 0.58f, 0.44f, 0.80f, 0.48f, 0.30f)
    val shift = abs(seed.hashCode()) % base.size
    return List(base.size) { idx -> base[(idx + shift) % base.size] }
}
