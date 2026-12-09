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
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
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
import kotlin.math.roundToInt

class DistanceMessageGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DistanceMessageGlanceWidget()
}

class DistanceMessageGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(250.dp, 110.dp),
            DpSize(320.dp, 130.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = GlanceWidgetThemeHelper.loadSnapshot(context)
        val palette = GlanceWidgetThemeHelper.paletteForTheme(snapshot.themeKey)
        val openChatIntent = Intent(context, MainActivity::class.java).apply {
            action = "com.example.amordiario.GLANCE_DISTANCE_CHAT"
            putExtra(AmorWidgetProvider.EXTRA_OPEN_TAB, "chat")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        provideContent {
            GlanceTheme {
                DistanceMessageWidgetContent(
                    snapshot = snapshot,
                    palette = palette,
                    openChatIntent = openChatIntent
                )
            }
        }
    }

    @Composable
    private fun DistanceMessageWidgetContent(
        snapshot: WidgetSnapshotState,
        palette: GlanceWidgetPalette,
        openChatIntent: Intent
    ) {
        val isFriends = snapshot.bondMode == "friends"
        val distanceHeadline = when {
            !snapshot.isLoggedIn || !snapshot.hasCouple -> "Conecta tu vínculo"
            snapshot.distanceKm < 0.0 -> "Esperando ubicación"
            snapshot.distanceKm < 1.0 -> "📍 ${(snapshot.distanceKm * 1000).roundToInt()} m"
            else -> "📍 ${snapshot.distanceKm.roundToInt()} km"
        }

        val distanceUpdatedLabel = when {
            !snapshot.isLoggedIn || !snapshot.hasCouple -> "Sin vínculo activo"
            snapshot.distanceKm < 0.0 -> "Activen GPS en Mapa"
            else -> GlanceWidgetThemeHelper.formatRelativeMinutesLabel(snapshot.locationUpdatedAtMillis)
        }

        val cityPair = if (snapshot.selfCity.isNotBlank() && snapshot.partnerCity.isNotBlank()) {
            "${snapshot.selfCity} ↔ ${snapshot.partnerCity}"
        } else {
            snapshot.partnerCity.ifBlank { snapshot.selfCity }.ifBlank { "Radar Amor Diario" }
        }

        val messageHeader = when {
            !snapshot.isLoggedIn || !snapshot.hasCouple -> "💬 Chat privado"
            snapshot.lastMessageSender.isNotBlank() -> "💬 ${snapshot.lastMessageSender}"
            else -> "💬 Último mensaje"
        }

        val messageBody = when {
            !snapshot.isLoggedIn -> "Inicia sesión para ver mensajes"
            !snapshot.hasCouple -> if (isFriends) "Conecta tu amistad para chatear" else "Conecta tu pareja para chatear"
            snapshot.lastMessagePreview.isNotBlank() -> snapshot.lastMessagePreview
            else -> "Toca aquí para abrir el chat 💌"
        }

        val messageTimeTag = if (snapshot.lastMessageAtMillis > 0L && snapshot.isLoggedIn && snapshot.hasCouple) {
            GlanceWidgetThemeHelper.formatRelativeMinutesLabel(snapshot.lastMessageAtMillis)
        } else {
            "Toca para abrir"
        }

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(palette.borderColor)
                .cornerRadius(palette.outerRadiusDp.dp)
                .padding(if (palette.isGlass) 2.dp else 1.5.dp)
                .clickable(actionStartActivity(openChatIntent))
        ) {
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(palette.outerBg)
                    .cornerRadius(palette.innerRadiusDp.dp)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left panel: Live distance & freshness
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight()
                        .background(palette.cardBg)
                        .cornerRadius(palette.cardRadiusDp.dp)
                        .padding(10.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(
                        text = distanceHeadline,
                        style = TextStyle(
                            color = ColorProvider(palette.primaryColor),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = cityPair,
                        style = TextStyle(
                            color = ColorProvider(palette.titleColor),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Box(
                        modifier = GlanceModifier
                            .background(palette.chipBg)
                            .cornerRadius(10.dp)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = distanceUpdatedLabel,
                            style = TextStyle(
                                color = ColorProvider(palette.chipText),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                // Right panel: Latest received message / whisper preview -> opens Chat
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight()
                        .background(palette.cardBg)
                        .cornerRadius(palette.cardRadiusDp.dp)
                        .padding(10.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = messageHeader,
                            style = TextStyle(
                                color = ColorProvider(palette.primaryColor),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Text(
                            text = messageTimeTag,
                            style = TextStyle(
                                color = ColorProvider(palette.bodyColor),
                                fontSize = 9.sp
                            ),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = messageBody,
                        style = TextStyle(
                            color = ColorProvider(palette.titleColor),
                            fontSize = 12.sp
                        ),
                        maxLines = 2
                    )
                }
            }
        }
    }
}
