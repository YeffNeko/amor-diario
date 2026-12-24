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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.amordiario.R
import com.example.amordiario.data.ActivePairCodeState
import com.example.amordiario.data.FriendshipRequestDoc
import com.example.amordiario.data.PairCodeHelper
import com.example.amordiario.data.UserHandleDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.LocalSoundManager
import kotlinx.coroutines.delay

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
    activePairCode: ActivePairCodeState? = null,
    pairCodeBusy: Boolean = false,
    pairCodeError: String? = null,
    pairCodeSuccess: String? = null,
    onGeneratePairCode: () -> Unit = {},
    onRedeemPairCode: (String) -> Unit = {},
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
                            contentDescription = stringResource(R.string.connect_icon_desc),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.connect_dialog_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmorDisplayLetterFont),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = {
                        soundManager?.play(AppSoundEffect.TAP)
                        onDismiss()
                    }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.varka_dialog_close))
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
                                text = stringResource(R.string.connect_dialog_your_id_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val needsRetry = myHandle.isBlank() && (!accountErrorMessage.isNullOrBlank() || !isAccountLoading)
                            val handleLabel = when {
                                myHandle.isNotBlank() -> myHandle
                                isAccountLoading -> stringResource(R.string.settings_identity_syncing)
                                else -> stringResource(R.string.settings_identity_unavailable)
                            }
                            Text(
                                text = handleLabel,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorMetaSnasmFont),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (needsRetry) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                            Text(
                                text = when {
                                    needsRetry -> accountErrorMessage?.ifBlank { stringResource(R.string.settings_identity_load_error) }
                                        ?: stringResource(R.string.settings_identity_load_error)
                                    memberCount >= 2 -> stringResource(R.string.connect_linked_with_fmt, partnerDisplayName)
                                    else -> stringResource(R.string.connect_dialog_share_hint)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (needsRetry) {
                                TextButton(
                                    onClick = {
                                        soundManager?.play(AppSoundEffect.TAP)
                                        onRetryAccountSetup()
                                    },
                                    modifier = Modifier.testTag("dialog_retry_handle_button")
                                ) {
                                    Text(stringResource(R.string.connect_retry_id_btn), fontFamily = AmorMetaSnasmFont)
                                }
                            }
                        }
                        Row {
                            IconButton(
                                enabled = myHandle.isNotBlank(),
                                onClick = {
                                    soundManager?.play(AppSoundEffect.COPY_LINK)
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("AmorHandle", myHandle))
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.connect_id_copied_fmt, myHandle),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier.testTag("copy_my_handle_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.connect_dialog_copy_id_desc))
                            }
                            IconButton(
                                enabled = myHandle.isNotBlank(),
                                onClick = { shareInviteLink() },
                                modifier = Modifier.testTag("share_invite_link_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = stringResource(R.string.connect_dialog_share_link_desc))
                            }
                        }
                    }
                    if (memberCount >= 2 || partnerHandle.isNotBlank()) {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Vínculo activo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (partnerHandle.isNotBlank()) {
                                        "$partnerDisplayName ($partnerHandle)"
                                    } else {
                                        partnerDisplayName
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AmorMetaSnasmFont),
                                    fontWeight = FontWeight.Bold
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
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("unlink_partner_button")
                            ) {
                                Text(
                                    text = if (unlinkBusy) "Quitando..." else "Eliminar",
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 6-digit single-use pairing code (5 min) for Mobile / Wear OS / Web copy & paste
                var pairCodeInput by remember { mutableStateOf("") }
                var nowMillis by remember(activePairCode?.code, activePairCode?.expiresAtMillis) {
                    mutableLongStateOf(System.currentTimeMillis())
                }
                LaunchedEffect(activePairCode?.code, activePairCode?.expiresAtMillis) {
                    if (activePairCode != null && activePairCode.expiresAtMillis > 0L) {
                        while (true) {
                            val current = System.currentTimeMillis()
                            nowMillis = current
                            if (current >= activePairCode.expiresAtMillis) break
                            delay(1000L)
                        }
                    }
                }
                val codeRemainingMs = activePairCode?.let {
                    PairCodeHelper.remainingMillis(it.expiresAtMillis, nowMillis)
                } ?: 0L
                val isCodeActive = activePairCode != null && !activePairCode.used && codeRemainingMs > 0L

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.50f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = stringResource(R.string.pair_code_section_title),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.pair_code_section_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = stringResource(R.string.pair_code_section_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (activePairCode != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = PairCodeHelper.formatDisplay(activePairCode.code),
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = AmorMetaSnasmFont,
                                                letterSpacing = 2.sp
                                            ),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isCodeActive) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        Text(
                                            text = if (isCodeActive) {
                                                stringResource(
                                                    R.string.pair_code_countdown_fmt,
                                                    PairCodeHelper.formatCountdown(codeRemainingMs)
                                                )
                                            } else {
                                                stringResource(R.string.pair_code_expired)
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCodeActive) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.error
                                            }
                                        )
                                    }
                                    OutlinedButton(
                                        enabled = isCodeActive,
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.COPY_LINK)
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("AmorPairCode", activePairCode.code))
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.pair_code_copied_fmt, activePairCode.code),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("copy_pair_code_button")
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.pair_code_btn_copy), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.pair_code_btn_copy), fontFamily = AmorMetaSnasmFont)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                soundManager?.play(AppSoundEffect.TAP)
                                onGeneratePairCode()
                            },
                            enabled = !pairCodeBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("generate_pair_code_button")
                        ) {
                            if (pairCodeBusy && activePairCode == null) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = stringResource(
                                    if (activePairCode == null) R.string.pair_code_btn_generate
                                    else R.string.pair_code_btn_regenerate
                                ),
                                fontFamily = AmorMetaSnasmFont
                            )
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = pairCodeInput,
                                onValueChange = { pairCodeInput = PairCodeHelper.sanitizeInput(it) },
                                label = { Text(stringResource(R.string.pair_code_input_label)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pair_code_input")
                            )
                            Button(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.TAP)
                                    onRedeemPairCode(pairCodeInput)
                                },
                                enabled = !pairCodeBusy && PairCodeHelper.isValidCode(pairCodeInput),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("redeem_pair_code_button")
                            ) {
                                if (pairCodeBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Text(stringResource(R.string.pair_code_btn_link), fontFamily = AmorMetaSnasmFont)
                                }
                            }
                        }

                        AnimatedVisibility(visible = !pairCodeError.isNullOrBlank()) {
                            Text(
                                text = pairCodeError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        AnimatedVisibility(visible = !pairCodeSuccess.isNullOrBlank()) {
                            Text(
                                text = pairCodeSuccess.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Incoming Friend Requests
                if (incomingRequests.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.connect_incoming_title_fmt, incomingRequests.size),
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
                                    text = stringResource(R.string.connect_incoming_prompt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = acceptMode == "distance",
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                            acceptMode = "distance"
                                        },
                                        label = { Text(stringResource(R.string.connect_mode_distance)) }
                                    )
                                    FilterChip(
                                        selected = acceptMode == "nearby",
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                            acceptMode = "nearby"
                                        },
                                        label = { Text(stringResource(R.string.connect_mode_nearby)) }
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
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("reject_request_${req.id}")
                                    ) {
                                        Text(stringResource(R.string.connect_btn_reject), fontFamily = AmorMetaSnasmFont)
                                    }
                                    Button(
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.FRIEND_ACCEPT)
                                            onRespondRequest(req, true, acceptMode)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("accept_request_${req.id}")
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.connect_btn_accept))
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                }

                // Search Connection by @Handle
                Text(
                    text = stringResource(R.string.connect_search_title),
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
                        label = { Text(stringResource(R.string.connect_search_placeholder)) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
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
                            Icon(Icons.Default.Search, contentDescription = stringResource(R.string.connect_search_desc))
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
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmorMetaSnasmFont),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.connect_send_mode_prompt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = selectedMode == "distance",
                                    onClick = {
                                        soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                        selectedMode = "distance"
                                    },
                                    label = { Text(stringResource(R.string.connect_mode_distance)) }
                                )
                                FilterChip(
                                    selected = selectedMode == "nearby",
                                    onClick = {
                                        soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                        selectedMode = "nearby"
                                    },
                                    label = { Text(stringResource(R.string.connect_mode_nearby)) }
                                )
                            }
                            Button(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.TAP)
                                    onSendRequest(searchResult, selectedMode)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("send_friend_request_button")
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.connect_send_request_btn))
                            }
                        }
                    }
                }

                // Pending Outgoing Requests
                val pendingOut = outgoingRequests.filter { it.status == "pending" }
                if (pendingOut.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        text = stringResource(R.string.connect_outgoing_title),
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
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AmorMetaSnasmFont)
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.connect_waiting_mode_fmt,
                                            stringResource(
                                                if (req.relationshipMode == "nearby") {
                                                    R.string.settings_rel_nearby
                                                } else {
                                                    R.string.settings_rel_distance
                                                }
                                            )
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = {
                                    soundManager?.play(AppSoundEffect.TAP)
                                    onCancelOutgoingRequest(req.id)
                                }) {
                                    Text(stringResource(R.string.common_cancel), fontFamily = AmorMetaSnasmFont)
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
                    Text(stringResource(R.string.connect_invite_link_btn), fontFamily = AmorMetaSnasmFont)
                }
            }
        }
    }

    if (showUnlinkConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showUnlinkConfirm = false },
            title = {
                Text(
                    text = "¿Eliminar vínculo?",
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val targetLabel = if (partnerHandle.isNotBlank()) {
                    "$partnerDisplayName ($partnerHandle)"
                } else {
                    partnerDisplayName
                }
                Text(
                    text = "Se desvinculará tu cuenta de $targetLabel en Amor Diario. Podrán volver a conectarse cuando quieran con @usuario o código.",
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
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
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
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.common_cancel), fontFamily = AmorMetaSnasmFont)
                }
            }
        )
    }
}
