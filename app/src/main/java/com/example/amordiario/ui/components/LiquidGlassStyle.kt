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
fun isUniversalGlassTheme(): Boolean = when (LocalAmorThemePreset.current) {
    AmorThemePreset.FALLOUT_VAULT3,
    AmorThemePreset.POKEDEX_TRAINER,
    AmorThemePreset.MINECRAFT_CRAFT,
    AmorThemePreset.SPIDER_VERSE_RED,
    AmorThemePreset.SYMBIOTE_BLACK -> false
    else -> true
}

@Composable
fun liquidGlassSpecularBorder(alphaScale: Float = 1f): BorderStroke {
    val isDark = isDarkSurface()
    val primary = MaterialTheme.colorScheme.primary
    return if (isDark) {
        BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (0.22f * alphaScale).coerceIn(0f, 1f)),
                    primary.copy(alpha = (0.20f * alphaScale).coerceIn(0f, 1f)),
                    Color.White.copy(alpha = (0.06f * alphaScale).coerceIn(0f, 1f))
                )
            )
        )
    } else {
        BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (0.94f * alphaScale).coerceIn(0f, 1f)),
                    primary.copy(alpha = (0.18f * alphaScale).coerceIn(0f, 1f)),
                    Color.White.copy(alpha = (0.48f * alphaScale).coerceIn(0f, 1f))
                )
            )
        )
    }
}

@Composable
fun Modifier.liquidGlassChrome(
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color = if (isDarkSurface()) MaterialTheme.colorScheme.surfaceVariant else Color.White,
    tintAlpha: Float = if (isDarkSurface()) 0.62f else 0.66f,
    borderAlpha: Float = 1f
): Modifier {
    if (!isUniversalGlassTheme()) return this
    val isDark = isDarkSurface()
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(
                        tintColor.copy(alpha = (tintAlpha + 0.08f).coerceIn(0.40f, 0.84f)),
                        MaterialTheme.colorScheme.background.copy(alpha = (tintAlpha - 0.06f).coerceIn(0.36f, 0.78f))
                    )
                } else {
                    listOf(
                        tintColor.copy(alpha = (tintAlpha + 0.14f).coerceIn(0.45f, 0.88f)),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = tintAlpha.coerceIn(0.36f, 0.76f))
                    )
                }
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
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.70f),
    liquidTint: Color = if (isDarkSurface()) MaterialTheme.colorScheme.surfaceVariant else Color.White,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val preset = LocalAmorThemePreset.current
    val resolvedShape = when (preset) {
        AmorThemePreset.FALLOUT_VAULT3 -> RoundedCornerShape(4.dp)
        AmorThemePreset.MINECRAFT_CRAFT -> RoundedCornerShape(10.dp)
        AmorThemePreset.POKEDEX_TRAINER -> RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomEnd = 18.dp, bottomStart = 4.dp)
        AmorThemePreset.LIQUID_GLASS -> RoundedCornerShape(26.dp)
        else -> RoundedCornerShape(24.dp)
    }
    val useGlass = isUniversalGlassTheme()
    val isDark = isDarkSurface()
    if (!useGlass) {
        val border = amorCardBorder()
        val resolvedContainer = when (preset) {
            AmorThemePreset.FALLOUT_VAULT3 -> Color(0xFF061309).copy(alpha = 0.95f)
            AmorThemePreset.POKEDEX_TRAINER -> Color(0xFF121926).copy(alpha = 0.96f)
            AmorThemePreset.SPIDER_VERSE_RED -> Color(0xFF1E131B).copy(alpha = 0.96f)
            AmorThemePreset.SYMBIOTE_BLACK -> Color(0xFF101016).copy(alpha = 0.98f)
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
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.32f),
                    Color.Transparent
                )
            )
        }
        val wrappedContent: @Composable ColumnScope.() -> Unit = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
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

    val glassBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                liquidTint.copy(alpha = 0.66f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.60f),
                MaterialTheme.colorScheme.background.copy(alpha = 0.68f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                liquidTint.copy(alpha = 0.78f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.64f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f)
            )
        )
    }

    Box(
        modifier = glassModifier
            .background(brush = glassBrush, shape = resolvedShape)
            .border(border = liquidGlassSpecularBorder(), shape = resolvedShape)
    ) {
        // Subtle specular top glass highlight hairline
        Box(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .height(1.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isDark) 0.28f else 0.94f),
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
    val preset = LocalAmorThemePreset.current
    val isDark = isDarkSurface()
    return when (preset) {
        AmorThemePreset.FALLOUT_VAULT3 -> CardDefaults.cardColors(
            containerColor = Color(0xFF061309).copy(alpha = 0.95f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        AmorThemePreset.POKEDEX_TRAINER -> CardDefaults.cardColors(
            containerColor = Color(0xFF121926).copy(alpha = 0.96f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        AmorThemePreset.SPIDER_VERSE_RED -> CardDefaults.cardColors(
            containerColor = Color(0xFF1E131B).copy(alpha = 0.96f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        AmorThemePreset.SYMBIOTE_BLACK -> CardDefaults.cardColors(
            containerColor = Color(0xFF101016).copy(alpha = 0.98f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        AmorThemePreset.MINECRAFT_CRAFT -> CardDefaults.cardColors(
            containerColor = defaultContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        else -> {
            val glassFill = if (isDark) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)
            } else {
                Color.White.copy(alpha = 0.72f)
            }
            CardDefaults.cardColors(
                containerColor = glassFill,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun amorCardBorder(defaultBorder: BorderStroke? = null): BorderStroke? {
    val preset = LocalAmorThemePreset.current
    return when (preset) {
        AmorThemePreset.FALLOUT_VAULT3 -> BorderStroke(
            width = 1.4.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        )
        AmorThemePreset.POKEDEX_TRAINER -> BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFF3B4E).copy(alpha = 0.92f),
                    Color(0xFF00E5FF).copy(alpha = 0.86f)
                )
            )
        )
        AmorThemePreset.SPIDER_VERSE_RED -> BorderStroke(
            width = 1.25.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE62429).copy(alpha = 0.72f),
                    Color(0xFF2F6FE4).copy(alpha = 0.62f)
                )
            )
        )
        AmorThemePreset.SYMBIOTE_BLACK -> BorderStroke(
            width = 0.9.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE8EDF2).copy(alpha = 0.34f),
                    Color(0xFF8B95A1).copy(alpha = 0.16f)
                )
            )
        )
        AmorThemePreset.MINECRAFT_CRAFT -> defaultBorder ?: BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
        )
        else -> defaultBorder ?: liquidGlassSpecularBorder(alphaScale = 0.95f)
    }
}

@Composable
fun amorCardShape(): Shape {
    return when (LocalAmorThemePreset.current) {
        AmorThemePreset.FALLOUT_VAULT3 -> RoundedCornerShape(4.dp)
        AmorThemePreset.MINECRAFT_CRAFT -> RoundedCornerShape(10.dp)
        AmorThemePreset.POKEDEX_TRAINER -> RoundedCornerShape(16.dp)
        AmorThemePreset.LIQUID_GLASS -> RoundedCornerShape(26.dp)
        else -> RoundedCornerShape(24.dp)
    }
}

@Composable
fun amorSubcardShape(): Shape {
    return when (LocalAmorThemePreset.current) {
        AmorThemePreset.FALLOUT_VAULT3 -> RoundedCornerShape(3.dp)
        AmorThemePreset.MINECRAFT_CRAFT -> RoundedCornerShape(8.dp)
        else -> RoundedCornerShape(20.dp)
    }
}

@Composable
fun amorControlShape(): Shape {
    return when (LocalAmorThemePreset.current) {
        AmorThemePreset.FALLOUT_VAULT3 -> RoundedCornerShape(2.dp)
        AmorThemePreset.MINECRAFT_CRAFT -> RoundedCornerShape(6.dp)
        else -> RoundedCornerShape(16.dp)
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
