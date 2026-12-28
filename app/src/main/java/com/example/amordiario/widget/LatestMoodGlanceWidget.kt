package com.example.amordiario.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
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
import com.example.amordiario.R
import com.example.amordiario.data.LoveRepository
import com.example.amordiario.util.AmorHaptics
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.withTimeoutOrNull

class LatestMoodGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LatestMoodGlanceWidget()
}

class RefreshLatestMoodAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(AmorWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)
        val user = Firebase.auth.currentUser
        val feedback = if (user == null) {
            appCtx.getString(R.string.widget_glance_mood_sign_in_first)
        } else {
            val res = withTimeoutOrNull(4_500L) {
                LoveRepository(appCtx).refreshPartnerMoodAndAnniversaryCacheInBackground(appCtx)
            }
            if (res?.isSuccess == true) {
                appCtx.getString(R.string.widget_glance_mood_refreshed)
            } else {
                appCtx.getString(R.string.widget_glance_mood_no_network)
            }
        }
        prefs.edit()
            .putString(AmorWidgetProvider.KEY_MOOD_WIDGET_FEEDBACK, feedback)
            .putLong(AmorWidgetProvider.KEY_MOOD_WIDGET_FEEDBACK_AT, System.currentTimeMillis())
            .commit()
        runCatching {
            LatestMoodGlanceWidget().updateAll(appCtx)
            AnniversaryCountdownGlanceWidget().updateAll(appCtx)
        }
    }
}

class SendHugFromMoodWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(AmorWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)
        val user = Firebase.auth.currentUser
        val feedback = if (user == null) {
            appCtx.getString(R.string.widget_glance_mood_sign_in_first)
        } else {
            val res = withTimeoutOrNull(4_500L) {
                LoveRepository(appCtx).sendWidgetQuickReactionInBackground(
                    emoji = "🫂",
                    messageText = appCtx.getString(R.string.widget_glance_mood_hug_msg)
                )
            }
            if (res?.isSuccess == true) {
                AmorHaptics.performHeartbeatPulse(appCtx)
                appCtx.getString(R.string.widget_glance_mood_hug_sent)
            } else {
                appCtx.getString(R.string.widget_glance_mood_hug_error)
            }
        }
        prefs.edit()
            .putString(AmorWidgetProvider.KEY_MOOD_WIDGET_FEEDBACK, feedback)
            .putLong(AmorWidgetProvider.KEY_MOOD_WIDGET_FEEDBACK_AT, System.currentTimeMillis())
            .commit()
        runCatching { LatestMoodGlanceWidget().updateAll(appCtx) }
    }
}

class LatestMoodGlanceWidget : GlanceAppWidget() {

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
        val (partnerMood, selfMood) = GlanceWidgetThemeHelper.resolvePartnerMoodPair(snapshot)
        val updatedLabel = GlanceWidgetThemeHelper.formatRelativeMinutesLabel(context, partnerMood.updatedAtMillis)
        val partnerAvatar = if (snapshot.isLoggedIn && snapshot.hasCouple) {
            GlanceWidgetThemeHelper.decodeAvatarBitmap(snapshot.partnerAvatarBase64)
        } else {
            null
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            action = "com.example.amordiario.GLANCE_LATEST_MOOD"
            putExtra(AmorWidgetProvider.EXTRA_OPEN_TAB, "home")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val outerRadius = if (palette.isPipBoy) palette.outerRadiusDp else config.cornerPreset.radiusDp

        provideContent {
            GlanceTheme {
                LatestMoodContent(
                    snapshot = snapshot,
                    palette = palette,
                    partnerMood = partnerMood,
                    selfMood = selfMood,
                    partnerAvatar = partnerAvatar,
                    updatedLabel = updatedLabel,
                    outerRadiusDp = outerRadius,
                    openAppIntent = openAppIntent
                )
            }
        }
    }

    @Composable
    private fun LatestMoodContent(
        snapshot: WidgetSnapshotState,
        palette: GlanceWidgetPalette,
        partnerMood: LatestMoodEntry,
        selfMood: LatestMoodEntry,
        partnerAvatar: Bitmap?,
        updatedLabel: String,
        outerRadiusDp: Int,
        openAppIntent: Intent
    ) {
        val context = LocalContext.current
        val isWide = LocalSize.current.width >= 200.dp
        val isFriends = snapshot.bondMode == "friends"
        val outerRadius = outerRadiusDp.dp
        val innerRadius = (outerRadiusDp - 2).coerceAtLeast(8).dp
        val isReady = snapshot.isLoggedIn && snapshot.hasCouple

        val hasRecentFeedback = snapshot.moodWidgetFeedback.isNotBlank() &&
            (System.currentTimeMillis() - snapshot.moodWidgetFeedbackAtMillis) < 120_000L

        val headerTitle = when {
            isWide && isFriends -> context.getString(R.string.widget_glance_mood_header_friends)
            isWide -> context.getString(R.string.widget_glance_mood_header_partner)
            else -> context.getString(R.string.widget_glance_mood_header_compact)
        }

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(palette.borderColor)
                .cornerRadius(outerRadius)
                .padding(if (palette.isGlass) 2.dp else 1.5.dp)
        ) {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(palette.outerBg)
                    .cornerRadius(innerRadius)
                    .padding(12.dp)
                    .clickable(actionStartActivity(openAppIntent)),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (partnerAvatar != null) {
                        Image(
                            provider = ImageProvider(partnerAvatar),
                            contentDescription = partnerMood.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = GlanceModifier
                                .size(22.dp)
                                .cornerRadius(11.dp)
                        )
                        Spacer(modifier = GlanceModifier.width(6.dp))
                    }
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
                    if (isReady) {
                        Text(
                            text = if (hasRecentFeedback) snapshot.moodWidgetFeedback else updatedLabel,
                            style = TextStyle(
                                color = ColorProvider(
                                    if (hasRecentFeedback) palette.primaryColor else palette.bodyColor
                                ),
                                fontSize = 10.sp,
                                fontWeight = if (hasRecentFeedback) FontWeight.Bold else FontWeight.Normal
                            ),
                            maxLines = 1
                        )
                        Spacer(modifier = GlanceModifier.width(6.dp))
                    }
                    Box(
                        modifier = GlanceModifier
                            .background(palette.chipBg)
                            .cornerRadius(12.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .clickable(actionRunCallback<RefreshLatestMoodAction>()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "↻",
                            style = TextStyle(
                                color = ColorProvider(palette.chipText),
                                fontSize = 12.sp,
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
                    Box(
                        modifier = GlanceModifier
                            .size(44.dp)
                            .background(palette.chipBg)
                            .cornerRadius(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                !snapshot.isLoggedIn -> "🔒"
                                !snapshot.hasCouple -> if (isFriends) "🤝" else "💌"
                                else -> partnerMood.emoji
                            },
                            style = TextStyle(fontSize = 22.sp)
                        )
                    }

                    Spacer(modifier = GlanceModifier.width(10.dp))

                    Column(modifier = GlanceModifier.defaultWeight()) {
                        when {
                            !snapshot.isLoggedIn -> {
                                Text(
                                    text = context.getString(R.string.widget_glance_common_login_title),
                                    style = TextStyle(
                                        color = ColorProvider(palette.primaryColor),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1
                                )
                                Text(
                                    text = context.getString(R.string.widget_glance_mood_login_desc),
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
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1
                                )
                                Text(
                                    text = context.getString(R.string.widget_glance_mood_connect_desc),
                                    style = TextStyle(
                                        color = ColorProvider(palette.bodyColor),
                                        fontSize = 11.sp
                                    ),
                                    maxLines = 1
                                )
                            }

                            else -> {
                                Text(
                                    text = partnerMood.displayName,
                                    style = TextStyle(
                                        color = ColorProvider(palette.primaryColor),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1
                                )
                                Text(
                                    text = partnerMood.label,
                                    style = TextStyle(
                                        color = ColorProvider(palette.titleColor),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1
                                )
                                if (partnerMood.note.isNotBlank()) {
                                    Spacer(modifier = GlanceModifier.height(2.dp))
                                    Text(
                                        text = partnerMood.note,
                                        style = TextStyle(
                                            color = ColorProvider(palette.bodyColor),
                                            fontSize = 11.sp
                                        ),
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                if (isReady && isWide) {
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .background(palette.chipBg)
                                .cornerRadius(12.dp)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = context.getString(
                                    R.string.widget_glance_mood_self_summary,
                                    selfMood.emoji,
                                    selfMood.label
                                ),
                                style = TextStyle(
                                    color = ColorProvider(palette.chipText),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        Box(
                            modifier = GlanceModifier
                                .background(palette.primaryColor)
                                .cornerRadius(12.dp)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .clickable(actionRunCallback<SendHugFromMoodWidgetAction>()),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = context.getString(R.string.widget_glance_mood_hug_btn),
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
    }
}
