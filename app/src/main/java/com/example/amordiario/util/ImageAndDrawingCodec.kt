package com.example.amordiario.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import kotlin.math.min

enum class PhotoFilterPreset(val label: String, val emoji: String) {
    ORIGINAL("Original", "✨"),
    WARM("Cálido", "🌅"),
    BW("B&N", "🎞️"),
    VINTAGE("Vintage", "📜"),
    DREAMY("Soñado", "🌸")
}

enum class CanvasPaperStyle(val label: String, val colorInt: Int, val hasGrid: Boolean = false) {
    WHITE("Blanco", Color.WHITE),
    CREAM("Crema", Color.parseColor("#FFF8EE")),
    ROSE("Rosa", Color.parseColor("#FFEBF2")),
    NIGHT("Noche", Color.parseColor("#1A1328")),
    GRID("Cuaderno", Color.parseColor("#FAF6F0"), hasGrid = true)
}

data class NormPoint(val x: Float, val y: Float)

data class DrawingStroke(
    val points: List<NormPoint>,
    val colorInt: Int,
    val widthNorm: Float,
    val isHighlighter: Boolean = false,
    val isEraser: Boolean = false
)

data class PlacedSticker(
    val emoji: String,
    val x: Float,
    val y: Float,
    val scale: Float = 1f
)

object ImageAndDrawingCodec {

    fun buildColorMatrixValues(
        filter: PhotoFilterPreset,
        brightness: Float,
        contrast: Float
    ): FloatArray {
        val cm = ColorMatrix()
        when (filter) {
            PhotoFilterPreset.ORIGINAL -> Unit
            PhotoFilterPreset.BW -> cm.setSaturation(0f)
            PhotoFilterPreset.WARM -> cm.set(
                floatArrayOf(
                    1.12f, 0f, 0f, 0f, 12f,
                    0f, 1.03f, 0f, 0f, 4f,
                    0f, 0f, 0.88f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilterPreset.VINTAGE -> {
                val sep = ColorMatrix()
                sep.setSaturation(0.35f)
                val warm = ColorMatrix(
                    floatArrayOf(
                        1.15f, 0.08f, 0f, 0f, 14f,
                        0f, 1.02f, 0f, 0f, 6f,
                        0f, 0f, 0.80f, 0f, -6f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                cm.postConcat(sep)
                cm.postConcat(warm)
            }
            PhotoFilterPreset.DREAMY -> cm.set(
                floatArrayOf(
                    1.08f, 0.04f, 0.04f, 0f, 18f,
                    0.02f, 1.04f, 0.04f, 0f, 12f,
                    0.04f, 0.02f, 1.12f, 0f, 18f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        }

        val scale = contrast.coerceIn(0.6f, 1.6f)
        val translate = (-0.5f * scale + 0.5f) * 255f + (brightness * 255f)
        val adjust = ColorMatrix(
            floatArrayOf(
                scale, 0f, 0f, 0f, translate,
                0f, scale, 0f, 0f, translate,
                0f, 0f, scale, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        cm.postConcat(adjust)
        return cm.array
    }

    fun decodeSampledBitmapFromUri(context: Context, uri: Uri, maxDim: Int = 720): Bitmap? {
        return try {
            val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val w = info.size.width
                    val h = info.size.height
                    val largest = max(w, h)
                    if (largest > maxDim) {
                        val ratio = maxDim.toFloat() / largest.toFloat()
                        decoder.setTargetSize(
                            max(1, (w * ratio).toInt()),
                            max(1, (h * ratio).toInt())
                        )
                    }
                    decoder.isMutableRequired = true
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                var sampleSize = 1
                val largest = max(boundsOpts.outWidth, boundsOpts.outHeight)
                while (largest / sampleSize > maxDim * 2) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                }
            } ?: return null

            scaleBitmapDown(raw, maxDim)
        } catch (_: Exception) {
            null
        }
    }

    private fun scaleBitmapDown(src: Bitmap, maxDim: Int): Bitmap {
        val largest = max(src.width, src.height)
        if (largest <= maxDim) return src
        val ratio = maxDim.toFloat() / largest.toFloat()
        return Bitmap.createScaledBitmap(
            src,
            max(1, (src.width * ratio).toInt()),
            max(1, (src.height * ratio).toInt()),
            true
        )
    }

    fun decodeBase64ToBitmap(base64: String?): Bitmap? {
        if (base64.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Throwable) {
            null
        }
    }

    fun encodeBitmapToBase64(bitmap: Bitmap, maxDim: Int = 540, maxBase64Chars: Int = 250_000): String? {
        return try {
            val scaled = scaleBitmapDown(bitmap, maxDim)
            var quality = 78
            var encoded: String
            do {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                quality -= 10
            } while (encoded.length > maxBase64Chars && quality >= 28)

            if (encoded.length > maxBase64Chars) null else encoded
        } catch (_: Throwable) {
            null
        }
    }

    fun saveWidgetSnapshot(context: Context, base64Image: String) {
        try {
            val bytes = Base64.decode(base64Image, Base64.DEFAULT)
            val file = File(context.filesDir, "widget_noteit_latest.jpg")
            file.writeBytes(bytes)
        } catch (_: Exception) {
        }
    }

    fun loadWidgetSnapshotBitmap(context: Context): Bitmap? {
        return try {
            val file = File(context.filesDir, "widget_noteit_latest.jpg")
            if (!file.exists()) return null
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Throwable) {
            null
        }
    }

    fun clipToRoundedBitmap(src: Bitmap, cornerRadiusPx: Float = 28f, targetSizePx: Int = 360): Bitmap {
        val scaled = scaleBitmapDown(src, targetSizePx)
        val out = Bitmap.createBitmap(scaled.width, scaled.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = RectF(0f, 0f, scaled.width.toFloat(), scaled.height.toFloat())
        val path = Path().apply {
            addRoundRect(rect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)
        }
        canvas.clipPath(path)
        canvas.drawBitmap(scaled, 0f, 0f, paint)
        return out
    }

    fun renderNoteItArtworkBitmap(
        photoBitmap: Bitmap?,
        paperStyle: CanvasPaperStyle,
        photoFilter: PhotoFilterPreset,
        rotationDegrees: Int,
        brightness: Float,
        contrast: Float,
        strokes: List<DrawingStroke>,
        stickers: List<PlacedSticker>,
        captionText: String,
        captionColorInt: Int,
        sizePx: Int = 640
    ): Bitmap {
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val w = sizePx.toFloat()
        val h = sizePx.toFloat()

        // 1. Background paper
        canvas.drawColor(paperStyle.colorInt)
        if (paperStyle.hasGrid && photoBitmap == null) {
            val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E3D9CC")
                strokeWidth = 2f
            }
            val step = w / 16f
            var pos = step
            while (pos < w) {
                canvas.drawLine(pos, 0f, pos, h, gridPaint)
                canvas.drawLine(0f, pos, w, pos, gridPaint)
                pos += step
            }
        }

        // 2. Edited Photo Layer
        if (photoBitmap != null) {
            val rotated = if (rotationDegrees % 360 != 0) {
                val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
                Bitmap.createBitmap(photoBitmap, 0, 0, photoBitmap.width, photoBitmap.height, matrix, true)
            } else {
                photoBitmap
            }

            val scale = max(w / rotated.width.toFloat(), h / rotated.height.toFloat())
            val drawW = rotated.width * scale
            val drawH = rotated.height * scale
            val left = (w - drawW) / 2f
            val top = (h - drawH) / 2f
            val dest = RectF(left, top, left + drawW, top + drawH)

            val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(
                    buildColorMatrixValues(photoFilter, brightness, contrast)
                )
            }
            canvas.drawBitmap(rotated, null, dest, photoPaint)
        }

        // 3. Freehand Strokes Layer
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        strokes.forEach { stroke ->
            if (stroke.points.isEmpty()) return@forEach
            val baseColor = if (stroke.isEraser) paperStyle.colorInt else stroke.colorInt
            strokePaint.color = if (stroke.isHighlighter) {
                Color.argb(115, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
            } else {
                baseColor
            }
            strokePaint.strokeWidth = max(3f, stroke.widthNorm * min(w, h))

            if (stroke.points.size == 1) {
                val pt = stroke.points.first()
                val dotPaint = Paint(strokePaint).apply { style = Paint.Style.FILL }
                canvas.drawCircle(pt.x * w, pt.y * h, strokePaint.strokeWidth / 2f, dotPaint)
            } else {
                val path = Path()
                path.moveTo(stroke.points.first().x * w, stroke.points.first().y * h)
                for (i in 1 until stroke.points.size) {
                    val p = stroke.points[i]
                    path.lineTo(p.x * w, p.y * h)
                }
                canvas.drawPath(path, strokePaint)
            }
        }

        // 4. Placed Stickers Layer
        val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
        }
        stickers.forEach { st ->
            stickerPaint.textSize = w * 0.11f * st.scale
            val cx = st.x * w
            val cy = st.y * h + stickerPaint.textSize * 0.35f
            canvas.drawText(st.emoji, cx, cy, stickerPaint)
        }

        // 5. Text Caption Layer
        val trimmedCaption = captionText.trim()
        if (trimmedCaption.isNotEmpty()) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = captionColorInt
                textSize = w * 0.062f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                setShadowLayer(6f, 0f, 2f, Color.argb(160, 0, 0, 0))
            }
            val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(120, 15, 10, 22)
            }
            val bannerTop = h * 0.80f
            val bannerBottom = h * 0.94f
            canvas.drawRoundRect(
                RectF(w * 0.06f, bannerTop, w * 0.94f, bannerBottom),
                24f,
                24f,
                bannerPaint
            )
            canvas.drawText(
                trimmedCaption.take(42),
                w / 2f,
                (bannerTop + bannerBottom) / 2f + textPaint.textSize * 0.35f,
                textPaint
            )
        }

        return output
    }
}
