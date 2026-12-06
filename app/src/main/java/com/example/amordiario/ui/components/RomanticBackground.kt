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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.amordiario.data.AmorThemePreset
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RomanticBackground(
    themePreset: AmorThemePreset = AmorThemePreset.ROSE_CLASSIC,
    isDark: Boolean = themePreset.isDark,
    animationsEnabled: Boolean = true,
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
        AmorThemePreset.FALLOUT_VAULT3 -> Triple(Color(0xFF050D07), Color(0xFF0C1C10), Color(0xFF071109))
        AmorThemePreset.FALLOUT_VAULT4 -> Triple(Color(0xFF0B1422), Color(0xFF14253D), Color(0xFF0D1726))
        AmorThemePreset.MINECRAFT_CRAFT -> Triple(Color(0xFFE2F5FF), Color(0xFFECFAE8), Color(0xFFF4EDE4))
        AmorThemePreset.FORTNITE_PULSE -> Triple(Color(0xFF120729), Color(0xFF230E4D), Color(0xFF101233))
        AmorThemePreset.CHAMPAGNE_WEDDING -> Triple(Color(0xFFFFFBF2), Color(0xFFFBF0DE), Color(0xFFFFF8F2))
        AmorThemePreset.VINTAGE_LETTERS -> Triple(Color(0xFFFAF0E3), Color(0xFFF3E2CF), Color(0xFFFCF6EE))
        AmorThemePreset.PASTEL_KITTIES -> Triple(Color(0xFFFFF0EE), Color(0xFFFFE4DF), Color(0xFFFFF9F7))
        AmorThemePreset.COTTON_BUNNIES -> Triple(Color(0xFFEDF4FF), Color(0xFFFCE9F3), Color(0xFFF7FAFF))
        AmorThemePreset.HONEY_BEARS -> Triple(Color(0xFFFFF4E0), Color(0xFFFCE6C4), Color(0xFFFFF9F0))
        AmorThemePreset.BEACH_SUNSET -> Triple(Color(0xFFE2F9FC), Color(0xFFFFF0E0), Color(0xFFF2FBFD))
        AmorThemePreset.AURORA_BOREALIS -> Triple(Color(0xFF05131F), Color(0xFF0B2536), Color(0xFF081421))
        AmorThemePreset.CHERRY_GARDEN -> Triple(Color(0xFFFFEDF4), Color(0xFFFCE5EE), Color(0xFFFFF9FB))
        AmorThemePreset.MOUNTAIN_CABIN -> Triple(Color(0xFF120F0D), Color(0xFF241B15), Color(0xFF14110F))
        AmorThemePreset.LIQUID_GLASS -> Triple(Color(0xFFD9F1FF), Color(0xFFECF4FF), Color(0xFFF6FBFF))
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
        AmorThemePreset.FALLOUT_VAULT3 -> Color(0xFF42FF7E).copy(alpha = 0.12f)
        AmorThemePreset.FALLOUT_VAULT4 -> Color(0xFF3A8BFF).copy(alpha = 0.16f)
        AmorThemePreset.MINECRAFT_CRAFT -> Color(0xFF56C242).copy(alpha = 0.14f)
        AmorThemePreset.FORTNITE_PULSE -> Color(0xFF00E5FF).copy(alpha = 0.16f)
        AmorThemePreset.CHAMPAGNE_WEDDING -> Color(0xFFE0B873).copy(alpha = 0.18f)
        AmorThemePreset.VINTAGE_LETTERS -> Color(0xFFB55D6D).copy(alpha = 0.14f)
        AmorThemePreset.PASTEL_KITTIES -> Color(0xFFFF85A2).copy(alpha = 0.16f)
        AmorThemePreset.COTTON_BUNNIES -> Color(0xFF7FA8FF).copy(alpha = 0.15f)
        AmorThemePreset.HONEY_BEARS -> Color(0xFFE09F3E).copy(alpha = 0.16f)
        AmorThemePreset.BEACH_SUNSET -> Color(0xFF26C6DA).copy(alpha = 0.16f)
        AmorThemePreset.AURORA_BOREALIS -> Color(0xFF2EE59D).copy(alpha = 0.18f)
        AmorThemePreset.CHERRY_GARDEN -> Color(0xFFFF80AB).copy(alpha = 0.16f)
        AmorThemePreset.MOUNTAIN_CABIN -> Color(0xFFFF8F3F).copy(alpha = 0.15f)
        AmorThemePreset.LIQUID_GLASS -> Color(0xFF38BDF8).copy(alpha = 0.22f)
    }

    val orbColorSecondary = when (resolvedPreset) {
        AmorThemePreset.STARRY_NIGHT -> Color(0xFFFFD54F).copy(alpha = 0.12f)
        AmorThemePreset.LAVENDER -> Color(0xFFF48FB1).copy(alpha = 0.14f)
        AmorThemePreset.SUNSET -> Color(0xFFFFB74D).copy(alpha = 0.16f)
        AmorThemePreset.MINT -> Color(0xFFFF80AB).copy(alpha = 0.12f)
        AmorThemePreset.ROSE_CLASSIC -> Color(0xFFFFB74D).copy(alpha = 0.14f)
        AmorThemePreset.FALLOUT_VAULT3 -> Color(0xFFA3FF8F).copy(alpha = 0.08f)
        AmorThemePreset.FALLOUT_VAULT4 -> Color(0xFFF6C945).copy(alpha = 0.12f)
        AmorThemePreset.MINECRAFT_CRAFT -> Color(0xFF3CE0D0).copy(alpha = 0.13f)
        AmorThemePreset.FORTNITE_PULSE -> Color(0xFFFF2E93).copy(alpha = 0.15f)
        AmorThemePreset.CHAMPAGNE_WEDDING -> Color(0xFFF29CAE).copy(alpha = 0.14f)
        AmorThemePreset.VINTAGE_LETTERS -> Color(0xFFA67C52).copy(alpha = 0.14f)
        AmorThemePreset.PASTEL_KITTIES -> Color(0xFFFFC19E).copy(alpha = 0.16f)
        AmorThemePreset.COTTON_BUNNIES -> Color(0xFFFF9EC7).copy(alpha = 0.16f)
        AmorThemePreset.HONEY_BEARS -> Color(0xFFC27948).copy(alpha = 0.14f)
        AmorThemePreset.BEACH_SUNSET -> Color(0xFFFFAB70).copy(alpha = 0.16f)
        AmorThemePreset.AURORA_BOREALIS -> Color(0xFF9C7CFF).copy(alpha = 0.16f)
        AmorThemePreset.CHERRY_GARDEN -> Color(0xFF81C784).copy(alpha = 0.14f)
        AmorThemePreset.MOUNTAIN_CABIN -> Color(0xFF66BB8A).copy(alpha = 0.12f)
        AmorThemePreset.LIQUID_GLASS -> Color(0xFFA78BFA).copy(alpha = 0.18f)
    }

    val drift: Float = if (animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "bg_float")
        val animatedDrift by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bg_drift"
        )
        animatedDrift
    } else {
        0.75f
    }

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

            when (resolvedPreset) {
                AmorThemePreset.FALLOUT_VAULT3 -> {
                    // Subtle retro terminal scanlines
                    val step = 18f
                    var y = 0f
                    while (y < h) {
                        drawLine(
                            color = Color(0xFF42FF7E).copy(alpha = 0.045f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.2f
                        )
                        y += step
                    }
                }
                AmorThemePreset.MINECRAFT_CRAFT -> {
                    // Subtle floating voxel squares
                    for (i in 0..10) {
                        val bx = ((i * 89 + 19) % 100) / 100f * w
                        val by = ((i * 53 + 11) % 100) / 100f * h + sin(drift + i) * 6f
                        val s = 14f + (i % 3) * 8f
                        drawRect(
                            color = (if (i % 3 == 0) Color(0xFF4CAF50) else Color(0xFF3CE0D0)).copy(alpha = 0.11f),
                            topLeft = Offset(bx, by),
                            size = Size(s, s)
                        )
                    }
                }
                AmorThemePreset.CHERRY_GARDEN -> {
                    // Soft drifting sakura petals
                    for (i in 0..12) {
                        val px = ((i * 79 + 17) % 100) / 100f * w + sin(drift + i) * 14f
                        val py = ((i * 61 + 23) % 100) / 100f * h
                        drawOval(
                            color = Color(0xFFFF85B3).copy(alpha = 0.25f),
                            topLeft = Offset(px, py),
                            size = Size(12f, 7f)
                        )
                    }
                }
                AmorThemePreset.LIQUID_GLASS -> {
                    // Soft diagonal refraction sheen bands
                    drawLine(
                        color = Color.White.copy(alpha = 0.36f),
                        start = Offset(w * 0.1f + sin(drift) * 18f, -40f),
                        end = Offset(w * 0.72f + sin(drift) * 18f, h * 0.55f),
                        strokeWidth = w * 0.12f
                    )
                    drawLine(
                        color = Color(0xFFE0F2FE).copy(alpha = 0.28f),
                        start = Offset(w * 0.35f - cos(drift) * 16f, h * 0.42f),
                        end = Offset(w * 1.05f - cos(drift) * 16f, h + 40f),
                        strokeWidth = w * 0.10f
                    )
                    // Frosted translucent liquid glass droplets with specular rim
                    for (i in 0..8) {
                        val gx = ((i * 67 + 15) % 90 + 5) / 100f * w + sin(drift + i * 0.9f) * 16f
                        val gy = ((i * 59 + 12) % 88 + 6) / 100f * h + cos(drift + i * 0.7f) * 14f
                        val radius = 26f + (i % 4) * 16f
                        val tint = when (i % 3) {
                            0 -> Color(0xFF7DD3FC).copy(alpha = 0.18f)
                            1 -> Color(0xFFC4B5FD).copy(alpha = 0.16f)
                            else -> Color.White.copy(alpha = 0.30f)
                        }
                        drawCircle(color = tint, radius = radius, center = Offset(gx, gy))
                        drawCircle(
                            color = Color.White.copy(alpha = 0.58f),
                            radius = radius,
                            center = Offset(gx, gy),
                            style = Stroke(width = 2.2f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.72f),
                            radius = radius * 0.22f,
                            center = Offset(gx - radius * 0.34f, gy - radius * 0.34f)
                        )
                    }
                }
                else -> {
                    if (resolvedPreset.isDark) {
                        val starColor = when (resolvedPreset) {
                            AmorThemePreset.AURORA_BOREALIS -> Color(0xFF90FFE2)
                            AmorThemePreset.FORTNITE_PULSE -> Color(0xFF00E5FF)
                            AmorThemePreset.FALLOUT_VAULT4 -> Color(0xFFF6C945)
                            else -> Color(0xFFFFE57F)
                        }
                        for (i in 0..20) {
                            val sx = ((i * 73 + 29) % 100) / 100f * w
                            val sy = ((i * 47 + 13) % 100) / 100f * h
                            val alpha = 0.25f + 0.45f * ((sin(drift + i) + 1f) / 2f)
                            drawCircle(
                                color = starColor.copy(alpha = alpha),
                                radius = 2.0f + (i % 3),
                                center = Offset(sx, sy)
                            )
                        }
                    }
                }
            }
        }
        content()
    }
}
