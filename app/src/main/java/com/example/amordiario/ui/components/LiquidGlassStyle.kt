package com.example.amordiario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.amordiario.data.AmorThemePreset

val LocalAmorThemePreset = compositionLocalOf { AmorThemePreset.ROSE_CLASSIC }

@Composable
fun isDarkSurface(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

@Composable
fun isLiquidGlassTheme(): Boolean =
    LocalAmorThemePreset.current == AmorThemePreset.LIQUID_GLASS && !isDarkSurface()

@Composable
fun isPipBoyTerminalTheme(): Boolean = LocalAmorThemePreset.current == AmorThemePreset.FALLOUT_VAULT3

@Composable
fun isPokedexTheme(): Boolean = LocalAmorThemePreset.current == AmorThemePreset.POKEDEX_TRAINER

@Composable
fun isSpiderVerseTheme(): Boolean = LocalAmorThemePreset.current == AmorThemePreset.SPIDER_VERSE_RED

@Composable
fun isSymbioteTheme(): Boolean = LocalAmorThemePreset.current == AmorThemePreset.SYMBIOTE_BLACK

@Composable
fun liquidGlassSpecularBorder(alphaScale: Float = 1f): BorderStroke {
    return BorderStroke(
        width = 1.35.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = (0.98f * alphaScale).coerceIn(0f, 1f)),
                Color(0xFF7DD3FC).copy(alpha = (0.68f * alphaScale).coerceIn(0f, 1f)),
                Color.White.copy(alpha = (0.45f * alphaScale).coerceIn(0f, 1f))
            )
        )
    )
}

@Composable
fun Modifier.liquidGlassChrome(
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color = Color.White,
    tintAlpha: Float = 0.52f,
    borderAlpha: Float = 1f
): Modifier {
    val isGlass = isLiquidGlassTheme()
    if (!isGlass) return this
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    tintColor.copy(alpha = (tintAlpha + 0.16f).coerceIn(0.24f, 0.86f)),
                    Color(0xFFDCEEFF).copy(alpha = tintAlpha.coerceIn(0.22f, 0.72f))
                )
            ),
            shape = shape
        )
        .border(
            border = liquidGlassSpecularBorder(borderAlpha),
            shape = shape
        )
}

@Composable
fun AmorGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
    liquidTint: Color = Color.White,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val preset = LocalAmorThemePreset.current
    val resolvedShape = when (preset) {
        AmorThemePreset.FALLOUT_VAULT3 -> RoundedCornerShape(4.dp)
        AmorThemePreset.POKEDEX_TRAINER -> RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomEnd = 18.dp, bottomStart = 4.dp)
        AmorThemePreset.LIQUID_GLASS -> RoundedCornerShape(topStart = 26.dp, topEnd = 10.dp, bottomEnd = 26.dp, bottomStart = 10.dp)
        else -> RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomEnd = 20.dp, bottomStart = 6.dp)
    }
    val isGlass = isLiquidGlassTheme()
    val isDark = isDarkSurface()
    if (!isGlass) {
        val border = amorCardBorder()
        val resolvedContainer = when {
            preset == AmorThemePreset.FALLOUT_VAULT3 -> Color(0xFF061309).copy(alpha = 0.95f)
            preset == AmorThemePreset.POKEDEX_TRAINER -> Color(0xFF121926).copy(alpha = 0.96f)
            preset == AmorThemePreset.SPIDER_VERSE_RED -> Color(0xFF1E131B).copy(alpha = 0.96f)
            preset == AmorThemePreset.SYMBIOTE_BLACK -> Color(0xFF101016).copy(alpha = 0.98f)
            preset == AmorThemePreset.ROSE_CLASSIC && !isDark -> MaterialTheme.colorScheme.surface
            else -> containerColor
        }
        val topAccentBrush = when (preset) {
            AmorThemePreset.SPIDER_VERSE_RED -> Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFE62429).copy(alpha = 0.85f),
                    Color(0xFF2F6FE4).copy(alpha = 0.72f),
                    Color.Transparent
                )
            )
            AmorThemePreset.SYMBIOTE_BLACK -> Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFE8EDF2).copy(alpha = 0.55f),
                    Color(0xFF8B95A1).copy(alpha = 0.28f),
                    Color.Transparent
                )
            )
            else -> Brush.horizontalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.72f else 0.55f),
                    MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.35f else 0.25f),
                    Color.Transparent
                )
            )
        }
        val wrappedContent: @Composable ColumnScope.() -> Unit = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(topAccentBrush)
            )
            content()
        }
        if (onClick != null) {
            Card(
                onClick = onClick,
                shape = resolvedShape,
                colors = CardDefaults.cardColors(containerColor = resolvedContainer),
                border = border,
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 4.dp else 2.dp),
                modifier = modifier,
                content = wrappedContent
            )
        } else {
            Card(
                shape = resolvedShape,
                colors = CardDefaults.cardColors(containerColor = resolvedContainer),
                border = border,
                elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 4.dp else 2.dp),
                modifier = modifier,
                content = wrappedContent
            )
        }
        return
    }

    val glassModifier = modifier
        .clip(resolvedShape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    // Single crisp translucent frosted layer so vibrant aurora backdrop glows cleanly through
    Box(
        modifier = glassModifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        liquidTint.copy(alpha = 0.72f),
                        Color(0xFFE6F4FF).copy(alpha = 0.56f),
                        Color(0xFFF3ECFF).copy(alpha = 0.60f)
                    )
                ),
                shape = resolvedShape
            )
            .border(border = liquidGlassSpecularBorder(), shape = resolvedShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.98f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(content = content)
    }
}

@Composable
fun amorCardColors(defaultContainer: Color): CardColors {
    val isDark = isDarkSurface()
    return when {
        LocalAmorThemePreset.current == AmorThemePreset.LIQUID_GLASS && !isDark -> CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.66f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        LocalAmorThemePreset.current == AmorThemePreset.FALLOUT_VAULT3 -> CardDefaults.cardColors(
            containerColor = Color(0xFF061309).copy(alpha = 0.95f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        LocalAmorThemePreset.current == AmorThemePreset.POKEDEX_TRAINER -> CardDefaults.cardColors(
            containerColor = Color(0xFF121926).copy(alpha = 0.96f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        LocalAmorThemePreset.current == AmorThemePreset.SPIDER_VERSE_RED -> CardDefaults.cardColors(
            containerColor = Color(0xFF1E131B).copy(alpha = 0.96f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        LocalAmorThemePreset.current == AmorThemePreset.SYMBIOTE_BLACK -> CardDefaults.cardColors(
            containerColor = Color(0xFF101016).copy(alpha = 0.98f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        LocalAmorThemePreset.current == AmorThemePreset.ROSE_CLASSIC -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        else -> CardDefaults.cardColors(
            containerColor = defaultContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun amorCardBorder(defaultBorder: BorderStroke? = null): BorderStroke? {
    val preset = LocalAmorThemePreset.current
    val isDark = isDarkSurface()
    return when {
        preset == AmorThemePreset.LIQUID_GLASS && !isDark -> liquidGlassSpecularBorder()
        preset == AmorThemePreset.FALLOUT_VAULT3 -> BorderStroke(
            width = 1.4.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        )
        preset == AmorThemePreset.POKEDEX_TRAINER -> BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFF3B4E).copy(alpha = 0.92f),
                    Color(0xFF00E5FF).copy(alpha = 0.86f)
                )
            )
        )
        preset == AmorThemePreset.SPIDER_VERSE_RED -> BorderStroke(
            width = 1.25.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE62429).copy(alpha = 0.72f),
                    Color(0xFF2F6FE4).copy(alpha = 0.62f)
                )
            )
        )
        preset == AmorThemePreset.SYMBIOTE_BLACK -> BorderStroke(
            width = 0.9.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE8EDF2).copy(alpha = 0.34f),
                    Color(0xFF8B95A1).copy(alpha = 0.16f)
                )
            )
        )
        preset == AmorThemePreset.ROSE_CLASSIC -> defaultBorder ?: BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
        )
        else -> defaultBorder ?: BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.26f else 0.18f),
                    MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.14f else 0.12f)
                )
            )
        )
    }
}

@Composable
fun amorCardShape(): Shape {
    return when (LocalAmorThemePreset.current) {
        AmorThemePreset.FALLOUT_VAULT3 -> RoundedCornerShape(4.dp)
        AmorThemePreset.MINECRAFT_CRAFT -> RoundedCornerShape(10.dp)
        AmorThemePreset.POKEDEX_TRAINER -> RoundedCornerShape(16.dp)
        else -> RoundedCornerShape(22.dp)
    }
}

@Composable
fun amorSubcardShape(): Shape {
    return when (LocalAmorThemePreset.current) {
        AmorThemePreset.FALLOUT_VAULT3 -> RoundedCornerShape(3.dp)
        AmorThemePreset.MINECRAFT_CRAFT -> RoundedCornerShape(8.dp)
        else -> RoundedCornerShape(18.dp)
    }
}

@Composable
fun amorControlShape(): Shape {
    return when (LocalAmorThemePreset.current) {
        AmorThemePreset.FALLOUT_VAULT3 -> RoundedCornerShape(2.dp)
        AmorThemePreset.MINECRAFT_CRAFT -> RoundedCornerShape(6.dp)
        else -> RoundedCornerShape(14.dp)
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun FrostedOrbBackdrop(
    blurRadius: Dp = 22.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    // Hardware-safe soft container without RenderEffect blur to prevent HWUI 101010-2 warnings
    Box(modifier = modifier, content = content)
}
