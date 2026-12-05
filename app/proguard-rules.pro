# R8 / ProGuard rules for YouConduit

# Preserve line numbers and rename source file attribute for clean, deobfuscatable crash traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve @Keep annotated Firestore models and properties for reflective deserialization
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class com.example.model.BugReport { *; }

# Room database generated implementations (defensive keep alongside room-runtime consumer rules)
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Strip debug/verbose Log calls in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
