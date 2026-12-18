# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
# Preserve line number information for crash logs
-keepattributes SourceFile,LineNumberTable

# Keep model classes used with JSON serialization
-keep class com.amurayada.music.data.model.** { *; }
-keep class com.omnivault.media.model.** { *; }

# jaudiotagger - reflection readers/writers + ignore missing Java AWT/ImageIO classes (not available on Android)
-keep class org.jaudiotagger.** { *; }
-dontwarn org.jaudiotagger.**
-dontwarn java.awt.**
-dontwarn javax.imageio.**
-dontwarn javax.swing.**

# NewPipeExtractor and Rhino - keep JS engine & ignore missing Java desktop classes
-dontwarn java.beans.**
-dontwarn javax.script.**
-dontwarn org.mozilla.javascript.**
-dontwarn org.jsoup.**
-keep class org.mozilla.javascript.** { *; }
-keep class org.mozilla.classfile.ClassFileWriter { *; }
-keep class org.schabi.newpipe.extractor.** { *; }
-keep interface org.schabi.newpipe.extractor.** { *; }

# Attributes essential for libraries using reflection/generics
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Keep YouTube data, config, and enums (Fixes Filter Buttons)
-keep class com.amurayada.music.data.youtube.** { *; }

# youtubedl-android (yt-dlp + FFmpeg + Aria2c + Commons Compress + Jackson)
-keep class com.yausername.** { *; }
-keep class io.github.junkfood02.** { *; }
-keep class org.apache.commons.compress.** { *; }
-keep class com.fasterxml.jackson.** { *; }
-dontwarn com.yausername.**
-dontwarn org.apache.commons.**
-dontwarn com.fasterxml.jackson.**

# Gson serialization models & TypeToken
-keep,allowobfuscation class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * extends com.google.gson.reflect.TypeToken { *; }
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
    @com.google.gson.annotations.Expose <fields>;
}
-keep class com.amurayada.music.data.database.** { *; }

# Security Crypto (EncryptedSharedPreferences) - Critical for Release builds
-keep class androidx.security.crypto.** { *; }
-keep class com.google.crypto.tink.** { *; }
-keep class com.google.protobuf.** { *; }
-dontwarn com.google.crypto.tink.**
-dontwarn com.google.api.client.**
-dontwarn org.joda.time.**
-dontwarn javax.annotation.**

# OkHttp (Network) - consumer ProGuard rules already bundled with OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**