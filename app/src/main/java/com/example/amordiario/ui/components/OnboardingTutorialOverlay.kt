package com.example.amordiario.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import kotlinx.coroutines.launch

private data class OnboardingStepItem(
    val badge: String,
    val emoji: String,
    val icon: ImageVector,
    val title: String,
    val description: String,
    val highlightTip: String
)

@Composable
fun OnboardingTutorialOverlay(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlass = isLiquidGlassTheme()
    val isPipBoy = isPipBoyTerminalTheme()
    val scope = rememberCoroutineScope()
    val playSound = rememberPlaySound()

    val s1Badge = stringResource(R.string.onboarding_step1_badge)
    val s1Title = stringResource(R.string.onboarding_step1_title)
    val s1Desc = stringResource(R.string.onboarding_step1_desc)
    val s1Tip = stringResource(R.string.onboarding_step1_tip)
    val s2Badge = stringResource(R.string.onboarding_step2_badge)
    val s2Title = stringResource(R.string.onboarding_step2_title)
    val s2Desc = stringResource(R.string.onboarding_step2_desc)
    val s2Tip = stringResource(R.string.onboarding_step2_tip)
    val s3Badge = stringResource(R.string.onboarding_step3_badge)
    val s3Title = stringResource(R.string.onboarding_step3_title)
    val s3Desc = stringResource(R.string.onboarding_step3_desc)
    val s3Tip = stringResource(R.string.onboarding_step3_tip)
    val s4Badge = stringResource(R.string.onboarding_step4_badge)
    val s4Title = stringResource(R.string.onboarding_step4_title)
    val s4Desc = stringResource(R.string.onboarding_step4_desc)
    val s4Tip = stringResource(R.string.onboarding_step4_tip)
    val s5Badge = stringResource(R.string.onboarding_step5_badge)
    val s5Title = stringResource(R.string.onboarding_step5_title)
    val s5Desc = stringResource(R.string.onboarding_step5_desc)
    val s5Tip = stringResource(R.string.onboarding_step5_tip)

    val steps = remember(isPipBoy, s1Title) {
        listOf(
            OnboardingStepItem(
                badge = if (isPipBoy) "MOD_01 // VINCULO" else s1Badge,
                emoji = if (isPipBoy) "[01]" else "💌",
                icon = Icons.Default.Favorite,
                title = if (isPipBoy) "ESPACIO DE VINCULO" else s1Title,
                description = s1Desc,
                highlightTip = s1Tip
            ),
            OnboardingStepItem(
                badge = if (isPipBoy) "MOD_02 // MASCOTA" else s2Badge,
                emoji = if (isPipBoy) "[02]" else "🐾",
                icon = Icons.Default.Pets,
                title = if (isPipBoy) "MASCOTA COMPARTIDA" else s2Title,
                description = s2Desc,
                highlightTip = s2Tip
            ),
            OnboardingStepItem(
                badge = if (isPipBoy) "MOD_03 // LLAMADAS" else s3Badge,
                emoji = if (isPipBoy) "[03]" else "📞",
                icon = Icons.Default.Videocam,
                title = if (isPipBoy) "ENLACE DE VOZ Y VIDEO" else s3Title,
                description = s3Desc,
                highlightTip = s3Tip
            ),
            OnboardingStepItem(
                badge = if (isPipBoy) "MOD_04 // SUENO" else s4Badge,
                emoji = if (isPipBoy) "[04]" else "🌙",
                icon = Icons.Default.Bedtime,
                title = if (isPipBoy) "REGISTRO DE DESCANSO" else s4Title,
                description = s4Desc,
                highlightTip = s4Tip
            ),
            OnboardingStepItem(
                badge = if (isPipBoy) "MOD_05 // AMIGOS" else s5Badge,
                emoji = if (isPipBoy) "[05]" else "🤝",
                icon = Icons.Default.Group,
                title = if (isPipBoy) "AMIGOS + @USUARIO" else s5Title,
                description = s5Desc,
                highlightTip = s5Tip
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { steps.size })

    BackHandler {
        if (pagerState.currentPage > 0) {
            playSound(AppSoundEffect.FLIP)
            scope.launch {
                pagerState.animateScrollToPage(pagerState.currentPage - 1)
            }
        } else {
            playSound(AppSoundEffect.TAP)
            onComplete()
        }
    }

    val backdropColor = when {
        isPipBoy -> MaterialTheme.colorScheme.background.copy(alpha = 0.98f)
        isGlass -> Color(0xFF0E1B2E).copy(alpha = 0.86f)
        else -> MaterialTheme.colorScheme.background.copy(alpha = 0.97f)
    }

    Surface(
        color = backdropColor,
        modifier = modifier
            .fillMaxSize()
            .testTag("onboarding_tutorial_overlay")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Row: Progress Pill + Omitir
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = amorControlShape(),
                        color = if (isGlass) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primaryContainer,
                        border = amorCardBorder()
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${steps.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            color = if (isGlass) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }

                    TextButton(
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            onComplete()
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = stringResource(if (isPipBoy) R.string.onboarding_skip_pipboy else R.string.onboarding_skip),
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isGlass) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Horizontal Pager Slides
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("onboarding_pager")
                ) { page ->
                    val step = steps[page]
                    val cardBg = when {
                        isPipBoy -> MaterialTheme.colorScheme.surface
                        isGlass -> Color.White.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val cardBorder = when {
                        isPipBoy -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        isGlass -> liquidGlassSpecularBorder(0.95f)
                        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                    val primaryInk = if (isGlass) Color.White else MaterialTheme.colorScheme.onSurface
                    val secondaryInk = if (isGlass) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.onSurfaceVariant

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = if (isPipBoy) RoundedCornerShape(6.dp) else RoundedCornerShape(28.dp),
                            color = cardBg,
                            border = cardBorder,
                            shadowElevation = if (isPipBoy || isGlass) 0.dp else 6.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Surface(
                                    shape = amorControlShape(),
                                    color = if (isGlass) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = step.badge,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = AmorMetaSnasmFont,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isGlass) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }

                                // Visual Emblem
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(104.dp)
                                        .clip(if (isPipBoy) RoundedCornerShape(8.dp) else CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
                                                )
                                            )
                                        )
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        if (!isPipBoy) {
                                            Text(text = step.emoji, fontSize = 30.sp)
                                        }
                                        Icon(
                                            imageVector = step.icon,
                                            contentDescription = step.title,
                                            tint = if (isGlass) Color.White else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(if (isPipBoy) 40.dp else 24.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontFamily = AmorDisplayLetterFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = primaryInk,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = step.description,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = secondaryInk,
                                    textAlign = TextAlign.Center
                                )

                                Surface(
                                    shape = amorSubcardShape(),
                                    color = if (isGlass) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    border = amorCardBorder(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = if (isGlass) Color.White else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = step.highlightTip,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = primaryInk,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Controls: Dots + Anterior / Siguiente / Empezar
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(steps.size) { index ->
                            val isSelected = pagerState.currentPage == index
                            val dotWidth by animateDpAsState(
                                targetValue = if (isSelected) 24.dp else 8.dp,
                                label = "onboarding_dot_width"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    if (isGlass) Color.White else MaterialTheme.colorScheme.primary
                                } else {
                                    if (isGlass) Color.White.copy(alpha = 0.35f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                },
                                label = "onboarding_dot_color"
                            )
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(dotWidth)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }

                    val isLastPage = pagerState.currentPage >= steps.lastIndex
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (pagerState.currentPage > 0) {
                            OutlinedButton(
                                onClick = {
                                    playSound(AppSoundEffect.FLIP)
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                },
                                shape = amorControlShape(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag("onboarding_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    stringResource(R.string.onboarding_prev),
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (isLastPage) {
                                    playSound(AppSoundEffect.SUCCESS)
                                    onComplete()
                                } else {
                                    playSound(AppSoundEffect.FLIP)
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            },
                            shape = amorControlShape(),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 50.dp)
                                .testTag(if (isLastPage) "onboarding_finish_button" else "onboarding_next_button")
                        ) {
                            Text(
                                text = when {
                                    isLastPage && isPipBoy -> stringResource(R.string.onboarding_finish_pipboy)
                                    isLastPage -> stringResource(R.string.onboarding_finish)
                                    isPipBoy -> stringResource(R.string.onboarding_next_pipboy)
                                    else -> stringResource(R.string.onboarding_next)
                                },
                                fontWeight = FontWeight.Bold
                            )
                            if (!isLastPage) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
