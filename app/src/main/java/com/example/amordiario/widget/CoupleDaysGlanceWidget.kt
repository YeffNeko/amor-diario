package com.example.amordiario.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.amordiario.MainActivity

class CoupleDaysGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CoupleDaysGlanceWidget()
}

class CoupleDaysGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(140.dp, 120.dp),
            DpSize(220.dp, 130.dp),
            DpSize(280.dp, 160.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = GlanceWidgetThemeHelper.loadSnapshot(context)
        val config = WidgetCustomStorage.load(context)
        val tokens = WidgetCustomConfig.resolvePalette(config.stylePreset, snapshot.themeKey)
        val palette = if (config.stylePreset == WidgetStylePreset.FOLLOW_APP) {
            GlanceWidgetThemeHelper.paletteForTheme(snapshot.themeKey)
        } else {
            GlanceWidgetPalette(
                outerBg = Color(tokens.outerBgArgb),
                cardBg = Color(tokens.cardBgArgb),
                borderColor = Color(tokens.borderArgb),
                primaryColor = Color(tokens.primaryArgb),
                onPrimaryColor = Color(tokens.onPrimaryArgb),
                titleColor = Color(tokens.titleArgb),
                bodyColor = Color(tokens.bodyArgb),
                chipBg = Color(tokens.chipBgArgb),
                chipText = Color(tokens.chipTextArgb),
                isGlass = tokens.isGlass
            )
        }

        val couplePhoto = WidgetCustomStorage.loadCouplePhoto(context, secondary = false, maxDim = 520)
        val avatarBitmap = if (snapshot.isLoggedIn && snapshot.hasCouple) {
            GlanceWidgetThemeHelper.decodeAvatarBitmap(snapshot.partnerAvatarBase64)
        } else {
            null
        }
        val scrimBackdrop = if (couplePhoto != null) {
            WidgetCustomStorage.renderRoundedPhotoCard(
                photo = couplePhoto,
                widthPx = 480,
                heightPx = 300,
                cornerRadiusPx = (config.cornerPreset.radiusDp * context.resources.displayMetrics.density),
                baseBgArgb = tokens.outerBgArgb,
                scrimColorArgb = tokens.scrimArgb,
                scrimAlpha = config.overlayAlpha,
                borderArgb = tokens.borderArgb,
                borderWidthPx = 4f
            )
        } else null

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            action = "com.example.amordiario.GLANCE_COUPLE_DAYS"
            putExtra(AmorWidgetProvider.EXTRA_OPEN_TAB, "our_love")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        provideContent {
            GlanceTheme {
                CoupleDaysWidgetContent(
                    snapshot = snapshot,
                    config = config,
                    palette = palette,
                    avatarBitmap = avatarBitmap,
                    scrimBackdrop = scrimBackdrop,
                    openAppIntent = openAppIntent
                )
            }
        }
    }

    @Composable
    private fun CoupleDaysWidgetContent(
        snapshot: WidgetSnapshotState,
        config: WidgetCustomConfig,
        palette: GlanceWidgetPalette,
        avatarBitmap: android.graphics.Bitmap?,
        scrimBackdrop: android.graphics.Bitmap?,
        openAppIntent: Intent
    ) {
        val isFriends = snapshot.bondMode == "friends"
        val statusLabel = when {
            !snapshot.isLoggedIn -> "Inicia sesión para conectar"
            !snapshot.hasCouple -> if (isFriends) "Conecta tu amistad" else "Conecta tu pareja"
            else -> snapshot.partnerLastSeen
        }
        val moodLabel = when {
            !snapshot.isLoggedIn -> "🔒 Sesión cerrada"
            !snapshot.hasCouple -> if (isFriends) "🤝 Esperando conexión" else "💌 Esperando pareja"
            else -> snapshot.partnerMood
        }
        val titleText = WidgetCustomConfig.effectiveTitle(config, snapshot.coupleTitle, snapshot.isLoggedIn)
        val reunionText = WidgetCustomConfig.effectiveReunionBadge(
            config,
            if (snapshot.isLoggedIn && snapshot.hasCouple) snapshot.reunionBadge else "✨ v${com.example.amordiario.BuildConfig.VERSION_NAME}",
            snapshot.isLoggedIn,
            snapshot.hasCouple
        )
        val footerText = WidgetCustomConfig.effectiveFooterLine(
            config,
            snapshot.sinceText,
            snapshot.isLoggedIn,
            snapshot.hasCouple
        )
        val outerRadius = config.cornerPreset.radiusDp.dp
        val innerRadius = (config.cornerPreset.radiusDp - 2).coerceAtLeast(8).dp
        val hasPhotoBackdrop = scrimBackdrop != null
        val fgTitle = if (hasPhotoBackdrop) Color.White else palette.titleColor
        val fgBody = if (hasPhotoBackdrop) Color(0xFFF3E7EE) else palette.bodyColor
        val fgPrimary = if (hasPhotoBackdrop) Color.White else palette.primaryColor

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(if (hasPhotoBackdrop) Color.Transparent else palette.borderColor)
                .cornerRadius(outerRadius)
                .padding(if (hasPhotoBackdrop) 0.dp else if (palette.isGlass) 2.dp else 1.5.dp)
                .clickable(actionStartActivity(openAppIntent))
        ) {
            if (scrimBackdrop != null) {
                Image(
                    provider = ImageProvider(scrimBackdrop),
                    contentDescription = "Foto de pareja",
                    contentScale = ContentScale.Crop,
                    modifier = GlanceModifier.fillMaxSize().cornerRadius(outerRadius)
                )
            }

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(if (hasPhotoBackdrop) Color.Transparent else palette.outerBg)
                    .cornerRadius(innerRadius)
                    .padding(12.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (avatarBitmap != null) {
                        Image(
                            provider = ImageProvider(avatarBitmap),
                            contentDescription = "Avatar de pareja",
                            contentScale = ContentScale.Crop,
                            modifier = GlanceModifier
                                .size(38.dp)
                                .cornerRadius(19.dp)
                        )
                    } else {
                        Box(
                            modifier = GlanceModifier
                                .size(38.dp)
                                .background(palette.primaryColor)
                                .cornerRadius(19.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (snapshot.isLoggedIn) {
                                    "${snapshot.myInitials}·${snapshot.partnerInitials}"
                                } else {
                                    "💖"
                                },
                                style = TextStyle(
                                    color = ColorProvider(palette.onPrimaryColor),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.width(8.dp))

                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = titleText,
                            style = TextStyle(
                                color = ColorProvider(fgTitle),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = statusLabel,
                            style = TextStyle(
                                color = ColorProvider(fgBody),
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }

                    if (reunionText.isNotBlank()) {
                        Box(
                            modifier = GlanceModifier
                                .background(if (hasPhotoBackdrop) Color(0x66000000) else palette.chipBg)
                                .cornerRadius(12.dp)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = reunionText,
                                style = TextStyle(
                                    color = ColorProvider(if (hasPhotoBackdrop) Color.White else palette.chipText),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(if (hasPhotoBackdrop) Color(0x4D000000) else palette.cardBg)
                        .cornerRadius(palette.cardRadiusDp.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        if (config.showDaysCounter) {
                            val unit = WidgetCustomConfig.effectiveDaysUnit(
                                snapshot.daysCount,
                                snapshot.isLoggedIn,
                                snapshot.hasCouple,
                                snapshot.bondMode,
                                config.showHeartIcon
                            )
                            Text(
                                text = if (snapshot.isLoggedIn && snapshot.hasCouple) {
                                    "${snapshot.daysCount} $unit"
                                } else {
                                    if (isFriends) "Conecta tu amistad" else "Conecta tu pareja"
                                },
                                style = TextStyle(
                                    color = ColorProvider(fgPrimary),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                        val secondaryLine = when {
                            config.showPartnerMood -> moodLabel
                            footerText.isNotBlank() -> footerText
                            else -> ""
                        }
                        if (secondaryLine.isNotBlank()) {
                            Text(
                                text = secondaryLine,
                                style = TextStyle(
                                    color = ColorProvider(fgTitle),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
