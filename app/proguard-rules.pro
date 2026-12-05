# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /data/user/0/ai.antigem/files/usr/share/.../proguard-android-optimize.txt

-keep class com.cloudtune.app.model.** { *; }
-keep class com.cloudtune.app.network.** { *; }
-keepnames class com.google.gson.** { *; }
-keep class androidx.media3.** { *; }
-keep class coil3.** { *; }
-dontwarn coil3.**
-dontwarn androidx.media3.**
-dontwarn com.squareup.okhttp3.**
