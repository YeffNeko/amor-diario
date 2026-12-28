package com.example.amordiario.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

object FloatingHeartPolicy {
    private val LOVE_REACTIONS = setOf(
        "❤️", "❤", "💕", "💖", "💗", "💓", "💞", "💘", "💝", "🥰", "😍", "😘", "🫂", "♥"
    )

    fun isLoveInteractionEmoji(emoji: String): Boolean =
        emoji.trim() in LOVE_REACTIONS
}

private data class PulseWave(
    val id: Long,
    val primaryTint: Boolean
)

private data class FloatingHeartParticle(
    val id: Long,
    val startXFraction: Float,
    val startYFraction: Float,
    val riseDpFraction: Float,
    val swayAmplitudeDp: Float,
    val swayFrequency: Float,
    val baseSizeDp: Float,
    val maxRotationDeg: Float,
    val phaseOffset: Float,
    val colorSlot: Int,
    val durationMs: Int
)

private fun buildHeartPath(center: Offset, size: Float): Path {
    val w = size
    val h = size * 0.92f
    val topY = center.y - h * 0.28f
    return Path().apply {
        moveTo(center.x, center.y + h * 0.44f)
        cubicTo(
            center.x - w * 0.54f, center.y + h * 0.10f,
            center.x - w * 0.52f, topY - h * 0.28f,
            center.x, topY + h * 0.08f
        )
        cubicTo(
            center.x + w * 0.52f, topY - h * 0.28f,
            center.x + w * 0.54f, center.y + h * 0.10f,
            center.x, center.y + h * 0.44f
        )
        close()
    }
}

private fun DrawScope.drawFloatingHeart(
    center: Offset,
    heartSizePx: Float,
    rotationDeg: Float,
    color: Color,
    alpha: Float
) {
    if (alpha <= 0.01f || heartSizePx <= 1f) return
    val path = buildHeartPath(center, heartSizePx)
    rotate(degrees = rotationDeg, pivot = center) {
        drawPath(path = path, color = color.copy(alpha = alpha))
        drawPath(
            path = path,
            color = Color.White.copy(alpha = alpha * 0.35f),
            style = Stroke(width = (heartSizePx * 0.06f).coerceAtLeast(1f))
        )
    }
}

@Composable
fun FloatingHeartsEffect(
    trigger: Int,
    modifier: Modifier = Modifier
) {
    val waves = remember { mutableStateListOf<PulseWave>() }
    val hearts = remember { mutableStateListOf<FloatingHeartParticle>() }
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        val baseId = System.nanoTime()
        repeat(2) { idx ->
            waves.add(
                PulseWave(
                    id = baseId + idx,
                    primaryTint = idx % 2 == 0
                )
            )
            delay(110L)
        }
        val spawnCount = 7
        repeat(spawnCount) { idx ->
            val spread = (idx - (spawnCount - 1) / 2f) / spawnCount.toFloat()
            hearts.add(
                FloatingHeartParticle(
                    id = baseId + 100L + idx,
                    startXFraction = (0.5f + spread * 0.44f + sin(idx * 2.1f) * 0.03f).coerceIn(0.16f, 0.84f),
                    startYFraction = (0.56f + (idx % 3) * 0.05f).coerceIn(0.45f, 0.72f),
                    riseDpFraction = 0.24f + (idx % 3) * 0.07f,
                    swayAmplitudeDp = 10f + (idx % 3) * 5f,
                    swayFrequency = 1.4f + (idx % 2) * 0.45f,
                    baseSizeDp = 15f + (idx % 3) * 4.5f,
                    maxRotationDeg = if (idx % 2 == 0) 14f else -14f,
                    phaseOffset = idx * 0.9f,
                    colorSlot = idx % 3,
                    durationMs = 1150 + (idx % 3) * 140
                )
            )
            delay(55L)
        }
    }

    val waveProgressMap = remember { mutableMapOf<Long, Float>() }
    waves.toList().forEach { wave ->
        val progress = remember(wave.id) { Animatable(0f) }
        LaunchedEffect(wave.id) {
            launch {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
                )
                waveProgressMap.remove(wave.id)
                waves.remove(wave)
            }
        }
        waveProgressMap[wave.id] = progress.value
    }

    val heartProgressMap = remember { mutableMapOf<Long, Float>() }
    hearts.toList().forEach { particle ->
        val progress = remember(particle.id) { Animatable(0f) }
        LaunchedEffect(particle.id) {
            launch {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = particle.durationMs, easing = FastOutSlowInEasing)
                )
                heartProgressMap.remove(particle.id)
                hearts.remove(particle)
            }
        }
        heartProgressMap[particle.id] = progress.value
    }

    if (waves.isEmpty() && hearts.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.5f, size.height * 0.46f)
        val maxRadius = size.minDimension * 0.46f

        waves.toList().forEach { wave ->
            val p = (waveProgressMap[wave.id] ?: 0f).coerceIn(0f, 1f)
            val fade = (1f - p) * (1f - p * 0.35f)
            val ringColor = if (wave.primaryTint) primaryColor else secondaryColor
            val radius = (size.minDimension * 0.08f) + (maxRadius * p)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ringColor.copy(alpha = 0.12f * fade),
                        tertiaryColor.copy(alpha = 0.05f * fade),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius.coerceAtLeast(1f)
                ),
                radius = radius,
                center = center
            )

            drawCircle(
                color = ringColor.copy(alpha = 0.28f * fade),
                radius = radius,
                center = center,
                style = Stroke(width = (3f - 1.8f * p).coerceAtLeast(1f))
            )
        }

        val density = this.density
        hearts.toList().forEach { particle ->
            val p = (heartProgressMap[particle.id] ?: 0f).coerceIn(0f, 1f)
            val fadeIn = (p / 0.16f).coerceIn(0f, 1f)
            val fadeOut = ((1f - p) / 0.45f).coerceIn(0f, 1f)
            val alpha = (fadeIn * fadeOut * 0.72f).coerceIn(0f, 0.72f)
            val scale = when {
                p < 0.18f -> 0.52f + (p / 0.18f) * 0.56f
                else -> 1.08f - ((p - 0.18f) / 0.82f) * 0.24f
            }
            val swayPx = sin((p * particle.swayFrequency * 2f * PI.toFloat()) + particle.phaseOffset) *
                particle.swayAmplitudeDp * density
            val x = size.width * particle.startXFraction + swayPx
            val y = size.height * (particle.startYFraction - particle.riseDpFraction * p)
            val tint = when (particle.colorSlot) {
                0 -> primaryColor
                1 -> secondaryColor
                else -> tertiaryColor
            }
            val rotation = sin(p * PI.toFloat() * 1.5f + particle.phaseOffset) * particle.maxRotationDeg
            drawFloatingHeart(
                center = Offset(x, y),
                heartSizePx = particle.baseSizeDp * density * scale,
                rotationDeg = rotation,
                color = tint,
                alpha = alpha
            )
        }
    }
}

/**
 * Compact, localized floating heart burst for love message interactions (likes, reactions, hugs, letters).
 */
@Composable
fun FloatingHeartBurstOverlay(
    trigger: Int,
    modifier: Modifier = Modifier,
    originBiasX: Float = 0.52f,
    originBiasY: Float = 0.72f,
    particleCount: Int = 5
) {
    val hearts = remember { mutableStateListOf<FloatingHeartParticle>() }
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        val baseId = System.nanoTime()
        val count = particleCount.coerceIn(3, 8)
        repeat(count) { idx ->
            val spread = (idx - (count - 1) / 2f) / count.toFloat()
            hearts.add(
                FloatingHeartParticle(
                    id = baseId + idx,
                    startXFraction = (originBiasX + spread * 0.28f + sin(trigger + idx * 1.9f) * 0.025f)
                        .coerceIn(0.14f, 0.86f),
                    startYFraction = (originBiasY + (idx % 2) * 0.04f).coerceIn(0.25f, 0.88f),
                    riseDpFraction = 0.22f + (idx % 3) * 0.06f,
                    swayAmplitudeDp = 8f + (idx % 3) * 4f,
                    swayFrequency = 1.2f + (idx % 2) * 0.4f,
                    baseSizeDp = 12f + (idx % 3) * 3.5f,
                    maxRotationDeg = if (idx % 2 == 0) 12f else -12f,
                    phaseOffset = trigger * 0.5f + idx * 0.8f,
                    colorSlot = idx % 3,
                    durationMs = 920 + (idx % 3) * 120
                )
            )
            delay(45L)
        }
    }

    val progressMap = remember { mutableMapOf<Long, Float>() }
    hearts.toList().forEach { particle ->
        val progress = remember(particle.id) { Animatable(0f) }
        LaunchedEffect(particle.id) {
            launch {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = particle.durationMs, easing = FastOutSlowInEasing)
                )
                progressMap.remove(particle.id)
                hearts.remove(particle)
            }
        }
        progressMap[particle.id] = progress.value
    }

    if (hearts.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val density = this.density
        hearts.toList().forEach { particle ->
            val p = (progressMap[particle.id] ?: 0f).coerceIn(0f, 1f)
            val fadeIn = (p / 0.14f).coerceIn(0f, 1f)
            val fadeOut = ((1f - p) / 0.42f).coerceIn(0f, 1f)
            val alpha = (fadeIn * fadeOut * 0.68f).coerceIn(0f, 0.68f)
            val scale = when {
                p < 0.16f -> 0.5f + (p / 0.16f) * 0.55f
                else -> 1.05f - ((p - 0.16f) / 0.84f) * 0.25f
            }
            val swayPx = sin((p * particle.swayFrequency * 2f * PI.toFloat()) + particle.phaseOffset) *
                particle.swayAmplitudeDp * density
            val x = size.width * particle.startXFraction + swayPx
            val y = size.height * (particle.startYFraction - particle.riseDpFraction * p)
            val tint = when (particle.colorSlot) {
                0 -> primaryColor
                1 -> secondaryColor
                else -> tertiaryColor
            }
            val rotation = sin(p * PI.toFloat() * 1.4f + particle.phaseOffset) * particle.maxRotationDeg
            drawFloatingHeart(
                center = Offset(x, y),
                heartSizePx = particle.baseSizeDp * density * scale,
                rotationDeg = rotation,
                color = tint,
                alpha = alpha
            )
        }
    }
}
