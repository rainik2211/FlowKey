-keep class com.flowkey.app.data.entities.** { *; }
-keep class com.flowkey.app.agent.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
# Kotlin serialization
-keepattributes InnerClasses
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class ** { @kotlinx.serialization.Serializable *; }
