package com.example.amordiario.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.amordiario.data.FriendshipRequestDoc
import com.example.amordiario.data.UserHandleDoc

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
    onRetryAccountSetup: () -> Unit = {}
) {
    val context = LocalContext.current
    var query by remember(initialSearchHandle) { mutableStateOf(initialSearchHandle) }
    var selectedMode by remember(currentMode) {
        mutableStateOf(if (currentMode == "nearby") "nearby" else "distance")
    }

    fun shareInviteLink() {
        val cleanHandle = myHandle.ifBlank { "@Amor26" }
        val webLink = "https://amordiario.app/invite?user=${android.net.Uri.encode(cleanHandle)}"
        val appLink = "amordiario://invite?user=${android.net.Uri.encode(cleanHandle)}"
        val text = "💖 ¡Te invito a conectar tu corazón conmigo en Amor Diario!\n\n" +
            "Descarga o abre Amor Diario y búscame con mi ID único: $cleanHandle\n" +
            "Enlace directo: $webLink\n" +
            "Abrir en app: $appLink"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Invitar a mi amor por enlace"))
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = "Vincular Pareja",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Buscar o Invitar Pareja 💞",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                // My Unique Handle Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    )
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
                                text = "Tu ID de Usuario Único",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val needsRetry = myHandle.isBlank() && (!accountErrorMessage.isNullOrBlank() || !isAccountLoading)
                            val handleLabel = when {
                                myHandle.isNotBlank() -> myHandle
                                isAccountLoading -> "@Sincronizando..."
                                else -> "No disponible (reintentar)"
                            }
                            Text(
                                text = handleLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (needsRetry) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                            Text(
                                text = when {
                                    needsRetry -> accountErrorMessage?.ifBlank { "No se pudo cargar tu @ID." }
                                        ?: "No se pudo cargar tu @ID."
                                    memberCount >= 2 -> "Vinculado con $partnerDisplayName 💞"
                                    else -> "Compártelo para recibir una solicitud"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (needsRetry) {
                                TextButton(
                                    onClick = onRetryAccountSetup,
                                    modifier = Modifier.testTag("dialog_retry_handle_button")
                                ) {
                                    Text("Reintentar carga de @ID")
                                }
                            }
                        }
                        Row {
                            IconButton(
                                enabled = myHandle.isNotBlank(),
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("AmorHandle", myHandle))
                                    Toast.makeText(context, "ID copiado: $myHandle", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("copy_my_handle_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copiar mi ID")
                            }
                            IconButton(
                                enabled = myHandle.isNotBlank(),
                                onClick = { shareInviteLink() },
                                modifier = Modifier.testTag("share_invite_link_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Compartir enlace de invitación")
                            }
                        }
                    }
                }

                // Incoming Friend Requests
                if (incomingRequests.isNotEmpty()) {
                    Text(
                        text = "Solicitudes Recibidas (${incomingRequests.size}) 💌",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    incomingRequests.forEach { req ->
                        var acceptMode by remember(req.id) { mutableStateOf(req.relationshipMode) }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${req.fromName} (${req.fromHandle})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Quiere vincularse contigo. Elige cómo vivirán su modalidad:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = acceptMode == "distance",
                                        onClick = { acceptMode = "distance" },
                                        label = { Text("🌍 A distancia") }
                                    )
                                    FilterChip(
                                        selected = acceptMode == "nearby",
                                        onClick = { acceptMode = "nearby" },
                                        label = { Text("🏡 Cercana") }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onRespondRequest(req, false, acceptMode) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("reject_request_${req.id}")
                                    ) {
                                        Text("Rechazar")
                                    }
                                    Button(
                                        onClick = { onRespondRequest(req, true, acceptMode) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("accept_request_${req.id}")
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Aceptar")
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                }

                // Search Partner by @Handle
                Text(
                    text = "Buscar a mi amor por ID único",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Ej. @Jefferson26") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_handle_input")
                    )
                    Button(
                        onClick = { onSearchByHandle(query) },
                        enabled = !searchInProgress && query.trim().length >= 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("search_handle_button")
                    ) {
                        if (searchInProgress) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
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
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // Found Partner Card
                if (searchResult != null) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${searchResult.displayName} (${searchResult.handle})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Elige su modalidad de pareja al enviar la invitación:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = selectedMode == "distance",
                                    onClick = { selectedMode = "distance" },
                                    label = { Text("🌍 A distancia") }
                                )
                                FilterChip(
                                    selected = selectedMode == "nearby",
                                    onClick = { selectedMode = "nearby" },
                                    label = { Text("🏡 Cercana") }
                                )
                            }
                            Button(
                                onClick = { onSendRequest(searchResult, selectedMode) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("send_friend_request_button")
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Enviar Solicitud de Vinculación")
                            }
                        }
                    }
                }

                // Pending Outgoing Requests
                val pendingOut = outgoingRequests.filter { it.status == "pending" }
                if (pendingOut.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        text = "Solicitudes Enviadas",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    pendingOut.forEach { req ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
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
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Esperando confirmación · ${if (req.relationshipMode == "nearby") "Cercana" else "A distancia"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = { onCancelOutgoingRequest(req.id) }) {
                                    Text("Cancelar")
                                }
                            }
                        }
                    }
                }

                // External Dynamic Invite Link CTA
                OutlinedButton(
                    onClick = { shareInviteLink() },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("invite_external_link_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Invitar por enlace (si aún no tiene la app)")
                }
            }
        }
    }
}
