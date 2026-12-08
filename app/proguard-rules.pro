# ProGuard Rules for Positivo Lite
# Optimized for APK size < 8MB with R8 full mode

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class com.positivo.lite.**Hilt_* { *; }

# Keep Room database classes
-keep class com.positivo.lite.data.local.db.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * implements androidx.room.TypeConverter { *; }
-keepclassmembers class * implements androidx.room.TypeConverter {
    *;
}

# Keep Kotlinx Serialization
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Security Crypto
-keep class androidx.security.crypto.** { *; }

# Keep Kotlinx Coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep Kotlinx IO
-keep class kotlinx.io.** { *; }
-keep class kotlinx.koroutines.io.** { *; }

# Keep Kotlinx Datetime
-keep class kotlinx.datetime.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }
-keep class org.jetbrains.compose.** { *; }

# Keep Navigation
-keep class androidx.navigation.** { *; }

# Keep Lifecycle/ViewModel
-keep class androidx.lifecycle.** { *; }

# Keep Hilt Navigation Compose
-keep class androidx.hilt.navigation.compose.** { *; }

# Keep Material3
-keep class androidx.compose.material3.** { *; }

# Keep our domain models (Parcelable)
-keep class com.positivo.lite.domain.model.** { *; }

# Keep our ViewModels
-keep class com.positivo.lite.presentation.viewmodel.** { *; }

# Keep our UseCases
-keep class com.positivo.lite.domain.usecase.** { *; }

# Keep our Repository implementations
-keep class com.positivo.lite.data.repository.** { *; }

# Keep our Network classes (Tuya protocol, Discovery, Pairing)
-keep class com.positivo.lite.data.network.** { *; }

# Keep our Local classes (Database, Preferences, Crypto)
-keep class com.positivo.lite.data.local.** { *; }

# Keep DI modules
-keep class com.positivo.lite.di.** { *; }

# Keep Application class
-keep class com.positivo.lite.PositivoApplication { *; }

# Keep Navigation arguments (Parcelable)
-keep class com.positivo.lite.domain.model.Device { *; }
-keep class com.positivo.lite.domain.model.DiscoveredDevice { *; }

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

# Optimize enums
-optimizationpasses 5
-allowaccessmodification
-mergeinterfacesaggressively

# Remove unused resources (handled by shrinkResources)