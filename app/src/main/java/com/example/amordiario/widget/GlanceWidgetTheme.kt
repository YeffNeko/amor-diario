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
    val bondMode: String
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
            "Desde ${com.example.amordiario.data.CalendarDateHelper.formatStoredDate(anniversaryMillis, "dd MMM yyyy", Locale("es", "ES"))}"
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
            bondMode = prefs.getString(AmorWidgetProvider.KEY_BOND_MODE, "couple") ?: "couple"
        )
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
            else -> SimpleDateFormat("dd MMM", Locale("es", "ES")).format(Date(timestampMillis))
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
