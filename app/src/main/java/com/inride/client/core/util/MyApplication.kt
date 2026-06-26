package com.inride.client.core.util

import android.app.Activity
import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import android.widget.Toast
import androidx.multidex.MultiDex
import androidx.multidex.MultiDexApplication
import com.facebook.FacebookSdk
import com.facebook.appevents.AppEventsConstants
import com.facebook.appevents.AppEventsLogger
import com.google.android.gms.common.GooglePlayServicesNotAvailableException
import com.google.android.gms.common.GooglePlayServicesRepairableException
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.security.ProviderInstaller
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.PushFlags
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.socket.SocketManager
import com.inride.client.core.network.socket.SocketRequestManager
import com.inride.client.core.network.socket.SocketConstant
import com.inride.client.core.network.socket.SocketSessionController

import io.socket.client.Socket
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.*
import java.io.File


/**
 * Created by socomo20 on 8/22/15.
 */
open class MyApplication : MultiDexApplication(), Application.ActivityLifecycleCallbacks {
    private val logger = AppLogger.create<MyApplication>()

    var mActivity: Activity? = null
    var currentActivity: Activity? = null

    override fun onCreate() {
        super.onCreate()
        mInstance = this

        // Initialize custom crash handler to capture uncaught JVM exceptions
        try {
            val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler(CustomCrashHandler(applicationContext, defaultHandler))
        } catch (e: Exception) {
            logger.e("Failed to initialize CustomCrashHandler", e)
        }

        // Early initialization: Restore BASE_URL from Preferences so that Hilt injections
        // in Activities and ViewModels always see the correct URL from the start.
        var cachedUrl = Preferences.get(this, Preferences.REMOTE_BASE_URL)
        if (com.inride.client.core.network.retrofit.Constants.IS_DEV_MODE && cachedUrl.contains("api.inride-admin.com")) {
            cachedUrl = com.inride.client.core.network.retrofit.Constants.resolveBaseUrl(cachedUrl)
            Preferences.saveSync(this, Preferences.REMOTE_BASE_URL, cachedUrl)
            logger.w("Dev mode early restored BASE_URL rewritten to dev: $cachedUrl")
        }
        if (cachedUrl.isNotEmpty()) {
            com.inride.client.core.network.retrofit.Constants.updateBaseUrl(this, cachedUrl)
            logger.d("Early restored BASE_URL: ${com.inride.client.core.network.retrofit.Constants.BASE_URL}")
        }

        // Restore dynamic polyline and geocode URLs
        Preferences.get(this, Preferences.REMOTE_POLYLINE_URL).takeIf { it.isNotEmpty() }
            ?.let { 
                val resolvedPolyline = com.inride.client.core.network.retrofit.Constants.resolveBaseUrl(it)
                com.inride.client.core.network.retrofit.Constants.POLYLINE_URL = com.inride.client.core.network.retrofit.Constants.ensureTrailingSlash(resolvedPolyline) 
            }
        Preferences.get(this, Preferences.REMOTE_REVERSE_GEOCODE_URL).takeIf { it.isNotEmpty() }
            ?.let { com.inride.client.core.network.retrofit.Constants.REVERSE_GEOCODE_URL = com.inride.client.core.network.retrofit.Constants.resolveBaseUrl(it) }

        // Restore socket URL/path from last successful remote config so first app-start connection
        // does not fallback to hardcoded defaults.
        var socketUrl = Preferences.get(this, Preferences.REMOTE_SOCKET_URL)
        if (com.inride.client.core.network.retrofit.Constants.IS_DEV_MODE && socketUrl.contains("api.inride-admin.com")) {
            socketUrl = com.inride.client.core.network.retrofit.Constants.resolveBaseUrl(socketUrl)
            Preferences.saveSync(this, Preferences.REMOTE_SOCKET_URL, socketUrl)
        }
        if (socketUrl.isNotEmpty()) {
            SocketConstant.SERVER_URL = socketUrl
        }
        
        // Also ensure SocketConstant SERVER_URL itself is resolved
        SocketConstant.SERVER_URL = com.inride.client.core.network.retrofit.Constants.resolveBaseUrl(SocketConstant.SERVER_URL)
        SocketConstant.SERVER_URL_REQUEST = com.inride.client.core.network.retrofit.Constants.resolveBaseUrl(SocketConstant.SERVER_URL_REQUEST)

        Preferences.get(this, Preferences.REMOTE_SOCKET_REQUEST_URL).takeIf { it.isNotEmpty() }
            ?.let { SocketConstant.SERVER_URL_REQUEST = com.inride.client.core.network.retrofit.Constants.resolveBaseUrl(it) }
        val cachedChatPath = Preferences.get(this, Preferences.REMOTE_CHAT_SOCKET_PATH)
        SocketConstant.CHAT_SOCKET_PATH = if (cachedChatPath.isNotEmpty()) cachedChatPath else null
        val cachedRidesPath = Preferences.get(this, Preferences.REMOTE_RIDES_SOCKET_PATH)
        SocketConstant.RIDES_SOCKET_PATH = if (cachedRidesPath.isNotEmpty()) cachedRidesPath else null

        Foreground.init(this)
        Foreground.get().addListener(object : Foreground.Listener {
            override fun onBecameForeground() {
                SocketSessionController.connectIfEligible(
                    this@MyApplication,
                    "app_foreground"
                )
                com.inride.client.presentation.home.helper.ChasingPromotionManager.refresh(this@MyApplication)
            }
            override fun onBecameBackground() {
                if (isCallActive) {
                    logger.w("App moved to background, but call is active — keeping sockets alive.")
                } else {
                    logger.w("App moved to background, disconnecting all sockets...")
                    SocketSessionController.disconnect("app_background")
                }
            }
        })

        com.inride.client.presentation.home.helper.ChasingPromotionManager.refresh(this)

        // Initialize network connectivity monitor
        com.inride.client.core.network.NetworkMonitor.init(this)

        fbEvent()
        
        try {
            mInstance = this
            registerActivityLifecycleCallbacks(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // init socket
        REF_SMART_APPLICATION = this
        if (mSocketManager5009 == null) {
            mSocketManager5009 = SocketManager()
        }

        if (mSocketManager5012 == null) {
            mSocketManager5012 = SocketRequestManager()
        }

        // App cold-start path: reconnect sockets if session already exists.
        SocketSessionController.connectIfEligible(this, "app_create")

        try {
            ProviderInstaller.installIfNeeded(applicationContext)
        } catch (e: GooglePlayServicesRepairableException) {
            e.printStackTrace()
        } catch (e: GooglePlayServicesNotAvailableException) {
            e.printStackTrace()
        }

        // Warm up Google Maps renderer once at process start to reduce first map-open latency.
        try {
            MapsInitializer.initialize(
                applicationContext,
                MapsInitializer.Renderer.LATEST
            ) { renderer ->
                logger.d("MapWarmup: application renderer initialized: $renderer")
            }
        } catch (e: Exception) {
            logger.w("MapWarmup: application renderer init failed", e)
        }

        if (isOnline()) {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    logger.e("onComplete: new Token got: $token")
                    Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, token)
                }
            }
        }

        // --- NEW: Version-based cache clearing ---
        // If the app version has changed (new build installation), clear SharedPreferences
        // to prevent stale tokens or corrupted preferences from causing logout issues.
        try {
            val currentVersion = appVersion()
            val savedVersion = Preferences.getInt(this, Preferences.KEY_VERSION_CODE)
            if (currentVersion > savedVersion) {
                // For developers, we often don't want to logout on every build unless version actually changed.
                // In production builds, we clear to prevent stale settings.
                if (!com.inride.client.BuildConfig.DEBUG) {
                    logger.w("New production build detected (v$currentVersion > v$savedVersion). Clearing cache.")
                    Preferences.clearPreference(this)
                } else {
                    logger.i("Debug build detected. Preserving session for v$currentVersion")
                }
                Preferences.saveInt(this, Preferences.KEY_VERSION_CODE, currentVersion)
            }
        } catch (e: Exception) {
            logger.e("Failed to check version for cache clearing", e)
        }

        // Check and report any pending crash logs to the admin endpoint
        checkAndReportCrashes()
    }

    private fun checkAndReportCrashes() {
        try {
            val file = File(filesDir, "pending_crash_log.txt")
            if (file.exists()) {
                val logContent = file.readText()

                val crashPayload = JsonObject().apply {
                    addProperty("crashLog", logContent)
                }

                val apiInterface = ApiClient.client.create(ApiInterface::class.java)
                apiInterface.sendCrashLog(crashPayload).enqueue(object : Callback<JsonObject> {
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        if (response.isSuccessful) {
                            logger.i("Crash report successfully sent to API, deleting local file.")
                            file.delete()
                        } else {
                            logger.e("Failed to send crash report, API returned status: ${response.code()}")
                        }
                    }

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        logger.e("Failed to send crash report to API: ${t.message}", t)
                    }
                })
            }
        } catch (e: Exception) {
            logger.e("Error while checking/reporting crashes", e)
        }
    }

    private fun fbEvent() {
        FacebookSdk.setAutoInitEnabled(true)
        FacebookSdk.fullyInitialize()
        val logger = AppEventsLogger.newLogger(this)
        logger.logEvent(AppEventsConstants.EVENT_NAME_AD_CLICK)

        val params = Bundle().apply {
            putString(AppEventsConstants.EVENT_PARAM_CURRENCY, "USD")
            putString(AppEventsConstants.EVENT_PARAM_CONTENT_TYPE, "product")
            putString(AppEventsConstants.EVENT_PARAM_CONTENT_ID, "HDFU-8452")
        }

        logger.logEvent(
            AppEventsConstants.EVENT_NAME_ADDED_TO_CART,
            54.23,
            params
        )
    }

    fun refreshDeviceToken() {
        try {
            if (isOnline()) {
                try {
                    val apiInterface = ApiClient.client.create(ApiInterface::class.java)
                    val params = HashMap<String, String>()
                    params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN)
                    params["device_token"] = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN)
                    HomeUtil().putDefaultParams(params)
                    logger.i("refreshDeviceToken params: ${JSONObject(params as Map<*, *>)}")

                    val resultCall = apiInterface.refreshDeviceToken(params)
                    resultCall.enqueue(object : Callback<JsonObject> {
                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {}
                        override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                            t.printStackTrace()
                        }
                    })
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(base))
        MultiDex.install(this)
    }

    fun getSocketManager(): SocketManager? {
        logger.i("getSocketManager5009_CONNECT: ${mSocketManager5009?.isSocketConnected()}")
        return mSocketManager5009
    }

    fun getSocketRequestManager(): SocketRequestManager? {
        logger.i("getSocketManager5012_CONNECT: ${mSocketManager5012?.isSocketConnected()}")
        return mSocketManager5012
    }

    fun appVersion(): Int {
        return try {
            val pInfo = packageManager.getPackageInfo(packageName, 0)
            pInfo.versionCode
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            0
        }
    }
    fun appVersionName(): String {
        return try {
            val pInfo = packageManager.getPackageInfo(packageName, 0)
            pInfo.versionName ?: ""
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            ""
        }
    }

    fun osVersion(): String {
        return Build.VERSION.RELEASE
    }

    fun country(): String {
        return resources.configuration.locale.getDisplayCountry(Locale.getDefault())
    }

    fun deviceName(): String {
        return "${Build.MANUFACTURER}${Build.MODEL}"
    }

    fun getIPAddress(): String? {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val inetAddress = addresses.nextElement()
                    if (!inetAddress.isLoopbackAddress && inetAddress is Inet4Address) {
                        return inetAddress.hostAddress
                    }
                }
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getNetworkType(context: Context): String {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return "No Connection"
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return "No Connection"
            return when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
                else -> "No Connection"
            }
        } else {
            @Suppress("DEPRECATION")
            val activeNetwork = connectivityManager.activeNetworkInfo
            return if (activeNetwork != null) {
                when (activeNetwork.type) {
                    ConnectivityManager.TYPE_WIFI -> "Wi-Fi"
                    ConnectivityManager.TYPE_MOBILE -> "Mobile Data"
                    else -> "No Connection"
                }
            } else {
                "No Connection"
            }
        }
    }

    var toast: Toast? = null

    fun isOnline(): Boolean {
        return try {
            val connectManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            @Suppress("DEPRECATION")
            val activeNetwork = connectManager.activeNetworkInfo
            activeNetwork != null && (activeNetwork.type == ConnectivityManager.TYPE_WIFI || activeNetwork.type == ConnectivityManager.TYPE_MOBILE)
        } catch (e: Exception) {
            println("CheckConnectivity Exception: ${e.message}")
            false
        }
    }

    val currentLocale: Locale
        get() = resources.configuration.locale

    override fun onActivityCreated(activity: Activity, bundle: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}

    override fun onActivityResumed(activity: Activity) {
        logger.e("onActivityResumed: ${activity.componentName.className}, appMinimized=$appMinimized")
        appMinimized = false
        appActivity = activity.componentName.className
    }

    override fun onActivityPaused(activity: Activity) {
        logger.e("onActivityPaused: ${activity.componentName.className}, appMinimized=$appMinimized")
        appMinimized = true
        appActivity = activity.componentName.className
    }

    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, bundle: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_UI_HIDDEN && !isCallActive) {
            SocketSessionController.disconnect("trim_memory_ui_hidden")
        }
    }



    companion object {
        private val isCallActiveState = androidx.compose.runtime.mutableStateOf(false)
        @JvmStatic
        var isCallActive: Boolean
            get() = isCallActiveState.value
            set(value) { isCallActiveState.value = value }

        var ongoingCallStartTime: Long = 0L
        var ongoingEngagementId: String? = null
        var ongoingCallId: String? = null

        // ── Active Ride Vehicle Info Cache ─────────────────────────────────────
        // Populated by ArrivingDriverViewModel whenever driver info is updated.
        // Used by CallSocketManager & GCMIntentService to show vehicle info on call screens.
        @Volatile var currentRideCarModel: String = ""
        @Volatile var currentRideCarColor: String = ""
        @Volatile var currentRideLicensePlate: String = ""
        @Volatile var currentRideDriverName: String = ""
        @Volatile var currentRideDriverImage: String = ""
        
        private var mInstance: MyApplication? = null
        
        var mSocketManager5009: SocketManager? = null
        var mSocket5009: Socket? = null
        @JvmField
        var REF_SMART_APPLICATION: MyApplication? = null
        
        @JvmField
        var appMinimized = true
        @JvmField
        var appActivity = ""
        
        var mSocketManager5012: SocketRequestManager? = null
        var mSocketRequest5012: Socket? = null
        


        @JvmField
        var lastNotificationSoundTime: Long = 0

        @JvmStatic
        fun getInstance(): MyApplication {
            return mInstance!!
        }
    }
}
