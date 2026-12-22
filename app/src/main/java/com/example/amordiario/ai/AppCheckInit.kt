package com.example.amordiario.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.amordiario.BuildConfig
import com.google.firebase.FirebaseApp

private const val TAG = "AppCheckInit"

@Volatile
private var appCheckFactoryInstalled = false

@Volatile
internal var appCheckConfigIssue: String? = null
    private set

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val appContext = context.applicationContext
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        if (appCheckFactoryInstalled) return

        val (installed, issue) = installPlatformAppCheckProvider(appContext, intent)
        appCheckFactoryInstalled = installed
        appCheckConfigIssue = issue
        if (!installed && issue != null && BuildConfig.DEBUG) {
            Log.w(TAG, "App Check issue: $issue")
        }
    } catch (e: Exception) {
        appCheckConfigIssue = e.localizedMessage ?: "App Check init exception"
        if (BuildConfig.DEBUG) {
            Log.e(TAG, "Failed to initialize Firebase App Check", e)
        }
    }
}
