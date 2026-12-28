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
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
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
import com.example.amordiario.R
import com.example.amordiario.data.AnimalSoundCatalog
import com.example.amordiario.data.AnimalSoundItem
import com.example.amordiario.data.AnimalSoundPreferences
import com.example.amordiario.data.LovePreferences
import com.example.amordiario.util.AnimalSoundPlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

class FavoriteAnimalSoundsGlanceReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FavoriteAnimalSoundsGlanceWidget()
}

private val KEY_SOUND_ID = ActionParameters.Key<String>("sound_id")

class PlayAnimalSoundGlanceAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val appContext = context.applicationContext
        val soundId = parameters[KEY_SOUND_ID]?.trim()?.lowercase().orEmpty()
        val item = AnimalSoundCatalog.findById(soundId)
        val widgetPrefs = appContext.getSharedPreferences(FavoriteAnimalSoundsGlanceWidget.PREFS_NAME, Context.MODE_PRIVATE)

        val feedback = runCatching {
            val lovePrefs = LovePreferences(appContext)
            val enabled = runCatching { lovePrefs.soundEnabledFlow.first() }.getOrDefault(true)
            val volume = runCatching { lovePrefs.soundVolumeFlow.first() }.getOrDefault(0.9f)
            val player = AnimalSoundPlayer.getInstance(appContext)
            player.setAudioPrefs(enabled = enabled, volumeLevel = volume)

            if (!enabled) {
                "🔇 Silencio global activo"
            } else if (item == null) {
                "⚠️ Sonido no disponible"
            } else {
                val res = withTimeoutOrNull(3_800L) {
                    player.playFromWidget(item.id)
                }
                when {
                    res == null -> "⚠️ Tiempo agotado"
                    res.isSuccess -> "🔊 ${item.emoji} ${item.name}"
                    else -> {
                        val msg = res.exceptionOrNull()?.message.orEmpty()
                        if (msg.contains("aún no disponible", ignoreCase = true)) {
                            "⚠️ Audio no disponible"
                        } else {
                            "⚠️ Error de audio · Reintenta"
                        }
                    }
                }
            }
        }.getOrElse { "⚠️ No se pudo reproducir" }

        widgetPrefs.edit()
            .putString(FavoriteAnimalSoundsGlanceWidget.KEY_FEEDBACK, feedback)
            .putLong(FavoriteAnimalSoundsGlanceWidget.KEY_FEEDBACK_AT, System.currentTimeMillis())
            .apply()
        runCatching { FavoriteAnimalSoundsGlanceWidget().updateAll(appContext) }
    }
}

class FavoriteAnimalSoundsGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(160.dp, 110.dp),
            DpSize(240.dp, 120.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appContext = context.applicationContext
        val snapshot = GlanceWidgetThemeHelper.loadSnapshot(appContext)
        val palette = GlanceWidgetThemeHelper.paletteForTheme(snapshot.themeKey)

        val favorites = runCatching {
            AnimalSoundPreferences(appContext).favoriteIdsFlow.first()
        }.getOrDefault(AnimalSoundCatalog.defaultFavorites)
        val topFavorites = AnimalSoundCatalog.topFavoritesForWidget(favorites, limit = 3)

        val widgetPrefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val feedback = widgetPrefs.getString(KEY_FEEDBACK, "").orEmpty()
        val feedbackAt = widgetPrefs.getLong(KEY_FEEDBACK_AT, 0L)
        val showFeedback = feedback.isNotBlank() && (System.currentTimeMillis() - feedbackAt) < 120_000L

        val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
            action = "com.example.amordiario.GLANCE_ANIMAL_SOUNDS"
            putExtra(AmorWidgetProvider.EXTRA_OPEN_TAB, "games")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        provideContent {
            GlanceTheme {
                AnimalSoundsWidgetContent(
                    favorites = topFavorites,
                    palette = palette,
                    statusText = if (showFeedback) feedback else appContext.getString(R.string.widget_glance_animal_sounds_tap_play),
                    hasHighlightStatus = showFeedback,
                    openAppIntent = openAppIntent
                )
            }
        }
    }

    @Composable
    private fun AnimalSoundsWidgetContent(
        favorites: List<AnimalSoundItem>,
        palette: GlanceWidgetPalette,
        statusText: String,
        hasHighlightStatus: Boolean,
        openAppIntent: Intent
    ) {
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
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .clickable(actionStartActivity(openAppIntent)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val context = LocalContext.current
                    Text(
                        text = context.getString(R.string.widget_glance_animal_sounds_header),
                        style = TextStyle(
                            color = ColorProvider(palette.titleColor),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Text(
                        text = statusText,
                        style = TextStyle(
                            color = ColorProvider(
                                if (hasHighlightStatus) palette.primaryColor else palette.bodyColor
                            ),
                            fontSize = 9.sp,
                            fontWeight = if (hasHighlightStatus) FontWeight.Bold else FontWeight.Normal
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    favorites.forEachIndexed { idx, sound ->
                        if (idx > 0) {
                            Spacer(modifier = GlanceModifier.width(6.dp))
                        }
                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .background(palette.cardBg)
                                .cornerRadius(palette.cardRadiusDp.dp)
                                .padding(vertical = 8.dp, horizontal = 6.dp)
                                .clickable(
                                    actionRunCallback<PlayAnimalSoundGlanceAction>(
                                        actionParametersOf(KEY_SOUND_ID to sound.id)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = sound.emoji,
                                    style = TextStyle(fontSize = 20.sp)
                                )
                                Spacer(modifier = GlanceModifier.height(2.dp))
                                Text(
                                    text = sound.name,
                                    style = TextStyle(
                                        color = ColorProvider(palette.titleColor),
                                        fontSize = 10.sp,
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

    companion object {
        const val PREFS_NAME = "animal_sounds_widget_prefs"
        const val KEY_FEEDBACK = "last_feedback"
        const val KEY_FEEDBACK_AT = "last_feedback_at"
    }
}
