package com.example.amordiario.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.amordiario.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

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

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = appContext.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Synchronous commit() is required before DebugAppCheckProviderFactory initializes.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            if (!appCheckFactoryInstalled) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                appCheckFactoryInstalled = true
                appCheckConfigIssue = null
                Log.d(TAG, "DebugAppCheckProviderFactory installed.")
            }
        } else if (!appCheckFactoryInstalled) {
            val resId = appContext.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", appContext.packageName)
            if (resId != 0) {
                val siteKey = appContext.getString(resId).trim()
                val looksLikePlaceholder = siteKey.startsWith("YOUR_", ignoreCase = true) ||
                    siteKey.startsWith("REPLACE_", ignoreCase = true) ||
                    siteKey.length < 12
                if (siteKey.isNotBlank() && !looksLikePlaceholder) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    appCheckFactoryInstalled = true
                    appCheckConfigIssue = null
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    appCheckConfigIssue = "recaptcha_site_key invalid or placeholder"
                    Log.e(TAG, "recaptcha_site_key resource string is blank or invalid.")
                }
            } else {
                appCheckConfigIssue = "recaptcha_site_key missing"
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        appCheckConfigIssue = e.localizedMessage ?: "App Check init exception"
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
