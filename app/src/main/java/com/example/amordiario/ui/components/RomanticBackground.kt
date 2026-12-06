package com.example.amordiario.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.amordiario.data.AmorThemePreset
import kotlin.math.sin

@Composable
fun RomanticBackground(
    themePreset: AmorThemePreset = AmorThemePreset.ROSE_CLASSIC,
    isDark: Boolean = themePreset.isDark,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val resolvedPreset = if (isDark && themePreset == AmorThemePreset.ROSE_CLASSIC) {
        AmorThemePreset.STARRY_NIGHT
    } else {
        themePreset
    }

    val (targetTop, targetMid, targetBottom) = when (resolvedPreset) {
        AmorThemePreset.STARRY_NIGHT -> Triple(Color(0xFF0E081F), Color(0xFF1F0C36), Color(0xFF140B24))
        AmorThemePreset.LAVENDER -> Triple(Color(0xFFF6EEFF), Color(0xFFECE0FF), Color(0xFFFDF9FF))
        AmorThemePreset.SUNSET -> Triple(Color(0xFFFFEFE6), Color(0xFFFFDDD0), Color(0xFFFFF8F2))
        AmorThemePreset.MINT -> Triple(Color(0xFFE7F9F2), Color(0xFFD6F4EB), Color(0xFFF5FCFA))
        AmorThemePreset.ROSE_CLASSIC -> Triple(Color(0xFFFFF0F5), Color(0xFFFFE5EC), Color(0xFFFFF8F8))
    }

    val topColor by animateColorAsState(targetValue = targetTop, animationSpec = tween(700), label = "bg_top")
    val midColor by animateColorAsState(targetValue = targetMid, animationSpec = tween(700), label = "bg_mid")
    val bottomColor by animateColorAsState(targetValue = targetBottom, animationSpec = tween(700), label = "bg_bottom")

    val orbColorPrimary = when (resolvedPreset) {
        AmorThemePreset.STARRY_NIGHT -> Color(0xFFFF4081).copy(alpha = 0.14f)
        AmorThemePreset.LAVENDER -> Color(0xFF9C4DCC).copy(alpha = 0.15f)
        AmorThemePreset.SUNSET -> Color(0xFFFF7043).copy(alpha = 0.16f)
        AmorThemePreset.MINT -> Color(0xFF00BFA5).copy(alpha = 0.15f)
        AmorThemePreset.ROSE_CLASSIC -> Color(0xFFFF80AB).copy(alpha = 0.16f)
    }
    val orbColorSecondary = when (resolvedPreset) {
        AmorThemePreset.STARRY_NIGHT -> Color(0xFFFFD54F).copy(alpha = 0.12f)
        AmorThemePreset.LAVENDER -> Color(0xFFF48FB1).copy(alpha = 0.14f)
        AmorThemePreset.SUNSET -> Color(0xFFFFB74D).copy(alpha = 0.16f)
        AmorThemePreset.MINT -> Color(0xFFFF80AB).copy(alpha = 0.12f)
        AmorThemePreset.ROSE_CLASSIC -> Color(0xFFFFB74D).copy(alpha = 0.14f)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bg_float")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(topColor, midColor, bottomColor)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = orbColorPrimary,
                radius = w * 0.45f,
                center = Offset(w * 0.15f + sin(drift) * 28f, h * 0.2f)
            )
            drawCircle(
                color = orbColorSecondary,
                radius = w * 0.4f,
                center = Offset(w * 0.85f - sin(drift) * 24f, h * 0.72f)
            )
            if (resolvedPreset.isDark) {
                for (i in 0..18) {
                    val sx = ((i * 73 + 29) % 100) / 100f * w
                    val sy = ((i * 47 + 13) % 100) / 100f * h
                    val alpha = 0.25f + 0.45f * ((sin(drift + i) + 1f) / 2f)
                    drawCircle(
                        color = Color(0xFFFFE57F).copy(alpha = alpha),
                        radius = 2.0f + (i % 3),
                        center = Offset(sx, sy)
                    )
                }
            }
        }
        content()
    }
}
