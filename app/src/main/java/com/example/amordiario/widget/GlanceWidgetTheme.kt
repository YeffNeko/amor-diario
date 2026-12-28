package com.example.amordiario.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.Color
import com.example.amordiario.data.AmorThemePreset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

data class GlanceWidgetPalette(
    val outerBg: Color,
    val cardBg: Color,
    val borderColor: Color,
    val primaryColor: Color,
    val onPrimaryColor: Color,
    val titleColor: Color,
    val bodyColor: Color,
    val chipBg: Color,
    val chipText: Color,
    val isGlass: Boolean,
    val isPipBoy: Boolean = false
) {
    val outerRadiusDp: Int get() = if (isPipBoy) 10 else 24
    val innerRadiusDp: Int get() = if (isPipBoy) 8 else 22
    val cardRadiusDp: Int get() = if (isPipBoy) 8 else 16
}

data class WidgetSnapshotState(
    val isLoggedIn: Boolean,
    val hasCouple: Boolean,
    val coupleTitle: String,
    val myInitials: String,
    val partnerInitials: String,
    val partnerName: String,
    val daysCount: Long,
    val sinceText: String,
    val reunionBadge: String,
    val partnerMood: String,
    val partnerLastSeen: String,
    val partnerAvatarBase64: String,
    val distanceKm: Double,
    val selfCity: String,
    val partnerCity: String,
    val locationUpdatedAtMillis: Long,
    val lastMessageSender: String,
    val lastMessagePreview: String,
    val lastMessageAtMillis: Long,
    val heartbeatFeedback: String,
    val heartbeatSentAtMillis: Long,
    val themeKey: String,
    val bondMode: String,
    val anniversaryMillis: Long = 0L,
    val selfName: String = "Tú",
    val selfMoodEmoji: String = "🥰",
    val selfMoodLabel: String = "Feliz",
    val selfMoodNote: String = "",
    val selfMoodAtMillis: Long = 0L,
    val partnerMoodEmoji: String = "💌",
    val partnerMoodLabel: String = "Pensando en ti",
    val partnerMoodNote: String = "",
    val partnerMoodAtMillis: Long = 0L,
    val moodWidgetFeedback: String = "",
    val moodWidgetFeedbackAtMillis: Long = 0L
)

data class LatestMoodEntry(
    val isPartner: Boolean,
    val displayName: String,
    val emoji: String,
    val label: String,
    val note: String,
    val updatedAtMillis: Long
)

object GlanceWidgetThemeHelper {

    fun loadSnapshot(context: Context): WidgetSnapshotState {
        val prefs = context.getSharedPreferences(AmorWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean(AmorWidgetProvider.KEY_IS_LOGGED_IN, false)
        val hasCouple = prefs.getBoolean(AmorWidgetProvider.KEY_HAS_COUPLE, false)
        val anniversaryMillis = prefs.getLong(AmorWidgetProvider.KEY_ANNIVERSARY_MILLIS, 0L)
        val reunionMillis = prefs.getLong(AmorWidgetProvider.KEY_REUNION_MILLIS, 0L)
        val fallbackDays = prefs.getLong(AmorWidgetProvider.KEY_DAYS_EXACT_COUNT, 1L)
        val now = System.currentTimeMillis()
        val daysCount = if (anniversaryMillis > 0L) {
            com.example.amordiario.data.CalendarDateHelper.daysTogether(anniversaryMillis, now)
        } else {
            max(1L, fallbackDays)
        }
        val sinceText = if (anniversaryMillis > 0L) {
            "Desde ${com.example.amordiario.data.CalendarDateHelper.formatStoredDate(anniversaryMillis, "dd MMM yyyy", Locale.forLanguageTag("es-ES"))}"
        } else {
            "Nuestra historia"
        }
        val reunionBadge = if (reunionMillis > 0L) {
            val left = com.example.amordiario.data.CalendarDateHelper.signedDaysUntilReunion(reunionMillis, now) ?: 0L
            when {
                left < 0L -> "✈️ Pasada"
                left == 0L -> "💞 ¡Hoy se ven!"
                else -> "✈️ ${left}d"
            }
        } else {
            prefs.getString(AmorWidgetProvider.KEY_REUNION_BADGE, "✈️ —") ?: "✈️ —"
        }
        val distanceRaw = prefs.getString(AmorWidgetProvider.KEY_DISTANCE_KM, "-1.0")?.toDoubleOrNull() ?: -1.0

        return WidgetSnapshotState(
            isLoggedIn = isLoggedIn,
            hasCouple = hasCouple,
            coupleTitle = prefs.getString(AmorWidgetProvider.KEY_COUPLE_TITLE, "✨ Amor Diario") ?: "✨ Amor Diario",
            myInitials = prefs.getString(AmorWidgetProvider.KEY_MY_INITIALS, "TÚ") ?: "TÚ",
            partnerInitials = prefs.getString(AmorWidgetProvider.KEY_PARTNER_INITIALS, "❤️") ?: "❤️",
            partnerName = prefs.getString(AmorWidgetProvider.KEY_PARTNER_NAME, "Mi Amor") ?: "Mi Amor",
            daysCount = daysCount,
            sinceText = sinceText,
            reunionBadge = reunionBadge,
            partnerMood = prefs.getString(AmorWidgetProvider.KEY_MOOD, "💌 Pensando en ti") ?: "💌 Pensando en ti",
            partnerLastSeen = prefs.getString(AmorWidgetProvider.KEY_PARTNER_LAST_SEEN, "Esperando conexión")
                ?: "Esperando conexión",
            partnerAvatarBase64 = prefs.getString(AmorWidgetProvider.KEY_PARTNER_AVATAR_B64, "") ?: "",
            distanceKm = distanceRaw,
            selfCity = prefs.getString(AmorWidgetProvider.KEY_SELF_CITY, "") ?: "",
            partnerCity = prefs.getString(AmorWidgetProvider.KEY_PARTNER_CITY, "") ?: "",
            locationUpdatedAtMillis = prefs.getLong(AmorWidgetProvider.KEY_LOCATION_UPDATED_AT, 0L),
            lastMessageSender = prefs.getString(AmorWidgetProvider.KEY_LAST_MSG_SENDER, "") ?: "",
            lastMessagePreview = prefs.getString(AmorWidgetProvider.KEY_LAST_MSG_PREVIEW, "") ?: "",
            lastMessageAtMillis = prefs.getLong(AmorWidgetProvider.KEY_LAST_MSG_AT, 0L),
            heartbeatFeedback = prefs.getString(AmorWidgetProvider.KEY_HEARTBEAT_FEEDBACK, "") ?: "",
            heartbeatSentAtMillis = prefs.getLong(AmorWidgetProvider.KEY_HEARTBEAT_SENT_AT, 0L),
            themeKey = prefs.getString(AmorWidgetProvider.KEY_THEME_KEY, AmorThemePreset.ROSE_CLASSIC.key)
                ?: AmorThemePreset.ROSE_CLASSIC.key,
            bondMode = prefs.getString(AmorWidgetProvider.KEY_BOND_MODE, "couple") ?: "couple",
            anniversaryMillis = anniversaryMillis,
            selfName = prefs.getString(AmorWidgetProvider.KEY_SELF_NAME, "Tú") ?: "Tú",
            selfMoodEmoji = prefs.getString(AmorWidgetProvider.KEY_SELF_MOOD_EMOJI, "🥰") ?: "🥰",
            selfMoodLabel = prefs.getString(AmorWidgetProvider.KEY_SELF_MOOD_LABEL, "Feliz") ?: "Feliz",
            selfMoodNote = prefs.getString(AmorWidgetProvider.KEY_SELF_MOOD_NOTE, "") ?: "",
            selfMoodAtMillis = prefs.getLong(AmorWidgetProvider.KEY_SELF_MOOD_AT, 0L),
            partnerMoodEmoji = prefs.getString(AmorWidgetProvider.KEY_PARTNER_MOOD_EMOJI, "💌") ?: "💌",
            partnerMoodLabel = prefs.getString(AmorWidgetProvider.KEY_PARTNER_MOOD_LABEL, "Pensando en ti") ?: "Pensando en ti",
            partnerMoodNote = prefs.getString(AmorWidgetProvider.KEY_PARTNER_MOOD_NOTE, "") ?: "",
            partnerMoodAtMillis = prefs.getLong(AmorWidgetProvider.KEY_PARTNER_MOOD_AT, 0L),
            moodWidgetFeedback = prefs.getString(AmorWidgetProvider.KEY_MOOD_WIDGET_FEEDBACK, "") ?: "",
            moodWidgetFeedbackAtMillis = prefs.getLong(AmorWidgetProvider.KEY_MOOD_WIDGET_FEEDBACK_AT, 0L)
        )
    }

    /**
     * Always returns (partner mood, self mood) for widgets dedicated to the partner's latest mood.
     */
    fun resolvePartnerMoodPair(snapshot: WidgetSnapshotState): Pair<LatestMoodEntry, LatestMoodEntry> {
        val partner = LatestMoodEntry(
            isPartner = true,
            displayName = snapshot.partnerName.ifBlank { "Mi Amor" },
            emoji = snapshot.partnerMoodEmoji.ifBlank { "💌" },
            label = snapshot.partnerMoodLabel.ifBlank { "Pensando en ti" },
            note = snapshot.partnerMoodNote.trim(),
            updatedAtMillis = snapshot.partnerMoodAtMillis
        )
        val self = LatestMoodEntry(
            isPartner = false,
            displayName = snapshot.selfName.ifBlank { "Tú" },
            emoji = snapshot.selfMoodEmoji.ifBlank { "🥰" },
            label = snapshot.selfMoodLabel.ifBlank { "Feliz" },
            note = snapshot.selfMoodNote.trim(),
            updatedAtMillis = snapshot.selfMoodAtMillis
        )
        return partner to self
    }

    /**
     * Returns the pair (primary = most recently updated mood, secondary = other person's mood).
     * When timestamps are equal or both unset, defaults to partner first for quick check-ins.
     */
    fun resolveLatestMoodPair(snapshot: WidgetSnapshotState): Pair<LatestMoodEntry, LatestMoodEntry> {
        val (partner, self) = resolvePartnerMoodPair(snapshot)
        return if (self.updatedAtMillis > partner.updatedAtMillis) {
            self to partner
        } else {
            partner to self
        }
    }

    fun resolveEffectivePalette(config: WidgetCustomConfig, themeKey: String): GlanceWidgetPalette {
        return if (config.stylePreset == WidgetStylePreset.FOLLOW_APP) {
            paletteForTheme(themeKey)
        } else {
            val tokens = WidgetCustomConfig.resolvePalette(config.stylePreset, themeKey)
            GlanceWidgetPalette(
                outerBg = Color(tokens.outerBgArgb),
                cardBg = Color(tokens.cardBgArgb),
                borderColor = Color(tokens.borderArgb),
                primaryColor = Color(tokens.primaryArgb),
                onPrimaryColor = Color(tokens.onPrimaryArgb),
                titleColor = Color(tokens.titleArgb),
                bodyColor = Color(tokens.bodyArgb),
                chipBg = Color(tokens.chipBgArgb),
                chipText = Color(tokens.chipTextArgb),
                isGlass = tokens.isGlass
            )
        }
    }

    fun paletteForTheme(themeKey: String): GlanceWidgetPalette {
        return when (themeKey) {
            AmorThemePreset.LIQUID_GLASS.key -> GlanceWidgetPalette(
                outerBg = Color(0xDCEAF6FF),
                cardBg = Color(0xCCFFFFFF),
                borderColor = Color(0xFAFFFFFF),
                primaryColor = Color(0xFF0284C7),
                onPrimaryColor = Color.White,
                titleColor = Color(0xFF0F2942),
                bodyColor = Color(0xFF335573),
                chipBg = Color(0xD8DDF2FF),
                chipText = Color(0xFF0369A1),
                isGlass = true
            )
            AmorThemePreset.STARRY_NIGHT.key, AmorThemePreset.AURORA_BOREALIS.key -> GlanceWidgetPalette(
                outerBg = Color(0xF015182B),
                cardBg = Color(0xE0212642),
                borderColor = Color(0x66A5B4FC),
                primaryColor = Color(0xFFA5B4FC),
                onPrimaryColor = Color(0xFF101325),
                titleColor = Color(0xFFF1F5F9),
                bodyColor = Color(0xFFCBD5E1),
                chipBg = Color(0xFF2D3358),
                chipText = Color(0xFFE0E7FF),
                isGlass = false
            )
            AmorThemePreset.FALLOUT_VAULT3.key -> GlanceWidgetPalette(
                outerBg = Color(0xF20B170B),
                cardBg = Color(0xE6132613),
                borderColor = Color(0x884AF626),
                primaryColor = Color(0xFF4AF626),
                onPrimaryColor = Color(0xFF041D02),
                titleColor = Color(0xFFD9FFD0),
                bodyColor = Color(0xFF8BE878),
                chipBg = Color(0xFF193C18),
                chipText = Color(0xFFAAFF8C),
                isGlass = false,
                isPipBoy = true
            )
            AmorThemePreset.POKEDEX_TRAINER.key -> GlanceWidgetPalette(
                outerBg = Color(0xF4121926),
                cardBg = Color(0xE81A2436),
                borderColor = Color(0xAA00E5FF),
                primaryColor = Color(0xFFFF3B4E),
                onPrimaryColor = Color.White,
                titleColor = Color(0xFFF3F7FF),
                bodyColor = Color(0xFFA9C3DE),
                chipBg = Color(0xFF004856),
                chipText = Color(0xFFBFF8FF),
                isGlass = false
            )
            AmorThemePreset.FALLOUT_VAULT4.key -> GlanceWidgetPalette(
                outerBg = Color(0xF20D1F33),
                cardBg = Color(0xE615304D),
                borderColor = Color(0x88F6C62A),
                primaryColor = Color(0xFFF6C62A),
                onPrimaryColor = Color(0xFF261D00),
                titleColor = Color(0xFFF0F7FF),
                bodyColor = Color(0xFFB3D1EE),
                chipBg = Color(0xFF1C4670),
                chipText = Color(0xFFFFE580),
                isGlass = false
            )
            AmorThemePreset.MINECRAFT_CRAFT.key -> GlanceWidgetPalette(
                outerBg = Color(0xF2152418),
                cardBg = Color(0xE6203824),
                borderColor = Color(0x885EC95E),
                primaryColor = Color(0xFF5EC95E),
                onPrimaryColor = Color(0xFF072607),
                titleColor = Color(0xFFEEFAEF),
                bodyColor = Color(0xFFAEDBB0),
                chipBg = Color(0xFF294D2D),
                chipText = Color(0xFF9DF2F7),
                isGlass = false
            )
            AmorThemePreset.FORTNITE_PULSE.key -> GlanceWidgetPalette(
                outerBg = Color(0xF21C113A),
                cardBg = Color(0xE62B1A59),
                borderColor = Color(0x88FF49B8),
                primaryColor = Color(0xFFFF49B8),
                onPrimaryColor = Color(0xFF330020),
                titleColor = Color(0xFFF8F2FF),
                bodyColor = Color(0xFFCDB9F0),
                chipBg = Color(0xFF42217D),
                chipText = Color(0xFF53F3FF),
                isGlass = false
            )
            AmorThemePreset.SPIDER_VERSE_RED.key -> GlanceWidgetPalette(
                outerBg = Color(0xF512060A),
                cardBg = Color(0xEB1E131B),
                borderColor = Color(0xAAE62429),
                primaryColor = Color(0xFFE62429),
                onPrimaryColor = Color(0xFFF8F4F5),
                titleColor = Color(0xFFF8F4F5),
                bodyColor = Color(0xFFB8A3AA),
                chipBg = Color(0xFF8E1126),
                chipText = Color(0xFFF8F4F5),
                isGlass = false
            )
            AmorThemePreset.SYMBIOTE_BLACK.key -> GlanceWidgetPalette(
                outerBg = Color(0xFA050507),
                cardBg = Color(0xF0101016),
                borderColor = Color(0x66E8EDF2),
                primaryColor = Color(0xFFE8EDF2),
                onPrimaryColor = Color(0xFF090A0E),
                titleColor = Color(0xFFF5F7FA),
                bodyColor = Color(0xFF8D96A0),
                chipBg = Color(0xFF15151B),
                chipText = Color(0xFFE8EDF2),
                isGlass = false
            )
            AmorThemePreset.RAINY_NIGHT.key -> GlanceWidgetPalette(
                outerBg = Color(0xF50B1018),
                cardBg = Color(0xEB141C27),
                borderColor = Color(0x884FD1C5),
                primaryColor = Color(0xFF4FD1C5),
                onPrimaryColor = Color(0xFF042220),
                titleColor = Color(0xFFEDF2F7),
                bodyColor = Color(0xFF9FB0C4),
                chipBg = Color(0xFF163042),
                chipText = Color(0xFFE6F4F8),
                isGlass = false
            )
            AmorThemePreset.WARM_SUNSET_DARK.key -> GlanceWidgetPalette(
                outerBg = Color(0xF5120E0D),
                cardBg = Color(0xEB1F1715),
                borderColor = Color(0x88E07A5F),
                primaryColor = Color(0xFFE07A5F),
                onPrimaryColor = Color(0xFF280C05),
                titleColor = Color(0xFFF7EFEC),
                bodyColor = Color(0xFFBBA39C),
                chipBg = Color(0xFF3B1E17),
                chipText = Color(0xFFFBF0EC),
                isGlass = false
            )
            AmorThemePreset.NIGHT_FOREST.key -> GlanceWidgetPalette(
                outerBg = Color(0xF50A120F),
                cardBg = Color(0xEB13201B),
                borderColor = Color(0x8852B788),
                primaryColor = Color(0xFF52B788),
                onPrimaryColor = Color(0xFF052116),
                titleColor = Color(0xFFECF4F0),
                bodyColor = Color(0xFF9AB5A8),
                chipBg = Color(0xFF19382C),
                chipText = Color(0xFFE6F6EE),
                isGlass = false
            )
            else -> {
                val preset = AmorThemePreset.fromKey(themeKey) ?: AmorThemePreset.ROSE_CLASSIC
                if (preset.isDark) {
                    GlanceWidgetPalette(
                        outerBg = Color(0xF21D1521),
                        cardBg = Color(0xE62B1E2E),
                        borderColor = Color(0x66FF8FAB),
                        primaryColor = Color(0xFFFF8FAB),
                        onPrimaryColor = Color(0xFF3A0016),
                        titleColor = Color(0xFFFFF1F5),
                        bodyColor = Color(0xFFE2C6D0),
                        chipBg = Color(0xFF4B2336),
                        chipText = Color(0xFFFFD6E2),
                        isGlass = false
                    )
                } else {
                    GlanceWidgetPalette(
                        outerBg = Color(0xF5FFF5F7),
                        cardBg = Color(0xE6FFFFFF),
                        borderColor = Color(0x99F472B6),
                        primaryColor = Color(0xFFD81B60),
                        onPrimaryColor = Color.White,
                        titleColor = Color(0xFF2B121D),
                        bodyColor = Color(0xFF6B4454),
                        chipBg = Color(0xFFFFE4EC),
                        chipText = Color(0xFFB0124D),
                        isGlass = false
                    )
                }
            }
        }
    }

    fun formatRelativeMinutesLabel(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return "Sin actualizar"
        val diffMs = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
        val mins = diffMs / 60_000L
        return when {
            mins < 1L -> "Justo ahora"
            mins == 1L -> "Hace 1 min"
            mins < 60L -> "Hace $mins min"
            mins < 24L * 60L -> "Hace ${mins / 60L} h"
            else -> SimpleDateFormat("dd MMM", Locale.forLanguageTag("es-ES")).format(Date(timestampMillis))
        }
    }

    fun formatRelativeMinutesLabel(context: Context, timestampMillis: Long): String {
        if (timestampMillis <= 0L) return context.getString(com.example.amordiario.R.string.widget_glance_time_never)
        val diffMs = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
        val mins = diffMs / 60_000L
        return when {
            mins < 1L -> context.getString(com.example.amordiario.R.string.widget_glance_time_now)
            mins == 1L -> context.getString(com.example.amordiario.R.string.widget_glance_time_one_min)
            mins < 60L -> context.getString(com.example.amordiario.R.string.widget_glance_time_mins, mins)
            mins < 24L * 60L -> context.getString(com.example.amordiario.R.string.widget_glance_time_hours, mins / 60L)
            else -> {
                val locale = context.resources.configuration.locales.get(0) ?: Locale.getDefault()
                SimpleDateFormat("dd MMM", locale).format(Date(timestampMillis))
            }
        }
    }

    fun decodeAvatarBitmap(base64: String?): Bitmap? {
        if (base64.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 128 || bounds.outHeight / sample > 128) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
            com.example.amordiario.util.ImageAndDrawingCodec.clipToRoundedBitmap(
                raw,
                cornerRadiusPx = raw.width / 2f,
                targetSizePx = 96
            )
        } catch (_: Throwable) {
            null
        }
    }
}
