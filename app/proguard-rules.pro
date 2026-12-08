# Keeps crash reports readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Backups are written by Gson, which names the JSON fields after these properties.
# Renaming them would make existing backup files unreadable.
-keep class com.example.pattern.data.model.BackupDto { *; }
-keep class com.example.pattern.data.local.entity.** { *; }

# An annotation that Play Review refers to but does not ship.
-dontwarn com.google.android.gms.common.annotation.NoNullnessRewrite
