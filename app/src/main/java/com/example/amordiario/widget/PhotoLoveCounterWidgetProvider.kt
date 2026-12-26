package com.example.amordiario.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import android.widget.RemoteViews
import com.example.amordiario.R
import com.example.amordiario.data.CalendarDateHelper
import com.example.amordiario.util.ImageAndDrawingCodec
import java.util.Locale
import kotlin.math.max

class PhotoLoveCounterWidgetProvider : AppWidgetProvider() {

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
            val ids = manager.getAppWidgetIds(ComponentName(context, PhotoLoveCounterWidgetProvider::class.java))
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
            val fallbackDays = prefs.getLong(AmorWidgetProvider.KEY_DAYS_EXACT_COUNT, 0L)
            val themeKey = prefs.getString(AmorWidgetProvider.KEY_THEME_KEY, "rose_classic") ?: "rose_classic"
            val bondMode = prefs.getString(AmorWidgetProvider.KEY_BOND_MODE, "couple") ?: "couple"
            val moodText = prefs.getString(AmorWidgetProvider.KEY_MOOD, "") ?: ""
            val myInitials = prefs.getString(AmorWidgetProvider.KEY_MY_INITIALS, "TÚ") ?: "TÚ"
            val partnerInitials = prefs.getString(AmorWidgetProvider.KEY_PARTNER_INITIALS, "❤️") ?: "❤️"
            val selfAvatarB64 = prefs.getString(AmorWidgetProvider.KEY_SELF_AVATAR_B64, "") ?: ""
            val partnerAvatarB64 = prefs.getString(AmorWidgetProvider.KEY_PARTNER_AVATAR_B64, "") ?: ""

            val now = System.currentTimeMillis()
            val connected = isLoggedIn && hasCouple
            val exactDays = if (connected && anniversaryMillis > 0L) {
                CalendarDateHelper.daysTogether(anniversaryMillis, now)
            } else if (connected) {
                max(1L, fallbackDays)
            } else {
                0L
            }

            val sinceText = when {
                !isLoggedIn -> "Toca para iniciar sesión"
                !hasCouple -> "Vincula a tu pareja en la app"
                anniversaryMillis > 0L -> "Desde ${CalendarDateHelper.formatStoredDate(anniversaryMillis, "dd MMM yyyy", Locale("es", "ES"))}"
                else -> if (bondMode == "friends") "Nuestra amistad" else "Nuestra historia"
            }

            val rawReunion = when {
                !connected -> ""
                reunionMillis > 0L -> {
                    val left = CalendarDateHelper.signedDaysUntilReunion(reunionMillis, now) ?: 0L
                    when {
                        left < 0L -> "✈️ Pasada"
                        left == 0L -> "💞 ¡Hoy!"
                        else -> "✈️ ${left}d"
                    }
                }
                else -> prefs.getString(AmorWidgetProvider.KEY_REUNION_BADGE, "") ?: ""
            }

            val palette = WidgetCustomConfig.resolvePalette(config.stylePreset, themeKey)
            val title = WidgetCustomConfig.effectiveTitle(config, fallbackTitle, isLoggedIn)
            val daysNumber = WidgetCustomConfig.effectiveDaysNumber(exactDays, isLoggedIn, hasCouple)
            val daysUnit = WidgetCustomConfig.effectiveDaysUnit(exactDays, isLoggedIn, hasCouple, bondMode, config.showHeartIcon)
            val footerLine = WidgetCustomConfig.effectiveFooterLine(config, sinceText, isLoggedIn, hasCouple)
            val reunionBadge = WidgetCustomConfig.effectiveReunionBadge(config, rawReunion, isLoggedIn, hasCouple)
            val density = context.resources.displayMetrics.density
            val cornerPx = config.cornerPreset.radiusDp * density

            val mainPhoto = WidgetCustomStorage.loadCouplePhoto(context, secondary = false, maxDim = 560)
                ?: ImageAndDrawingCodec.decodeBase64ToBitmap(partnerAvatarB64)
            val secondaryPhoto = WidgetCustomStorage.loadCouplePhoto(context, secondary = true, maxDim = 320)
                ?: ImageAndDrawingCodec.decodeBase64ToBitmap(selfAvatarB64)

            val views = RemoteViews(context.packageName, R.layout.widget_photo_love_counter)

            when (config.photoLayout) {
                WidgetPhotoLayout.PHOTO_BACKGROUND -> {
                    val bgBitmap = WidgetCustomStorage.renderRoundedPhotoCard(
                        photo = mainPhoto,
                        widthPx = 480,
                        heightPx = 360,
                        cornerRadiusPx = cornerPx * 1.15f,
                        baseBgArgb = palette.outerBgArgb,
                        scrimColorArgb = palette.scrimArgb,
                        scrimAlpha = config.overlayAlpha,
                        borderArgb = palette.borderArgb,
                        borderWidthPx = 4f
                    )
                    views.setImageViewBitmap(R.id.widget_plc_bg_image, bgBitmap)
                    views.setViewVisibility(R.id.widget_plc_photo_overlay, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_plc_polaroid_container, View.GONE)
                    views.setViewVisibility(R.id.widget_plc_dual_container, View.GONE)

                    val onPhotoText = if (mainPhoto != null) Color.WHITE else palette.titleArgb.toInt()
                    val onPhotoSub = if (mainPhoto != null) Color.parseColor("#F5E8F0") else palette.bodyArgb.toInt()
                    val onPhotoAccent = if (mainPhoto != null) Color.WHITE else palette.primaryArgb.toInt()

                    views.setTextViewText(R.id.widget_plc_title_pill, title)
                    views.setTextColor(R.id.widget_plc_title_pill, onPhotoText)

                    if (reunionBadge.isNotBlank()) {
                        views.setViewVisibility(R.id.widget_plc_reunion_pill, View.VISIBLE)
                        views.setTextViewText(R.id.widget_plc_reunion_pill, reunionBadge)
                        views.setTextColor(
                            R.id.widget_plc_reunion_pill,
                            if (mainPhoto != null) Color.WHITE else palette.chipTextArgb.toInt()
                        )
                    } else {
                        views.setViewVisibility(R.id.widget_plc_reunion_pill, View.GONE)
                    }

                    views.setViewVisibility(
                        R.id.widget_plc_counter_group,
                        if (config.showDaysCounter || footerLine.isNotBlank() || (config.showPartnerMood && moodText.isNotBlank())) View.VISIBLE else View.GONE
                    )
                    views.setViewVisibility(R.id.widget_plc_days_number, if (config.showDaysCounter) View.VISIBLE else View.GONE)
                    views.setViewVisibility(R.id.widget_plc_days_label, if (config.showDaysCounter) View.VISIBLE else View.GONE)
                    views.setTextViewText(R.id.widget_plc_days_number, daysNumber)
                    views.setTextColor(R.id.widget_plc_days_number, onPhotoAccent)
                    views.setTextViewText(R.id.widget_plc_days_label, daysUnit)
                    views.setTextColor(R.id.widget_plc_days_label, onPhotoText)

                    if (footerLine.isNotBlank()) {
                        views.setViewVisibility(R.id.widget_plc_caption, View.VISIBLE)
                        views.setTextViewText(R.id.widget_plc_caption, footerLine)
                        views.setTextColor(R.id.widget_plc_caption, onPhotoSub)
                    } else {
                        views.setViewVisibility(R.id.widget_plc_caption, View.GONE)
                    }

                    if (connected && config.showPartnerMood && moodText.isNotBlank()) {
                        views.setViewVisibility(R.id.widget_plc_mood, View.VISIBLE)
                        views.setTextViewText(R.id.widget_plc_mood, moodText)
                        views.setTextColor(R.id.widget_plc_mood, onPhotoSub)
                    } else {
                        views.setViewVisibility(R.id.widget_plc_mood, View.GONE)
                    }
                }

                WidgetPhotoLayout.POLAROID_CARD -> {
                    val frameBg = WidgetCustomStorage.renderRoundedPhotoCard(
                        photo = null,
                        widthPx = 480,
                        heightPx = 440,
                        cornerRadiusPx = cornerPx * 1.15f,
                        baseBgArgb = palette.polaroidFrameArgb,
                        scrimColorArgb = palette.scrimArgb,
                        scrimAlpha = 0f,
                        borderArgb = palette.borderArgb,
                        borderWidthPx = 4f
                    )
                    views.setImageViewBitmap(R.id.widget_plc_bg_image, frameBg)
                    views.setViewVisibility(R.id.widget_plc_photo_overlay, View.GONE)
                    views.setViewVisibility(R.id.widget_plc_polaroid_container, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_plc_dual_container, View.GONE)

                    if (mainPhoto != null) {
                        val framedPhoto = WidgetCustomStorage.renderRoundedPhotoOnly(
                            photo = mainPhoto,
                            widthPx = 440,
                            heightPx = 300,
                            cornerRadiusPx = (cornerPx * 0.6f).coerceAtLeast(10f)
                        )
                        views.setImageViewBitmap(R.id.widget_plc_polaroid_photo, framedPhoto)
                    } else {
                        views.setImageViewResource(R.id.widget_plc_polaroid_photo, R.drawable.ic_launcher_foreground)
                    }

                    views.setTextViewText(R.id.widget_plc_polaroid_title, title)
                    views.setTextColor(R.id.widget_plc_polaroid_title, palette.titleArgb.toInt())

                    val subLine = footerLine.ifBlank { if (connected && config.showPartnerMood) moodText else "" }
                    if (subLine.isNotBlank()) {
                        views.setViewVisibility(R.id.widget_plc_polaroid_caption, View.VISIBLE)
                        views.setTextViewText(R.id.widget_plc_polaroid_caption, subLine)
                        views.setTextColor(R.id.widget_plc_polaroid_caption, palette.bodyArgb.toInt())
                    } else {
                        views.setViewVisibility(R.id.widget_plc_polaroid_caption, View.GONE)
                    }

                    if (config.showDaysCounter) {
                        views.setViewVisibility(R.id.widget_plc_polaroid_days, View.VISIBLE)
                        val heartSuffix = if (config.showHeartIcon) " 💕" else ""
                        views.setTextViewText(R.id.widget_plc_polaroid_days, "${daysNumber}d$heartSuffix")
                        views.setTextColor(R.id.widget_plc_polaroid_days, palette.primaryArgb.toInt())
                    } else {
                        views.setViewVisibility(R.id.widget_plc_polaroid_days, View.GONE)
                    }
                }

                WidgetPhotoLayout.DUAL_AVATAR_COUNTER -> {
                    val cardBg = WidgetCustomStorage.renderRoundedPhotoCard(
                        photo = null,
                        widthPx = 480,
                        heightPx = 360,
                        cornerRadiusPx = cornerPx * 1.15f,
                        baseBgArgb = palette.outerBgArgb,
                        scrimColorArgb = palette.scrimArgb,
                        scrimAlpha = 0f,
                        borderArgb = palette.borderArgb,
                        borderWidthPx = 4f
                    )
                    views.setImageViewBitmap(R.id.widget_plc_bg_image, cardBg)
                    views.setViewVisibility(R.id.widget_plc_photo_overlay, View.GONE)
                    views.setViewVisibility(R.id.widget_plc_polaroid_container, View.GONE)
                    views.setViewVisibility(R.id.widget_plc_dual_container, View.VISIBLE)

                    val leftBmp = secondaryPhoto?.let {
                        WidgetCustomStorage.renderCircularAvatar(it, 150, palette.primaryArgb, 7f)
                    } ?: renderInitialsAvatar(myInitials, 150, palette.primaryArgb, palette.onPrimaryArgb)

                    val rightBmp = mainPhoto?.let {
                        WidgetCustomStorage.renderCircularAvatar(it, 150, palette.primaryArgb, 7f)
                    } ?: renderInitialsAvatar(partnerInitials, 150, palette.primaryArgb, palette.onPrimaryArgb)

                    views.setImageViewBitmap(R.id.widget_plc_dual_left, leftBmp)
                    views.setImageViewBitmap(R.id.widget_plc_dual_right, rightBmp)
                    views.setViewVisibility(R.id.widget_plc_dual_heart, if (config.showHeartIcon) View.VISIBLE else View.GONE)

                    views.setTextViewText(R.id.widget_plc_dual_title, title)
                    views.setTextColor(R.id.widget_plc_dual_title, palette.titleArgb.toInt())

                    if (config.showDaysCounter) {
                        views.setViewVisibility(R.id.widget_plc_dual_days, View.VISIBLE)
                        views.setTextViewText(R.id.widget_plc_dual_days, "$daysNumber $daysUnit")
                        views.setTextColor(R.id.widget_plc_dual_days, palette.primaryArgb.toInt())
                    } else {
                        views.setViewVisibility(R.id.widget_plc_dual_days, View.GONE)
                    }

                    val dualFooter = listOfNotNull(
                        footerLine.takeIf { it.isNotBlank() },
                        reunionBadge.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    if (dualFooter.isNotBlank()) {
                        views.setViewVisibility(R.id.widget_plc_dual_caption, View.VISIBLE)
                        views.setTextViewText(R.id.widget_plc_dual_caption, dualFooter)
                        views.setTextColor(R.id.widget_plc_dual_caption, palette.bodyArgb.toInt())
                    } else {
                        views.setViewVisibility(R.id.widget_plc_dual_caption, View.GONE)
                    }
                }
            }

            views.setOnClickPendingIntent(
                R.id.widget_plc_root,
                AmorWidgetProvider.createLaunchPendingIntent(context, 12000 + appWidgetId, openTab = "our_love")
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun renderInitialsAvatar(
            initials: String,
            sizePx: Int,
            bgArgb: Long,
            textArgb: Long
        ): Bitmap {
            val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val r = sizePx / 2f
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgArgb.toInt() }
            canvas.drawCircle(r, r, r - 3f, bgPaint)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textArgb.toInt()
                textSize = sizePx * 0.36f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val textY = r - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(initials.take(2).ifBlank { "❤️" }, r, textY, textPaint)
            return out
        }
    }
}
