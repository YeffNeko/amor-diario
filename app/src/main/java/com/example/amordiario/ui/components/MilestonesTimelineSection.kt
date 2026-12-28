package com.example.amordiario.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleRecipeDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.CoupleWishlistItemDoc
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont

private data class CoupleAchievement(
    val id: String,
    val emoji: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

@Composable
fun MilestonesTimelineSection(
    daysTogether: Long,
    coupleRoom: CoupleRoomDoc?,
    memories: List<CoupleMemoryDoc>,
    recipes: List<CoupleRecipeDoc>,
    wishlistItems: List<CoupleWishlistItemDoc>,
    blindAnswers: List<BlindQuestionAnswerDoc>,
    modifier: Modifier = Modifier
) {
    val petState = remember(coupleRoom, daysTogether) {
        PetLifecycleHelper.compute(coupleRoom, daysTogether)
    }

    val unlockedBlindDays = remember(blindAnswers) {
        blindAnswers
            .groupBy { "${it.dayKey}|${it.questionId}" }
            .count { it.value.size >= 2 }
    }
    val completedRecipes = remember(recipes) { recipes.count { it.status == "completed" } }
    val completedWishes = remember(wishlistItems) { wishlistItems.count { it.status == "completed" } }
    val homeDateCount = remember(memories) { memories.count { it.memoryType == "home_date" } }
    val whisperCount = remember(memories) { memories.count { it.memoryType == "whisper" } }
    val capsuleCount = remember(memories) {
        memories.count {
            it.memoryType == "capsule" &&
                !com.example.amordiario.data.ChristmasLogic.isChristmasGiftMemory(it) &&
                !com.example.amordiario.data.SurpriseEnvelopeLogic.isSurpriseEnvelope(it)
        }
    }
    val noteItCount = remember(memories) { memories.count { it.memoryType == "noteit" } }

    val achievements = remember(
        daysTogether,
        coupleRoom?.memberUids?.size,
        petState.stage,
        completedRecipes,
        completedWishes,
        homeDateCount,
        unlockedBlindDays,
        whisperCount,
        capsuleCount,
        noteItCount
    ) {
        listOf(
            CoupleAchievement("a_linked", "✨", "Vínculo Conectado", "Unieron sus salas en Amor Diario", (coupleRoom?.memberUids?.size ?: 1) >= 2),
            CoupleAchievement("a_7d", "🌱", "Primera Semana", "7+ días caminando juntos", daysTogether >= 7),
            CoupleAchievement("a_30d", "🌙", "Primer Mes", "30+ días escribiendo historia", daysTogether >= 30),
            CoupleAchievement("a_100d", "💯", "100 Días de Amor", "Más de 100 días compartidos", daysTogether >= 100),
            CoupleAchievement("a_365d", "💍", "Un Año Juntos", "365+ días de aniversario", daysTogether >= 365),
            CoupleAchievement("a_pet", petState.stage.badgeEmoji, "Familia Mascota", "Evolucionaron su mascota a Etapa 2+", petState.stage.stageNumber >= 2),
            CoupleAchievement("a_date", "🕯️", "Noche Acogedora", "Planearon su primera Cita en Casa", homeDateCount >= 1),
            CoupleAchievement("a_blind", "🔓", "Mentes Conectadas", "Desbloquearon una Pregunta Ciega", unlockedBlindDays >= 1),
            CoupleAchievement("a_recipe", "🍳", "Chefs Enamorados", "Completaron una receta en pareja", completedRecipes >= 1),
            CoupleAchievement("a_wish", "🌟", "Sueño Cumplido", "Tacharon su primer deseo juntos", completedWishes >= 1),
            CoupleAchievement("a_voice", "🎙️", "Susurros Guardados", "Grabaron una nota en Rincón de Voz", whisperCount >= 1),
            CoupleAchievement("a_capsule", "💛", "Refugio Emocional", "Crearon una cápsula para días difíciles", capsuleCount >= 1),
            CoupleAchievement("a_noteit", "🎨", "Artistas del Amor", "Crearon su primer dibujo NoteIt", noteItCount >= 1)
        )
    }

    val unlockedCount = achievements.count { it.unlocked }
    val progress = unlockedCount.toFloat() / achievements.size.toFloat()

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.milestones_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.milestones_progress_fmt, unlockedCount, achievements.size),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                achievements.forEach { ach ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (ach.unlocked) {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
                        },
                        modifier = Modifier.width(156.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ach.emoji, fontSize = 22.sp)
                                Icon(
                                    imageVector = if (ach.unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                                    contentDescription = if (ach.unlocked) "Desbloqueado" else "Bloqueado",
                                    tint = if (ach.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = ach.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = ach.description,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = AmorReadableBodyFont,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Timeline ribbon summary for unlocked milestones
            val unlockedList = achievements.filter { it.unlocked }
            if (unlockedList.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Línea de Hitos Recientes ✨",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.Bold
                    )
                    unlockedList.take(5).forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                            ) {
                                Text(item.emoji, fontSize = 14.sp)
                            }
                            Column {
                                Text(item.title, style = MaterialTheme.typography.bodySmall, fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
                                Text(item.description, style = MaterialTheme.typography.labelSmall, fontFamily = AmorReadableBodyFont, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
