# Keep OpenCV classes
-keep class org.opencv.** { *; }

# Keep Moshi adapters
-keep class com.hairdensity.tracker.data.remote.dto.** { *; }
-keepclassmembers class com.hairdensity.tracker.data.remote.dto.** { *; }

# Keep Room entities
-keep class com.hairdensity.tracker.data.local.db.entity.** { *; }
