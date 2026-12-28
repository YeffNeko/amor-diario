package com.example.amordiario.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.amordiario.MainActivity
import com.example.amordiario.R
import com.example.amordiario.data.CalendarDateHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

class AnniversaryCountdownGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AnniversaryCountdownGlanceWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_DATE_CHANGED) {
            val pendingResult = goAsync()
            val appCtx = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    AnniversaryCountdownGlanceWidget().updateAll(appCtx)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}

class AnniversaryCountdownGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(140.dp, 120.dp),
            DpSize(220.dp, 130.dp),
            DpSize(280.dp, 150.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = GlanceWidgetThemeHelper.loadSnapshot(context)
        val config = WidgetCustomStorage.load(context)
        val palette = GlanceWidgetThemeHelper.resolveEffectivePalette(config, snapshot.themeKey)
        val countdown = if (snapshot.isLoggedIn && snapshot.hasCouple) {
            CalendarDateHelper.computeAnniversaryCountdown(snapshot.anniversaryMillis)
        } else {
            null
        }
        val locale = context.resources.configuration.locales.get(0) ?: Locale.getDefault()
        val nextDateFormatted = countdown?.let {
            CalendarDateHelper.formatStoredDate(
                storedMillis = it.nextAnniversaryMillis,
                pattern = "dd MMM yyyy",
                locale = locale
            )
        }.orEmpty()

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            action = "com.example.amordiario.GLANCE_ANNIVERSARY_COUNTDOWN"
            putExtra(AmorWidgetProvider.EXTRA_OPEN_TAB, "our_love")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val outerRadius = if (palette.isPipBoy) palette.outerRadiusDp else config.cornerPreset.radiusDp

        provideContent {
            GlanceTheme {
                AnniversaryCountdownContent(
                    snapshot = snapshot,
                    palette = palette,
                    countdown = countdown,
                    nextDateFormatted = nextDateFormatted,
                    outerRadiusDp = outerRadius,
                    openAppIntent = openAppIntent
                )
            }
        }
    }

    @Composable
    private fun AnniversaryCountdownContent(
        snapshot: WidgetSnapshotState,
        palette: GlanceWidgetPalette,
        countdown: CalendarDateHelper.AnniversaryCountdownInfo?,
        nextDateFormatted: String,
        outerRadiusDp: Int,
        openAppIntent: Intent
    ) {
        val context = LocalContext.current
        val isCompact = LocalSize.current.width < 200.dp
        val isFriends = snapshot.bondMode == "friends"
        val outerRadius = outerRadiusDp.dp
        val innerRadius = (outerRadiusDp - 2).coerceAtLeast(8).dp

        val headerTitle = when {
            isCompact -> context.getString(R.string.widget_glance_anniv_header_compact)
            countdown?.isToday == true -> context.getString(R.string.widget_glance_anniv_header_today)
            isFriends -> context.getString(R.string.widget_glance_anniv_header_friends)
            else -> context.getString(R.string.widget_glance_anniv_header)
        }

        val chipLabel = when {
            !snapshot.isLoggedIn -> context.getString(R.string.widget_glance_anniv_chip_session)
            !snapshot.hasCouple -> context.getString(R.string.widget_glance_anniv_chip_link)
            countdown == null -> context.getString(R.string.widget_glance_anniv_chip_unset)
            countdown.isToday -> context.getString(R.string.widget_glance_anniv_chip_year_today, countdown.upcomingYearNumber)
            else -> context.getString(R.string.widget_glance_anniv_chip_year, countdown.upcomingYearNumber)
        }

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(palette.borderColor)
                .cornerRadius(outerRadius)
                .padding(if (palette.isGlass) 2.dp else 1.5.dp)
                .clickable(actionStartActivity(openAppIntent))
        ) {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(palette.outerBg)
                    .cornerRadius(innerRadius)
                    .padding(12.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = headerTitle,
                        style = TextStyle(
                            color = ColorProvider(palette.titleColor),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Box(
                        modifier = GlanceModifier
                            .background(palette.chipBg)
                            .cornerRadius(10.dp)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = chipLabel,
                            style = TextStyle(
                                color = ColorProvider(palette.chipText),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(palette.cardBg)
                        .cornerRadius(palette.cardRadiusDp.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    when {
                        !snapshot.isLoggedIn -> {
                            Text(
                                text = context.getString(R.string.widget_glance_common_login_title),
                                style = TextStyle(
                                    color = ColorProvider(palette.primaryColor),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            Text(
                                text = context.getString(R.string.widget_glance_anniv_login_desc),
                                style = TextStyle(
                                    color = ColorProvider(palette.bodyColor),
                                    fontSize = 11.sp
                                ),
                                maxLines = 1
                            )
                        }

                        !snapshot.hasCouple -> {
                            Text(
                                text = context.getString(
                                    if (isFriends) R.string.widget_glance_common_connect_friends
                                    else R.string.widget_glance_common_connect_couple
                                ),
                                style = TextStyle(
                                    color = ColorProvider(palette.primaryColor),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            Text(
                                text = context.getString(R.string.widget_glance_anniv_connect_desc),
                                style = TextStyle(
                                    color = ColorProvider(palette.bodyColor),
                                    fontSize = 11.sp
                                ),
                                maxLines = 1
                            )
                        }

                        countdown == null -> {
                            Text(
                                text = context.getString(R.string.widget_glance_anniv_unset_title),
                                style = TextStyle(
                                    color = ColorProvider(palette.primaryColor),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            Text(
                                text = context.getString(R.string.widget_glance_anniv_unset_desc),
                                style = TextStyle(
                                    color = ColorProvider(palette.bodyColor),
                                    fontSize = 11.sp
                                ),
                                maxLines = 1
                            )
                        }

                        else -> {
                            val headline = when {
                                countdown.isToday -> context.getString(R.string.widget_glance_anniv_today)
                                countdown.daysRemaining == 1L -> context.getString(R.string.widget_glance_anniv_one_day)
                                isCompact -> context.getString(R.string.widget_glance_anniv_days_left_compact, countdown.daysRemaining)
                                else -> context.getString(R.string.widget_glance_anniv_days_left, countdown.daysRemaining)
                            }
                            Row(
                                modifier = GlanceModifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = headline,
                                    style = TextStyle(
                                        color = ColorProvider(palette.primaryColor),
                                        fontSize = if (isCompact) 18.sp else 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    modifier = GlanceModifier.defaultWeight()
                                )
                                if (!isCompact) {
                                    Text(
                                        text = "❤️ ${snapshot.daysCount} d",
                                        style = TextStyle(
                                            color = ColorProvider(palette.bodyColor),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            Text(
                                text = if (countdown.isToday) {
                                    if (countdown.upcomingYearNumber == 1) {
                                        context.getString(R.string.widget_glance_anniv_celebrating_one)
                                    } else {
                                        context.getString(R.string.widget_glance_anniv_celebrating_many, countdown.upcomingYearNumber)
                                    }
                                } else {
                                    context.getString(R.string.widget_glance_anniv_next_fmt, nextDateFormatted)
                                },
                                style = TextStyle(
                                    color = ColorProvider(palette.titleColor),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                            if (isCompact) {
                                Text(
                                    text = context.getString(R.string.widget_glance_anniv_days_together, snapshot.daysCount),
                                    style = TextStyle(
                                        color = ColorProvider(palette.bodyColor),
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (countdown != null) {
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    SegmentedYearProgressBar(
                        progress = countdown.yearProgress,
                        palette = palette,
                        showLabel = !isCompact
                    )
                }
            }
        }
    }

    @Composable
    private fun SegmentedYearProgressBar(
        progress: Float,
        palette: GlanceWidgetPalette,
        showLabel: Boolean
    ) {
        val totalSegments = 10
        val filledCount = (progress.coerceIn(0f, 1f) * totalSegments).roundToInt()
        val pct = (progress.coerceIn(0f, 1f) * 100f).roundToInt()

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = GlanceModifier.defaultWeight()) {
                for (i in 0 until totalSegments) {
                    val isFilled = i < filledCount
                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .height(6.dp)
                            .cornerRadius(3.dp)
                            .background(if (isFilled) palette.primaryColor else palette.chipBg)
                    ) {}
                    if (i < totalSegments - 1) {
                        Spacer(modifier = GlanceModifier.width(2.dp))
                    }
                }
            }
            if (showLabel) {
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = "$pct%",
                    style = TextStyle(
                        color = ColorProvider(palette.bodyColor),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
