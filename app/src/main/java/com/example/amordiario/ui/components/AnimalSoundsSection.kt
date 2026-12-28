package com.example.amordiario.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.ui.res.stringResource
import com.example.amordiario.R
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.amordiario.data.AnimalSoundCatalog
import com.example.amordiario.data.AnimalSoundFilter
import com.example.amordiario.data.AnimalSoundItem
import com.example.amordiario.data.SoundPlaybackState
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.viewmodel.AnimalSoundQuizQuestion
import com.example.amordiario.viewmodel.AnimalSoundsUiState
import com.example.amordiario.viewmodel.AnimalSoundsViewModel

@Composable
fun AnimalSoundsSection(
    onSendSoundToChat: ((AnimalSoundItem) -> Unit)? = null,
    viewModel: AnimalSoundsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.player.stop()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !uiState.isQuizMode,
                onClick = { viewModel.setQuizMode(false) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("animal_sounds_mode_catalog")
            ) {
                Text(
                    text = "Sonidos (${uiState.allSounds.size})",
                    fontFamily = AmorMetaSnasmFont,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SegmentedButton(
                selected = uiState.isQuizMode,
                onClick = { viewModel.setQuizMode(true) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = {
                    Icon(
                        Icons.Default.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("animal_sounds_mode_quiz")
            ) {
                Text(
                    text = "Quiz de sonidos",
                    fontFamily = AmorMetaSnasmFont,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        uiState.errorBanner?.let { err ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    val failedId = (uiState.playbackState as? SoundPlaybackState.Error)?.soundId
                    if (failedId != null) {
                        TextButton(
                            onClick = { viewModel.retrySound(failedId) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Reintentar", maxLines = 1, softWrap = false)
                        }
                    }
                    IconButton(onClick = { viewModel.dismissError() }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar error",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        AnimatedContent(
            targetState = uiState.isQuizMode,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
            label = "animal_sounds_mode_switch"
        ) { quizMode ->
            if (quizMode) {
                AnimalSoundQuizPanel(
                    uiState = uiState,
                    onReplay = { viewModel.replayQuizSound() },
                    onAnswer = { optionId -> viewModel.answerQuiz(optionId) },
                    onNext = { viewModel.nextQuizQuestion() },
                    onResetStats = { viewModel.resetQuizStats() }
                )
            } else {
                AnimalSoundCatalogPanel(
                    uiState = uiState,
                    onQueryChange = { viewModel.updateQuery(it) },
                    onFilterSelect = { viewModel.selectFilter(it) },
                    onTogglePlay = { viewModel.togglePlay(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onSendToChat = onSendSoundToChat
                )
            }
        }
    }
}

@Composable
private fun AnimalSoundCatalogPanel(
    uiState: AnimalSoundsUiState,
    onQueryChange: (String) -> Unit,
    onFilterSelect: (AnimalSoundFilter) -> Unit,
    onTogglePlay: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSendToChat: ((AnimalSoundItem) -> Unit)?
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            },
            trailingIcon = {
                if (uiState.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.animal_search_clear))
                    }
                }
            },
            placeholder = { Text(stringResource(R.string.animal_search_placeholder), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("animal_sounds_search_input")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimalSoundFilter.entries.forEach { filter ->
                val countLabel = if (filter == AnimalSoundFilter.FAVORITES) {
                    " (${uiState.favoriteIds.size})"
                } else ""
                FilterChip(
                    selected = uiState.selectedFilter == filter,
                    onClick = { onFilterSelect(filter) },
                    label = {
                        Text(
                            text = "${filter.emoji} ${filter.label}$countLabel",
                            fontFamily = AmorMetaSnasmFont,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("animal_filter_${filter.key}")
                )
            }
        }

        if (uiState.filteredSounds.isEmpty()) {
            Card(
                shape = amorCardShape(),
                colors = amorCardColors(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                border = amorCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🔍", fontSize = 32.sp)
                    Text(
                        text = if (uiState.selectedFilter == AnimalSoundFilter.FAVORITES) {
                            "Aún no tienes favoritos guardados"
                        } else {
                            "No encontramos sonidos con ese filtro"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = {
                            onQueryChange("")
                            onFilterSelect(AnimalSoundFilter.ALL)
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Ver todos", maxLines = 1, softWrap = false)
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.filteredSounds.forEach { item ->
                    val isFav = item.id in uiState.favoriteIds
                    val isCached = item.id in uiState.cachedIds
                    val isLoading = (uiState.playbackState as? SoundPlaybackState.Loading)?.soundId == item.id
                    val playingProgress = (uiState.playbackState as? SoundPlaybackState.Playing)
                        ?.takeIf { it.soundId == item.id }?.progress
                    val isPlaying = playingProgress != null

                    AnimalSoundRowCard(
                        item = item,
                        isFavorite = isFav,
                        isCached = isCached,
                        isLoading = isLoading,
                        isPlaying = isPlaying,
                        progress = playingProgress ?: 0f,
                        onTogglePlay = { onTogglePlay(item.id) },
                        onToggleFavorite = { onToggleFavorite(item.id) },
                        onSendToChat = onSendToChat?.let { cb -> { cb(item) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimalSoundRowCard(
    item: AnimalSoundItem,
    isFavorite: Boolean,
    isCached: Boolean,
    isLoading: Boolean,
    isPlaying: Boolean,
    progress: Float,
    onTogglePlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSendToChat: (() -> Unit)?
) {
    val accentColor = remember(item.accentColorArgb) { Color(item.accentColorArgb) }
    val containerColor by animateColorAsState(
        targetValue = if (isPlaying) {
            accentColor.copy(alpha = if (isDarkSurface()) 0.24f else 0.14f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(220),
        label = "sound_card_bg"
    )
    val categoryEmoji = remember(item.category) { AnimalSoundCatalog.categoryEmoji(item.category) }
    val categoryLabel = remember(item.category) { AnimalSoundCatalog.categoryLabel(item.category) }

    Depth3DCard(
        onClick = onTogglePlay,
        shape = RoundedCornerShape(22.dp),
        containerColor = containerColor,
        accentColor = accentColor,
        isActive = isPlaying,
        bevelHeight = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("animal_sound_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isSealPlaying = item.id == "foca" && isPlaying
                val sealPulse = if (isSealPlaying) {
                    val sealTransition = rememberInfiniteTransition(label = "seal_sound_card")
                    sealTransition.animateFloat(
                        initialValue = -1f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "seal_card_sway"
                    ).value
                } else 0f

                Depth3DAnimalBadge(
                    emoji = item.emoji,
                    accentColor = accentColor,
                    isActive = isPlaying,
                    size = 50.dp,
                    modifier = if (isSealPlaying) {
                        Modifier.graphicsLayer {
                            rotationZ = sealPulse * 11f
                            translationY = -kotlin.math.abs(sealPulse) * 4.dp.toPx()
                            scaleX = 1f + kotlin.math.abs(sealPulse) * 0.06f
                            scaleY = 1f + kotlin.math.abs(sealPulse) * 0.06f
                        }
                    } else {
                        Modifier
                    }
                )

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = AmorDisplayLetterFont,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isCached) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = "Disponible offline",
                                tint = accentColor.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = "$categoryEmoji $categoryLabel · ${item.soundLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isPlaying) {
                    SoundWaveBars(
                        color = if (item.id == "foca") accentColor else MaterialTheme.colorScheme.primary,
                        barCount = 4
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("animal_fav_${item.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar favorito",
                        tint = if (isFavorite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledIconButton(
                    onClick = onTogglePlay,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isPlaying) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = if (isPlaying) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("animal_play_${item.id}")
                ) {
                    when {
                        isLoading -> CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        isPlaying -> Icon(Icons.Default.Pause, contentDescription = "Pausar")
                        else -> Icon(Icons.Default.PlayArrow, contentDescription = "Reproducir")
                    }
                }
            }

            if (isPlaying) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            if (onSendToChat != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledTonalButton(
                        onClick = onSendToChat,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("animal_send_${item.id}")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Enviar", maxLines = 1, softWrap = false, fontFamily = AmorMetaSnasmFont)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimalSoundQuizPanel(
    uiState: AnimalSoundsUiState,
    onReplay: () -> Unit,
    onAnswer: (String) -> Boolean?,
    onNext: () -> Unit,
    onResetStats: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val question: AnimalSoundQuizQuestion? = uiState.currentQuestion
    val isPlayingTarget = question != null &&
        (uiState.playbackState as? SoundPlaybackState.Playing)?.soundId == question.target.id
    val isLoadingTarget = question != null &&
        (uiState.playbackState as? SoundPlaybackState.Loading)?.soundId == question.target.id

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Persistent score & streak stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuizStatPill(
                icon = Icons.Default.Star,
                label = "Puntos",
                value = uiState.quizStats.score.toString(),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            QuizStatPill(
                icon = Icons.Default.LocalFireDepartment,
                label = "Racha",
                value = uiState.quizStats.streak.toString(),
                tint = Color(0xFFF97316),
                modifier = Modifier.weight(1f)
            )
            QuizStatPill(
                icon = Icons.Default.EmojiEvents,
                label = "Récord",
                value = uiState.quizStats.bestStreak.toString(),
                tint = Color(0xFFEAB308),
                modifier = Modifier.weight(1f)
            )
        }

        if (question == null) {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                Button(onClick = onNext, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Empezar Quiz", maxLines = 1, softWrap = false)
                }
            }
            return@Column
        }

        Depth3DCard(
            shape = RoundedCornerShape(26.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDarkSurface()) 0.36f else 0.56f),
            accentColor = MaterialTheme.colorScheme.primary,
            isActive = isPlayingTarget,
            bevelHeight = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "¿Qué animal hace este sonido?",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReplay()
                    },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .heightIn(min = 54.dp)
                        .testTag("quiz_replay_sound_button")
                ) {
                    when {
                        isLoadingTarget -> CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        isPlayingTarget -> SoundWaveBars(
                            color = MaterialTheme.colorScheme.onPrimary,
                            barCount = 4
                        )
                        else -> Icon(Icons.Default.Replay, contentDescription = null)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isPlayingTarget) "Escuchando…" else "Repetir sonido",
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // 4 Options in 2x2 grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { opt ->
                        val answered = question.selectedOptionId != null
                        val isSelected = question.selectedOptionId == opt.id
                        val isCorrectAnswer = opt.id == question.target.id

                        val optAccent = Color(opt.accentColorArgb)
                        val bgColor = when {
                            answered && isCorrectAnswer -> Color(0xFF16A34A).copy(alpha = 0.20f)
                            answered && isSelected && !isCorrectAnswer -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val cardAccent = when {
                            answered && isCorrectAnswer -> Color(0xFF16A34A)
                            answered && isSelected && !isCorrectAnswer -> MaterialTheme.colorScheme.error
                            else -> optAccent
                        }

                        Depth3DCard(
                            onClick = {
                                if (!answered) {
                                    val result = onAnswer(opt.id)
                                    if (result == true) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    } else {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            containerColor = bgColor,
                            accentColor = cardAccent,
                            isActive = answered && (isCorrectAnswer || isSelected),
                            bevelHeight = 3.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 84.dp)
                                .testTag("quiz_option_${opt.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Depth3DAnimalBadge(
                                    emoji = opt.emoji,
                                    accentColor = cardAccent,
                                    isActive = answered && isCorrectAnswer,
                                    size = 44.dp
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = opt.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = AmorMetaSnasmFont,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (question.selectedOptionId != null) {
            val isCorrect = question.isCorrect == true
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isCorrect) Color(0xFF16A34A).copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = if (isCorrect) Color(0xFF15803D) else MaterialTheme.colorScheme.error
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isCorrect) "¡Correcto! ${question.target.emoji} ${question.target.name}"
                            else "Era ${question.target.emoji} ${question.target.name}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = question.target.soundLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = onNext,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("quiz_next_question_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Siguiente sonido", maxLines = 1, softWrap = false, fontFamily = AmorMetaSnasmFont)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(
                onClick = onResetStats,
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
            ) {
                Text("Reiniciar puntaje", maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun QuizStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Depth3DCard(
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        accentColor = tint,
        bevelHeight = 2.5.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun SoundWaveBars(
    color: Color,
    barCount: Int = 5,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "sound_wave_bars")
    Row(
        modifier = modifier.height(20.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(barCount) { idx ->
            val h by transition.animateFloat(
                initialValue = 0.28f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 360 + (idx % 3) * 95,
                        delayMillis = idx * 65,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "wave_bar_$idx"
            )
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((18f * h).dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
        }
    }
}

/**
 * Pure policy exposing the canonical catalog used by the chat audio picker bottom sheet.
 */
object AnimalSoundPickerPolicy {
    fun catalog(): List<AnimalSoundItem> = AnimalSoundCatalog.all
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnimalSoundPickerBottomSheet(
    onSelectAndSend: (AnimalSoundItem) -> Unit,
    onDismiss: () -> Unit,
    viewModel: AnimalSoundsViewModel = viewModel()
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var localQuery by remember { mutableStateOf("") }
    var localFilter by remember { mutableStateOf(AnimalSoundFilter.ALL) }

    val items = remember(localQuery, localFilter, uiState.favoriteIds) {
        AnimalSoundCatalog.filter(
            items = AnimalSoundPickerPolicy.catalog(),
            query = localQuery,
            filter = localFilter,
            favorites = uiState.favoriteIds
        )
    }

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.player.stop()
            onDismiss()
        },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Enviar sonido de animal 🐾",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(onClick = {
                    viewModel.player.stop()
                    onDismiss()
                }) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
            }

            OutlinedTextField(
                value = localQuery,
                onValueChange = { localQuery = it },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text(stringResource(R.string.animal_search_short_placeholder), maxLines = 1) },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimalSoundFilter.entries.forEach { f ->
                    FilterChip(
                        selected = localFilter == f,
                        onClick = { localFilter = f },
                        label = { Text("${f.emoji} ${f.label}", maxLines = 1, softWrap = false) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            uiState.errorBanner?.let { err ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("animal_picker_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        val failedId = (uiState.playbackState as? SoundPlaybackState.Error)?.soundId
                        if (!failedId.isNullOrBlank()) {
                            TextButton(
                                onClick = { viewModel.retrySound(failedId) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("animal_picker_retry_button")
                            ) {
                                Text("Reintentar", maxLines = 1, softWrap = false)
                            }
                        }
                        IconButton(onClick = { viewModel.dismissError() }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Cerrar error",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val isPlaying = (uiState.playbackState as? SoundPlaybackState.Playing)?.soundId == item.id
                    val isLoading = (uiState.playbackState as? SoundPlaybackState.Loading)?.soundId == item.id
                    val progress = (uiState.playbackState as? SoundPlaybackState.Playing)
                        ?.takeIf { it.soundId == item.id }?.progress ?: 0f

                    AnimalSoundRowCard(
                        item = item,
                        isFavorite = item.id in uiState.favoriteIds,
                        isCached = item.id in uiState.cachedIds,
                        isLoading = isLoading,
                        isPlaying = isPlaying,
                        progress = progress,
                        onTogglePlay = { viewModel.togglePlay(item.id) },
                        onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                        onSendToChat = {
                            viewModel.player.stop()
                            onSelectAndSend(item)
                        }
                    )
                }
            }
        }
    }
}
