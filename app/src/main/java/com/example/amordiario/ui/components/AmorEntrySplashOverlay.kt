package com.example.amordiario.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.amordiario.R
import com.example.amordiario.data.AmorThemePreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AmorEntrySplashOverlay(
    themePreset: AmorThemePreset,
    animationsEnabled: Boolean = true,
    onFinished: () -> Unit
) {
    var visible by remember { mutableStateOf(true) }
    val scaleAnim = remember { Animatable(0.76f) }
    val glowScaleAnim = remember { Animatable(0.65f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (!animationsEnabled) {
            visible = false
            onFinished()
            return@LaunchedEffect
        }
        launch {
            contentAlpha.animateTo(1f, animationSpec = tween(260, easing = FastOutSlowInEasing))
        }
        launch {
            scaleAnim.animateTo(1.06f, animationSpec = tween(320, easing = FastOutSlowInEasing))
            scaleAnim.animateTo(0.97f, animationSpec = tween(150, easing = FastOutSlowInEasing))
            scaleAnim.animateTo(1.0f, animationSpec = tween(160, easing = FastOutSlowInEasing))
        }
        launch {
            glowScaleAnim.animateTo(1.22f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        }
        delay(760L)
        visible = false
        delay(280L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(280)) + scaleOut(targetScale = 1.05f, animationSpec = tween(280))
    ) {
        val isGlass = themePreset == AmorThemePreset.LIQUID_GLASS
        RomanticBackground(themePreset = themePreset, animationsEnabled = true) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(contentAlpha.value),
                contentAlignment = Alignment.Center
            ) {
                // Soft theme-matched ambient halo
                FrostedOrbBackdrop(
                    blurRadius = 28.dp,
                    modifier = Modifier
                        .size(220.dp)
                        .scale(glowScaleAnim.value)
                        .clip(CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (isGlass) 0.34f else 0.28f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.scale(scaleAnim.value)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(108.dp)
                            .clip(CircleShape)
                            .then(
                                if (isGlass) {
                                    Modifier
                                        .background(Color.White.copy(alpha = 0.58f), CircleShape)
                                        .border(liquidGlassSpecularBorder(), CircleShape)
                                } else {
                                    Modifier
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f), CircleShape)
                                        .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape)
                                }
                            )
                            .padding(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_logo),
                            contentDescription = "Amor Diario",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Amor Diario",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isGlass) {
                            Color.White.copy(alpha = 0.62f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        },
                        border = if (isGlass) liquidGlassSpecularBorder(0.85f) else null
                    ) {
                        Text(
                            text = "${themePreset.emoji} ${themePreset.displayName} · v4.5.6",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
