# Consumer ProGuard rules for PQMagic AAR

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep PQMagic public API
-keep public class com.littleq.pqmagic.** { 
    public *; 
}

# Keep inner classes that are part of public API
-keepclassmembers class com.littleq.pqmagic.PQMagic$* {
    public *;
}