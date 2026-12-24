package com.example.amordiario.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.TurnGameSync
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.GameSoundEffect
import com.example.amordiario.util.GameSoundManager

@Composable
private fun TurnStatusHeader(
    title: String,
    statusText: String,
    isMyTurn: Boolean,
    isGameOver: Boolean,
    localMode: Boolean,
    canSync: Boolean,
    onToggleLocal: () -> Unit,
    round: Int,
    myName: String,
    myWins: Int,
    partnerName: String,
    partnerWins: Int,
    draws: Int,
    blockedNotice: String?
) {
    val badgeBg by animateColorAsState(
        targetValue = when {
            isGameOver -> MaterialTheme.colorScheme.tertiaryContainer
            localMode -> MaterialTheme.colorScheme.secondaryContainer
            isMyTurn -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "turn_badge_bg"
    )
    val badgeFg = when {
        isGameOver -> MaterialTheme.colorScheme.onTertiaryContainer
        localMode -> MaterialTheme.colorScheme.onSecondaryContainer
        isMyTurn -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "RONDA $round",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = AmorMetaSnasmFont,
                    letterSpacing = 1.6.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = AmorDisplayLetterFont,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            if (canSync) {
                Surface(
                    shape = amorControlShape(),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Partida sincronizada por turnos",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Por UID",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Turn status strip
        Surface(
            shape = amorSubcardShape(),
            color = badgeBg,
            border = BorderStroke(
                1.dp,
                if (isMyTurn && !isGameOver) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg,
                    modifier = Modifier.weight(1f)
                )
                if (!localMode && !isMyTurn && !isGameOver) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Esperando turno",
                        tint = badgeFg,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Score strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScoreChip(label = myName, value = "$myWins", accent = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            ScoreChip(label = "Empates", value = "$draws", accent = MaterialTheme.colorScheme.outline, modifier = Modifier.weight(0.85f))
            ScoreChip(label = partnerName, value = "$partnerWins", accent = MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f))
        }

        if (!blockedNotice.isNullOrBlank()) {
            Surface(
                shape = amorControlShape(),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = blockedNotice,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ScoreChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = amorControlShape(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}

@Composable
fun SyncedTicTacToeSection(
    myUid: String,
    partnerUid: String,
    myName: String,
    partnerName: String,
    memories: List<CoupleMemoryDoc>,
    soundManager: GameSoundManager,
    onSaveTurnGame: (gameKey: String, title: String, jsonBody: String, emoji: String) -> Unit,
    onCelebrate: () -> Unit
) {
    val canSync = myUid.isNotBlank() && partnerUid.isNotBlank() && myUid != partnerUid
    var blockedNotice by remember { mutableStateOf<String?>(null) }

    val remoteDoc = remember(memories) {
        memories.firstOrNull { it.id == TurnGameSync.docIdFor(TurnGameSync.GAME_TTT) }
    }
    var state by remember(myUid, partnerUid) {
        mutableStateOf(TurnGameSync.TttState.fromJson(remoteDoc?.body, myUid, partnerUid))
    }

    LaunchedEffect(remoteDoc?.body, remoteDoc?.eventTimestamp, myUid, partnerUid) {
        if (remoteDoc != null && canSync) {
            val parsed = TurnGameSync.TttState.fromJson(remoteDoc.body, myUid, partnerUid)
            if (parsed.updatedAtMs >= state.updatedAtMs) {
                state = parsed
                blockedNotice = null
            }
        }
    }

    val (defaultX, defaultO) = remember(myUid, partnerUid) { TurnGameSync.assignRoles(myUid, partnerUid) }
    val xUid = state.xUid.ifBlank { defaultX }
    val oUid = state.oUid.ifBlank { defaultO }
    val isGameOver = state.winnerUid != null
    val isMyTurn = canSync && state.turnUid == myUid && !isGameOver
    val myMark = if (myUid == xUid) "✕" else "○"
    val partnerMark = if (partnerUid == xUid) "✕" else "○"

    fun symbolForUid(uid: String): String = when (uid) {
        xUid -> "❤️"
        oUid -> "💋"
        else -> ""
    }
    fun markForUid(uid: String): String = if (uid == xUid) "✕" else "○"
    fun nameForUid(uid: String): String = if (uid == myUid) myName else partnerName

    fun commitState(next: TurnGameSync.TttState) {
        if (!canSync) return
        state = next
        onSaveTurnGame(TurnGameSync.GAME_TTT, "3 en Raya · R${next.round}", next.toJson(), "⭕")
    }

    val statusText = when {
        !canSync -> "🔒 Vincula a tu pareja para jugar por turnos"
        state.winnerUid == "DRAW" -> "¡Empate! Pide revancha 🤝"
        state.winnerUid != null -> "¡Ganó ${nameForUid(state.winnerUid!!)} (${markForUid(state.winnerUid!!)})!"
        isMyTurn -> "Tu turno ($myMark ${symbolForUid(myUid)}) — toca una casilla"
        else -> "Turno de tu pareja ($partnerMark · $partnerName)"
    }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface),
        border = amorCardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ttt_synced_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TurnStatusHeader(
                title = "3 en Raya por Turnos",
                statusText = statusText,
                isMyTurn = isMyTurn,
                isGameOver = isGameOver,
                localMode = false,
                canSync = canSync,
                onToggleLocal = {},
                round = state.round,
                myName = "$myName ($myMark)",
                myWins = state.wins[myUid] ?: 0,
                partnerName = "$partnerName ($partnerMark)",
                partnerWins = state.wins[partnerUid] ?: 0,
                draws = state.draws,
                blockedNotice = blockedNotice
            )

            // 3x3 board — strictly locked when not current user's turn or missing session/partner UID
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (r in 0..2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (c in 0..2) {
                            val idx = r * 3 + c
                            val cellUid = state.board[idx]
                            val isWinCell = idx in state.winLine
                            val cellEnabled = canSync && !isGameOver && isMyTurn && cellUid.isEmpty()
                            val cellScale by animateFloatAsState(
                                targetValue = if (cellUid.isNotEmpty()) 1f else 0.98f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "ttt_scale_$idx"
                            )
                            Surface(
                                onClick = {
                                    if (!canSync) {
                                        blockedNotice = "Falta la sesión o el vínculo de tu pareja."
                                        soundManager.play(GameSoundEffect.ALERT)
                                        return@Surface
                                    }
                                    if (isGameOver) {
                                        blockedNotice = "Ronda terminada. Pulsa Revancha para jugar otra."
                                        soundManager.play(GameSoundEffect.ALERT)
                                        return@Surface
                                    }
                                    if (state.turnUid != myUid) {
                                        blockedNotice = "Turno de tu pareja ($partnerName)."
                                        soundManager.play(GameSoundEffect.ALERT)
                                        return@Surface
                                    }
                                    if (cellUid.isNotEmpty()) {
                                        soundManager.play(GameSoundEffect.ALERT)
                                        return@Surface
                                    }
                                    blockedNotice = null
                                    val mover = myUid
                                    val nextBoard = state.board.toMutableList().apply { this[idx] = mover }
                                    val (rawWin, winLine) = TurnGameSync.TttState.checkWinner(nextBoard)
                                    val nextWins = state.wins.toMutableMap()
                                    var nextDraws = state.draws
                                    if (rawWin == "DRAW") {
                                        nextDraws += 1
                                        soundManager.play(GameSoundEffect.SUCCESS)
                                    } else if (rawWin != null) {
                                        nextWins[rawWin] = (nextWins[rawWin] ?: 0) + 1
                                        soundManager.play(GameSoundEffect.SUCCESS)
                                        onCelebrate()
                                    } else {
                                        soundManager.play(GameSoundEffect.TAP)
                                    }
                                    val nextTurn = if (mover == xUid) oUid else xUid
                                    commitState(
                                        state.copy(
                                            board = nextBoard,
                                            xUid = xUid,
                                            oUid = oUid,
                                            turnUid = if (rawWin == null) nextTurn else state.turnUid,
                                            lastActorUid = mover,
                                            winnerUid = rawWin,
                                            winLine = winLine,
                                            wins = nextWins,
                                            draws = nextDraws,
                                            updatedAtMs = System.currentTimeMillis()
                                        )
                                    )
                                },
                                enabled = cellEnabled,
                                shape = RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 6.dp,
                                    bottomEnd = 18.dp,
                                    bottomStart = 6.dp
                                ),
                                color = when {
                                    isWinCell -> MaterialTheme.colorScheme.primaryContainer
                                    cellUid.isNotEmpty() -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                                    !cellEnabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)
                                },
                                border = BorderStroke(
                                    width = if (isWinCell) 2.2.dp else 1.dp,
                                    color = if (isWinCell) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = if (cellEnabled) 0.35f else 0.16f)
                                ),
                                modifier = Modifier
                                    .size(86.dp)
                                    .aspectRatio(1f)
                                    .scale(cellScale)
                                    .testTag("ttt_cell_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = when {
                                            cellUid.isEmpty() -> ""
                                            else -> symbolForUid(cellUid)
                                        },
                                        fontSize = 34.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (!canSync) return@Button
                        soundManager.play(GameSoundEffect.CARD_OPEN)
                        blockedNotice = null
                        val nextStarter = if (state.starterUid == xUid) oUid else xUid
                        commitState(
                            state.copy(
                                board = List(9) { "" },
                                xUid = xUid,
                                oUid = oUid,
                                starterUid = nextStarter,
                                turnUid = nextStarter,
                                lastActorUid = myUid,
                                winnerUid = null,
                                winLine = emptyList(),
                                round = state.round + 1,
                                updatedAtMs = System.currentTimeMillis()
                            )
                        )
                    },
                    enabled = canSync,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ttt_rematch_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isGameOver) "Revancha" else "Reiniciar",
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SyncedConnect4Section(
    myUid: String,
    partnerUid: String,
    myName: String,
    partnerName: String,
    memories: List<CoupleMemoryDoc>,
    soundManager: GameSoundManager,
    onSaveTurnGame: (gameKey: String, title: String, jsonBody: String, emoji: String) -> Unit,
    onCelebrate: () -> Unit
) {
    val canSync = myUid.isNotBlank() && partnerUid.isNotBlank() && myUid != partnerUid
    var blockedNotice by remember { mutableStateOf<String?>(null) }

    val remoteDoc = remember(memories) {
        memories.firstOrNull { it.id == TurnGameSync.docIdFor(TurnGameSync.GAME_C4) }
    }
    var state by remember(myUid, partnerUid) {
        mutableStateOf(TurnGameSync.Connect4State.fromJson(remoteDoc?.body, myUid, partnerUid))
    }

    LaunchedEffect(remoteDoc?.body, remoteDoc?.eventTimestamp, myUid, partnerUid) {
        if (remoteDoc != null && canSync) {
            val parsed = TurnGameSync.Connect4State.fromJson(remoteDoc.body, myUid, partnerUid)
            if (parsed.updatedAtMs >= state.updatedAtMs) {
                state = parsed
                blockedNotice = null
            }
        }
    }

    val (defaultP1, defaultP2) = remember(myUid, partnerUid) { TurnGameSync.assignRoles(myUid, partnerUid) }
    val p1Uid = state.p1Uid.ifBlank { defaultP1 }
    val p2Uid = state.p2Uid.ifBlank { defaultP2 }
    val isGameOver = state.winnerUid != null
    val isMyTurn = canSync && state.turnUid == myUid && !isGameOver

    fun colorForUid(uid: String): Color =
        if (uid == p1Uid) Color(0xFFFF4F79) else Color(0xFFFFC845)

    fun emojiForUid(uid: String): String =
        if (uid == p1Uid) "🔴" else "🟡"

    fun nameForUid(uid: String): String = if (uid == myUid) myName else partnerName

    fun commitState(next: TurnGameSync.Connect4State) {
        if (!canSync) return
        state = next
        onSaveTurnGame(TurnGameSync.GAME_C4, "Conecta 4 · R${next.round}", next.toJson(), "🔴")
    }

    val statusText = when {
        !canSync -> "🔒 Vincula a tu pareja para jugar por turnos"
        state.winnerUid == "DRAW" -> "¡Tablero lleno! Empate 🤝"
        state.winnerUid != null -> "¡4 en línea! Ganó ${nameForUid(state.winnerUid!!)} ${emojiForUid(state.winnerUid!!)}"
        isMyTurn -> "Tu turno ${emojiForUid(myUid)} — elige columna"
        else -> "Turno de tu pareja ${emojiForUid(partnerUid)} ($partnerName)"
    }

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface),
        border = amorCardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("c4_synced_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TurnStatusHeader(
                title = "Conecta 4",
                statusText = statusText,
                isMyTurn = isMyTurn,
                isGameOver = isGameOver,
                localMode = false,
                canSync = canSync,
                onToggleLocal = {},
                round = state.round,
                myName = myName,
                myWins = state.wins[myUid] ?: 0,
                partnerName = partnerName,
                partnerWins = state.wins[partnerUid] ?: 0,
                draws = state.draws,
                blockedNotice = blockedNotice
            )

            // Column drop headers — strictly locked when out of turn or unlinked
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (c in 0 until TurnGameSync.Connect4State.COLS) {
                    val full = TurnGameSync.Connect4State.dropRow(state.board, c) < 0
                    val colEnabled = canSync && !isGameOver && isMyTurn && !full
                    Surface(
                        onClick = {
                            if (!canSync) {
                                blockedNotice = "Falta la sesión o el vínculo de tu pareja."
                                soundManager.play(GameSoundEffect.ALERT)
                                return@Surface
                            }
                            if (isGameOver) {
                                blockedNotice = "Partida terminada. Toca Revancha."
                                soundManager.play(GameSoundEffect.ALERT)
                                return@Surface
                            }
                            if (state.turnUid != myUid) {
                                blockedNotice = "Turno de tu pareja ($partnerName)."
                                soundManager.play(GameSoundEffect.ALERT)
                                return@Surface
                            }
                            val targetRow = TurnGameSync.Connect4State.dropRow(state.board, c)
                            if (targetRow < 0) {
                                soundManager.play(GameSoundEffect.ALERT)
                                return@Surface
                            }
                            blockedNotice = null
                            val mover = myUid
                            val dropIdx = targetRow * TurnGameSync.Connect4State.COLS + c
                            val nextBoard = state.board.toMutableList().apply { this[dropIdx] = mover }
                            val (rawWin, winCells) = TurnGameSync.Connect4State.checkWinner(nextBoard)
                            val nextWins = state.wins.toMutableMap()
                            var nextDraws = state.draws
                            if (rawWin == "DRAW") {
                                nextDraws += 1
                                soundManager.play(GameSoundEffect.SUCCESS)
                            } else if (rawWin != null) {
                                nextWins[rawWin] = (nextWins[rawWin] ?: 0) + 1
                                soundManager.play(GameSoundEffect.SUCCESS)
                                onCelebrate()
                            } else {
                                soundManager.play(GameSoundEffect.TAP)
                            }
                            val nextTurn = if (mover == p1Uid) p2Uid else p1Uid
                            commitState(
                                state.copy(
                                    board = nextBoard,
                                    p1Uid = p1Uid,
                                    p2Uid = p2Uid,
                                    turnUid = if (rawWin == null) nextTurn else state.turnUid,
                                    lastActorUid = mover,
                                    winnerUid = rawWin,
                                    winCells = winCells,
                                    wins = nextWins,
                                    draws = nextDraws,
                                    lastDropIdx = dropIdx,
                                    updatedAtMs = System.currentTimeMillis()
                                )
                            )
                        },
                        enabled = colEnabled,
                        shape = RoundedCornerShape(10.dp),
                        color = if (!colEnabled) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("c4_drop_col_$c")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "▼",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!colEnabled) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 6x7 grid frame
            Surface(
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 6.dp,
                    bottomEnd = 18.dp,
                    bottomStart = 6.dp
                ),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (r in 0 until TurnGameSync.Connect4State.ROWS) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (c in 0 until TurnGameSync.Connect4State.COLS) {
                                val idx = r * TurnGameSync.Connect4State.COLS + c
                                val cellUid = state.board[idx]
                                val isWin = idx in state.winCells
                                val isLast = idx == state.lastDropIdx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                cellUid.isEmpty() -> MaterialTheme.colorScheme.background.copy(alpha = 0.82f)
                                                else -> colorForUid(cellUid)
                                            }
                                        )
                                        .border(
                                            width = when {
                                                isWin -> 2.5.dp
                                                isLast -> 2.dp
                                                else -> 1.dp
                                            },
                                            color = when {
                                                isWin -> Color.White
                                                isLast -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                            },
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (!canSync) return@Button
                    soundManager.play(GameSoundEffect.CARD_OPEN)
                    blockedNotice = null
                    val nextStarter = if (state.starterUid == p1Uid) p2Uid else p1Uid
                    commitState(
                        state.copy(
                            board = List(TurnGameSync.Connect4State.ROWS * TurnGameSync.Connect4State.COLS) { "" },
                            p1Uid = p1Uid,
                            p2Uid = p2Uid,
                            starterUid = nextStarter,
                            turnUid = nextStarter,
                            lastActorUid = myUid,
                            winnerUid = null,
                            winCells = emptyList(),
                            lastDropIdx = -1,
                            round = state.round + 1,
                            updatedAtMs = System.currentTimeMillis()
                        )
                    )
                },
                enabled = canSync,
                shape = amorControlShape(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("c4_rematch_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isGameOver) "Revancha" else "Reiniciar",
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SyncedRpsSection(
    myUid: String,
    partnerUid: String,
    myName: String,
    partnerName: String,
    memories: List<CoupleMemoryDoc>,
    soundManager: GameSoundManager,
    onSaveTurnGame: (gameKey: String, title: String, jsonBody: String, emoji: String) -> Unit,
    onCelebrate: () -> Unit
) {
    val canSync = myUid.isNotBlank() && partnerUid.isNotBlank() && myUid != partnerUid
    var blockedNotice by remember { mutableStateOf<String?>(null) }

    val remoteDoc = remember(memories) {
        memories.firstOrNull { it.id == TurnGameSync.docIdFor(TurnGameSync.GAME_RPS) }
    }
    var state by remember(myUid, partnerUid) {
        mutableStateOf(TurnGameSync.RpsState.fromJson(remoteDoc?.body))
    }

    LaunchedEffect(remoteDoc?.body, remoteDoc?.eventTimestamp, myUid, partnerUid) {
        if (remoteDoc != null && canSync) {
            val parsed = TurnGameSync.RpsState.fromJson(remoteDoc.body)
            if (parsed.updatedAtMs >= state.updatedAtMs) {
                state = parsed
                blockedNotice = null
            }
        }
    }

    fun pickEmoji(pick: String?): String = when (pick) {
        "rock" -> "✊"
        "paper" -> "✋"
        "scissors" -> "✌️"
        else -> "❓"
    }

    fun pickLabel(pick: String?): String = when (pick) {
        "rock" -> "Piedra"
        "paper" -> "Papel"
        "scissors" -> "Tijera"
        else -> "—"
    }

    fun commitState(next: TurnGameSync.RpsState) {
        if (!canSync) return
        state = next
        onSaveTurnGame(TurnGameSync.GAME_RPS, "Piedra, Papel o Tijera · R${next.round}", next.toJson(), "✌️")
    }

    val myChoice = state.choices[myUid]
    val partnerChoice = state.choices[partnerUid]
    val isRevealed = state.revealed
    val isMyTurn = canSync && !isRevealed && myChoice == null

    val statusText = when {
        !canSync -> "🔒 Vincula a tu pareja para jugar en tiempo real"
        isRevealed && state.lastRoundWinnerUid == "DRAW" -> "¡Empate en ronda ${state.round}! 🤝"
        isRevealed && state.lastRoundWinnerUid != null -> {
            val wName = if (state.lastRoundWinnerUid == myUid) myName else partnerName
            "¡Ganó $wName! 🏆"
        }
        myChoice == null -> "Tu turno — elige en secreto"
        partnerChoice == null -> "Elección guardada 🔒 Turno de tu pareja ($partnerName)"
        else -> "Revelando..."
    }

    val options = listOf(
        Triple("rock", "✊", "Piedra"),
        Triple("paper", "✋", "Papel"),
        Triple("scissors", "✌️", "Tijera")
    )

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface),
        border = amorCardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rps_synced_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TurnStatusHeader(
                title = "Piedra, Papel o Tijera",
                statusText = statusText,
                isMyTurn = isMyTurn,
                isGameOver = isRevealed,
                localMode = false,
                canSync = canSync,
                onToggleLocal = {},
                round = state.round,
                myName = myName,
                myWins = state.wins[myUid] ?: 0,
                partnerName = partnerName,
                partnerWins = state.wins[partnerUid] ?: 0,
                draws = state.draws,
                blockedNotice = blockedNotice
            )

            // Dual secret/reveal slots
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val showMine = isRevealed || myChoice != null
                val showPartner = isRevealed
                RpsSlotCard(
                    playerName = myName,
                    emoji = when {
                        showMine -> pickEmoji(if (isRevealed) state.lastPicks[myUid] else myChoice)
                        else -> "❔"
                    },
                    subtitle = when {
                        isRevealed -> pickLabel(state.lastPicks[myUid])
                        myChoice != null -> "Bloqueado"
                        else -> "Eligiendo..."
                    },
                    highlighted = isRevealed && state.lastRoundWinnerUid == myUid,
                    modifier = Modifier.weight(1f)
                )
                RpsSlotCard(
                    playerName = partnerName,
                    emoji = when {
                        showPartner -> pickEmoji(state.lastPicks[partnerUid])
                        partnerChoice != null -> "🔒"
                        else -> "❔"
                    },
                    subtitle = when {
                        isRevealed -> pickLabel(state.lastPicks[partnerUid])
                        partnerChoice != null -> "Listo"
                        else -> "Esperando..."
                    },
                    highlighted = isRevealed && state.lastRoundWinnerUid == partnerUid,
                    modifier = Modifier.weight(1f)
                )
            }

            // Pick buttons — strictly locked until partner reveals or user hasn't picked
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (key, emoji, label) ->
                    val enabled = canSync && !isRevealed && myChoice == null
                    Surface(
                        onClick = {
                            if (!canSync) {
                                blockedNotice = "Falta la sesión o el vínculo de tu pareja."
                                soundManager.play(GameSoundEffect.ALERT)
                                return@Surface
                            }
                            if (isRevealed) {
                                blockedNotice = "Pulsa Revancha para jugar de nuevo."
                                soundManager.play(GameSoundEffect.ALERT)
                                return@Surface
                            }
                            if (state.choices[myUid] != null) {
                                blockedNotice = "Ya elegiste en esta ronda. Esperando a $partnerName."
                                soundManager.play(GameSoundEffect.ALERT)
                                return@Surface
                            }
                            blockedNotice = null
                            val nextChoices = state.choices.toMutableMap().apply { put(myUid, key) }
                            val p1Pick = nextChoices[myUid]
                            val p2Pick = nextChoices[partnerUid]
                            if (p1Pick != null && p2Pick != null) {
                                val winner = TurnGameSync.RpsState.resolve(myUid, p1Pick, partnerUid, p2Pick)
                                val nextWins = state.wins.toMutableMap()
                                var nextDraws = state.draws
                                if (winner == "DRAW") {
                                    nextDraws += 1
                                    soundManager.play(GameSoundEffect.SUCCESS)
                                } else {
                                    nextWins[winner] = (nextWins[winner] ?: 0) + 1
                                    soundManager.play(GameSoundEffect.SUCCESS)
                                    onCelebrate()
                                }
                                commitState(
                                    state.copy(
                                        choices = emptyMap(),
                                        lastPicks = mapOf(myUid to p1Pick, partnerUid to p2Pick),
                                        lastRoundWinnerUid = winner,
                                        lastActorUid = myUid,
                                        wins = nextWins,
                                        draws = nextDraws,
                                        revealed = true,
                                        updatedAtMs = System.currentTimeMillis()
                                    )
                                )
                            } else {
                                soundManager.play(GameSoundEffect.CHIP_SELECT)
                                commitState(
                                    state.copy(
                                        choices = nextChoices,
                                        lastActorUid = myUid,
                                        revealed = false,
                                        updatedAtMs = System.currentTimeMillis()
                                    )
                                )
                            }
                        },
                        enabled = enabled,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 6.dp,
                            bottomEnd = 16.dp,
                            bottomStart = 6.dp
                        ),
                        color = if (enabled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f),
                        border = BorderStroke(
                            1.dp,
                            if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 76.dp)
                            .testTag("rps_pick_$key")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(emoji, fontSize = 26.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = AmorMetaSnasmFont,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (isRevealed) {
                Button(
                    onClick = {
                        if (!canSync) return@Button
                        soundManager.play(GameSoundEffect.CARD_OPEN)
                        blockedNotice = null
                        commitState(
                            state.copy(
                                round = state.round + 1,
                                choices = emptyMap(),
                                lastActorUid = myUid,
                                revealed = false,
                                updatedAtMs = System.currentTimeMillis()
                            )
                        )
                    },
                    enabled = canSync,
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("rps_rematch_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Revancha", fontFamily = AmorMetaSnasmFont, fontWeight = FontWeight.Bold)
                }
            } else if (state.choices.isNotEmpty() && canSync) {
                OutlinedButton(
                    onClick = {
                        soundManager.play(GameSoundEffect.TAP)
                        blockedNotice = null
                        commitState(
                            state.copy(
                                choices = emptyMap(),
                                lastActorUid = myUid,
                                revealed = false,
                                updatedAtMs = System.currentTimeMillis()
                            )
                        )
                    },
                    shape = amorControlShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Reiniciar ronda", fontFamily = AmorMetaSnasmFont)
                }
            }
        }
    }
}

@Composable
private fun RpsSlotCard(
    playerName: String,
    emoji: String,
    subtitle: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = amorSubcardShape(),
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            width = if (highlighted) 2.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = playerName,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(emoji, fontSize = 36.sp)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
