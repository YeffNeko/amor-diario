package com.example.amordiario.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalConfiguration
import com.example.amordiario.R
import com.example.amordiario.data.FriendConnectionDoc
import com.example.amordiario.data.FriendNoteDoc
import com.example.amordiario.ui.components.AmorGlassCard
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.LocalSoundManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val FRIEND_AVATAR_EMOJIS = listOf("🤝", "☕", "🎮", "🎨", "🌟", "🍀", "🎵", "⚡")

private data class QuickGreetingRes(
    val emoji: String,
    @StringRes val labelRes: Int,
    @StringRes val messageRes: Int,
    val type: String
)

private val FRIEND_QUICK_GREETINGS = listOf(
    QuickGreetingRes("👋", R.string.friends_quick1_label, R.string.friends_quick1_msg, "greeting"),
    QuickGreetingRes("☕", R.string.friends_quick2_label, R.string.friends_quick2_msg, "greeting"),
    QuickGreetingRes("🎉", R.string.friends_quick3_label, R.string.friends_quick3_msg, "reaction"),
    QuickGreetingRes("⚡", R.string.friends_quick4_label, R.string.friends_quick4_msg, "reaction")
)

@Composable
fun FriendsSpaceScreen(
    friends: List<FriendConnectionDoc>,
    selectedFriend: FriendConnectionDoc?,
    notes: List<FriendNoteDoc>,
    currentUserId: String,
    isOnline: Boolean,
    onSelectFriend: (FriendConnectionDoc) -> Unit,
    onAddFriend: (name: String, emoji: String, handleOrEmpty: String?) -> Unit,
    onSendQuickAction: (connection: FriendConnectionDoc, noteType: String, emoji: String, text: String) -> Unit,
    onRemoveFriend: (connectionId: String) -> Unit,
    onBack: () -> Unit
) {
    val soundManager = LocalSoundManager.current
    val handleBack = {
        soundManager?.play(AppSoundEffect.NAV_TAB)
        onBack()
    }
    BackHandler(onBack = handleBack)

    var showAddDialog by remember { mutableStateOf(false) }
    var noteDraft by remember { mutableStateOf("") }
    var pendingDeleteFriend by remember { mutableStateOf<FriendConnectionDoc?>(null) }

    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val timeFmt = remember(activeLocale) { SimpleDateFormat("dd MMM · HH:mm", activeLocale) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("friends_space_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Header differentiated clearly from Couple Space
                AmorGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = amorCardShape()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = handleBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("friends_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.friends_space_back_desc)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.friends_space_title),
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmorDisplayLetterFont),
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "${friends.size}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.friends_space_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                soundManager?.play(AppSoundEffect.CARD_OPEN)
                                showAddDialog = true
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("friends_add_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(R.string.friends_space_add_desc),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    if (!isOnline) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = stringResource(R.string.friends_space_offline_banner),
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = stringResource(R.string.friends_space_offline_banner),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    }
                }
            }

            if (friends.isEmpty()) {
                item {
                    AmorGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("friends_empty_state"),
                        shape = amorCardShape()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Group,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.friends_space_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.friends_space_empty_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    soundManager?.play(AppSoundEffect.CARD_OPEN)
                                    showAddDialog = true
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("friends_empty_add_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                )
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.friends_space_empty_add_btn))
                            }
                        }
                    }
                }
            } else {
                // Horizontal friend selector strip
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(friends, key = { it.id }) { friend ->
                            val isSelected = selectedFriend?.id == friend.id
                            Card(
                                modifier = Modifier
                                    .widthIn(min = 136.dp, max = 188.dp)
                                    .clickable {
                                        soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                        onSelectFriend(friend)
                                    }
                                    .testTag("friend_chip_${friend.id}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(friend.emoji, fontSize = 20.sp)
                                        Text(
                                            text = friend.friendName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = friend.friendHandle ?: stringResource(R.string.friends_quick_contact_label),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val noteSummary = listOf(
                                        friend.lastReactionEmoji.orEmpty().trim(),
                                        friend.lastNoteText.orEmpty().trim()
                                    ).filter { it.isNotBlank() }.joinToString(" ")
                                    if (noteSummary.isNotBlank()) {
                                        Text(
                                            text = noteSummary,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active friend card & quick interactions
                selectedFriend?.let { activeFriend ->
                    item {
                        AmorGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = amorCardShape()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(activeFriend.emoji, fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeFriend.friendName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = if (activeFriend.friendUid != null) {
                                            stringResource(R.string.friends_realtime_connected_fmt, activeFriend.friendHandle.orEmpty())
                                        } else {
                                            stringResource(R.string.friends_personal_contact_desc)
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (activeFriend.ownerUid == currentUserId) {
                                    IconButton(
                                        onClick = {
                                            soundManager?.play(AppSoundEffect.TAP)
                                            pendingDeleteFriend = activeFriend
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = stringResource(R.string.friends_remove_desc),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.friends_quick_actions_title),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FRIEND_QUICK_GREETINGS.forEachIndexed { idx, item ->
                                    val labelText = stringResource(item.labelRes)
                                    val msgText = stringResource(item.messageRes)
                                    FilterChip(
                                        selected = false,
                                        onClick = { onSendQuickAction(activeFriend, item.type, item.emoji, msgText) },
                                        modifier = Modifier.testTag("friend_quick_action_$idx"),
                                        label = {
                                            Text(
                                                "${item.emoji} $labelText",
                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = AmorMetaSnasmFont)
                                            )
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = noteDraft,
                                    onValueChange = { noteDraft = it.take(240) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("friend_note_input"),
                                    placeholder = { Text(stringResource(R.string.friends_note_placeholder_fmt, activeFriend.friendName)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                Button(
                                    onClick = {
                                        val clean = noteDraft.trim()
                                        if (clean.isNotBlank()) {
                                            onSendQuickAction(activeFriend, "note", "", clean)
                                            noteDraft = ""
                                        }
                                    },
                                    enabled = noteDraft.trim().isNotBlank(),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("friend_send_note_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.friends_send_note_desc))
                                }
                            }
                            }
                        }
                    }

                    if (notes.isEmpty()) {
                        item {
                            AmorGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = amorCardShape()
                            ) {
                                Text(
                                    text = stringResource(R.string.friends_notes_empty_fmt, activeFriend.friendName),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(notes, key = { it.id }) { note ->
                            val isMine = note.senderUid == currentUserId
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isMine) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (note.emoji.isNotBlank()) {
                                        Text(note.emoji, fontSize = 22.sp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (isMine) stringResource(R.string.common_you) else note.senderName,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (note.createdAtMillis > 0L) {
                                                Text(
                                                    text = timeFmt.format(Date(note.createdAtMillis)),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AmorMetaSnasmFont),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = note.text,
                                            style = MaterialTheme.typography.bodyMedium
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

    if (showAddDialog) {
        AddFriendDialog(
            onDismiss = {
                soundManager?.play(AppSoundEffect.TAP)
                showAddDialog = false
            },
            onConfirm = { name, emoji, handle ->
                onAddFriend(name, emoji, handle)
                showAddDialog = false
            }
        )
    }

    pendingDeleteFriend?.let { friend ->
        AlertDialog(
            onDismissRequest = {
                soundManager?.play(AppSoundEffect.TAP)
                pendingDeleteFriend = null
            },
            title = { Text(stringResource(R.string.friends_remove_title_fmt, friend.friendName)) },
            text = { Text(stringResource(R.string.friends_remove_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        soundManager?.play(AppSoundEffect.TAP)
                        onRemoveFriend(friend.id)
                        pendingDeleteFriend = null
                    }
                ) {
                    Text(stringResource(R.string.friends_remove_btn), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    soundManager?.play(AppSoundEffect.TAP)
                    pendingDeleteFriend = null
                }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun AddFriendDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, emoji: String, handleOrEmpty: String?) -> Unit
) {
    val soundManager = LocalSoundManager.current
    var name by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🤝") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.friends_add_dialog_title), fontFamily = AmorDisplayLetterFont) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.friends_add_dialog_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text(stringResource(R.string.friends_add_name_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_friend_name_input")
                )
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it.take(33) },
                    label = { Text(stringResource(R.string.friends_add_handle_label)) },
                    placeholder = { Text(stringResource(R.string.friends_add_handle_placeholder)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_friend_handle_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FRIEND_AVATAR_EMOJIS.forEach { emoji ->
                        Surface(
                            shape = CircleShape,
                            color = if (selectedEmoji == emoji) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clickable {
                                    soundManager?.play(AppSoundEffect.CHIP_SELECT)
                                    selectedEmoji = emoji
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(name.trim(), selectedEmoji, handle.trim().ifBlank { null })
                },
                enabled = name.trim().isNotBlank() || handle.trim().isNotBlank(),
                modifier = Modifier.testTag("confirm_add_friend_button")
            ) {
                Text(stringResource(R.string.friends_add_confirm_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}
