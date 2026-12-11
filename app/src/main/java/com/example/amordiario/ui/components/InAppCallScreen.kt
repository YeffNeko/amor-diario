package com.example.amordiario.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.amordiario.R
import com.example.amordiario.call.CallSessionUiState
import com.example.amordiario.call.CallStatus
import com.example.amordiario.call.CallType
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.ImageAndDrawingCodec
import kotlinx.coroutines.delay
import org.webrtc.SurfaceViewRenderer
import java.util.Locale

@Composable
fun InAppCallScreen(
    state: CallSessionUiState,
    onAcceptCall: () -> Unit,
    onDeclineCall: () -> Unit,
    onHangUp: () -> Unit,
    onStopRingtoneImmediate: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleCamera: () -> Unit,
    onSwitchCamera: () -> Unit,
    onAttachLocalRenderer: (SurfaceViewRenderer) -> Unit,
    onDetachLocalRenderer: (SurfaceViewRenderer) -> Unit,
    onAttachRemoteRenderer: (SurfaceViewRenderer) -> Unit,
    onDetachRemoteRenderer: (SurfaceViewRenderer) -> Unit
) {
    val context = LocalContext.current
    val isVideo = state.callType == CallType.VIDEO
    val requiredPerms = remember(isVideo) {
        if (isVideo) {
            arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
        } else {
            arrayOf(Manifest.permission.RECORD_AUDIO)
        }
    }

    var permissionDeniedPrompt by remember(state.callId) { mutableStateOf(false) }

    val incomingPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val micOk = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val camOk = !isVideo ||
            results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (micOk && camOk) {
            permissionDeniedPrompt = false
            onAcceptCall()
        } else {
            permissionDeniedPrompt = true
        }
    }

    fun requestPermissionsAndAccept() {
        onStopRingtoneImmediate()
        val alreadyGranted = requiredPerms.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (alreadyGranted) {
            permissionDeniedPrompt = false
            onAcceptCall()
        } else {
            incomingPermLauncher.launch(requiredPerms)
        }
    }

    var elapsedSeconds by remember(state.callId, state.connectedAtMillis) {
        mutableIntStateOf(
            if (state.connectedAtMillis > 0L) {
                ((System.currentTimeMillis() - state.connectedAtMillis) / 1000L).toInt().coerceAtLeast(0)
            } else {
                0
            }
        )
    }

    LaunchedEffect(state.status, state.connectedAtMillis) {
        if (state.status == CallStatus.CONNECTED) {
            val baseTs = if (state.connectedAtMillis > 0L) state.connectedAtMillis else System.currentTimeMillis()
            while (true) {
                elapsedSeconds = ((System.currentTimeMillis() - baseTs) / 1000L).toInt().coerceAtLeast(0)
                delay(1_000L)
            }
        }
    }

    val partnerAvatarBitmap = remember(state.partnerAvatarBase64) {
        ImageAndDrawingCodec.decodeBase64ToBitmap(state.partnerAvatarBase64)?.asImageBitmap()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "call_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val bgBrush = remember(isVideo) {
        if (isVideo) {
            Brush.verticalGradient(
                colors = listOf(Color(0xFF0A0D16), Color(0xFF131A2C), Color(0xFF090B12))
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0xFF1A0F24), Color(0xFF281338), Color(0xFF100918))
            )
        }
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
        ) {
            // Remote video canvas when active video call is connecting/connected
            val showVideoStreams = isVideo && (state.status == CallStatus.CONNECTING || state.status == CallStatus.CONNECTED)
            if (showVideoStreams) {
                var remoteRendererRef by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
                DisposableEffect(state.callId) {
                    onDispose {
                        remoteRendererRef?.let { onDetachRemoteRenderer(it) }
                        remoteRendererRef = null
                    }
                }
                AndroidView(
                    factory = { ctx ->
                        SurfaceViewRenderer(ctx).also { renderer ->
                            remoteRendererRef = renderer
                            onAttachRemoteRenderer(renderer)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Subtle scrim for legibility over remote video
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.46f),
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.62f)
                                )
                            )
                        )
                )
            }

            // Main Safe Area HUD + Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // Top Status Bar + Optional Local PiP
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFF7CF5B5),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = when (state.status) {
                                    CallStatus.CONNECTED -> {
                                        val mins = elapsedSeconds / 60
                                        val secs = elapsedSeconds % 60
                                        String.format(Locale.US, "%s · %02d:%02d", state.callType.label, mins, secs)
                                    }
                                    CallStatus.CONNECTING -> "Conectando en vivo..."
                                    CallStatus.RINGING -> if (state.isOutgoing) "Llamando..." else "Llamada entrante"
                                    else -> state.callType.label
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    // Local Camera PiP preview
                    if (showVideoStreams && state.isCameraEnabled) {
                        var localRendererRef by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
                        DisposableEffect(state.callId) {
                            onDispose {
                                localRendererRef?.let { onDetachLocalRenderer(it) }
                                localRendererRef = null
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
                            shadowElevation = 8.dp,
                            modifier = Modifier.size(width = 104.dp, height = 146.dp)
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    SurfaceViewRenderer(ctx).apply {
                                        setZOrderMediaOverlay(true)
                                    }.also { renderer ->
                                        localRendererRef = renderer
                                        onAttachLocalRenderer(renderer)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // Center Avatar & Status (shown on Voice calls or before Video connects)
                if (!showVideoStreams || !state.isMediaConnected) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(bottom = 64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (state.status == CallStatus.RINGING || state.status == CallStatus.CONNECTING) {
                                Box(
                                    modifier = Modifier
                                        .size(152.dp)
                                        .scale(pulseScale)
                                        .alpha(pulseAlpha)
                                        .clip(CircleShape)
                                        .background(
                                            if (isVideo) Color(0xFF56CCF2) else Color(0xFFFF6B9D)
                                        )
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.32f)),
                                modifier = Modifier.size(124.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    when {
                                        partnerAvatarBitmap != null -> {
                                            Image(
                                                bitmap = partnerAvatarBitmap,
                                                contentDescription = state.partnerName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                            )
                                        }
                                        !state.partnerPhotoUrl.isNullOrBlank() -> {
                                            AsyncImage(
                                                model = state.partnerPhotoUrl,
                                                contentDescription = state.partnerName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                            )
                                        }
                                        else -> {
                                            val initials = state.partnerName
                                                .trim()
                                                .split(" ")
                                                .filter { it.isNotBlank() }
                                                .take(2)
                                                .joinToString("") { it.first().uppercaseChar().toString() }
                                                .ifBlank { "💞" }
                                            Text(
                                                text = initials,
                                                fontSize = 36.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = state.partnerName,
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = AmorDisplayLetterFont,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = when {
                                    permissionDeniedPrompt ->
                                        "Activa micrófono${if (isVideo) " y cámara" else ""} para contestar"
                                    state.status == CallStatus.CONNECTED -> {
                                        val mins = elapsedSeconds / 60
                                        val secs = elapsedSeconds % 60
                                        String.format(Locale.US, "En llamada · %02d:%02d", mins, secs)
                                    }
                                    state.status == CallStatus.CONNECTING -> "Conectando audio y señal..."
                                    state.isOutgoing -> "Timbrando..."
                                    else -> "${state.callType.label} entrante en Amor Diario"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                fontFamily = AmorReadableBodyFont,
                                color = Color.White.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center
                            )
                        }

                        AnimatedVisibility(
                            visible = permissionDeniedPrompt,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = onDeclineCall,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(stringResource(R.string.call_decline), color = Color.White)
                                }
                                Button(
                                    onClick = { requestPermissionsAndAccept() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(stringResource(R.string.call_allow_and_answer), color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Bottom Controls Dock
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xCC161322),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    if (!state.isOutgoing && state.status == CallStatus.RINGING) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CallRoundControl(
                                icon = Icons.Default.CallEnd,
                                label = stringResource(R.string.call_decline),
                                containerColor = Color(0xFFE53935),
                                iconTint = Color.White,
                                sizeDp = 64,
                                testTag = "in_app_call_decline",
                                onClick = onDeclineCall
                            )
                            CallRoundControl(
                                icon = if (isVideo) Icons.Default.Videocam else Icons.Default.Call,
                                label = "Contestar",
                                containerColor = Color(0xFF1DB954),
                                iconTint = Color.White,
                                sizeDp = 64,
                                testTag = "in_app_call_accept",
                                onClick = { requestPermissionsAndAccept() }
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CallRoundControl(
                                icon = if (state.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                label = if (state.isMuted) "Silencio" else "Micrófono",
                                containerColor = if (state.isMuted) Color(0xFFE53935) else Color.White.copy(alpha = 0.16f),
                                iconTint = Color.White,
                                sizeDp = 52,
                                testTag = "in_app_call_mute",
                                onClick = onToggleMute
                            )

                            CallRoundControl(
                                icon = if (state.isSpeakerOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeDown,
                                label = if (state.isSpeakerOn) "Altavoz" else "Auricular",
                                containerColor = if (state.isSpeakerOn) Color(0xFFFF5F9E) else Color.White.copy(alpha = 0.16f),
                                iconTint = Color.White,
                                sizeDp = 52,
                                testTag = "in_app_call_speaker",
                                onClick = onToggleSpeaker
                            )

                            if (isVideo) {
                                CallRoundControl(
                                    icon = if (state.isCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                                    label = if (state.isCameraEnabled) "Cámara" else "Sin cam",
                                    containerColor = if (!state.isCameraEnabled) Color(0xFFE53935) else Color.White.copy(alpha = 0.16f),
                                    iconTint = Color.White,
                                    sizeDp = 52,
                                    testTag = "in_app_call_toggle_camera",
                                    onClick = onToggleCamera
                                )
                                CallRoundControl(
                                    icon = Icons.Default.Cameraswitch,
                                    label = "Voltear",
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    iconTint = Color.White,
                                    sizeDp = 52,
                                    testTag = "in_app_call_switch_camera",
                                    onClick = onSwitchCamera
                                )
                            }

                            CallRoundControl(
                                icon = Icons.Default.CallEnd,
                                label = if (state.status == CallStatus.RINGING) "Cancelar" else "Colgar",
                                containerColor = Color(0xFFE53935),
                                iconTint = Color.White,
                                sizeDp = 60,
                                testTag = "in_app_call_hangup",
                                onClick = onHangUp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallRoundControl(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    iconTint: Color,
    sizeDp: Int,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilledIconButton(
            onClick = onClick,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = containerColor,
                contentColor = iconTint
            ),
            modifier = Modifier
                .size(sizeDp.dp)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size((sizeDp * 0.46f).dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = AmorMetaSnasmFont,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1
        )
    }
}
