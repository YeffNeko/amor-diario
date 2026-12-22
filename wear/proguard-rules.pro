# Keep Wear OS services, Data Layer, Tiles, Complications, and snapshot classes for R8/release builds
-keep class com.example.amordiario.wear.WearSyncListenerService { *; }
-keep class com.example.amordiario.wear.WearMainActivity { *; }
-keep class com.example.amordiario.wear.WearSnapshot { *; }
-keep class com.google.android.gms.wearable.** { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn com.google.errorprone.annotations.**
