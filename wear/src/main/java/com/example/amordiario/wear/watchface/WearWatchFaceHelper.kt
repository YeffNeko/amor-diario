package com.example.amordiario.wear.watchface

import com.example.amordiario.wear.WearCoupleSnapshot
import kotlin.math.exp
import kotlin.math.sin

data class WearWatchFacePalette(
    val themeKey: String,
    val backgroundOuter: Int,
    val backgroundInner: Int,
    val accentPrimary: Int,
    val accentSecondary: Int,
    val cardBackground: Int,
    val cardBorder: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val ambientText: Int,
    val ambientAccent: Int
)

data class CoupleComplicationContent(
    val shortTitle: String,
    val shortText: String,
    val longTitle: String,
    val longText: String,
    val contentDescription: String,
    val isSynced: Boolean
)

object WearWatchFaceHelper {

    const val PULSE_DURATION_MS = 2200L

    fun resolveThemeKey(styleThemeId: String, syncedThemeKey: String): String {
        val cleanedStyle = styleThemeId.trim()
        return if (cleanedStyle.isBlank() || cleanedStyle == "auto") {
            syncedThemeKey.ifBlank { "rose_classic" }
        } else {
            cleanedStyle
        }
    }

    fun paletteForTheme(themeKey: String): WearWatchFacePalette {
        return when (themeKey) {
            "pokedex_trainer" -> WearWatchFacePalette(
                themeKey = themeKey,
                backgroundOuter = 0xFF070C14.toInt(),
                backgroundInner = 0xFF1A101B.toInt(),
                accentPrimary = 0xFFFF3B4E.toInt(),
                accentSecondary = 0xFF00E5FF.toInt(),
                cardBackground = 0xFF141D2B.toInt(),
                cardBorder = 0xAAFF3B4E.toInt(),
                textPrimary = 0xFFF5F8FF.toInt(),
                textSecondary = 0xFF9AC8E2.toInt(),
                ambientText = 0xFFD4DCE8.toInt(),
                ambientAccent = 0xFFB85C68.toInt()
            )
            "fallout_vault3" -> WearWatchFacePalette(
                themeKey = themeKey,
                backgroundOuter = 0xFF030B03.toInt(),
                backgroundInner = 0xFF0B1F0B.toInt(),
                accentPrimary = 0xFF4AF626.toInt(),
                accentSecondary = 0xFF9DF07A.toInt(),
                cardBackground = 0xFF0D240E.toInt(),
                cardBorder = 0xAA4AF626.toInt(),
                textPrimary = 0xFFD6FFD0.toInt(),
                textSecondary = 0xFF8ECC84.toInt(),
                ambientText = 0xFFB4D9B0.toInt(),
                ambientAccent = 0xFF4C9B3E.toInt()
            )
            "fallout_vault4" -> WearWatchFacePalette(
                themeKey = themeKey,
                backgroundOuter = 0xFF06101B.toInt(),
                backgroundInner = 0xFF10253A.toInt(),
                accentPrimary = 0xFFF6C62A.toInt(),
                accentSecondary = 0xFF6BB7FF.toInt(),
                cardBackground = 0xFF102A45.toInt(),
                cardBorder = 0xAAF6C62A.toInt(),
                textPrimary = 0xFFEFF6FF.toInt(),
                textSecondary = 0xFFB3CCE6.toInt(),
                ambientText = 0xFFD0DCEB.toInt(),
                ambientAccent = 0xFFB59A45.toInt()
            )
            "minecraft_craft" -> WearWatchFacePalette(
                themeKey = themeKey,
                backgroundOuter = 0xFF071009.toInt(),
                backgroundInner = 0xFF142617.toInt(),
                accentPrimary = 0xFF5EC95E.toInt(),
                accentSecondary = 0xFF56E0E8.toInt(),
                cardBackground = 0xFF182C1C.toInt(),
                cardBorder = 0xAA5EC95E.toInt(),
                textPrimary = 0xFFEAF7EB.toInt(),
                textSecondary = 0xFFA9D0AC.toInt(),
                ambientText = 0xFFCDE2CE.toInt(),
                ambientAccent = 0xFF539653.toInt()
            )
            "fortnite_pulse" -> WearWatchFacePalette(
                themeKey = themeKey,
                backgroundOuter = 0xFF0A0618.toInt(),
                backgroundInner = 0xFF1E133D.toInt(),
                accentPrimary = 0xFFFF49B8.toInt(),
                accentSecondary = 0xFF33F2FF.toInt(),
                cardBackground = 0xFF231647.toInt(),
                cardBorder = 0xAA33F2FF.toInt(),
                textPrimary = 0xFFF7F2FF.toInt(),
                textSecondary = 0xFFC5B4EA.toInt(),
                ambientText = 0xFFD9D0EB.toInt(),
                ambientAccent = 0xFFA35B8C.toInt()
            )
            "liquid_glass" -> WearWatchFacePalette(
                themeKey = themeKey,
                backgroundOuter = 0xFF06111D.toInt(),
                backgroundInner = 0xFF11263B.toInt(),
                accentPrimary = 0xFF56CCF2.toInt(),
                accentSecondary = 0xFFB39DFF.toInt(),
                cardBackground = 0xFF122C45.toInt(),
                cardBorder = 0xAA56CCF2.toInt(),
                textPrimary = 0xFFEAF7FF.toInt(),
                textSecondary = 0xFFAAD2EB.toInt(),
                ambientText = 0xFFD3E4EF.toInt(),
                ambientAccent = 0xFF5694B3.toInt()
            )
            else -> WearWatchFacePalette(
                themeKey = "rose_classic",
                backgroundOuter = 0xFF0D070C.toInt(),
                backgroundInner = 0xFF24111D.toInt(),
                accentPrimary = 0xFFFF7AA2.toInt(),
                accentSecondary = 0xFFFFB59E.toInt(),
                cardBackground = 0xFF271520.toInt(),
                cardBorder = 0xAAFF7AA2.toInt(),
                textPrimary = 0xFFFFEFF4.toInt(),
                textSecondary = 0xFFE0BEC9.toInt(),
                ambientText = 0xFFDED2D7.toInt(),
                ambientAccent = 0xFFB86E87.toInt()
            )
        }
    }

    /**
     * Smooth double-beat ("lub-dub") heartbeat intensity curve in [0f, 1f] over [0..PULSE_DURATION_MS].
     * Returns 0f once finished so the watch face returns to low-power idle state.
     */
    fun computePulseIntensity(elapsedMillis: Long): Float {
        if (elapsedMillis < 0L || elapsedMillis >= PULSE_DURATION_MS) return 0f
        val progress = elapsedMillis.toFloat() / PULSE_DURATION_MS.toFloat()
        val envelope = exp(-2.8f * progress)
        // Two gentle beats per pulse window
        val wave = sin(progress * Math.PI.toFloat() * 4.0f)
        return (kotlin.math.abs(wave) * envelope).coerceIn(0f, 1f)
    }

    fun buildCoupleComplicationSummary(snapshot: WearCoupleSnapshot): CoupleComplicationContent {
        val isSynced = snapshot.updatedAtMillis > 0L
        val days = snapshot.daysTogether.coerceAtLeast(1L)
        val rolePrefix = if (snapshot.bondMode == "friends") "Vínculo" else "Pareja"
        val mood = snapshot.partnerMood.trim().ifBlank { "💌 Conectados" }
        val note = snapshot.quickNote.trim()
        val presence = snapshot.partnerPresenceLabel.trim()

        if (!isSynced) {
            return CoupleComplicationContent(
                shortTitle = "${days}d 💞",
                shortText = truncateEllipsis(mood, 16),
                longTitle = "Amor Diario · ${days}d",
                longText = "$mood · Abre en teléfono",
                contentDescription = "Amor Diario. Sin sincronización reciente. Toca para abrir en el reloj.",
                isSynced = false
            )
        }

        val hasCustomNote = note.isNotBlank() &&
            !note.startsWith("Abre Amor Diario", ignoreCase = true) &&
            !note.startsWith("Sincroniza desde", ignoreCase = true)

        val shortTitle = if (snapshot.daysToReunion > 0L) {
            "${days}d · ✈${snapshot.daysToReunion}d"
        } else {
            "${days}d 💞"
        }

        val longTitle = buildString {
            append(mood)
            append(" · ")
            append(days)
            append("d")
        }

        val longText = when {
            hasCustomNote -> truncateEllipsis("“$note”", 38)
            presence.isNotBlank() -> "$rolePrefix: $presence"
            else -> "$rolePrefix sincronizado"
        }

        return CoupleComplicationContent(
            shortTitle = truncateEllipsis(shortTitle, 14),
            shortText = truncateEllipsis(mood, 16),
            longTitle = truncateEllipsis(longTitle, 30),
            longText = longText,
            contentDescription = "$rolePrefix: $mood. $longText",
            isSynced = true
        )
    }

    fun formatAmbientStatusLine(snapshot: WearCoupleSnapshot): String {
        val mood = snapshot.partnerMood.trim().ifBlank { "💞" }
        val days = snapshot.daysTogether.coerceAtLeast(1L)
        return truncateEllipsis("${days}d · $mood", 24)
    }

    internal fun truncateEllipsis(raw: String, maxChars: Int): String {
        val clean = raw.replace('\n', ' ').trim()
        if (maxChars <= 1 || clean.length <= maxChars) return clean
        return clean.take(maxChars - 1).trimEnd() + "…"
    }
}
