package com.example.amordiario.data

import org.json.JSONArray
import org.json.JSONObject

object TurnGameSync {
    const val CATEGORY_PREFIX = "turngame_"
    const val GAME_TTT = "ttt"
    const val GAME_C4 = "c4"
    const val GAME_RPS = "rps"
    const val GAME_KISS = "kiss"
    const val GAME_QUIZ = "quiz"
    const val GAME_ARENA3D = "arena3d"

    fun docIdFor(gameKey: String): String = "turngame_$gameKey"
    fun categoryFor(gameKey: String): String = "$CATEGORY_PREFIX$gameKey"

    fun isTurnGameMemory(memory: CoupleMemoryDoc): Boolean =
        memory.category?.startsWith(CATEGORY_PREFIX) == true

    /**
     * Deterministically assigns player roles (slot A / X and slot B / O) from the two real UIDs
     * so both devices agree on the exact same role mapping without any editable local selector.
     */
    fun assignRoles(myUid: String, partnerUid: String): Pair<String, String> {
        val a = myUid.trim()
        val b = partnerUid.trim()
        if (a.isBlank() || b.isBlank()) return a to b
        return if (a <= b) a to b else b to a
    }

    data class TttState(
        val board: List<String> = List(9) { "" },
        val starterUid: String = "",
        val turnUid: String = "",
        val lastActorUid: String = "",
        val winnerUid: String? = null, // uid or "DRAW"
        val winLine: List<Int> = emptyList(),
        val xUid: String = "",
        val oUid: String = "",
        val wins: Map<String, Int> = emptyMap(),
        val draws: Int = 0,
        val round: Int = 1,
        val updatedAtMs: Long = 0L
    ) {
        fun toJson(): String {
            val obj = JSONObject()
            obj.put("board", JSONArray(board))
            obj.put("starterUid", starterUid)
            obj.put("turnUid", turnUid)
            obj.put("currentTurnUid", turnUid)
            obj.put("actorUid", lastActorUid)
            obj.put("lastActorUid", lastActorUid)
            obj.put("winnerUid", winnerUid ?: JSONObject.NULL)
            obj.put("winLine", JSONArray(winLine))
            obj.put("xUid", xUid)
            obj.put("oUid", oUid)
            val winsObj = JSONObject()
            wins.forEach { (k, v) -> winsObj.put(k, v) }
            obj.put("wins", winsObj)
            obj.put("draws", draws)
            obj.put("round", round)
            obj.put("updatedAtMs", updatedAtMs)
            return obj.toString()
        }

        companion object {
            private val WIN_LINES = listOf(
                listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
                listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
                listOf(0, 4, 8), listOf(2, 4, 6)
            )

            fun checkWinner(board: List<String>): Pair<String?, List<Int>> {
                for (line in WIN_LINES) {
                    val a = board[line[0]]
                    if (a.isNotEmpty() && a == board[line[1]] && a == board[line[2]]) {
                        return a to line
                    }
                }
                return if (board.none { it.isEmpty() }) "DRAW" to emptyList() else null to emptyList()
            }

            fun fromJson(raw: String?, myUid: String, partnerUid: String): TttState {
                val (roleX, roleO) = assignRoles(myUid, partnerUid)
                val empty = TttState(
                    starterUid = roleX,
                    turnUid = roleX,
                    xUid = roleX,
                    oUid = roleO
                )
                if (raw.isNullOrBlank()) return empty
                return try {
                    val obj = JSONObject(raw)
                    val arr = obj.optJSONArray("board")
                    val cells = List(9) { i -> arr?.optString(i, "") ?: "" }
                    val wlArr = obj.optJSONArray("winLine")
                    val wl = if (wlArr != null) List(wlArr.length()) { i -> wlArr.optInt(i) } else emptyList()
                    val winsObj = obj.optJSONObject("wins")
                    val winsMap = mutableMapOf<String, Int>()
                    if (winsObj != null) {
                        val keys = winsObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            winsMap[k] = winsObj.optInt(k, 0)
                        }
                    }
                    val wRaw = if (obj.isNull("winnerUid")) null else obj.optString("winnerUid", "").takeIf { it.isNotBlank() }
                    val savedX = obj.optString("xUid", "").ifBlank { roleX }
                    val savedO = obj.optString("oUid", "").ifBlank { roleO }
                    val savedTurn = obj.optString("currentTurnUid", "")
                        .ifBlank { obj.optString("turnUid", savedX) }
                        .ifBlank { savedX }
                    TttState(
                        board = cells,
                        starterUid = obj.optString("starterUid", savedX).ifBlank { savedX },
                        turnUid = savedTurn,
                        lastActorUid = obj.optString("actorUid", obj.optString("lastActorUid", "")),
                        winnerUid = wRaw,
                        winLine = wl,
                        xUid = savedX,
                        oUid = savedO,
                        wins = winsMap,
                        draws = obj.optInt("draws", 0),
                        round = obj.optInt("round", 1).coerceAtLeast(1),
                        updatedAtMs = obj.optLong("updatedAtMs", 0L)
                    )
                } catch (_: Exception) {
                    empty
                }
            }
        }
    }

    data class Connect4State(
        val board: List<String> = List(ROWS * COLS) { "" },
        val starterUid: String = "",
        val turnUid: String = "",
        val lastActorUid: String = "",
        val winnerUid: String? = null, // uid or "DRAW"
        val winCells: List<Int> = emptyList(),
        val p1Uid: String = "",
        val p2Uid: String = "",
        val wins: Map<String, Int> = emptyMap(),
        val draws: Int = 0,
        val round: Int = 1,
        val lastDropIdx: Int = -1,
        val updatedAtMs: Long = 0L
    ) {
        fun toJson(): String {
            val obj = JSONObject()
            obj.put("board", JSONArray(board))
            obj.put("starterUid", starterUid)
            obj.put("turnUid", turnUid)
            obj.put("currentTurnUid", turnUid)
            obj.put("actorUid", lastActorUid)
            obj.put("lastActorUid", lastActorUid)
            obj.put("winnerUid", winnerUid ?: JSONObject.NULL)
            obj.put("winCells", JSONArray(winCells))
            obj.put("p1Uid", p1Uid)
            obj.put("p2Uid", p2Uid)
            val winsObj = JSONObject()
            wins.forEach { (k, v) -> winsObj.put(k, v) }
            obj.put("wins", winsObj)
            obj.put("draws", draws)
            obj.put("round", round)
            obj.put("lastDropIdx", lastDropIdx)
            obj.put("updatedAtMs", updatedAtMs)
            return obj.toString()
        }

        companion object {
            const val ROWS = 6
            const val COLS = 7

            fun dropRow(board: List<String>, col: Int): Int {
                for (r in ROWS - 1 downTo 0) {
                    if (board[r * COLS + col].isEmpty()) return r
                }
                return -1
            }

            fun checkWinner(board: List<String>): Pair<String?, List<Int>> {
                val dirs = listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)
                for (r in 0 until ROWS) {
                    for (c in 0 until COLS) {
                        val token = board[r * COLS + c]
                        if (token.isEmpty()) continue
                        for ((dr, dc) in dirs) {
                            val cells = mutableListOf(r * COLS + c)
                            var ok = true
                            for (step in 1..3) {
                                val nr = r + dr * step
                                val nc = c + dc * step
                                if (nr !in 0 until ROWS || nc !in 0 until COLS || board[nr * COLS + nc] != token) {
                                    ok = false
                                    break
                                }
                                cells.add(nr * COLS + nc)
                            }
                            if (ok) return token to cells
                        }
                    }
                }
                return if (board.none { it.isEmpty() }) "DRAW" to emptyList() else null to emptyList()
            }

            fun fromJson(raw: String?, myUid: String, partnerUid: String): Connect4State {
                val (role1, role2) = assignRoles(myUid, partnerUid)
                val empty = Connect4State(
                    starterUid = role1,
                    turnUid = role1,
                    p1Uid = role1,
                    p2Uid = role2
                )
                if (raw.isNullOrBlank()) return empty
                return try {
                    val obj = JSONObject(raw)
                    val arr = obj.optJSONArray("board")
                    val cells = List(ROWS * COLS) { i -> arr?.optString(i, "") ?: "" }
                    val wcArr = obj.optJSONArray("winCells")
                    val wc = if (wcArr != null) List(wcArr.length()) { i -> wcArr.optInt(i) } else emptyList()
                    val winsObj = obj.optJSONObject("wins")
                    val winsMap = mutableMapOf<String, Int>()
                    if (winsObj != null) {
                        val keys = winsObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            winsMap[k] = winsObj.optInt(k, 0)
                        }
                    }
                    val wRaw = if (obj.isNull("winnerUid")) null else obj.optString("winnerUid", "").takeIf { it.isNotBlank() }
                    val saved1 = obj.optString("p1Uid", "").ifBlank { role1 }
                    val saved2 = obj.optString("p2Uid", "").ifBlank { role2 }
                    val savedTurn = obj.optString("currentTurnUid", "")
                        .ifBlank { obj.optString("turnUid", saved1) }
                        .ifBlank { saved1 }
                    Connect4State(
                        board = cells,
                        starterUid = obj.optString("starterUid", saved1).ifBlank { saved1 },
                        turnUid = savedTurn,
                        lastActorUid = obj.optString("actorUid", obj.optString("lastActorUid", "")),
                        winnerUid = wRaw,
                        winCells = wc,
                        p1Uid = saved1,
                        p2Uid = saved2,
                        wins = winsMap,
                        draws = obj.optInt("draws", 0),
                        round = obj.optInt("round", 1).coerceAtLeast(1),
                        lastDropIdx = obj.optInt("lastDropIdx", -1),
                        updatedAtMs = obj.optLong("updatedAtMs", 0L)
                    )
                } catch (_: Exception) {
                    empty
                }
            }
        }
    }

    data class RpsState(
        val round: Int = 1,
        val choices: Map<String, String> = emptyMap(),
        val lastRoundWinnerUid: String? = null,
        val lastPicks: Map<String, String> = emptyMap(),
        val wins: Map<String, Int> = emptyMap(),
        val draws: Int = 0,
        val revealed: Boolean = false,
        val lastActorUid: String = "",
        val updatedAtMs: Long = 0L
    ) {
        fun toJson(): String {
            val obj = JSONObject()
            obj.put("round", round)
            val cObj = JSONObject()
            choices.forEach { (k, v) -> cObj.put(k, v) }
            obj.put("choices", cObj)
            obj.put("lastRoundWinnerUid", lastRoundWinnerUid ?: JSONObject.NULL)
            val lpObj = JSONObject()
            lastPicks.forEach { (k, v) -> lpObj.put(k, v) }
            obj.put("lastPicks", lpObj)
            val wObj = JSONObject()
            wins.forEach { (k, v) -> wObj.put(k, v) }
            obj.put("wins", wObj)
            obj.put("draws", draws)
            obj.put("revealed", revealed)
            obj.put("actorUid", lastActorUid)
            obj.put("updatedAtMs", updatedAtMs)
            return obj.toString()
        }

        companion object {
            fun resolve(p1Uid: String, p1Pick: String, p2Uid: String, p2Pick: String): String {
                if (p1Pick == p2Pick) return "DRAW"
                return if (
                    (p1Pick == "rock" && p2Pick == "scissors") ||
                    (p1Pick == "paper" && p2Pick == "rock") ||
                    (p1Pick == "scissors" && p2Pick == "paper")
                ) p1Uid else p2Uid
            }

            fun fromJson(raw: String?): RpsState {
                if (raw.isNullOrBlank()) return RpsState()
                return try {
                    val obj = JSONObject(raw)
                    fun readMap(name: String): Map<String, String> {
                        val m = mutableMapOf<String, String>()
                        val sub = obj.optJSONObject(name) ?: return m
                        val keys = sub.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            m[k] = sub.optString(k, "")
                        }
                        return m
                    }
                    val winsObj = obj.optJSONObject("wins")
                    val winsMap = mutableMapOf<String, Int>()
                    if (winsObj != null) {
                        val keys = winsObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            winsMap[k] = winsObj.optInt(k, 0)
                        }
                    }
                    val wRaw = if (obj.isNull("lastRoundWinnerUid")) null else obj.optString("lastRoundWinnerUid", "").takeIf { it.isNotBlank() }
                    RpsState(
                        round = obj.optInt("round", 1).coerceAtLeast(1),
                        choices = readMap("choices"),
                        lastRoundWinnerUid = wRaw,
                        lastPicks = readMap("lastPicks"),
                        wins = winsMap,
                        draws = obj.optInt("draws", 0),
                        revealed = obj.optBoolean("revealed", false),
                        lastActorUid = obj.optString("actorUid", ""),
                        updatedAtMs = obj.optLong("updatedAtMs", 0L)
                    )
                } catch (_: Exception) {
                    RpsState()
                }
            }
        }
    }

    data class KissBattleState(
        val scores: Map<String, Int> = emptyMap(),
        val ownerAUid: String = "",
        val ownerBUid: String = "",
        val lastSenderUid: String = "",
        val lastTapAtMs: Long = 0L,
        val round: Int = 1,
        val updatedAtMs: Long = 0L
    ) {
        fun scoreFor(uid: String): Int = scores[uid] ?: 0

        fun toJson(): String {
            val obj = JSONObject()
            val scObj = JSONObject()
            scores.forEach { (k, v) -> scObj.put(k, v) }
            obj.put("scores", scObj)
            obj.put("ownerAUid", ownerAUid)
            obj.put("ownerBUid", ownerBUid)
            obj.put("senderUid", lastSenderUid)
            obj.put("lastTapAtMs", lastTapAtMs)
            obj.put("round", round)
            obj.put("updatedAtMs", updatedAtMs)
            return obj.toString()
        }

        companion object {
            fun fromJson(raw: String?, myUid: String, partnerUid: String): KissBattleState {
                val (roleA, roleB) = assignRoles(myUid, partnerUid)
                val empty = KissBattleState(ownerAUid = roleA, ownerBUid = roleB)
                if (raw.isNullOrBlank()) return empty
                return try {
                    val obj = JSONObject(raw)
                    val scObj = obj.optJSONObject("scores")
                    val scMap = mutableMapOf<String, Int>()
                    if (scObj != null) {
                        val keys = scObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            scMap[k] = scObj.optInt(k, 0).coerceAtLeast(0)
                        }
                    }
                    KissBattleState(
                        scores = scMap,
                        ownerAUid = obj.optString("ownerAUid", "").ifBlank { roleA },
                        ownerBUid = obj.optString("ownerBUid", "").ifBlank { roleB },
                        lastSenderUid = obj.optString("senderUid", ""),
                        lastTapAtMs = obj.optLong("lastTapAtMs", 0L),
                        round = obj.optInt("round", 1).coerceAtLeast(1),
                        updatedAtMs = obj.optLong("updatedAtMs", 0L)
                    )
                } catch (_: Exception) {
                    empty
                }
            }
        }
    }

    data class QuizState(
        val round: Int = 1,
        val questionIndex: Int = 0,
        val questionId: String = "",
        val answersByUid: Map<String, String> = emptyMap(),
        val starterUid: String = "",
        val turnUid: String = "",
        val lastActorUid: String = "",
        val revealed: Boolean = false,
        val affinityScore: Int = 65,
        val confetti: Boolean = false,
        val updatedAtMs: Long = 0L
    ) {
        fun answerFor(uid: String): String = answersByUid[uid].orEmpty()

        fun toJson(): String {
            val obj = JSONObject()
            obj.put("round", round)
            obj.put("questionIndex", questionIndex)
            obj.put("questionId", questionId)
            val ansObj = JSONObject()
            answersByUid.forEach { (k, v) -> ansObj.put(k, v) }
            obj.put("answersByUid", ansObj)
            obj.put("starterUid", starterUid)
            obj.put("turnUid", turnUid)
            obj.put("currentTurnUid", turnUid)
            obj.put("actorUid", lastActorUid)
            obj.put("lastActorUid", lastActorUid)
            obj.put("revealed", revealed)
            obj.put("affinityScore", affinityScore.coerceIn(0, 100))
            obj.put("confetti", confetti)
            obj.put("updatedAtMs", updatedAtMs)
            return obj.toString()
        }

        companion object {
            fun fromJson(raw: String?, myUid: String, partnerUid: String): QuizState {
                val (roleA, _) = assignRoles(myUid, partnerUid)
                val empty = QuizState(starterUid = roleA, turnUid = roleA)
                if (raw.isNullOrBlank()) return empty
                return try {
                    val obj = JSONObject(raw)
                    val ansObj = obj.optJSONObject("answersByUid")
                    val ansMap = mutableMapOf<String, String>()
                    if (ansObj != null) {
                        val keys = ansObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            ansMap[k] = ansObj.optString(k, "")
                        }
                    }
                    val savedStarter = obj.optString("starterUid", "").ifBlank { roleA }
                    val savedTurn = obj.optString("currentTurnUid", "")
                        .ifBlank { obj.optString("turnUid", savedStarter) }
                        .ifBlank { savedStarter }
                    QuizState(
                        round = obj.optInt("round", 1).coerceAtLeast(1),
                        questionIndex = obj.optInt("questionIndex", 0).coerceAtLeast(0),
                        questionId = obj.optString("questionId", ""),
                        answersByUid = ansMap,
                        starterUid = savedStarter,
                        turnUid = savedTurn,
                        lastActorUid = obj.optString("actorUid", obj.optString("lastActorUid", "")),
                        revealed = obj.optBoolean("revealed", false),
                        affinityScore = obj.optInt("affinityScore", 65).coerceIn(0, 100),
                        confetti = obj.optBoolean("confetti", false),
                        updatedAtMs = obj.optLong("updatedAtMs", 0L)
                    )
                } catch (_: Exception) {
                    empty
                }
            }
        }
    }

    data class Arena3dTurnState(
        val round: Int = 1,
        val starterUid: String = "",
        val turnUid: String = "",
        val lastActorUid: String = "",
        val lastRoundScore: Int = 0,
        val updatedAtMs: Long = 0L
    ) {
        fun toJson(): String {
            val obj = JSONObject()
            obj.put("round", round)
            obj.put("starterUid", starterUid)
            obj.put("turnUid", turnUid)
            obj.put("currentTurnUid", turnUid)
            obj.put("actorUid", lastActorUid)
            obj.put("lastActorUid", lastActorUid)
            obj.put("lastRoundScore", lastRoundScore.coerceAtLeast(0))
            obj.put("updatedAtMs", updatedAtMs)
            return obj.toString()
        }

        companion object {
            fun fromJson(raw: String?, myUid: String, partnerUid: String): Arena3dTurnState {
                val (roleA, _) = assignRoles(myUid, partnerUid)
                val empty = Arena3dTurnState(starterUid = roleA, turnUid = roleA)
                if (raw.isNullOrBlank()) return empty
                return try {
                    val obj = JSONObject(raw)
                    val savedStarter = obj.optString("starterUid", "").ifBlank { roleA }
                    val savedTurn = obj.optString("currentTurnUid", "")
                        .ifBlank { obj.optString("turnUid", savedStarter) }
                        .ifBlank { savedStarter }
                    Arena3dTurnState(
                        round = obj.optInt("round", 1).coerceAtLeast(1),
                        starterUid = savedStarter,
                        turnUid = savedTurn,
                        lastActorUid = obj.optString("actorUid", obj.optString("lastActorUid", "")),
                        lastRoundScore = obj.optInt("lastRoundScore", 0).coerceAtLeast(0),
                        updatedAtMs = obj.optLong("updatedAtMs", 0L)
                    )
                } catch (_: Exception) {
                    empty
                }
            }
        }
    }
}
