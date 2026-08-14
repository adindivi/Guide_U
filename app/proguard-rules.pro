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
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# =========================================================================
# 📦 가유 (Guide U) - 모바일 배포 최적화 ProGuard / R8 Keep Rules
# =========================================================================

# 1. Retrofit & Moshi Keep rules for JSON Serialization
-keepattributes Signature, InnerClasses, EnclosingMethod, AnnotationDefault, *Annotation*
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }

# 2. Moshi Keep rules for adapter binding
-keep class com.squareup.moshi.** { *; }
-keep interface com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**

# 3. Preserve Moshi JSON annotation fields and adaptors
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}

# 4. Keep JSON DTO structures inside Guide U (com.example) to prevent parsing crashes
-keep class com.example.PlaceRecommend { *; }
-keep class com.example.ui.PlaceRecommend { *; }
-keep class com.example.ui.CommunityTip { *; }
-keep class com.example.ui.Purpose { *; }
-keep class com.example.DiagnosticStatus { *; }

# 5. Firebase Generative AI (Gemini SDK) Keep rules
-keep class com.google.firebase.ai.** { *; }
-dontwarn com.google.firebase.ai.**
