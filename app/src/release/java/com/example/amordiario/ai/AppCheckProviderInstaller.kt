package com.example.amordiario.ai

import android.content.Context
import android.content.Intent
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

internal fun installPlatformAppCheckProvider(appContext: Context, intent: Intent?): Pair<Boolean, String?> {
    val resId = appContext.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", appContext.packageName)
    if (resId == 0) {
        return false to "recaptcha_site_key missing"
    }
    val siteKey = appContext.getString(resId).trim()
    val looksLikePlaceholder = siteKey.startsWith("YOUR_", ignoreCase = true) ||
        siteKey.startsWith("REPLACE_", ignoreCase = true) ||
        siteKey.length < 12
    if (siteKey.isBlank() || looksLikePlaceholder) {
        return false to "recaptcha_site_key invalid or placeholder"
    }
    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
    )
    return true to null
}
