# Keep kotlinx.serialization generated serializers.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class app.siagabencana.data.**$$serializer { *; }
-keepclassmembers class app.siagabencana.data.** {
    *** Companion;
}
-keepclasseswithmembers class app.siagabencana.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
