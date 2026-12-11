# Keeps crash reports readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Backups are read and written by Gson, by reflection: keep the backup classes and their fields,
# and the generic types of their lists, so that Gson knows what a list holds. The JSON names are
# fixed by @SerializedName, so the database entities need no rule.
-keepattributes Signature
-keep class com.emreuyar.pattern.data.model.backup.BackupDto { <init>(...); <fields>; }
-keep class com.emreuyar.pattern.data.model.backup.HabitBackup { <init>(...); <fields>; }
-keep class com.emreuyar.pattern.data.model.backup.DailyStateBackup { <init>(...); <fields>; }
-keep class com.emreuyar.pattern.data.model.backup.SettingsBackup { <init>(...); <fields>; }

# An annotation that Play Review refers to but does not ship.
-dontwarn com.google.android.gms.common.annotation.NoNullnessRewrite
