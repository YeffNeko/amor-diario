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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.amordiario.data.AmorThemePreset

val LocalAmorThemePreset = compositionLocalOf { AmorThemePreset.ROSE_CLASSIC }

@Composable
fun isLiquidGlassTheme(): Boolean = LocalAmorThemePreset.current == AmorThemePreset.LIQUID_GLASS

@Composable
fun isPipBoyTerminalTheme(): Boolean = LocalAmorThemePreset.current == AmorThemePreset.FALLOUT_VAULT3

@Composable
fun isPokedexTheme(): Boolean = LocalAmorThemePreset.current == AmorThemePreset.POKEDEX_TRAINER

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
        AmorThemePreset.POKEDEX_TRAINER -> RoundedCornerShape(16.dp)
        AmorThemePreset.LIQUID_GLASS -> RoundedCornerShape(28.dp)
        else -> shape
    }
    val isGlass = preset == AmorThemePreset.LIQUID_GLASS
    if (!isGlass) {
        val border = amorCardBorder()
        val resolvedContainer = when (preset) {
            AmorThemePreset.FALLOUT_VAULT3 -> Color(0xFF061309).copy(alpha = 0.95f)
            AmorThemePreset.POKEDEX_TRAINER -> Color(0xFF121926).copy(alpha = 0.96f)
            AmorThemePreset.ROSE_CLASSIC -> Color.White
            else -> containerColor
        }
        if (onClick != null) {
            Card(
                onClick = onClick,
                shape = resolvedShape,
                colors = CardDefaults.cardColors(containerColor = resolvedContainer),
                border = border,
                modifier = modifier,
                content = content
            )
        } else {
            Card(
                shape = resolvedShape,
                colors = CardDefaults.cardColors(containerColor = resolvedContainer),
                border = border,
                modifier = modifier,
                content = content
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
    return when (LocalAmorThemePreset.current) {
        AmorThemePreset.LIQUID_GLASS -> CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.64f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        AmorThemePreset.FALLOUT_VAULT3 -> CardDefaults.cardColors(
            containerColor = Color(0xFF061309).copy(alpha = 0.95f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        AmorThemePreset.POKEDEX_TRAINER -> CardDefaults.cardColors(
            containerColor = Color(0xFF121926).copy(alpha = 0.96f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        AmorThemePreset.ROSE_CLASSIC -> CardDefaults.cardColors(
            containerColor = Color.White,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        else -> CardDefaults.cardColors(containerColor = defaultContainer)
    }
}

@Composable
fun amorCardBorder(defaultBorder: BorderStroke? = null): BorderStroke? {
    return when (LocalAmorThemePreset.current) {
        AmorThemePreset.LIQUID_GLASS -> liquidGlassSpecularBorder()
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
        AmorThemePreset.ROSE_CLASSIC -> defaultBorder ?: BorderStroke(
            width = 0.85.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
        else -> defaultBorder ?: BorderStroke(
            width = 0.85.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
        )
    }
}

@Composable
fun amorCardShape(): Shape = MaterialTheme.shapes.large

@Composable
fun amorSubcardShape(): Shape = MaterialTheme.shapes.medium

@Composable
fun amorControlShape(): Shape = MaterialTheme.shapes.small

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
