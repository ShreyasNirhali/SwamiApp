# Keeps line numbers, so that crash reports in Play Console can be read.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# WorkManager's database is created by reflection when the app starts. Room 2.6.1 keeps the class
# but not its constructor, and without the constructor the app closes before its first screen.
-keep class * extends androidx.room.RoomDatabase { void <init>(); }
