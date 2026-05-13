# Keep line numbers for stack traces in production crash reports.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep model classes (used by Gson/Retrofit via reflection).
-keep class com.vangelnum.wishes.features.**.data.model.** { *; }
-keep class com.vangelnum.wishes.features.**.model.** { *; }
-keep class com.vangelnum.wishes.features.auth.core.model.** { *; }
-keep class com.vangelnum.wishes.core.auth.** { *; }
-keep class com.vangelnum.wishes.core.data.** { *; }
-keepclassmembers class com.vangelnum.wishes.features.**.data.model.** { <fields>; }
-keepclassmembers class com.vangelnum.wishes.features.**.model.** { <fields>; }

# Retrofit / OkHttp.
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Gson uses reflection.
-keep class com.google.gson.** { *; }
-keep class com.google.gson.examples.android.model.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Hilt/Dagger.
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel
-keep class * extends androidx.lifecycle.ViewModel

# Coroutines.
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** { volatile <fields>; }

# Compose / Navigation reflective access to @Serializable nav arguments.
-keep class kotlinx.serialization.** { *; }
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keepattributes *Annotation*

# Glance widgets.
-keep class androidx.glance.** { *; }
