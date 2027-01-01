package com.example.amordiario.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.amordiario.util.ImageAndDrawingCodec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.amordiario.R
import com.example.amordiario.sleep.HealthConnectAvailability
import com.example.amordiario.ui.components.amorCardBorder
import com.example.amordiario.ui.components.amorCardColors
import com.example.amordiario.ui.components.amorCardShape
import com.example.amordiario.ui.components.amorControlShape
import androidx.compose.ui.graphics.Color
import com.example.amordiario.ui.components.amorSubcardShape
import com.example.amordiario.ui.components.isLiquidGlassTheme
import com.example.amordiario.ui.components.isPipBoyTerminalTheme
import com.example.amordiario.ui.components.isPokedexTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.data.AutoSleepTrackerState
import com.example.amordiario.data.BlindQuestionAnswerDoc
import com.example.amordiario.data.BondMode
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.CoupleRecipeDoc
import com.example.amordiario.data.CoupleRoomDoc
import com.example.amordiario.data.CoupleWishlistItemDoc
import com.example.amordiario.data.LoveCategory
import com.example.amordiario.data.LoveMessage
import com.example.amordiario.data.PetGestureType
import com.example.amordiario.data.PetOutfit
import com.example.amordiario.data.SleepRecordDoc
import com.example.amordiario.data.SurpriseEnvelopeTheme
import com.example.amordiario.data.SurpriseOccasionType
import com.example.amordiario.data.UserProfileDoc
import com.example.amordiario.ui.components.CouplePetCard
import com.example.amordiario.ui.components.CoupleRecipesSection
import com.example.amordiario.ui.components.CoupleWishlistSection
import com.example.amordiario.ui.components.DatePlannerSection
import com.example.amordiario.ui.components.HomeDateSection
import com.example.amordiario.ui.components.MilestonesTimelineSection
import com.example.amordiario.ui.components.NoteItDrawingStudio
import com.example.amordiario.ui.components.SleepTrackerPanel
import com.example.amordiario.ui.components.SupportCapsuleSection
import com.example.amordiario.ui.components.SurpriseEnvelopesSection
import com.example.amordiario.ui.components.VoiceWhispersSection
import com.example.amordiario.ui.components.rememberPlaySound
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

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
    onSaveSupportCapsule: (title: String, body: String, moodHint: String, unlockAtMillis: Long?) -> Unit,
    onOpenSupportCapsule: (CoupleMemoryDoc) -> Unit,
    onSealSurpriseEnvelope: (title: String, body: String, theme: SurpriseEnvelopeTheme, occasion: SurpriseOccasionType, hideDateHint: Boolean) -> Unit = { _, _, _, _, _ -> },
    onOpenSurpriseEnvelope: (CoupleMemoryDoc) -> Unit = {},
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
    onUnlockOrSwitchPet: (speciesKey: String, petName: String, outfitKey: String, opId: String, onDone: (Boolean, String) -> Unit) -> Unit = { _, _, _, _, onDone -> onDone(false, "No disponible") },
    onSavePet91State: (jsonBody: String) -> Unit = {},
    partnerUid: String = "",
    onSavePetCoopState: (jsonBody: String) -> Unit = {},
    onSendPetReactionToRoom: (stickerEmoji: String, label: String, message: String) -> Unit = { _, _, _ -> },
    challengeHistory: com.example.amordiario.data.ChallengeHistoryEngine.HistoryState = com.example.amordiario.data.ChallengeHistoryEngine.HistoryState(),
    onOpenInvasion: () -> Unit = {},
    sleepLogs: List<SleepRecordDoc> = emptyList(),
    hasUnreadNoteOrMessage: Boolean = false,
    partnerMoodEmoji: String? = null,
    onPetGesture: (PetGestureType, String) -> Unit = { _, _ -> },
    onSaveSleep: (bedMinutes: Int, wakeMinutes: Int, note: String?) -> Unit = { _, _, _ -> },
    onDeleteSleep: (logId: String) -> Unit = {},
    autoSleepState: AutoSleepTrackerState = AutoSleepTrackerState(),
    onToggleAutoSleep: (Boolean) -> Unit = {},
    onUpdateSleepWindow: (startMinutes: Int, endMinutes: Int) -> Unit = { _, _ -> },
    healthConnectAvailability: HealthConnectAvailability = HealthConnectAvailability.UNAVAILABLE,
    healthConnectGranted: Boolean = false,
    healthConnectSyncing: Boolean = false,
    onRefreshHealthConnectStatus: () -> Unit = {},
    onSyncHealthConnect: () -> Unit = {},
    nightReminderEnabled: Boolean = true,
    onToggleNightReminder: (Boolean) -> Unit = {},
    myAvatarBase64: String? = null,
    myPhotoUrl: String? = null,
    partnerAvatarBase64: String? = null,
    partnerPhotoUrl: String? = null,
    unlinkBusy: Boolean = false,
    onOpenPairing: () -> Unit = {},
    onUnlinkPartner: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val playSound = rememberPlaySound()
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 11)) }
    val tabsScrollState = rememberScrollState()
    LaunchedEffect(initialTab) {
        selectedTab = initialTab.coerceIn(0, 11)
    }
    LaunchedEffect(selectedTab) {
        if (selectedTab <= 1) {
            tabsScrollState.animateScrollTo(0)
        } else if (tabsScrollState.maxValue > 0) {
            val targetPx = (tabsScrollState.maxValue * (selectedTab / 11f)).toInt()
            tabsScrollState.animateScrollTo(targetPx)
        }
    }

    var selectedCategory by remember { mutableStateOf<LoveCategory?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val myName = profile?.boyfriendName ?: stringResource(R.string.common_you)
    val partnerName = profile?.girlfriendNickname?.ifBlank { profile.girlfriendName }
        ?: stringResource(R.string.common_my_love)
    val dateFormat = remember(activeLocale) { SimpleDateFormat("dd MMM yyyy", activeLocale) }

    val daysTogether = remember(profile?.anniversaryMillis) {
        val start = profile?.anniversaryMillis ?: System.currentTimeMillis()
        com.example.amordiario.data.CalendarDateHelper.daysTogether(start)
    }

    val jarNotes = remember(memories) {
        memories.filter {
            it.memoryType in setOf("note", "quiz", "milestone") &&
                !com.example.amordiario.data.TurnGameSync.isTurnGameMemory(it)
        }
    }
    val storyMilestones = remember(memories) {
        memories.filter { it.memoryType == "story" }
    }
    val filteredLetters = remember(selectedCategory) {
        if (selectedCategory == null) CoupleContentRepository.allMessages
        else CoupleContentRepository.allMessages.filter { it.category == selectedCategory }
    }

    val isFullyLinked = (coupleRoom?.memberUids?.size ?: 0) >= 2 &&
        coupleRoom?.memberUids?.contains(currentUserId) == true
    val hasPartialLink = !isFullyLinked && (
        !profile?.coupleId.isNullOrBlank() ||
            !profile?.partnerUid.isNullOrBlank() ||
            !profile?.partnerHandle.isNullOrBlank()
        )
    var showHubUnlinkConfirm by remember { mutableStateOf(false) }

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
                val isPokedex = isPokedexTheme()
                Text(
                    text = when {
                        isPipBoy -> if (bondMode == BondMode.FRIENDS) "HUB // AMISTAD" else "HUB // VINCULO"
                        isPokedex -> if (bondMode == BondMode.FRIENDS) "DEX // AMISTAD" else "DEX // VÍNCULO"
                        bondMode == BondMode.FRIENDS -> stringResource(R.string.hub_title_friends)
                        else -> stringResource(R.string.hub_title_couple)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                val dayUnitLabel = stringResource(
                    when {
                        bondMode == BondMode.FRIENDS && daysTogether == 1L -> R.string.home_day_friends
                        bondMode == BondMode.FRIENDS -> R.string.home_days_friends
                        daysTogether == 1L -> R.string.home_day_couple
                        else -> R.string.home_days_couple
                    }
                )
                Card(
                    shape = amorSubcardShape(),
                    colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
                    border = amorCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(modifier = Modifier.width(56.dp).heightIn(min = 36.dp), contentAlignment = Alignment.CenterStart) {
                                HubMiniAvatar(
                                    name = myName,
                                    avatarBase64 = myAvatarBase64,
                                    photoUrl = myPhotoUrl,
                                    modifier = Modifier.size(34.dp)
                                )
                                HubMiniAvatar(
                                    name = partnerName,
                                    avatarBase64 = partnerAvatarBase64,
                                    photoUrl = partnerPhotoUrl,
                                    modifier = Modifier
                                        .offset(x = 22.dp)
                                        .size(34.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$myName & $partnerName",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$daysTogether $dayUnitLabel · " + when {
                                        isFullyLinked -> "Vinculados"
                                        hasPartialLink -> "Pendiente"
                                        else -> "Sin vincular"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isFullyLinked -> Color(0xFF10B981)
                                        hasPartialLink -> Color(0xFFF59E0B)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isFullyLinked || hasPartialLink) {
                            OutlinedButton(
                                onClick = {
                                    playSound(AppSoundEffect.ALERT)
                                    showHubUnlinkConfirm = true
                                },
                                enabled = !unlinkBusy,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hub_unlink_partner_button")
                            ) {
                                Text(
                                    text = if (unlinkBusy) "Quitando…" else "Desvincular",
                                    fontFamily = AmorMetaSnasmFont,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    playSound(AppSoundEffect.TAP)
                                    onOpenPairing()
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hub_open_pairing_button")
                            ) {
                                Text(
                                    text = "Vincular",
                                    fontFamily = AmorMetaSnasmFont,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                val tabs = listOf(
                    stringResource(if (bondMode == BondMode.FRIENDS) R.string.hub_tab_notes else R.string.hub_tab_letters),
                    stringResource(R.string.hub_tab_pet),
                    stringResource(R.string.hub_tab_recipes),
                    stringResource(if (bondMode == BondMode.FRIENDS) R.string.hub_tab_goals else R.string.hub_tab_wishes),
                    stringResource(R.string.hub_tab_drawings),
                    stringResource(if (bondMode == BondMode.FRIENDS) R.string.hub_tab_plans else R.string.hub_tab_dates),
                    stringResource(R.string.hub_tab_whispers),
                    stringResource(R.string.hub_tab_capsules),
                    stringResource(R.string.hub_tab_envelopes),
                    stringResource(R.string.hub_tab_jar),
                    stringResource(R.string.hub_tab_milestones),
                    stringResource(R.string.hub_tab_sleep)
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
                            onClick = {
                                playSound(AppSoundEffect.NAV_TAB)
                                selectedTab = index
                            },
                            label = { Text(label, maxLines = 1, fontFamily = AmorMetaSnasmFont) },
                            modifier = Modifier.testTag("hub_tab_$index")
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 136.dp),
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
                                    onClick = {
                                        playSound(AppSoundEffect.CHIP_SELECT)
                                        selectedCategory = null
                                    },
                                    label = { Text(stringResource(R.string.hub_filter_all), fontFamily = AmorMetaSnasmFont) }
                                )
                                LoveCategory.entries.take(3).forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = {
                                            playSound(AppSoundEffect.CHIP_SELECT)
                                            selectedCategory = if (selectedCategory == cat) null else cat
                                        },
                                        label = {
                                            Text(
                                                "${cat.emoji} ${cat.title.split(" ").first()}",
                                                fontFamily = AmorMetaSnasmFont
                                            )
                                        }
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
                                            fontFamily = AmorDisplayLetterFont,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = formattedBody,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = AmorReadableBodyFont
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val letterCopiedText = stringResource(R.string.hub_letter_copied)
                                        val shareChooserText = stringResource(R.string.hub_letter_share_chooser)
                                        Row {
                                            IconButton(onClick = {
                                                playSound(AppSoundEffect.COPY_LINK)
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cm.setPrimaryClip(ClipData.newPlainText(letter.title, formattedBody))
                                                Toast.makeText(context, letterCopiedText, Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.hub_letter_copy_desc))
                                            }
                                            IconButton(onClick = {
                                                playSound(AppSoundEffect.OPEN_LINK)
                                                val share = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, "${letter.title}\n\n$formattedBody")
                                                }
                                                context.startActivity(Intent.createChooser(share, shareChooserText))
                                            }) {
                                                Icon(Icons.Default.Share, contentDescription = stringResource(R.string.hub_letter_share_desc))
                                            }
                                            IconButton(onClick = {
                                                playSound(AppSoundEffect.HEARTBEAT)
                                                onSaveMemory("note", letter.title, formattedBody, letter.emoji)
                                            }) {
                                                Icon(Icons.Default.Favorite, contentDescription = stringResource(R.string.hub_letter_save_desc))
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                playSound(AppSoundEffect.MSG_SENT)
                                                onSendLetterToChat(letter)
                                            },
                                            shape = amorControlShape(),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            modifier = Modifier.heightIn(min = 42.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.common_to_chat),
                                                fontFamily = AmorMetaSnasmFont,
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
                                            text = stringResource(
                                                if (coupleRoom == null) R.string.hub_pet_adopt_title
                                                else R.string.hub_pet_private_title
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = AmorDisplayLetterFont,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = stringResource(
                                                if (bondMode == BondMode.FRIENDS) R.string.hub_pet_adopt_friends_desc
                                                else R.string.hub_pet_adopt_couple_desc
                                            ),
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
                                hasUnreadNoteOrMessage = hasUnreadNoteOrMessage,
                                partnerMoodEmoji = partnerMoodEmoji,
                                onPetGesture = onPetGesture,
                                onPurchaseOrEquipOutfit = onPurchaseOrEquipOutfit,
                                onUnlockOrSwitchPet = onUnlockOrSwitchPet,
                                memories = memories,
                                onSavePet91State = onSavePet91State,
                                currentUserId = currentUserId,
                                partnerUid = partnerUid,
                                partnerName = partnerName,
                                onSavePetCoopState = onSavePetCoopState,
                                onSendPetReactionToRoom = onSendPetReactionToRoom
                            )
                        }

                        item {
                            com.example.amordiario.ui.components.ChallengeHistoryCard(
                                history = challengeHistory,
                                myUid = currentUserId,
                                partnerName = partnerName,
                                isLinked = partnerUid.isNotBlank() && (coupleRoom?.memberUids?.size ?: 0) >= 2,
                                onOpenInvasion = onOpenInvasion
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
                                memories
                                    .filter { it.memoryType == "noteit" && !it.imageBase64.isNullOrBlank() }
                                    .sortedByDescending { it.eventTimestamp ?: it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
                                    .distinctBy { it.id }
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
                        item {
                            SurpriseEnvelopesSection(
                                currentUserId = currentUserId,
                                partnerName = partnerName,
                                savedMemories = memories,
                                onSealEnvelope = onSealSurpriseEnvelope,
                                onOpenEnvelope = onOpenSurpriseEnvelope,
                                onDeleteEnvelope = onDeleteMemory
                            )
                        }
                    }

                    9 -> {
                        if (jarNotes.isEmpty()) {
                            item {
                                EmptyHubCard(
                                    emoji = "🍯",
                                    title = stringResource(
                                        if (bondMode == BondMode.FRIENDS) R.string.hub_jar_empty_title_friends
                                        else R.string.hub_jar_empty_title_couple
                                    ),
                                    body = stringResource(R.string.hub_jar_empty_body)
                                )
                            }
                        }
                        items(jarNotes, key = { it.id }) { item ->
                            MemoryCard(
                                memory = item,
                                dateText = item.createdAt?.toDate()?.let { dateFormat.format(it) }
                                    ?: stringResource(R.string.common_today),
                                onDelete = { onDeleteMemory(item.id) }
                            )
                        }
                    }

                    10 -> {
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
                                    title = stringResource(R.string.hub_story_empty_title),
                                    body = stringResource(R.string.hub_story_empty_body)
                                )
                            }
                        }
                        items(storyMilestones, key = { it.id }) { milestone ->
                            MemoryCard(
                                memory = milestone,
                                dateText = milestone.eventTimestamp?.let { dateFormat.format(Date(it)) }
                                    ?: milestone.createdAt?.toDate()?.let { dateFormat.format(it) }
                                    ?: stringResource(R.string.hub_memory_fallback_date),
                                onDelete = { onDeleteMemory(milestone.id) }
                            )
                        }
                    }

                    11 -> {
                        item {
                            SleepTrackerPanel(
                                sleepLogs = sleepLogs,
                                currentUserId = currentUserId,
                                myName = myName,
                                partnerName = partnerName,
                                onSaveSleep = onSaveSleep,
                                onDeleteSleep = onDeleteSleep,
                                autoSleepState = autoSleepState,
                                onToggleAutoSleep = onToggleAutoSleep,
                                onUpdateSleepWindow = onUpdateSleepWindow,
                                healthConnectAvailability = healthConnectAvailability,
                                healthConnectGranted = healthConnectGranted,
                                healthConnectSyncing = healthConnectSyncing,
                                onRefreshHealthConnectStatus = onRefreshHealthConnectStatus,
                                onSyncHealthConnect = onSyncHealthConnect,
                                nightReminderEnabled = nightReminderEnabled,
                                onToggleNightReminder = onToggleNightReminder
                            )
                        }
                    }
                }
            }
        }

        if (selectedTab == 9 || selectedTab == 10) {
            FloatingActionButton(
                onClick = {
                    playSound(AppSoundEffect.CARD_OPEN)
                    showAddDialog = true
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("hub_add_memory_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.hub_add_memory_desc))
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        val isStory = selectedTab == 10
        val defaultTitle = stringResource(
            if (isStory) R.string.hub_default_story_title else R.string.hub_default_note_title
        )

        AlertDialog(
            onDismissRequest = {
                playSound(AppSoundEffect.TAP)
                showAddDialog = false
            },
            title = {
                Text(
                    text = stringResource(if (isStory) R.string.hub_add_story_title else R.string.hub_add_note_title),
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = {
                            Text(stringResource(if (isStory) R.string.hub_add_story_field_title else R.string.hub_add_note_field_title))
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text(stringResource(R.string.hub_add_memory_body_label)) },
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
                            playSound(AppSoundEffect.SUCCESS)
                            onSaveMemory(
                                if (isStory) "story" else "note",
                                title.ifBlank { defaultTitle },
                                body.ifBlank { title },
                                if (isStory) "✨" else "🍯"
                            )
                            showAddDialog = false
                        } else {
                            playSound(AppSoundEffect.ERROR)
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.common_save))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    playSound(AppSoundEffect.TAP)
                    showAddDialog = false
                }) {
                    Text(stringResource(R.string.common_cancel), fontFamily = AmorMetaSnasmFont)
                }
            }
        )
    }

    if (showHubUnlinkConfirm) {
        AlertDialog(
            onDismissRequest = {
                playSound(AppSoundEffect.TAP)
                showHubUnlinkConfirm = false
            },
            title = {
                Text(
                    text = "¿Desvincular pareja?",
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Se limpiará tu vínculo con $partnerName en tu perfil y en la sala compartida. Podrán volver a vincularse cuando quieran con @usuario o UID.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = AmorReadableBodyFont
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        playSound(AppSoundEffect.ALERT)
                        showHubUnlinkConfirm = false
                        onUnlinkPartner()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hub_unlink_confirm_button")
                ) {
                    Text("Desvincular", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        playSound(AppSoundEffect.TAP)
                        showHubUnlinkConfirm = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.common_cancel), fontFamily = AmorMetaSnasmFont)
                }
            }
        )
    }
}

@Composable
private fun HubMiniAvatar(
    name: String,
    avatarBase64: String?,
    photoUrl: String?,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(avatarBase64) {
        ImageAndDrawingCodec.decodeBase64ToBitmap(avatarBase64)
    }
    val validUrl = remember(photoUrl) {
        photoUrl?.trim()?.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
    }
    val initial = remember(name) {
        name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "♥"
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            bitmap != null -> Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Avatar de $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            validUrl != null -> AsyncImage(
                model = validUrl,
                contentDescription = "Avatar de $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            else -> Text(
                text = initial,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorDisplayLetterFont,
                fontWeight = FontWeight.Bold
            )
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
    val playSound = rememberPlaySound()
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
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = memory.body,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = AmorReadableBodyFont
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = {
                playSound(AppSoundEffect.TAP)
                onDelete()
            }) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.hub_delete_memory_desc))
            }
        }
    }
}
