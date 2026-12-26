package com.example.amordiario.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

object WidgetCustomStorage {
    private const val KEY_CUSTOM_CONFIG = "widget_custom_config_v1"
    private const val MAIN_PHOTO_FILE = "widget_couple_photo_main.jpg"
    private const val SECONDARY_PHOTO_FILE = "widget_couple_photo_secondary.jpg"
    private const val MAX_STORED_DIM = 680

    fun load(context: Context): WidgetCustomConfig {
        val prefs = context.getSharedPreferences(AmorWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CUSTOM_CONFIG, null)
        return WidgetCustomConfig.decode(raw)
    }

    fun save(context: Context, config: WidgetCustomConfig): WidgetCustomConfig {
        val clean = WidgetCustomConfig.normalize(config)
        val prefs = context.getSharedPreferences(AmorWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CUSTOM_CONFIG, WidgetCustomConfig.encode(clean)).commit()
        return clean
    }

    fun saveCouplePhoto(context: Context, bitmap: Bitmap, secondary: Boolean = false): Long {
        return try {
            val scaled = scaleDown(bitmap, MAX_STORED_DIM)
            val file = File(context.filesDir, if (secondary) SECONDARY_PHOTO_FILE else MAIN_PHOTO_FILE)
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            System.currentTimeMillis()
        } catch (_: Throwable) {
            0L
        }
    }

    fun loadCouplePhoto(context: Context, secondary: Boolean = false, maxDim: Int = 600): Bitmap? {
        return try {
            val file = File(context.filesDir, if (secondary) SECONDARY_PHOTO_FILE else MAIN_PHOTO_FILE)
            if (!file.exists()) return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sample = 1
            val largest = max(bounds.outWidth, bounds.outHeight)
            while (largest / sample > maxDim * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
            scaleDown(decoded, maxDim)
        } catch (_: Throwable) {
            null
        }
    }

    fun hasCouplePhoto(context: Context, secondary: Boolean = false): Boolean {
        val file = File(context.filesDir, if (secondary) SECONDARY_PHOTO_FILE else MAIN_PHOTO_FILE)
        return file.exists() && file.length() > 0L
    }

    fun deleteCouplePhoto(context: Context, secondary: Boolean = false) {
        try {
            val file = File(context.filesDir, if (secondary) SECONDARY_PHOTO_FILE else MAIN_PHOTO_FILE)
            if (file.exists()) file.delete()
        } catch (_: Throwable) {
        }
    }

    fun renderRoundedPhotoCard(
        photo: Bitmap?,
        widthPx: Int,
        heightPx: Int,
        cornerRadiusPx: Float,
        baseBgArgb: Long,
        scrimColorArgb: Long,
        scrimAlpha: Float,
        borderArgb: Long,
        borderWidthPx: Float = 3f
    ): Bitmap {
        val safeW = widthPx.coerceAtLeast(120)
        val safeH = heightPx.coerceAtLeast(120)
        val out = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val rect = RectF(0f, 0f, safeW.toFloat(), safeH.toFloat())
        val clipPath = Path().apply {
            addRoundRect(rect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(clipPath)

        // Base background color
        canvas.drawColor(baseBgArgb.toInt())

        if (photo != null) {
            val scale = max(safeW.toFloat() / photo.width.toFloat(), safeH.toFloat() / photo.height.toFloat())
            val drawW = photo.width * scale
            val drawH = photo.height * scale
            val left = (safeW - drawW) / 2f
            val top = (safeH - drawH) / 2f
            val dest = RectF(left, top, left + drawW, top + drawH)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(photo, null, dest, paint)

            // Gradient scrim for crisp text legibility (lighter top, stronger bottom)
            val clampedAlpha = WidgetCustomConfig.clampOverlayAlpha(scrimAlpha)
            val r = Color.red(scrimColorArgb.toInt())
            val g = Color.green(scrimColorArgb.toInt())
            val b = Color.blue(scrimColorArgb.toInt())
            val topColor = Color.argb((clampedAlpha * 0.55f * 255).toInt(), r, g, b)
            val midColor = Color.argb((clampedAlpha * 0.28f * 255).toInt(), r, g, b)
            val botColor = Color.argb(((clampedAlpha * 1.35f).coerceAtMost(0.86f) * 255).toInt(), r, g, b)
            val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, safeH.toFloat(),
                    intArrayOf(topColor, midColor, botColor),
                    floatArrayOf(0f, 0.42f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(rect, scrimPaint)
        }
        canvas.restore()

        if (borderWidthPx > 0f) {
            val half = borderWidthPx / 2f
            val strokeRect = RectF(half, half, safeW - half, safeH - half)
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = borderWidthPx
                color = borderArgb.toInt()
            }
            canvas.drawRoundRect(
                strokeRect,
                (cornerRadiusPx - half).coerceAtLeast(2f),
                (cornerRadiusPx - half).coerceAtLeast(2f),
                borderPaint
            )
        }

        return out
    }

    fun renderRoundedPhotoOnly(
        photo: Bitmap,
        widthPx: Int,
        heightPx: Int,
        cornerRadiusPx: Float
    ): Bitmap {
        val safeW = widthPx.coerceAtLeast(64)
        val safeH = heightPx.coerceAtLeast(64)
        val out = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val rect = RectF(0f, 0f, safeW.toFloat(), safeH.toFloat())
        val path = Path().apply {
            addRoundRect(rect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)
        }
        canvas.clipPath(path)
        val scale = max(safeW.toFloat() / photo.width.toFloat(), safeH.toFloat() / photo.height.toFloat())
        val drawW = photo.width * scale
        val drawH = photo.height * scale
        val left = (safeW - drawW) / 2f
        val top = (safeH - drawH) / 2f
        val dest = RectF(left, top, left + drawW, top + drawH)
        canvas.drawBitmap(photo, null, dest, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        return out
    }

    fun renderCircularAvatar(
        photo: Bitmap,
        sizePx: Int,
        borderColorArgb: Long,
        borderWidthPx: Float = 6f
    ): Bitmap {
        val s = sizePx.coerceAtLeast(64)
        val out = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val radius = s / 2f
        val innerRadius = (radius - borderWidthPx).coerceAtLeast(4f)

        val clipPath = Path().apply {
            addCircle(radius, radius, innerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)
        val scale = max(s.toFloat() / photo.width.toFloat(), s.toFloat() / photo.height.toFloat())
        val drawW = photo.width * scale
        val drawH = photo.height * scale
        val dest = RectF((s - drawW) / 2f, (s - drawH) / 2f, (s + drawW) / 2f, (s + drawH) / 2f)
        canvas.drawBitmap(photo, null, dest, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        canvas.restore()

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = borderWidthPx
            color = borderColorArgb.toInt()
        }
        canvas.drawCircle(radius, radius, radius - borderWidthPx / 2f, ringPaint)
        return out
    }

    private fun scaleDown(src: Bitmap, maxDim: Int): Bitmap {
        val largest = max(src.width, src.height)
        if (largest <= maxDim) return src
        val ratio = min(1f, maxDim.toFloat() / largest.toFloat())
        return Bitmap.createScaledBitmap(
            src,
            max(1, (src.width * ratio).toInt()),
            max(1, (src.height * ratio).toInt()),
            true
        )
    }

    fun refreshAllCustomizableWidgets(context: Context) {
        AmorWidgetProvider.refreshAllWidgets(context)
    }
}
