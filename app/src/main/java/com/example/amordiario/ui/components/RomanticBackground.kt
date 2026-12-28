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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.data.ColorAccentPreset
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RomanticBackground(
    themePreset: AmorThemePreset = AmorThemePreset.ROSE_CLASSIC,
    colorAccent: ColorAccentPreset = ColorAccentPreset.THEME_DEFAULT,
    quietMode: Boolean = false,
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

    val (targetTop, targetMid, targetBottom) = when {
        colorAccent == ColorAccentPreset.NIGHT_TRANQUIL ->
            Triple(Color(0xFF0C111D), Color(0xFF141C2E), Color(0xFF0E131F))
        quietMode && !resolvedPreset.isDark ->
            Triple(Color(0xFFF0F2F6), Color(0xFFEBEFF5), Color(0xFFF4F6FA))
        quietMode && resolvedPreset.isDark ->
            Triple(Color(0xFF0E121B), Color(0xFF151B28), Color(0xFF101520))
        else -> when (resolvedPreset) {
            AmorThemePreset.SPIDER_VERSE_RED -> Triple(Color(0xFF12060A), Color(0xFF1A0B12), Color(0xFF12060A))
            AmorThemePreset.SYMBIOTE_BLACK -> Triple(Color(0xFF050507), Color(0xFF0A0A0F), Color(0xFF050507))
            AmorThemePreset.STARRY_NIGHT -> Triple(Color(0xFF0E081F), Color(0xFF1F0C36), Color(0xFF140B24))
            AmorThemePreset.LAVENDER -> Triple(Color(0xFFF6EEFF), Color(0xFFECE0FF), Color(0xFFFDF9FF))
            AmorThemePreset.SUNSET -> Triple(Color(0xFFFFEFE6), Color(0xFFFFDDD0), Color(0xFFFFF8F2))
            AmorThemePreset.MINT -> Triple(Color(0xFFE7F9F2), Color(0xFFD6F4EB), Color(0xFFF5FCFA))
            AmorThemePreset.ROSE_CLASSIC -> Triple(Color(0xFFFAF6F8), Color(0xFFF5EEF2), Color(0xFFFAF7F9))
            AmorThemePreset.FALLOUT_VAULT3 -> Triple(Color(0xFF020904), Color(0xFF041408), Color(0xFF020904))
            AmorThemePreset.POKEDEX_TRAINER -> Triple(Color(0xFF1E0A12), Color(0xFF0F1626), Color(0xFF090E18))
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
            AmorThemePreset.LIQUID_GLASS -> Triple(Color(0xFF1648B8), Color(0xFF0284C7), Color(0xFF5B21B6))
            AmorThemePreset.RAINY_NIGHT -> Triple(Color(0xFF0B1018), Color(0xFF101A26), Color(0xFF0B1018))
            AmorThemePreset.WARM_SUNSET_DARK -> Triple(Color(0xFF120E0D), Color(0xFF1E1412), Color(0xFF120E0D))
            AmorThemePreset.NIGHT_FOREST -> Triple(Color(0xFF0A120F), Color(0xFF101E19), Color(0xFF0A120F))
        }
    }

    val topColor by animateColorAsState(targetValue = targetTop, animationSpec = tween(450), label = "bg_top")
    val midColor by animateColorAsState(targetValue = targetMid, animationSpec = tween(450), label = "bg_mid")
    val bottomColor by animateColorAsState(targetValue = targetBottom, animationSpec = tween(450), label = "bg_bottom")

    val orbColorPrimary = when (resolvedPreset) {
        AmorThemePreset.SPIDER_VERSE_RED -> Color(0xFFE62429).copy(alpha = 0.09f)
        AmorThemePreset.SYMBIOTE_BLACK -> Color(0xFFE8EDF2).copy(alpha = 0.035f)
        AmorThemePreset.STARRY_NIGHT -> Color(0xFFFF4081).copy(alpha = 0.14f)
        AmorThemePreset.LAVENDER -> Color(0xFF9C4DCC).copy(alpha = 0.15f)
        AmorThemePreset.SUNSET -> Color(0xFFFF7043).copy(alpha = 0.16f)
        AmorThemePreset.MINT -> Color(0xFF00BFA5).copy(alpha = 0.15f)
        AmorThemePreset.ROSE_CLASSIC -> Color(0xFFE11D48).copy(alpha = 0.055f)
        AmorThemePreset.FALLOUT_VAULT3 -> Color(0xFF39FF14).copy(alpha = 0.06f)
        AmorThemePreset.POKEDEX_TRAINER -> Color(0xFFFF3B4E).copy(alpha = 0.16f)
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
        AmorThemePreset.LIQUID_GLASS -> Color(0xFF38BDF8).copy(alpha = 0.48f)
        AmorThemePreset.RAINY_NIGHT -> Color(0xFF4FD1C5).copy(alpha = 0.08f)
        AmorThemePreset.WARM_SUNSET_DARK -> Color(0xFFE07A5F).copy(alpha = 0.09f)
        AmorThemePreset.NIGHT_FOREST -> Color(0xFF52B788).copy(alpha = 0.09f)
    }

    val orbColorSecondary = when (resolvedPreset) {
        AmorThemePreset.SPIDER_VERSE_RED -> Color(0xFF2F6FE4).copy(alpha = 0.08f)
        AmorThemePreset.SYMBIOTE_BLACK -> Color(0xFF8B95A1).copy(alpha = 0.03f)
        AmorThemePreset.STARRY_NIGHT -> Color(0xFFFFD54F).copy(alpha = 0.12f)
        AmorThemePreset.LAVENDER -> Color(0xFFF48FB1).copy(alpha = 0.14f)
        AmorThemePreset.SUNSET -> Color(0xFFFFB74D).copy(alpha = 0.16f)
        AmorThemePreset.MINT -> Color(0xFFFF80AB).copy(alpha = 0.12f)
        AmorThemePreset.ROSE_CLASSIC -> Color(0xFFFB7185).copy(alpha = 0.045f)
        AmorThemePreset.FALLOUT_VAULT3 -> Color(0xFFFFB000).copy(alpha = 0.04f)
        AmorThemePreset.POKEDEX_TRAINER -> Color(0xFF00E5FF).copy(alpha = 0.14f)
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
        AmorThemePreset.LIQUID_GLASS -> Color(0xFFC084FC).copy(alpha = 0.42f)
        AmorThemePreset.RAINY_NIGHT -> Color(0xFF63B3ED).copy(alpha = 0.07f)
        AmorThemePreset.WARM_SUNSET_DARK -> Color(0xFFF2CC8F).copy(alpha = 0.06f)
        AmorThemePreset.NIGHT_FOREST -> Color(0xFF74C69D).copy(alpha = 0.07f)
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
            .drawBehind {
                drawRect(brush = Brush.verticalGradient(listOf(topColor, midColor, bottomColor)))
            }
    ) {
        if (resolvedPreset == AmorThemePreset.FALLOUT_VAULT3) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val scanlinePath = Path().apply {
                            var y = 0f
                            while (y < h) {
                                moveTo(0f, y)
                                lineTo(w, y)
                                y += 18f
                            }
                        }
                        val gridPath = Path().apply {
                            val vStep = (w / 6f).coerceAtLeast(32f)
                            var x = vStep
                            while (x < w) {
                                moveTo(x, 0f)
                                lineTo(x, h)
                                x += vStep
                            }
                        }
                        onDrawBehind {
                            drawPath(scanlinePath, color = Color(0xFF39FF14).copy(alpha = 0.085f), style = Stroke(1f))
                            drawPath(gridPath, color = Color(0xFF39FF14).copy(alpha = 0.05f), style = Stroke(1f))
                        }
                    }
            )
        } else if (resolvedPreset == AmorThemePreset.SPIDER_VERSE_RED) {
            // Static lightweight vector spiderweb corner accents (4%-7% opacity)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val maxR = minOf(w, h) * 0.56f
                        val redWebPath = buildCornerWebPath(origin = Offset(w, 0f), startAngleDeg = 95f, endAngleDeg = 175f, maxRadius = maxR)
                        val blueWebPath = buildCornerWebPath(origin = Offset(0f, h), startAngleDeg = -85f, endAngleDeg = -5f, maxRadius = maxR * 0.88f)
                        onDrawBehind {
                            drawPath(redWebPath, color = Color(0xFFE62429).copy(alpha = 0.065f), style = Stroke(width = 1.2f))
                            drawPath(blueWebPath, color = Color(0xFF2F6FE4).copy(alpha = 0.055f), style = Stroke(width = 1.1f))
                        }
                    }
            )
        } else if (resolvedPreset == AmorThemePreset.SYMBIOTE_BLACK) {
            // Static minimalist OLED symbiote vein tendrils (4%-6% opacity)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val veinPath = buildSymbioteVeinPath(w, h)
                        onDrawBehind {
                            drawPath(veinPath, color = Color(0xFFE8EDF2).copy(alpha = 0.048f), style = Stroke(width = 1.25f))
                        }
                    }
            )
        }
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
                    // Subtle HUD radar crosshairs & calibration ring (no characters)
                    val cx = w * 0.5f
                    val cy = h * 0.34f
                    drawCircle(
                        color = Color(0xFF39FF14).copy(alpha = 0.09f),
                        radius = w * 0.36f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.4f)
                    )
                    drawCircle(
                        color = Color(0xFF39FF14).copy(alpha = 0.06f),
                        radius = w * 0.20f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.1f)
                    )
                }
                AmorThemePreset.POKEDEX_TRAINER -> {
                    // Pokédex visor HUD lens rings, scanner arc & digital grid lines
                    val cx = w * 0.78f
                    val cy = h * 0.18f
                    drawCircle(
                        color = Color(0xFF00E5FF).copy(alpha = 0.13f),
                        radius = w * 0.24f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.0f)
                    )
                    drawCircle(
                        color = Color(0xFFFF3B4E).copy(alpha = 0.14f),
                        radius = w * 0.15f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.8f)
                    )
                    drawLine(
                        color = Color(0xFFFF3B4E).copy(alpha = 0.15f),
                        start = Offset(0f, h * 0.14f),
                        end = Offset(w * 0.48f, h * 0.14f),
                        strokeWidth = 2.5f
                    )
                    drawLine(
                        color = Color(0xFF00E5FF).copy(alpha = 0.12f),
                        start = Offset(w * 0.48f, h * 0.14f),
                        end = Offset(w * 0.56f, h * 0.18f),
                        strokeWidth = 2.5f
                    )
                    drawLine(
                        color = Color(0xFF00E5FF).copy(alpha = 0.12f),
                        start = Offset(w * 0.56f, h * 0.18f),
                        end = Offset(w, h * 0.18f),
                        strokeWidth = 2.5f
                    )
                    // 3 subtle status LEDs (crimson / gold / emerald)
                    drawCircle(color = Color(0xFFFF3B4E).copy(alpha = 0.28f), radius = 7f, center = Offset(w * 0.12f, h * 0.115f))
                    drawCircle(color = Color(0xFFFFD447).copy(alpha = 0.26f), radius = 6f, center = Offset(w * 0.17f, h * 0.115f))
                    drawCircle(color = Color(0xFF00E5FF).copy(alpha = 0.28f), radius = 6f, center = Offset(w * 0.22f, h * 0.115f))
                }
                AmorThemePreset.MINECRAFT_CRAFT -> {
                    // Subtle floating voxel squares
                    for (i in 0..8) {
                        val bx = ((i * 89 + 19) % 100) / 100f * w
                        val by = ((i * 53 + 11) % 100) / 100f * h + sin(drift + i) * 5f
                        val s = 14f + (i % 3) * 6f
                        drawRect(
                            color = (if (i % 3 == 0) Color(0xFF4CAF50) else Color(0xFF3CE0D0)).copy(alpha = 0.09f),
                            topLeft = Offset(bx, by),
                            size = Size(s, s)
                        )
                    }
                }
                AmorThemePreset.CHERRY_GARDEN -> {
                    // Soft drifting sakura petals
                    for (i in 0..10) {
                        val px = ((i * 79 + 17) % 100) / 100f * w + sin(drift + i) * 12f
                        val py = ((i * 61 + 23) % 100) / 100f * h
                        drawOval(
                            color = Color(0xFFFF85B3).copy(alpha = 0.20f),
                            topLeft = Offset(px, py),
                            size = Size(12f, 7f)
                        )
                    }
                }
                AmorThemePreset.LIQUID_GLASS -> {
                    // Luminous refractive aurora caustics + glass specular streaks
                    drawCircle(
                        color = Color(0xFFF472B6).copy(alpha = 0.34f),
                        radius = w * 0.36f,
                        center = Offset(w * 0.80f + cos(drift) * 18f, h * 0.28f)
                    )
                    drawCircle(
                        color = Color(0xFF67E8F9).copy(alpha = 0.28f),
                        radius = w * 0.30f,
                        center = Offset(w * 0.24f - cos(drift) * 14f, h * 0.84f)
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(w * 0.08f + sin(drift) * 14f, -40f),
                        end = Offset(w * 0.78f + sin(drift) * 14f, h * 0.58f),
                        strokeWidth = w * 0.14f
                    )
                    drawLine(
                        color = Color(0xFFE0F2FE).copy(alpha = 0.20f),
                        start = Offset(w * 0.32f - cos(drift) * 12f, h * 0.38f),
                        end = Offset(w * 1.08f - cos(drift) * 12f, h + 40f),
                        strokeWidth = w * 0.10f
                    )
                    for (i in 0..5) {
                        val gx = ((i * 73 + 18) % 86 + 7) / 100f * w + sin(drift + i * 0.9f) * 12f
                        val gy = ((i * 61 + 14) % 84 + 8) / 100f * h + cos(drift + i * 0.7f) * 10f
                        val radius = 26f + (i % 3) * 16f
                        val tint = if (i % 2 == 0) Color(0xFF7DD3FC).copy(alpha = 0.24f) else Color.White.copy(alpha = 0.22f)
                        drawCircle(color = tint, radius = radius, center = Offset(gx, gy))
                        drawCircle(
                            color = Color.White.copy(alpha = 0.72f),
                            radius = radius,
                            center = Offset(gx, gy),
                            style = Stroke(width = 2.0f)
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

internal fun buildCornerWebPath(
    origin: Offset,
    startAngleDeg: Float,
    endAngleDeg: Float,
    maxRadius: Float,
    rings: Int = 5,
    spokes: Int = 6
): Path = Path().apply {
    val safeSpokes = spokes.coerceAtLeast(3)
    val safeRings = rings.coerceAtLeast(2)
    val spokeAngles = FloatArray(safeSpokes) { i ->
        val t = i.toFloat() / (safeSpokes - 1)
        Math.toRadians((startAngleDeg + (endAngleDeg - startAngleDeg) * t).toDouble()).toFloat()
    }
    // Radial spokes
    for (angle in spokeAngles) {
        moveTo(origin.x, origin.y)
        lineTo(
            origin.x + cos(angle) * maxRadius,
            origin.y + sin(angle) * maxRadius
        )
    }
    // Scalloped concentric rings
    for (r in 1..safeRings) {
        val radius = maxRadius * (r.toFloat() / safeRings)
        for (i in 0 until safeSpokes - 1) {
            val a1 = spokeAngles[i]
            val a2 = spokeAngles[i + 1]
            val x1 = origin.x + cos(a1) * radius
            val y1 = origin.y + sin(a1) * radius
            val x2 = origin.x + cos(a2) * radius
            val y2 = origin.y + sin(a2) * radius
            val midAngle = (a1 + a2) * 0.5f
            val sag = radius * 0.86f
            val cx = origin.x + cos(midAngle) * sag
            val cy = origin.y + sin(midAngle) * sag
            moveTo(x1, y1)
            quadraticTo(cx, cy, x2, y2)
        }
    }
}

internal fun buildFullSpiderWebPath(
    center: Offset,
    maxRadius: Float,
    rings: Int = 4,
    spokes: Int = 10
): Path = Path().apply {
    val safeSpokes = spokes.coerceAtLeast(6)
    val safeRings = rings.coerceAtLeast(2)
    val angles = FloatArray(safeSpokes) { i ->
        (2.0 * Math.PI * i / safeSpokes).toFloat()
    }
    for (angle in angles) {
        moveTo(center.x, center.y)
        lineTo(
            center.x + cos(angle) * maxRadius,
            center.y + sin(angle) * maxRadius
        )
    }
    for (r in 1..safeRings) {
        val radius = maxRadius * (r.toFloat() / safeRings)
        for (i in 0 until safeSpokes) {
            val a1 = angles[i]
            val a2 = angles[(i + 1) % safeSpokes]
            val x1 = center.x + cos(a1) * radius
            val y1 = center.y + sin(a1) * radius
            val x2 = center.x + cos(a2) * radius
            val y2 = center.y + sin(a2) * radius
            val midAngle = a1 + (Math.PI.toFloat() / safeSpokes)
            val sag = radius * 0.84f
            moveTo(x1, y1)
            quadraticTo(
                center.x + cos(midAngle) * sag,
                center.y + sin(midAngle) * sag,
                x2,
                y2
            )
        }
    }
}

internal fun buildSymbioteVeinPath(w: Float, h: Float): Path = Path().apply {
    // Minimalist organic symbiote tendrils from top-left, top-right, and lower edges
    moveTo(0f, h * 0.08f)
    cubicTo(w * 0.18f, h * 0.14f, w * 0.12f, h * 0.28f, w * 0.30f, h * 0.34f)
    moveTo(w * 0.14f, h * 0.18f)
    quadraticTo(w * 0.28f, h * 0.12f, w * 0.38f, h * 0.22f)
    moveTo(w * 0.18f, h * 0.26f)
    quadraticTo(w * 0.14f, h * 0.39f, w * 0.22f, h * 0.46f)

    moveTo(w, h * 0.16f)
    cubicTo(w * 0.82f, h * 0.24f, w * 0.90f, h * 0.40f, w * 0.72f, h * 0.48f)
    moveTo(w * 0.86f, h * 0.28f)
    quadraticTo(w * 0.74f, h * 0.20f, w * 0.66f, h * 0.29f)

    moveTo(w * 0.04f, h * 0.84f)
    cubicTo(w * 0.22f, h * 0.72f, w * 0.36f, h * 0.80f, w * 0.50f, h * 0.66f)
    moveTo(w * 0.24f, h * 0.76f)
    quadraticTo(w * 0.28f, h * 0.88f, w * 0.42f, h * 0.92f)

    moveTo(w, h * 0.74f)
    cubicTo(w * 0.80f, h * 0.68f, w * 0.76f, h * 0.86f, w * 0.58f, h * 0.88f)
    moveTo(w * 0.82f, h * 0.76f)
    quadraticTo(w * 0.88f, h * 0.88f, w * 0.78f, h * 0.96f)
}

