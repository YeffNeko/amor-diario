package com.example.amordiario.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.amordiario.R
import com.example.amordiario.data.CoupleContentRepository
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.KaraokeSong
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.ui.theme.AmorReadableBodyFont
import com.example.amordiario.util.AppSoundEffect
import com.example.amordiario.util.VoiceNoteRecorder
import kotlinx.coroutines.delay

private const val ALL_PLAYLIST_KEY = "__ALL__"

@Composable
fun KaraokeSection(
    savedMemories: List<CoupleMemoryDoc>,
    onAddCustomSong: (title: String, playlist: String, body: String, youtubeUrl: String?) -> Unit,
    onDeleteSong: (String) -> Unit,
    onSendVoiceClipToChat: (audioBase64: String, durationSec: Long, songTitle: String) -> Unit,
    onInvitePartnerToKaraoke: (songTitle: String) -> Unit,
    onAskAiDuet: () -> Unit
) {
    val context = LocalContext.current
    val playSound = rememberPlaySound()

    fun parseKaraokeLinks(raw: String?): Pair<String, String> {
        val clean = raw.orEmpty().trim()
        if (clean.isBlank()) return "" to ""
        if ("||" in clean) {
            val parts = clean.split("||", limit = 2)
            return parts.getOrNull(0).orEmpty().trim() to parts.getOrNull(1).orEmpty().trim()
        }
        return if (clean.contains("spotify.com", ignoreCase = true)) {
            "" to clean
        } else {
            clean to ""
        }
    }

    fun openYouTubeMusic(song: KaraokeSong) {
        val trimmedUrl = song.youtubeUrl.trim()
        val parsedCustom = trimmedUrl.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
        val safeUri = if (
            parsedCustom != null &&
            parsedCustom.scheme.equals("https", ignoreCase = true) &&
            !parsedCustom.host.isNullOrBlank()
        ) {
            parsedCustom
        } else {
            Uri.parse("https://music.youtube.com/search?q=${Uri.encode("${song.title} ${song.artist}")}")
        }
        val ytmIntent = Intent(Intent.ACTION_VIEW, safeUri).apply {
            setPackage("com.google.android.apps.youtube.music")
        }
        try {
            if (ytmIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(ytmIntent)
            } else {
                context.startActivity(Intent(Intent.ACTION_VIEW, safeUri))
            }
        } catch (_: Exception) {
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.karaoke_ytm_missing),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun openSpotify(song: KaraokeSong) {
        val trimmedUrl = song.spotifyUrl.trim()
        val parsedCustom = trimmedUrl.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
        val safeUri = if (
            parsedCustom != null &&
            parsedCustom.scheme.equals("https", ignoreCase = true) &&
            !parsedCustom.host.isNullOrBlank()
        ) {
            parsedCustom
        } else {
            Uri.parse("https://open.spotify.com/search/${Uri.encode("${song.title} ${song.artist}")}")
        }
        val spotifyIntent = Intent(Intent.ACTION_VIEW, safeUri).apply {
            setPackage("com.spotify.music")
        }
        try {
            if (spotifyIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(spotifyIntent)
            } else {
                context.startActivity(Intent(Intent.ACTION_VIEW, safeUri))
            }
        } catch (_: Exception) {
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.karaoke_spotify_missing),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    val defaultArtistLabel = stringResource(R.string.karaoke_default_artist)
    val defaultPlaylistLabel = stringResource(R.string.karaoke_default_playlist)
    val defaultLyricFallback = stringResource(R.string.karaoke_default_lyric_line)

    val customSongs = remember(savedMemories, defaultArtistLabel, defaultPlaylistLabel, defaultLyricFallback) {
        savedMemories.filter { it.memoryType == "karaoke" }.map { mem ->
            val parts = mem.title.split(" — ", limit = 2)
            val (ytLink, spLink) = parseKaraokeLinks(mem.mediaUrl)
            KaraokeSong(
                id = mem.id,
                title = parts.firstOrNull().orEmpty().ifBlank { mem.title },
                artist = parts.getOrNull(1) ?: defaultArtistLabel,
                playlist = mem.category?.ifBlank { defaultPlaylistLabel } ?: defaultPlaylistLabel,
                lyrics = mem.body.lines().map { it.trim() }.filter { it.isNotBlank() }
                    .ifEmpty { listOf(defaultLyricFallback) },
                emoji = mem.emoji ?: "🎤",
                youtubeUrl = ytLink,
                spotifyUrl = spLink
            )
        }
    }

    val allSongs = remember(customSongs) {
        customSongs + CoupleContentRepository.starterKaraokeSongs
    }
    val playlists = remember(allSongs) {
        listOf(ALL_PLAYLIST_KEY) + allSongs.map { it.playlist }.distinct()
    }

    var selectedPlaylist by remember { mutableStateOf(ALL_PLAYLIST_KEY) }
    val filteredSongs = remember(allSongs, selectedPlaylist) {
        if (selectedPlaylist == ALL_PLAYLIST_KEY) allSongs
        else allSongs.filter { it.playlist == selectedPlaylist }
    }

    var activeSong by remember(filteredSongs) {
        mutableStateOf(filteredSongs.firstOrNull() ?: allSongs.first())
    }
    var activeLineIndex by remember(activeSong.id) { mutableIntStateOf(0) }
    var isPlayingStage by remember(activeSong.id) { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    val voiceRecorder = remember { VoiceNoteRecorder(context) }
    var isRecording by remember { mutableStateOf(false) }
    var micNote by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { voiceRecorder.stopSilently() }
    }

    LaunchedEffect(isPlayingStage, activeSong.id) {
        while (isPlayingStage) {
            delay(3200L)
            activeLineIndex = (activeLineIndex + 1) % activeSong.lyrics.size.coerceAtLeast(1)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micNote = null
            isRecording = voiceRecorder.startRecording()
        } else {
            micNote = context.getString(R.string.karaoke_mic_perm_needed)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Header actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.karaoke_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    stringResource(R.string.karaoke_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = AmorReadableBodyFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = {
                    playSound(AppSoundEffect.CARD_OPEN)
                    showAddDialog = true
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("add_karaoke_song_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.karaoke_add_song_btn))
            }
        }

        // Playlist filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val allLabel = stringResource(R.string.hub_filter_all)
            playlists.forEach { pl ->
                FilterChip(
                    selected = selectedPlaylist == pl,
                    onClick = {
                        playSound(AppSoundEffect.CHIP_SELECT)
                        selectedPlaylist = pl
                    },
                    label = { Text("🎶 ${if (pl == ALL_PLAYLIST_KEY) allLabel else pl}", fontFamily = AmorMetaSnasmFont) }
                )
            }
        }

        // Active Karaoke Teleprompter Stage
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text(activeSong.emoji, fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(activeSong.title, style = MaterialTheme.typography.titleMedium, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.ExtraBold)
                            Text(
                                "${activeSong.artist} · ${activeSong.playlist}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = AmorMetaSnasmFont,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Button(
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            isPlayingStage = !isPlayingStage
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("karaoke_play_toggle")
                    ) {
                        Icon(
                            if (isPlayingStage) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = stringResource(if (isPlayingStage) R.string.karaoke_pause_lyrics_desc else R.string.karaoke_start_desc)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(if (isPlayingStage) R.string.karaoke_pause_btn else R.string.karaoke_sing_btn))
                    }
                }

                // Lyric lines
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    activeSong.lyrics.forEachIndexed { idx, line ->
                        val isCurrent = idx == activeLineIndex
                        val bgColor by animateColorAsState(
                            targetValue = if (isCurrent) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)
                            },
                            label = "lyric_highlight"
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playSound(AppSoundEffect.TAP)
                                    activeLineIndex = idx
                                }
                        ) {
                            Text(
                                text = line,
                                style = if (isCurrent) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodySmall,
                                fontFamily = AmorReadableBodyFont,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                if (micNote != null) {
                    Text(micNote!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            playSound(AppSoundEffect.TAP)
                            if (isRecording) {
                                val res = voiceRecorder.stopAndEncodeBase64()
                                isRecording = false
                                if (res != null) {
                                    onSendVoiceClipToChat(res.first, res.second, activeSong.title)
                                    micNote = null
                                } else {
                                    micNote = context.getString(R.string.karaoke_min_1s_msg)
                                }
                            } else {
                                val hasMic = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasMic) {
                                    micNote = null
                                    isRecording = voiceRecorder.startRecording()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("karaoke_record_button")
                    ) {
                        Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(if (isRecording) R.string.karaoke_send_voice_btn else R.string.karaoke_record_duet_btn))
                    }

                    OutlinedButton(
                        onClick = {
                            playSound(AppSoundEffect.MSG_SENT)
                            onInvitePartnerToKaraoke(activeSong.title)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("karaoke_invite_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.karaoke_invite_btn), fontFamily = AmorMetaSnasmFont)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            playSound(AppSoundEffect.OPEN_LINK)
                            openYouTubeMusic(activeSong)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("karaoke_youtube_music_button")
                    ) {
                        Icon(Icons.Default.LibraryMusic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("YouTube Music", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    }

                    Button(
                        onClick = {
                            playSound(AppSoundEffect.OPEN_LINK)
                            openSpotify(activeSong)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFF1DB954),
                            contentColor = androidx.compose.ui.graphics.Color(0xFF061B0D)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("karaoke_spotify_button")
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Spotify", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }

                OutlinedButton(
                    onClick = {
                        playSound(AppSoundEffect.AI_START)
                        onAskAiDuet()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.karaoke_varka_lyrics_btn), fontFamily = AmorMetaSnasmFont)
                }
            }
        }

        // Song list
        Text(
            stringResource(R.string.karaoke_playlist_count_fmt, filteredSongs.size),
            style = MaterialTheme.typography.titleSmall,
            fontFamily = AmorDisplayLetterFont,
            fontWeight = FontWeight.Bold
        )
        filteredSongs.forEach { song ->
            val isCustom = customSongs.any { it.id == song.id }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (activeSong.id == song.id) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        playSound(AppSoundEffect.CHIP_SELECT)
                        activeSong = song
                        activeLineIndex = 0
                        isPlayingStage = false
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(song.title, fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold)
                            Text("${song.artist} · ${song.playlist}", style = MaterialTheme.typography.bodySmall, fontFamily = AmorMetaSnasmFont)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            playSound(AppSoundEffect.OPEN_LINK)
                            openYouTubeMusic(song)
                        }) {
                            Icon(
                                Icons.Default.OpenInNew,
                                contentDescription = stringResource(R.string.karaoke_open_ytm_desc),
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        if (isCustom) {
                            IconButton(onClick = {
                                playSound(AppSoundEffect.TAP)
                                onDeleteSong(song.id)
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.karaoke_delete_song_desc))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var artist by remember { mutableStateOf("") }
        var playlist by remember { mutableStateOf(defaultPlaylistLabel) }
        var youtubeUrl by remember { mutableStateOf("") }
        var spotifyUrl by remember { mutableStateOf("") }
        var lyricsText by remember { mutableStateOf("") }
        val defaultLyricsFallback = stringResource(R.string.karaoke_dialog_default_lyrics)

        AlertDialog(
            onDismissRequest = {
                playSound(AppSoundEffect.TAP)
                showAddDialog = false
            },
            title = { Text(stringResource(R.string.karaoke_add_dialog_title), fontFamily = AmorDisplayLetterFont, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(stringResource(R.string.karaoke_add_song_name_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = artist,
                        onValueChange = { artist = it },
                        label = { Text(stringResource(R.string.karaoke_add_artist_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = playlist,
                        onValueChange = { playlist = it },
                        label = { Text(stringResource(R.string.karaoke_add_playlist_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text(stringResource(R.string.karaoke_add_ytm_label)) },
                        placeholder = { Text("https://music.youtube.com/watch?v=...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = spotifyUrl,
                        onValueChange = { spotifyUrl = it },
                        label = { Text(stringResource(R.string.karaoke_add_spotify_label)) },
                        placeholder = { Text("https://open.spotify.com/track/...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = lyricsText,
                        onValueChange = { lyricsText = it },
                        label = { Text(stringResource(R.string.karaoke_add_lyrics_label)) },
                        placeholder = { Text(stringResource(R.string.karaoke_add_lyrics_placeholder)) },
                        minLines = 3,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            playSound(AppSoundEffect.SUCCESS)
                            val combinedTitle = if (artist.isNotBlank()) "${title.trim()} — ${artist.trim()}" else title.trim()
                            val cleanYt = youtubeUrl.trim()
                            val cleanSp = spotifyUrl.trim()
                            val encodedMedia = when {
                                cleanYt.isNotBlank() && cleanSp.isNotBlank() -> "$cleanYt||$cleanSp"
                                cleanYt.isNotBlank() -> cleanYt
                                cleanSp.isNotBlank() -> cleanSp
                                else -> null
                            }
                            onAddCustomSong(
                                combinedTitle,
                                playlist.trim().ifBlank { defaultPlaylistLabel },
                                lyricsText.ifBlank { defaultLyricsFallback },
                                encodedMedia
                            )
                            showAddDialog = false
                        } else {
                            playSound(AppSoundEffect.ERROR)
                        }
                    }
                ) {
                    Text(stringResource(R.string.common_save))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    playSound(AppSoundEffect.TAP)
                    showAddDialog = false
                }) { Text(stringResource(R.string.common_cancel), fontFamily = AmorMetaSnasmFont) }
            }
        )
    }
}
