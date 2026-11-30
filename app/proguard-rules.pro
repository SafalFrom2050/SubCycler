# ProGuard / R8 release rules for SubCycler (dif.subcycler)

# Preserve domain enum names & valueOf/values for Room TypeConverters, DataStore, and Intent extras
-keep enum com.subtrack.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Preserve WorkManager workers instantiated reflectively (including WidgetRefreshWorker & HiltWorkers)
-keep class com.subtrack.app.worker.** extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Preserve Room entities, DAOs, and TypeConverters
-keep class com.subtrack.core.data.local.AppDatabase { *; }
-keep class com.subtrack.core.data.local.Converters { *; }
-keep class com.subtrack.core.data.local.entity.** { *; }

# Preserve Kotlinx Serialization route destinations
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.subtrack.app.ui.navigation.**$$serializer { *; }
-keepclassmembers class com.subtrack.app.ui.navigation.** {
    *** Companion;
}
-keepclasseswithmembers class com.subtrack.app.ui.navigation.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Preserve Android entry points declared in AndroidManifest.xml
-keep class com.subtrack.app.SubTrackApplication { *; }
-keep class com.subtrack.app.MainActivity { *; }
-keep class com.subtrack.app.receiver.** { *; }
-keep class com.subtrack.app.widget.** { *; }

# Strip debug/verbose Log calls from release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
