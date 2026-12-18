# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.deenora.app.**$$serializer { *; }
-keepclassmembers class com.deenora.app.** { *** Companion; }
-keepclasseswithmembers class com.deenora.app.** { kotlinx.serialization.KSerializer serializer(...); }

# Adhan prayer-time library
-keep class com.batoulapps.adhan.** { *; }
