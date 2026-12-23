package com.example.amordiario.data

import org.json.JSONArray
import org.json.JSONObject

object TurnGameSync {
    const val CATEGORY_PREFIX = "turngame_"
    const val GAME_TTT = "ttt"
    const val GAME_C4 = "c4"
    const val GAME_RPS = "rps"

    fun docIdFor(gameKey: String): String = "turngame_$gameKey"
    fun categoryFor(gameKey: String): String = "$CATEGORY_PREFIX$gameKey"

    fun isTurnGameMemory(memory: CoupleMemoryDoc): Boolean =
        memory.category?.startsWith(CATEGORY_PREFIX) == true

    data class TttState(
        val board: List<String> = List(9) { "" },
        val starterUid: String = "",
        val turnUid: String = "",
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
                val fallbackX = myUid.ifBlank { "p1" }
                val fallbackO = partnerUid.ifBlank { "p2" }
                val empty = TttState(
                    starterUid = fallbackX,
                    turnUid = fallbackX,
                    xUid = fallbackX,
                    oUid = fallbackO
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
                    TttState(
                        board = cells,
                        starterUid = obj.optString("starterUid", fallbackX).ifBlank { fallbackX },
                        turnUid = obj.optString("turnUid", fallbackX).ifBlank { fallbackX },
                        winnerUid = wRaw,
                        winLine = wl,
                        xUid = obj.optString("xUid", fallbackX).ifBlank { fallbackX },
                        oUid = obj.optString("oUid", fallbackO).ifBlank { fallbackO },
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
        val board: List<String> = List(ROWS * COLS) { "" }, // "" | p1Uid | p2Uid or "1"|"2"
        val starterUid: String = "",
        val turnUid: String = "",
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
                val fallback1 = myUid.ifBlank { "p1" }
                val fallback2 = partnerUid.ifBlank { "p2" }
                val empty = Connect4State(
                    starterUid = fallback1,
                    turnUid = fallback1,
                    p1Uid = fallback1,
                    p2Uid = fallback2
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
                    Connect4State(
                        board = cells,
                        starterUid = obj.optString("starterUid", fallback1).ifBlank { fallback1 },
                        turnUid = obj.optString("turnUid", fallback1).ifBlank { fallback1 },
                        winnerUid = wRaw,
                        winCells = wc,
                        p1Uid = obj.optString("p1Uid", fallback1).ifBlank { fallback1 },
                        p2Uid = obj.optString("p2Uid", fallback2).ifBlank { fallback2 },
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
        val choices: Map<String, String> = emptyMap(), // uid -> "rock" | "paper" | "scissors"
        val lastRoundWinnerUid: String? = null, // uid or "DRAW"
        val lastPicks: Map<String, String> = emptyMap(),
        val wins: Map<String, Int> = emptyMap(),
        val draws: Int = 0,
        val revealed: Boolean = false,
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
                        updatedAtMs = obj.optLong("updatedAtMs", 0L)
                    )
                } catch (_: Exception) {
                    RpsState()
                }
            }
        }
    }
}
