package com.example.amordiario.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.amordiario.MainActivity
import com.example.amordiario.R
import com.example.amordiario.util.ImageAndDrawingCodec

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
            reunionBadge: String = "✈️ 14d",
            bothMoods: String = moodText,
            noteItCaption: String = "💖 Dibujo / Foto NoteIt",
            latestNoteItBase64: String? = null,
            exactDaysCount: Long = 1L,
            anniversaryMillis: Long = 0L,
            reunionMillis: Long = 0L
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
                .apply()

            if (!latestNoteItBase64.isNullOrBlank()) {
                ImageAndDrawingCodec.saveWidgetSnapshot(context, latestNoteItBase64)
            }

            val manager = AppWidgetManager.getInstance(context)
            val amorIds = manager.getAppWidgetIds(ComponentName(context, AmorWidgetProvider::class.java))
            for (id in amorIds) {
                updateSingleWidget(context, manager, id)
            }
            NoteItPhotoWidgetProvider.refreshAll(context, manager)
            PetAndMoodWidgetProvider.refreshAll(context, manager)
            DaysTogetherWidgetProvider.refreshAll(context, manager)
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

        fun createLaunchPendingIntent(context: Context, requestCode: Int): PendingIntent {
            val launchIntent = Intent(context, MainActivity::class.java).apply {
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
            val coupleTitle = prefs.getString(KEY_COUPLE_TITLE, "💖 Amor Diario") ?: "💖 Amor Diario"
            val daysText = prefs.getString(KEY_DAYS, "❤️ Contando días juntos") ?: "❤️ Contando días juntos"
            val moodText = prefs.getString(KEY_MOOD, "🥰 Tu pareja te piensa hoy") ?: "🥰 Tu pareja te piensa hoy"
            val weatherText = prefs.getString(KEY_WEATHER, "🌤️ Clima real sincronizado") ?: "🌤️ Clima real sincronizado"
            val petLine = prefs.getString(KEY_PET_STATUS, "🐾 Pío · Etapa 1") ?: "🐾 Pío · Etapa 1"

            val views = RemoteViews(context.packageName, R.layout.widget_amor_diario)
            views.setTextViewText(R.id.widget_couple_title, coupleTitle)
            views.setTextViewText(R.id.widget_days_together, daysText)
            views.setTextViewText(R.id.widget_partner_mood, moodText)
            views.setTextViewText(R.id.widget_partner_weather, weatherText)
            views.setTextViewText(R.id.widget_pet_status, petLine)

            val noteItBitmap = ImageAndDrawingCodec.loadWidgetSnapshotBitmap(context)
            if (noteItBitmap != null) {
                val rounded = ImageAndDrawingCodec.clipToRoundedBitmap(noteItBitmap, cornerRadiusPx = 28f, targetSizePx = 280)
                views.setImageViewBitmap(R.id.widget_noteit_image, rounded)
            } else {
                views.setImageViewResource(R.id.widget_noteit_image, R.drawable.ic_launcher_foreground)
            }

            views.setOnClickPendingIntent(R.id.widget_root, createLaunchPendingIntent(context, appWidgetId))
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
