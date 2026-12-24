package com.example.amordiario.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import com.example.amordiario.R
import com.example.amordiario.util.ImageAndDrawingCodec

class NoteItPhotoWidgetProvider : AppWidgetProvider() {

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
            val ids = manager.getAppWidgetIds(ComponentName(context, NoteItPhotoWidgetProvider::class.java))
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
            val title = if (isLoggedIn) {
                prefs.getString(AmorWidgetProvider.KEY_COUPLE_TITLE, "🎨 NoteIt Amor Diario") ?: "🎨 NoteIt Amor Diario"
            } else "🎨 NoteIt Amor Diario"
            val caption = when {
                !isLoggedIn -> "🔒 Toca para iniciar sesión"
                !hasCouple -> "💞 Vincula a tu pareja para compartir NoteIt"
                else -> prefs.getString(AmorWidgetProvider.KEY_NOTEIT_CAPTION, "💖 Toca para dibujar o enviar foto")
                    ?: "💖 Toca para dibujar o enviar foto"
            }
            val themeKey = prefs.getString(AmorWidgetProvider.KEY_THEME_KEY, "rose_classic") ?: "rose_classic"
            val style = AmorWidgetProvider.remoteStyleForTheme(themeKey, R.drawable.widget_bg_noteit)

            val views = RemoteViews(context.packageName, R.layout.widget_noteit_photo)
            views.setInt(R.id.widget_noteit_root, "setBackgroundResource", style.bgRes)
            views.setTextViewText(R.id.widget_noteit_header, title)
            views.setTextColor(R.id.widget_noteit_header, style.titleColor)
            views.setTextViewText(R.id.widget_noteit_caption, caption)
            views.setTextColor(R.id.widget_noteit_caption, style.bodyColor)

            val bitmap = ImageAndDrawingCodec.loadWidgetSnapshotBitmap(context)
            if (bitmap != null) {
                val rounded = ImageAndDrawingCodec.clipToRoundedBitmap(
                    bitmap,
                    cornerRadiusPx = style.imageCornerPx,
                    targetSizePx = 480
                )
                views.setImageViewBitmap(R.id.widget_noteit_full_image, rounded)
            } else {
                views.setImageViewResource(R.id.widget_noteit_full_image, R.drawable.ic_launcher_foreground)
            }

            views.setOnClickPendingIntent(
                R.id.widget_noteit_root,
                AmorWidgetProvider.createLaunchPendingIntent(context, 4000 + appWidgetId, openTab = "chat")
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
