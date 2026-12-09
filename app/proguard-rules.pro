-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# Firebase AI Logic, App Check & reCAPTCHA (Release APK protection)
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.android.recaptcha.** { *; }
-keep class com.google.android.play.core.integrity.** { *; }

# Keep @Keep Firestore / Call models and Kotlin serialization metadata
-keep @androidx.annotation.Keep class com.example.amordiario.data.** { *; }
-keep @androidx.annotation.Keep class com.example.amordiario.call.** { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class kotlinx.serialization.json.** { *; }
-dontwarn com.google.errorprone.annotations.**

