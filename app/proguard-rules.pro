-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# Firebase AI Logic, App Check & reCAPTCHA (Release APK protection)
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.android.recaptcha.** { *; }
-keep class com.google.android.play.core.integrity.** { *; }

# Keep Firestore / PairCode / Call models & reflection constructors
-keep @androidx.annotation.Keep class com.example.amordiario.data.** { *; }
-keep @androidx.annotation.Keep class com.example.amordiario.call.** { *; }
-keep class com.example.amordiario.data.PairCodeDoc { *; }
-keepclassmembers class com.example.amordiario.data.** {
    public <init>(...);
}

# Keep Wear Data Layer service and WebRTC native bindings
-keep class com.example.amordiario.wear.PhoneWearListenerService { *; }
-keep class com.google.android.gms.wearable.** { *; }
-keep class org.webrtc.** { *; }

# Kotlin metadata & serialization
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class kotlinx.serialization.json.** { *; }
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
