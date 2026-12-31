package com.example.amordiario.wear.watchface

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.SystemClock
import android.text.TextPaint
import android.text.TextUtils
import android.text.format.DateFormat
import android.view.SurfaceHolder
import androidx.wear.watchface.CanvasType
import androidx.wear.watchface.ComplicationSlot
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.DrawMode
import androidx.wear.watchface.Renderer
import androidx.wear.watchface.TapType
import androidx.wear.watchface.WatchFace
import androidx.wear.watchface.WatchFaceService
import androidx.wear.watchface.WatchFaceType
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.complications.ComplicationSlotBounds
import androidx.wear.watchface.complications.DefaultComplicationDataSourcePolicy
import androidx.wear.watchface.complications.SystemDataSources
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.EmptyComplicationData
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.NoDataComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.rendering.CanvasComplicationDrawable
import androidx.wear.watchface.complications.rendering.ComplicationDrawable
import androidx.wear.watchface.style.CurrentUserStyleRepository
import androidx.wear.watchface.style.UserStyleSchema
import androidx.wear.watchface.style.UserStyleSetting
import androidx.wear.watchface.style.WatchFaceLayer
import com.example.amordiario.wear.R
import com.example.amordiario.wear.WearCoupleSnapshot
import com.example.amordiario.wear.WearHaptics
import com.example.amordiario.wear.WearMainActivity
import com.example.amordiario.wear.WearStateStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class AmorDiarioWatchFaceService : WatchFaceService() {

    override fun createUserStyleSchema(): UserStyleSchema {
        val themeSetting = UserStyleSetting.ListUserStyleSetting(
            id = UserStyleSetting.Id(STYLE_THEME_ID),
            resources = resources,
            displayNameResourceId = R.string.style_theme_label,
            descriptionResourceId = R.string.style_theme_desc,
            icon = null,
            options = listOf(
                UserStyleSetting.ListUserStyleSetting.ListOption(
                    id = UserStyleSetting.Option.Id("auto"),
                    resources = resources,
                    displayNameResourceId = R.string.style_theme_auto,
                    screenReaderNameResourceId = R.string.style_theme_auto,
                    icon = null
                ),
                UserStyleSetting.ListUserStyleSetting.ListOption(
                    id = UserStyleSetting.Option.Id("rose_classic"),
                    resources = resources,
                    displayNameResourceId = R.string.style_theme_rose,
                    screenReaderNameResourceId = R.string.style_theme_rose,
                    icon = null
                ),
                UserStyleSetting.ListUserStyleSetting.ListOption(
                    id = UserStyleSetting.Option.Id("pokedex_trainer"),
                    resources = resources,
                    displayNameResourceId = R.string.style_theme_pokedex,
                    screenReaderNameResourceId = R.string.style_theme_pokedex,
                    icon = null
                ),
                UserStyleSetting.ListUserStyleSetting.ListOption(
                    id = UserStyleSetting.Option.Id("fallout_vault3"),
                    resources = resources,
                    displayNameResourceId = R.string.style_theme_pipboy,
                    screenReaderNameResourceId = R.string.style_theme_pipboy,
                    icon = null
                ),
                UserStyleSetting.ListUserStyleSetting.ListOption(
                    id = UserStyleSetting.Option.Id("liquid_glass"),
                    resources = resources,
                    displayNameResourceId = R.string.style_theme_glass,
                    screenReaderNameResourceId = R.string.style_theme_glass,
                    icon = null
                )
            ),
            affectsWatchFaceLayers = listOf(
                WatchFaceLayer.BASE,
                WatchFaceLayer.COMPLICATIONS,
                WatchFaceLayer.COMPLICATIONS_OVERLAY
            )
        )
        return UserStyleSchema(listOf(themeSetting))
    }

    override fun createComplicationSlotsManager(
        currentUserStyleRepository: CurrentUserStyleRepository
    ): ComplicationSlotsManager {
        val complicationDrawable = ComplicationDrawable(this)
        val coupleSlot = ComplicationSlot.createRoundRectComplicationSlotBuilder(
            id = COUPLE_SLOT_ID,
            canvasComplicationFactory = { watchState, listener ->
                CanvasComplicationDrawable(complicationDrawable, watchState, listener)
            },
            supportedTypes = listOf(ComplicationType.LONG_TEXT, ComplicationType.SHORT_TEXT),
            defaultDataSourcePolicy = DefaultComplicationDataSourcePolicy(
                primaryDataSource = ComponentName(this, AmorCoupleComplicationService::class.java),
                primaryDataSourceDefaultType = ComplicationType.LONG_TEXT,
                systemDataSourceFallback = SystemDataSources.DATA_SOURCE_DAY_AND_DATE,
                systemDataSourceFallbackDefaultType = ComplicationType.SHORT_TEXT
            ),
            bounds = ComplicationSlotBounds(RectF(0.14f, 0.66f, 0.86f, 0.86f))
        ).build()

        return ComplicationSlotsManager(
            listOf(coupleSlot),
            currentUserStyleRepository
        )
    }

    override suspend fun createWatchFace(
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): WatchFace {
        runCatching { WearStateStore.load(applicationContext) }
        runCatching { WearStateStore.syncFromDataLayer(applicationContext) }

        val renderer = AmorDiarioCanvasRenderer(
            context = applicationContext,
            surfaceHolder = surfaceHolder,
            watchState = watchState,
            complicationSlotsManager = complicationSlotsManager,
            currentUserStyleRepository = currentUserStyleRepository
        )

        return WatchFace(
            watchFaceType = WatchFaceType.DIGITAL,
            renderer = renderer
        ).setTapListener(object : WatchFace.TapListener {
            override fun onTapEvent(
                tapType: Int,
                tapEvent: androidx.wear.watchface.TapEvent,
                complicationSlot: ComplicationSlot?
            ) {
                if (tapType == TapType.UP) {
                    val tapY = tapEvent.yPos.toFloat()
                    val height = renderer.lastHeight.coerceAtLeast(1)
                    when (WearWatchFaceHelper.resolveTapZone(tapY, height)) {
                        WatchFaceTapZone.QUICK_AFFECTION -> {
                            renderer.triggerPulse()
                            WearHaptics.performHeartbeatPulse(applicationContext)
                            WearStateStore.sendQuickAffection(
                                context = applicationContext,
                                label = applicationContext.getString(R.string.wear_shortcut_affection)
                            ) { connected ->
                                renderer.showAffectionFeedback(connected)
                            }
                        }
                        WatchFaceTapZone.COUPLE_STATUS -> {
                            renderer.triggerPulse()
                            WearHaptics.performSoftTap(applicationContext)
                            runCatching { WearStateStore.syncFromDataLayer(applicationContext) }
                            runCatching {
                                val launchIntent = Intent(applicationContext, WearMainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                }
                                startActivity(launchIntent)
                            }
                        }
                        WatchFaceTapZone.CENTER_PULSE -> {
                            renderer.triggerPulse()
                            WearHaptics.performSoftTap(applicationContext)
                        }
                    }
                }
            }
        })
    }

    private class AmorDiarioCanvasRenderer(
        private val context: Context,
        surfaceHolder: SurfaceHolder,
        private val watchState: WatchState,
        private val complicationSlotsManager: ComplicationSlotsManager,
        private val currentUserStyleRepository: CurrentUserStyleRepository
    ) : Renderer.CanvasRenderer2<AmorDiarioCanvasRenderer.SharedAssets>(
        surfaceHolder = surfaceHolder,
        currentUserStyleRepository = currentUserStyleRepository,
        watchState = watchState,
        canvasType = CanvasType.HARDWARE,
        interactiveDrawModeUpdateDelayMillis = 1000L,
        clearWithBackgroundTintBeforeRenderingHighlightLayer = false
    ) {
        class SharedAssets : Renderer.SharedAssets {
            override fun onDestroy() = Unit
        }

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private var pulseJob: Job? = null
        private var feedbackJob: Job? = null
        @Volatile
        private var pulseStartElapsedMs: Long = SystemClock.elapsedRealtime()
        @Volatile
        private var affectionFeedbackUntilElapsedMs: Long = 0L
        @Volatile
        private var affectionFeedbackText: String = ""
        @Volatile
        private var styleThemeId: String = "auto"
        @Volatile
        private var latestSnapshot: WearCoupleSnapshot = runCatching {
            WearStateStore.load(context)
        }.getOrElse { WearCoupleSnapshot() }
        @Volatile
        var lastHeight: Int = 400
            private set

        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        private val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        private val cardStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        private val heartPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.08f
        }
        private val timePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            fontFeatureSettings = "tnum"
        }
        private val ambientTimePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            fontFeatureSettings = "tnum"
        }
        private val secPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            fontFeatureSettings = "tnum"
        }
        private val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            letterSpacing = 0.04f
        }
        private val coupleTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        }
        private val coupleBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        private val heartPath = Path()
        private val coupleCardRect = RectF()

        private val dateFormatter = DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())

        init {
            scope.launch {
                currentUserStyleRepository.userStyle.collectLatest { style ->
                    val setting = currentUserStyleRepository.schema.rootUserStyleSettings.firstOrNull()
                    if (setting != null) {
                        styleThemeId = style[setting]?.id?.toString() ?: "auto"
                    }
                    invalidate()
                }
            }
            scope.launch {
                WearStateStore.snapshot.collectLatest { snap ->
                    latestSnapshot = snap
                    invalidate()
                }
            }
            scope.launch {
                watchState.isAmbient.collectLatest { ambient ->
                    if (ambient == false) {
                        triggerPulse()
                    } else {
                        pulseJob?.cancel()
                        invalidate()
                    }
                }
            }
        }

        fun triggerPulse() {
            pulseStartElapsedMs = SystemClock.elapsedRealtime()
            pulseJob?.cancel()
            pulseJob = scope.launch {
                while (true) {
                    val elapsed = SystemClock.elapsedRealtime() - pulseStartElapsedMs
                    invalidate()
                    if (elapsed >= WearWatchFaceHelper.PULSE_DURATION_MS ||
                        watchState.isAmbient.value == true
                    ) {
                        break
                    }
                    delay(40L)
                }
            }
        }

        fun showAffectionFeedback(connected: Boolean) {
            affectionFeedbackText = context.getString(
                if (connected) R.string.wear_watchface_affection_sent
                else R.string.wear_watchface_affection_offline
            )
            affectionFeedbackUntilElapsedMs =
                SystemClock.elapsedRealtime() + WearWatchFaceHelper.AFFECTION_FEEDBACK_DURATION_MS
            invalidate()
            feedbackJob?.cancel()
            feedbackJob = scope.launch {
                delay(WearWatchFaceHelper.AFFECTION_FEEDBACK_DURATION_MS + 60L)
                invalidate()
            }
        }

        override suspend fun createSharedAssets(): SharedAssets = SharedAssets()

        override fun onDestroy() {
            pulseJob?.cancel()
            feedbackJob?.cancel()
            scope.cancel()
            super.onDestroy()
        }

        override fun render(
            canvas: Canvas,
            bounds: Rect,
            zonedDateTime: ZonedDateTime,
            sharedAssets: SharedAssets
        ) {
            lastHeight = bounds.height()
            val w = bounds.width().toFloat()
            val h = bounds.height().toFloat()
            val cx = bounds.exactCenterX()
            val cy = bounds.exactCenterY()
            val radius = (minOf(w, h) * 0.5f)
            val isAmbient = renderParameters.drawMode == DrawMode.AMBIENT

            val resolvedTheme = WearWatchFaceHelper.resolveThemeKey(styleThemeId, latestSnapshot.themeKey)
            val palette = WearWatchFaceHelper.paletteForTheme(resolvedTheme)

            if (isAmbient) {
                renderAmbient(canvas, bounds, zonedDateTime, palette, cx, cy, radius, w, h)
            } else {
                renderInteractive(canvas, bounds, zonedDateTime, palette, cx, cy, radius, w, h)
            }
        }

        private fun renderAmbient(
            canvas: Canvas,
            bounds: Rect,
            zonedDateTime: ZonedDateTime,
            palette: WearWatchFacePalette,
            cx: Float,
            cy: Float,
            radius: Float,
            w: Float,
            h: Float
        ) {
            // Pure black AMOLED canvas (#000000) for minimal burn-in and maximum AOD battery life
            canvas.drawColor(Color.BLACK)

            // Thin subtle outer ring (<15% illuminated pixel budget)
            ringPaint.shader = null
            ringPaint.color = palette.ambientAccent
            ringPaint.alpha = 64
            ringPaint.strokeWidth = (radius * 0.010f).coerceAtLeast(1.5f)
            canvas.drawCircle(cx, cy, radius - radius * 0.045f, ringPaint)

            // Subtle mini heart emblem with generous top breathing room
            drawHeart(
                canvas = canvas,
                cx = cx,
                cy = h * 0.195f,
                size = h * 0.052f,
                color = palette.ambientAccent,
                alpha = 155
            )

            // Discreet Christmas star dot pair in AOD (minimal pixel budget)
            if (WearWatchFaceHelper.isChristmasSeason(zonedDateTime.monthValue)) {
                heartPaint.color = palette.ambientText
                heartPaint.alpha = 120
                canvas.drawCircle(cx - w * 0.13f, h * 0.195f, (h * 0.008f).coerceAtLeast(2f), heartPaint)
                canvas.drawCircle(cx + w * 0.13f, h * 0.195f, (h * 0.008f).coerceAtLeast(2f), heartPaint)
            }

            // Crisp light time with tabular numerals
            val timeStr = formatHourMinute(zonedDateTime)
            ambientTimePaint.color = palette.ambientText
            ambientTimePaint.alpha = 235
            ambientTimePaint.textSize = h * 0.258f
            canvas.drawText(timeStr, cx, cy - h * 0.005f, ambientTimePaint)

            // Clean date line below hero time
            datePaint.color = palette.ambientAccent
            datePaint.alpha = 215
            datePaint.textSize = h * 0.055f
            val dateStr = dateFormatter.format(zonedDateTime).replaceFirstChar { it.uppercase() }
            canvas.drawText(dateStr, cx, cy + h * 0.105f, datePaint)

            // Subtle hairline rule separating time/date from couple summary
            dividerPaint.color = palette.ambientAccent
            dividerPaint.alpha = 90
            dividerPaint.strokeWidth = (h * 0.005f).coerceAtLeast(1.5f)
            val divHalf = w * 0.075f
            canvas.drawLine(cx - divHalf, h * 0.695f, cx + divHalf, h * 0.695f, dividerPaint)

            // Compact single-line couple indicator safely inside bottom circular chord
            val coupleBodyNow = zonedDateTime.toInstant().toEpochMilli()
            coupleBodyPaint.color = palette.ambientText
            coupleBodyPaint.alpha = 195
            coupleBodyPaint.textSize = h * 0.052f
            val ambientCouple = TextUtils.ellipsize(
                WearWatchFaceHelper.formatAmbientStatusLine(latestSnapshot, coupleBodyNow),
                coupleBodyPaint,
                w * 0.66f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(ambientCouple, cx, h * 0.775f, coupleBodyPaint)
        }

        private fun renderInteractive(
            canvas: Canvas,
            bounds: Rect,
            zonedDateTime: ZonedDateTime,
            palette: WearWatchFacePalette,
            cx: Float,
            cy: Float,
            radius: Float,
            w: Float,
            h: Float
        ) {
            val elapsedPulse = SystemClock.elapsedRealtime() - pulseStartElapsedMs
            val pulse = WearWatchFaceHelper.computePulseIntensity(elapsedPulse)

            // Deep OLED radial vignette fading to pure black near the circular edge
            bgPaint.shader = RadialGradient(
                cx,
                cy * 0.86f,
                radius * 1.04f,
                intArrayOf(palette.backgroundInner, palette.backgroundOuter, Color.BLACK),
                floatArrayOf(0f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(bounds, bgPaint)

            // Subtle outer border + wake/tap glow
            val ringStroke = (radius * 0.020f).coerceAtLeast(2.5f)
            ringPaint.strokeWidth = ringStroke
            ringPaint.shader = LinearGradient(
                0f,
                0f,
                w,
                h,
                palette.accentPrimary,
                palette.accentSecondary,
                Shader.TileMode.CLAMP
            )
            ringPaint.alpha = (160 + (pulse * 95).toInt()).coerceIn(0, 255)
            canvas.drawCircle(cx, cy, radius - ringStroke * 1.5f, ringPaint)

            // Gentle expanding halo during wake/tap pulse
            if (pulse > 0.01f) {
                haloPaint.color = palette.accentPrimary
                haloPaint.strokeWidth = ringStroke * 1.5f
                haloPaint.alpha = (pulse * 115).toInt().coerceIn(0, 255)
                val haloRadius = radius * (0.78f + (1f - pulse) * 0.14f)
                canvas.drawCircle(cx, cy, haloRadius, haloPaint)
            }

            // Top zone (quick affection tap) with comfortable top bezel clearance
            val heartScale = 1f + pulse * 0.22f
            drawHeart(
                canvas = canvas,
                cx = cx,
                cy = h * 0.155f,
                size = h * 0.060f * heartScale,
                color = palette.accentPrimary,
                alpha = 255
            )

            // Discreet festive holly/snow dots flanking heart during December
            if (WearWatchFaceHelper.isChristmasSeason(zonedDateTime.monthValue)) {
                val dotR = (h * 0.010f).coerceAtLeast(2.5f)
                heartPaint.color = 0xFF2ECC71.toInt()
                heartPaint.alpha = 215
                canvas.drawCircle(cx - w * 0.10f, h * 0.155f, dotR, heartPaint)
                canvas.drawCircle(cx + w * 0.10f, h * 0.155f, dotR, heartPaint)

                heartPaint.color = 0xFFFFD166.toInt()
                heartPaint.alpha = 210
                canvas.drawCircle(cx - w * 0.15f, h * 0.175f, dotR * 0.72f, heartPaint)
                canvas.drawCircle(cx + w * 0.15f, h * 0.175f, dotR * 0.72f, heartPaint)
            }

            // Header with days & shared streak (safe circular width)
            val feedbackActive = WearWatchFaceHelper.isAffectionFeedbackActive(
                affectionFeedbackUntilElapsedMs,
                SystemClock.elapsedRealtime()
            )
            titlePaint.color = if (feedbackActive) palette.accentPrimary else palette.accentSecondary
            titlePaint.textSize = h * 0.044f
            val headerText = if (feedbackActive) {
                affectionFeedbackText
            } else {
                WearWatchFaceHelper.formatWatchFaceHeader(latestSnapshot)
            }
            val ellipsizedHeader = TextUtils.ellipsize(
                headerText,
                titlePaint,
                w * 0.66f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(ellipsizedHeader, cx, h * 0.245f, titlePaint)

            if (!feedbackActive) {
                coupleBodyPaint.color = palette.textSecondary
                coupleBodyPaint.alpha = 210
                coupleBodyPaint.textSize = h * 0.036f
                canvas.drawText(
                    context.getString(R.string.wear_watchface_affection_badge),
                    cx,
                    h * 0.298f,
                    coupleBodyPaint
                )
            }

            // Optically centered hero time + seconds pair (tabular numerals, zero jitter)
            val hm = formatHourMinute(zonedDateTime)
            val secStr = String.format(Locale.US, ":%02d", zonedDateTime.second)
            timePaint.color = palette.textPrimary
            timePaint.textSize = h * 0.248f
            secPaint.color = palette.accentPrimary
            secPaint.textSize = h * 0.068f
            val hmWidth = timePaint.measureText(hm)
            val secWidth = secPaint.measureText(secStr)
            val gap = w * 0.008f
            val totalTimeWidth = hmWidth + gap + secWidth
            val timeStartX = cx - totalTimeWidth * 0.5f
            val timeBaseline = cy + h * 0.018f
            canvas.drawText(hm, timeStartX, timeBaseline, timePaint)
            canvas.drawText(secStr, timeStartX + hmWidth + gap, timeBaseline - h * 0.006f, secPaint)

            // Crisp date line directly under hero time
            val formattedDate = dateFormatter.format(zonedDateTime).replaceFirstChar { it.uppercase() }
            datePaint.color = palette.textSecondary
            datePaint.alpha = 240
            datePaint.textSize = h * 0.055f
            canvas.drawText(formattedDate, cx, cy + h * 0.116f, datePaint)

            // Subtle accent divider before bottom couple card
            dividerPaint.color = palette.accentPrimary
            dividerPaint.alpha = (95 + (pulse * 85).toInt()).coerceIn(0, 255)
            dividerPaint.strokeWidth = (h * 0.006f).coerceAtLeast(2f)
            val divHalf = w * 0.08f
            canvas.drawLine(cx - divHalf, h * 0.640f, cx + divHalf, h * 0.640f, dividerPaint)

            // Dedicated Couple Card / Complication Zone (circular-safe horizontal inset)
            coupleCardRect.set(w * 0.145f, h * 0.665f, w * 0.855f, h * 0.862f)
            val corner = coupleCardRect.height() * 0.44f
            cardPaint.color = palette.cardBackground
            cardPaint.alpha = 236
            canvas.drawRoundRect(coupleCardRect, corner, corner, cardPaint)

            cardStrokePaint.color = palette.cardBorder
            cardStrokePaint.strokeWidth = (radius * 0.01f).coerceAtLeast(2f)
            cardStrokePaint.alpha = (165 + (pulse * 90).toInt()).coerceIn(0, 255)
            canvas.drawRoundRect(coupleCardRect, corner, corner, cardStrokePaint)

            // If user selected a 3rd-party complication that is NOT our AmorCoupleComplicationService,
            // let ComplicationDrawable render it; otherwise render our Amor Diario synced couple pill!
            val coupleSlot = complicationSlotsManager[COUPLE_SLOT_ID]
            val slotData = coupleSlot?.complicationData?.value
            val isExternalComplication = slotData != null &&
                slotData !is EmptyComplicationData &&
                slotData !is NoDataComplicationData &&
                !isOurCoupleComplication(slotData)

            if (isExternalComplication) {
                coupleSlot.render(canvas, zonedDateTime, renderParameters)
            } else {
                val summary = resolveDisplaySummary(
                    slotData = slotData,
                    nowMillis = zonedDateTime.toInstant().toEpochMilli()
                )
                val maxTextWidth = coupleCardRect.width() - w * 0.10f
                coupleTitlePaint.color = palette.accentPrimary
                coupleTitlePaint.textSize = h * 0.055f
                val ellipsizedTitle = TextUtils.ellipsize(
                    summary.longTitle,
                    coupleTitlePaint,
                    maxTextWidth,
                    TextUtils.TruncateAt.END
                ).toString()
                canvas.drawText(
                    ellipsizedTitle,
                    coupleCardRect.centerX(),
                    coupleCardRect.top + coupleCardRect.height() * 0.42f,
                    coupleTitlePaint
                )

                coupleBodyPaint.color = if (summary.isSynced) palette.textPrimary else palette.textSecondary
                coupleBodyPaint.alpha = 255
                coupleBodyPaint.textSize = h * 0.048f
                val ellipsizedBody = TextUtils.ellipsize(
                    summary.longText,
                    coupleBodyPaint,
                    maxTextWidth,
                    TextUtils.TruncateAt.END
                ).toString()
                canvas.drawText(
                    ellipsizedBody,
                    coupleCardRect.centerX(),
                    coupleCardRect.top + coupleCardRect.height() * 0.77f,
                    coupleBodyPaint
                )
            }
        }

        private fun resolveDisplaySummary(
            slotData: ComplicationData? = null,
            nowMillis: Long = System.currentTimeMillis()
        ): CoupleComplicationContent {
            val localizedStrings = WearWatchFaceStrings(
                defaultMood = "💌 ${context.getString(R.string.wear_connected_default)}",
                openOnPhoneHint = context.getString(R.string.wear_watchface_open_app_hint),
                roleFriends = context.getString(R.string.wear_role_friends),
                roleCouple = context.getString(R.string.wear_role_couple),
                syncedSuffix = context.getString(R.string.wear_role_synced_suffix),
                unsyncedDescription = context.getString(R.string.wear_offline_notice)
            )
            val snapSummary = WearWatchFaceHelper.buildCoupleComplicationSummary(
                snapshot = latestSnapshot,
                strings = localizedStrings,
                nowMillis = nowMillis
            )
            if (snapSummary.isSynced) return snapSummary
            return when (slotData) {
                is LongTextComplicationData -> {
                    val now = Instant.now()
                    val t = slotData.title?.getTextAt(context.resources, now)?.toString().orEmpty()
                    val b = slotData.text.getTextAt(context.resources, now).toString()
                    if (b.isNotBlank()) snapSummary.copy(
                        longTitle = t.ifBlank { snapSummary.longTitle },
                        longText = b
                    ) else snapSummary
                }
                is ShortTextComplicationData -> {
                    val now = Instant.now()
                    val t = slotData.title?.getTextAt(context.resources, now)?.toString().orEmpty()
                    val b = slotData.text.getTextAt(context.resources, now).toString()
                    if (b.isNotBlank()) snapSummary.copy(
                        longTitle = t.ifBlank { snapSummary.longTitle },
                        longText = b
                    ) else snapSummary
                }
                else -> snapSummary
            }
        }

        private fun isOurCoupleComplication(data: ComplicationData): Boolean {
            val now = Instant.now()
            val desc = when (data) {
                is LongTextComplicationData -> data.contentDescription?.getTextAt(context.resources, now)?.toString()
                is ShortTextComplicationData -> data.contentDescription?.getTextAt(context.resources, now)?.toString()
                else -> null
            } ?: return false
            val coupleLabel = context.getString(R.string.wear_role_couple)
            val friendsLabel = context.getString(R.string.wear_role_friends)
            val compLabel = context.getString(R.string.complication_couple_label)
            return desc.contains("Pareja", ignoreCase = true) ||
                desc.contains("Vínculo", ignoreCase = true) ||
                desc.contains("Amor Diario", ignoreCase = true) ||
                desc.contains(coupleLabel, ignoreCase = true) ||
                desc.contains(friendsLabel, ignoreCase = true) ||
                desc.contains(compLabel, ignoreCase = true)
        }

        override fun renderHighlightLayer(
            canvas: Canvas,
            bounds: Rect,
            zonedDateTime: ZonedDateTime,
            sharedAssets: SharedAssets
        ) {
            canvas.drawColor(renderParameters.highlightLayer?.backgroundTint ?: Color.TRANSPARENT)
            complicationSlotsManager[COUPLE_SLOT_ID]?.renderHighlightLayer(
                canvas,
                zonedDateTime,
                renderParameters
            )
        }

        private fun formatHourMinute(zonedDateTime: ZonedDateTime): String {
            val is24h = DateFormat.is24HourFormat(context)
            val hour = if (is24h) {
                zonedDateTime.hour
            } else {
                val h12 = zonedDateTime.hour % 12
                if (h12 == 0) 12 else h12
            }
            return String.format(Locale.US, "%02d:%02d", hour, zonedDateTime.minute)
        }

        private fun drawHeart(
            canvas: Canvas,
            cx: Float,
            cy: Float,
            size: Float,
            color: Int,
            alpha: Int
        ) {
            heartPath.reset()
            val half = size * 0.5f
            heartPath.moveTo(cx, cy + half * 0.85f)
            heartPath.cubicTo(
                cx - half * 1.35f, cy + half * 0.1f,
                cx - half * 1.1f, cy - half * 0.95f,
                cx, cy - half * 0.35f
            )
            heartPath.cubicTo(
                cx + half * 1.1f, cy - half * 0.95f,
                cx + half * 1.35f, cy + half * 0.1f,
                cx, cy + half * 0.85f
            )
            heartPath.close()
            heartPaint.color = color
            heartPaint.alpha = alpha
            canvas.drawPath(heartPath, heartPaint)
        }
    }

    companion object {
        private const val STYLE_THEME_ID = "amor_theme_style"
        private const val COUPLE_SLOT_ID = 100
    }
}
