package com.example.amordiario.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import java.security.SecureRandom
import kotlin.math.max

@Keep
@IgnoreExtraProperties
data class PairCodeDoc(
    val code: String = "",
    val ownerUid: String = "",
    val ownerHandle: String = "",
    val coupleId: String = "",
    val createdAt: Timestamp? = null,
    val expiresAt: Timestamp? = null,
    val used: Boolean = false,
    val usedByUid: String? = null,
    val usedAt: Timestamp? = null
)

data class ActivePairCodeState(
    val code: String = "",
    val coupleId: String = "",
    val expiresAtMillis: Long = 0L,
    val used: Boolean = false
)

object PairCodeHelper {
    const val CODE_LENGTH = 6
    const val TTL_MILLIS = 5L * 60L * 1000L
    const val EXPIRES_WRITE_MILLIS = 298_000L
    private val CODE_REGEX = Regex("^[0-9]{6}$")
    private val secureRandom = SecureRandom()

    fun generateCode(): String {
        val number = secureRandom.nextInt(1_000_000)
        return number.toString().padStart(CODE_LENGTH, '0')
    }

    fun sanitizeInput(raw: String): String {
        return raw.filter { it in '0'..'9' }.take(CODE_LENGTH)
    }

    fun isValidCode(code: String): Boolean = CODE_REGEX.matches(code.trim())

    fun formatDisplay(code: String): String {
        val clean = sanitizeInput(code)
        return if (clean.length == CODE_LENGTH) {
            "${clean.substring(0, 3)} ${clean.substring(3, 6)}"
        } else {
            clean
        }
    }

    fun remainingMillis(expiresAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): Long {
        if (expiresAtMillis <= 0L) return 0L
        return max(0L, expiresAtMillis - nowMillis)
    }

    fun formatCountdown(remainingMs: Long): String {
        val totalSec = max(0L, (remainingMs + 999L) / 1000L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    }
}
