package com.example.amordiario.wear.tiles

import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.protolayout.material.Button
import androidx.wear.protolayout.material.ButtonColors
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.MultiButtonLayout
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import androidx.wear.tiles.RequestBuilders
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
        var justSentAffection = false
        var justRequestedSync = false

        when (clickedId) {
            CLICK_SEND_AFFECTION -> {
                justSentAffection = true
                WearHaptics.performHeartbeatPulse(applicationContext)
                WearStateStore.sendQuickAffection(
                    context = applicationContext,
                    label = getString(R.string.wear_shortcut_affection)
                )
            }
            CLICK_FORCE_SYNC -> {
                justRequestedSync = true
                WearHaptics.performSoftTap(applicationContext)
                WearStateStore.requestInstantSync(applicationContext)
            }
        }

        val snapshot = WearStateStore.load(applicationContext)
        val palette = wearTilePaletteForTheme(snapshot.themeKey)

        val recentTileAffection = justSentAffection || (
            snapshot.lastAffectionSentAtMillis > 0L &&
                (System.currentTimeMillis() - snapshot.lastAffectionSentAtMillis) < 20_000L
            )
        val recentTileSync = justRequestedSync || (
            snapshot.lastSyncRequestedAtMillis > 0L &&
                (System.currentTimeMillis() - snapshot.lastSyncRequestedAtMillis) < 12_000L
            )

        val affectionClickable = ModifiersBuilders.Clickable.Builder()
            .setId(CLICK_SEND_AFFECTION)
            .setOnClick(ActionBuilders.LoadAction.Builder().build())
            .build()

        val syncClickable = ModifiersBuilders.Clickable.Builder()
            .setId(CLICK_FORCE_SYNC)
            .setOnClick(ActionBuilders.LoadAction.Builder().build())
            .build()

        val statusClickable = ModifiersBuilders.Clickable.Builder()
            .setId(CLICK_OPEN_STATUS)
            .setOnClick(launchSectionAction("STATUS"))
            .build()

        val chatClickable = ModifiersBuilders.Clickable.Builder()
            .setId(CLICK_OPEN_CHAT)
            .setOnClick(launchSectionAction("CHAT"))
            .build()

        val affectionBtn = Button.Builder(this, affectionClickable)
            .setIconContent(RES_HEART)
            .setButtonColors(
                ButtonColors(
                    argb(palette.accentPrimary),
                    argb(palette.onAccentPrimary)
                )
            )
            .setContentDescription(getString(R.string.wear_tile_affection_cd))
            .build()

        val syncBtn = Button.Builder(this, syncClickable)
            .setIconContent(RES_SYNC)
            .setButtonColors(
                ButtonColors(
                    argb(palette.surfaceButton),
                    argb(palette.accentSecondary)
                )
            )
            .setContentDescription(getString(R.string.wear_tile_sync_cd))
            .build()

        val statusBtn = Button.Builder(this, statusClickable)
            .setIconContent(RES_STREAK)
            .setButtonColors(
                ButtonColors(
                    argb(palette.surfaceButton),
                    argb(palette.accentPrimary)
                )
            )
            .setContentDescription(getString(R.string.wear_tile_status_cd))
            .build()

        val chatBtn = Button.Builder(this, chatClickable)
            .setIconContent(RES_CHAT)
            .setButtonColors(
                ButtonColors(
                    argb(palette.surfaceButton),
                    argb(palette.textPrimary)
                )
            )
            .setContentDescription(getString(R.string.wear_tile_chat_cd))
            .build()

        val buttonsGrid = MultiButtonLayout.Builder()
            .addButtonContent(affectionBtn)
            .addButtonContent(syncBtn)
            .addButtonContent(statusBtn)
            .addButtonContent(chatBtn)
            .build()

        val basePresence = snapshot.partnerPresenceLabel.ifBlank {
            getString(R.string.wear_connected_default)
        }
        val headerTitle = if (snapshot.sharedStreak > 0L) {
            "$basePresence · 🔥${snapshot.sharedStreak}d"
        } else {
            basePresence
        }

        val nowMillis = System.currentTimeMillis()
        val activeThinking = snapshot.activePartnerThinkingText(nowMillis)
        val statusAgeTs = snapshot.partnerStatusUpdatedAtMillis.takeIf { it > 0L }
            ?: snapshot.updatedAtMillis
        val footerText = when {
            recentTileAffection -> getString(R.string.wear_affection_sent)
            recentTileSync -> getString(R.string.wear_tile_sync_sent)
            activeThinking.isNotBlank() -> "💭 $activeThinking"
            else -> "${snapshot.daysTogether}d · ${WearStateStore.formatRelativeTime(this, statusAgeTs)}"
        }

        val primaryLabel = Text.Builder(this, headerTitle)
            .setTypography(Typography.TYPOGRAPHY_CAPTION1)
            .setColor(argb(palette.accentSecondary))
            .setMaxLines(1)
            .build()

        val secondaryLabel = Text.Builder(this, footerText)
            .setTypography(Typography.TYPOGRAPHY_CAPTION2)
            .setColor(
                argb(
                    if (recentTileAffection || recentTileSync) palette.accentPrimary
                    else palette.textMuted
                )
            )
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
                    RES_SYNC,
                    ResourceBuilders.ImageResource.Builder()
                        .setAndroidResourceByResId(
                            ResourceBuilders.AndroidImageResourceByResId.Builder()
                                .setResourceId(R.drawable.ic_wear_sync)
                                .build()
                        )
                        .build()
                )
                .addIdToImageMapping(
                    RES_STREAK,
                    ResourceBuilders.ImageResource.Builder()
                        .setAndroidResourceByResId(
                            ResourceBuilders.AndroidImageResourceByResId.Builder()
                                .setResourceId(R.drawable.ic_wear_streak)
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
                .build()
        )
    }

    companion object {
        private const val RESOURCES_VERSION = "2"
        private const val CLICK_SEND_AFFECTION = "send_affection"
        private const val CLICK_FORCE_SYNC = "force_sync"
        private const val CLICK_OPEN_STATUS = "open_status"
        private const val CLICK_OPEN_CHAT = "open_chat"
        private const val RES_HEART = "ic_wear_heart"
        private const val RES_SYNC = "ic_wear_sync"
        private const val RES_STREAK = "ic_wear_streak"
        private const val RES_CHAT = "ic_wear_chat"
    }
}
