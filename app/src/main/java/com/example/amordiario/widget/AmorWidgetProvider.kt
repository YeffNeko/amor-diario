package com.example.amordiario.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.widget.RemoteViews
import androidx.glance.appwidget.updateAll
import com.example.amordiario.MainActivity
import com.example.amordiario.R
import com.example.amordiario.data.AmorThemePreset
import com.example.amordiario.util.ImageAndDrawingCodec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AmorWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        const val PREFS_NAME = "amor_widget_cache"
        const val EXTRA_OPEN_TAB = "amor_open_tab"
        const val KEY_COUPLE_TITLE = "couple_title"
        const val KEY_DAYS = "days_text"
        const val KEY_MOOD = "mood_text"
        const val KEY_WEATHER = "weather_text"
        const val KEY_PET_STATUS = "pet_status"
        const val KEY_PET_EMOJI = "pet_emoji"
        const val KEY_PET_TITLE = "pet_title"
        const val KEY_PET_BARS = "pet_bars"
        const val KEY_REUNION_BADGE = "reunion_badge"
        const val KEY_BOTH_MOODS = "both_moods"
        const val KEY_NOTEIT_CAPTION = "noteit_caption"
        const val KEY_DAYS_EXACT_COUNT = "days_exact_count"
        const val KEY_ANNIVERSARY_MILLIS = "anniversary_millis"
        const val KEY_REUNION_MILLIS = "reunion_millis"
        const val KEY_IS_LOGGED_IN = "is_logged_in"
        const val KEY_HAS_COUPLE = "has_couple"
        const val KEY_MY_INITIALS = "my_initials"
        const val KEY_PARTNER_INITIALS = "partner_initials"
        const val KEY_PARTNER_NAME = "partner_name"
        const val KEY_PARTNER_LAST_SEEN = "partner_last_seen"
        const val KEY_SELF_AVATAR_B64 = "self_avatar_b64"
        const val KEY_PARTNER_AVATAR_B64 = "partner_avatar_b64"
        const val KEY_DISTANCE_KM = "distance_km"
        const val KEY_SELF_CITY = "self_city"
        const val KEY_PARTNER_CITY = "partner_city"
        const val KEY_LOCATION_UPDATED_AT = "location_updated_at"
        const val KEY_LAST_MSG_SENDER = "last_msg_sender"
        const val KEY_LAST_MSG_PREVIEW = "last_msg_preview"
        const val KEY_LAST_MSG_AT = "last_msg_at"
        const val KEY_HEARTBEAT_FEEDBACK = "heartbeat_feedback"
        const val KEY_HEARTBEAT_SENT_AT = "heartbeat_sent_at"
        const val KEY_THEME_KEY = "theme_key"
        const val KEY_BOND_MODE = "bond_mode"
        const val KEY_SELF_NAME = "self_name"
        const val KEY_SELF_MOOD_EMOJI = "self_mood_emoji"
        const val KEY_SELF_MOOD_LABEL = "self_mood_label"
        const val KEY_SELF_MOOD_NOTE = "self_mood_note"
        const val KEY_SELF_MOOD_AT = "self_mood_at"
        const val KEY_PARTNER_MOOD_EMOJI = "partner_mood_emoji"
        const val KEY_PARTNER_MOOD_LABEL = "partner_mood_label"
        const val KEY_PARTNER_MOOD_NOTE = "partner_mood_note"
        const val KEY_PARTNER_MOOD_AT = "partner_mood_at"
        const val KEY_MOOD_WIDGET_FEEDBACK = "mood_widget_feedback"
        const val KEY_MOOD_WIDGET_FEEDBACK_AT = "mood_widget_feedback_at"

        private val glanceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        data class RemoteWidgetStyle(
            val bgRes: Int,
            val pillRes: Int,
            val titleColor: Int,
            val accentColor: Int,
            val bodyColor: Int,
            val imageCornerPx: Float
        )

        fun remoteStyleForTheme(themeKey: String, defaultBgRes: Int = R.drawable.widget_bg_romantic): RemoteWidgetStyle {
            return when (themeKey) {
                AmorThemePreset.LIQUID_GLASS.key -> RemoteWidgetStyle(
                    bgRes = R.drawable.widget_bg_liquid_glass,
                    pillRes = R.drawable.widget_pill_adaptive,
                    titleColor = Color.parseColor("#0F2942"),
                    accentColor = Color.parseColor("#0284C7"),
                    bodyColor = Color.parseColor("#335573"),
                    imageCornerPx = 32f
                )
                AmorThemePreset.FALLOUT_VAULT3.key -> RemoteWidgetStyle(
                    bgRes = R.drawable.widget_bg_pipboy,
                    pillRes = R.drawable.widget_pill_adaptive,
                    titleColor = Color.parseColor("#D9FFD0"),
                    accentColor = Color.parseColor("#4AF626"),
                    bodyColor = Color.parseColor("#8BE878"),
                    imageCornerPx = 12f
                )
                else -> {
                    val preset = AmorThemePreset.fromKey(themeKey) ?: AmorThemePreset.ROSE_CLASSIC
                    if (preset.isDark) {
                        val accent = when (preset) {
                            AmorThemePreset.POKEDEX_TRAINER -> Color.parseColor("#FF3B4E")
                            AmorThemePreset.SPIDER_VERSE_RED -> Color.parseColor("#E62429")
                            AmorThemePreset.SYMBIOTE_BLACK -> Color.parseColor("#E8EDF2")
                            AmorThemePreset.RAINY_NIGHT -> Color.parseColor("#4FD1C5")
                            AmorThemePreset.WARM_SUNSET_DARK -> Color.parseColor("#E07A5F")
                            AmorThemePreset.NIGHT_FOREST -> Color.parseColor("#52B788")
                            AmorThemePreset.FALLOUT_VAULT4 -> Color.parseColor("#F6C62A")
                            AmorThemePreset.MINECRAFT_CRAFT -> Color.parseColor("#5EC95E")
                            AmorThemePreset.FORTNITE_PULSE -> Color.parseColor("#FF49B8")
                            AmorThemePreset.STARRY_NIGHT, AmorThemePreset.AURORA_BOREALIS -> Color.parseColor("#A5B4FC")
                            else -> Color.parseColor("#FF8FAB")
                        }
                        RemoteWidgetStyle(
                            bgRes = R.drawable.widget_bg_dark_space,
                            pillRes = R.drawable.widget_pill_adaptive,
                            titleColor = Color.parseColor("#F8FAFC"),
                            accentColor = accent,
                            bodyColor = Color.parseColor("#CBD5E1"),
                            imageCornerPx = 28f
                        )
                    } else {
                        RemoteWidgetStyle(
                            bgRes = defaultBgRes,
                            pillRes = R.drawable.widget_pill_days_badge,
                            titleColor = Color.parseColor("#880E4F"),
                            accentColor = Color.parseColor("#C2185B"),
                            bodyColor = Color.parseColor("#4A148C"),
                            imageCornerPx = 28f
                        )
                    }
                }
            }
        }

        fun updateWidgetDataAndRefresh(
            context: Context,
            coupleTitle: String,
            daysText: String,
            moodText: String,
            weatherText: String,
            petStatusLine: String = "🐾 Mascota cuidada",
            petEmoji: String = "🐥",
            petTitle: String = "Pío · Bebé Tierno",
            petBars: String = "🍓 Pancita 80% · 💖 Amor 85%",
            reunionBadge: String = "✈️ —",
            bothMoods: String = moodText,
            noteItCaption: String = "💖 Dibujo / Foto NoteIt",
            latestNoteItBase64: String? = null,
            exactDaysCount: Long = 1L,
            anniversaryMillis: Long = 0L,
            reunionMillis: Long = 0L,
            isLoggedIn: Boolean = true,
            hasCouple: Boolean = false,
            myInitials: String = "TÚ",
            partnerInitials: String = "❤️",
            partnerName: String = "Mi Amor",
            partnerLastSeen: String = "Conectados",
            partnerAvatarBase64: String? = null,
            selfAvatarBase64: String? = null,
            distanceKm: Double = -1.0,
            selfCity: String = "",
            partnerCity: String = "",
            locationUpdatedAtMillis: Long = 0L,
            lastMessageSender: String = "",
            lastMessagePreview: String = "",
            lastMessageAtMillis: Long = 0L,
            themeKey: String = "rose_classic",
            bondMode: String = "couple",
            selfName: String = "Tú",
            selfMoodEmoji: String = "🥰",
            selfMoodLabel: String = "Feliz",
            selfMoodNote: String = "",
            selfMoodAtMillis: Long = 0L,
            partnerMoodEmoji: String = "💌",
            partnerMoodLabel: String = "Pensando en ti",
            partnerMoodNote: String = "",
            partnerMoodAtMillis: Long = 0L
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString(KEY_COUPLE_TITLE, coupleTitle)
                .putString(KEY_DAYS, daysText)
                .putString(KEY_MOOD, moodText)
                .putString(KEY_WEATHER, weatherText)
                .putString(KEY_PET_STATUS, petStatusLine)
                .putString(KEY_PET_EMOJI, petEmoji)
                .putString(KEY_PET_TITLE, petTitle)
                .putString(KEY_PET_BARS, petBars)
                .putString(KEY_REUNION_BADGE, reunionBadge)
                .putString(KEY_BOTH_MOODS, bothMoods)
                .putString(KEY_NOTEIT_CAPTION, noteItCaption)
                .putLong(KEY_DAYS_EXACT_COUNT, exactDaysCount)
                .putLong(KEY_ANNIVERSARY_MILLIS, anniversaryMillis)
                .putLong(KEY_REUNION_MILLIS, reunionMillis)
                .putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
                .putBoolean(KEY_HAS_COUPLE, hasCouple)
                .putString(KEY_MY_INITIALS, myInitials)
                .putString(KEY_PARTNER_INITIALS, partnerInitials)
                .putString(KEY_PARTNER_NAME, partnerName)
                .putString(KEY_PARTNER_LAST_SEEN, partnerLastSeen)
                .putString(KEY_SELF_AVATAR_B64, selfAvatarBase64.orEmpty())
                .putString(KEY_PARTNER_AVATAR_B64, partnerAvatarBase64.orEmpty())
                .putString(KEY_DISTANCE_KM, distanceKm.toString())
                .putString(KEY_SELF_CITY, selfCity)
                .putString(KEY_PARTNER_CITY, partnerCity)
                .putLong(KEY_LOCATION_UPDATED_AT, locationUpdatedAtMillis)
                .putString(KEY_LAST_MSG_SENDER, lastMessageSender)
                .putString(KEY_LAST_MSG_PREVIEW, lastMessagePreview)
                .putLong(KEY_LAST_MSG_AT, lastMessageAtMillis)
                .putString(KEY_THEME_KEY, themeKey)
                .putString(KEY_BOND_MODE, bondMode)
                .putString(KEY_SELF_NAME, selfName)
                .putString(KEY_SELF_MOOD_EMOJI, selfMoodEmoji)
                .putString(KEY_SELF_MOOD_LABEL, selfMoodLabel)
                .putString(KEY_SELF_MOOD_NOTE, selfMoodNote)
                .putLong(KEY_SELF_MOOD_AT, selfMoodAtMillis)
                .putString(KEY_PARTNER_MOOD_EMOJI, partnerMoodEmoji)
                .putString(KEY_PARTNER_MOOD_LABEL, partnerMoodLabel)
                .putString(KEY_PARTNER_MOOD_NOTE, partnerMoodNote)
                .putLong(KEY_PARTNER_MOOD_AT, partnerMoodAtMillis)
                .commit()

            if (!latestNoteItBase64.isNullOrBlank()) {
                ImageAndDrawingCodec.saveWidgetSnapshot(context, latestNoteItBase64)
            }

            refreshAllWidgets(context)
        }

        fun clearSessionData(context: Context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .putBoolean(KEY_HAS_COUPLE, false)
                .putString(KEY_COUPLE_TITLE, "✨ Amor Diario")
                .putString(KEY_DAYS, "💞 Vincula a tu pareja")
                .putString(KEY_MOOD, "🔒 Inicia sesión para sincronizar")
                .putString(KEY_BOTH_MOODS, "🔒 Inicia sesión para sincronizar")
                .putString(KEY_WEATHER, "—")
                .putString(KEY_PET_EMOJI, "🐾")
                .putString(KEY_PET_TITLE, "Tu mascota espera")
                .putString(KEY_PET_STATUS, "🐾 Abre Amor Diario")
                .putString(KEY_PET_BARS, "Sin sesión activa")
                .putString(KEY_REUNION_BADGE, "✈️ —")
                .putString(KEY_NOTEIT_CAPTION, "🔒 Inicia sesión para ver NoteIt")
                .putLong(KEY_ANNIVERSARY_MILLIS, 0L)
                .putLong(KEY_REUNION_MILLIS, 0L)
                .putLong(KEY_DAYS_EXACT_COUNT, 0L)
                .putString(KEY_PARTNER_NAME, "Tu pareja")
                .putString(KEY_PARTNER_LAST_SEEN, "Sin sesión activa")
                .putString(KEY_SELF_AVATAR_B64, "")
                .putString(KEY_PARTNER_AVATAR_B64, "")
                .putString(KEY_DISTANCE_KM, "-1.0")
                .putString(KEY_SELF_CITY, "")
                .putString(KEY_PARTNER_CITY, "")
                .putLong(KEY_LOCATION_UPDATED_AT, 0L)
                .putString(KEY_LAST_MSG_SENDER, "")
                .putString(KEY_LAST_MSG_PREVIEW, "")
                .putLong(KEY_LAST_MSG_AT, 0L)
                .putString(KEY_HEARTBEAT_FEEDBACK, "")
                .putLong(KEY_HEARTBEAT_SENT_AT, 0L)
                .putString(KEY_SELF_NAME, "Tú")
                .putString(KEY_SELF_MOOD_EMOJI, "🔒")
                .putString(KEY_SELF_MOOD_LABEL, "Sin sesión activa")
                .putString(KEY_SELF_MOOD_NOTE, "")
                .putLong(KEY_SELF_MOOD_AT, 0L)
                .putString(KEY_PARTNER_MOOD_EMOJI, "🔒")
                .putString(KEY_PARTNER_MOOD_LABEL, "Sin sesión activa")
                .putString(KEY_PARTNER_MOOD_NOTE, "")
                .putLong(KEY_PARTNER_MOOD_AT, 0L)
                .putString(KEY_MOOD_WIDGET_FEEDBACK, "")
                .putLong(KEY_MOOD_WIDGET_FEEDBACK_AT, 0L)
                .commit()
            refreshAllWidgets(context)
        }

        fun refreshAllWidgets(context: Context) {
            val appCtx = context.applicationContext
            val manager = AppWidgetManager.getInstance(appCtx)
            val amorIds = manager.getAppWidgetIds(ComponentName(appCtx, AmorWidgetProvider::class.java))
            for (id in amorIds) {
                updateSingleWidget(appCtx, manager, id)
            }
            NoteItPhotoWidgetProvider.refreshAll(appCtx, manager)
            PetAndMoodWidgetProvider.refreshAll(appCtx, manager)
            DaysTogetherWidgetProvider.refreshAll(appCtx, manager)
            PhotoLoveCounterWidgetProvider.refreshAll(appCtx, manager)
            glanceScope.launch {
                try {
                    CoupleDaysGlanceWidget().updateAll(appCtx)
                    DistanceMessageGlanceWidget().updateAll(appCtx)
                    QuickHeartbeatGlanceWidget().updateAll(appCtx)
                    AnniversaryCountdownGlanceWidget().updateAll(appCtx)
                    LatestMoodGlanceWidget().updateAll(appCtx)
                    FavoriteAnimalSoundsGlanceWidget().updateAll(appCtx)
                } catch (_: Throwable) {
                    // Ignore when launcher host is not ready
                }
            }
        }

        fun pinToHomeScreen(context: Context): Boolean {
            return pinProvider(context, AmorWidgetProvider::class.java)
        }

        fun pinProvider(context: Context, providerClass: Class<out AppWidgetProvider>): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, providerClass)
            return manager.requestPinAppWidget(provider, null, null)
        }

        fun createLaunchPendingIntent(
            context: Context,
            requestCode: Int,
            openTab: String? = null
        ): PendingIntent {
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                action = "com.example.amordiario.WIDGET_${openTab ?: "home"}_$requestCode"
                if (!openTab.isNullOrBlank()) {
                    putExtra(EXTRA_OPEN_TAB, openTab)
                }
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
            val hasCouple = prefs.getBoolean(KEY_HAS_COUPLE, false)
            val coupleTitle = if (isLoggedIn) {
                prefs.getString(KEY_COUPLE_TITLE, "✨ Amor Diario") ?: "✨ Amor Diario"
            } else "✨ Amor Diario"
            val daysText = when {
                !isLoggedIn -> "🔒 Toca para iniciar sesión"
                !hasCouple -> "💞 Vincula a tu pareja por @usuario"
                else -> prefs.getString(KEY_DAYS, "❤️ Contando días juntos") ?: "❤️ Contando días juntos"
            }
            val moodText = when {
                !isLoggedIn -> "Sin sesión activa"
                !hasCouple -> "Esperando vínculo..."
                else -> prefs.getString(KEY_MOOD, "🥰 Tu vínculo te piensa hoy") ?: "🥰 Tu vínculo te piensa hoy"
            }
            val weatherText = if (isLoggedIn && hasCouple) {
                prefs.getString(KEY_WEATHER, "—") ?: "—"
            } else "Sin conexión sincronizada"
            val petLine = if (isLoggedIn && hasCouple) {
                prefs.getString(KEY_PET_STATUS, "🐾 Pío · Etapa 1") ?: "🐾 Pío · Etapa 1"
            } else "🐾 Abre la app para comenzar"
            val themeKey = prefs.getString(KEY_THEME_KEY, AmorThemePreset.ROSE_CLASSIC.key)
                ?: AmorThemePreset.ROSE_CLASSIC.key
            val style = remoteStyleForTheme(themeKey, R.drawable.widget_bg_romantic)

            val views = RemoteViews(context.packageName, R.layout.widget_amor_diario)
            views.setInt(R.id.widget_root, "setBackgroundResource", style.bgRes)
            views.setTextViewText(R.id.widget_couple_title, coupleTitle)
            views.setTextColor(R.id.widget_couple_title, style.titleColor)
            views.setTextViewText(R.id.widget_days_together, daysText)
            views.setTextColor(R.id.widget_days_together, style.accentColor)
            views.setTextViewText(R.id.widget_partner_mood, moodText)
            views.setTextColor(R.id.widget_partner_mood, style.bodyColor)
            views.setTextViewText(R.id.widget_partner_weather, weatherText)
            views.setTextColor(R.id.widget_partner_weather, style.bodyColor)
            views.setTextViewText(R.id.widget_pet_status, petLine)
            views.setTextColor(R.id.widget_pet_status, style.accentColor)

            val noteItBitmap = ImageAndDrawingCodec.loadWidgetSnapshotBitmap(context)
            if (noteItBitmap != null) {
                val rounded = ImageAndDrawingCodec.clipToRoundedBitmap(
                    noteItBitmap,
                    cornerRadiusPx = style.imageCornerPx,
                    targetSizePx = 280
                )
                views.setImageViewBitmap(R.id.widget_noteit_image, rounded)
            } else {
                views.setImageViewResource(R.id.widget_noteit_image, R.drawable.ic_launcher_foreground)
            }

            views.setOnClickPendingIntent(
                R.id.widget_root,
                createLaunchPendingIntent(context, appWidgetId, openTab = "home")
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
