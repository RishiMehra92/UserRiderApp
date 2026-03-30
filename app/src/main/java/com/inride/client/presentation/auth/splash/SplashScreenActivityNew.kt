package com.inride.client.presentation.auth.splash

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import com.inride.client.core.base.BaseComposeActivity
// installSplashScreen removed — using custom Lottie splash directly
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.Gson
 import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.verifyOTP.Datum
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.R
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication

import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.activity.NoInternetActivityNew
 import com.inride.client.core.common.Preferences
import com.inride.client.data.cache.ApiCacheManager
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.auth.signup.SignupNameActivityNew
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.network.socket.SocketConstant
import com.inride.client.presentation.arriving.ArrvingDriverActivityNew

import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Locale
import com.inride.client.presentation.auth.splash.ui.SplashScreen

// ─── Dialog State ───────────────────────────────────────────────
sealed class SplashDialogState {
    object None : SplashDialogState()
    data class Update(
        val title: String,
        val message: String,
        val isForce: Boolean,
        val url: String
    ) : SplashDialogState()

    object TryAgain : SplashDialogState()
    object LocationPermission : SplashDialogState()
}

@AndroidEntryPoint
class SplashScreenActivityNew : BaseComposeActivity() {

    private val viewModel: SplashViewModel by viewModels()

    // Phase 1C: HomeRepository for prefetching Home data before navigation
    @javax.inject.Inject
    lateinit var homeRepository: com.inride.client.data.repository.HomeRepository

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationManager: LocationManager

    private var mFirebaseRemoteConfig: FirebaseRemoteConfig? = null
    private var isDialogShow = true
    private var letsAttemptAgain = 0
    private var urlRetryIndex = 0          // current index in baseUrls being tried
    private var urlRetryCount = 0          // how many URLs we've tried so far
    private var maxUrlRetries =
        3          // max retries (overwritten by urlCount from remote config)
    private val baseUrls = mutableListOf<String>()
    private var isLoginObserverAttached = false
    private var isLoginSuccess = false  // true once login SUCCESS received
    private var isRemoteConfigDone = false // guards against double-proceed (timeout vs Firebase)
    private var isLocationPrefetched = false // location fetched in parallel
    private var fastPathUrl: String? = null  // URL used by fast path login

    private val handler = Handler(Looper.getMainLooper())

    // Navigation coordination: wait for BOTH animation + business logic
    private var isAnimationComplete = false
    private var pendingNavigation: (() -> Unit)? = null
    private var splashStartTime = 0L  // timing

    // Remote Config — app_update > customer_android
    private var rcLatestVersion = 0
    private var rcMinVersion = 0
    private var rcForceUpdate = 0
    private var rcPlayStoreUrl = ""
    private var rcUpdateTitle = ""
    private var rcUpdateText = ""

    // Compose dialog state
    private var dialogState by mutableStateOf<SplashDialogState>(SplashDialogState.None)

    companion object {
        private const val TAG = "SplashNew"
        private const val ALL_PERMISSIONS_RESULT = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // No installSplashScreen() — Lottie animation plays directly.
        // Theme.Bee.Splash sets windowBackground=dark_blue to avoid white flash.
        super.onCreate(savedInstanceState)
        splashStartTime = System.currentTimeMillis()
       // Log.d(TAG, "⏱ onCreate START")
        setupStatusBar()

        // ── Compose UI ──────────────────────────────────────────
        setThemedContent {
                SplashScreen(
                    onScreenClick = { showLocation() },
                    onAnimationComplete = { onLottieAnimationComplete() }
                )

                // Dialog layer
                when (val state = dialogState) {
                    is SplashDialogState.Update -> {
                        UpdateDialog(
                            title = state.title,
                            message = state.message,
                            isForceUpdate = state.isForce,
                            onUpdate = {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(state.url)))
                            },
                            onCancel = {
                                dialogState = SplashDialogState.None
                                proceedAfterConfig()
                            }
                        )
                    }

                    is SplashDialogState.TryAgain -> {
                        TryAgainDialog(
                            title = getString(R.string.something_went_wrong),
                            message = getString(R.string.unable_to_connect_server),
                            onTryAgain = {
                                dialogState = SplashDialogState.None
                                isDialogShow = true
                                fetchRemoteConfig()
                            }
                        )
                    }

                    is SplashDialogState.LocationPermission -> {
                        LocationPermissionDialog(
                            onSettings = {
                                dialogState = SplashDialogState.None
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                intent.data = Uri.fromParts("package", packageName, null)
                                startActivity(intent)
                            },
                            onCancel = {
                                dialogState = SplashDialogState.None
                                startActivity(
                                    Intent(
                                        this@SplashScreenActivityNew,
                                        ChooseLoginActivityNew::class.java
                                    )
                                )
                                finish()
                                overridePendingTransition(R.anim.left_in, R.anim.left_out)
                            }
                        )
                    }

                    SplashDialogState.None -> { /* No dialog */
                    }

            }
        }

        // ── Init logic (unchanged) ──────────────────────────────
        Preferences.saveBool(this, Preferences.IS_POPUP_DISPLAYED, false)
        Preferences.save(this, Preferences.POPUP_URL, "")

        FirebaseApp.initializeApp(this)
        fetchDeviceToken()

        Preferences.saveBool(this, Preferences.KEY_DISPLAY_POPUP_IMAGE, false)
        Constants.BASE_URL = Preferences.get(this, Preferences.REMOTE_BASE_URL)

        mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(0)
            .build()
        mFirebaseRemoteConfig?.setConfigSettingsAsync(configSettings)

        MyApplication.getInstance().mActivity = this

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        if (!MyApplication.getInstance().isOnline()) {
            handler.postDelayed({
                startActivity(Intent(this, NoInternetActivityNew::class.java))
            }, 500)
            return
        }

        // Safety fallback: if Lottie callback is missed for any reason,
        // force-mark animation as complete after 2.5 seconds max.
        handler.postDelayed({
            if (!isAnimationComplete) {
                onLottieAnimationComplete()
            }
        }, 2500)

        // Start location fetch in PARALLEL (don't wait)
        prefetchLocation()

        // ── FAST PATH for returning users ──
        // If we have cached BASE_URL + access_token, start login API
        // IMMEDIATELY in parallel with Remote Config. Don't wait.
        val cachedUrl = Preferences.get(this, Preferences.REMOTE_BASE_URL)
        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN).orEmpty()

        if (!cachedUrl.isNullOrEmpty() && accessToken.isNotEmpty()) {
            fastPathUrl = cachedUrl  // remember which URL fast path used
            Constants.BASE_URL = cachedUrl
            Log.d(TAG, "Fast-path login starting with URL: $cachedUrl")
            Log.d(TAG, "ENCRYPTION_URLS at fast-path: ${Preferences.get(this, Preferences.ENCRYPTION_URLS)}")
            observeLoginState()
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE).orEmpty()
            val lng = Preferences.get(this, Preferences.KEY_LONGITUDE).orEmpty()
            val deviceToken = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN).orEmpty()
            viewModel.loginWithAccessToken(accessToken, lat, lng, deviceToken)
        }

        // Remote Config fetches in parallel — updates URL/socket/config silently
        fetchRemoteConfig()
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVE VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun observeLoginState() {
        if (isLoginObserverAttached) return
        isLoginObserverAttached = true

        viewModel.loginState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                   // Log.d(TAG, "Login loading...")
                }

                is BaseResult.Success -> {
                    isLoginSuccess = true
                    resetRetryState()
                    handleLoginSuccess(result.data)
                }

                is BaseResult.Error -> {
//                    Log.e(
//                        TAG,
//                        "⏱ Login ERROR at ${System.currentTimeMillis() - splashStartTime}ms: code=${result.code} ${result.message}"
//                    )
                    if (result.code == 401) {
                        // HTTP 401 — token is invalid/expired, redirect to login
                        logoutUser()
                    } else {
                        fetchCurrentUrl()
                    }
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FIREBASE REMOTE CONFIG
    // ─────────────────────────────────────────────────────────────

    private fun fetchRemoteConfig() {
        // For returning users, login was already started (fast path).
        // Remote Config timeout only matters for NEW users (no cached URL).
        val cachedUrl = Preferences.get(this, Preferences.REMOTE_BASE_URL)
        val hasToken = Preferences.get(this, Preferences.ACCESS_TOKEN).orEmpty().isNotEmpty()

        if (!cachedUrl.isNullOrEmpty() && !hasToken) {
            // New user with cached URL but no token — proceed after timeout
            handler.postDelayed({
                if (!isRemoteConfigDone) {
                    //Log.w(TAG, "Remote Config timeout (2s) — proceeding with cached URL")
                    isRemoteConfigDone = true
                    Constants.BASE_URL = cachedUrl
                    proceedAfterConfig()
                }
            }, 2000)
        }

        mFirebaseRemoteConfig?.fetchAndActivate()
            ?.addOnCompleteListener(this) { task ->
                if (!isRemoteConfigDone) {
                    isRemoteConfigDone = true
                    if (task.isSuccessful) {
                        applyConfig()
                    } else {
                        tryAgainDialog()
                    }
                } else {
                    // Timeout already fired and proceeded — silently apply fresh config values
                    // for socket/encryption settings but do NOT navigate again
                    if (task.isSuccessful) {
                        try {
                            //   val jsonString = mFirebaseRemoteConfig?.getString("url_config")
                            val jsonString = mFirebaseRemoteConfig?.getString("customer_config_url_live")
                                ?: return@addOnCompleteListener
                            val json = org.json.JSONObject(jsonString)
                            SocketConstant.SERVER_URL =
                                json.optString("socket_url", SocketConstant.SERVER_URL)
                            SocketConstant.SERVER_URL_REQUEST =
                                json.optString("socket_5013", SocketConstant.SERVER_URL_REQUEST)
                      //      Log.d(TAG, "Remote Config arrived late — silent update applied")
                        } catch (_: Exception) {
                        }
                    }
                }
            }
    }

        private fun applyConfig() {
        try {
            //  val jsonString = mFirebaseRemoteConfig?.getString("url_config") ?: return
                 val jsonString = mFirebaseRemoteConfig?.getString("customer_config_url_live").orEmpty()
//           val jsonString = mFirebaseRemoteConfig?.getString("url_config_test") ?: return
            Log.d("customer_config_url_live",jsonString)

            // If config key is empty/missing, fall back to cached URL and proceed
            if (jsonString.isEmpty()) {
                Log.w(TAG, "customer_config_url_live is empty — using cached URL")
                val cachedUrl = Preferences.get(this, Preferences.REMOTE_BASE_URL)
                if (!cachedUrl.isNullOrEmpty()) {
                    Constants.BASE_URL = cachedUrl
                    // Restore cached dynamic URLs
                    Preferences.get(this, Preferences.REMOTE_POLYLINE_URL).takeIf { it.isNotEmpty() }
                        ?.let { Constants.POLYLINE_URL = Constants.ensureTrailingSlash(it) }
                    Preferences.get(this, Preferences.REMOTE_REVERSE_GEOCODE_URL).takeIf { it.isNotEmpty() }
                        ?.let { Constants.REVERSE_GEOCODE_URL = it }
                    proceedAfterConfig()
                } else {
                    tryAgainDialog()
                }
                return
            }

            // Socket paths now come from config as chat_socket_path / rides_socket_path
            Log.e("url_config_test", jsonString)

            val jsonConfig = JSONObject(jsonString)
            val urlCountFromConfig = jsonConfig.optString("url_iterator-value", "3").toIntOrNull() ?: 3
            maxUrlRetries = if (urlCountFromConfig > 0) urlCountFromConfig else 3

            // Collect all available URLs from remote config
            baseUrls.clear()
            for (i in 0 until maxUrlRetries) {
                val key = if (i == 0) "prod_url_client" else "prod_url_client$i"
                if (jsonConfig.has(key)) {
                    baseUrls.add(jsonConfig.getString(key))
                }
            }

            // Set the first URL as current base URL
            if (baseUrls.isNotEmpty()) {
                Preferences.save(this, Preferences.REMOTE_BASE_URL, baseUrls[0])
                Constants.BASE_URL = baseUrls[0]
                Preferences.save(this, Preferences.BASE_URL_LIST, Gson().toJson(baseUrls))
            } else {
                // No URLs found in config — show error dialog
              //  Log.e(TAG, "No base URLs found in remote config")
                tryAgainDialog()
                return
            }

            // Reset retry state for fresh config
            urlRetryIndex = 0
            urlRetryCount = 0
            Log.d(TAG, "Base URL set: ${Constants.BASE_URL}, total URLs: ${baseUrls.size}")

            // prod_url_driver3 may be absent in newer config — safe-get
            val wssPUD = jsonConfig.optString("prod_url_driver3", "")
            if (wssPUD.isNotEmpty()) {
                Preferences.save(this, Preferences.WEBSOCKET_URL, wssPUD)
            }



            // Socket URLs — use optString so missing keys don't crash
            jsonConfig.optString("socket_url", "").takeIf { it.isNotEmpty() }
                ?.let { SocketConstant.SERVER_URL = it }
            jsonConfig.optString("socket_5013", "").takeIf { it.isNotEmpty() }
                ?.let { SocketConstant.SERVER_URL_REQUEST = it }

            // Socket paths — chat and rides use separate namespaces
            jsonConfig.optString("chat_socket_path", "").takeIf { it.isNotEmpty() }
                ?.let { SocketConstant.CHAT_SOCKET_PATH = it }
            jsonConfig.optString("rides_socket_path", "").takeIf { it.isNotEmpty() }
                ?.let { SocketConstant.RIDES_SOCKET_PATH = it }
            Log.d(TAG, "Socket paths — chat: ${SocketConstant.CHAT_SOCKET_PATH}, rides: ${SocketConstant.RIDES_SOCKET_PATH}")

            jsonConfig.optString("payout_url", "").takeIf { it.isNotEmpty() }
                ?.let { Preferences.save(this, Preferences.PAYOUT_BASE_URL, it) }

            // Dynamic polyline URL from remote config — falls back to OPEN_STREET_POLYLINE_URL if not set
            jsonConfig.optString("POLYLINE_ULR", "").takeIf { it.isNotEmpty() }
                ?.let {
                    Constants.POLYLINE_URL = Constants.ensureTrailingSlash(it)
                    Preferences.save(this, Preferences.REMOTE_POLYLINE_URL, it)
                    Log.d(TAG, "POLYLINE_URL set from remote config: ${Constants.POLYLINE_URL}")
                }

            // Dynamic reverse geocode URL from remote config
            jsonConfig.optString("REVERSE_GEOCODE_ULR", "").takeIf { it.isNotEmpty() }
                ?.let {
                    Constants.REVERSE_GEOCODE_URL = it
                    Preferences.save(this, Preferences.REMOTE_REVERSE_GEOCODE_URL, it)
                        Log.d(TAG, "REVERSE_GEOCODE_URL set from remote config: $it")
                }

            // Connect socket in background — don't block splash navigation
            Thread { MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.connectSocket(this) }.start()

            parseAppUpdateConfig(jsonConfig)

            if (checkRemoteConfigForceUpdate()) return

            // If login is already in progress (fast path for returning users),
            // check if Remote Config returned a DIFFERENT URL. If so, and login
            // hasn't succeeded yet, re-trigger login with the correct URL.
            if (isLoginObserverAttached) {
                val newUrl = baseUrls.firstOrNull()
                if (!isLoginSuccess && newUrl != null) {
                    // Fast-path login may have failed before remote config arrived.
                    // Always retry if login hasn't succeeded yet — dismiss any dialog.
                    Log.d(TAG, "Remote config ready, login not done — retrying with URL: $newUrl")
                    dialogState = SplashDialogState.None
                    resetRetryState()
                    Constants.BASE_URL = newUrl
                    val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN).orEmpty()
                    val lat = Preferences.get(this, Preferences.KEY_LATITUDE).orEmpty()
                    val lng = Preferences.get(this, Preferences.KEY_LONGITUDE).orEmpty()
                    val deviceToken = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN).orEmpty()
                    viewModel.loginWithAccessToken(accessToken, lat, lng, deviceToken)
                }
                // If isLoginSuccess is already true, remote config just updates URLs silently
            } else {
                proceedAfterConfig()
            }
            // encryptURLCustomer may be empty or absent in config — safe-get
//            val encryptArray = if (jsonConfig.has("encryptURLCustomer")) {
//                jsonConfig.optJSONArray("encryptURLCustomer")
//            } else null
//            if(encryptArray.toString().isNotEmpty()){
//                Preferences.save(this, Preferences.ENCRYPTION_URLS, encryptArray?.toString() ?: "[]")
//            }

        } catch (e: Exception) {
            Log.e(TAG, "applyConfig failed: ${e.message}", e)
            // Try cached URL before showing error
            val cachedUrl = Preferences.get(this, Preferences.REMOTE_BASE_URL)
            if (!cachedUrl.isNullOrEmpty()) {
                Log.w(TAG, "applyConfig failed — proceeding with cached URL: $cachedUrl")
                Constants.BASE_URL = cachedUrl
                // Restore cached dynamic URLs
                Preferences.get(this, Preferences.REMOTE_POLYLINE_URL).takeIf { it.isNotEmpty() }
                    ?.let { Constants.POLYLINE_URL = Constants.ensureTrailingSlash(it) }
                Preferences.get(this, Preferences.REMOTE_REVERSE_GEOCODE_URL).takeIf { it.isNotEmpty() }
                    ?.let { Constants.REVERSE_GEOCODE_URL = it }
                proceedAfterConfig()
            } else if (letsAttemptAgain == 0) {
                letsAttemptAgain = 1
                fetchRemoteConfig()
            } else {
                tryAgainDialog()
            }
        }
    }

    private fun parseAppUpdateConfig(jsonConfig: JSONObject) {
        try {
            var appUpdateObj = jsonConfig.optJSONObject("app_update")

            if (appUpdateObj == null) {
                val raw = mFirebaseRemoteConfig?.getString("app_update") ?: ""
                //  Log.d(TAG, "app_update separate key raw: $raw")
                if (raw.isNotEmpty()) {
                    appUpdateObj = JSONObject(raw)
                }
            }

            if (appUpdateObj == null) {
                val rcValue = mFirebaseRemoteConfig?.getValue("app_update")?.asString() ?: ""
                // Log.d(TAG, "app_update getValue raw: $rcValue")
                if (rcValue.isNotEmpty()) {
                    appUpdateObj = JSONObject(rcValue)
                }
            }

            if (appUpdateObj == null) {
                // Log.w(TAG, "app_update not found in url_config or as separate key")
                return
            }

            //  Log.d(TAG, "app_update JSON: $appUpdateObj")

            val customerAndroid = appUpdateObj.optJSONObject("customer_android")
                ?: // Log.w(TAG, "customer_android not found inside app_update")
                return

            rcLatestVersion = customerAndroid.optInt("latest_version", 0)
            rcMinVersion = customerAndroid.optInt("min_version", 0)
            rcForceUpdate = try {
                customerAndroid.optInt("force_update", 0)
            } catch (_: Exception) {
                0
            }
            if (rcForceUpdate == 0 && customerAndroid.has("force_update")) {
                try {
                    if (customerAndroid.optBoolean("force_update", false)) {
                        rcForceUpdate = 1
                    }
                } catch (_: Exception) {
                }
            }
            rcPlayStoreUrl = customerAndroid.optString("play_store_url", "")
            rcUpdateTitle = customerAndroid.optString("title", "")
            rcUpdateText = customerAndroid.optString("text", "")

//            Log.d(TAG, "app_update parsed: latest=$rcLatestVersion, min=$rcMinVersion, force=$rcForceUpdate, url=$rcPlayStoreUrl")
//            Log.d("APP_VERSION_CODE", BuildConfig.VERSION_CODE.toString())
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing app_update config", e)
        }
    }

    private fun checkRemoteConfigForceUpdate(): Boolean {
        val currentVersion = MyApplication.getInstance().appVersion()
        //  Log.d(TAG, "checkRemoteConfigForceUpdate: currentVersion=$currentVersion, rcLatest=$rcLatestVersion, rcMin=$rcMinVersion, rcForce=$rcForceUpdate")

        if (rcLatestVersion > 0 && currentVersion < rcLatestVersion) {
            val isForce = rcForceUpdate == 1 || currentVersion < rcMinVersion
            // Log.d(TAG, "checkRemoteConfigForceUpdate: update needed, isForce=$isForce")
            showRemoteConfigUpdateDialog(isForce)
            return true
        }
        return false
    }

    private fun showRemoteConfigUpdateDialog(isForce: Boolean) {
        dialogState = SplashDialogState.Update(
            title = rcUpdateTitle,
            message = rcUpdateText,
            isForce = isForce,
            url = rcPlayStoreUrl
        )
    }

    // ─────────────────────────────────────────────────────────────
    // FAST PATH: after Remote Config is done, go straight to login
    // Location was already fetched in parallel during startup.
    // ─────────────────────────────────────────────────────────────

    private fun proceedAfterConfig() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        val ungranted = permissions.filter {
            ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (ungranted.isNotEmpty()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(ungranted.toTypedArray(), ALL_PERMISSIONS_RESULT)
            } else {
                proceedToLoginOrChoose()
            }
        } else {
            proceedToLoginOrChoose()
        }
    }

    /**
     * Skip location wait — use whatever was prefetched. Go straight to
     * login if token exists, or to ChooseLogin otherwise.
     */
    @Suppress("DEPRECATION")
    private fun proceedToLoginOrChoose() {
        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
        if (accessToken.isNullOrEmpty()) {
            navigateWhenReady {
                startActivity(Intent(this, ChooseLoginActivityNew::class.java))
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } else {
            callLoginViaViewModel()
        }
    }

    /**
     * Prefetch location in parallel with Remote Config. Saves to prefs
     * so it's available when login is called.
     */
    private fun prefetchLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return // no permission yet — will be requested later
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
                    Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
                }
                isLocationPrefetched = true
            }
            .addOnFailureListener {
               // Log.w(TAG, "Prefetch location failed: ${it.message}")
                isLocationPrefetched = true
            }
    }

    @Suppress("DEPRECATION")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == ALL_PERMISSIONS_RESULT) {
            val fineGranted = ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!fineGranted && !coarseGranted) {
                requiredPermissionDialog()
            } else {
                // Permission just granted — quickly fetch location then proceed
                prefetchLocation()
                proceedToLoginOrChoose()
            }
        }
    }

    private fun showLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            navigateWhenReady {
                startActivity(Intent(this, ChooseLoginActivityNew::class.java))
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener(this) { location ->
                if (location != null) {
                    Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
                    Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
                }

                // Proceed regardless of location (null location is OK)
                if (location == null) {
                    //   Log.w(TAG, "lastLocation is null, proceeding without location")
                }

                val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
                if (accessToken.isNullOrEmpty()) {
                    navigateWhenReady {
                        startActivity(Intent(this, ChooseLoginActivityNew::class.java))
                        finish()
                        overridePendingTransition(R.anim.left_in, R.anim.left_out)
                    }
                } else {
                    callLoginViaViewModel()
                }
            }
            .addOnFailureListener { _e ->
                // Log.e(TAG, "FusedLocation failed: ${_e.message}")
                val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
                if (accessToken.isNullOrEmpty()) {
                    navigateWhenReady {
                        startActivity(Intent(this, ChooseLoginActivityNew::class.java))
                        finish()
                        overridePendingTransition(R.anim.left_in, R.anim.left_out)
                    }
                } else {
                    callLoginViaViewModel()
                }
            }
    }

    // ─────────────────────────────────────────────────────────────
    // CALL LOGIN VIA VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun callLoginViaViewModel() {
        if (!MyApplication.getInstance().isOnline()) return

        // Ensure BASE_URL is set before triggering ViewModel/Retrofit
        if (Constants.BASE_URL.isNullOrEmpty()) {
            //Log.e(TAG, "BASE_URL is still empty, cannot call login")
            tryAgainDialog()
            return
        }

        // Attach observer (safe to call multiple times — guarded internally)
        observeLoginState()

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: return
        val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        val deviceToken = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN) ?: ""

        viewModel.loginWithAccessToken(accessToken, lat, lng, deviceToken)
    }

    // ─────────────────────────────────────────────────────────────
    // HANDLE LOGIN SUCCESS
    // ─────────────────────────────────────────────────────────────

    private fun handleLoginSuccess(response: VerifyOTPResponse) {
        val flag = response.flag ?: run {
            Log.w(TAG, "Login response flag is null, trying next URL")
            fetchCurrentUrl()
            return
        }
        Log.d(TAG, "handleLoginSuccess: flag=$flag, data=${response.data != null}, encryptData=${response.encryptedData?.take(20)}")

        when {
            flag == 401 -> logoutUser()
            flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal() -> processSuccessResponse(response)
            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                Log.w(TAG, "Auth login failure, trying next URL")
                fetchCurrentUrl()
            }

            else -> handleNonSuccessFlag(response)
        }
    }

    private fun processSuccessResponse(response: VerifyOTPResponse) {
        val gson = Gson()

        val encryptionUrls = Preferences.get(this, Preferences.ENCRYPTION_URLS).orEmpty()
        if (encryptionUrls.contains("login_using_access_token")) {
            try {
                val decryptedData = EncryptionUtils.decrypt(response.encryptedData ?: "")
                if (!decryptedData.isNullOrEmpty()) {
                    val datum = gson.fromJson(decryptedData, Datum::class.java)
                    response.data = datum
                }
            } catch (e: Exception) {
                Log.e(TAG, "processSuccessResponse: decryption failed", e)
            }
        }

        // If data is still null, try decrypting encryptedData as fallback
        // (handles case where ENCRYPTION_URLS wasn't saved yet during fast-path login)
        if (response.data == null && !response.encryptedData.isNullOrEmpty()) {
            try {
                val decryptedData = EncryptionUtils.decrypt(response.encryptedData ?: "")
                if (!decryptedData.isNullOrEmpty()) {
                    val datum = gson.fromJson(decryptedData, Datum::class.java)
                    response.data = datum
                    Log.d(TAG, "processSuccessResponse: fallback decryption succeeded")
                }
            } catch (e: Exception) {
                Log.e(TAG, "processSuccessResponse: fallback decryption failed", e)
            }
        }

        val data = response.data
        if (data == null) {
            Log.e(TAG, "processSuccessResponse: response.data is null — showing retry dialog")
            tryAgainDialog()
            return
        }

        // Batch all pre-navigation prefs into single write
        val preBatch = HashMap<String, Any>()

        val lang = (if (!data.locale.isNullOrEmpty()) data.locale
        else Preferences.get(this, Preferences.KEY_LANGUAGE).let {
            if (it.isNullOrEmpty()) LocaleHelper.getLanguage(MyApplication.getInstance()) else it
        }) ?: ""
        preBatch[Preferences.KEY_LANGUAGE] = lang
        changeLang()

        preBatch[Preferences.KEY_MAP_SEQUANCE] =
            if (data.mapPriority != null) gson.toJson(data.mapPriority) else ""

        if (data.APP_TEXT != null) {
            preBatch[Preferences.KEY_SESSION_TEXT] = gson.toJson(data.APP_TEXT?.session_text)
            preBatch[Preferences.KEY_MORE_OFFER] = gson.toJson(data.APP_TEXT?.more_offer)
        } else {
            preBatch[Preferences.KEY_MORE_OFFER] = ""
        }

        preBatch[Preferences.KEY_PROMO_SETTING] =
            if (data.promo_code_setting != null) gson.toJson(data.promo_code_setting) else ""
        preBatch[Preferences.KEY_Reverse_SEQUANCE] =
            if (data.reverseApiPriority != null) gson.toJson(data.reverseApiPriority) else ""
        preBatch[Preferences.KEY_SEARCH_SEQUANCE] =
            if (data.searchPriority != null) gson.toJson(data.searchPriority) else ""
        preBatch[Preferences.MIN_RECHARGE] = data.min_recharge_amount

        Preferences.saveBatch(this, preBatch)

        val isNewUser = data.is_new_user
        if (isNewUser != null && isNewUser) {
            navigateWhenReady {
                val intent = Intent(this, SignupNameActivityNew::class.java)
                intent.putExtra("phoneNumber", data.phoneNo)
                startActivity(intent)
                finish()
            }
            return
        }

        saveUserDataToPreferences(data, response, gson)

        // Phase 2B: Mark login data as fresh so HomeActivityNew can skip
        // redundant get_settings call (google_key, feature flags already saved)
        Preferences.save(
            this, ApiCacheManager.KEY_LOGIN_DATA_TIMESTAMP,
            System.currentTimeMillis().toString()
        )

        handleEngagementStatus(data, response, gson)
    }

    private fun saveUserDataToPreferences(data: Datum, response: VerifyOTPResponse, gson: Gson) {
        // Single batch write instead of 30+ individual writes
        val batch = HashMap<String, Any>()
        batch[Preferences.KEY_IS_SOCKET] = data.is_socket ?: false
        batch[Preferences.KEY_INVITE_MESSAGE] = data.invite_message ?: ""
        batch[Preferences.KEY_GOOGLE_MAP_KEY] = data.googleKey ?: ""
        batch[Preferences.KEY_IS_HOURLY_RIDE] = data.is_houry_ride_enabled ?: 0
        batch[Preferences.KEY_IS_WALLET_ENABLE] = data.is_wallet_enabled ?: 0
        if (data.is_wallet_enabled == 0) {
            batch[Preferences.KEY_PAYMENT_PREFERENCE] = "1"
        }
        batch[Preferences.KEY_PAY_TAB] = data.pay_tab ?: ""
        batch[Preferences.KEY_PAYOUT_NOTE] = data.payout_note ?: ""
        batch[Preferences.KEY_PAYOUT_ERROR] = data.payout_error_message ?: ""
        batch[Preferences.KEY_PAYOUT_MIN_AMT] = data.min_payout_amount ?: 0
        batch[Preferences.KEY_PAYOUT_ERROR_LOW_WALLET] = data.payout_error_message_low_wallet ?: ""
        batch[Preferences.KEY_CUSTOMER_LOCATION_TIMER] =
            data.update_customer_ride_location_timer ?: ""
        batch[Preferences.KEY_SIP_SERVER] = data.sip_server ?: ""
        batch[Preferences.KEY_USER_ID] = data.userId ?: ""
        batch[Preferences.IS_NEW_PROMO] = data.is_new_promo ?: 0

        batch[Constants.Is_login] = "1"
        batch[Preferences.USER_IMAGE] = data.userImage ?: ""
        batch[Preferences.USER_NAME] = data.userName ?: ""
        batch[Preferences.USER_EMAIL] = data.userEmail ?: ""
        batch[Preferences.ACCESS_TOKEN] = data.accessToken ?: ""
        batch[Preferences.USER_PHONE] = data.phoneNo ?: ""
        batch[Preferences.USER_RATING] = (data.userRatings ?: 0.0).toString()
        batch[Preferences.EmailVerify] = data.emailVerificationStatus?.toString() ?: ""
        batch[Preferences.LOGIN_RESPONSE] = gson.toJson(response)

        if (data.session_timer != null) {
            batch[Preferences.SESSION_TIMER] = data.session_timer.toString()
        }

        val popupData = data.popupData
        if (popupData != null) {
            batch[Preferences.POPUP_URL] = popupData.popupUrl ?: ""
            batch[Preferences.GOTO_URL] = popupData.gotoUrl ?: ""
        } else {
            batch[Preferences.GOTO_URL] = ""
            batch[Preferences.POPUP_URL] = ""
        }

        if (data.inAppPopupData != null) {
            batch[Preferences.KEY_INAPP_POPUP_DATA] = gson.toJson(data.inAppPopupData)
        } else {
            batch[Preferences.KEY_INAPP_POPUP_DATA] = ""
        }

        batch[Preferences.LAST_RIDE_DATA] = ""
        batch[Preferences.LAST_SESSION_DATA] = ""
        batch[Preferences.KEY_BLACKLIST_API] = data.blackListAPI?.joinToString(",") ?: ""

        // Single atomic write — replaces 30+ individual writes
        Preferences.saveBatch(this, batch)
    }

    private fun handleEngagementStatus(data: Datum, _response: VerifyOTPResponse, gson: Gson) {
        val userStatus = data.userCurrentStatus

        when {
            userStatus != null && userStatus.flag == 132 -> {
                val lastEngagement = userStatus.lastEngagementInfo?.firstOrNull()
                if (lastEngagement != null) {
                    val engagementJson = gson.toJson(lastEngagement)
                    val status = lastEngagement.status ?: 0

                    if (status == EngagementStatus.ACCEPTED.ordinal ||
                        status == EngagementStatus.STARTED.ordinal ||
                        status == EngagementStatus.RIDE_ON_RIDE.ordinal ||
                        status == EngagementStatus.ARRIVED.ordinal
                    ) {
                        Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, engagementJson)
                        navigateWhenReady {
                            startActivity(Intent(this, ArrvingDriverActivityNew::class.java))
                            finishAffinity()
                        }
                    } else {
                        Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                        redirectToHome("1")
                    }
                }
            }

            userStatus != null && (userStatus.flag == 402 || userStatus.flag == 105) -> {
                Preferences.save(this, Preferences.LAST_SESSION_DATA, gson.toJson(userStatus))

                if (userStatus.rebooked_after_cancel ?: 0 == 1) {
                    navigateWhenReady {
                        startActivity(Intent(this, ArrvingDriverActivityNew::class.java))
                        finishAffinity()
                    }
                } else {
                    redirectToHome("1")
                }
            }

            userStatus != null && userStatus.flag == 134 -> {
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                val lastRide = userStatus.lastRide
                Preferences.save(this, Preferences.LAST_RIDE_DATA, gson.toJson(lastRide))
                ArrvingDriverActivityNew.cancelETATime()
                navigateWhenReady {
                    startActivity(Intent(this, RatingScreenActivityNew::class.java))
                    finishAffinity()
                }
            }

            else -> {
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                redirectToHome("1")
            }
        }
    }

    private fun handleNonSuccessFlag(_response: VerifyOTPResponse) {
        redirectToHome("2")
    }


    private fun fetchCurrentUrl() {
        urlRetryCount++

        // Move to the next URL in the list
        urlRetryIndex++

        if (urlRetryIndex < baseUrls.size && urlRetryCount < maxUrlRetries) {
            val nextUrl = baseUrls[urlRetryIndex]
            //  Log.d(TAG, "Retry $urlRetryCount/$maxUrlRetries — switching to URL[$urlRetryIndex]: $nextUrl")
            switchBaseUrl(nextUrl)
            callLoginViaViewModel()
        } else {
            // All retries exhausted — show "Something went wrong" dialog
            ///  Log.w(TAG, "All $urlRetryCount URL retries exhausted (max=$maxUrlRetries, urls=${baseUrls.size})")
            resetRetryState()
            tryAgainDialog()
        }
    }

    private fun switchBaseUrl(url: String) {
        Preferences.save(this, Preferences.REMOTE_BASE_URL, url)
        Constants.BASE_URL = url
    }

    private fun resetRetryState() {
        urlRetryIndex = 0
        urlRetryCount = 0
    }

    // ─────────────────────────────────────────────────────────────
    // ANIMATION + NAVIGATION COORDINATION
    // ─────────────────────────────────────────────────────────────

    /**
     * Called when Lottie animation completes one full cycle.
     * If business logic already determined the navigation target,
     * execute it immediately. Otherwise, mark animation as done.
     */
    private fun onLottieAnimationComplete() {
        handler.post {
            isAnimationComplete = true
            pendingNavigation?.let { nav ->
                pendingNavigation = null
                val total = System.currentTimeMillis() - splashStartTime
                Log.d(TAG, "⏱ TOTAL SPLASH TIME: ${total}ms (animation waited)")
                nav()
            }
        }
    }

    /**
     * Schedules navigation: runs immediately if animation is done,
     * otherwise queues it until the animation completes.
     */
    private fun navigateWhenReady(action: () -> Unit) {
        if (isAnimationComplete) {
            val total = System.currentTimeMillis() - splashStartTime
            Log.d(TAG, "⏱ TOTAL SPLASH TIME: ${total}ms (navigating now)")
            action()
        } else {
            pendingNavigation = action
        }
    }

    // ─────────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun redirectToHome(from: String) {
        navigateWhenReady {
            if (from == "1") {
                // Phase 1C: Start prefetching Home APIs in background BEFORE navigation
                com.inride.client.data.cache.HomePrefetchManager.prefetch(this, homeRepository)

                startActivity(Intent(this, HomeActivityNew::class.java))
                finishAffinity()
                overridePendingTransition(0, 0) // No animation — instant transition
            } else {
                val intent = Intent(this, ChooseLoginActivityNew::class.java)
                intent.putExtra("no_anim", "yes")
                startActivity(intent)
                finish()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DIALOGS (now Compose-driven via state)
    // ─────────────────────────────────────────────────────────────

    private fun tryAgainDialog() {
        isDialogShow = false
        dialogState = SplashDialogState.TryAgain
    }

    private fun requiredPermissionDialog() {
        dialogState = SplashDialogState.LocationPermission
    }

    // ─────────────────────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let { controller ->
                controller.hide(android.view.WindowInsets.Type.statusBars() or android.view.WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            run {
                window.decorView.systemUiVisibility =
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            }
            window.statusBarColor = Color.TRANSPARENT
            window.navigationBarColor = Color.TRANSPARENT
        }
    }



    private fun fetchDeviceToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful && task.isComplete) {
                //  Log.e("DeviceToken==", "onComplete: new Token got: ${task.result}")
                Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, task.result)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val languageToLoad = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: return
        val locale = Locale(languageToLoad)
        Locale.setDefault(locale)
        val config = Configuration()
        config.locale = locale
        @Suppress("DEPRECATION")
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    @Suppress("DEPRECATION")
    private fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            navigateWhenReady {
                val intent = Intent(this, ChooseLoginActivityNew::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                intent.putExtra("no_anim", "yes")
                startActivity(intent)
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (_e: Exception) {
            _e.printStackTrace()
        }
    }


}
