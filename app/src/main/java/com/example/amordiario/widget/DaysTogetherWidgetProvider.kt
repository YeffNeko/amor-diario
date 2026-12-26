package com.example.amordiario.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import com.example.amordiario.R
import com.example.amordiario.data.CalendarDateHelper
import java.util.Locale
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
            val config = WidgetCustomStorage.load(context)
            val isLoggedIn = prefs.getBoolean(AmorWidgetProvider.KEY_IS_LOGGED_IN, false)
            val hasCouple = prefs.getBoolean(AmorWidgetProvider.KEY_HAS_COUPLE, false)
            val fallbackTitle = prefs.getString(AmorWidgetProvider.KEY_COUPLE_TITLE, "Amor Diario") ?: "Amor Diario"
            val anniversaryMillis = prefs.getLong(AmorWidgetProvider.KEY_ANNIVERSARY_MILLIS, 0L)
            val reunionMillis = prefs.getLong(AmorWidgetProvider.KEY_REUNION_MILLIS, 0L)
            val fallbackDaysCount = prefs.getLong(AmorWidgetProvider.KEY_DAYS_EXACT_COUNT, 0L)
            val themeKey = prefs.getString(AmorWidgetProvider.KEY_THEME_KEY, "rose_classic") ?: "rose_classic"
            val bondMode = prefs.getString(AmorWidgetProvider.KEY_BOND_MODE, "couple") ?: "couple"
            val style = AmorWidgetProvider.remoteStyleForTheme(themeKey, R.drawable.widget_bg_days_together)
            val palette = WidgetCustomConfig.resolvePalette(config.stylePreset, themeKey)

            val now = System.currentTimeMillis()
            val connected = isLoggedIn && hasCouple
            val exactDays = if (connected && anniversaryMillis > 0L) {
                CalendarDateHelper.daysTogether(anniversaryMillis, now)
            } else if (connected) {
                max(1L, fallbackDaysCount)
            } else {
                0L
            }

            val sinceText = when {
                !isLoggedIn -> "🔒 Toca para iniciar sesión"
                !hasCouple -> "Vincula a tu pareja en la app"
                anniversaryMillis > 0L -> "Desde ${CalendarDateHelper.formatStoredDate(anniversaryMillis, "dd MMM yyyy", Locale("es", "ES"))}"
                else -> if (bondMode == "friends") "Nuestra amistad" else "Nuestra historia"
            }

            val rawReunion = when {
                !isLoggedIn -> ""
                !hasCouple -> ""
                reunionMillis > 0L -> {
                    val daysLeft = CalendarDateHelper.signedDaysUntilReunion(reunionMillis, now) ?: 0L
                    when {
                        daysLeft < 0L -> "✈️ Fecha pasada"
                        daysLeft == 0L -> "✨ ¡Hoy se ven!"
                        else -> "✈️ Faltan $daysLeft días"
                    }
                }
                else -> prefs.getString(AmorWidgetProvider.KEY_REUNION_BADGE, "") ?: ""
            }

            val coupleTitle = WidgetCustomConfig.effectiveTitle(config, fallbackTitle, isLoggedIn)
            val daysNumber = WidgetCustomConfig.effectiveDaysNumber(exactDays, isLoggedIn, hasCouple)
            val unitLabel = WidgetCustomConfig.effectiveDaysUnit(exactDays, isLoggedIn, hasCouple, bondMode, config.showHeartIcon)
            val footerLine = WidgetCustomConfig.effectiveFooterLine(config, sinceText, isLoggedIn, hasCouple)
            val reunionText = WidgetCustomConfig.effectiveReunionBadge(config, rawReunion, isLoggedIn, hasCouple)

            val couplePhoto = WidgetCustomStorage.loadCouplePhoto(context, secondary = false, maxDim = 520)
            val views = RemoteViews(context.packageName, R.layout.widget_days_together)

            val useCustomBackdrop = couplePhoto != null || config.stylePreset != WidgetStylePreset.FOLLOW_APP
            if (useCustomBackdrop) {
                val density = context.resources.displayMetrics.density
                val bgBitmap = WidgetCustomStorage.renderRoundedPhotoCard(
                    photo = couplePhoto,
                    widthPx = 420,
                    heightPx = 360,
                    cornerRadiusPx = config.cornerPreset.radiusDp * density * 1.1f,
                    baseBgArgb = palette.outerBgArgb,
                    scrimColorArgb = palette.scrimArgb,
                    scrimAlpha = config.overlayAlpha,
                    borderArgb = palette.borderArgb,
                    borderWidthPx = 4f
                )
                views.setViewVisibility(R.id.widget_days_bg_photo, View.VISIBLE)
                views.setImageViewBitmap(R.id.widget_days_bg_photo, bgBitmap)
                views.setInt(R.id.widget_days_content, "setBackgroundColor", Color.TRANSPARENT)
            } else {
                views.setViewVisibility(R.id.widget_days_bg_photo, View.GONE)
                views.setInt(R.id.widget_days_content, "setBackgroundResource", style.bgRes)
            }

            val onBgTitle = if (couplePhoto != null) Color.WHITE else palette.titleArgb.toInt()
            val onBgAccent = if (couplePhoto != null) Color.WHITE else palette.primaryArgb.toInt()
            val onBgBody = if (couplePhoto != null) Color.parseColor("#F5E8F0") else palette.bodyArgb.toInt()

            views.setInt(R.id.widget_days_couple_badge, "setBackgroundResource", style.pillRes)
            views.setInt(R.id.widget_days_reunion_pill, "setBackgroundResource", style.pillRes)

            views.setTextViewText(R.id.widget_days_couple_badge, coupleTitle)
            views.setTextColor(R.id.widget_days_couple_badge, onBgTitle)

            views.setViewVisibility(R.id.widget_days_number, if (config.showDaysCounter) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_days_label, if (config.showDaysCounter) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_days_number, daysNumber)
            views.setTextColor(R.id.widget_days_number, onBgAccent)
            views.setTextViewText(R.id.widget_days_label, unitLabel)
            views.setTextColor(R.id.widget_days_label, onBgTitle)

            if (footerLine.isNotBlank()) {
                views.setViewVisibility(R.id.widget_days_since, View.VISIBLE)
                views.setTextViewText(R.id.widget_days_since, footerLine)
                views.setTextColor(R.id.widget_days_since, onBgBody)
            } else {
                views.setViewVisibility(R.id.widget_days_since, View.GONE)
            }

            if (reunionText.isNotBlank()) {
                views.setViewVisibility(R.id.widget_days_reunion_pill, View.VISIBLE)
                views.setTextViewText(R.id.widget_days_reunion_pill, reunionText)
                views.setTextColor(R.id.widget_days_reunion_pill, onBgAccent)
            } else {
                views.setViewVisibility(R.id.widget_days_reunion_pill, View.GONE)
            }

            views.setOnClickPendingIntent(
                R.id.widget_days_root,
                AmorWidgetProvider.createLaunchPendingIntent(context, 9000 + appWidgetId, openTab = "our_love")
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
