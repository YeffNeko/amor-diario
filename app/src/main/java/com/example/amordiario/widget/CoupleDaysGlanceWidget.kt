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
        val palette = GlanceWidgetThemeHelper.paletteForTheme(snapshot.themeKey)
        val avatarBitmap = if (snapshot.isLoggedIn && snapshot.hasCouple) {
            GlanceWidgetThemeHelper.decodeAvatarBitmap(snapshot.partnerAvatarBase64)
        } else {
            null
        }
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            action = "com.example.amordiario.GLANCE_COUPLE_DAYS"
            putExtra(AmorWidgetProvider.EXTRA_OPEN_TAB, "our_love")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        provideContent {
            GlanceTheme {
                CoupleDaysWidgetContent(
                    snapshot = snapshot,
                    palette = palette,
                    avatarBitmap = avatarBitmap,
                    openAppIntent = openAppIntent
                )
            }
        }
    }

    @Composable
    private fun CoupleDaysWidgetContent(
        snapshot: WidgetSnapshotState,
        palette: GlanceWidgetPalette,
        avatarBitmap: android.graphics.Bitmap?,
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

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(palette.borderColor)
                .cornerRadius(palette.outerRadiusDp.dp)
                .padding(if (palette.isGlass) 2.dp else 1.5.dp)
                .clickable(actionStartActivity(openAppIntent))
        ) {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(palette.outerBg)
                    .cornerRadius(palette.innerRadiusDp.dp)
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
                            text = if (snapshot.isLoggedIn) snapshot.coupleTitle else "Amor Diario",
                            style = TextStyle(
                                color = ColorProvider(palette.titleColor),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = statusLabel,
                            style = TextStyle(
                                color = ColorProvider(palette.bodyColor),
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = GlanceModifier
                            .background(palette.chipBg)
                            .cornerRadius(12.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (snapshot.isLoggedIn && snapshot.hasCouple) snapshot.reunionBadge else "✨ v5.0.0",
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

                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(palette.cardBg)
                        .cornerRadius(palette.cardRadiusDp.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = if (snapshot.isLoggedIn && snapshot.hasCouple) {
                                val unit = if (isFriends) {
                                    if (snapshot.daysCount == 1L) "día conectados" else "días conectados"
                                } else {
                                    if (snapshot.daysCount == 1L) "día juntos" else "días juntos"
                                }
                                "${snapshot.daysCount} $unit"
                            } else {
                                if (isFriends) "Conecta tu amistad" else "Conecta tu pareja"
                            },
                            style = TextStyle(
                                color = ColorProvider(palette.primaryColor),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = moodLabel,
                            style = TextStyle(
                                color = ColorProvider(palette.titleColor),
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
