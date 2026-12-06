package com.example.amordiario.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.view.ViewGroup
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import java.util.Locale

data class ActiveCallSession(
    val roomUrl: String,
    val audioOnly: Boolean,
    val partnerName: String
)

fun buildCoupleJitsiEmbedUrl(baseUrl: String, audioOnly: Boolean, displayName: String): String {
    val cleanBase = baseUrl.substringBefore("#").ifBlank { "https://meet.jit.si/AmorDiarioSalaPareja" }
    val encodedName = Uri.encode(displayName.ifBlank { "Mi Amor" })
    return "$cleanBase#config.prejoinPageEnabled=false" +
        "&config.disableDeepLinking=true" +
        "&config.startWithVideoMuted=$audioOnly" +
        "&config.startWithAudioMuted=false" +
        "&userInfo.displayName=%22$encodedName%22"
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppCallScreen(
    session: ActiveCallSession,
    myName: String,
    onHangUp: () -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    val requiredPerms = remember(session.audioOnly) {
        if (session.audioOnly) {
            arrayOf(Manifest.permission.RECORD_AUDIO)
        } else {
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        }
    }

    var permissionsGranted by remember(session) {
        mutableStateOf(
            requiredPerms.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(!session.audioOnly) }
    var pageLoaded by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val micOk = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val camOk = session.audioOnly ||
            results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        permissionsGranted = micOk && camOk
        permissionDenied = !permissionsGranted
    }

    LaunchedEffect(session) {
        if (!permissionsGranted) {
            permissionLauncher.launch(requiredPerms)
        }
    }

    LaunchedEffect(permissionsGranted) {
        if (permissionsGranted) {
            while (true) {
                delay(1000L)
                elapsedSec++
            }
        }
    }

    DisposableEffect(Unit) {
        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
        @Suppress("DEPRECATION")
        audioManager.isSpeakerphoneOn = isSpeakerOn
        onDispose {
            audioManager.isMicrophoneMute = false
            @Suppress("DEPRECATION")
            audioManager.isSpeakerphoneOn = false
            audioManager.mode = AudioManager.MODE_NORMAL
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
            webViewRef = null
        }
    }

    val embedUrl = remember(session, myName) {
        buildCoupleJitsiEmbedUrl(session.roomUrl, session.audioOnly, myName)
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            color = Color(0xFF140D1C),
            contentColor = Color.White,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Call Status HUD
                Surface(
                    color = Color(0xFF211530),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE91E63).copy(alpha = 0.25f))
                            ) {
                                Icon(
                                    imageVector = if (session.audioOnly) Icons.Default.PhoneInTalk else Icons.Default.Videocam,
                                    contentDescription = null,
                                    tint = Color(0xFFFF80AB)
                                )
                            }
                            Column {
                                Text(
                                    text = "${if (session.audioOnly) "Llamada con" else "Videollamada con"} ${session.partnerName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                val mins = elapsedSec / 60
                                val secs = elapsedSec % 60
                                Text(
                                    text = if (permissionsGranted) {
                                        "En sala privada · ${String.format(Locale.US, "%02d:%02d", mins, secs)}"
                                    } else {
                                        "Esperando permisos de audio/cámara..."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFF8BBD0)
                                )
                            }
                        }

                        FilledTonalIconButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(session.roomUrl)))
                                }
                            }
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = "Abrir en navegador externo")
                        }
                    }
                }

                // Main WebRTC Call Canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (!permissionsGranted) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(if (session.audioOnly) "📞" else "📹", fontSize = 52.sp)
                            Text(
                                text = if (permissionDenied) {
                                    "Necesitamos permiso de micrófono${if (!session.audioOnly) " y cámara" else ""} para conectar la llamada dentro de Amor Diario."
                                } else {
                                    "Preparando llamada segura con ${session.partnerName}..."
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                            Button(
                                onClick = { permissionLauncher.launch(requiredPerms) },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Permitir Audio / Cámara")
                            }
                            OutlinedButton(
                                onClick = onHangUp,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Cancelar", color = Color.White)
                            }
                        }
                    } else {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.useWideViewPort = true
                                    settings.loadWithOverviewMode = true
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            val url = request?.url?.toString().orEmpty()
                                            return !(url.startsWith("https://meet.jit.si") || url.startsWith("about:"))
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            pageLoaded = true
                                        }
                                    }
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onPermissionRequest(request: PermissionRequest?) {
                                            request?.grant(request.resources)
                                        }
                                    }
                                    webViewRef = this
                                    loadUrl(embedUrl)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        if (!pageLoaded) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0xCC211530)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.5.dp,
                                        color = Color(0xFFFF80AB)
                                    )
                                    Text(
                                        text = "Conectando sala en vivo...",
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Call Controls Bar
                Surface(
                    color = Color(0xFF211530),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            FilledIconButton(
                                onClick = {
                                    isMuted = !isMuted
                                    audioManager.isMicrophoneMute = isMuted
                                },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = if (isMuted) Color(0xFFFF5252) else Color(0xFF392752),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .size(56.dp)
                                    .testTag("in_app_call_mute")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                    contentDescription = if (isMuted) "Activar micrófono" else "Silenciar micrófono"
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isMuted) "Silenciado" else "Micrófono",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE0CFE8)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            FilledIconButton(
                                onClick = onHangUp,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = Color(0xFFD50000),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .size(64.dp)
                                    .testTag("in_app_call_hangup")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CallEnd,
                                    contentDescription = "Colgar llamada",
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Colgar",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF8A80)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            FilledIconButton(
                                onClick = {
                                    isSpeakerOn = !isSpeakerOn
                                    @Suppress("DEPRECATION")
                                    audioManager.isSpeakerphoneOn = isSpeakerOn
                                },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = if (isSpeakerOn) Color(0xFFE91E63) else Color(0xFF392752),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .size(56.dp)
                                    .testTag("in_app_call_speaker")
                            ) {
                                Icon(
                                    imageVector = if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeDown,
                                    contentDescription = if (isSpeakerOn) "Desactivar altavoz" else "Activar altavoz"
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isSpeakerOn) "Altavoz" else "Auricular",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE0CFE8)
                            )
                        }
                    }
                }
            }
        }
    }
}
