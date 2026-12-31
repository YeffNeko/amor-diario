package com.example.amordiario

import android.app.Application
import com.example.amordiario.data.AnimalSoundCacheRepository
import com.example.amordiario.data.AnimalSoundPreferences
import com.example.amordiario.data.LovePreferences
import com.example.amordiario.sleep.AutoSleepMonitor
import com.example.amordiario.widget.WidgetSyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AmorDiarioApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        AutoSleepMonitor.ensureInitialized(this)
        com.example.amordiario.notifications.CustomReminderScheduler.ensureScheduled(this)
        runCatching { WidgetSyncWorker.schedulePeriodic(this) }
        appScope.launch {
            runCatching {
                LovePreferences(this@AmorDiarioApplication)
                    .migrateToRelease92IfNeeded(BuildConfig.VERSION_NAME)
            }
            runCatching {
                val favs = AnimalSoundPreferences(this@AmorDiarioApplication)
                    .favoriteIdsFlow
                    .first()
                AnimalSoundCacheRepository.getInstance(this@AmorDiarioApplication)
                    .preloadPopular(favs)
            }
        }
    }
}
