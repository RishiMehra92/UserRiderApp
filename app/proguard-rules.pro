# Add project specific ProGuard rules here.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# ---- Debugging ----
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ---- Preserve generic signatures, annotations, inner classes (critical for Gson, Retrofit, TypeToken) ----
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes *Annotation*
-keepattributes AnnotationDefault,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepattributes Exceptions

# ---- AndroidX / AppCompat ----
-keep class androidx.appcompat.widget.** { *; }

# ---- EventBus ----
-keepclassmembers class ** {
    @org.greenrobot.eventbus.Subscribe <methods>;
}
-keep enum org.greenrobot.eventbus.ThreadMode { *; }

# ---- PayTabs SDK ----
-keep public class com.payment.paymentsdk.** { *; }

# ---- Retrofit / OkHttp ----
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class com.squareup.okhttp3.** { *; }
-keep class retrofit2.** { *; }
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.*

# ---- Gson — TypeToken & generic signatures (required for R8 + Gson 2.9) ----
# MUST use full -keep (no allowobfuscation/allowshrinking) for Gson < 2.11
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken { *; }
-keep class com.google.gson.** { *; }

# Prevent R8 from stripping parameterized type info from anonymous TypeToken subclasses
-if class * extends com.google.gson.reflect.TypeToken
-keep,allowobfuscation class <1>

# ---- Gson — keep ALL @SerializedName / @Expose annotated fields globally ----
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepclassmembers class * {
    @com.google.gson.annotations.Expose <fields>;
}

# ---- Keep ALL Inride app model/data classes (Gson, Retrofit, EventBus) ----
# Core layer
-keep class com.inride.client.core.model.** { *; }
-keep class com.inride.client.core.network.** { *; }

# Domain layer
-keep class com.inride.client.domain.models.** { *; }

# Data layer
-keep class com.inride.client.data.** { *; }

# Presentation layer — models scattered across feature packages
-keep class com.inride.client.presentation.auth.account.ProfileModel { *; }
-keep class com.inride.client.presentation.changelocation.** { *; }
-keep class com.inride.client.presentation.schedule.ScheduleNewModel { *; }
-keep class com.inride.client.presentation.ridehistory.** { *; }
-keep class com.inride.client.presentation.ticket.** { *; }
-keep class com.inride.client.presentation.incomingcall.** { *; }
-keep class com.inride.client.presentation.promotion.** { *; }
-keep class com.inride.client.presentation.placepicker.** { *; }
-keep class com.inride.client.presentation.wallet.** { *; }
-keep class com.inride.client.presentation.hyper.** { *; }

# ---- Keep ALL enums in the app (R8 can break enum serialization) ----
-keepclassmembers enum com.inride.client.** {
    **[] $VALUES;
    public *;
}

# ---- Keep ALL data classes used in Gson fromJson/toJson (blanket rule) ----
# This catches any model class that might be missed by specific package rules
-keepclassmembers class com.inride.client.** {
    <fields>;
    <init>(...);
}

# ---- Firebase ----
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# ---- Glide ----
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}

# ---- Picasso ----
-dontwarn com.squareup.picasso.**

# ---- Socket.IO / SLF4J ----
-keep class io.socket.** { *; }
-dontwarn io.socket.**
-dontwarn org.slf4j.**

# ---- HyperPay / OPPWA ----
-keep class com.oppwa.mobile.** { *; }
-dontwarn com.oppwa.mobile.**

# ---- Facebook SDK ----
-keep class com.facebook.** { *; }
-dontwarn com.facebook.**

# ---- Lottie ----
-dontwarn com.airbnb.lottie.**

# ---- Google Play Services / Maps ----
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# ---- CameraX ----
-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

# ---- Compose ----
-dontwarn androidx.compose.**

# ---- Hilt / Dagger ----
-dontwarn dagger.**
-keep class dagger.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# ---- Calligraphy ----
-keep class io.github.inflationx.** { *; }
-dontwarn io.github.inflationx.**

# ---- WebSocket ----
-keep class org.java_websocket.** { *; }
-dontwarn org.java_websocket.**

# ---- General: keep Parcelable, Serializable ----
-keepclassmembers class * implements android.os.Parcelable {
    static ** CREATOR;
}
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ---- Keep app Activities, Services, Receivers (registered in manifest) ----
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
