package com.example.amordiario.wear.watchface

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.NoDataComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.example.amordiario.wear.R
import com.example.amordiario.wear.WearMainActivity
import com.example.amordiario.wear.WearStateStore

class AmorCoupleComplicationService : SuspendingComplicationDataSourceService() {

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData {
        val snapshot = runCatching { WearStateStore.load(applicationContext) }
            .getOrNull()
        val summary = if (snapshot != null) {
            val localizedStrings = WearWatchFaceStrings(
                defaultMood = "💌 ${getString(R.string.wear_connected_default)}",
                openOnPhoneHint = getString(R.string.wear_watchface_open_app_hint),
                roleFriends = getString(R.string.wear_role_friends),
                roleCouple = getString(R.string.wear_role_couple),
                syncedSuffix = getString(R.string.wear_role_synced_suffix),
                unsyncedDescription = getString(R.string.wear_offline_notice)
            )
            WearWatchFaceHelper.buildCoupleComplicationSummary(snapshot, localizedStrings)
        } else {
            null
        }
        if (summary == null) {
            return NoDataComplicationData()
        }
        return buildComplicationData(request.complicationType, summary)
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        val preview = CoupleComplicationContent(
            shortTitle = "145d · 🔥7d",
            shortText = "🥰 Feliz",
            longTitle = "🥰 Feliz · 145d · 🔥7d",
            longText = "“Pensando en ti 💖”",
            contentDescription = getString(R.string.complication_couple_label),
            isSynced = true
        )
        return when (type) {
            ComplicationType.SHORT_TEXT,
            ComplicationType.LONG_TEXT -> buildComplicationData(type, preview)
            else -> null
        }
    }

    private fun buildComplicationData(
        type: ComplicationType,
        summary: CoupleComplicationContent
    ): ComplicationData {
        val tapIntent = Intent(this, WearMainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPendingIntent = PendingIntent.getActivity(
            this,
            1001,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val heartIcon = MonochromaticImage.Builder(
            Icon.createWithResource(this, R.drawable.ic_wear_heart)
        ).build()

        return when (type) {
            ComplicationType.LONG_TEXT -> {
                LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(summary.longText).build(),
                    contentDescription = PlainComplicationText.Builder(summary.contentDescription).build()
                )
                    .setTitle(PlainComplicationText.Builder(summary.longTitle).build())
                    .setMonochromaticImage(heartIcon)
                    .setTapAction(tapPendingIntent)
                    .build()
            }
            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder(summary.shortText).build(),
                    contentDescription = PlainComplicationText.Builder(summary.contentDescription).build()
                )
                    .setTitle(PlainComplicationText.Builder(summary.shortTitle).build())
                    .setMonochromaticImage(heartIcon)
                    .setTapAction(tapPendingIntent)
                    .build()
            }
            else -> NoDataComplicationData()
        }
    }
}
