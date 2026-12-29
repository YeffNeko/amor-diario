package com.example.amordiario.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.amordiario.data.PetGrowthStage
import com.example.amordiario.data.PetOutfit
import com.example.amordiario.data.PetSpecies
import kotlin.math.cos
import kotlin.math.sin

private data class PetPalette(
    val body: Color,
    val secondary: Color,
    val accent: Color,
    val cheek: Color = Color(0xFFFF9EB5),
    val outline: Color = Color(0xFF4A333D)
)

private fun paletteFor(species: PetSpecies): PetPalette = when (species) {
    PetSpecies.CHICK -> PetPalette(Color(0xFFFFDE59), Color(0xFFFFF3B0), Color(0xFFFF8C42))
    PetSpecies.KITTY -> PetPalette(Color(0xFFFFE5D9), Color(0xFFFFFFFF), Color(0xFFFF8FAB))
    PetSpecies.PUPPY -> PetPalette(Color(0xFFD99B66), Color(0xFFFFE8D6), Color(0xFF8D5524))
    PetSpecies.BUNNY -> PetPalette(Color(0xFFFAF3F7), Color(0xFFFFD6E5), Color(0xFFFF7AA2))
    PetSpecies.BEAR -> PetPalette(Color(0xFFA47148), Color(0xFFE7C8A9), Color(0xFF5C3A21))
    PetSpecies.FOX -> PetPalette(Color(0xFFF3722C), Color(0xFFFFF8F0), Color(0xFF3D2C2E))
    PetSpecies.PANDA -> PetPalette(Color(0xFFF8F9FA), Color(0xFF2B2D42), Color(0xFF2B2D42))
    PetSpecies.KOALA -> PetPalette(Color(0xFF9EA7B3), Color(0xFFE8ECF1), Color(0xFF3D405B))
    PetSpecies.PENGUIN -> PetPalette(Color(0xFF354F73), Color(0xFFFDFEFF), Color(0xFFFFA62B))
    PetSpecies.OTTER -> PetPalette(Color(0xFF8C6249), Color(0xFFF4DEC8), Color(0xFF4F3424))
    PetSpecies.LION -> PetPalette(Color(0xFFF6BD60), Color(0xFFFFEAC2), Color(0xFFC86D3B))
    PetSpecies.HAMSTER -> PetPalette(Color(0xFFF7B267), Color(0xFFFFF1E0), Color(0xFFE07A5F))
    PetSpecies.OWL -> PetPalette(Color(0xFF8A658E), Color(0xFFF3DFEC), Color(0xFFFFB703))
    PetSpecies.DINO -> PetPalette(Color(0xFF6BCB77), Color(0xFFC7F9CC), Color(0xFFFF9F1C))
    PetSpecies.SEAL -> PetPalette(Color(0xFF9EB4C2), Color(0xFFEBF2F6), Color(0xFF5D7686), cheek = Color(0xFFFFB3C6))
    PetSpecies.WOLF -> PetPalette(Color(0xFF6B7785), Color(0xFFEFF3F8), Color(0xFF3A4452), cheek = Color(0xFFFFAEC0))
    PetSpecies.FROG -> PetPalette(Color(0xFF52B788), Color(0xFFD8F3DC), Color(0xFF2D6A4F), cheek = Color(0xFFFF9EB5))
    PetSpecies.DOLPHIN -> PetPalette(Color(0xFF4EA8DE), Color(0xFFF0F9FF), Color(0xFF1D6FA5), cheek = Color(0xFFFFB5C8))
    PetSpecies.TIGER -> PetPalette(Color(0xFFFF8C42), Color(0xFFFFF3E0), Color(0xFF2D1E17), cheek = Color(0xFFFFA5B5))
    PetSpecies.ELEPHANT -> PetPalette(Color(0xFF8D99AE), Color(0xFFEDF2F4), Color(0xFF5C677D), cheek = Color(0xFFFFCAD4))
}

@Composable
fun CustomPetCanvas(
    species: PetSpecies,
    outfit: PetOutfit,
    stage: PetGrowthStage = PetGrowthStage.COMPANION,
    status: String = "active", // "active", "hungry", "runaway", "deceased"
    activeAction: String = "idle",
    isSick: Boolean = false,
    animPhase: Float = 0f,
    sizeDp: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        if (status == "runaway") {
            drawRunawayNest(w, h, cx)
            return@Canvas
        }

        val scale = when (stage) {
            PetGrowthStage.BABY -> 0.84f
            PetGrowthStage.JUVENILE -> 0.90f
            PetGrowthStage.COMPANION -> 0.95f
            PetGrowthStage.GUARDIAN -> 1.00f
        }

        val r = (minOf(w, h) * 0.255f) * scale
        val headY = h * 0.50f
        val bodyY = headY + r * 1.18f
        val neckY = headY + r * 0.78f
        val rawPal = paletteFor(species)
        val pal = when {
            status == "deceased" -> rawPal.copy(
                body = rawPal.body.copy(alpha = 0.65f),
                secondary = rawPal.secondary.copy(alpha = 0.72f),
                accent = rawPal.accent.copy(alpha = 0.65f),
                cheek = Color(0xFFD8D8E6)
            )
            isSick || activeAction == "sick" -> rawPal.copy(
                body = androidx.compose.ui.graphics.lerp(rawPal.body, Color(0xFF9EC5A8), 0.36f),
                secondary = androidx.compose.ui.graphics.lerp(rawPal.secondary, Color(0xFFD4E7D7), 0.35f),
                cheek = Color(0xFFC0CA9A)
            )
            else -> rawPal
        }

        // Subtle shadow at base
        drawOval(
            color = Color.Black.copy(alpha = 0.10f),
            topLeft = Offset(cx - r * 1.05f, bodyY + r * 0.62f),
            size = Size(r * 2.1f, r * 0.34f)
        )

        if (status == "deceased" || outfit == PetOutfit.ANGEL_WINGS) {
            drawAngelWings(cx, bodyY - r * 0.1f, r)
        }
        if (status != "deceased" && outfit == PetOutfit.HERO_CAPE) {
            val cape = Path().apply {
                moveTo(cx - r * 0.62f, neckY - r * 0.04f)
                lineTo(cx - r * 1.18f, bodyY + r * 0.68f)
                quadraticTo(cx, bodyY + r * 0.88f, cx + r * 1.18f, bodyY + r * 0.68f)
                lineTo(cx + r * 0.62f, neckY - r * 0.04f)
                close()
            }
            drawPath(cape, color = Color(0xFFD90429))
            drawPath(cape, color = Color(0xFF8D0801), style = Stroke(width = r * 0.04f))
        }

        // Back / Ears layer
        drawSpeciesEarsAndBack(species, cx, headY, bodyY, r, pal)

        // Torso / Body
        drawOval(
            color = pal.body,
            topLeft = Offset(cx - r * 0.82f, bodyY - r * 0.55f),
            size = Size(r * 1.64f, r * 1.32f)
        )
        drawOval(
            color = pal.outline.copy(alpha = 0.25f),
            topLeft = Offset(cx - r * 0.82f, bodyY - r * 0.55f),
            size = Size(r * 1.64f, r * 1.32f),
            style = Stroke(width = r * 0.06f)
        )

        // Belly / Cream patch
        drawOval(
            color = pal.secondary,
            topLeft = Offset(cx - r * 0.48f, bodyY - r * 0.28f),
            size = Size(r * 0.96f, r * 0.90f)
        )

        // Cute paws / wings
        drawPawsOrWings(species, cx, bodyY, r, pal)

        // Lion mane sits behind head
        if (species == PetSpecies.LION) {
            val petalCount = 12
            for (i in 0 until petalCount) {
                val angle = (i * (360f / petalCount)) * (Math.PI / 180.0)
                val mx = cx + (r * 0.92f * cos(angle)).toFloat()
                val my = headY + (r * 0.92f * sin(angle)).toFloat()
                drawCircle(color = pal.accent, radius = r * 0.34f, center = Offset(mx, my))
            }
        }

        // Head base
        drawOval(
            color = pal.body,
            topLeft = Offset(cx - r * 1.02f, headY - r * 0.90f),
            size = Size(r * 2.04f, r * 1.82f)
        )
        drawOval(
            color = pal.outline.copy(alpha = 0.25f),
            topLeft = Offset(cx - r * 1.02f, headY - r * 0.90f),
            size = Size(r * 2.04f, r * 1.82f),
            style = Stroke(width = r * 0.06f)
        )

        // Species face markings (panda patches, fox cheeks, penguin mask, etc.)
        drawSpeciesFaceMarkings(species, cx, headY, r, pal)

        // Eyes & Expression
        val eyeOffsetX = r * 0.40f
        val eyeY = headY - r * 0.06f
        val eyeR = r * 0.145f

        when {
            status == "deceased" || activeAction == "sleeping" -> {
                // Peaceful closed curved eyes
                listOf(-1f, 1f).forEach { dir ->
                    val ex = cx + eyeOffsetX * dir
                    drawArc(
                        color = pal.outline,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(ex - eyeR, eyeY - eyeR * 0.4f),
                        size = Size(eyeR * 2f, eyeR * 1.1f),
                        style = Stroke(width = r * 0.08f, cap = StrokeCap.Round)
                    )
                }
            }
            status == "hungry" || isSick || activeAction == "sick" -> {
                listOf(-1f, 1f).forEach { dir ->
                    val ex = cx + eyeOffsetX * dir
                    drawCircle(color = pal.outline, radius = eyeR, center = Offset(ex, eyeY))
                    drawCircle(
                        color = Color.White,
                        radius = eyeR * 0.34f,
                        center = Offset(ex - eyeR * 0.26f, eyeY - eyeR * 0.26f)
                    )
                    // Worried eyebrow slant
                    drawLine(
                        color = pal.outline,
                        start = Offset(ex - eyeR * 1.1f, eyeY - eyeR * (if (dir < 0) 1.0f else 1.55f)),
                        end = Offset(ex + eyeR * 1.1f, eyeY - eyeR * (if (dir < 0) 1.55f else 1.0f)),
                        strokeWidth = r * 0.07f,
                        cap = StrokeCap.Round
                    )
                }
            }
            else -> {
                // Rosy cheeks
                drawOval(
                    color = pal.cheek.copy(alpha = 0.65f),
                    topLeft = Offset(cx - r * 0.72f, headY + r * 0.12f),
                    size = Size(r * 0.32f, r * 0.20f)
                )
                drawOval(
                    color = pal.cheek.copy(alpha = 0.65f),
                    topLeft = Offset(cx + r * 0.40f, headY + r * 0.12f),
                    size = Size(r * 0.32f, r * 0.20f)
                )
                // Glossy bright eyes
                listOf(-1f, 1f).forEach { dir ->
                    val ex = cx + eyeOffsetX * dir
                    drawCircle(color = Color(0xFF2B2028), radius = eyeR, center = Offset(ex, eyeY))
                    drawCircle(
                        color = Color.White,
                        radius = eyeR * 0.38f,
                        center = Offset(ex - eyeR * 0.3f, eyeY - eyeR * 0.3f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.75f),
                        radius = eyeR * 0.16f,
                        center = Offset(ex + eyeR * 0.25f, eyeY + eyeR * 0.25f)
                    )
                }
            }
        }

        // Nose / Beak / Mouth
        drawSpeciesMuzzleAndMouth(species, cx, headY, r, pal, isHungry = status == "hungry")

        // Properly aligned & symmetrical outfit layer
        if (status == "deceased") {
            // Golden floating halo centered directly above head
            drawOval(
                color = Color(0xFFFFD54F),
                topLeft = Offset(cx - r * 0.56f, headY - r * 1.38f),
                size = Size(r * 1.12f, r * 0.30f),
                style = Stroke(width = r * 0.11f)
            )
        } else {
            drawCenteredOutfit(outfit, cx, headY, neckY, r, eyeOffsetX, eyeY)
            drawPet91Overlay(activeAction, isSick, animPhase, cx, headY, bodyY, r)
        }
    }
}

private fun DrawScope.drawPet91Overlay(
    activeAction: String,
    isSick: Boolean,
    phase: Float,
    cx: Float,
    headY: Float,
    bodyY: Float,
    r: Float
) {
    val wave = sin(phase * 6.28318f)
    when {
        activeAction == "bathing" -> {
            // Rising soap bubbles + foam cap
            val bubbles = listOf(
                Triple(-1.05f, -0.45f, 0.20f),
                Triple(1.08f, -0.25f, 0.24f),
                Triple(-0.82f, 0.72f, 0.18f),
                Triple(0.86f, 0.85f, 0.22f),
                Triple(0.05f, -1.25f, 0.17f)
            )
            bubbles.forEachIndexed { idx, (bx, by, br) ->
                val lift = ((phase + idx * 0.19f) % 1f) * r * 0.48f
                val center = Offset(cx + r * bx, headY + r * by - lift)
                drawCircle(color = Color(0x99E0F7FA), radius = r * br, center = center)
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = r * br,
                    center = center,
                    style = Stroke(width = r * 0.045f)
                )
                drawCircle(
                    color = Color.White,
                    radius = r * br * 0.28f,
                    center = center + Offset(-r * br * 0.3f, -r * br * 0.3f)
                )
            }
            // Foam puffs atop head
            listOf(-0.32f, 0f, 0.32f).forEach { fx ->
                drawCircle(
                    color = Color(0xEFFFFFFF),
                    radius = r * 0.24f,
                    center = Offset(cx + r * fx, headY - r * 0.88f)
                )
            }
        }
        activeAction == "eating" -> {
            // Animated cookie/treat bobbing by mouth + crumbs
            val treatCenter = Offset(cx + r * 0.44f, headY + r * 0.36f + wave * r * 0.10f)
            drawCircle(color = Color(0xFFFF6B8B), radius = r * 0.25f, center = treatCenter)
            drawCircle(color = Color(0xFFFFD1DC), radius = r * 0.08f, center = treatCenter + Offset(-r * 0.06f, -r * 0.06f))
            listOf(-0.18f, 0.18f, 0.35f).forEachIndexed { i, dx ->
                val cy = treatCenter.y + r * (0.28f + ((phase + i * 0.3f) % 1f) * 0.32f)
                drawCircle(color = Color(0xFFFFB74D), radius = r * 0.06f, center = Offset(treatCenter.x + r * dx, cy))
            }
        }
        activeAction == "playing" -> {
            // Cheerful sparkles orbiting around pet
            listOf(-1.15f to -0.6f, 1.15f to -0.5f, 0f to -1.35f).forEachIndexed { i, (sx, sy) ->
                val pulse = 0.7f + 0.35f * sin((phase + i * 0.33f) * 6.28318f)
                val center = Offset(cx + r * sx, headY + r * sy + wave * r * 0.14f)
                drawCircle(color = Color(0xFFFFD54F), radius = r * 0.14f * pulse, center = center)
                drawCircle(color = Color.White, radius = r * 0.06f * pulse, center = center)
            }
        }
        activeAction == "curing" -> {
            // Healing green/pink halo sparkles
            listOf(-0.95f to -0.65f, 0.95f to -0.65f, 0f to -1.30f).forEachIndexed { i, (hx, hy) ->
                val lift = ((phase + i * 0.25f) % 1f) * r * 0.38f
                val center = Offset(cx + r * hx, headY + r * hy - lift)
                drawLine(
                    color = Color(0xFF2ECC71),
                    start = center + Offset(-r * 0.14f, 0f),
                    end = center + Offset(r * 0.14f, 0f),
                    strokeWidth = r * 0.09f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF2ECC71),
                    start = center + Offset(0f, -r * 0.14f),
                    end = center + Offset(0f, r * 0.14f),
                    strokeWidth = r * 0.09f,
                    cap = StrokeCap.Round
                )
            }
        }
        activeAction == "sleeping" -> {
            // Floating cozy sleep dots / moon
            val drift = (phase % 1f) * r * 0.45f
            drawCircle(color = Color(0xFFB39DDB), radius = r * 0.12f, center = Offset(cx + r * 0.85f, headY - r * 0.95f - drift))
            drawCircle(color = Color(0xFFD1C4E9), radius = r * 0.08f, center = Offset(cx + r * 1.12f, headY - r * 1.20f - drift * 0.7f))
        }
        isSick || activeAction == "sick" -> {
            // Little thermometer leaning out from cheek + sweat drop
            drawLine(
                color = Color.White,
                start = Offset(cx + r * 0.15f, headY + r * 0.36f),
                end = Offset(cx + r * 0.85f, headY + r * 0.56f),
                strokeWidth = r * 0.14f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE53935),
                start = Offset(cx + r * 0.32f, headY + r * 0.41f),
                end = Offset(cx + r * 0.82f, headY + r * 0.55f),
                strokeWidth = r * 0.06f,
                cap = StrokeCap.Round
            )
            drawCircle(color = Color(0xFFE53935), radius = r * 0.10f, center = Offset(cx + r * 0.85f, headY + r * 0.56f))
            // Cold sweat droplet
            val dropY = headY - r * 0.45f + (phase % 1f) * r * 0.25f
            drawOval(
                color = Color(0xFF4FC3F7),
                topLeft = Offset(cx - r * 1.02f, dropY),
                size = Size(r * 0.18f, r * 0.26f)
            )
        }
    }
}

private fun DrawScope.drawSpeciesEarsAndBack(
    species: PetSpecies,
    cx: Float,
    headY: Float,
    bodyY: Float,
    r: Float,
    pal: PetPalette
) {
    when (species) {
        PetSpecies.CHICK -> {
            // Cute 2-feather tuft centered on top of head
            val tuft = Path().apply {
                moveTo(cx, headY - r * 0.85f)
                quadraticTo(cx - r * 0.25f, headY - r * 1.25f, cx - r * 0.04f, headY - r * 1.12f)
                quadraticTo(cx + r * 0.18f, headY - r * 1.32f, cx + r * 0.14f, headY - r * 0.86f)
                close()
            }
            drawPath(tuft, color = pal.body)
        }
        PetSpecies.KITTY, PetSpecies.FOX, PetSpecies.WOLF -> {
            listOf(-1f, 1f).forEach { dir ->
                val earHeight = if (species == PetSpecies.WOLF) 1.30f else 1.22f
                val outer = Path().apply {
                    moveTo(cx + dir * r * 0.30f, headY - r * 0.72f)
                    lineTo(cx + dir * r * 0.88f, headY - r * earHeight)
                    lineTo(cx + dir * r * 0.96f, headY - r * 0.36f)
                    close()
                }
                drawPath(outer, color = pal.body)
                val inner = Path().apply {
                    moveTo(cx + dir * r * 0.44f, headY - r * 0.68f)
                    lineTo(cx + dir * r * 0.80f, headY - r * (earHeight - 0.18f))
                    lineTo(cx + dir * r * 0.85f, headY - r * 0.46f)
                    close()
                }
                drawPath(
                    inner,
                    color = if (species == PetSpecies.FOX || species == PetSpecies.WOLF) pal.secondary else pal.accent
                )
            }
            if (species == PetSpecies.WOLF) {
                val tuft = Path().apply {
                    moveTo(cx - r * 0.24f, headY - r * 0.82f)
                    lineTo(cx - r * 0.08f, headY - r * 1.12f)
                    lineTo(cx + r * 0.04f, headY - r * 0.92f)
                    lineTo(cx + r * 0.18f, headY - r * 1.14f)
                    lineTo(cx + r * 0.24f, headY - r * 0.80f)
                    close()
                }
                drawPath(tuft, color = pal.body)
            }
        }
        PetSpecies.PUPPY -> {
            listOf(-1f, 1f).forEach { dir ->
                rotate(degrees = dir * 18f, pivot = Offset(cx + dir * r * 0.88f, headY - r * 0.28f)) {
                    drawOval(
                        color = pal.accent,
                        topLeft = Offset(cx + dir * r * 0.88f - r * 0.28f, headY - r * 0.36f),
                        size = Size(r * 0.56f, r * 1.02f)
                    )
                }
            }
        }
        PetSpecies.BUNNY -> {
            listOf(-1f, 1f).forEach { dir ->
                rotate(degrees = dir * 10f, pivot = Offset(cx + dir * r * 0.48f, headY - r * 0.72f)) {
                    drawOval(
                        color = pal.body,
                        topLeft = Offset(cx + dir * r * 0.48f - r * 0.25f, headY - r * 1.72f),
                        size = Size(r * 0.50f, r * 1.10f)
                    )
                    drawOval(
                        color = pal.secondary,
                        topLeft = Offset(cx + dir * r * 0.48f - r * 0.14f, headY - r * 1.56f),
                        size = Size(r * 0.28f, r * 0.80f)
                    )
                }
            }
        }
        PetSpecies.BEAR, PetSpecies.PANDA, PetSpecies.KOALA, PetSpecies.HAMSTER, PetSpecies.LION -> {
            val earRadius = if (species == PetSpecies.KOALA) r * 0.44f else r * 0.32f
            val earDistX = if (species == PetSpecies.KOALA) r * 0.90f else r * 0.74f
            val earY = if (species == PetSpecies.KOALA) headY - r * 0.45f else headY - r * 0.68f
            val earOuter = if (species == PetSpecies.PANDA) pal.accent else pal.body
            val earInner = when (species) {
                PetSpecies.PANDA -> Color(0xFF4A4E69)
                PetSpecies.KOALA -> pal.secondary
                PetSpecies.HAMSTER -> pal.cheek
                else -> pal.secondary
            }
            listOf(-1f, 1f).forEach { dir ->
                drawCircle(color = earOuter, radius = earRadius, center = Offset(cx + dir * earDistX, earY))
                drawCircle(color = earInner, radius = earRadius * 0.55f, center = Offset(cx + dir * earDistX, earY))
            }
        }
        PetSpecies.OTTER -> {
            listOf(-1f, 1f).forEach { dir ->
                drawCircle(color = pal.body, radius = r * 0.22f, center = Offset(cx + dir * r * 0.86f, headY - r * 0.42f))
                drawCircle(color = pal.secondary, radius = r * 0.11f, center = Offset(cx + dir * r * 0.86f, headY - r * 0.42f))
            }
        }
        PetSpecies.OWL -> {
            // Feather brow tufts
            listOf(-1f, 1f).forEach { dir ->
                val tuft = Path().apply {
                    moveTo(cx + dir * r * 0.35f, headY - r * 0.70f)
                    lineTo(cx + dir * r * 0.95f, headY - r * 1.05f)
                    lineTo(cx + dir * r * 0.82f, headY - r * 0.45f)
                    close()
                }
                drawPath(tuft, color = pal.body)
            }
        }
        PetSpecies.DINO -> {
            // Cute small side dino tail & back spikes
            val tail = Path().apply {
                moveTo(cx + r * 0.60f, bodyY + r * 0.38f)
                quadraticTo(cx + r * 1.45f, bodyY + r * 0.30f, cx + r * 1.32f, bodyY + r * 0.02f)
                quadraticTo(cx + r * 0.98f, bodyY + r * 0.14f, cx + r * 0.68f, bodyY + r * 0.12f)
                close()
            }
            drawPath(tail, color = pal.body)
            // Back spikes neatly aligned along right curve
            listOf(0.15f, 0.42f).forEach { t ->
                val spX = cx + r * (0.95f + t * 0.22f)
                val spY = bodyY - r * (0.18f - t * 0.32f)
                val spike = Path().apply {
                    moveTo(spX - r * 0.12f, spY)
                    lineTo(spX + r * 0.16f, spY - r * 0.18f)
                    lineTo(spX - r * 0.04f, spY + r * 0.18f)
                    close()
                }
                drawPath(spike, color = pal.accent)
            }
        }
        PetSpecies.SEAL -> {
            // Cute seal side flippers & tiny tail fluke
            listOf(-1f, 1f).forEach { dir ->
                rotate(degrees = dir * 24f, pivot = Offset(cx + dir * r * 0.85f, bodyY + r * 0.16f)) {
                    drawOval(
                        color = pal.accent,
                        topLeft = Offset(cx + dir * r * 0.85f - r * 0.24f, bodyY + r * 0.04f),
                        size = Size(r * 0.48f, r * 0.28f)
                    )
                }
            }
        }
        PetSpecies.FROG -> {
            // Cute protruding top-of-head frog eye bumps
            listOf(-1f, 1f).forEach { dir ->
                drawCircle(
                    color = pal.body,
                    radius = r * 0.34f,
                    center = Offset(cx + dir * r * 0.56f, headY - r * 0.72f)
                )
                drawCircle(
                    color = pal.secondary,
                    radius = r * 0.18f,
                    center = Offset(cx + dir * r * 0.56f, headY - r * 0.76f)
                )
            }
        }
        PetSpecies.DOLPHIN -> {
            // Cute curved dorsal fin atop head + side ocean flippers
            val fin = Path().apply {
                moveTo(cx - r * 0.18f, headY - r * 0.82f)
                quadraticTo(cx + r * 0.06f, headY - r * 1.44f, cx + r * 0.30f, headY - r * 0.82f)
                close()
            }
            drawPath(fin, color = pal.accent)
            listOf(-1f, 1f).forEach { dir ->
                rotate(degrees = dir * 26f, pivot = Offset(cx + dir * r * 0.86f, bodyY + r * 0.12f)) {
                    drawOval(
                        color = pal.accent,
                        topLeft = Offset(cx + dir * r * 0.86f - r * 0.26f, bodyY),
                        size = Size(r * 0.52f, r * 0.26f)
                    )
                }
            }
        }
        PetSpecies.TIGER -> {
            // Rounded tiger ears with dark rim & cream inner ear
            listOf(-1f, 1f).forEach { dir ->
                val ex = cx + dir * r * 0.72f
                val ey = headY - r * 0.68f
                drawCircle(color = pal.accent, radius = r * 0.33f, center = Offset(ex, ey))
                drawCircle(color = pal.body, radius = r * 0.26f, center = Offset(ex, ey + r * 0.02f))
                drawCircle(color = pal.secondary, radius = r * 0.15f, center = Offset(ex, ey + r * 0.03f))
            }
        }
        PetSpecies.ELEPHANT -> {
            // Big adorable floppy elephant ears with dusty-pink inner patch
            listOf(-1f, 1f).forEach { dir ->
                rotate(degrees = dir * 10f, pivot = Offset(cx + dir * r * 0.92f, headY - r * 0.12f)) {
                    drawOval(
                        color = pal.body,
                        topLeft = Offset(cx + dir * r * 1.06f - r * 0.42f, headY - r * 0.62f),
                        size = Size(r * 0.84f, r * 1.12f)
                    )
                    drawOval(
                        color = pal.cheek.copy(alpha = 0.78f),
                        topLeft = Offset(cx + dir * r * 1.04f - r * 0.26f, headY - r * 0.40f),
                        size = Size(r * 0.52f, r * 0.72f)
                    )
                }
            }
        }
        PetSpecies.PENGUIN -> Unit
    }
}

private fun DrawScope.drawPawsOrWings(
    species: PetSpecies,
    cx: Float,
    bodyY: Float,
    r: Float,
    pal: PetPalette
) {
    val armColor = if (species == PetSpecies.PANDA) pal.accent else pal.body
    listOf(-1f, 1f).forEach { dir ->
        rotate(degrees = dir * 22f, pivot = Offset(cx + dir * r * 0.72f, bodyY - r * 0.18f)) {
            drawOval(
                color = armColor,
                topLeft = Offset(cx + dir * r * 0.72f - r * 0.20f, bodyY - r * 0.22f),
                size = Size(r * 0.40f, r * 0.62f)
            )
        }
        // Bottom feet
        drawOval(
            color = if (species == PetSpecies.CHICK || species == PetSpecies.PENGUIN) pal.accent else armColor,
            topLeft = Offset(cx + dir * r * 0.38f - r * 0.22f, bodyY + r * 0.56f),
            size = Size(r * 0.44f, r * 0.24f)
        )
    }
}

private fun DrawScope.drawSpeciesFaceMarkings(
    species: PetSpecies,
    cx: Float,
    headY: Float,
    r: Float,
    pal: PetPalette
) {
    when (species) {
        PetSpecies.PANDA -> {
            listOf(-1f, 1f).forEach { dir ->
                rotate(degrees = dir * -16f, pivot = Offset(cx + dir * r * 0.40f, headY - r * 0.04f)) {
                    drawOval(
                        color = pal.accent,
                        topLeft = Offset(cx + dir * r * 0.40f - r * 0.26f, headY - r * 0.28f),
                        size = Size(r * 0.52f, r * 0.44f)
                    )
                }
            }
        }
        PetSpecies.FOX, PetSpecies.WOLF -> {
            listOf(-1f, 1f).forEach { dir ->
                val cheek = Path().apply {
                    moveTo(cx, headY + r * 0.22f)
                    quadraticTo(cx + dir * r * 0.52f, headY + r * 0.10f, cx + dir * r * 0.96f, headY + r * 0.28f)
                    quadraticTo(cx + dir * r * 0.68f, headY + r * 0.88f, cx, headY + r * 0.88f)
                    close()
                }
                drawPath(cheek, color = pal.secondary)
            }
            if (species == PetSpecies.WOLF) {
                val browMask = Path().apply {
                    moveTo(cx, headY - r * 0.40f)
                    quadraticTo(cx - r * 0.32f, headY - r * 0.60f, cx - r * 0.52f, headY - r * 0.24f)
                    quadraticTo(cx - r * 0.20f, headY - r * 0.12f, cx, headY - r * 0.16f)
                    quadraticTo(cx + r * 0.20f, headY - r * 0.12f, cx + r * 0.52f, headY - r * 0.24f)
                    quadraticTo(cx + r * 0.32f, headY - r * 0.60f, cx, headY - r * 0.40f)
                    close()
                }
                drawPath(browMask, color = pal.accent.copy(alpha = 0.28f))
            }
        }
        PetSpecies.PENGUIN -> {
            listOf(-1f, 1f).forEach { dir ->
                drawCircle(
                    color = pal.secondary,
                    radius = r * 0.45f,
                    center = Offset(cx + dir * r * 0.34f, headY + r * 0.04f)
                )
            }
            drawOval(
                color = pal.secondary,
                topLeft = Offset(cx - r * 0.58f, headY + r * 0.10f),
                size = Size(r * 1.16f, r * 0.72f)
            )
        }
        PetSpecies.OWL -> {
            listOf(-1f, 1f).forEach { dir ->
                drawCircle(
                    color = pal.secondary,
                    radius = r * 0.35f,
                    center = Offset(cx + dir * r * 0.38f, headY - r * 0.05f)
                )
            }
        }
        PetSpecies.PUPPY, PetSpecies.BEAR, PetSpecies.OTTER, PetSpecies.HAMSTER, PetSpecies.LION, PetSpecies.SEAL -> {
            drawOval(
                color = pal.secondary,
                topLeft = Offset(cx - r * 0.46f, headY + r * 0.04f),
                size = Size(r * 0.92f, r * 0.64f)
            )
            if (species == PetSpecies.SEAL) {
                listOf(-1f, 1f).forEach { dir ->
                    drawLine(
                        color = pal.accent.copy(alpha = 0.72f),
                        start = Offset(cx + dir * r * 0.26f, headY + r * 0.28f),
                        end = Offset(cx + dir * r * 0.66f, headY + r * 0.24f),
                        strokeWidth = (r * 0.045f).coerceAtLeast(1.5f)
                    )
                    drawLine(
                        color = pal.accent.copy(alpha = 0.72f),
                        start = Offset(cx + dir * r * 0.26f, headY + r * 0.36f),
                        end = Offset(cx + dir * r * 0.62f, headY + r * 0.42f),
                        strokeWidth = (r * 0.045f).coerceAtLeast(1.5f)
                    )
                }
            }
        }
        PetSpecies.TIGER -> {
            // Cream muzzle + iconic forehead & side stripes
            drawOval(
                color = pal.secondary,
                topLeft = Offset(cx - r * 0.46f, headY + r * 0.06f),
                size = Size(r * 0.92f, r * 0.60f)
            )
            val stripeW = (r * 0.09f).coerceAtLeast(2f)
            listOf(-0.24f, 0f, 0.24f).forEach { sx ->
                drawLine(
                    color = pal.accent,
                    start = Offset(cx + r * sx, headY - r * 0.78f),
                    end = Offset(cx + r * (sx * 0.72f), headY - r * 0.44f),
                    strokeWidth = stripeW,
                    cap = StrokeCap.Round
                )
            }
            listOf(-1f, 1f).forEach { dir ->
                drawLine(
                    color = pal.accent,
                    start = Offset(cx + dir * r * 0.96f, headY - r * 0.14f),
                    end = Offset(cx + dir * r * 0.68f, headY - r * 0.06f),
                    strokeWidth = stripeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = pal.accent,
                    start = Offset(cx + dir * r * 0.94f, headY + r * 0.10f),
                    end = Offset(cx + dir * r * 0.66f, headY + r * 0.14f),
                    strokeWidth = stripeW,
                    cap = StrokeCap.Round
                )
            }
        }
        PetSpecies.DOLPHIN -> {
            // Soft pearl lower-face & belly contrast
            drawOval(
                color = pal.secondary,
                topLeft = Offset(cx - r * 0.74f, headY + r * 0.06f),
                size = Size(r * 1.48f, r * 0.74f)
            )
        }
        PetSpecies.FROG -> {
            // Soft pale-green lower face curve
            drawOval(
                color = pal.secondary.copy(alpha = 0.72f),
                topLeft = Offset(cx - r * 0.68f, headY + r * 0.22f),
                size = Size(r * 1.36f, r * 0.56f)
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawSpeciesMuzzleAndMouth(
    species: PetSpecies,
    cx: Float,
    headY: Float,
    r: Float,
    pal: PetPalette,
    isHungry: Boolean
) {
    when (species) {
        PetSpecies.CHICK, PetSpecies.PENGUIN, PetSpecies.OWL -> {
            val beak = Path().apply {
                moveTo(cx - r * 0.16f, headY + r * 0.12f)
                lineTo(cx + r * 0.16f, headY + r * 0.12f)
                lineTo(cx, headY + r * (if (isHungry) 0.42f else 0.34f))
                close()
            }
            drawPath(beak, color = pal.accent)
            if (isHungry) {
                drawOval(
                    color = Color(0xFFD62828),
                    topLeft = Offset(cx - r * 0.09f, headY + r * 0.24f),
                    size = Size(r * 0.18f, r * 0.14f)
                )
            }
        }
        PetSpecies.DINO -> {
            // Nostrils + wide friendly dino smile
            drawCircle(color = pal.outline, radius = r * 0.045f, center = Offset(cx - r * 0.12f, headY + r * 0.12f))
            drawCircle(color = pal.outline, radius = r * 0.045f, center = Offset(cx + r * 0.12f, headY + r * 0.12f))
            drawCuteMouth(cx, headY + r * 0.22f, r, pal.outline, isHungry)
        }
        PetSpecies.FROG -> {
            // Tiny nostrils + wide cheerful frog smile
            drawCircle(color = pal.accent, radius = r * 0.045f, center = Offset(cx - r * 0.14f, headY + r * 0.16f))
            drawCircle(color = pal.accent, radius = r * 0.045f, center = Offset(cx + r * 0.14f, headY + r * 0.16f))
            drawArc(
                color = pal.accent,
                startAngle = if (isHungry) 200f else 10f,
                sweepAngle = if (isHungry) 140f else 160f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.34f, headY + r * (if (isHungry) 0.34f else 0.18f)),
                size = Size(r * 0.68f, r * 0.32f),
                style = Stroke(width = r * 0.07f, cap = StrokeCap.Round)
            )
        }
        PetSpecies.DOLPHIN -> {
            // Cute rounded dolphin snout + joyful smile
            drawOval(
                color = pal.secondary,
                topLeft = Offset(cx - r * 0.26f, headY + r * 0.08f),
                size = Size(r * 0.52f, r * 0.34f)
            )
            drawOval(
                color = pal.accent.copy(alpha = 0.28f),
                topLeft = Offset(cx - r * 0.26f, headY + r * 0.08f),
                size = Size(r * 0.52f, r * 0.34f),
                style = Stroke(width = r * 0.045f)
            )
            drawArc(
                color = pal.accent,
                startAngle = if (isHungry) 200f else 15f,
                sweepAngle = if (isHungry) 140f else 150f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.22f, headY + r * (if (isHungry) 0.28f else 0.14f)),
                size = Size(r * 0.44f, r * 0.24f),
                style = Stroke(width = r * 0.06f, cap = StrokeCap.Round)
            )
        }
        PetSpecies.ELEPHANT -> {
            // Adorable curled baby elephant trunk
            val trunk = Path().apply {
                moveTo(cx - r * 0.18f, headY + r * 0.04f)
                quadraticTo(cx - r * 0.24f, headY + r * 0.58f, cx + r * 0.06f, headY + r * 0.72f)
                quadraticTo(cx + r * 0.28f, headY + r * 0.76f, cx + r * 0.26f, headY + r * 0.56f)
                quadraticTo(cx + r * 0.14f, headY + r * 0.60f, cx + r * 0.10f, headY + r * 0.48f)
                quadraticTo(cx + r * 0.18f, headY + r * 0.34f, cx + r * 0.18f, headY + r * 0.04f)
                close()
            }
            drawPath(trunk, color = pal.body)
            drawPath(trunk, color = pal.accent.copy(alpha = 0.60f), style = Stroke(width = r * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // Cute trunk creases
            listOf(0.24f, 0.38f).forEach { ty ->
                drawLine(
                    color = pal.accent.copy(alpha = 0.55f),
                    start = Offset(cx - r * 0.10f, headY + r * ty),
                    end = Offset(cx + r * 0.08f, headY + r * ty),
                    strokeWidth = r * 0.04f,
                    cap = StrokeCap.Round
                )
            }
        }
        else -> {
            val noseColor = when (species) {
                PetSpecies.BUNNY, PetSpecies.KITTY, PetSpecies.HAMSTER, PetSpecies.TIGER -> Color(0xFFFF6B9D)
                else -> Color(0xFF2B2028)
            }
            if (species == PetSpecies.KOALA) {
                drawOval(
                    color = noseColor,
                    topLeft = Offset(cx - r * 0.14f, headY + r * 0.02f),
                    size = Size(r * 0.28f, r * 0.36f)
                )
            } else {
                drawOval(
                    color = noseColor,
                    topLeft = Offset(cx - r * 0.13f, headY + r * 0.10f),
                    size = Size(r * 0.26f, r * 0.17f)
                )
            }
            drawCuteMouth(cx, headY + r * 0.28f, r, pal.outline, isHungry)

            if (species == PetSpecies.KITTY || species == PetSpecies.BUNNY || species == PetSpecies.OTTER || species == PetSpecies.TIGER) {
                listOf(-1f, 1f).forEach { dir ->
                    drawLine(
                        color = pal.outline.copy(alpha = 0.55f),
                        start = Offset(cx + dir * r * 0.50f, headY + r * 0.16f),
                        end = Offset(cx + dir * r * 0.92f, headY + r * 0.09f),
                        strokeWidth = r * 0.045f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = pal.outline.copy(alpha = 0.55f),
                        start = Offset(cx + dir * r * 0.50f, headY + r * 0.27f),
                        end = Offset(cx + dir * r * 0.92f, headY + r * 0.32f),
                        strokeWidth = r * 0.045f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCuteMouth(cx: Float, mouthY: Float, r: Float, strokeColor: Color, isHungry: Boolean) {
    if (isHungry) {
        // Little sad/hungry wavy mouth
        drawArc(
            color = strokeColor,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.18f, mouthY + r * 0.04f),
            size = Size(r * 0.36f, r * 0.20f),
            style = Stroke(width = r * 0.065f, cap = StrokeCap.Round)
        )
    } else {
        // W-shaped cat/pet happy smile
        drawArc(
            color = strokeColor,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.20f, mouthY - r * 0.06f),
            size = Size(r * 0.20f, r * 0.18f),
            style = Stroke(width = r * 0.065f, cap = StrokeCap.Round)
        )
        drawArc(
            color = strokeColor,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(cx, mouthY - r * 0.06f),
            size = Size(r * 0.20f, r * 0.18f),
            style = Stroke(width = r * 0.065f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawCenteredOutfit(
    outfit: PetOutfit,
    cx: Float,
    headY: Float,
    neckY: Float,
    r: Float,
    eyeOffsetX: Float,
    eyeY: Float
) {
    when (outfit) {
        PetOutfit.CROWN -> {
            val baseY = headY - r * 0.84f
            val crownPath = Path().apply {
                moveTo(cx - r * 0.48f, baseY)
                lineTo(cx - r * 0.56f, baseY - r * 0.44f)
                lineTo(cx - r * 0.22f, baseY - r * 0.20f)
                lineTo(cx, baseY - r * 0.56f)
                lineTo(cx + r * 0.22f, baseY - r * 0.20f)
                lineTo(cx + r * 0.56f, baseY - r * 0.44f)
                lineTo(cx + r * 0.48f, baseY)
                close()
            }
            drawPath(crownPath, color = Color(0xFFFFCA28))
            drawPath(crownPath, color = Color(0xFFE65100), style = Stroke(width = r * 0.045f, join = StrokeJoin.Round))
            drawCircle(color = Color(0xFFE91E63), radius = r * 0.07f, center = Offset(cx, baseY - r * 0.16f))
            drawCircle(color = Color(0xFF42A5F5), radius = r * 0.055f, center = Offset(cx - r * 0.28f, baseY - r * 0.14f))
            drawCircle(color = Color(0xFF42A5F5), radius = r * 0.055f, center = Offset(cx + r * 0.28f, baseY - r * 0.14f))
        }

        PetOutfit.TOPHAT -> {
            val brimY = headY - r * 0.86f
            // Brim centered on head
            drawRoundRect(
                color = Color(0xFF2D1E2F),
                topLeft = Offset(cx - r * 0.66f, brimY - r * 0.08f),
                size = Size(r * 1.32f, r * 0.16f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
            )
            // Hat crown
            drawRoundRect(
                color = Color(0xFF3E2744),
                topLeft = Offset(cx - r * 0.42f, brimY - r * 0.64f),
                size = Size(r * 0.84f, r * 0.58f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
            )
            // Rose ribbon band
            drawRect(
                color = Color(0xFFE91E63),
                topLeft = Offset(cx - r * 0.42f, brimY - r * 0.20f),
                size = Size(r * 0.84f, r * 0.12f)
            )
        }

        PetOutfit.BOW -> {
            // Centered symmetrical bow right at top-center of head
            val bowY = headY - r * 0.90f
            val leftLoop = Path().apply {
                moveTo(cx, bowY)
                cubicTo(cx - r * 0.48f, bowY - r * 0.34f, cx - r * 0.50f, bowY + r * 0.28f, cx, bowY + r * 0.04f)
                close()
            }
            val rightLoop = Path().apply {
                moveTo(cx, bowY)
                cubicTo(cx + r * 0.48f, bowY - r * 0.34f, cx + r * 0.50f, bowY + r * 0.28f, cx, bowY + r * 0.04f)
                close()
            }
            drawPath(leftLoop, color = Color(0xFFFF4D8D))
            drawPath(rightLoop, color = Color(0xFFFF4D8D))
            drawPath(leftLoop, color = Color(0xFFAD1457), style = Stroke(width = r * 0.04f))
            drawPath(rightLoop, color = Color(0xFFAD1457), style = Stroke(width = r * 0.04f))
            drawCircle(color = Color(0xFFFF85B3), radius = r * 0.11f, center = Offset(cx, bowY + r * 0.02f))
        }

        PetOutfit.GLASSES -> {
            // Centered directly over both eyes
            val lensW = r * 0.56f
            val lensH = r * 0.36f
            // Bridge
            drawLine(
                color = Color(0xFF1F1F2E),
                start = Offset(cx - eyeOffsetX + lensW * 0.4f, eyeY - r * 0.03f),
                end = Offset(cx + eyeOffsetX - lensW * 0.4f, eyeY - r * 0.03f),
                strokeWidth = r * 0.07f
            )
            listOf(-1f, 1f).forEach { dir ->
                val lx = cx + eyeOffsetX * dir - lensW / 2f
                val ly = eyeY - lensH / 2f
                drawRoundRect(
                    color = Color(0xFF1A1A2E),
                    topLeft = Offset(lx, ly),
                    size = Size(lensW, lensH),
                    cornerRadius = CornerRadius(r * 0.12f, r * 0.12f)
                )
                drawRoundRect(
                    color = Color(0xFFEC407A),
                    topLeft = Offset(lx, ly),
                    size = Size(lensW, lensH),
                    cornerRadius = CornerRadius(r * 0.12f, r * 0.12f),
                    style = Stroke(width = r * 0.05f)
                )
                // Gloss streak
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(lx + lensW * 0.22f, ly + lensH * 0.24f),
                    end = Offset(lx + lensW * 0.42f, ly + lensH * 0.44f),
                    strokeWidth = r * 0.045f,
                    cap = StrokeCap.Round
                )
            }
        }

        PetOutfit.SCARF -> {
            // Snugly wrapped around the neck
            drawRoundRect(
                color = Color(0xFFE63946),
                topLeft = Offset(cx - r * 0.72f, neckY - r * 0.10f),
                size = Size(r * 1.44f, r * 0.28f),
                cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
            )
            // Striped tail of scarf centered slightly right on chest
            drawRoundRect(
                color = Color(0xFFD62828),
                topLeft = Offset(cx + r * 0.14f, neckY + r * 0.06f),
                size = Size(r * 0.28f, r * 0.54f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
            )
            drawRect(
                color = Color(0xFFFFE5EC),
                topLeft = Offset(cx + r * 0.14f, neckY + r * 0.42f),
                size = Size(r * 0.28f, r * 0.07f)
            )
        }

        PetOutfit.FLOWER -> {
            // Centered cherry blossom cleanly atop head
            val fx = cx + r * 0.36f
            val fy = headY - r * 0.80f
            for (i in 0 until 5) {
                val angle = (i * 72f) * (Math.PI / 180.0)
                drawCircle(
                    color = Color(0xFFFF85B3),
                    radius = r * 0.16f,
                    center = Offset(fx + (r * 0.17f * cos(angle)).toFloat(), fy + (r * 0.17f * sin(angle)).toFloat())
                )
            }
            drawCircle(color = Color(0xFFFFD54F), radius = r * 0.11f, center = Offset(fx, fy))
        }

        PetOutfit.HEADPHONES -> {
            // Clean headband arc directly over the head + aligned left/right earcups
            drawArc(
                color = Color(0xFF4A154B),
                startAngle = 192f,
                sweepAngle = 156f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.06f, headY - r * 1.02f),
                size = Size(r * 2.12f, r * 1.96f),
                style = Stroke(width = r * 0.12f, cap = StrokeCap.Round)
            )
            listOf(-1f, 1f).forEach { dir ->
                drawRoundRect(
                    color = Color(0xFFFF4D8D),
                    topLeft = Offset(cx + dir * r * 1.02f - r * 0.16f, headY - r * 0.24f),
                    size = Size(r * 0.32f, r * 0.50f),
                    cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
                )
            }
        }

        PetOutfit.STAR -> {
            // Centered golden star badge on collar/chest
            val sy = neckY + r * 0.16f
            drawCollarBand(cx, neckY, r, Color(0xFF5E60CE))
            val star = Path()
            for (i in 0 until 10) {
                val radius = if (i % 2 == 0) r * 0.24f else r * 0.11f
                val angle = (-90.0 + i * 36.0) * (Math.PI / 180.0)
                val px = cx + (radius * cos(angle)).toFloat()
                val py = sy + (radius * sin(angle)).toFloat()
                if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
            }
            star.close()
            drawPath(star, color = Color(0xFFFFD54F))
        }

        PetOutfit.BUTTERFLY -> {
            // Centered friendly butterfly perched atop head
            val bx = cx
            val by = headY - r * 0.96f
            listOf(-1f, 1f).forEach { dir ->
                drawOval(
                    color = Color(0xFF64DFDF),
                    topLeft = Offset(bx + (if (dir < 0) -r * 0.34f else r * 0.02f), by - r * 0.22f),
                    size = Size(r * 0.32f, r * 0.24f)
                )
                drawOval(
                    color = Color(0xFF9D4EDD),
                    topLeft = Offset(bx + (if (dir < 0) -r * 0.26f else r * 0.02f), by),
                    size = Size(r * 0.24f, r * 0.18f)
                )
            }
            drawRoundRect(
                color = Color(0xFF2B2D42),
                topLeft = Offset(bx - r * 0.04f, by - r * 0.18f),
                size = Size(r * 0.08f, r * 0.34f),
                cornerRadius = CornerRadius(r * 0.04f, r * 0.04f)
            )
        }

        PetOutfit.HEART -> {
            // Centered heart pendant on romantic collar
            drawCollarBand(cx, neckY, r, Color(0xFFE91E63))
            val hy = neckY + r * 0.12f
            val heart = Path().apply {
                moveTo(cx, hy + r * 0.24f)
                cubicTo(cx - r * 0.30f, hy + r * 0.04f, cx - r * 0.26f, hy - r * 0.20f, cx, hy - r * 0.04f)
                cubicTo(cx + r * 0.26f, hy - r * 0.20f, cx + r * 0.30f, hy + r * 0.04f, cx, hy + r * 0.24f)
                close()
            }
            drawPath(heart, color = Color(0xFFFF1744))
            drawPath(heart, color = Color.White.copy(alpha = 0.7f), style = Stroke(width = r * 0.035f))
        }

        PetOutfit.HEART_GLASSES -> {
            // Pink heart-shaped glasses centered symmetrically over eyes
            drawLine(
                color = Color(0xFFFF5C8A),
                start = Offset(cx - eyeOffsetX + r * 0.20f, eyeY - r * 0.05f),
                end = Offset(cx + eyeOffsetX - r * 0.20f, eyeY - r * 0.05f),
                strokeWidth = r * 0.065f
            )
            listOf(-1f, 1f).forEach { dir ->
                val gx = cx + eyeOffsetX * dir
                val gy = eyeY
                val lensHeart = Path().apply {
                    moveTo(gx, gy + r * 0.22f)
                    cubicTo(gx - r * 0.30f, gy + r * 0.02f, gx - r * 0.26f, gy - r * 0.22f, gx, gy - r * 0.06f)
                    cubicTo(gx + r * 0.26f, gy - r * 0.22f, gx + r * 0.30f, gy + r * 0.02f, gx, gy + r * 0.22f)
                    close()
                }
                drawPath(lensHeart, color = Color(0xFFFF4D8D).copy(alpha = 0.85f))
                drawPath(lensHeart, color = Color(0xFFFFD6E5), style = Stroke(width = r * 0.045f))
            }
        }

        PetOutfit.CHEF_HAT -> {
            val baseY = headY - r * 0.85f
            // Crisp chef band
            drawRoundRect(
                color = Color(0xFFFFFFFF),
                topLeft = Offset(cx - r * 0.44f, baseY - r * 0.26f),
                size = Size(r * 0.88f, r * 0.30f),
                cornerRadius = CornerRadius(r * 0.07f, r * 0.07f)
            )
            // Puffy top cloud centered
            drawCircle(color = Color(0xFFFAFAFA), radius = r * 0.28f, center = Offset(cx - r * 0.28f, baseY - r * 0.38f))
            drawCircle(color = Color(0xFFFFFFFF), radius = r * 0.34f, center = Offset(cx, baseY - r * 0.46f))
            drawCircle(color = Color(0xFFFAFAFA), radius = r * 0.28f, center = Offset(cx + r * 0.28f, baseY - r * 0.38f))
            drawLine(
                color = Color(0xFFE0E0E0),
                start = Offset(cx - r * 0.42f, baseY - r * 0.05f),
                end = Offset(cx + r * 0.42f, baseY - r * 0.05f),
                strokeWidth = r * 0.04f
            )
        }

        PetOutfit.COZY_SWEATER -> {
            // Warm knitted pastel sweater centered over torso
            val torsoTop = neckY - r * 0.02f
            drawRoundRect(
                color = Color(0xFFF28482),
                topLeft = Offset(cx - r * 0.78f, torsoTop),
                size = Size(r * 1.56f, r * 0.94f),
                cornerRadius = CornerRadius(r * 0.34f, r * 0.34f)
            )
            // Cream collar & heart motif
            drawRoundRect(
                color = Color(0xFFF7EDE2),
                topLeft = Offset(cx - r * 0.56f, torsoTop - r * 0.06f),
                size = Size(r * 1.12f, r * 0.18f),
                cornerRadius = CornerRadius(r * 0.09f, r * 0.09f)
            )
            val hy = torsoTop + r * 0.44f
            val miniHeart = Path().apply {
                moveTo(cx, hy + r * 0.16f)
                cubicTo(cx - r * 0.22f, hy + r * 0.02f, cx - r * 0.18f, hy - r * 0.14f, cx, hy - r * 0.03f)
                cubicTo(cx + r * 0.18f, hy - r * 0.14f, cx + r * 0.22f, hy + r * 0.02f, cx, hy + r * 0.16f)
                close()
            }
            drawPath(miniHeart, color = Color(0xFFFFF8F0))
        }

        PetOutfit.EXPLORER_HAT -> {
            val brimY = headY - r * 0.82f
            drawOval(
                color = Color(0xFFB07D48),
                topLeft = Offset(cx - r * 0.78f, brimY - r * 0.08f),
                size = Size(r * 1.56f, r * 0.24f)
            )
            drawRoundRect(
                color = Color(0xFFC8965E),
                topLeft = Offset(cx - r * 0.44f, brimY - r * 0.48f),
                size = Size(r * 0.88f, r * 0.46f),
                cornerRadius = CornerRadius(r * 0.16f, r * 0.16f)
            )
            drawRect(
                color = Color(0xFF4F772D),
                topLeft = Offset(cx - r * 0.44f, brimY - r * 0.14f),
                size = Size(r * 0.88f, r * 0.10f)
            )
        }

        PetOutfit.HERO_CAPE -> {
            // Cape back already drawn behind torso; draw golden clasp on collar
            drawCollarBand(cx, neckY, r, Color(0xFFD90429))
            drawCircle(color = Color(0xFFFFD166), radius = r * 0.12f, center = Offset(cx, neckY + r * 0.04f))
        }

        PetOutfit.ANGEL_WINGS -> {
            // Wings drawn behind torso; add glowing halo above head
            drawOval(
                color = Color(0xFFFFE066),
                topLeft = Offset(cx - r * 0.52f, headY - r * 1.32f),
                size = Size(r * 1.04f, r * 0.24f),
                style = Stroke(width = r * 0.09f)
            )
        }

        PetOutfit.VAULT_SUIT -> {
            // Vault-inspired blue & warm yellow explorer suit over torso
            val torsoTop = neckY - r * 0.02f
            drawRoundRect(
                color = Color(0xFF1D5FA8),
                topLeft = Offset(cx - r * 0.78f, torsoTop),
                size = Size(r * 1.56f, r * 0.94f),
                cornerRadius = CornerRadius(r * 0.32f, r * 0.32f)
            )
            // Yellow collar + vertical chest stripe + golden emblem
            drawRoundRect(
                color = Color(0xFFF6C945),
                topLeft = Offset(cx - r * 0.56f, torsoTop - r * 0.05f),
                size = Size(r * 1.12f, r * 0.16f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
            )
            drawRect(
                color = Color(0xFFF6C945),
                topLeft = Offset(cx - r * 0.10f, torsoTop + r * 0.08f),
                size = Size(r * 0.20f, r * 0.80f)
            )
            drawCircle(color = Color(0xFFF6C945), radius = r * 0.18f, center = Offset(cx, torsoTop + r * 0.44f))
            drawCircle(color = Color(0xFF1D5FA8), radius = r * 0.10f, center = Offset(cx, torsoTop + r * 0.44f))
        }
    }
}

private fun DrawScope.drawCollarBand(cx: Float, neckY: Float, r: Float, color: Color) {
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - r * 0.62f, neckY - r * 0.04f),
        size = Size(r * 1.24f, r * 0.14f),
        cornerRadius = CornerRadius(r * 0.07f, r * 0.07f)
    )
}

private fun DrawScope.drawAngelWings(cx: Float, bodyY: Float, r: Float) {
    listOf(-1f, 1f).forEach { dir ->
        val wing = Path().apply {
            moveTo(cx + dir * r * 0.55f, bodyY)
            cubicTo(
                cx + dir * r * 1.55f, bodyY - r * 0.75f,
                cx + dir * r * 1.65f, bodyY + r * 0.10f,
                cx + dir * r * 0.72f, bodyY + r * 0.32f
            )
            close()
        }
        drawPath(wing, color = Color(0xFFF5F7FF))
        drawPath(wing, color = Color(0xFFB8C0FF), style = Stroke(width = r * 0.05f))
    }
}

private fun DrawScope.drawRunawayNest(w: Float, h: Float, cx: Float) {
    val cy = h * 0.60f
    val r = minOf(w, h) * 0.34f
    // Cozy empty basket
    drawOval(
        color = Color(0xFFD7A86E),
        topLeft = Offset(cx - r, cy - r * 0.35f),
        size = Size(r * 2f, r * 0.85f)
    )
    drawOval(
        color = Color(0xFFFFE5EC),
        topLeft = Offset(cx - r * 0.82f, cy - r * 0.25f),
        size = Size(r * 1.64f, r * 0.52f)
    )
    // Trail of small pawprints heading away
    listOf(0.28f to 0.44f, 0.52f to 0.33f, 0.76f to 0.23f).forEach { (pxFrac, pyFrac) ->
        val px = w * pxFrac
        val py = h * pyFrac
        drawCircle(color = Color(0xFF9E7B66).copy(alpha = 0.65f), radius = w * 0.025f, center = Offset(px, py))
        drawCircle(color = Color(0xFF9E7B66).copy(alpha = 0.65f), radius = w * 0.012f, center = Offset(px - w * 0.02f, py - w * 0.03f))
        drawCircle(color = Color(0xFF9E7B66).copy(alpha = 0.65f), radius = w * 0.012f, center = Offset(px + w * 0.02f, py - w * 0.03f))
    }
}
