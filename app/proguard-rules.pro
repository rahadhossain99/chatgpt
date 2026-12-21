-keep class com.rahat.glasschat.data.** { *; }
-keep enum com.rahat.glasschat.** { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <methods>;
}
-keep class androidx.lifecycle.AndroidViewModel { *; }
-keep class org.json.** { *; }
-dontwarn kotlin.**
