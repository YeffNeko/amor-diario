package com.example.amordiario.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.amordiario.data.LoveRepository
import java.util.concurrent.TimeUnit

/**
 * Periodically (and on incoming FCM updates) refreshes partner mood and anniversary cache
 * from Firestore so Glance home-screen widgets stay fresh in the background.
 */
class WidgetSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = LoveRepository(applicationContext)
        val syncResult = repo.refreshPartnerMoodAndAnniversaryCacheInBackground(applicationContext)
        if (syncResult.getOrDefault(false)) {
            runCatching {
                AnniversaryCountdownGlanceWidget().updateAll(applicationContext)
                LatestMoodGlanceWidget().updateAll(applicationContext)
                CoupleDaysGlanceWidget().updateAll(applicationContext)
            }
        }
        return if (syncResult.isSuccess) Result.success() else Result.retry()
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "amor_widget_periodic_sync"
        private const val ONE_SHOT_WORK_NAME = "amor_widget_one_shot_sync"

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<WidgetSyncWorker>(30, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun enqueueOneShot(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<WidgetSyncWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                ONE_SHOT_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
