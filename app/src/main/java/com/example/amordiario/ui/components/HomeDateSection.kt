package com.example.amordiario.ui.components

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleRecipeDoc
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect

@Composable
fun HomeDateSection(
    recipes: List<CoupleRecipeDoc>,
    savedMemories: List<CoupleMemoryDoc>,
    onSaveHomeDate: (recipeTitle: String, movieTitle: String, ambience: String, notes: String) -> Unit,
    onShareHomeDateToChat: (String) -> Unit,
    onDeleteHomeDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val playSound = rememberPlaySound()
    val recipeSuggestions = remember(recipes) {
        (recipes.map { "${it.emoji ?: "🍳"} ${it.title}" } + CoupleContentRepository.homeDateRecipeSuggestions)
            .distinct()
    }
    var selectedRecipe by remember { mutableStateOf(recipeSuggestions.first()) }
    var customRecipe by remember { mutableStateOf("") }
    var selectedMovie by remember { mutableStateOf(CoupleContentRepository.homeDateMovies.first()) }
    var customMovie by remember { mutableStateOf("") }
    var selectedAmbience by remember { mutableStateOf(CoupleContentRepository.homeDateAmbiences.first()) }
    var note by remember { mutableStateOf("") }

    val homeDates = remember(savedMemories) {
        savedMemories.filter { it.memoryType == "home_date" }
    }

    val effectiveRecipe = customRecipe.trim().ifBlank { selectedRecipe }
    val effectiveMovie = customMovie.trim().ifBlank { selectedMovie }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Nightlight, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.home_date_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.home_date_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = AmorReadableBodyFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(stringResource(R.string.home_date_step1), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    recipeSuggestions.forEach { rec ->
                        FilterChip(
                            selected = customRecipe.isBlank() && selectedRecipe == rec,
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                selectedRecipe = rec
                                customRecipe = ""
                            },
                            label = { Text(rec, maxLines = 1, fontFamily = AmorMetaSnasmFont) }
                        )
                    }
                }
                OutlinedTextField(
                    value = customRecipe,
                    onValueChange = { customRecipe = it },
                    label = { Text(stringResource(R.string.home_date_custom_recipe)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(stringResource(R.string.home_date_step2), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoupleContentRepository.homeDateMovies.forEach { mov ->
                        FilterChip(
                            selected = customMovie.isBlank() && selectedMovie == mov,
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                selectedMovie = mov
                                customMovie = ""
                            },
                            label = { Text(mov, maxLines = 1, fontFamily = AmorMetaSnasmFont) }
                        )
                    }
                }
                OutlinedTextField(
                    value = customMovie,
                    onValueChange = { customMovie = it },
                    label = { Text(stringResource(R.string.home_date_custom_movie)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(stringResource(R.string.home_date_step3), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoupleContentRepository.homeDateAmbiences.forEach { amb ->
                        FilterChip(
                            selected = selectedAmbience == amb,
                            onClick = {
                                playSound(AppSoundEffect.CHIP_SELECT)
                                selectedAmbience = amb
                            },
                            label = { Text(amb, maxLines = 1, fontFamily = AmorMetaSnasmFont) }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.home_date_note_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            stringResource(R.string.home_date_preview_label),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("🍳 $effectiveRecipe", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("🎬 $effectiveMovie", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("✨ $selectedAmbience", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            playSound(AppSoundEffect.SUCCESS)
                            onSaveHomeDate(effectiveRecipe, effectiveMovie, selectedAmbience, note)
                            note = ""
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("home_date_save_button")
                    ) {
                        Text(stringResource(R.string.home_date_save_btn))
                    }
                    OutlinedButton(
                        onClick = {
                            playSound(AppSoundEffect.MSG_SENT)
                            onShareHomeDateToChat(
                                "🕯️ ¡Propuesta de Cita en Casa!\n" +
                                    "🍳 Cena: $effectiveRecipe\n" +
                                    "🎬 Peli: $effectiveMovie\n" +
                                    "✨ Ambiente: $selectedAmbience" +
                                    if (note.isNotBlank()) "\n💌 ${note.trim()}" else ""
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_date_share_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.home_date_invite_btn), fontFamily = AmorMetaSnasmFont)
                    }
                }
            }
        }

        if (homeDates.isNotEmpty()) {
            Text(
                text = stringResource(R.string.home_date_saved_title_fmt, homeDates.size),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
            homeDates.forEach { dateDoc ->
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                            Text(dateDoc.emoji ?: "🕯️", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(dateDoc.title, style = MaterialTheme.typography.titleSmall, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                                Text(dateDoc.body, style = MaterialTheme.typography.bodySmall, fontFamily = AmorReadableBodyFont)
                            }
                        }
                        IconButton(onClick = {
                            playSound(AppSoundEffect.TAP)
                            onDeleteHomeDate(dateDoc.id)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.home_date_delete_desc))
                        }
                    }
                }
            }
        }
    }
}
