package com.example.amordiario.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.amordiario.R
import com.example.amordiario.data.FriendshipRequestDoc
import com.example.amordiario.data.HandleHelper
import com.example.amordiario.data.NumericUidHelper
import com.example.amordiario.data.UserHandleDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.ImageAndDrawingCodec
import com.example.amordiario.util.LocalSoundManager

@Composable
fun FriendRequestDialog(
    myHandle: String,
    memberCount: Int,
    partnerDisplayName: String,
    currentMode: String,
    initialSearchHandle: String = "",
    searchResult: UserHandleDoc?,
    searchInProgress: Boolean,
    searchError: String?,
    incomingRequests: List<FriendshipRequestDoc>,
    outgoingRequests: List<FriendshipRequestDoc>,
    onSearchByHandle: (String) -> Unit,
    onSendRequest: (UserHandleDoc, relationshipMode: String) -> Unit,
    onRespondRequest: (FriendshipRequestDoc, accept: Boolean, mode: String) -> Unit,
    onCancelOutgoingRequest: (String) -> Unit,
    onDismiss: () -> Unit,
    isAccountLoading: Boolean = false,
    accountErrorMessage: String? = null,
    onRetryAccountSetup: () -> Unit = {},
    myUid: String = "",
    myDisplayName: String = "Tú",
    myAvatarBase64: String? = null,
    myPhotoUrl: String? = null,
    partnerHandle: String = "",
    unlinkBusy: Boolean = false,
    onUnlinkPartner: () -> Unit = {}
) {
    val context = LocalContext.current
    val soundManager = LocalSoundManager.current
    var query by remember(initialSearchHandle) { mutableStateOf(initialSearchHandle) }
    var showUnlinkConfirm by remember { mutableStateOf(false) }
    var selectedMode by remember(currentMode) {
        mutableStateOf(if (currentMode == "nearby") "nearby" else "distance")
    }

    val chooserTitle = stringResource(R.string.connect_dialog_share_chooser_title)
    val shareUnavailableMsg = stringResource(R.string.connect_dialog_share_unavailable)

    fun shareInviteLink() {
        soundManager?.play(AppSoundEffect.OPEN_LINK)
        val normalized = com.example.amordiario.data.UsernameHelper.normalize(myHandle)
        val cleanHandle = if (normalized.isNotBlank()) "@$normalized" else myHandle.ifBlank { "@amordiario" }
        val encodedUser = android.net.Uri.encode(cleanHandle.removePrefix("@"))
        val appLink = "amordiario://invite?user=$encodedUser"
        val text = context.getString(R.string.connect_invite_share_fmt, cleanHandle, appLink)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
        } catch (_: Exception) {
            soundManager?.play(AppSoundEffect.ERROR)
            Toast.makeText(context, shareUnavailableMsg, Toast.LENGTH_SHORT).show()
        }
    }

    val bondDialogBg = androidx.compose.ui.graphics.Color(0xFF12131A)
    val bondCardBg = androidx.compose.ui.graphics.Color(0xFF1B1D27)
    val bondCardBorder = androidx.compose.ui.graphics.Color(0xFF313548)
    val bondFieldBg = androidx.compose.ui.graphics.Color(0xFF14151E)
    val bondTextPrimary = androidx.compose.ui.graphics.Color(0xFFF3F4F8)
    val bondTextMuted = androidx.compose.ui.graphics.Color(0xFFB5BACB)
    val bondAccent = androidx.compose.ui.graphics.Color(0xFFF48FB1)
    val bondAccentText = androidx.compose.ui.graphics.Color(0xFF1B1117)
    val bondSuccess = androidx.compose.ui.graphics.Color(0xFF86EFAC)
    val bondError = androidx.compose.ui.graphics.Color(0xFFFDA4AF)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = bondDialogBg,
            contentColor = bondTextPrimary,
            border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 700.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = "Vincular pareja",
                            tint = bondAccent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Conectar Vínculo",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmorDisplayLetterFont),
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary
                        )
                    }
                    IconButton(onClick = {
                        soundManager?.play(AppSoundEffect.TAP)
                        onDismiss()
                    }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = bondTextMuted
                        )
                    }
                }

                // My Unique Handle Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = bondCardBg,
                        contentColor = bondTextPrimary
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tu @usuario único",
                                style = MaterialTheme.typography.labelSmall,
                                color = bondTextMuted
                            )
                            val needsRetry = myHandle.isBlank() && (!accountErrorMessage.isNullOrBlank() || !isAccountLoading)
                            val handleLabel = when {
                                myHandle.isNotBlank() -> myHandle
                                isAccountLoading -> "Sincronizando identidad…"
                                else -> "No disponible"
                            }
                            Text(
                                text = handleLabel,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorMetaSnasmFont),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (needsRetry) bondError else bondAccent
                            )
                            Text(
                                text = when {
                                    needsRetry -> accountErrorMessage?.ifBlank { "No se pudo cargar tu @usuario." }
                                        ?: "No se pudo cargar tu @usuario."
                                    memberCount >= 2 -> "Vinculado con $partnerDisplayName 💞"
                                    else -> "Compártelo para recibir una solicitud."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = bondTextMuted
                            )
                            if (needsRetry) {
                                TextButton(
                                    onClick = {
                                        soundManager?.play(AppSoundEffect.TAP)
                                        onRetryAccountSetup()
                                    },
                                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                        contentColor = bondAccent
                                    ),
                                    modifier = Modifier.testTag("dialog_retry_handle_button")
                                ) {
                                    Text("Reintentar carga", fontFamily = AmorMetaSnasmFont)
                                }
                            }
                        }
                        IconButton(
                            enabled = myHandle.isNotBlank(),
                            onClick = {
                                soundManager?.play(AppSoundEffect.COPY_LINK)
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("AmorHandle", myHandle))
                                Toast.makeText(
                                    context,
                                    "ID copiado: $myHandle",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.testTag("copy_my_handle_button")
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Copiar @usuario",
                                tint = if (myHandle.isNotBlank()) bondTextPrimary else bondTextMuted.copy(alpha = 0.45f)
                            )
                        }
                    }
                    if (memberCount >= 2 || partnerHandle.isNotBlank()) {
                        val isFullyLinked = memberCount >= 2
                        HorizontalDivider(
                            color = bondCardBorder,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isFullyLinked) "Vínculo activo" else "Esperando confirmación",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isFullyLinked) bondSuccess else androidx.compose.ui.graphics.Color(0xFFFDE68A)
                                )
                                val formattedPartnerHandle = HandleHelper.formatHandleDisplay(partnerHandle)
                                Text(
                                    text = if (formattedPartnerHandle.isNotBlank()) {
                                        "$partnerDisplayName ($formattedPartnerHandle)"
                                    } else {
                                        partnerDisplayName
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AmorMetaSnasmFont),
                                    fontWeight = FontWeight.Bold,
                                    color = bondTextPrimary
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.ALERT)
                                    showUnlinkConfirm = true
                                },
                                enabled = !unlinkBusy,
                                shape = RoundedCornerShape(12.dp),
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    contentColor = bondError
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    bondError.copy(alpha = 0.55f)
                                ),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("unlink_partner_button")
                            ) {
                                Text(
                                    text = if (unlinkBusy) "Quitando…" else "Desvincular",
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Direct UID sharing card: circular avatar + FULL 9-digit numericUid (no truncation) + compact Copiar
                if (myUid.isNotBlank()) {
                    val numericUid = remember(myUid) { NumericUidHelper.fromUid(myUid) }
                    val selfAvatarBitmap = remember(myAvatarBase64) {
                        ImageAndDrawingCodec.decodeBase64ToBitmap(myAvatarBase64)?.asImageBitmap()
                    }
                    var photoLoadFailed by remember(myPhotoUrl) { mutableStateOf(false) }
                    val fallbackInitial = myDisplayName.trim().firstOrNull()?.uppercaseChar()?.toString()

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = bondCardBg,
                            contentColor = bondTextPrimary
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Key,
                                        contentDescription = "Tu UID directo",
                                        tint = bondAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Tu UID directo",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = bondTextPrimary
                                    )
                                }
                                Text(
                                    text = "9 dígitos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = bondSuccess
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bondFieldBg,
                                border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(androidx.compose.ui.graphics.Color(0xFF282B3A))
                                            .border(
                                                width = 1.5.dp,
                                                color = bondAccent.copy(alpha = 0.72f),
                                                shape = CircleShape
                                            )
                                            .testTag("direct_uid_avatar")
                                    ) {
                                        when {
                                            selfAvatarBitmap != null -> {
                                                Image(
                                                    bitmap = selfAvatarBitmap,
                                                    contentDescription = "Tu foto de perfil",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            !myPhotoUrl.isNullOrBlank() && !photoLoadFailed -> {
                                                AsyncImage(
                                                    model = myPhotoUrl,
                                                    contentDescription = "Tu foto de perfil",
                                                    contentScale = ContentScale.Crop,
                                                    onError = { photoLoadFailed = true },
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            !fallbackInitial.isNullOrBlank() -> {
                                                Text(
                                                    text = fallbackInitial,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = bondTextPrimary
                                                )
                                            }
                                            else -> {
                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = "Perfil",
                                                    tint = bondTextPrimary,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = numericUid,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = AmorMetaSnasmFont,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = bondTextPrimary,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("direct_numeric_uid")
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    OutlinedButton(
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.COPY_LINK)
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("AmorUID", numericUid))
                                            Toast.makeText(
                                                context,
                                                "UID copiado: $numericUid",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                            containerColor = androidx.compose.ui.graphics.Color(0xFF232634),
                                            contentColor = bondTextPrimary
                                        ),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("copy_my_uid_button")
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar UID", modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copiar", fontSize = 12.sp, fontFamily = AmorMetaSnasmFont, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }

                // Incoming Friend Requests
                if (incomingRequests.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = bondCardBg,
                            contentColor = bondTextPrimary
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Solicitudes recibidas (${incomingRequests.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = bondAccent
                            )
                            incomingRequests.forEach { req ->
                                var acceptMode by remember(req.id) { mutableStateOf(req.relationshipMode) }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bondFieldBg,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${req.fromName} (${req.fromHandle})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = bondTextPrimary
                                        )
                                        Text(
                                            text = "Quiere vincularse contigo. Elige su modalidad:",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = bondTextMuted
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FilterChip(
                                                selected = acceptMode == "distance",
                                                onClick = {
                                                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                                    acceptMode = "distance"
                                                },
                                                label = { Text("A distancia", color = bondTextPrimary) }
                                            )
                                            FilterChip(
                                                selected = acceptMode == "nearby",
                                                onClick = {
                                                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                                    acceptMode = "nearby"
                                                },
                                                label = { Text("Cercana", color = bondTextPrimary) }
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    soundManager?.play(AppSoundEffect.FRIEND_REJECT)
                                                    onRespondRequest(req, false, acceptMode)
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                                    contentColor = bondTextPrimary
                                                ),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("reject_request_${req.id}")
                                            ) {
                                                Text("Rechazar", fontFamily = AmorMetaSnasmFont)
                                            }
                                            Button(
                                                onClick = {
                                                    soundManager?.play(AppSoundEffect.FRIEND_ACCEPT)
                                                    onRespondRequest(req, true, acceptMode)
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                                    containerColor = bondAccent,
                                                    contentColor = bondAccentText
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("accept_request_${req.id}")
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Aceptar", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Grouped Search Card: "Buscar por @usuario o UID" + input + button + result
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = bondCardBg,
                        contentColor = bondTextPrimary
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Buscar por @usuario o UID",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = { Text("@usuario o UID", color = bondTextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = bondFieldBg,
                                    unfocusedContainerColor = bondFieldBg,
                                    focusedTextColor = bondTextPrimary,
                                    unfocusedTextColor = bondTextPrimary,
                                    focusedBorderColor = bondAccent,
                                    unfocusedBorderColor = bondCardBorder,
                                    cursorColor = bondAccent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("search_handle_input")
                            )
                            Button(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.TAP)
                                    onSearchByHandle(query)
                                },
                                enabled = !searchInProgress && query.trim().length >= 3,
                                shape = RoundedCornerShape(14.dp),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = bondAccent,
                                    contentColor = bondAccentText,
                                    disabledContainerColor = androidx.compose.ui.graphics.Color(0xFF2B2E3E),
                                    disabledContentColor = bondTextMuted
                                ),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("search_handle_button")
                            ) {
                                if (searchInProgress) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = bondAccentText
                                    )
                                } else {
                                    Icon(Icons.Default.Search, contentDescription = "Buscar")
                                }
                            }
                        }

                        AnimatedVisibility(visible = !searchError.isNullOrBlank()) {
                            Text(
                                text = searchError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = bondError
                            )
                        }

                        if (searchResult != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bondFieldBg,
                                border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "${searchResult.displayName} (${searchResult.handle})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmorMetaSnasmFont),
                                        fontWeight = FontWeight.Bold,
                                        color = bondTextPrimary
                                    )
                                    Text(
                                        text = "Elige su modalidad de conexión al enviar la invitación:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = bondTextMuted
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilterChip(
                                            selected = selectedMode == "distance",
                                            onClick = {
                                                soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                                selectedMode = "distance"
                                            },
                                            label = { Text("A distancia", color = bondTextPrimary) }
                                        )
                                        FilterChip(
                                            selected = selectedMode == "nearby",
                                            onClick = {
                                                soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                                selectedMode = "nearby"
                                            },
                                            label = { Text("Cercana", color = bondTextPrimary) }
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.TAP)
                                            onSendRequest(searchResult, selectedMode)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                            containerColor = bondAccent,
                                            contentColor = bondAccentText
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("send_friend_request_button")
                                    ) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Enviar solicitud", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Pending Outgoing Requests
                val pendingOut = outgoingRequests.filter { it.status == "pending" }
                if (pendingOut.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = bondCardBg,
                            contentColor = bondTextPrimary
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Solicitudes enviadas",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = bondTextPrimary
                            )
                            pendingOut.forEach { req ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bondFieldBg,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${req.toName} (${req.toHandle})",
                                                fontWeight = FontWeight.SemiBold,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AmorMetaSnasmFont),
                                                color = bondTextPrimary
                                            )
                                            Text(
                                                text = "Esperando confirmación · ${if (req.relationshipMode == "nearby") "Cercana" else "A distancia"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = bondTextMuted
                                            )
                                        }
                                        TextButton(
                                            onClick = {
                                                soundManager?.play(AppSoundEffect.TAP)
                                                onCancelOutgoingRequest(req.id)
                                            },
                                            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                                contentColor = bondError
                                            )
                                        ) {
                                            Text("Cancelar", fontFamily = AmorMetaSnasmFont)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Secondary bottom button: Invitar por enlace
                OutlinedButton(
                    onClick = { shareInviteLink() },
                    shape = RoundedCornerShape(14.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFF1B1D27),
                        contentColor = bondTextPrimary
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, bondCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("invite_external_link_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = bondAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Invitar por enlace", fontFamily = AmorMetaSnasmFont)
                }
            }
        }
    }

    if (showUnlinkConfirm) {
        androidx.compose.material3.AlertDialog(
            containerColor = bondCardBg,
            titleContentColor = bondTextPrimary,
            textContentColor = bondTextMuted,
            onDismissRequest = { showUnlinkConfirm = false },
            title = {
                Text(
                    text = "¿Eliminar vínculo?",
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val formattedPartnerHandle = HandleHelper.formatHandleDisplay(partnerHandle)
                val targetLabel = if (formattedPartnerHandle.isNotBlank()) {
                    "$partnerDisplayName ($formattedPartnerHandle)"
                } else {
                    partnerDisplayName
                }
                Text(
                    text = "Se desvinculará tu cuenta de $targetLabel en Amor Diario. Podrán volver a conectarse cuando quieran con @usuario.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUnlinkConfirm = false
                        soundManager?.play(AppSoundEffect.TAP)
                        onUnlinkPartner()
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = bondError,
                        contentColor = bondAccentText
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_unlink_partner_button")
                ) {
                    Text("Eliminar", fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showUnlinkConfirm = false },
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                        contentColor = bondTextPrimary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar", fontFamily = AmorMetaSnasmFont)
                }
            }
        )
    }
}
