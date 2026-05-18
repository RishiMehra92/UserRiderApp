# R8/Proguard rules for release builds.

# Preserve line numbers for Crashlytics stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep runtime annotations (required for EventBus/Retrofit reflection)
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions

# Retrofit + OkHttp
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Gson reflection models (release build safety)
# Keep serialized fields so R8 does not strip them from response models.
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Driver lookup response models are used heavily in polling/socket parsing.
-keep class com.inride.client.data.remote.response.** { *; }

# Domain models (API requests and responses)
-keep class com.inride.client.domain.models.** { *; }
-keepclassmembers class com.inride.client.domain.models.** {
    <fields>;
    <methods>;
}

# Core database models
-keep class com.inride.client.core.database.** { *; }

# EventBus
-keepclassmembers class * {
    @org.greenrobot.eventbus.Subscribe <methods>;
}
-keep enum org.greenrobot.eventbus.ThreadMode { *; }

# Keep core Android components
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.app.Application

# Keep Parcelable creators
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Generated missing-class suppressions from:
# app/build/outputs/mapping/release/missing_rules.txt

-dontwarn com.alipay.sdk.app.PayTask
-dontwarn com.iovation.mobile.android.FraudForceConfiguration
-dontwarn com.iovation.mobile.android.FraudForceManager
-dontwarn com.klarna.mobile.sdk.api.payments.KlarnaPaymentView
-dontwarn com.klarna.mobile.sdk.api.payments.KlarnaPaymentViewCallback
-dontwarn com.nsoftware.ipworks3ds.sdk.exception.InvalidInputException
-dontwarn com.nsoftware.ipworks3ds.sdk.exception.SDKRuntimeException
-dontwarn com.oppwa.mobile.connect.threeds.ChallengeCallback
-dontwarn com.oppwa.mobile.connect.threeds.OppThreeDSConfig$Builder
-dontwarn com.oppwa.mobile.connect.threeds.OppThreeDSConfig
-dontwarn com.oppwa.mobile.connect.threeds.OppThreeDSService$Callback
-dontwarn com.oppwa.mobile.connect.threeds.OppThreeDSService
-dontwarn com.oppwa.mobile.connect.threeds.OppThreeDSTransaction
-dontwarn com.oppwa.mobile.connect.threeds.constant.TransactionMode
-dontwarn io.card.payment.CardIOActivity
-dontwarn io.card.payment.CreditCard
-dontwarn org.bouncycastle.jsse.BCSSLParameters
-dontwarn org.bouncycastle.jsse.BCSSLSocket
-dontwarn org.bouncycastle.jsse.provider.BouncyCastleJsseProvider
-dontwarn org.conscrypt.Conscrypt$Version
-dontwarn org.conscrypt.Conscrypt
-dontwarn org.openjsse.javax.net.ssl.SSLParameters
-dontwarn org.openjsse.javax.net.ssl.SSLSocket
-dontwarn org.openjsse.net.ssl.OpenJSSE

# TensorFlow Lite (excluded from PayTabs to meet 16KB requirement)
-dontwarn org.tensorflow.lite.**
