package com.example.amordiario.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.components.amorControlShape
import androidx.compose.ui.graphics.Color
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.isLiquidGlassTheme
import com.example.amordiario.ui.components.isPipBoyTerminalTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleRecipeDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.CoupleWishlistItemDoc
import com.example.amordiario.data.LoveCategory
import com.example.amordiario.data.LoveMessage
import com.example.amordiario.data.PetLifecycleHelper
import com.example.amordiario.data.PetOutfit
import com.example.amordiario.data.PetSpecies
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.ui.components.CouplePetCard
import com.example.amordiario.ui.components.CoupleRecipesSection
import com.example.amordiario.ui.components.CoupleWishlistSection
import com.example.amordiario.ui.components.CustomPetCanvas
import com.example.amordiario.ui.components.DatePlannerSection
import com.example.amordiario.ui.components.HomeDateSection
import com.example.amordiario.ui.components.MilestonesTimelineSection
import com.example.amordiario.ui.components.NoteItDrawingStudio
import com.example.amordiario.ui.components.SupportCapsuleSection
import com.example.amordiario.ui.components.VoiceWhispersSection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OurLoveHubScreen(
    currentUserId: String,
    profile: UserProfileDoc?,
    coupleRoom: CoupleRoomDoc?,
    memories: List<CoupleMemoryDoc>,
    recipes: List<CoupleRecipeDoc>,
    wishlistItems: List<CoupleWishlistItemDoc>,
    blindAnswers: List<BlindQuestionAnswerDoc>,
    bondMode: BondMode = BondMode.COUPLE,
    initialTab: Int = 0,
    isWideLayout: Boolean = false,
    onSendLetterToChat: (LoveMessage) -> Unit,
    onSaveMemory: (memoryType: String, title: String, body: String, emoji: String) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onAddRecipe: (title: String, ingredients: String, notes: String?, emoji: String) -> Unit,
    onToggleRecipeStatus: (recipeId: String, currentStatus: String) -> Unit,
    onDeleteRecipe: (recipeId: String) -> Unit,
    onAddWishlistItem: (title: String, details: String?, category: String, emoji: String) -> Unit,
    onToggleWishlistStatus: (itemId: String, currentStatus: String) -> Unit,
    onDeleteWishlistItem: (itemId: String) -> Unit,
    onSaveTastes: (String) -> Unit,
    onSharePlanToChat: (String) -> Unit,
    onOpenAiPlanner: (tastesSummary: String) -> Unit,
    onSendNoteItToChat: (title: String, imageBase64: String) -> Unit,
    onSaveNoteItToGallery: (title: String, caption: String, imageBase64: String) -> Unit,
    onPinWidgetWithImage: (String) -> Unit,
    onSaveHomeDate: (recipeTitle: String, movieTitle: String, ambience: String, notes: String) -> Unit,
    onSaveVoiceWhisper: (title: String, moodHint: String?, audioBase64: String, durationSec: Long) -> Unit,
    onSaveSupportCapsule: (title: String, body: String, moodHint: String) -> Unit,
    onOpenSupportCapsule: (CoupleMemoryDoc) -> Unit,
    onUpdatePet: (
        species: String,
        petName: String,
        outfit: String,
        happinessDelta: Long,
        energyDelta: Long,
        hungerDelta: Long,
        fedNow: Boolean,
        bonusXpDelta: Long,
        forcedStatus: String?,
        resetLifecycle: Boolean,
        feedbackMessage: String?
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    onPurchaseOrEquipOutfit: (PetOutfit) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 9)) }
    val tabsScrollState = rememberScrollState()
    LaunchedEffect(initialTab) {
        selectedTab = initialTab.coerceIn(0, 9)
    }
    LaunchedEffect(selectedTab) {
        if (selectedTab <= 1) {
            tabsScrollState.animateScrollTo(0)
        } else if (tabsScrollState.maxValue > 0) {
            val targetPx = (tabsScrollState.maxValue * (selectedTab / 9f)).toInt()
            tabsScrollState.animateScrollTo(targetPx)
        }
    }

    var selectedCategory by remember { mutableStateOf<LoveCategory?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val myName = profile?.boyfriendName ?: "Tú"
    val partnerName = profile?.girlfriendNickname?.ifBlank { profile.girlfriendName } ?: "Mi Amor"
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale("es", "ES")) }

    val daysTogether = remember(profile?.anniversaryMillis) {
        val start = profile?.anniversaryMillis ?: System.currentTimeMillis()
        max(1L, TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - start))
    }

    val jarNotes = remember(memories) {
        memories.filter { it.memoryType in setOf("note", "quiz", "milestone") }
    }
    val storyMilestones = remember(memories) {
        memories.filter { it.memoryType == "story" }
    }
    val filteredLetters = remember(selectedCategory) {
        if (selectedCategory == null) CoupleContentRepository.allMessages
        else CoupleContentRepository.allMessages.filter { it.category == selectedCategory }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideLayout) 1040.dp else 640.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isGlass = isLiquidGlassTheme()
                val isPipBoy = isPipBoyTerminalTheme()
                Text(
                    text = when {
                        isPipBoy -> if (bondMode == BondMode.FRIENDS) "HUB // AMISTAD" else "HUB // VINCULO"
                        bondMode == BondMode.FRIENDS -> "Espacio Compartido 🤝"
                        else -> "Nuestro Rincón 💕"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isGlass) Color.White else MaterialTheme.colorScheme.onBackground
                )

                val tabs = listOf(
                    if (bondMode == BondMode.FRIENDS) "Notas 💌" else "Cartas 💌",
                    "Mascota 🐾",
                    "Recetas 🍳",
                    if (bondMode == BondMode.FRIENDS) "Metas 🌟" else "Deseos 🌟",
                    "Dibujos 🎨",
                    if (bondMode == BondMode.FRIENDS) "Planes 🗓️" else "Citas 🕯️",
                    "Susurros 🎙️",
                    "Cápsulas 💊",
                    "Frasco 🍯",
                    "Logros 🏆"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(tabsScrollState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { index, label ->
                        FilterChip(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.testTag("hub_tab_$index")
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedCategory == null,
                                    onClick = { selectedCategory = null },
                                    label = { Text("Todas") }
                                )
                                LoveCategory.entries.take(3).forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = {
                                            selectedCategory = if (selectedCategory == cat) null else cat
                                        },
                                        label = { Text("${cat.emoji} ${cat.title.split(" ").first()}") }
                                    )
                                }
                            }
                        }
                        items(filteredLetters, key = { it.id }) { letter ->
                            val formattedBody = CoupleContentRepository.formatLoveText(letter.text, partnerName, myName)
                            Card(
                                shape = amorSubcardShape(),
                                colors = amorCardColors(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                                border = amorCardBorder()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(letter.emoji, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = letter.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(formattedBody, style = MaterialTheme.typography.bodyMedium)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row {
                                            IconButton(onClick = {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cm.setPrimaryClip(ClipData.newPlainText("Carta", formattedBody))
                                                Toast.makeText(context, "Carta copiada", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "Copiar carta")
                                            }
                                            IconButton(onClick = {
                                                val share = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, "${letter.title}\n\n$formattedBody")
                                                }
                                                context.startActivity(Intent.createChooser(share, "Compartir carta"))
                                            }) {
                                                Icon(Icons.Default.Share, contentDescription = "Compartir carta")
                                            }
                                            IconButton(onClick = {
                                                onSaveMemory("note", letter.title, formattedBody, letter.emoji)
                                            }) {
                                                Icon(Icons.Default.Favorite, contentDescription = "Guardar en el Frasco")
                                            }
                                        }
                                        Button(
                                            onClick = { onSendLetterToChat(letter) },
                                            shape = amorControlShape()
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Al Chat")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        if (coupleRoom == null || coupleRoom.memberUids.size < 2) {
                            item {
                                Card(
                                    shape = amorSubcardShape(),
                                    colors = amorCardColors(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.50f)),
                                    border = amorCardBorder(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (coupleRoom == null) {
                                                "Tu Mascota Lista para Adoptar 🐾"
                                            } else {
                                                "Cuidando tu mascota en tu sala privada 🐾"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (bondMode == BondMode.FRIENDS) {
                                                "Elige tu mascota favorita y ponle nombre aquí. Al vincular tu @ID con tu amistad, ambos podrán cuidarla juntos."
                                            } else {
                                                "Elige tu mascota favorita y ponle nombre aquí. Al vincular tu @ID con tu pareja, ambos podrán cuidarla y vestirla juntos."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            CouplePetCard(
                                coupleRoom = coupleRoom,
                                daysTogether = daysTogether,
                                onUpdatePet = onUpdatePet,
                                onPurchaseOrEquipOutfit = onPurchaseOrEquipOutfit
                            )
                        }

                        item {
                            PetHubQuickSelectorCard(
                                coupleRoom = coupleRoom,
                                daysTogether = daysTogether,
                                onSavePetSelection = { species, petName, outfit ->
                                    onUpdatePet(
                                        species.key,
                                        petName,
                                        outfit.key,
                                        5L,
                                        0L,
                                        0L,
                                        false,
                                        0L,
                                        null,
                                        false,
                                        "¡Ahora cuidan a $petName (${species.displayName})! ${species.emoji}"
                                    )
                                }
                            )
                        }
                    }

                    2 -> {
                        item {
                            CoupleRecipesSection(
                                recipes = recipes,
                                onAddRecipe = onAddRecipe,
                                onToggleRecipeStatus = onToggleRecipeStatus,
                                onDeleteRecipe = onDeleteRecipe
                            )
                        }
                    }

                    3 -> {
                        item {
                            CoupleWishlistSection(
                                items = wishlistItems,
                                onAddItem = onAddWishlistItem,
                                onToggleStatus = onToggleWishlistStatus,
                                onDeleteItem = onDeleteWishlistItem
                            )
                        }
                    }

                    4 -> {
                        item {
                            val noteItDrawings = remember(memories) {
                                memories.filter { it.memoryType == "noteit" }
                            }
                            NoteItDrawingStudio(
                                savedDrawings = noteItDrawings,
                                onSendNoteItToChat = onSendNoteItToChat,
                                onSaveNoteItToGallery = onSaveNoteItToGallery,
                                onDeleteDrawing = onDeleteMemory,
                                onPinWidgetWithImage = onPinWidgetWithImage,
                                showGallery = true
                            )
                        }
                    }

                    5 -> {
                        item {
                            if (isWideLayout) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    HomeDateSection(
                                        recipes = recipes,
                                        savedMemories = memories,
                                        onSaveHomeDate = onSaveHomeDate,
                                        onShareHomeDateToChat = onSharePlanToChat,
                                        onDeleteHomeDate = onDeleteMemory,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        DatePlannerSection(
                                            coupleRoom = coupleRoom,
                                            savedMemories = memories,
                                            onSaveTastes = onSaveTastes,
                                            onSavePlan = { title, body ->
                                                onSaveMemory("plan", title, body, "🗓️")
                                            },
                                            onDeletePlan = onDeleteMemory,
                                            onSharePlanToChat = onSharePlanToChat,
                                            onOpenAiPlanner = onOpenAiPlanner
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    HomeDateSection(
                                        recipes = recipes,
                                        savedMemories = memories,
                                        onSaveHomeDate = onSaveHomeDate,
                                        onShareHomeDateToChat = onSharePlanToChat,
                                        onDeleteHomeDate = onDeleteMemory
                                    )
                                    DatePlannerSection(
                                        coupleRoom = coupleRoom,
                                        savedMemories = memories,
                                        onSaveTastes = onSaveTastes,
                                        onSavePlan = { title, body ->
                                            onSaveMemory("plan", title, body, "🗓️")
                                        },
                                        onDeletePlan = onDeleteMemory,
                                        onSharePlanToChat = onSharePlanToChat,
                                        onOpenAiPlanner = onOpenAiPlanner
                                    )
                                }
                            }
                        }
                    }

                    6 -> {
                        item {
                            VoiceWhispersSection(
                                savedMemories = memories,
                                onSaveWhisper = onSaveVoiceWhisper,
                                onDeleteWhisper = onDeleteMemory
                            )
                        }
                    }

                    7 -> {
                        item {
                            SupportCapsuleSection(
                                currentUserId = currentUserId,
                                partnerName = partnerName,
                                savedMemories = memories,
                                onCreateCapsule = onSaveSupportCapsule,
                                onOpenCapsule = onOpenSupportCapsule,
                                onDeleteCapsule = onDeleteMemory
                            )
                        }
                    }

                    8 -> {
                        if (jarNotes.isEmpty()) {
                            item {
                                EmptyHubCard(
                                    emoji = "🍯",
                                    title = if (bondMode == BondMode.FRIENDS) "Su Frasco de Recuerdos está listo" else "Su Frasco de Amor está listo",
                                    body = "Guarda mensajes, respuestas de juegos o notas especiales pulsando +."
                                )
                            }
                        }
                        items(jarNotes, key = { it.id }) { item ->
                            MemoryCard(
                                memory = item,
                                dateText = item.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Hoy",
                                onDelete = { onDeleteMemory(item.id) }
                            )
                        }
                    }

                    9 -> {
                        item {
                            MilestonesTimelineSection(
                                daysTogether = daysTogether,
                                coupleRoom = coupleRoom,
                                memories = memories,
                                recipes = recipes,
                                wishlistItems = wishlistItems,
                                blindAnswers = blindAnswers
                            )
                        }
                        if (storyMilestones.isEmpty()) {
                            item {
                                EmptyHubCard(
                                    emoji = "📖",
                                    title = "Agrega Hitos a Nuestra Historia",
                                    body = "Pulsa + para guardar momentos inolvidables: primer beso, primer viaje, aniversario o promesa."
                                )
                            }
                        }
                        items(storyMilestones, key = { it.id }) { milestone ->
                            MemoryCard(
                                memory = milestone,
                                dateText = milestone.eventTimestamp?.let { dateFormat.format(Date(it)) }
                                    ?: milestone.createdAt?.toDate()?.let { dateFormat.format(it) }
                                    ?: "Recuerdo",
                                onDelete = { onDeleteMemory(milestone.id) }
                            )
                        }
                    }
                }
            }
        }

        if (selectedTab == 8 || selectedTab == 9) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("hub_add_memory_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar recuerdo")
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        val isStory = selectedTab == 9

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = if (isStory) "Nuevo Momento de Historia 📖" else "Nueva Nota al Frasco 🍯",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isStory) "Título del hito" else "Título de la nota") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Cuéntalo con cariño...") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() || body.isNotBlank()) {
                            onSaveMemory(
                                if (isStory) "story" else "note",
                                title.ifBlank { if (isStory) "Momento especial" else "Nota de amor" },
                                body.ifBlank { title },
                                if (isStory) "✨" else "🍯"
                            )
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun EmptyHubCard(emoji: String, title: String, body: String) {
    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(emoji, fontSize = 36.sp)
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MemoryCard(
    memory: CoupleMemoryDoc,
    dateText: String,
    onDelete: () -> Unit
) {
    Card(
        shape = amorSubcardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = amorCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${memory.emoji ?: "💌"} ${memory.title}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(memory.body, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar recuerdo")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PetHubQuickSelectorCard(
    coupleRoom: CoupleRoomDoc?,
    daysTogether: Long,
    onSavePetSelection: (species: PetSpecies, petName: String, outfit: PetOutfit) -> Unit
) {
    val computed = remember(coupleRoom, daysTogether) {
        PetLifecycleHelper.compute(coupleRoom, daysTogether)
    }
    var selectedSpecies by remember(computed.species) { mutableStateOf(computed.species) }
    var petNameInput by remember(computed.petName) { mutableStateOf(computed.petName) }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
        border = amorCardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hub_pet_selector_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CustomPetCanvas(
                    species = selectedSpecies,
                    outfit = computed.outfit,
                    stage = computed.stage,
                    status = if (computed.status == "deceased") "active" else computed.status,
                    sizeDp = 70.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cambiar de Mascota (${PetSpecies.entries.size} opciones)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${selectedSpecies.emoji} ${selectedSpecies.displayName} · \"${selectedSpecies.soundLine}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = petNameInput,
                onValueChange = { petNameInput = it },
                label = { Text("Nombre de tu mascota") },
                singleLine = true,
                shape = amorControlShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hub_pet_name_input")
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PetSpecies.entries.forEach { sp ->
                    val isSelected = sp == selectedSpecies
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val previousDefault = selectedSpecies.displayName
                            selectedSpecies = sp
                            if (petNameInput.isBlank() || petNameInput.equals(previousDefault, ignoreCase = true)) {
                                petNameInput = sp.displayName
                            }
                        },
                        label = { Text("${sp.emoji} ${sp.displayName}") },
                        border = if (isSelected) BorderStroke(1.4.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier.testTag("hub_pet_species_${sp.key}")
                    )
                }
            }

            Button(
                onClick = {
                    val finalName = petNameInput.trim().ifBlank { selectedSpecies.displayName }
                    onSavePetSelection(selectedSpecies, finalName, computed.outfit)
                },
                shape = amorControlShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("hub_save_pet_button")
            ) {
                Text("Guardar Mascota ${selectedSpecies.emoji}", fontWeight = FontWeight.Bold)
            }
        }
    }
}
