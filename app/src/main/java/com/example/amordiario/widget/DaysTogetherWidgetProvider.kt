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
            val isLoggedIn = prefs.getBoolean(AmorWidgetProvider.KEY_IS_LOGGED_IN, false)
            val hasCouple = prefs.getBoolean(AmorWidgetProvider.KEY_HAS_COUPLE, false)
            val coupleTitle = if (isLoggedIn) {
                prefs.getString(AmorWidgetProvider.KEY_COUPLE_TITLE, "✨ Amor Diario") ?: "✨ Amor Diario"
            } else "✨ Amor Diario"
            val anniversaryMillis = prefs.getLong(AmorWidgetProvider.KEY_ANNIVERSARY_MILLIS, 0L)
            val reunionMillis = prefs.getLong(AmorWidgetProvider.KEY_REUNION_MILLIS, 0L)
            val fallbackDaysCount = prefs.getLong(AmorWidgetProvider.KEY_DAYS_EXACT_COUNT, 0L)
            val themeKey = prefs.getString(AmorWidgetProvider.KEY_THEME_KEY, "rose_classic") ?: "rose_classic"
            val bondMode = prefs.getString(AmorWidgetProvider.KEY_BOND_MODE, "couple") ?: "couple"
            val style = AmorWidgetProvider.remoteStyleForTheme(themeKey, R.drawable.widget_bg_days_together)

            val now = System.currentTimeMillis()
            val connected = isLoggedIn && hasCouple
            val exactDays = if (connected && anniversaryMillis > 0L) {
                com.example.amordiario.data.CalendarDateHelper.daysTogether(anniversaryMillis, now)
            } else if (connected) {
                max(1L, fallbackDaysCount)
            } else {
                0L
            }

            val sinceText = when {
                !isLoggedIn -> "🔒 Toca para iniciar sesión"
                !hasCouple -> "Vincula a tu pareja en la app"
                anniversaryMillis > 0L -> "Desde ${com.example.amordiario.data.CalendarDateHelper.formatStoredDate(anniversaryMillis, "dd MMM yyyy", Locale("es", "ES"))}"
                else -> if (bondMode == "friends") "Nuestra amistad" else "Nuestra historia"
            }

            val footerText = when {
                !isLoggedIn -> "✨ Amor Diario"
                !hasCouple -> "Sin vínculo activo"
                reunionMillis > 0L -> {
                    val daysLeft = com.example.amordiario.data.CalendarDateHelper.signedDaysUntilReunion(reunionMillis, now) ?: 0L
                    when {
                        daysLeft < 0L -> "✈️ Fecha pasada"
                        daysLeft == 0L -> "✨ ¡Hoy se ven!"
                        else -> "✈️ Faltan $daysLeft días"
                    }
                }
                else -> prefs.getString(AmorWidgetProvider.KEY_REUNION_BADGE, "✈️ Amor Diario") ?: "✈️ Amor Diario"
            }

            val unitLabel = when {
                !connected -> "días por contar ✨"
                bondMode == "friends" -> if (exactDays == 1L) "día conectados ✨" else "días conectados ✨"
                else -> if (exactDays == 1L) "día juntos ✨" else "días juntos ✨"
            }

            val views = RemoteViews(context.packageName, R.layout.widget_days_together)
            views.setInt(R.id.widget_days_root, "setBackgroundResource", style.bgRes)
            views.setInt(R.id.widget_days_couple_badge, "setBackgroundResource", style.pillRes)
            views.setInt(R.id.widget_days_reunion_pill, "setBackgroundResource", style.pillRes)

            views.setTextViewText(R.id.widget_days_couple_badge, coupleTitle)
            views.setTextColor(R.id.widget_days_couple_badge, style.titleColor)
            views.setTextViewText(R.id.widget_days_number, exactDays.toString())
            views.setTextColor(R.id.widget_days_number, style.accentColor)
            views.setTextViewText(R.id.widget_days_label, unitLabel)
            views.setTextColor(R.id.widget_days_label, style.titleColor)
            views.setTextViewText(R.id.widget_days_since, sinceText)
            views.setTextColor(R.id.widget_days_since, style.bodyColor)
            views.setTextViewText(R.id.widget_days_reunion_pill, footerText)
            views.setTextColor(R.id.widget_days_reunion_pill, style.accentColor)

            views.setOnClickPendingIntent(
                R.id.widget_days_root,
                AmorWidgetProvider.createLaunchPendingIntent(context, 9000 + appWidgetId, openTab = "our_love")
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
