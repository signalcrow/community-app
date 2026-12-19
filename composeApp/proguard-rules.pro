# Keep Kotlinx Serialization generated serializers and models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.signalcrow.signalcrow.model.**$$serializer { *; }
-keepclassmembers class com.signalcrow.signalcrow.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.signalcrow.signalcrow.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep MapLibre Android JNI / native callbacks
-keep class org.maplibre.android.** { *; }
-keep interface org.maplibre.android.** { *; }
-dontwarn org.maplibre.android.**

# Ktor / OkHttp
-dontwarn io.ktor.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.slf4j.**
-dontwarn java.lang.invoke.**
