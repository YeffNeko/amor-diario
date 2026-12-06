package com.example.amordiario.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.amordiario.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max

class DaysTogetherWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_DATE_CHANGED || intent.action == Intent.ACTION_TIME_CHANGED) {
            refreshAll(context)
        }
    }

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
            val ids = manager.getAppWidgetIds(ComponentName(context, DaysTogetherWidgetProvider::class.java))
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
            val coupleTitle = prefs.getString(AmorWidgetProvider.KEY_COUPLE_TITLE, "💖 Amor Diario")
                ?: "💖 Amor Diario"
            val anniversaryMillis = prefs.getLong(AmorWidgetProvider.KEY_ANNIVERSARY_MILLIS, 0L)
            val reunionMillis = prefs.getLong(AmorWidgetProvider.KEY_REUNION_MILLIS, 0L)
            val fallbackDaysCount = prefs.getLong(AmorWidgetProvider.KEY_DAYS_EXACT_COUNT, 1L)

            val now = System.currentTimeMillis()
            val exactDays = if (anniversaryMillis > 0L) {
                max(1L, TimeUnit.MILLISECONDS.toDays(now - anniversaryMillis))
            } else {
                max(1L, fallbackDaysCount)
            }

            val sinceText = if (anniversaryMillis > 0L) {
                val formatter = SimpleDateFormat("dd MMM yyyy", Locale("es", "ES"))
                "Desde ${formatter.format(Date(anniversaryMillis))}"
            } else {
                "Nuestra historia de amor"
            }

            val footerText = if (reunionMillis > 0L) {
                val daysLeft = max(0L, TimeUnit.MILLISECONDS.toDays(reunionMillis - now))
                if (daysLeft == 0L) "💞 ¡Hoy se ven!" else "✈️ Faltan $daysLeft días"
            } else {
                prefs.getString(AmorWidgetProvider.KEY_REUNION_BADGE, "✈️ Amor Diario") ?: "✈️ Amor Diario"
            }

            val views = RemoteViews(context.packageName, R.layout.widget_days_together)
            views.setTextViewText(R.id.widget_days_couple_badge, coupleTitle)
            views.setTextViewText(R.id.widget_days_number, exactDays.toString())
            views.setTextViewText(
                R.id.widget_days_label,
                if (exactDays == 1L) "día juntos ✨" else "días juntos ✨"
            )
            views.setTextViewText(R.id.widget_days_since, sinceText)
            views.setTextViewText(R.id.widget_days_reunion_pill, footerText)

            views.setOnClickPendingIntent(
                R.id.widget_days_root,
                AmorWidgetProvider.createLaunchPendingIntent(context, 9000 + appWidgetId)
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
