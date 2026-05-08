# Entheos ProGuard Rules
-keepattributes *Annotation*
-keepattributes Signature

# Room Database
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Google Fonts Provider
-keep class androidx.compose.ui.text.googlefonts.** { *; }
