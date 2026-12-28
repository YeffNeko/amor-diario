package com.example.amordiario.ui.components

import com.example.amordiario.BuildConfig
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
    canDismiss: Boolean = true,
    onFinished: () -> Unit
) {
    var visible by remember { mutableStateOf(true) }
    var animDone by remember { mutableStateOf(!animationsEnabled) }
    val scaleAnim = remember { Animatable(if (animationsEnabled) 0.88f else 1f) }
    val glowScaleAnim = remember { Animatable(if (animationsEnabled) 0.78f else 1f) }
    val contentAlpha = remember { Animatable(if (animationsEnabled) 0f else 1f) }

    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            animDone = true
            return@LaunchedEffect
        }
        launch {
            contentAlpha.animateTo(1f, animationSpec = tween(160, easing = FastOutSlowInEasing))
        }
        launch {
            scaleAnim.animateTo(1.02f, animationSpec = tween(220, easing = FastOutSlowInEasing))
            scaleAnim.animateTo(1.0f, animationSpec = tween(110, easing = FastOutSlowInEasing))
        }
        launch {
            glowScaleAnim.animateTo(1.12f, animationSpec = tween(340, easing = FastOutSlowInEasing))
        }
        delay(380L)
        animDone = true
    }

    LaunchedEffect(animDone, canDismiss) {
        if (animDone && canDismiss && visible) {
            visible = false
            if (animationsEnabled) {
                delay(180L)
            }
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(180)) + scaleOut(targetScale = 1.03f, animationSpec = tween(180))
    ) {
        val isGlass = themePreset == AmorThemePreset.LIQUID_GLASS
        val isPipBoy = themePreset == AmorThemePreset.FALLOUT_VAULT3
        val isPokedex = themePreset == AmorThemePreset.POKEDEX_TRAINER
        val badgeShape = when {
            isPipBoy -> RoundedCornerShape(4.dp)
            isPokedex -> RoundedCornerShape(10.dp)
            else -> RoundedCornerShape(999.dp)
        }
        val emblemShape = when {
            isPipBoy -> RoundedCornerShape(10.dp)
            isPokedex -> RoundedCornerShape(18.dp)
            else -> RoundedCornerShape(26.dp)
        }
        val bgColor = MaterialTheme.colorScheme.background
        val bgGlowColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(bgGlowColor, bgColor, bgColor)))
                .alpha(contentAlpha.value),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .scale(glowScaleAnim.value)
                    .clip(emblemShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = if (isGlass) 0.28f else 0.20f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.scale(scaleAnim.value)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(emblemShape)
                        .then(
                            when {
                                isGlass -> Modifier
                                    .background(Color.White.copy(alpha = 0.64f), emblemShape)
                                    .border(liquidGlassSpecularBorder(), emblemShape)
                                isPokedex -> Modifier
                                    .background(Color(0xFF121926).copy(alpha = 0.94f), emblemShape)
                                    .border(
                                        2.dp,
                                        Brush.linearGradient(listOf(Color(0xFFFF3B4E), Color(0xFF00E5FF))),
                                        emblemShape
                                    )
                                else -> Modifier
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.90f), emblemShape)
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), emblemShape)
                            }
                        )
                        .padding(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_logo),
                        contentDescription = "Amor Diario",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(if (isPipBoy) RoundedCornerShape(6.dp) else if (isPokedex) RoundedCornerShape(13.dp) else RoundedCornerShape(20.dp))
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = when {
                        isPipBoy -> "AMOR_DIARIO_OS"
                        isPokedex -> "AMOR DIARIO · DEX"
                        else -> "Amor Diario"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isGlass) Color.White else MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = badgeShape,
                    color = if (isGlass) {
                        Color.White.copy(alpha = 0.66f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
                    },
                    border = if (isGlass) liquidGlassSpecularBorder(0.85f) else null
                ) {
                    Text(
                        text = "${themePreset.emoji} ${themePreset.displayName} · v${BuildConfig.VERSION_NAME}",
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
