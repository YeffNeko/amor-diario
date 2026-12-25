package com.example.amordiario.ui.components

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class SeasonalCelebrationMode {
    NONE,
    CHRISTMAS,
    NEW_YEAR
}

fun detectSeasonalCelebrationMode(calendar: Calendar = Calendar.getInstance()): SeasonalCelebrationMode {
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    return when {
        month == Calendar.DECEMBER && day == 25 -> SeasonalCelebrationMode.CHRISTMAS
        month == Calendar.DECEMBER && day == 31 -> SeasonalCelebrationMode.NEW_YEAR
        else -> SeasonalCelebrationMode.NONE
    }
}

private data class SnowFlakeSeed(
    val xFrac: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speed: Float,
    val driftAmp: Float,
    val driftFreq: Float,
    val alpha: Float
)

private data class FireworkSeed(
    val cxFrac: Float,
    val cyFrac: Float,
    val phaseOffset: Float,
    val cycleSec: Float,
    val color: Color,
    val sparkCount: Int,
    val maxRadiusFrac: Float
)

/**
 * Lightweight, non-blocking global seasonal overlay activated automatically on:
 * - Dec 25: soft snow & warm twinkling top holiday lights
 * - Dec 31: soft golden/pastel celebration fireworks
 * Completely inactive on all other days and paused when hidden or when system reduced-motion is enabled.
 */
@Composable
fun SeasonalOverlay(
    enabled: Boolean,
    isAppForeground: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled || !isAppForeground) return

    val context = LocalContext.current
    val animationsAllowed = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        } catch (_: Exception) {
            true
        }
    }
    if (!animationsAllowed) return

    val mode = remember { detectSeasonalCelebrationMode() }
    if (mode == SeasonalCelebrationMode.NONE) return

    var elapsedMs by remember(mode) { mutableLongStateOf(0L) }
    LaunchedEffect(mode, isAppForeground, enabled) {
        var startNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                elapsedMs = (frameNanos - startNanos) / 1_000_000L
            }
        }
    }

    val snowSeeds = remember {
        val rng = Random(1225)
        List(28) {
            SnowFlakeSeed(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                radiusDp = 1.6f + rng.nextFloat() * 2.8f,
                speed = 0.045f + rng.nextFloat() * 0.055f,
                driftAmp = 8f + rng.nextFloat() * 14f,
                driftFreq = 0.6f + rng.nextFloat() * 1.1f,
                alpha = 0.25f + rng.nextFloat() * 0.42f
            )
        }
    }

    val fireworkSeeds = remember {
        listOf(
            FireworkSeed(0.22f, 0.20f, 0.0f, 4.2f, Color(0xFFFFD166), 14, 0.14f),
            FireworkSeed(0.76f, 0.17f, 1.4f, 4.6f, Color(0xFFFF8FAB), 14, 0.15f),
            FireworkSeed(0.50f, 0.27f, 2.7f, 4.0f, Color(0xFFA0E7E5), 12, 0.13f),
            FireworkSeed(0.32f, 0.34f, 3.5f, 4.8f, Color(0xFFCDB4DB), 12, 0.12f)
        )
    }

    val tSec = elapsedMs / 1000f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        when (mode) {
            SeasonalCelebrationMode.CHRISTMAS -> {
                // Soft gentle snowfall
                for (f in snowSeeds) {
                    val yFrac = (f.yOffset + tSec * f.speed) % 1.08f - 0.04f
                    val xPx = f.xFrac * w + sin(tSec * f.driftFreq + f.yOffset * 12f) * f.driftAmp * density
                    val yPx = yFrac * h
                    drawCircle(
                        color = Color.White.copy(alpha = f.alpha),
                        radius = f.radiusDp * density,
                        center = Offset(xPx, yPx)
                    )
                }
                // Warm subtle holiday garland glow along top edge
                val lightColors = listOf(Color(0xFFFFD166), Color(0xFFFF6B6B), Color(0xFF80ED99), Color(0xFFFFF3B0))
                val bulbs = 9
                for (i in 0 until bulbs) {
                    val bx = (w / (bulbs + 1)) * (i + 1)
                    val twinkle = 0.22f + 0.26f * (0.5f + 0.5f * sin(tSec * 1.9f + i * 1.15f))
                    val c = lightColors[i % lightColors.size]
                    drawCircle(color = c.copy(alpha = twinkle * 0.45f), radius = 12f * density, center = Offset(bx, 10f * density))
                    drawCircle(color = c.copy(alpha = twinkle), radius = 3.2f * density, center = Offset(bx, 10f * density))
                }
            }

            SeasonalCelebrationMode.NEW_YEAR -> {
                // Soft airy firework bursts & golden sparkles
                val minDim = minOf(w, h)
                for (fw in fireworkSeeds) {
                    val local = ((tSec + fw.phaseOffset) % fw.cycleSec) / fw.cycleSec
                    if (local > 0.72f) continue
                    val p = local / 0.72f
                    val ease = 1f - (1f - p) * (1f - p)
                    val alpha = (1f - p).coerceIn(0f, 1f) * 0.55f
                    val cx = fw.cxFrac * w
                    val cy = fw.cyFrac * h + p * p * 18f * density
                    val radius = fw.maxRadiusFrac * minDim * ease
                    for (k in 0 until fw.sparkCount) {
                        val angle = (2.0 * PI * k) / fw.sparkCount
                        val sx = cx + cos(angle).toFloat() * radius
                        val sy = cy + sin(angle).toFloat() * radius
                        drawCircle(
                            color = fw.color.copy(alpha = alpha),
                            radius = (2.8f - p * 1.6f).coerceAtLeast(1.0f) * density,
                            center = Offset(sx, sy)
                        )
                    }
                    // Soft inner glow dot
                    drawCircle(
                        color = Color(0xFFFFF8D6).copy(alpha = alpha * 0.7f),
                        radius = (3.5f * (1f - p)).coerceAtLeast(0.8f) * density,
                        center = Offset(cx, cy)
                    )
                }
            }

            SeasonalCelebrationMode.NONE -> Unit
        }
    }
}
