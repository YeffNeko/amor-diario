package com.example.amordiario.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SupportCapsuleSection(
    currentUserId: String,
    partnerName: String,
    savedMemories: List<CoupleMemoryDoc>,
    onCreateCapsule: (title: String, body: String, moodHint: String) -> Unit,
    onOpenCapsule: (CoupleMemoryDoc) -> Unit,
    onDeleteCapsule: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val playSound = rememberPlaySound()
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }

    val capsules = remember(savedMemories) {
        savedMemories.filter { it.memoryType == "capsule" }
    }
    val config = LocalConfiguration.current
    val dateFmt = remember(config) { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.50f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💊💛", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.capsule_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.capsule_subtitle_fmt, partnerName),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorReadableBodyFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.capsule_field_when)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text(stringResource(R.string.capsule_field_body)) },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it },
                    label = { Text(stringResource(R.string.capsule_field_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (body.isNotBlank()) {
                            playSound(AppSoundEffect.HEARTBEAT)
                            onCreateCapsule(title, body, hint)
                            title = ""
                            body = ""
                            hint = ""
                        }
                    },
                    enabled = body.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("capsule_create_button")
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.capsule_seal_btn))
                }
            }
        }

        if (capsules.isEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("💛", fontSize = 32.sp)
                    Text(stringResource(R.string.capsule_empty_title), fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.capsule_empty_body),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = AmorReadableBodyFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Text(
                stringResource(R.string.capsule_saved_title_fmt, capsules.size),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            capsules.forEach { cap ->
                val isAuthor = cap.authorUid == currentUserId
                val isOpened = cap.openedAtMillis != null

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOpened) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.50f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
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
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (isOpened) Icons.Default.LockOpen else Icons.Default.Lock,
                                    contentDescription = if (isOpened) "Cápsula abierta" else "Cápsula sellada",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(cap.title, style = MaterialTheme.typography.titleSmall, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                                    val openedAt = cap.openedAtMillis
                                    val statusSuffix = when {
                                        openedAt != null -> stringResource(R.string.capsule_opened_on_fmt, dateFmt.format(Date(openedAt)))
                                        isAuthor -> stringResource(R.string.capsule_sealed_for_fmt, partnerName)
                                        else -> stringResource(R.string.capsule_sealed_for_you)
                                    }
                                    Text(
                                        text = "${cap.category ?: "Cápsula"} · $statusSuffix",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = AmorMetaSnasmFont,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (isAuthor) {
                                IconButton(onClick = {
                                    playSound(AppSoundEffect.TAP)
                                    onDeleteCapsule(cap.id)
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.capsule_delete_desc))
                                }
                            }
                        }

                        if (isOpened || isAuthor) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = cap.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = AmorReadableBodyFont,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.capsule_locked_banner),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = {
                                    playSound(AppSoundEffect.CARD_OPEN)
                                    onOpenCapsule(cap)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_capsule_${cap.id}")
                            ) {
                                Text(stringResource(R.string.capsule_open_btn))
                            }
                        }
                    }
                }
            }
        }
    }
}
