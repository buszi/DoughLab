# The libraries bring their own rules. Add one here only for code that breaks in a release build without it.

# Readable stack traces. The release workflow keeps the mapping file.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Used by kotlinx-datetime on the JVM only. Not part of Android's public API.
-dontwarn java.time.zone.ZoneRulesProvider

# ML Kit creates these by reflection, but its old firebase-components keeps them without the constructor.
-keep class * implements com.google.firebase.components.ComponentRegistrar { void <init>(); }
