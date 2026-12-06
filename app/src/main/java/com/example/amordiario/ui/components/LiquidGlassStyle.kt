package com.example.amordiario.ui.components

import android.os.Build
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
import androidx.compose.ui.draw.blur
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
fun liquidGlassSpecularBorder(alphaScale: Float = 1f): BorderStroke {
    return BorderStroke(
        width = 1.25.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = (0.95f * alphaScale).coerceIn(0f, 1f)),
                Color(0xFFBAE6FD).copy(alpha = (0.60f * alphaScale).coerceIn(0f, 1f)),
                Color.White.copy(alpha = (0.35f * alphaScale).coerceIn(0f, 1f))
            )
        )
    )
}

@Composable
fun Modifier.liquidGlassChrome(
    shape: Shape = RoundedCornerShape(22.dp),
    tintColor: Color = Color.White,
    tintAlpha: Float = 0.62f,
    borderAlpha: Float = 1f
): Modifier {
    val isGlass = isLiquidGlassTheme()
    if (!isGlass) return this
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    tintColor.copy(alpha = (tintAlpha + 0.12f).coerceIn(0.2f, 0.88f)),
                    Color(0xFFE6F4FF).copy(alpha = tintAlpha.coerceIn(0.18f, 0.78f))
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
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
    liquidTint: Color = Color.White,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isGlass = isLiquidGlassTheme()
    if (!isGlass) {
        if (onClick != null) {
            Card(
                onClick = onClick,
                shape = shape,
                colors = CardDefaults.cardColors(containerColor = containerColor),
                modifier = modifier,
                content = content
            )
        } else {
            Card(
                shape = shape,
                colors = CardDefaults.cardColors(containerColor = containerColor),
                modifier = modifier,
                content = content
            )
        }
        return
    }

    val glassModifier = modifier
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Box(modifier = glassModifier) {
        // Real background-only blur layer (Android 12+) kept strictly behind foreground text
        val backdropModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier
                .matchParentSize()
                .blur(18.dp)
        } else {
            Modifier.matchParentSize()
        }
        Box(
            modifier = backdropModifier.background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFD6F0FF).copy(alpha = 0.56f),
                        Color(0xFFEDE9FE).copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.58f)
                    )
                )
            )
        )
        // Translucent liquid surface + crisp specular rim
        Surface(
            shape = shape,
            color = liquidTint.copy(alpha = 0.54f),
            border = liquidGlassSpecularBorder(),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box {
                // Top luminous refraction highlight
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.85f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(content = content)
            }
        }
    }
}

@Composable
fun amorCardColors(defaultContainer: Color): CardColors {
    return if (isLiquidGlassTheme()) {
        CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.56f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    } else {
        CardDefaults.cardColors(containerColor = defaultContainer)
    }
}

@Composable
fun amorCardBorder(defaultBorder: BorderStroke? = null): BorderStroke? {
    return if (isLiquidGlassTheme()) liquidGlassSpecularBorder() else defaultBorder
}

@Composable
fun FrostedOrbBackdrop(
    blurRadius: Dp = 22.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bgModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        modifier.blur(blurRadius)
    } else {
        modifier
    }
    Box(modifier = bgModifier, content = content)
}
