package com.example.amordiario

import android.app.Application
import com.example.amordiario.sleep.AutoSleepMonitor

class AmorDiarioApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AutoSleepMonitor.ensureInitialized(this)
    }
}
