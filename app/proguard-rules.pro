# Keep Room generated implementations and entities/projections
-keep class * extends androidx.room.RoomDatabase
-keep class com.subtrack.data.db.** { *; }
-keep class com.subtrack.sync.*Entity { *; }

# Keep Android manifest components (Activities, BroadcastReceivers, Widget, FileProvider)
-keep class com.subtrack.SubTrackApp { *; }
-keep class com.subtrack.MainActivity { *; }
-keep class com.subtrack.reminder.*Receiver { *; }
-keep class com.subtrack.widget.SubTrackWidgetReceiver { *; }
-keep class com.subtrack.widget.SubTrackWidget { *; }

# Keep enum names used for serialization (DataStore, Backup JSON/CSV, Room, Sync)
-keepclassmembers enum com.subtrack.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.subtrack.reminder.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Preserve stack trace line numbers for crash diagnostics
-keepattributes SourceFile,LineNumberTable
