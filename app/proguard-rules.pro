# Add project specific ProGuard rules here.
# By default, the flags in this file are applied to all build types.

# Keep Adhan library classes
-keep class com.batoulapps.adhan.** { *; }

# Keep our app entry points
-keep class com.salah.awkat.AlarmReceiver { *; }
-keep class com.salah.awkat.BootReceiver  { *; }
