package com.example.amordiario.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Clean 3D depth card for Amor Diario 9.2 catalog, quiz, and chat audio cards:
 * soft drop shadow, subtle bottom bevel lip, directional top specular highlight,
 * and smooth spring press-scale while adapting fluidly to light & dark M3 themes.
 */
@Composable
fun Depth3DCard(
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    isActive: Boolean = false,
    bevelHeight: Dp = 3.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isDarkSurface()
    val useGlass = isUniversalGlassTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.975f
            isActive -> 1.015f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "depth3d_scale"
    )

    val lipColor = when {
        isActive -> accentColor.copy(alpha = if (isDark) 0.45f else 0.34f)
        useGlass && isDark -> Color.Black.copy(alpha = 0.26f)
        useGlass -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        isDark -> Color.Black.copy(alpha = 0.52f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    }

    val topHighlight = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.14f else 0.72f),
            Color.Transparent
        )
    )

    val borderStroke = if (useGlass && !isActive) {
        liquidGlassSpecularBorder(alphaScale = 0.90f)
    } else {
        BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (isActive) accentColor.copy(alpha = 0.85f)
                    else Color.White.copy(alpha = if (isDark) 0.24f else 0.85f),
                    if (isActive) accentColor.copy(alpha = 0.42f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.28f else 0.20f)
                )
            )
        )
    }

    val resolvedContainer = when {
        useGlass && isDark -> containerColor.copy(alpha = if (containerColor.alpha >= 0.95f) 0.62f else containerColor.alpha)
        useGlass -> containerColor.copy(alpha = if (containerColor.alpha >= 0.95f) 0.72f else containerColor.alpha)
        else -> containerColor
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = if (pressed) bevelHeight.toPx() * 0.5f else 0f
            }
            .shadow(
                elevation = when {
                    useGlass && !isActive -> if (pressed) 1.dp else 2.dp
                    pressed -> 2.dp
                    isActive -> 8.dp
                    else -> 5.dp
                },
                shape = shape,
                ambientColor = if (isActive) accentColor.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.14f),
                spotColor = if (isActive) accentColor.copy(alpha = 0.34f) else Color.Black.copy(alpha = 0.16f)
            )
            .clip(shape)
            .background(lipColor)
            .padding(bottom = if (pressed) 1.dp else if (useGlass) (bevelHeight * 0.6f) else bevelHeight)
    ) {
        Surface(
            shape = shape,
            color = resolvedContainer,
            border = borderStroke,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            Box {
                // Soft directional top sheen for tactile glass volume
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(topHighlight)
                )
                content()
            }
        }
    }
}

/**
 * Raised 3D circular emoji medallion with layered rim highlight and tinted bottom shadow.
 */
@Composable
fun Depth3DAnimalBadge(
    emoji: String,
    accentColor: Color,
    isActive: Boolean = false,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkSurface()
    val badgeBg = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.22f else 0.92f),
            accentColor.copy(alpha = if (isActive) 0.34f else if (isDark) 0.24f else 0.16f)
        )
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (isActive) 6.dp else 3.dp,
                shape = CircleShape,
                ambientColor = accentColor.copy(alpha = 0.35f),
                spotColor = accentColor.copy(alpha = 0.42f)
            )
            .clip(CircleShape)
            .background(accentColor.copy(alpha = if (isDark) 0.42f else 0.28f))
            .padding(bottom = 2.5.dp)
            .clip(CircleShape)
            .background(badgeBg)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (isDark) 0.45f else 0.95f),
                        accentColor.copy(alpha = 0.38f)
                    )
                ),
                shape = CircleShape
            )
    ) {
        Text(
            text = emoji,
            fontSize = (size.value * 0.48f).sp
        )
    }
}
