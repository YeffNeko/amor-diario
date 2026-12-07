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
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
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
import com.example.amordiario.data.LoveRepository
import com.example.amordiario.util.AmorHaptics
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class QuickHeartbeatGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickHeartbeatGlanceWidget()
}

class SendHeartbeatGlanceAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val prefs = context.getSharedPreferences(AmorWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)
        val user = Firebase.auth.currentUser
        val feedback = if (user == null) {
            "Conecta tu sesión primero"
        } else {
            val result = LoveRepository(context.applicationContext)
                .handleWearQuickActionInBackground(
                    type = "heartbeat",
                    emojiOrValue = "💓",
                    label = "Latido rápido desde pantalla de inicio"
                )
            if (result.isSuccess) {
                AmorHaptics.performHeartbeatPulse(context.applicationContext)
                "💓 ¡Latido enviado!"
            } else {
                val msg = result.exceptionOrNull()?.message.orEmpty()
                if (msg.contains("sala", ignoreCase = true)) {
                    "Conecta tu pareja"
                } else {
                    "Sin red · Abre la app"
                }
            }
        }
        prefs.edit()
            .putString(AmorWidgetProvider.KEY_HEARTBEAT_FEEDBACK, feedback)
            .putLong(AmorWidgetProvider.KEY_HEARTBEAT_SENT_AT, System.currentTimeMillis())
            .apply()
        QuickHeartbeatGlanceWidget().updateAll(context)
    }
}

class QuickHeartbeatGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(120.dp, 90.dp),
            DpSize(160.dp, 120.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = GlanceWidgetThemeHelper.loadSnapshot(context)
        val palette = GlanceWidgetThemeHelper.paletteForTheme(snapshot.themeKey)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            action = "com.example.amordiario.GLANCE_HEARTBEAT"
            putExtra(AmorWidgetProvider.EXTRA_OPEN_TAB, "home")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        provideContent {
            GlanceTheme {
                QuickHeartbeatWidgetContent(
                    snapshot = snapshot,
                    palette = palette,
                    openAppIntent = openAppIntent
                )
            }
        }
    }

    @Composable
    private fun QuickHeartbeatWidgetContent(
        snapshot: WidgetSnapshotState,
        palette: GlanceWidgetPalette,
        openAppIntent: Intent
    ) {
        val isRecentConfirmation = snapshot.heartbeatFeedback.isNotBlank() &&
            (System.currentTimeMillis() - snapshot.heartbeatSentAtMillis) < 180_000L

        val subtitle = when {
            !snapshot.isLoggedIn -> "Conecta tu vínculo"
            !snapshot.hasCouple -> "Conecta tu vínculo"
            isRecentConfirmation -> snapshot.heartbeatFeedback
            else -> "Para ${snapshot.partnerName}"
        }

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(palette.borderColor)
                .cornerRadius(palette.outerRadiusDp.dp)
                .padding(if (palette.isGlass) 2.dp else 1.5.dp)
        ) {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(palette.outerBg)
                    .cornerRadius(palette.innerRadiusDp.dp)
                    .padding(10.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .clickable(actionStartActivity(openAppIntent)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isRecentConfirmation) "💖" else "💓",
                        style = TextStyle(fontSize = 15.sp)
                    )
                    Spacer(modifier = GlanceModifier.width(4.dp))
                    Text(
                        text = "Latido Rápido",
                        style = TextStyle(
                            color = ColorProvider(palette.titleColor),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.height(4.dp))

                Text(
                    text = subtitle,
                    style = TextStyle(
                        color = ColorProvider(
                            if (isRecentConfirmation) palette.primaryColor else palette.bodyColor
                        ),
                        fontSize = 10.sp,
                        fontWeight = if (isRecentConfirmation) FontWeight.Bold else FontWeight.Normal
                    ),
                    maxLines = 1
                )

                Spacer(modifier = GlanceModifier.height(8.dp))

                val canSendHeartbeat = snapshot.isLoggedIn && snapshot.hasCouple
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(palette.primaryColor)
                        .cornerRadius(palette.cardRadiusDp.dp)
                        .padding(vertical = 8.dp, horizontal = 10.dp)
                        .clickable(
                            if (canSendHeartbeat) actionRunCallback<SendHeartbeatGlanceAction>()
                            else actionStartActivity(openAppIntent)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (canSendHeartbeat) {
                            "💓 Enviar Latido"
                        } else {
                            "✨ Abrir App"
                        },
                        style = TextStyle(
                            color = ColorProvider(palette.onPrimaryColor),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
