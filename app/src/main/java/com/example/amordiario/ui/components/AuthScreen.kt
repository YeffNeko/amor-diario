package com.example.amordiario.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.res.stringResource
import com.example.amordiario.data.AppLanguage
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.LocalSoundManager
import com.example.amordiario.R
import com.example.amordiario.auth.attemptAutoSignIn
import com.example.amordiario.auth.onGoogleSignInClicked
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.ui.theme.AmorDiarioTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    themePreset: AmorThemePreset = AmorThemePreset.ROSE_CLASSIC,
    isDark: Boolean = themePreset.isDark,
    appLanguage: AppLanguage = AppLanguage.ES,
    onSelectLanguage: (AppLanguage) -> Unit = {},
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
        appLanguage = appLanguage,
        onSelectLanguage = onSelectLanguage,
        isLoading = isLoading,
        errorMessage = errorMessage,
        cancelledMessage = cancelledMessage,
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
    appLanguage: AppLanguage = AppLanguage.ES,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    isLoading: Boolean,
    errorMessage: String?,
    cancelledMessage: String?,
    onGoogleClick: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlass = themePreset == AmorThemePreset.LIQUID_GLASS
    val isPipBoy = themePreset == AmorThemePreset.FALLOUT_VAULT3
    val emblemShape = if (isPipBoy) RoundedCornerShape(10.dp) else RoundedCornerShape(28.dp)
    val pillShape = if (isPipBoy) RoundedCornerShape(4.dp) else RoundedCornerShape(999.dp)

    RomanticBackground(themePreset = themePreset, isDark = isDark, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top subtle mode badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = pillShape,
                        color = if (isGlass) {
                            Color.White.copy(alpha = 0.28f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                        },
                        border = if (isGlass) liquidGlassSpecularBorder(0.95f) else BorderStroke(
                            width = 0.9.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        )
                    ) {
                        Text(
                            text = if (isPipBoy) "SYS // ${stringResource(R.string.auth_mode_badge).uppercase()}" else stringResource(R.string.auth_mode_badge),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                            fontWeight = FontWeight.SemiBold,
                            color = if (isGlass) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = APP_VERSION_SHORT,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                        color = if (isGlass) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Compact live language bar (ES / EN / JA / KO / HI)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == appLanguage
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLanguage(lang) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            label = {
                                Text(
                                    text = "${lang.flagEmoji} ${lang.badge}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.testTag("auth_lang_${lang.code}")
                        )
                    }
                }
            }

            // Center minimal focal identity & Google Sign-In
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(emblemShape)
                        .background(
                            Brush.linearGradient(
                                colors = if (isPipBoy) {
                                    listOf(Color(0xFF07130A), Color(0xFF0D2411))
                                } else {
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f)
                                    )
                                }
                            )
                        )
                        .border(
                            border = when {
                                isGlass -> liquidGlassSpecularBorder(1f)
                                isPipBoy -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            },
                            shape = emblemShape
                        )
                        .padding(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_logo),
                        contentDescription = "Logo Amor Diario",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(if (isPipBoy) RoundedCornerShape(6.dp) else RoundedCornerShape(22.dp))
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = if (isPipBoy) "AMOR_DIARIO_OS" else stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = AmorDisplayLetterFont),
                    fontWeight = FontWeight.ExtraBold,
                    color = when {
                        isPipBoy -> MaterialTheme.colorScheme.primary
                        isGlass -> Color.White
                        else -> MaterialTheme.colorScheme.onBackground
                    },
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.auth_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = if (isGlass) Color(0xFFE0F2FE) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.widthIn(max = 300.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                AmorGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = amorCardShape(),
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onGoogleClick,
                            enabled = !isLoading,
                            shape = amorControlShape(),
                            colors = if (isPipBoy) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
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
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                GoogleBadgeMark(modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.auth_google_signin),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (cancelledMessage != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
                                shape = amorControlShape(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = cancelledMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        if (errorMessage != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.88f),
                                shape = amorControlShape(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Discreet legal footer
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onOpenPrivacy) {
                    Text(
                        text = stringResource(R.string.auth_privacy),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                        color = if (isGlass) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("·", color = if (isGlass) Color(0xFFBAE6FD) else MaterialTheme.colorScheme.outline)
                TextButton(onClick = onOpenTerms) {
                    Text(
                        text = stringResource(R.string.auth_terms),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont),
                        color = if (isGlass) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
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
