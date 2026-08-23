# =============================================================================
# ControlHub — ProGuard / R8 Rules
# =============================================================================
# Production obfuscation and shrinking rules for the release build.
# =============================================================================

# ── General ──────────────────────────────────────────────────────────────────
-optimizationpasses 5
-dontusemixedcaseclassnames
-verbose
-dontpreverify
-allowaccessmodification
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Keep line numbers for crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── Kotlin ───────────────────────────────────────────────────────────────────
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}

# ── Coroutines ───────────────────────────────────────────────────────────────
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ── Jetpack Compose ─────────────────────────────────────────────────────────
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# ── Hilt / Dagger ────────────────────────────────────────────────────────────
-dontwarn dagger.**
-keep class dagger.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keepnames @dagger.hilt.android.lifecycle.HiltViewModel class *

# ── Room ─────────────────────────────────────────────────────────────────────
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# ── Apache SSHD (SSH / SFTP) ────────────────────────────────────────────────
-dontwarn org.apache.sshd.**
-keep class org.apache.sshd.** { *; }
-keepclassmembers class org.apache.sshd.** { *; }
-dontwarn org.bouncycastle.**
-keep class org.bouncycastle.** { *; }
-dontwarn net.i2p.crypto.**
-keep class net.i2p.crypto.** { *; }

# ── FreeRDP ──────────────────────────────────────────────────────────────────
-dontwarn com.freerdp.**
-keep class com.freerdp.** { *; }
-keepclasseswithmembernames class * {
    native <methods>;
}

# ── Tailscale ────────────────────────────────────────────────────────────────
-dontwarn com.tailscale.**
-keep class com.tailscale.** { *; }

# ── Ktor ─────────────────────────────────────────────────────────────────────
-dontwarn io.ktor.**
-keep class io.ktor.** { *; }
-keepclassmembers class io.ktor.** {
    volatile <fields>;
}

# ── Retrofit / OkHttp / Gson ────────────────────────────────────────────────
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

-keep class com.google.gson.** { *; }
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep data classes used for JSON serialization
-keep class com.controlhub.app.data.model.** { *; }
-keep class com.controlhub.app.data.remote.** { *; }

# ── Firebase ─────────────────────────────────────────────────────────────────
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# ── Enum ─────────────────────────────────────────────────────────────────────
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ── Parcelable ───────────────────────────────────────────────────────────────
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}

# ── Serializable ─────────────────────────────────────────────────────────────
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    !private <fields>;
    !private <methods>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ── ControlHub-specific ─────────────────────────────────────────────────────
# Keep connection protocol classes
-keep class com.controlhub.app.core.protocol.** { *; }
-keep class com.controlhub.app.core.crypto.** { *; }

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}
