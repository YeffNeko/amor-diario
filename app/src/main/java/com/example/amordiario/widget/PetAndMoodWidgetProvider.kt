package com.example.amordiario.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import com.example.amordiario.R

class PetAndMoodWidgetProvider : AppWidgetProvider() {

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
        fun refreshAll(context: Context, manager: AppWidgetManager = AppWidgetManager.getInstance(context)) {
            val ids = manager.getAppWidgetIds(ComponentName(context, PetAndMoodWidgetProvider::class.java))
            for (id in ids) {
                updateSingleWidget(context, manager, id)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(AmorWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)
            val petEmoji = prefs.getString(AmorWidgetProvider.KEY_PET_EMOJI, "🐥") ?: "🐥"
            val petTitle = prefs.getString(AmorWidgetProvider.KEY_PET_TITLE, "Pío · Bebé Tierno") ?: "Pío · Bebé Tierno"
            val petBars = prefs.getString(AmorWidgetProvider.KEY_PET_BARS, "🍓 Pancita 80% · 💖 Amor 85%")
                ?: "🍓 Pancita 80% · 💖 Amor 85%"
            val reunionBadge = prefs.getString(AmorWidgetProvider.KEY_REUNION_BADGE, "✈️ 14d") ?: "✈️ 14d"
            val bothMoods = prefs.getString(AmorWidgetProvider.KEY_BOTH_MOODS, "🥰 Conectados hoy") ?: "🥰 Conectados hoy"
            val weatherText = prefs.getString(AmorWidgetProvider.KEY_WEATHER, "🌤️ Clima real sincronizado")
                ?: "🌤️ Clima real sincronizado"
            val themeKey = prefs.getString(AmorWidgetProvider.KEY_THEME_KEY, "rose_classic") ?: "rose_classic"
            val style = AmorWidgetProvider.remoteStyleForTheme(themeKey, R.drawable.widget_bg_pet)

            val views = RemoteViews(context.packageName, R.layout.widget_pet_mood)
            views.setInt(R.id.widget_pet_root, "setBackgroundResource", style.bgRes)
            views.setTextViewText(R.id.widget_pet_emoji, petEmoji)
            views.setTextViewText(R.id.widget_pet_title, petTitle)
            views.setTextColor(R.id.widget_pet_title, style.titleColor)
            views.setTextViewText(R.id.widget_pet_bars, petBars)
            views.setTextColor(R.id.widget_pet_bars, style.accentColor)
            views.setTextViewText(R.id.widget_reunion_badge, reunionBadge)
            views.setTextColor(R.id.widget_reunion_badge, style.accentColor)
            views.setTextViewText(R.id.widget_both_moods, bothMoods)
            views.setTextColor(R.id.widget_both_moods, style.titleColor)
            views.setTextViewText(R.id.widget_pet_weather_line, weatherText)
            views.setTextColor(R.id.widget_pet_weather_line, style.bodyColor)

            views.setOnClickPendingIntent(
                R.id.widget_pet_root,
                AmorWidgetProvider.createLaunchPendingIntent(context, 7000 + appWidgetId, openTab = "pet")
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
