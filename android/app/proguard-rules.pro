# Muse Talk ProGuard rules (release). Keep serialization + OkHttp working.
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.agestif.musetalk.data.** { *; }
-keepclassmembers class com.agestif.musetalk.data.** { *; }
-keep class kotlinx.serialization.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
