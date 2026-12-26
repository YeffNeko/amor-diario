package com.example.amordiario.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amordiario.R
import com.example.amordiario.data.CoupleMemoryDoc
import com.example.amordiario.data.TurnGameSync
import com.example.amordiario.data.WeeklyGameLogic
import com.example.amordiario.ui.theme.AmorDisplayLetterFont
import com.example.amordiario.ui.theme.AmorMetaSnasmFont
import com.example.amordiario.util.GameSoundEffect
import com.example.amordiario.util.GameSoundManager
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private enum class CrystalKind(val points: Int) {
    HEART_CRYSTAL(1),
    GOLD_STAR(3),
    SHADOW_CUBE(-1)
}

private data class Crystal3D(
    val id: Int,
    var x: Float,
    var y: Float,
    var z: Float,
    var vz: Float,
    var rotY: Float,
    var rotX: Float,
    val vRot: Float,
    val kind: CrystalKind
)

private data class Spark3D(
    var x: Float,
    var y: Float,
    var z: Float,
    val vx: Float,
    val vy: Float,
    val vz: Float,
    var life: Float,
    val color: Color
)

private data class ProjectedCrystal(
    val crystal: Crystal3D,
    val screenX: Float,
    val screenY: Float,
    val radiusPx: Float
)

@Composable
fun Couple3DGameSection(
    myUid: String,
    partnerUid: String,
    myName: String,
    partnerName: String,
    memories: List<CoupleMemoryDoc>,
    localWeeklyScores: Pair<Int, Int>,
    soundManager: GameSoundManager,
    onAddWeeklyPoints: (forMe: Boolean, pointsDelta: Int, currentDisplayedScore: Int) -> Unit,
    onCelebrate: () -> Unit,
    onSaveTurnGame: (gameKey: String, title: String, jsonBody: String, emoji: String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val weekKey = remember { WeeklyGameLogic.currentWeekKey() }
    val scoreboard = remember(memories, weekKey, myUid, partnerUid, myName, partnerName, localWeeklyScores) {
        WeeklyGameLogic.extractScoreboard(
            memories = memories,
            weekKey = weekKey,
            myUid = myUid,
            partnerUid = partnerUid,
            myName = myName,
            partnerName = partnerName,
            localMyScoreOverride = localWeeklyScores.first,
            localPartnerScoreOverride = localWeeklyScores.second
        )
    }

    val canSync = myUid.isNotBlank() && partnerUid.isNotBlank()
    val remoteTurnDoc = remember(memories) {
        memories.firstOrNull { it.id == TurnGameSync.docIdFor(TurnGameSync.GAME_ARENA3D) }
    }
    var turnState by remember(myUid, partnerUid) {
        mutableStateOf(TurnGameSync.Arena3dTurnState.fromJson(remoteTurnDoc?.body, myUid, partnerUid))
    }
    LaunchedEffect(remoteTurnDoc?.body, remoteTurnDoc?.eventTimestamp, myUid, partnerUid) {
        val parsed = TurnGameSync.Arena3dTurnState.fromJson(remoteTurnDoc?.body, myUid, partnerUid)
        if (parsed.updatedAtMs >= turnState.updatedAtMs) {
            turnState = parsed
        }
    }
    val activeTurnUid = turnState.turnUid.ifBlank { TurnGameSync.assignRoles(myUid, partnerUid).first }
    val isMyTurn = canSync && activeTurnUid == myUid
    var isRoundRunning by remember { mutableStateOf(false) }
    var roundTimeRemainingSec by remember { mutableFloatStateOf(25f) }
    var roundPoints by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var cameraYaw by remember { mutableFloatStateOf(0f) }
    var cameraPitch by remember { mutableFloatStateOf(0f) }
    var arenaPulse by remember { mutableFloatStateOf(0f) }
    var nextId by remember { mutableIntStateOf(1) }

    val crystals = remember { mutableStateListOf<Crystal3D>() }
    val sparks = remember { mutableStateListOf<Spark3D>() }
    val projectedCache = remember { mutableListOf<ProjectedCrystal>() }

    fun spawnCrystal(initialZ: Float = 3.1f) {
        val roll = Random.nextFloat()
        val kind = when {
            roll < 0.22f -> CrystalKind.GOLD_STAR
            roll < 0.36f -> CrystalKind.SHADOW_CUBE
            else -> CrystalKind.HEART_CRYSTAL
        }
        crystals.add(
            Crystal3D(
                id = nextId++,
                x = Random.nextFloat() * 1.9f - 0.95f,
                y = Random.nextFloat() * 1.3f - 0.65f,
                z = initialZ,
                vz = 0.72f + Random.nextFloat() * 0.45f,
                rotY = Random.nextFloat() * (2f * PI.toFloat()),
                rotX = Random.nextFloat() * (2f * PI.toFloat()),
                vRot = 1.4f + Random.nextFloat() * 1.8f,
                kind = kind
            )
        )
    }

    fun startNewRound() {
        if (!canSync || !isMyTurn) {
            soundManager.play(GameSoundEffect.ALERT)
            return
        }
        soundManager.play(GameSoundEffect.CARD_OPEN)
        crystals.clear()
        sparks.clear()
        roundPoints = 0
        comboCount = 0
        roundTimeRemainingSec = 25f
        repeat(5) { idx ->
            spawnCrystal(initialZ = 1.4f + idx * 0.42f)
        }
        isRoundRunning = true
    }

    LaunchedEffect(Unit) {
        if (crystals.isEmpty()) {
            repeat(5) { idx -> spawnCrystal(initialZ = 1.3f + idx * 0.4f) }
        }
        var lastNanos = 0L
        var spawnTimer = 0f
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f
                else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = frameNanos

                arenaPulse = (arenaPulse + dt * 2.2f) % (2f * PI.toFloat())
                // Gently relax camera tilt back toward center when idle
                cameraYaw *= (1f - dt * 1.2f).coerceIn(0f, 1f)
                cameraPitch *= (1f - dt * 1.2f).coerceIn(0f, 1f)

                if (isRoundRunning) {
                    roundTimeRemainingSec = (roundTimeRemainingSec - dt).coerceAtLeast(0f)
                    if (roundTimeRemainingSec <= 0f) {
                        isRoundRunning = false
                        soundManager.play(GameSoundEffect.SUCCESS)
                        onCelebrate()
                        if (canSync && isMyTurn) {
                            val next = turnState.copy(
                                round = turnState.round + 1,
                                turnUid = partnerUid,
                                lastActorUid = myUid,
                                lastRoundScore = roundPoints,
                                updatedAtMs = System.currentTimeMillis()
                            )
                            turnState = next
                            onSaveTurnGame(
                                TurnGameSync.GAME_ARENA3D,
                                "Arena 3D · R${next.round}",
                                next.toJson(),
                                "✨"
                            )
                        }
                    }
                    spawnTimer += dt
                    if (spawnTimer >= 0.68f && crystals.size < 8) {
                        spawnTimer = 0f
                        spawnCrystal()
                    }
                }

                val speedFactor = if (isRoundRunning) 1f else 0.35f
                val iter = crystals.listIterator()
                while (iter.hasNext()) {
                    val c = iter.next()
                    c.z -= c.vz * dt * speedFactor
                    c.rotY += c.vRot * dt
                    c.rotX += c.vRot * 0.65f * dt
                    if (c.z <= 0.35f) {
                        c.z = 3.2f
                        c.x = Random.nextFloat() * 1.9f - 0.95f
                        c.y = Random.nextFloat() * 1.3f - 0.65f
                    }
                }

                val sparkIter = sparks.listIterator()
                while (sparkIter.hasNext()) {
                    val s = sparkIter.next()
                    s.x += s.vx * dt
                    s.y += s.vy * dt
                    s.z += s.vz * dt
                    s.life -= dt * 1.9f
                    if (s.life <= 0f) {
                        sparkIter.remove()
                    }
                }
            }
        }
    }

    val isPokedex = isPokedexTheme()
    val isPipBoy = isPipBoyTerminalTheme()
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val heartColor = if (isPipBoy) Color(0xFF4AF626) else if (isPokedex) Color(0xFFFF3B4E) else primaryColor
    val goldColor = if (isPipBoy) Color(0xFFB7FF6B) else Color(0xFFFFD447)
    val shadowColor = if (isPokedex) Color(0xFF00E5FF) else Color(0xFF4F5D75)

    Card(
        shape = amorCardShape(),
        colors = amorCardColors(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
        border = amorCardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("couple_3d_game_card")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.game3d_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = AmorDisplayLetterFont,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = stringResource(R.string.game3d_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = amorControlShape(),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = stringResource(R.string.weekly_label_this_week),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Weekly Scoreboard (Both Partners, resets every Monday)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WeeklyScorePill(
                    name = scoreboard.myName,
                    score = scoreboard.myScore,
                    highlighted = isMyTurn,
                    onClick = {},
                    modifier = Modifier
                        .weight(1f)
                        .testTag("game3d_score_mine")
                )
                WeeklyScorePill(
                    name = scoreboard.partnerName,
                    score = scoreboard.partnerScore,
                    highlighted = canSync && !isMyTurn,
                    onClick = {},
                    modifier = Modifier
                        .weight(1f)
                        .testTag("game3d_score_partner")
                )
            }

            Text(
                text = stringResource(R.string.game3d_weekly_reset_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Active synced turn status + round progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = amorControlShape(),
                    color = if (isMyTurn) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.82f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isMyTurn) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        }
                    )
                ) {
                    Text(
                        text = when {
                            !canSync -> stringResource(R.string.turn_link_required)
                            isMyTurn -> stringResource(R.string.game3d_turn_mine_label, scoreboard.myName)
                            else -> stringResource(R.string.turn_waiting_partner_fmt, scoreboard.partnerName)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold,
                        color = if (isMyTurn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = if (isRoundRunning) {
                        stringResource(
                            R.string.game3d_round_hud,
                            roundPoints,
                            max(0, roundTimeRemainingSec.toInt()),
                            comboCount
                        )
                    } else {
                        stringResource(R.string.game3d_last_round_hud, roundPoints)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = AmorMetaSnasmFont,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (isRoundRunning) {
                LinearProgressIndicator(
                    progress = { (roundTimeRemainingSec / 25f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            // 3D Perspective Arena Canvas
            val arenaBg = remember(isPokedex, isPipBoy, primaryColor, secondaryColor) {
                Brush.radialGradient(
                    colors = when {
                        isPipBoy -> listOf(Color(0xFF0E2912), Color(0xFF040D06))
                        isPokedex -> listOf(Color(0xFF1A253B), Color(0xFF0B101B))
                        else -> listOf(
                            primaryColor.copy(alpha = 0.24f),
                            secondaryColor.copy(alpha = 0.14f),
                            Color(0xFF141126)
                        )
                    }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
                    .clip(amorSubcardShape())
                    .background(arenaBg)
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isPokedex) Color(0xFF00E5FF).copy(alpha = 0.55f)
                            else primaryColor.copy(alpha = 0.36f)
                        ),
                        amorSubcardShape()
                    )
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            cameraYaw = (cameraYaw + dragAmount.x * 0.0028f).coerceIn(-0.6f, 0.6f)
                            cameraPitch = (cameraPitch + dragAmount.y * 0.0028f).coerceIn(-0.45f, 0.45f)
                        }
                    }
                    .pointerInput(isRoundRunning, isMyTurn, canSync, scoreboard.myScore) {
                        detectTapGestures { tapOffset ->
                            if (!canSync || !isMyTurn) {
                                soundManager.play(GameSoundEffect.ALERT)
                                return@detectTapGestures
                            }
                            if (!isRoundRunning) {
                                startNewRound()
                                return@detectTapGestures
                            }
                            val hit = projectedCache
                                .sortedBy { it.crystal.z }
                                .firstOrNull { item ->
                                    val dx = tapOffset.x - item.screenX
                                    val dy = tapOffset.y - item.screenY
                                    (dx * dx + dy * dy) <= (item.radiusPx * 1.45f) * (item.radiusPx * 1.45f)
                                }
                            if (hit != null) {
                                val c = hit.crystal
                                val delta = c.kind.points
                                if (delta > 0) {
                                    comboCount += 1
                                    val bonus = if (comboCount >= 4) 1 else 0
                                    val totalGain = delta + bonus
                                    roundPoints += totalGain
                                    onAddWeeklyPoints(true, totalGain, scoreboard.myScore)
                                    soundManager.play(
                                        if (c.kind == CrystalKind.GOLD_STAR) GameSoundEffect.SUCCESS
                                        else GameSoundEffect.HEARTBEAT
                                    )
                                    if (comboCount % 5 == 0) onCelebrate()
                                } else {
                                    comboCount = 0
                                    roundPoints = max(0, roundPoints + delta)
                                    soundManager.play(GameSoundEffect.ALERT)
                                }

                                val burstColor = when (c.kind) {
                                    CrystalKind.HEART_CRYSTAL -> heartColor
                                    CrystalKind.GOLD_STAR -> goldColor
                                    CrystalKind.SHADOW_CUBE -> shadowColor
                                }
                                repeat(10) {
                                    sparks.add(
                                        Spark3D(
                                            x = c.x,
                                            y = c.y,
                                            z = c.z,
                                            vx = Random.nextFloat() * 1.6f - 0.8f,
                                            vy = Random.nextFloat() * 1.6f - 0.8f,
                                            vz = Random.nextFloat() * 0.6f - 0.3f,
                                            life = 1f,
                                            color = burstColor
                                        )
                                    )
                                }
                                crystals.remove(c)
                                spawnCrystal()
                            } else {
                                soundManager.play(GameSoundEffect.TAP)
                            }
                        }
                    }
                    .testTag("game3d_canvas_arena")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val fov = minOf(size.width, size.height) * 0.82f
                    val camDist = 1.2f

                    // 3D perspective depth tunnel rings
                    val gridColor = if (isPokedex) Color(0xFF00E5FF) else primaryColor
                    for (depthIdx in 1..5) {
                        val ringZ = depthIdx * 0.65f + (arenaPulse * 0.08f) % 0.65f
                        val scale = fov / (ringZ + camDist)
                        val halfW = 1.15f * scale
                        val halfH = 0.78f * scale
                        val shiftX = -cameraYaw * ringZ * 42f
                        val shiftY = -cameraPitch * ringZ * 32f
                        val left = cx + shiftX - halfW
                        val right = cx + shiftX + halfW
                        val top = cy + shiftY - halfH
                        val bottom = cy + shiftY + halfH
                        val alpha = (0.30f - depthIdx * 0.045f).coerceAtLeast(0.05f)
                        drawLine(gridColor.copy(alpha = alpha), Offset(left, top), Offset(right, top), strokeWidth = 1.4f)
                        drawLine(gridColor.copy(alpha = alpha), Offset(right, top), Offset(right, bottom), strokeWidth = 1.4f)
                        drawLine(gridColor.copy(alpha = alpha), Offset(right, bottom), Offset(left, bottom), strokeWidth = 1.4f)
                        drawLine(gridColor.copy(alpha = alpha), Offset(left, bottom), Offset(left, top), strokeWidth = 1.4f)
                    }

                    // Sort far-to-near (Painter's algorithm)
                    projectedCache.clear()
                    val sorted = crystals.sortedByDescending { it.z }
                    sorted.forEach { c ->
                        val depth = (c.z + camDist).coerceAtLeast(0.4f)
                        val scale = fov / depth
                        val px = cx + (c.x - cameraYaw * c.z * 0.45f) * scale
                        val py = cy + (c.y - cameraPitch * c.z * 0.45f) * scale
                        val rad = (0.20f * scale).coerceIn(14f, 68f)
                        projectedCache.add(ProjectedCrystal(c, px, py, rad))

                        val baseColor = when (c.kind) {
                            CrystalKind.HEART_CRYSTAL -> heartColor
                            CrystalKind.GOLD_STAR -> goldColor
                            CrystalKind.SHADOW_CUBE -> shadowColor
                        }
                        val depthFade = (1.15f - c.z * 0.25f).coerceIn(0.35f, 1f)

                        // Real 3D rotated & depth-sorted meshes matching label & theme
                        val cosY = cos(c.rotY)
                        val sinY = sin(c.rotY)
                        val cosX = cos(c.rotX * 0.45f)
                        val sinX = sin(c.rotX * 0.45f)

                        fun project3d(vx: Float, vy: Float, vz: Float): Triple<Float, Float, Float> {
                            val rx = vx * cosY - vz * sinY
                            val rz1 = vx * sinY + vz * cosY
                            val ry = vy * cosX - rz1 * sinX
                            val rz = vy * sinX + rz1 * cosX
                            val pScale = 1f / (1f + rz * 0.24f)
                            return Triple(px + rx * rad * pScale, py + ry * rad * pScale, rz)
                        }

                        // Soft radial aura behind mesh
                        drawCircle(
                            color = baseColor.copy(alpha = 0.22f * depthFade),
                            radius = rad * 1.38f,
                            center = Offset(px, py)
                        )

                        when (c.kind) {
                            CrystalKind.HEART_CRYSTAL -> {
                                // Volumetric 3D parametric heart with front/back domes + side bevel ribbon
                                val segments = 20
                                val frontRim = Array(segments) { i ->
                                    val t = (i.toFloat() / segments) * (2f * PI.toFloat())
                                    val hx = 16f * sin(t) * sin(t) * sin(t) / 16f
                                    val hy = -(13f * cos(t) - 5f * cos(2f * t) - 2f * cos(3f * t) - cos(4f * t)) / 16f
                                    project3d(hx * 1.04f, hy * 1.04f, 0.24f)
                                }
                                val backRim = Array(segments) { i ->
                                    val t = (i.toFloat() / segments) * (2f * PI.toFloat())
                                    val hx = 16f * sin(t) * sin(t) * sin(t) / 16f
                                    val hy = -(13f * cos(t) - 5f * cos(2f * t) - 2f * cos(3f * t) - cos(4f * t)) / 16f
                                    project3d(hx * 1.04f, hy * 1.04f, -0.24f)
                                }
                                val frontCenter = project3d(0f, 0.05f, 0.56f)
                                val backCenter = project3d(0f, 0.05f, -0.56f)

                                data class TriFace(val p1: Triple<Float, Float, Float>, val p2: Triple<Float, Float, Float>, val p3: Triple<Float, Float, Float>, val shade: Float)
                                val triList = ArrayList<TriFace>(segments * 4)
                                for (i in 0 until segments) {
                                    val ni = (i + 1) % segments
                                    val sideShade = 0.52f + 0.24f * cos(c.rotY + i * 0.35f)
                                    triList.add(TriFace(frontRim[i], frontRim[ni], backRim[ni], sideShade))
                                    triList.add(TriFace(frontRim[i], backRim[ni], backRim[i], sideShade * 0.92f))
                                    val fShade = 0.78f + 0.22f * sin(c.rotY + i * 0.3f)
                                    val bShade = 0.48f + 0.20f * sin(c.rotY + i * 0.3f + 1.5f)
                                    triList.add(TriFace(frontCenter, frontRim[i], frontRim[ni], fShade))
                                    triList.add(TriFace(backCenter, backRim[ni], backRim[i], bShade))
                                }
                                triList.sortByDescending { (it.p1.third + it.p2.third + it.p3.third) / 3f }
                                triList.forEach { f ->
                                    val path = Path().apply {
                                        moveTo(f.p1.first, f.p1.second)
                                        lineTo(f.p2.first, f.p2.second)
                                        lineTo(f.p3.first, f.p3.second)
                                        close()
                                    }
                                    drawPath(path = path, color = baseColor.copy(alpha = (f.shade * depthFade).coerceIn(0.28f, 0.98f)))
                                }
                                // Crisp outer rim line of facing dome
                                val facingRim = if (cosY >= 0f) frontRim else backRim
                                val rimPath = Path().apply {
                                    moveTo(facingRim[0].first, facingRim[0].second)
                                    for (i in 1 until segments) lineTo(facingRim[i].first, facingRim[i].second)
                                    close()
                                }
                                drawPath(
                                    path = rimPath,
                                    color = Color.White.copy(alpha = 0.55f * depthFade),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = max(1.2f, rad * 0.055f))
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.50f * depthFade),
                                    radius = rad * 0.16f,
                                    center = Offset(px - rad * 0.24f, py - rad * 0.22f)
                                )
                            }

                            CrystalKind.GOLD_STAR -> {
                                // Real 3D 5-pointed star bipyramid (20 depth-sorted shaded triangles)
                                val ptsCount = 10
                                val ring = Array(ptsCount) { i ->
                                    val angle = -PI.toFloat() / 2f + i * (PI.toFloat() / 5f)
                                    val rDist = if (i % 2 == 0) 1.12f else 0.48f
                                    project3d(cos(angle) * rDist, sin(angle) * rDist, 0f)
                                }
                                val frontApex = project3d(0f, 0f, 0.48f)
                                val backApex = project3d(0f, 0f, -0.48f)
                                data class StarFace(val a: Triple<Float, Float, Float>, val b: Triple<Float, Float, Float>, val d: Triple<Float, Float, Float>, val shade: Float)
                                val faces = ArrayList<StarFace>(20)
                                for (i in 0 until ptsCount) {
                                    val ni = (i + 1) % ptsCount
                                    val sF = if (i % 2 == 0) 1.0f else 0.78f
                                    val sB = if (i % 2 == 0) 0.62f else 0.46f
                                    faces.add(StarFace(frontApex, ring[i], ring[ni], sF))
                                    faces.add(StarFace(backApex, ring[ni], ring[i], sB))
                                }
                                faces.sortByDescending { (it.a.third + it.b.third + it.d.third) / 3f }
                                faces.forEach { f ->
                                    val path = Path().apply {
                                        moveTo(f.a.first, f.a.second)
                                        lineTo(f.b.first, f.b.second)
                                        lineTo(f.d.first, f.d.second)
                                        close()
                                    }
                                    drawPath(path = path, color = baseColor.copy(alpha = (f.shade * depthFade).coerceIn(0.32f, 1f)))
                                    drawPath(
                                        path = path,
                                        color = Color.White.copy(alpha = 0.36f * depthFade),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = max(0.8f, rad * 0.035f))
                                    )
                                }
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.65f * depthFade),
                                    radius = rad * 0.14f,
                                    center = Offset(frontApex.first, frontApex.second)
                                )
                            }

                            CrystalKind.SHADOW_CUBE -> {
                                // Real 3D rotated cube (8 vertices, 6 lit faces, painter Z-sort)
                                val s = 0.68f
                                val cubeVerts = arrayOf(
                                    project3d(-s, -s, -s), project3d(s, -s, -s),
                                    project3d(s, s, -s), project3d(-s, s, -s),
                                    project3d(-s, -s, s), project3d(s, -s, s),
                                    project3d(s, s, s), project3d(-s, s, s)
                                )
                                val quads = listOf(
                                    listOf(0, 1, 2, 3) to 0.56f,
                                    listOf(4, 5, 6, 7) to 0.92f,
                                    listOf(0, 1, 5, 4) to 0.78f,
                                    listOf(2, 3, 7, 6) to 0.48f,
                                    listOf(1, 2, 6, 5) to 0.70f,
                                    listOf(0, 3, 7, 4) to 0.62f
                                )
                                quads.sortedByDescending { (idx, _) -> idx.map { cubeVerts[it].third }.average() }
                                    .forEach { (idx, shade) ->
                                        val path = Path().apply {
                                            moveTo(cubeVerts[idx[0]].first, cubeVerts[idx[0]].second)
                                            lineTo(cubeVerts[idx[1]].first, cubeVerts[idx[1]].second)
                                            lineTo(cubeVerts[idx[2]].first, cubeVerts[idx[2]].second)
                                            lineTo(cubeVerts[idx[3]].first, cubeVerts[idx[3]].second)
                                            close()
                                        }
                                        drawPath(path = path, color = baseColor.copy(alpha = (shade * depthFade).coerceIn(0.38f, 0.96f)))
                                        drawPath(
                                            path = path,
                                            color = Color.White.copy(alpha = 0.34f * depthFade),
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = max(1f, rad * 0.045f))
                                        )
                                    }
                                // Subtle warning X on center
                                val xr = rad * 0.24f
                                drawLine(Color.White.copy(alpha = 0.72f * depthFade), Offset(px - xr, py - xr), Offset(px + xr, py + xr), strokeWidth = max(1.6f, rad * 0.08f))
                                drawLine(Color.White.copy(alpha = 0.72f * depthFade), Offset(px + xr, py - xr), Offset(px - xr, py + xr), strokeWidth = max(1.6f, rad * 0.08f))
                            }
                        }
                    }

                    // 3D particle sparks
                    sparks.forEach { s ->
                        val depth = (s.z + camDist).coerceAtLeast(0.4f)
                        val scale = fov / depth
                        val sx = cx + (s.x - cameraYaw * s.z * 0.45f) * scale
                        val sy = cy + (s.y - cameraPitch * s.z * 0.45f) * scale
                        drawCircle(
                            color = s.color.copy(alpha = s.life.coerceIn(0f, 1f)),
                            radius = (7f * s.life).coerceAtLeast(2f),
                            center = Offset(sx, sy)
                        )
                    }
                }

                if (!isRoundRunning) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xCC0D111C),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite }
                    ) {
                        Text(
                            text = when {
                                !canSync -> stringResource(R.string.turn_link_required)
                                !isMyTurn -> stringResource(R.string.turn_waiting_partner_fmt, scoreboard.partnerName)
                                else -> stringResource(R.string.game3d_tap_to_start)
                            },
                            color = Color.White,
                            fontFamily = AmorMetaSnasmFont,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { startNewRound() },
                    enabled = isMyTurn,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("game3d_start_button"),
                    shape = amorControlShape()
                ) {
                    Icon(
                        imageVector = if (isRoundRunning) Icons.Default.Refresh else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (isRoundRunning) R.string.game3d_restart_btn else R.string.game3d_play_btn
                        ),
                        fontFamily = AmorMetaSnasmFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyScorePill(
    name: String,
    score: Int,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = amorControlShape(),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            }
        ),
        tonalElevation = if (highlighted) 1.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.game3d_pts_fmt, score),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = AmorMetaSnasmFont,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 18.sp
            )
        }
    }
}
