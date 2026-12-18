# Room Database Keep Rules
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class * extends androidx.room.Dao
-dontwarn androidx.room.RoomDatabase
-keep class * implements androidx.room.migration.Migration
-keep class * extends androidx.room.migration.Migration
-keep class *_*Impl {
    <init>(...);
}
-keep @androidx.room.Entity class * { *; }

# ViewModel Keep Rules
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# OkHttp Keep Rules
-keepattributes Signature, InnerClasses, EnclosingMethod
-dontwarn okhttp3.**
-dontwarn okio.**

# Coil Image Loader Keep Rules
-keep class coil.** { *; }
-dontwarn coil.**

# Kotlin Coroutines Keep Rules
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.coroutines.android.AndroidDispatcherFactory {
    public *** createDispatcher(...);
}
-dontwarn kotlinx.coroutines.**
