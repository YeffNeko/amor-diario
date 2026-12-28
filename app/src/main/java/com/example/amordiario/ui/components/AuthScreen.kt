package com.example.amordiario.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.amordiario.R
import com.example.amordiario.auth.attemptAutoSignIn
import com.example.amordiario.auth.onGoogleSignInClicked
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.ui.theme.AmorDiarioTheme
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.ui.theme.JetBrainsMonoFamily
import com.example.amordiario.ui.theme.PlayfairDisplayFamily
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.LocalSoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    themePreset: AmorThemePreset = AmorThemePreset.ROSE_CLASSIC,
    isDark: Boolean = themePreset.isDark,
    onSelectThemePreset: ((AmorThemePreset) -> Unit)? = null,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var cancelledMessage by remember { mutableStateOf<String?>(null) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(400L)
        autoSignInJob = attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { /* Stay on interactive AuthScreen cleanly */ },
            scope = scope
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            autoSignInJob?.cancel()
        }
    }

    AuthScreenContent(
        themePreset = themePreset,
        isDark = isDark,
        isLoading = isLoading,
        errorMessage = errorMessage,
        cancelledMessage = cancelledMessage,
        onSelectThemePreset = onSelectThemePreset,
        onGoogleClick = {
            soundManager?.play(AppSoundEffect.TAP)
            autoSignInJob?.cancel()
            autoSignInJob = null
            errorMessage = null
            cancelledMessage = null
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    soundManager?.play(AppSoundEffect.SUCCESS)
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    soundManager?.play(AppSoundEffect.ERROR)
                    isLoading = false
                    errorMessage = msg
                },
                scope = scope,
                onAuthCancelled = { msg ->
                    soundManager?.play(AppSoundEffect.ALERT)
                    isLoading = false
                    cancelledMessage = msg
                }
            )
        },
        onOpenPrivacy = {
            soundManager?.play(AppSoundEffect.CARD_OPEN)
            showPrivacyDialog = true
        },
        onOpenTerms = {
            soundManager?.play(AppSoundEffect.CARD_OPEN)
            showTermsDialog = true
        },
        modifier = modifier
    )

    if (showPrivacyDialog) {
        PrivacyAndTermsDialog(initialTabIsTerms = false, onDismiss = { showPrivacyDialog = false })
    }
    if (showTermsDialog) {
        PrivacyAndTermsDialog(initialTabIsTerms = true, onDismiss = { showTermsDialog = false })
    }
}

@Composable
private fun AuthScreenContent(
    themePreset: AmorThemePreset,
    isDark: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    cancelledMessage: String?,
    onSelectThemePreset: ((AmorThemePreset) -> Unit)? = null,
    onGoogleClick: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlass = themePreset == AmorThemePreset.LIQUID_GLASS
    val isPipBoy = themePreset == AmorThemePreset.FALLOUT_VAULT3
    val isPokedex = themePreset == AmorThemePreset.POKEDEX_TRAINER
    val isSpiderVerse = themePreset == AmorThemePreset.SPIDER_VERSE_RED
    val isSymbiote = themePreset == AmorThemePreset.SYMBIOTE_BLACK
    val effectiveDark = isDark || themePreset.isDark

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val titleFont = when {
        isPipBoy -> JetBrainsMonoFamily
        isPokedex -> AmorDisplayLetterFont
        else -> PlayfairDisplayFamily
    }
    val metaFont = when {
        isPipBoy -> JetBrainsMonoFamily
        isPokedex -> AmorMetaSnasmFont
        else -> AmorReadableBodyFont
    }

    val emblemShape = when {
        isPipBoy -> RoundedCornerShape(12.dp)
        isPokedex -> RoundedCornerShape(20.dp)
        else -> RoundedCornerShape(30.dp)
    }
    val innerLogoShape = when {
        isPipBoy -> RoundedCornerShape(8.dp)
        isPokedex -> RoundedCornerShape(15.dp)
        else -> RoundedCornerShape(24.dp)
    }
    val sheetShape = when {
        isPipBoy -> RoundedCornerShape(10.dp)
        isPokedex -> RoundedCornerShape(22.dp)
        else -> RoundedCornerShape(32.dp)
    }
    val ctaShape = when {
        isPipBoy -> RoundedCornerShape(6.dp)
        isPokedex -> RoundedCornerShape(14.dp)
        else -> RoundedCornerShape(18.dp)
    }

    val sheetContainerColor = when {
        isGlass -> Color.White.copy(alpha = 0.72f)
        isPipBoy -> Color(0xFF07150A).copy(alpha = 0.94f)
        isPokedex -> Color(0xFF121A2A).copy(alpha = 0.95f)
        isSpiderVerse -> Color(0xFF1D1018).copy(alpha = 0.95f)
        isSymbiote -> Color(0xFF0E0E14).copy(alpha = 0.96f)
        effectiveDark -> MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        else -> Color(0xFFFFFCFD).copy(alpha = 0.95f)
    }

    val sheetBorder = when {
        isGlass -> liquidGlassSpecularBorder(0.95f)
        isPipBoy -> BorderStroke(1.2.dp, primary.copy(alpha = 0.65f))
        isPokedex -> BorderStroke(
            1.2.dp,
            Brush.linearGradient(listOf(Color(0xFFFF3B4E).copy(alpha = 0.72f), Color(0xFF00E5FF).copy(alpha = 0.72f)))
        )
        isSpiderVerse -> BorderStroke(
            1.2.dp,
            Brush.linearGradient(listOf(Color(0xFFE62429).copy(alpha = 0.78f), Color(0xFF2F6FE4).copy(alpha = 0.65f)))
        )
        isSymbiote -> BorderStroke(1.dp, Color(0xFFE8EDF2).copy(alpha = 0.28f))
        effectiveDark -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.26f))
        else -> BorderStroke(1.dp, primary.copy(alpha = 0.14f))
    }

    RomanticBackground(themePreset = themePreset, isDark = isDark, modifier = modifier) {
        // Layered atmospheric radial glows and delicate concentric connection arcs
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    if (!effectiveDark && !isGlass) {
                        // Warm editorial blush glow behind top-right and soft peach-rose glow lower-left
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.14f), Color.Transparent),
                                center = Offset(w * 0.85f, h * 0.16f),
                                radius = w * 0.78f
                            )
                        )
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(secondary.copy(alpha = 0.13f), Color.Transparent),
                                center = Offset(w * 0.12f, h * 0.56f),
                                radius = w * 0.72f
                            )
                        )
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(tertiary.copy(alpha = 0.08f), Color.Transparent),
                                center = Offset(w * 0.50f, h * 0.34f),
                                radius = w * 0.58f
                            )
                        )
                    } else if (effectiveDark) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = if (isSymbiote) 0.08f else 0.16f), Color.Transparent),
                                center = Offset(w * 0.50f, h * 0.36f),
                                radius = w * 0.62f
                            )
                        )
                    }

                    // Subtle concentric wave rings framing the hero emblem
                    val ringCenter = Offset(w * 0.50f, h * 0.35f)
                    val arcColor = when {
                        isGlass -> Color.White.copy(alpha = 0.22f)
                        isSymbiote -> Color(0xFFE8EDF2).copy(alpha = 0.07f)
                        isSpiderVerse -> Color(0xFFE62429).copy(alpha = 0.10f)
                        effectiveDark -> primary.copy(alpha = 0.09f)
                        else -> primary.copy(alpha = 0.09f)
                    }
                    listOf(0.28f, 0.42f, 0.58f).forEachIndexed { idx, factor ->
                        drawCircle(
                            color = arcColor.copy(alpha = (arcColor.alpha * (1f - idx * 0.24f)).coerceAtLeast(0.02f)),
                            radius = w * factor,
                            center = ringCenter,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top understated header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = when {
                            isGlass -> Color.White.copy(alpha = 0.24f)
                            isPokedex -> Color(0xFF141D2D).copy(alpha = 0.90f)
                            isSymbiote -> Color(0xFF14141B).copy(alpha = 0.92f)
                            effectiveDark -> MaterialTheme.colorScheme.surface.copy(alpha = 0.68f)
                            else -> Color.White.copy(alpha = 0.78f)
                        },
                        border = when {
                            isGlass -> liquidGlassSpecularBorder(0.90f)
                            isPokedex -> BorderStroke(
                                1.dp,
                                Brush.horizontalGradient(listOf(Color(0xFFFF3B4E), Color(0xFF00E5FF)))
                            )
                            isSpiderVerse -> BorderStroke(
                                1.dp,
                                Brush.horizontalGradient(listOf(Color(0xFFE62429), Color(0xFF2F6FE4)))
                            )
                            else -> BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isGlass) Color.White else primary)
                            )
                            Text(
                                text = when {
                                    isPipBoy -> "SYS // ${stringResource(R.string.auth_mode_badge).uppercase()}"
                                    isPokedex -> "DEX // ${stringResource(R.string.auth_mode_badge)}"
                                    else -> stringResource(R.string.auth_mode_badge)
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = metaFont,
                                    letterSpacing = 0.3.sp
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = if (isGlass) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = APP_VERSION_SHORT,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = metaFont,
                                letterSpacing = 0.4.sp
                            ),
                            color = if (isGlass) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                        )
                        if (onSelectThemePreset != null) {
                            var showThemeMenu by remember { mutableStateOf(false) }
                            val curatedThemes = remember {
                                listOf(
                                    AmorThemePreset.ROSE_CLASSIC,
                                    AmorThemePreset.STARRY_NIGHT,
                                    AmorThemePreset.LIQUID_GLASS,
                                    AmorThemePreset.SPIDER_VERSE_RED,
                                    AmorThemePreset.SYMBIOTE_BLACK,
                                    AmorThemePreset.RAINY_NIGHT,
                                    AmorThemePreset.WARM_SUNSET_DARK,
                                    AmorThemePreset.NIGHT_FOREST,
                                    AmorThemePreset.POKEDEX_TRAINER,
                                    AmorThemePreset.FALLOUT_VAULT3
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { showThemeMenu = true },
                                    modifier = Modifier.testTag("auth_theme_picker_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isGlass -> Color.White.copy(alpha = 0.24f)
                                                    effectiveDark -> MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                                                    else -> Color.White.copy(alpha = 0.82f)
                                                }
                                            )
                                            .border(
                                                0.9.dp,
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.24f),
                                                CircleShape
                                            )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Palette,
                                            contentDescription = stringResource(R.string.auth_theme_picker_label),
                                            tint = if (isGlass) Color.White else primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = showThemeMenu,
                                    onDismissRequest = { showThemeMenu = false }
                                ) {
                                    curatedThemes.forEach { preset ->
                                        val isCurrent = preset == themePreset
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "${preset.emoji} ${preset.displayName}",
                                                    fontFamily = metaFont,
                                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            trailingIcon = if (isCurrent) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            } else null,
                                            onClick = {
                                                showThemeMenu = false
                                                onSelectThemePreset(preset)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Editorial centered hero centerpiece with overlapping floating accents
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(animationSpec = tween(420, easing = FastOutSlowInEasing)) +
                        slideInVertically(
                            initialOffsetY = { it / 10 },
                            animationSpec = tween(420, easing = FastOutSlowInEasing)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(144.dp)
                        ) {
                            // Outer soft glowing halo ring
                            Box(
                                modifier = Modifier
                                    .size(134.dp)
                                    .clip(emblemShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = when {
                                                isGlass -> listOf(Color.White.copy(alpha = 0.24f), Color(0xFF7DD3FC).copy(alpha = 0.14f))
                                                isSpiderVerse -> listOf(Color(0xFFE62429).copy(alpha = 0.22f), Color(0xFF2F6FE4).copy(alpha = 0.18f))
                                                isSymbiote -> listOf(Color(0xFFE8EDF2).copy(alpha = 0.12f), Color(0xFF8B95A1).copy(alpha = 0.06f))
                                                else -> listOf(primary.copy(alpha = 0.16f), secondary.copy(alpha = 0.10f))
                                            }
                                        )
                                    )
                            )

                            // Elevated emblem squircle
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(112.dp)
                                    .shadow(
                                        elevation = if (effectiveDark) 14.dp else 18.dp,
                                        shape = emblemShape,
                                        ambientColor = primary.copy(alpha = 0.28f),
                                        spotColor = primary.copy(alpha = 0.28f)
                                    )
                                    .clip(emblemShape)
                                    .background(
                                        if (effectiveDark) Color(0xFF0E121B) else Color.White
                                    )
                                    .border(
                                        border = when {
                                            isGlass -> liquidGlassSpecularBorder(1f)
                                            isPipBoy -> BorderStroke(1.6.dp, primary)
                                            isPokedex -> BorderStroke(
                                                1.8.dp,
                                                Brush.linearGradient(listOf(Color(0xFFFF3B4E), Color(0xFF00E5FF)))
                                            )
                                            isSpiderVerse -> BorderStroke(
                                                1.8.dp,
                                                Brush.linearGradient(listOf(Color(0xFFE62429), Color(0xFF2F6FE4)))
                                            )
                                            isSymbiote -> BorderStroke(1.2.dp, Color(0xFFE8EDF2).copy(alpha = 0.45f))
                                            else -> BorderStroke(1.2.dp, primary.copy(alpha = 0.22f))
                                        },
                                        shape = emblemShape
                                    )
                                    .padding(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_logo),
                                    contentDescription = stringResource(R.string.app_name),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(innerLogoShape)
                                )
                            }

                            // Overlapping editorial floating accent badge (top-right)
                            Surface(
                                shape = CircleShape,
                                color = if (effectiveDark) MaterialTheme.colorScheme.surface else Color.White,
                                shadowElevation = 6.dp,
                                border = BorderStroke(1.dp, primary.copy(alpha = 0.26f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 2.dp, y = 6.dp)
                                    .size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Overlapping subtle privacy mark (bottom-left)
                            Surface(
                                shape = CircleShape,
                                color = if (effectiveDark) MaterialTheme.colorScheme.surfaceVariant else Color.White,
                                shadowElevation = 5.dp,
                                border = BorderStroke(1.dp, secondary.copy(alpha = 0.30f)),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = (-2).dp, y = (-6).dp)
                                    .size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (effectiveDark) MaterialTheme.colorScheme.onSurface else secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(26.dp))

                        Text(
                            text = if (isPipBoy) "AMOR_DIARIO_OS" else stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = titleFont,
                                fontSize = if (isPipBoy) 28.sp else 38.sp,
                                lineHeight = if (isPipBoy) 34.sp else 44.sp,
                                letterSpacing = if (isPipBoy) 1.sp else (-0.4).sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isPipBoy -> primary
                                isGlass -> Color.White
                                else -> MaterialTheme.colorScheme.onBackground
                            },
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = stringResource(R.string.auth_tagline),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = metaFont,
                                lineHeight = 23.sp
                            ),
                            textAlign = TextAlign.Center,
                            color = if (isGlass) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.widthIn(max = 290.dp)
                        )
                    }
                }

                // Bottom-anchored frosted welcome & sign-in sheet
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(animationSpec = tween(480, delayMillis = 80, easing = FastOutSlowInEasing)) +
                        slideInVertically(
                            initialOffsetY = { it / 6 },
                            animationSpec = tween(480, delayMillis = 80, easing = FastOutSlowInEasing)
                        )
                ) {
                    Surface(
                        shape = sheetShape,
                        color = sheetContainerColor,
                        shadowElevation = if (effectiveDark) 8.dp else 14.dp,
                        border = sheetBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 440.dp)
                            .padding(bottom = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Three clean connection highlights
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                AuthFeatureHighlight(
                                    icon = Icons.Rounded.ChatBubbleOutline,
                                    label = stringResource(R.string.auth_feature_chat),
                                    accent = primary,
                                    fontFamily = metaFont,
                                    isDark = effectiveDark,
                                    modifier = Modifier.weight(1f)
                                )
                                AuthFeatureHighlight(
                                    icon = Icons.Rounded.AutoAwesome,
                                    label = stringResource(R.string.auth_feature_memories),
                                    accent = secondary,
                                    fontFamily = metaFont,
                                    isDark = effectiveDark,
                                    modifier = Modifier.weight(1f)
                                )
                                AuthFeatureHighlight(
                                    icon = Icons.Rounded.SportsEsports,
                                    label = stringResource(R.string.auth_feature_games),
                                    accent = if (isSymbiote) Color(0xFFCBD4DF) else tertiary,
                                    fontFamily = metaFont,
                                    isDark = effectiveDark,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = if (effectiveDark) 0.18f else 0.14f)
                            )

                            Text(
                                text = stringResource(R.string.auth_welcome_hint),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = metaFont,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = onGoogleClick,
                                enabled = !isLoading,
                                shape = ctaShape,
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = if (effectiveDark) 2.dp else 4.dp,
                                    pressedElevation = 1.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.auth_connecting),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = metaFont,
                                            fontSize = 15.sp
                                        ),
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    GoogleBadgeMark(modifier = Modifier.size(26.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = stringResource(R.string.auth_google_signin),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = metaFont,
                                            fontSize = 15.sp
                                        ),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (cancelledMessage != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.80f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = cancelledMessage,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = metaFont),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }

                            if (errorMessage != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.88f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = errorMessage,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = metaFont),
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = onOpenPrivacy) {
                                    Text(
                                        text = stringResource(R.string.auth_privacy),
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = metaFont),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "·",
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                )
                                TextButton(onClick = onOpenTerms) {
                                    Text(
                                        text = stringResource(R.string.auth_terms),
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = metaFont),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureHighlight(
    icon: ImageVector,
    label: String,
    accent: Color,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (isDark) 0.18f else 0.11f))
                .border(0.8.dp, accent.copy(alpha = if (isDark) 0.30f else 0.20f), CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(19.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = fontFamily,
                fontSize = 11.sp
            ),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun GoogleBadgeMark(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White)
            .padding(4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = size.minDimension * 0.22f
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(inset, inset)
            // Red top arc
            drawArc(
                color = Color(0xFFEA4335),
                startAngle = -145f,
                sweepAngle = 105f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Yellow left arc
            drawArc(
                color = Color(0xFFFBBC05),
                startAngle = 140f,
                sweepAngle = 75f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Green bottom arc
            drawArc(
                color = Color(0xFF34A853),
                startAngle = 35f,
                sweepAngle = 105f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Blue right arc + horizontal bar
            drawArc(
                color = Color(0xFF4285F4),
                startAngle = -15f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            drawLine(
                color = Color(0xFF4285F4),
                start = Offset(size.width * 0.50f, size.height * 0.50f),
                end = Offset(size.width - inset * 0.6f, size.height * 0.50f),
                strokeWidth = stroke,
                cap = StrokeCap.Butt
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthScreenDefaultPreview() {
    AmorDiarioTheme(themePreset = AmorThemePreset.ROSE_CLASSIC) {
        AuthScreenContent(
            themePreset = AmorThemePreset.ROSE_CLASSIC,
            isDark = false,
            isLoading = false,
            errorMessage = null,
            cancelledMessage = null,
            onGoogleClick = {},
            onOpenPrivacy = {},
            onOpenTerms = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthScreenLiquidGlassPreview() {
    AmorDiarioTheme(themePreset = AmorThemePreset.LIQUID_GLASS) {
        AuthScreenContent(
            themePreset = AmorThemePreset.LIQUID_GLASS,
            isDark = false,
            isLoading = false,
            errorMessage = null,
            cancelledMessage = null,
            onGoogleClick = {},
            onOpenPrivacy = {},
            onOpenTerms = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthScreenSpiderVersePreview() {
    AmorDiarioTheme(themePreset = AmorThemePreset.SPIDER_VERSE_RED) {
        AuthScreenContent(
            themePreset = AmorThemePreset.SPIDER_VERSE_RED,
            isDark = true,
            isLoading = false,
            errorMessage = null,
            cancelledMessage = null,
            onGoogleClick = {},
            onOpenPrivacy = {},
            onOpenTerms = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthScreenPipBoyPreview() {
    AmorDiarioTheme(themePreset = AmorThemePreset.FALLOUT_VAULT3) {
        AuthScreenContent(
            themePreset = AmorThemePreset.FALLOUT_VAULT3,
            isDark = true,
            isLoading = false,
            errorMessage = null,
            cancelledMessage = null,
            onGoogleClick = {},
            onOpenPrivacy = {},
            onOpenTerms = {}
        )
    }
}
