package com.example.amordiario.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class HeartParticle(
    val id: Long,
    val emoji: String,
    val xFraction: Float,
    val startYOffset: Float
)

@Composable
fun FloatingHeartsEffect(
    trigger: Int,
    modifier: Modifier = Modifier
) {
    val particles = remember { mutableStateListOf<HeartParticle>() }

    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        val emojis = listOf("💖", "💕", "✨", "💘", "🥰", "💌")
        repeat(8) { idx ->
            val particle = HeartParticle(
                id = System.nanoTime() + idx,
                emoji = emojis.random(),
                xFraction = 0.15f + Random.nextFloat() * 0.7f,
                startYOffset = Random.nextFloat() * 80f
            )
            particles.add(particle)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        particles.toList().forEach { particle ->
            val progress = remember(particle.id) { Animatable(0f) }
            LaunchedEffect(particle.id) {
                launch {
                    progress.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
                    particles.remove(particle)
                }
            }
            Text(
                text = particle.emoji,
                fontSize = 22.sp,
                modifier = Modifier
                    .alpha(1f - progress.value)
                    .offset {
                        IntOffset(
                            x = (particle.xFraction * 900).roundToInt(),
                            y = (900 - progress.value * 700 + particle.startYOffset).roundToInt()
                        )
                    }
            )
        }
    }
}
