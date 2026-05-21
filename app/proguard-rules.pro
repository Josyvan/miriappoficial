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

# ---------------------------------
# REMOVE LOGS
# ---------------------------------

-assumenosideeffects class android.util.Log {
    *;
}

# ---------------------------------
# OTIMIZAÇÃO
# ---------------------------------

-optimizationpasses 5
-overloadaggressively
-repackageclasses ''
-allowaccessmodification

# ---------------------------------
# PARSE
# ---------------------------------

-keep class com.parse.** { *; }
-dontwarn com.parse.**

# ---------------------------------
# GSON / JSON
# ---------------------------------

-keepattributes Signature
-keepattributes *Annotation*

# ---------------------------------
# FIREBASE
# ---------------------------------

-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# ---------------------------------
# GLIDE
# ---------------------------------

-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.module.AppGlideModule


# ---------------------------------
# PICASSO
# ---------------------------------

-dontwarn com.squareup.picasso.**

# ---------------------------------
# MATERIAL DRAWER
# ---------------------------------

-keep class com.mikepenz.** { *; }

# ---------------------------------
# RXJAVA
# ---------------------------------

-dontwarn io.reactivex.**
-keep class io.reactivex.** { *; }

# ---------------------------------
# FRESCO
# ---------------------------------

-keep class com.facebook.drawee.** { *; }
-keep class com.facebook.imagepipeline.** { *; }

# ---------------------------------
# MANTER ACTIVITIES
# ---------------------------------

-keepnames class * extends androidx.appcompat.app.AppCompatActivity
-keepnames class * extends androidx.fragment.app.Fragment