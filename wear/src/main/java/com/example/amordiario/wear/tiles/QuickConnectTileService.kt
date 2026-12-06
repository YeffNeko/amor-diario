package com.example.amordiario.wear.tiles

import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.protolayout.material.Button
import androidx.wear.protolayout.material.ButtonColors
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.MultiButtonLayout
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.example.amordiario.wear.R
import com.example.amordiario.wear.WearHaptics
import com.example.amordiario.wear.WearStateStore
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

class QuickConnectTileService : TileService() {

    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest
    ): ListenableFuture<TileBuilders.Tile> {
        val clickedId = requestParams.currentState.lastClickableId
        var justSentHeartbeat = false

        if (clickedId == CLICK_SEND_HEARTBEAT) {
            justSentHeartbeat = true
            WearHaptics.performHeartbeatPulse(applicationContext)
            WearStateStore.recordTileHeartbeat(applicationContext)
            WearStateStore.sendActionToPhone(
                context = applicationContext,
                type = "heartbeat",
                emojiOrValue = "💓",
                label = "Latido desde Tile del reloj"
            ) { _ -> }
        }

        val snapshot = WearStateStore.load(applicationContext)
        val palette = wearTilePaletteForTheme(snapshot.themeKey)

        val recentTileHeartbeat = justSentHeartbeat || (
            snapshot.tileHeartbeatAtMillis > 0L &&
                (System.currentTimeMillis() - snapshot.tileHeartbeatAtMillis) < 20_000L
            )

        val heartbeatClickable = ModifiersBuilders.Clickable.Builder()
            .setId(CLICK_SEND_HEARTBEAT)
            .setOnClick(ActionBuilders.LoadAction.Builder().build())
            .build()

        val chatClickable = ModifiersBuilders.Clickable.Builder()
            .setId(CLICK_OPEN_CHAT)
            .setOnClick(launchSectionAction("CHAT"))
            .build()

        val questionClickable = ModifiersBuilders.Clickable.Builder()
            .setId(CLICK_OPEN_QUESTION)
            .setOnClick(launchSectionAction("DAILY_QUESTION"))
            .build()

        val heartbeatBtn = Button.Builder(this, heartbeatClickable)
            .setIconContent(RES_HEART)
            .setButtonColors(
                ButtonColors(
                    argb(palette.accentPrimary),
                    argb(palette.onAccentPrimary)
                )
            )
            .setContentDescription("Enviar latido rápido")
            .build()

        val chatBtn = Button.Builder(this, chatClickable)
            .setIconContent(RES_CHAT)
            .setButtonColors(
                ButtonColors(
                    argb(palette.surfaceButton),
                    argb(palette.textPrimary)
                )
            )
            .setContentDescription("Abrir respuestas rápidas de chat")
            .build()

        val questionBtn = Button.Builder(this, questionClickable)
            .setIconContent(RES_QUESTION)
            .setButtonColors(
                ButtonColors(
                    argb(palette.surfaceButton),
                    argb(palette.accentSecondary)
                )
            )
            .setContentDescription("Abrir pregunta del día")
            .build()

        val buttonsGrid = MultiButtonLayout.Builder()
            .addButtonContent(heartbeatBtn)
            .addButtonContent(chatBtn)
            .addButtonContent(questionBtn)
            .build()

        val headerTitle = if (snapshot.partnerPresenceLabel.isNotBlank()) {
            snapshot.partnerPresenceLabel
        } else {
            "Conexión Rápida 💞"
        }

        val statusAgeTs = snapshot.partnerStatusUpdatedAtMillis.takeIf { it > 0L }
            ?: snapshot.updatedAtMillis
        val footerText = if (recentTileHeartbeat) {
            "💓 ¡Latido enviado!"
        } else {
            "${snapshot.daysTogether} días · ${WearStateStore.formatRelativeTimeEs(statusAgeTs)}"
        }

        val primaryLabel = Text.Builder(this, headerTitle)
            .setTypography(Typography.TYPOGRAPHY_CAPTION1)
            .setColor(argb(palette.accentSecondary))
            .setMaxLines(1)
            .build()

        val secondaryLabel = Text.Builder(this, footerText)
            .setTypography(Typography.TYPOGRAPHY_CAPTION2)
            .setColor(argb(if (recentTileHeartbeat) palette.accentPrimary else palette.textMuted))
            .setMaxLines(1)
            .build()

        val layout = PrimaryLayout.Builder(requestParams.deviceConfiguration)
            .setPrimaryLabelTextContent(primaryLabel)
            .setContent(buttonsGrid)
            .setSecondaryLabelTextContent(secondaryLabel)
            .build()

        val tile = TileBuilders.Tile.Builder()
            .setResourcesVersion(RESOURCES_VERSION)
            .setFreshnessIntervalMillis(5 * 60_000L)
            .setTileTimeline(TimelineBuilders.Timeline.fromLayoutElement(layout))
            .build()

        return Futures.immediateFuture(tile)
    }

    private fun launchSectionAction(sectionName: String): ActionBuilders.LaunchAction {
        return ActionBuilders.LaunchAction.Builder()
            .setAndroidActivity(
                ActionBuilders.AndroidActivity.Builder()
                    .setPackageName(packageName)
                    .setClassName("com.example.amordiario.wear.WearMainActivity")
                    .addKeyToExtraMapping(
                        "wear_section",
                        ActionBuilders.AndroidStringExtra.Builder()
                            .setValue(sectionName)
                            .build()
                    )
                    .build()
            )
            .build()
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ): ListenableFuture<ResourceBuilders.Resources> {
        return Futures.immediateFuture(
            ResourceBuilders.Resources.Builder()
                .setVersion(RESOURCES_VERSION)
                .addIdToImageMapping(
                    RES_HEART,
                    ResourceBuilders.ImageResource.Builder()
                        .setAndroidResourceByResId(
                            ResourceBuilders.AndroidImageResourceByResId.Builder()
                                .setResourceId(R.drawable.ic_wear_heart)
                                .build()
                        )
                        .build()
                )
                .addIdToImageMapping(
                    RES_CHAT,
                    ResourceBuilders.ImageResource.Builder()
                        .setAndroidResourceByResId(
                            ResourceBuilders.AndroidImageResourceByResId.Builder()
                                .setResourceId(R.drawable.ic_wear_chat)
                                .build()
                        )
                        .build()
                )
                .addIdToImageMapping(
                    RES_QUESTION,
                    ResourceBuilders.ImageResource.Builder()
                        .setAndroidResourceByResId(
                            ResourceBuilders.AndroidImageResourceByResId.Builder()
                                .setResourceId(R.drawable.ic_wear_question)
                                .build()
                        )
                        .build()
                )
                .build()
        )
    }

    companion object {
        private const val RESOURCES_VERSION = "1"
        private const val CLICK_SEND_HEARTBEAT = "send_heartbeat"
        private const val CLICK_OPEN_CHAT = "open_chat"
        private const val CLICK_OPEN_QUESTION = "open_question"
        private const val RES_HEART = "ic_wear_heart"
        private const val RES_CHAT = "ic_wear_chat"
        private const val RES_QUESTION = "ic_wear_question"
    }
}
