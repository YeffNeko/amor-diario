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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale("es", "ES")) }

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
                            text = "Cápsula para Días Difíciles",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Deja notas de aliento selladas para cuando $partnerName necesite ánimo hoy.",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorReadableBodyFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Para cuándo abrirla (ej. Cuando tengas un día pesado)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Mensaje de amor y aliento que aparecerá al abrirla") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it },
                    label = { Text("Etiqueta breve (ej. Abrazo de emergencia)") },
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
                    Text("Sellar Cápsula de Ánimo (+10 🪙)")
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
                    Text("Aún no hay cápsulas selladas", fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                    Text(
                        "Escribe una cápsula de cariño para abrazar a tu pareja en un día complicado.",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = AmorReadableBodyFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Text(
                "Cápsulas Guardadas (${capsules.size}) 💛",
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
                                    Text(
                                        text = buildString {
                                            append(cap.category ?: "Cápsula")
                                            val openedAt = cap.openedAtMillis
                                            if (openedAt != null) {
                                                append(" · Abierta el ${dateFmt.format(Date(openedAt))}")
                                            } else if (isAuthor) {
                                                append(" · Sellada para $partnerName 🔒")
                                            } else {
                                                append(" · Sellada para ti 💛")
                                            }
                                        },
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
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar cápsula")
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
                                    text = "🔒 Cápsula sellada con cariño para cuando necesites apoyo",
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
                                Text("Necesito ánimo hoy 💛")
                            }
                        }
                    }
                }
            }
        }
    }
}
