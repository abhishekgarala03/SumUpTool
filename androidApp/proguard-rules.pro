# SumUpTool ProGuard rules.

# Keep our public domain types so reflection-friendly serialization stays intact.
-keep class com.sumuptool.domain.model.** { *; }

# SQLDelight
-keep class app.cash.sqldelight.** { *; }
-keep class com.sumuptool.core.database.** { *; }

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keep,includedescriptorclasses class com.sumuptool.**$$serializer { *; }
-keepclassmembers class com.sumuptool.** {
    *** Companion;
}
-keepclasseswithmembers class com.sumuptool.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Koin
-keep class org.koin.** { *; }

# Ktor (uses reflection for engine resolution on some platforms)
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**

# Compose
-keep class androidx.compose.runtime.** { *; }