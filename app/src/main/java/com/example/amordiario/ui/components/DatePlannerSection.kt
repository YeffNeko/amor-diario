package com.example.amordiario.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.amordiario.R
import com.example.amordiario.data.BondModeHelper
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DatePlannerSection(
    coupleRoom: CoupleRoomDoc?,
    savedMemories: List<CoupleMemoryDoc>,
    onSaveTastes: (String) -> Unit,
    onSavePlan: (title: String, body: String) -> Unit,
    onDeletePlan: (String) -> Unit,
    onSharePlanToChat: (String) -> Unit,
    onOpenAiPlanner: (tastesSummary: String) -> Unit
) {
    val playSound = rememberPlaySound()
    val initialTastes = remember(coupleRoom?.coupleTastes) {
        BondModeHelper.cleanTastes(coupleRoom?.coupleTastes)
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()
    }

    var selectedTastes by remember(initialTastes) { mutableStateOf(initialTastes) }

    val selectedFood = CoupleContentRepository.tasteFoodOptions.firstOrNull { it in selectedTastes }
        ?: CoupleContentRepository.tasteFoodOptions.first()
    val selectedVibe = CoupleContentRepository.tasteVibeOptions.firstOrNull { it in selectedTastes }
        ?: CoupleContentRepository.tasteVibeOptions.first()
    val selectedMusic = CoupleContentRepository.tasteMusicOptions.firstOrNull { it in selectedTastes }
        ?: CoupleContentRepository.tasteMusicOptions.first()
    val selectedBudget = CoupleContentRepository.tasteBudgetOptions.firstOrNull { it in selectedTastes }
        ?: CoupleContentRepository.tasteBudgetOptions.first()

    val generatedPlanTitle = "Cita: $selectedVibe & $selectedFood"
    val generatedPlanBody = buildString {
        append("1️⃣ Lugar/Ambiente: $selectedVibe (pueden buscar un mirador o lugar bonito en el mapa).\n")
        append("2️⃣ Menú juntos: Disfrutar $selectedFood (presupuesto: $selectedBudget).\n")
        append("3️⃣ Banda sonora: Playlist de $selectedMusic o turno en Karaoke.\n")
        append("4️⃣ Reto especial: Caminen 15 min tomando fotos de recuerdos para su Historia.")
    }

    val savedPlans = remember(savedMemories) {
        savedMemories.filter { it.memoryType == "plan" }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.date_planner_title),
            style = MaterialTheme.typography.titleLarge,
            fontFamily = AmorDisplayLetterFont,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.date_planner_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TasteGroup(
                    label = stringResource(R.string.date_planner_group_food),
                    options = CoupleContentRepository.tasteFoodOptions,
                    selected = selectedTastes,
                    onToggle = { item ->
                        selectedTastes = if (item in selectedTastes) selectedTastes - item else selectedTastes + item
                    }
                )
                TasteGroup(
                    label = stringResource(R.string.date_planner_group_vibe),
                    options = CoupleContentRepository.tasteVibeOptions,
                    selected = selectedTastes,
                    onToggle = { item ->
                        selectedTastes = if (item in selectedTastes) selectedTastes - item else selectedTastes + item
                    }
                )
                TasteGroup(
                    label = stringResource(R.string.date_planner_group_music),
                    options = CoupleContentRepository.tasteMusicOptions,
                    selected = selectedTastes,
                    onToggle = { item ->
                        selectedTastes = if (item in selectedTastes) selectedTastes - item else selectedTastes + item
                    }
                )
                TasteGroup(
                    label = stringResource(R.string.date_planner_group_budget),
                    options = CoupleContentRepository.tasteBudgetOptions,
                    selected = selectedTastes,
                    onToggle = { item ->
                        selectedTastes = if (item in selectedTastes) selectedTastes - item else selectedTastes + item
                    }
                )

                Button(
                    onClick = {
                        playSound(AppSoundEffect.SUCCESS)
                        onSaveTastes(selectedTastes.joinToString(","))
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_couple_tastes_button")
                ) {
                    Text(stringResource(R.string.date_planner_save_tastes_btn))
                }
            }
        }

        // Tailored Plan Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EventAvailable, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(generatedPlanTitle, style = MaterialTheme.typography.titleMedium, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                }
                Text(generatedPlanBody, style = MaterialTheme.typography.bodyMedium, fontFamily = AmorReadableBodyFont)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            playSound(AppSoundEffect.SUCCESS)
                            onSavePlan(generatedPlanTitle, generatedPlanBody)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_generated_plan_button")
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.date_planner_schedule_btn))
                    }
                    OutlinedButton(
                        onClick = {
                            playSound(AppSoundEffect.MSG_SENT)
                            onSharePlanToChat("🗓️ $generatedPlanTitle\n\n$generatedPlanBody")
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.date_planner_chat_btn), fontFamily = AmorMetaSnasmFont)
                    }
                }

                OutlinedButton(
                    onClick = {
                        playSound(AppSoundEffect.AI_START)
                        onOpenAiPlanner(
                            "Comida: $selectedFood, Ambiente: $selectedVibe, Música: $selectedMusic, Presupuesto: $selectedBudget"
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.date_planner_ai_btn), fontFamily = AmorMetaSnasmFont)
                }
            }
        }

        if (savedPlans.isNotEmpty()) {
            Text(
                stringResource(R.string.date_planner_saved_fmt, savedPlans.size),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            savedPlans.forEach { plan ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("🗓️ ${plan.title}", fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                            Text(plan.body, style = MaterialTheme.typography.bodySmall, fontFamily = AmorReadableBodyFont)
                        }
                        IconButton(onClick = {
                            playSound(AppSoundEffect.TAP)
                            onDeletePlan(plan.id)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar plan")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasteGroup(
    label: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit
) {
    val playSound = rememberPlaySound()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = option in selected,
                    onClick = {
                        playSound(AppSoundEffect.CHIP_SELECT)
                        onToggle(option)
                    },
                    label = { Text(option, style = MaterialTheme.typography.labelSmall, fontFamily = AmorMetaSnasmFont) }
                )
            }
        }
    }
}
