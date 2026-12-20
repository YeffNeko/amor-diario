package com.example.amordiario.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class SnowFlakeSpec(
    val startX: Float,
    val startY: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val swayAmp: Float,
    val phase: Float,
    val alpha: Float
)

/**
 * Lightweight, non-interactive gentle snowfall overlay.
 * Precomputes flake parameters once so onDraw performs zero allocations.
 */
@Composable
fun SnowfallOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    flakeCount: Int = 26,
    tintColor: Color = Color.White
) {
    if (!enabled) return

    val flakes = remember(flakeCount) {
        val rng = Random(20261225)
        List(flakeCount) {
            SnowFlakeSpec(
                startX = rng.nextFloat(),
                startY = rng.nextFloat(),
                radiusDp = 1.6f + rng.nextFloat() * 2.8f,
                speedFactor = 0.45f + rng.nextFloat() * 0.85f,
                swayAmp = 0.012f + rng.nextFloat() * 0.025f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.30f + rng.nextFloat() * 0.48f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "xmas_snow")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "xmas_snow_tick"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val density = this.density
        if (w <= 1f || h <= 1f) return@Canvas

        for (i in flakes.indices) {
            val f = flakes[i]
            val yFrac = (f.startY + tick * f.speedFactor * 2f) % 1f
            val sway = sin((tick * 2f * PI.toFloat() * 2f) + f.phase) * f.swayAmp
            val xFrac = ((f.startX + sway) % 1f + 1f) % 1f
            drawCircle(
                color = tintColor.copy(alpha = f.alpha * tintColor.alpha),
                radius = f.radiusDp * density,
                center = Offset(xFrac * w, yFrac * h)
            )
        }
    }
}
