package com.example.amordiario.wear.tiles

import android.content.ComponentName
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.protolayout.material.ChipColors
import androidx.wear.protolayout.material.CompactChip
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.PrimaryLayout
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.example.amordiario.wear.R
import com.example.amordiario.wear.WearStateStore
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlin.math.roundToInt

class LiveDistanceTileService : TileService() {

    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest
    ): ListenableFuture<TileBuilders.Tile> {
        if (requestParams.currentState.lastClickableId == CLICK_REFRESH_DISTANCE) {
            WearStateStore.requestInstantSync(applicationContext)
        }
        val snapshot = WearStateStore.load(applicationContext)
        val palette = wearTilePaletteForTheme(snapshot.themeKey)

        val distanceText = when {
            snapshot.distanceKm < 0.0 -> getString(R.string.wear_tile_gps_pending)
            snapshot.distanceKm < 1.0 -> "${(snapshot.distanceKm * 1000).roundToInt()} m"
            else -> "${snapshot.distanceKm.roundToInt()} km"
        }

        val selfUpdatedTs = snapshot.selfLocationUpdatedAtMillis.takeIf { it > 0L }
            ?: snapshot.locationUpdatedAtMillis
        val partnerUpdatedTs = snapshot.partnerLocationUpdatedAtMillis.takeIf { it > 0L }
            ?: snapshot.locationUpdatedAtMillis

        val partnerRoleLabel = getString(
            if (snapshot.bondMode == "friends") R.string.wear_role_friends else R.string.wear_role_couple
        )
        val selfLine = getString(
            R.string.wear_distance_you_fmt,
            snapshot.selfCity.ifBlank { "GPS" },
            WearStateStore.formatRelativeTime(this, selfUpdatedTs)
        )
        val partnerLine = "$partnerRoleLabel (${snapshot.partnerCity.ifBlank { "GPS" }}): ${WearStateStore.formatRelativeTime(this, partnerUpdatedTs)}"

        val openDistanceClickable = ModifiersBuilders.Clickable.Builder()
            .setId(CLICK_OPEN_DISTANCE)
            .setOnClick(
                ActionBuilders.LaunchAction.Builder()
                    .setAndroidActivity(
                        ActionBuilders.AndroidActivity.Builder()
                            .setPackageName(packageName)
                            .setClassName("com.example.amordiario.wear.WearMainActivity")
                            .addKeyToExtraMapping(
                                "wear_section",
                                ActionBuilders.AndroidStringExtra.Builder()
                                    .setValue("DISTANCE")
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .build()

        val refreshClickable = ModifiersBuilders.Clickable.Builder()
            .setId(CLICK_REFRESH_DISTANCE)
            .setOnClick(ActionBuilders.LoadAction.Builder().build())
            .build()

        val primaryLabel = Text.Builder(this, getString(R.string.wear_distance_header))
            .setTypography(Typography.TYPOGRAPHY_CAPTION1)
            .setColor(argb(palette.accentSecondary))
            .setMaxLines(1)
            .build()

        val mainColumn = LayoutElementBuilders.Column.Builder()
            .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
            .setModifiers(
                ModifiersBuilders.Modifiers.Builder()
                    .setClickable(openDistanceClickable)
                    .build()
            )
            .addContent(
                Text.Builder(this, distanceText)
                    .setTypography(
                        if (snapshot.distanceKm >= 0.0) Typography.TYPOGRAPHY_DISPLAY2
                        else Typography.TYPOGRAPHY_TITLE2
                    )
                    .setColor(argb(palette.accentPrimary))
                    .setMaxLines(1)
                    .build()
            )
            .addContent(
                LayoutElementBuilders.Spacer.Builder()
                    .setHeight(dp(4f))
                    .build()
            )
            .addContent(
                Text.Builder(this, selfLine)
                    .setTypography(Typography.TYPOGRAPHY_CAPTION2)
                    .setColor(argb(palette.textPrimary))
                    .setMaxLines(1)
                    .build()
            )
            .addContent(
                Text.Builder(this, partnerLine)
                    .setTypography(Typography.TYPOGRAPHY_CAPTION2)
                    .setColor(argb(palette.textMuted))
                    .setMaxLines(1)
                    .build()
            )
            .build()

        val refreshChip = CompactChip.Builder(
            this,
            getString(R.string.wear_tile_distance_refresh),
            refreshClickable,
            requestParams.deviceConfiguration
        )
            .setChipColors(
                ChipColors(
                    argb(palette.surfaceButton),
                    argb(palette.textPrimary)
                )
            )
            .build()

        val layout = PrimaryLayout.Builder(requestParams.deviceConfiguration)
            .setPrimaryLabelTextContent(primaryLabel)
            .setContent(mainColumn)
            .setPrimaryChipContent(refreshChip)
            .build()

        val tile = TileBuilders.Tile.Builder()
            .setResourcesVersion(RESOURCES_VERSION)
            .setFreshnessIntervalMillis(5 * 60_000L)
            .setTileTimeline(TimelineBuilders.Timeline.fromLayoutElement(layout))
            .build()

        return Futures.immediateFuture(tile)
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ): ListenableFuture<ResourceBuilders.Resources> {
        return Futures.immediateFuture(
            ResourceBuilders.Resources.Builder()
                .setVersion(RESOURCES_VERSION)
                .build()
        )
    }

    companion object {
        private const val RESOURCES_VERSION = "1"
        private const val CLICK_REFRESH_DISTANCE = "refresh_distance"
        private const val CLICK_OPEN_DISTANCE = "open_distance"
    }
}

internal data class WearTilePalette(
    val accentPrimary: Int,
    val onAccentPrimary: Int,
    val accentSecondary: Int,
    val surfaceButton: Int,
    val textPrimary: Int,
    val textMuted: Int
)

internal fun wearTilePaletteForTheme(themeKey: String): WearTilePalette {
    return when (themeKey) {
        "liquid_glass" -> WearTilePalette(
            accentPrimary = 0xFF56CCF2.toInt(),
            onAccentPrimary = 0xFF002538.toInt(),
            accentSecondary = 0xFFB39DFF.toInt(),
            surfaceButton = 0xFF1A3A57.toInt(),
            textPrimary = 0xFFEAF7FF.toInt(),
            textMuted = 0xFFAAD2EB.toInt()
        )
        "fallout_vault3" -> WearTilePalette(
            accentPrimary = 0xFF4AF626.toInt(),
            onAccentPrimary = 0xFF062100.toInt(),
            accentSecondary = 0xFF9DF07A.toInt(),
            surfaceButton = 0xFF134B07.toInt(),
            textPrimary = 0xFFD6FFD0.toInt(),
            textMuted = 0xFF8ECC84.toInt()
        )
        "fallout_vault4" -> WearTilePalette(
            accentPrimary = 0xFFF6C62A.toInt(),
            onAccentPrimary = 0xFF2B2100.toInt(),
            accentSecondary = 0xFF6BB7FF.toInt(),
            surfaceButton = 0xFF124170.toInt(),
            textPrimary = 0xFFEFF6FF.toInt(),
            textMuted = 0xFFB3CCE6.toInt()
        )
        "minecraft_craft" -> WearTilePalette(
            accentPrimary = 0xFF5EC95E.toInt(),
            onAccentPrimary = 0xFF072B07.toInt(),
            accentSecondary = 0xFF56E0E8.toInt(),
            surfaceButton = 0xFF1C4E22.toInt(),
            textPrimary = 0xFFEAF7EB.toInt(),
            textMuted = 0xFFA9D0AC.toInt()
        )
        "fortnite_pulse" -> WearTilePalette(
            accentPrimary = 0xFFFF49B8.toInt(),
            onAccentPrimary = 0xFF330021.toInt(),
            accentSecondary = 0xFF33F2FF.toInt(),
            surfaceButton = 0xFF3E1978.toInt(),
            textPrimary = 0xFFF7F2FF.toInt(),
            textMuted = 0xFFC5B4EA.toInt()
        )
        "pokedex_trainer" -> WearTilePalette(
            accentPrimary = 0xFFFF3B4E.toInt(),
            onAccentPrimary = 0xFFFFFFFF.toInt(),
            accentSecondary = 0xFF00E5FF.toInt(),
            surfaceButton = 0xFF42101A.toInt(),
            textPrimary = 0xFFF3F7FF.toInt(),
            textMuted = 0xFF9AC8E2.toInt()
        )
        else -> WearTilePalette(
            accentPrimary = 0xFFFF7AA2.toInt(),
            onAccentPrimary = 0xFF3E001A.toInt(),
            accentSecondary = 0xFFFFB59E.toInt(),
            surfaceButton = 0xFF6B1538.toInt(),
            textPrimary = 0xFFFFEFF4.toInt(),
            textMuted = 0xFFE0BEC9.toInt()
        )
    }
}
