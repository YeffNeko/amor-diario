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
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class PulseWave(
    val id: Long,
    val primaryTint: Boolean
)

@Composable
fun FloatingHeartsEffect(
    trigger: Int,
    modifier: Modifier = Modifier
) {
    val waves = remember { mutableStateListOf<PulseWave>() }
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        repeat(3) { idx ->
            waves.add(
                PulseWave(
                    id = System.nanoTime() + idx,
                    primaryTint = idx % 2 == 0
                )
            )
            delay(110L)
        }
    }

    val progressMap = remember { mutableMapOf<Long, Float>() }

    waves.toList().forEach { wave ->
        val progress = remember(wave.id) { Animatable(0f) }
        LaunchedEffect(wave.id) {
            launch {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
                )
                progressMap.remove(wave.id)
                waves.remove(wave)
            }
        }
        progressMap[wave.id] = progress.value
    }

    if (waves.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.5f, size.height * 0.44f)
        val maxRadius = size.minDimension * 0.52f

        waves.toList().forEach { wave ->
            val p = (progressMap[wave.id] ?: 0f).coerceIn(0f, 1f)
            val fade = (1f - p) * (1f - p * 0.35f)
            val ringColor = if (wave.primaryTint) primaryColor else secondaryColor
            val radius = (size.minDimension * 0.08f) + (maxRadius * p)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ringColor.copy(alpha = 0.14f * fade),
                        tertiaryColor.copy(alpha = 0.06f * fade),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius.coerceAtLeast(1f)
                ),
                radius = radius,
                center = center
            )

            drawCircle(
                color = ringColor.copy(alpha = 0.36f * fade),
                radius = radius,
                center = center,
                style = Stroke(width = (3.5f - 2.0f * p).coerceAtLeast(1f))
            )
        }
    }
}
