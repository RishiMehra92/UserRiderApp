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
import com.inride.client.core.util.AppLogger
import android.view.View
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.inride.client.core.base.BaseComposeActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
// installSplashScreen removed — using custom Lottie splash directly
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.MapsInitializer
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

import com.inride.client.presentation.activity.NoInternetActivity
import com.inride.client.core.common.Preferences
import com.inride.client.data.cache.ApiCacheManager
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.activity.SessionExpiredActivity
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.auth.signup.SignupNameActivity
import com.inride.client.presentation.rating.RatingScreenActivity
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.network.socket.SocketConstant
import com.inride.client.core.network.socket.SocketSessionController


import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Locale
import com.inride.client.presentation.auth.splash.ui.SplashScreen
import com.inride.client.presentation.home.HomeActivity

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
class SplashScreenActivity : BaseComposeActivity() {

    private val viewModel: SplashViewModel by viewModels()
    override val logger = AppLogger.create<SplashScreenActivity>()

    // Phase 1C: HomeRepository for prefetching Home data before navigation
    @javax.inject.Inject
    lateinit var homeRepository: com.inride.client.data.repository.HomeRepository

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationManager: LocationManager

    private var mFirebaseRemoteConfig: FirebaseRemoteConfig? = null
    private var isDialogShow = true
    private var letsAttemptAgain = 0
    private var urlRetryIndex = 0          // current index in baseUrls being tried
    // Controlled by url_iterator-value from remote config. Default 1 = fail fast with single URL.
    private var maxUrlRetries = 1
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
    private var isNavigating = false  // prevents double navigation (e.g. double logout)
    private var isAuthFailed = false  // true if fast-path login returned 401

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
        
        // Log the saved language and initialization state in Preferences as requested by user
        val savedLanguage = Preferences.get(this, Preferences.KEY_LANGUAGE)
        val isLanguageInit = Preferences.getBool(this, Preferences.KEY_IS_LANGUAGE_INITIALIZED)
        android.util.Log.e("SPLASH_LANGUAGE_DEBUG", "--------------------------------------------------------")
        android.util.Log.e("SPLASH_LANGUAGE_DEBUG", "Splash Launched! Saved Language: '$savedLanguage'")
        android.util.Log.e("SPLASH_LANGUAGE_DEBUG", "Is Language Initialized: $isLanguageInit")
        android.util.Log.e("SPLASH_LANGUAGE_DEBUG", "System Default Locale Language: '${java.util.Locale.getDefault().language}'")
        android.util.Log.e("SPLASH_LANGUAGE_DEBUG", "--------------------------------------------------------")

        logger.i("UI_DIAGNOSTIC: SplashScreenActivity.onCreate started")
        setupStatusBar()
        
        // Clear any stale notifications from the system tray when the app is opened directly
        androidx.core.app.NotificationManagerCompat.from(this).cancelAll()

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
                                // User dismissed optional update — unblock navigation and proceed
                                dialogState = SplashDialogState.None
                                isNavigating = false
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
                                        this@SplashScreenActivity,
                                        ChooseLoginActivity::class.java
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

        // FirebaseApp.initializeApp(this) removed — redundant with auto-init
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
                startActivity(Intent(this, NoInternetActivity::class.java))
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

        if (!Constants.IS_DEV_MODE && !cachedUrl.isNullOrEmpty() && accessToken.isNotEmpty()) {
            fastPathUrl = cachedUrl  // remember which URL fast path used
            Constants.BASE_URL = cachedUrl
            logger.d("Fast-path login starting with URL: $cachedUrl")
            logger.d("ENCRYPTION_URLS at fast-path: ${Preferences.get(this, Preferences.ENCRYPTION_URLS)}")
            observeLoginState()
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE).orEmpty()
            val lng = Preferences.get(this, Preferences.KEY_LONGITUDE).orEmpty()
            val deviceToken = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN).orEmpty()
            viewModel.loginWithAccessToken(accessToken, lat, lng, deviceToken)
        }

        // Remote Config fetches in parallel — updates URL/socket/config silently
        fetchRemoteConfig()

        // Do not connect sockets here: wait for remote config + session controller flow.
    }

    // prewarmMapRenderer removed — redundant with MyApplication init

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
                    if (result.code == 401) {
                        // HTTP 401 — could mean token expired OR we used the wrong base URL
                        // (race condition: fast-path fired with cached old URL before Remote Config
                        // updated it to a new one).
                        // Strategy: if Remote Config has given us fresh URLs, retry with the
                        // correct URL first. Only do a genuine logout if no URL alternatives exist.
                        val freshUrls = baseUrls.isNotEmpty()
                        val currentBaseUrl = Constants.BASE_URL?.trimEnd('/') ?: ""
                        val fastPathBaseUrl = fastPathUrl?.trimEnd('/') ?: ""
                        val remoteConfigFirstUrl = baseUrls.firstOrNull()?.trimEnd('/') ?: ""

                        // If fast-path used a different URL than what Remote Config provided,
                        // this 401 is likely a URL mismatch — retry with the correct URL.
                        val isUrlMismatch = fastPathUrl != null &&
                            remoteConfigFirstUrl.isNotEmpty() &&
                            fastPathBaseUrl != remoteConfigFirstUrl

                        if (isUrlMismatch && freshUrls) {
                            logger.w("401 on fast-path URL ($fastPathBaseUrl) vs RC URL ($remoteConfigFirstUrl) — retrying with RC URL")
                            val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN).orEmpty()
                            val lat = Preferences.get(this, Preferences.KEY_LATITUDE).orEmpty()
                            val lng = Preferences.get(this, Preferences.KEY_LONGITUDE).orEmpty()
                            val deviceToken = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN).orEmpty()
                            Constants.updateBaseUrl(this, baseUrls[0])
                            fastPathUrl = baseUrls[0]  // update so we don't re-enter this branch
                            viewModel.loginWithAccessToken(accessToken, lat, lng, deviceToken)
                        } else if (!isRemoteConfigDone && fastPathUrl != null) {
                            // Remote Config not yet done — wait; applyConfig() will retry login
                            logger.w("401 on fast-path, Remote Config still loading — will retry after RC completes")
                            isAuthFailed = true // Record failure to handle if RC eventually fails
                        } else {
                            // Genuine 401: token is invalid/expired, redirect to login
                            logger.w("Genuine 401 — logging out user")
                            logoutUser()
                        }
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
                        if (isAuthFailed) {
                            logger.e("Remote Config failed and session already reported 401 — logging out")
                            logoutUser()
                        } else {
                            tryAgainDialog()
                        }
                    }
                }
                else {
                    // Timeout already fired and proceeded — silently apply fresh config values
                    // for socket/encryption settings but do NOT navigate again
                    if (task.isSuccessful) {
                        try {
                            val configKey = if (Constants.IS_DEV_MODE) "customer_config_url_dev" else "customer_config_url_live"
                            val jsonString = mFirebaseRemoteConfig?.getString(configKey)
                                ?: return@addOnCompleteListener
                            val json = org.json.JSONObject(jsonString)
                            json.optString("socket_url", "").takeIf { it.isNotEmpty() }?.let {
                                SocketConstant.SERVER_URL = it
                                Preferences.save(this, Preferences.REMOTE_SOCKET_URL, it)
                            }
                            json.optString("socket_5013", "").takeIf { it.isNotEmpty() }?.let {
                                SocketConstant.SERVER_URL_REQUEST = it
                                Preferences.save(this, Preferences.REMOTE_SOCKET_REQUEST_URL, it)
                            }
                            json.optString("chat_socket_path", "").takeIf { it.isNotEmpty() }?.let {
                                SocketConstant.CHAT_SOCKET_PATH = it
                                Preferences.save(this, Preferences.REMOTE_CHAT_SOCKET_PATH, it)
                            }
                            json.optString("rides_socket_path", "").takeIf { it.isNotEmpty() }?.let {
                                SocketConstant.RIDES_SOCKET_PATH = it
                                Preferences.save(this, Preferences.REMOTE_RIDES_SOCKET_PATH, it)
                            }
                            SocketSessionController.connectIfEligible(this, "remote_config_late_update")
                        } catch (_: Exception) {
                        }
                    }
                }
            }
    }

    private fun applyConfig() {
        try {
            //Change the LIVE_BASE_URL in constant file as well if changing config file
              val configKey = if (Constants.IS_DEV_MODE) "customer_config_url_dev" else "customer_config_url_live"
              val jsonString = mFirebaseRemoteConfig?.getString(configKey).orEmpty()
            //  val jsonString = mFirebaseRemoteConfig?.getString("url_config").orEmpty()
            logger.d("applyConfig_key - $jsonString")

            // If config key is empty/missing, fall back to cached URL and proceed
            if (jsonString.isEmpty()) {
                logger.w("customer_config_url_live is empty — using cached URL")
                val cachedUrl = Preferences.get(this, Preferences.REMOTE_BASE_URL)
                if (!cachedUrl.isNullOrEmpty()) {
                    Constants.updateBaseUrl(this, cachedUrl)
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

            logger.e("url_config_test - $jsonString")
            val jsonConfig = JSONObject(jsonString)
            // url_iterator-value controls how many URLs to try before showing "something went wrong".
            // 1 = only prod_url_client, 2 = prod_url_client then prod_url_client1, etc.
            val urlCountFromConfig = jsonConfig.optString("url_iterator-value", "1").toIntOrNull() ?: 1
            maxUrlRetries = if (urlCountFromConfig > 0) urlCountFromConfig else 1
            logger.d("url_iterator-value=$urlCountFromConfig → will try $maxUrlRetries URL(s) before showing error")

            // Collect exactly maxUrlRetries URLs from remote config in order:
            // index 0 → "prod_url_client", index 1 → "prod_url_client1", index 2 → "prod_url_client2", …
            baseUrls.clear()
            for (i in 0 until maxUrlRetries) {
                val key = if (i == 0) "prod_url_client" else "prod_url_client$i"
                if (jsonConfig.has(key)) {
                    val resolvedUrl = Constants.resolveBaseUrl(jsonConfig.getString(key))
                    baseUrls.add(resolvedUrl)
                    logger.d("URL[$i] loaded: key=$key → $resolvedUrl")
                } else {
                    logger.w("URL[$i] key=$key not found in remote config — stopping URL collection")
                    break
                }
            }

            // Set the first URL as current base URL — uses updateBaseUrl for normalization and persistence
            if (baseUrls.isNotEmpty()) {
                val previousUrl = Preferences.get(this, Preferences.REMOTE_BASE_URL)
                Constants.updateBaseUrl(this, baseUrls[0])
                Preferences.save(this, Preferences.BASE_URL_LIST, Gson().toJson(baseUrls))
                // If URL changed, invalidate all API caches so Home fetches fresh data from new server
                val newUrl = Constants.ensureTrailingSlash(baseUrls[0])
                if (!previousUrl.isNullOrEmpty() && previousUrl != newUrl) {
                    logger.w("URL changed ($previousUrl → $newUrl) — invalidating all API caches")
                    com.inride.client.data.cache.ApiCacheManager.invalidate(this,
                        com.inride.client.data.cache.ApiCacheManager.KEY_SETTINGS_CACHE,
                        com.inride.client.data.cache.ApiCacheManager.KEY_SETTINGS_TIMESTAMP)
                    com.inride.client.data.cache.ApiCacheManager.invalidate(this,
                        com.inride.client.data.cache.ApiCacheManager.KEY_CITY_ADDRESS_CACHE,
                        com.inride.client.data.cache.ApiCacheManager.KEY_CITY_ADDRESS_TIMESTAMP)
                    com.inride.client.data.cache.ApiCacheManager.invalidate(this,
                        com.inride.client.data.cache.ApiCacheManager.KEY_PREFETCH_ADDRESS_CACHE,
                        com.inride.client.data.cache.ApiCacheManager.KEY_PREFETCH_ADDRESS_TIMESTAMP)
                }
            } else {
                tryAgainDialog()
                return
            }

            // Reset retry state for fresh config
            urlRetryIndex = 0
            logger.d("Base URL set from Remote Config: ${Constants.BASE_URL}, total URLs: ${baseUrls.size}, maxUrlRetries: $maxUrlRetries")

            // WebSocket/Socket URLs
            val wssPUD = jsonConfig.optString("prod_url_driver3", "")
            if (wssPUD.isNotEmpty()) {
                Preferences.save(this, Preferences.WEBSOCKET_URL, Constants.resolveBaseUrl(wssPUD))
            }
            jsonConfig.optString("socket_url", "").takeIf { it.isNotEmpty() }
                ?.let {
                    val resolved = Constants.resolveBaseUrl(it)
                    SocketConstant.SERVER_URL = resolved
                    Preferences.save(this, Preferences.REMOTE_SOCKET_URL, resolved)
                }
            jsonConfig.optString("socket_5013", "").takeIf { it.isNotEmpty() }
                ?.let {
                    val resolved = Constants.resolveBaseUrl(it)
                    SocketConstant.SERVER_URL_REQUEST = resolved
                    Preferences.save(this, Preferences.REMOTE_SOCKET_REQUEST_URL, resolved)
                }

            // 2. Parse encryption settings (whitelisted URLs for decryption)
//            if (jsonConfig.has("encryptURLCustomer")) {
//                val encryptionArray = jsonConfig.getJSONArray("encryptURLCustomer")
//                val encryptionUrls = mutableListOf<String>()
//                for (i in 0 until encryptionArray.length()) {
//                    encryptionUrls.add(encryptionArray.getString(i))
//                }
//                val encryptionString = encryptionUrls.joinToString(",")
//                Preferences.save(this, Preferences.ENCRYPTION_URLS, encryptionString)
//                android.util.Log.i("SplashScreen", "Remote Encryption URLs: $encryptionString")
//            }

            // Socket paths
            jsonConfig.optString("chat_socket_path", "").takeIf { it.isNotEmpty() }
                ?.let {
                    SocketConstant.CHAT_SOCKET_PATH = it
                    Preferences.save(this, Preferences.REMOTE_CHAT_SOCKET_PATH, it)
                }
            jsonConfig.optString("rides_socket_path", "").takeIf { it.isNotEmpty() }
                ?.let {
                    SocketConstant.RIDES_SOCKET_PATH = it
                    Preferences.save(this, Preferences.REMOTE_RIDES_SOCKET_PATH, it)
                }
            logger.d("Socket paths — chat: ${SocketConstant.CHAT_SOCKET_PATH}, rides: ${SocketConstant.RIDES_SOCKET_PATH}")
            SocketSessionController.connectIfEligible(this, "remote_config_applied")

            jsonConfig.optString("payout_url", "").takeIf { it.isNotEmpty() }
                ?.let { Preferences.save(this, Preferences.PAYOUT_BASE_URL, Constants.resolveBaseUrl(it)) }

            // Dynamic polyline URL
            jsonConfig.optString("POLYLINE_ULR", "").takeIf { it.isNotEmpty() }
                ?.let {
                    Constants.POLYLINE_URL = Constants.ensureTrailingSlash(it)
                    Preferences.save(this, Preferences.REMOTE_POLYLINE_URL, it)
                }

            // Dynamic reverse geocode URL
            jsonConfig.optString("REVERSE_GEOCODE_ULR", "").takeIf { it.isNotEmpty() }
                ?.let {
                    Constants.REVERSE_GEOCODE_URL = it
                    Preferences.save(this, Preferences.REMOTE_REVERSE_GEOCODE_URL, it)
                    logger.d("REVERSE_GEOCODE_URL set from remote config: $it")
                }

            // Socket connection is handled centrally by SocketSessionController.

            parseAppUpdateConfig(jsonConfig)

            if (checkRemoteConfigForceUpdate()) return

            val newUrl = baseUrls.firstOrNull()
            if (isLoginObserverAttached) {
                if (newUrl != null) {
                    Constants.updateBaseUrl(this, newUrl)
                    if (isLoginSuccess) {
                        logger.d("Remote config ready, login already success — proceeding")
                        proceedAfterConfig()
                    } else {
                        // Login pending or failed on fast-path.
                        // We do NOT call login here because proceedAfterConfig -> callLoginViaViewModel handles it.
                        // We just reset states to ensure fresh attempt.
                        logger.d("Remote config ready, login pending/failed — will retry via proceedAfterConfig")
                        dialogState = SplashDialogState.None
                        resetRetryState()
                        fastPathUrl = newUrl
                        proceedAfterConfig()
                    }
                } else {
                    Preferences.save(this, Preferences.BASE_URL_LIST, Gson().toJson(baseUrls))
                    proceedAfterConfig()
                }
            } else {
                if (newUrl != null) {
                    Constants.updateBaseUrl(this, newUrl)
                }
                proceedAfterConfig()
            }
        } catch (e: Exception) {
             logger.e("applyConfig failed: ${e.message}", e)
            // Try cached URL before showing error
            val cachedUrl = Preferences.get(this, Preferences.REMOTE_BASE_URL)
            if (!cachedUrl.isNullOrEmpty()) {
                logger.w("applyConfig failed — proceeding with cached URL: $cachedUrl")
                Constants.updateBaseUrl(this, cachedUrl)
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
                if (raw.isNotEmpty()) {
                    appUpdateObj = JSONObject(raw)
                }
            }

            if (appUpdateObj == null) {
                val rcValue = mFirebaseRemoteConfig?.getValue("app_update")?.asString() ?: ""
                if (rcValue.isNotEmpty()) {
                    appUpdateObj = JSONObject(rcValue)
                }
            }

            if (appUpdateObj == null) {
                return
            }

            val customerAndroid = appUpdateObj.optJSONObject("customer_android")
                ?: return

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
        } catch (e: Exception) {
            logger.e("Error parsing app_update config", e)
        }
    }

    private fun checkRemoteConfigForceUpdate(): Boolean {
        val currentVersion = MyApplication.getInstance().appVersion()
        if (rcLatestVersion > 0 && currentVersion < rcLatestVersion) {
            val isForce = rcForceUpdate == 1 || currentVersion < rcMinVersion
            showRemoteConfigUpdateDialog(isForce)
            return true
        }
        return false
    }

    private fun showRemoteConfigUpdateDialog(isForce: Boolean) {
        // Block all navigation until the user interacts with the update dialog.
        // This prevents fast-path login (running in parallel) from navigating
        // away and dismissing the dialog before the user takes action.
        isNavigating = true
        pendingNavigation = null

        dialogState = SplashDialogState.Update(
            title = rcUpdateTitle,
            message = rcUpdateText,
            isForce = isForce,
            url = rcPlayStoreUrl
        )
    }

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

    @Suppress("DEPRECATION")
    private fun proceedToLoginOrChoose() {
        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
        if (accessToken.isNullOrEmpty()) {
            if (isNavigating) return
            isNavigating = true
            navigateWhenReady {
                startActivity(Intent(this, ChooseLoginActivity::class.java))
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } else {
            callLoginViaViewModel()
        }
    }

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
            return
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
        if (isNavigating) return
        isNavigating = true
        navigateWhenReady {
            startActivity(Intent(this, ChooseLoginActivity::class.java))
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

                val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
                if (accessToken.isNullOrEmpty()) {
                    if (isNavigating) return@addOnSuccessListener
                    isNavigating = true
                    navigateWhenReady {
                        startActivity(Intent(this, ChooseLoginActivity::class.java))
                        finish()
                        overridePendingTransition(R.anim.left_in, R.anim.left_out)
                    }
                } else {
                    callLoginViaViewModel()
                }
            }
            .addOnFailureListener { _e ->
                val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
                if (accessToken.isNullOrEmpty()) {
                    if (isNavigating) return@addOnFailureListener
                    isNavigating = true
                    navigateWhenReady {
                        startActivity(Intent(this, ChooseLoginActivity::class.java))
                        finish()
                        overridePendingTransition(R.anim.left_in, R.anim.left_out)
                    }
                } else {
                    callLoginViaViewModel()
                }
            }
    }

    private fun callLoginViaViewModel() {
        if (!MyApplication.getInstance().isOnline()) return

        if (Constants.BASE_URL.isNullOrEmpty()) {
            tryAgainDialog()
            return
        }

        observeLoginState()

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: return
        val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        val deviceToken = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN) ?: ""

        viewModel.loginWithAccessToken(accessToken, lat, lng, deviceToken)
    }

    private fun handleLoginSuccess(response: VerifyOTPResponse) {
        val flag = response.flag ?: run {
            fetchCurrentUrl()
            return
        }

        when {
            flag == 401 -> logoutUser()
            flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal() -> processSuccessResponse(response)
            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                fetchCurrentUrl()
            }
            else -> handleNonSuccessFlag(response)
        }
    }

    private fun processSuccessResponse(response: VerifyOTPResponse) {
        // Move heavy decryption and parsing to background thread
        lifecycleScope.launch(Dispatchers.Default) {
            val gson = Gson()

            val encryptionUrls = Preferences.get(this@SplashScreenActivity, Preferences.ENCRYPTION_URLS).orEmpty()
            if (encryptionUrls.contains("login_using_access_token")) {
                try {
                    val decryptedData = EncryptionUtils.decrypt(response.encryptedData ?: "")
                    if (!decryptedData.isNullOrEmpty()) {
                        val datum = gson.fromJson(decryptedData, Datum::class.java)
                        response.data = datum
                    }
                } catch (e: Exception) {
                    logger.e("processSuccessResponse: decryption failed", e)
                }
            }

            if (response.data == null && !response.encryptedData.isNullOrEmpty()) {
                try {
                    val decryptedData = EncryptionUtils.decrypt(response.encryptedData ?: "")
                    if (!decryptedData.isNullOrEmpty()) {
                        val datum = gson.fromJson(decryptedData, Datum::class.java)
                        response.data = datum
                    }
                } catch (e: Exception) {
                    logger.e("processSuccessResponse: fallback decryption failed", e)
                }
            }

            // Continue processing on main thread for UI/Navigation logic
            withContext(Dispatchers.Main) {
                val data = response.data
                if (data == null) {
                    tryAgainDialog()
                    return@withContext
                }

                val preBatch = HashMap<String, Any>()

                val appLocaleBefore = Preferences.get(this@SplashScreenActivity, Preferences.KEY_APP_LOCALE).ifEmpty {
                    Preferences.get(this@SplashScreenActivity, Preferences.KEY_LANGUAGE).ifEmpty {
                        LocaleHelper.getLanguage(MyApplication.getInstance()) ?: "en"
                    }
                }
                val apiLocale = data.locale
                if (!apiLocale.isNullOrEmpty()) {
                    preBatch["KEY_USER_PROFILE_LOCALE"] = apiLocale
                }
                preBatch[Preferences.KEY_APP_LOCALE] = appLocaleBefore
                preBatch[Preferences.KEY_LANGUAGE] = appLocaleBefore

                android.util.Log.d(
                    "LOCALE_FLOW",
                    "event=login_response_received\n" +
                    "api_locale=${apiLocale ?: "null"}\n" +
                    "app_locale_before=$appLocaleBefore\n" +
                    "api_locale_ignored_for_ui=true\n" +
                    "app_locale_after=$appLocaleBefore"
                )
                changeLang()

                preBatch[Preferences.KEY_MAP_SEQUANCE] =
                    if (data.mapPriority != null) gson.toJson(data.mapPriority) else ""

                if (data.APP_TEXT != null) {
                    preBatch[Preferences.KEY_SESSION_TEXT] = gson.toJson(data.APP_TEXT?.session_text)
                    preBatch[Preferences.KEY_MORE_OFFER] = gson.toJson(data.APP_TEXT?.more_offer)
                } else {
                    preBatch[Preferences.KEY_MORE_OFFER] = ""
                }

                val promoToSave = if (data.promo_code_setting != null) {
                    val promo = data.promo_code_setting!!.copy(
                        rides_taken = data.promo_code_setting!!.rides_taken ?: 0,
                        max_per_user = data.promo_code_setting!!.max_per_user ?: 0
                    )
                    android.util.Log.d(
                        "PROMO_USAGE_FLOW",
                        "source=login_using_access_token\n" +
                        "promo_code=${promo.promo_code ?: ""}\n" +
                        "rides_taken=${promo.rides_taken}\n" +
                        "max_per_user=${promo.max_per_user}\n" +
                        "saved_to_preferences=true"
                    )
                    gson.toJson(promo)
                } else ""
                preBatch[Preferences.KEY_PROMO_SETTING] = promoToSave
                preBatch[Preferences.KEY_NEW_USER_PROMO_ELIGIBLE] = data.new_user_promo_eligible
                // Chasing promotion tiers (campaign for returning users)
                preBatch[Preferences.KEY_CHASING_PROMOTION] = if (!data.chasingPromotion.isNullOrEmpty()) {
                    android.util.Log.d("CHASING_PROMO", "splash_login: chasing_promotion received, count=${data.chasingPromotion!!.size}")
                    gson.toJson(data.chasingPromotion)
                } else {
                    android.util.Log.d("CHASING_PROMO", "splash_login: chasing_promotion absent or empty")
                    ""
                }
                preBatch[Preferences.KEY_Reverse_SEQUANCE] =
                    if (data.reverseApiPriority != null) gson.toJson(data.reverseApiPriority) else ""
                preBatch[Preferences.KEY_SEARCH_SEQUANCE] =
                    if (data.searchPriority != null) gson.toJson(data.searchPriority) else ""
                preBatch[Preferences.MIN_RECHARGE] = data.min_recharge_amount

                Preferences.saveBatch(this@SplashScreenActivity, preBatch)

                val isNewUser = data.is_new_user
                if (isNewUser != null && isNewUser) {
                    if (isNavigating) return@withContext
                    isNavigating = true
                    navigateWhenReady {
                        val intent = Intent(this@SplashScreenActivity, SignupNameActivity::class.java)
                        intent.putExtra("phoneNumber", data.phoneNo)
                        startActivity(intent)
                        finish()
                    }
                    return@withContext
                }

                saveUserDataToPreferences(data, response, gson)
                SocketSessionController.connectIfEligible(this@SplashScreenActivity, "login_success")

                Preferences.save(
                    this@SplashScreenActivity, ApiCacheManager.KEY_LOGIN_DATA_TIMESTAMP,
                    System.currentTimeMillis().toString()
                )

                handleEngagementStatus(data, response, gson)
            }
        }
    }

    private fun saveUserDataToPreferences(data: Datum, response: VerifyOTPResponse, gson: Gson) {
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
        // SIP removed — sip_server no longer stored
        batch[Preferences.KEY_USER_ID] = data.userId ?: ""
        batch[Preferences.IS_NEW_PROMO] = data.is_new_promo ?: 0

        batch[Constants.Is_login] = "1"
        batch[Preferences.USER_IMAGE] = data.userImage ?: ""
        batch[Preferences.USER_NAME] = data.userName ?: ""
        batch[Preferences.USER_EMAIL] = data.userEmail ?: ""
        batch[Preferences.ACCESS_TOKEN] = data.accessToken ?: ""
        batch[Preferences.USER_PHONE] = data.phoneNo ?: ""
        val ratingString = "%.1f".format(java.util.Locale.US, data.rating ?: 0.0)
        batch[Preferences.USER_RATING] = ratingString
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

        val inAppPopupData = data.inAppPopupData
        if (inAppPopupData != null) {
            val newSize = inAppPopupData.popupData?.size ?: 0
            val rawPrevious = Preferences.get(this, Preferences.KEY_INAPP_POPUP_DATA)
            val previousSize = try {
                val prevObj = gson.fromJson(rawPrevious, com.inride.client.domain.models.verifyOTP.InAppPopupData::class.java)
                prevObj?.popupData?.size ?: 0
            } catch (e: Exception) { 0 }

            if (newSize > previousSize) {
                Preferences.save(this, "KEY_VIEWED_STORY_COUNT", "0")
            }
            batch[Preferences.KEY_INAPP_POPUP_DATA] = gson.toJson(inAppPopupData)
        } else {
            batch[Preferences.KEY_INAPP_POPUP_DATA] = ""
        }

        batch[Preferences.LAST_RIDE_DATA] = ""
        batch[Preferences.LAST_SESSION_DATA] = ""
        batch[Preferences.KEY_BLACKLIST_API] = data.blackListAPI?.joinToString(",") ?: ""
        logger.d("data.userId ${data.userId.toString()}" )
        // Include auth fields in the batch — apply() flushes to the in-memory
        // SharedPreferences cache immediately, so any subsequent Preferences.get()
        // call in the same process will read the correct values. Disk persistence
        // happens asynchronously, avoiding a main-thread block.
        batch[Preferences.KEY_USER_ID] = data.userId ?: ""
        batch[Preferences.ACCESS_TOKEN] = data.accessToken ?: ""
        Preferences.saveBatch(this, batch)
        com.inride.client.presentation.home.helper.ChasingPromotionManager.refresh(this)
    }

    private fun handleEngagementStatus(data: Datum, _response: VerifyOTPResponse, gson: Gson) {
        val userStatus = data.userCurrentStatus

        when {
            userStatus != null && (userStatus.flag == 132 || userStatus.flag == 304) -> {
                val lastEngagement = userStatus.lastEngagementInfo?.firstOrNull()
                if (lastEngagement != null) {
                    val engagementJson = gson.toJson(lastEngagement)
                    val status = lastEngagement.status ?: 0
                    if (status == EngagementStatus.ACCEPTED.getOrdinal() ||
                        status == EngagementStatus.STARTED.getOrdinal() ||
                        status == EngagementStatus.RIDE_ON_RIDE.getOrdinal() ||
                        status == EngagementStatus.ARRIVED.getOrdinal()
                    ) {
                        logger.i("UI_DIAGNOSTIC: Active ride detected in Splash! Status=$status, ID=${lastEngagement.engagementId}")
                        Preferences.saveSync(this, Preferences.LAST_ENGAGEMENT_DATA, engagementJson)

                        // Save updated fare so HomeActivity can show the popup when it restores the ride
                        val updatedFare = lastEngagement.updatedFare
                        if (updatedFare != null && !updatedFare.fare.isNullOrBlank()) {
                            android.util.Log.d("FARE_UPDATE_DEBUG", "SplashScreen login_using_access_token restoring fare update: ${updatedFare.fare}")
                            Preferences.save(this, "PENDING_FARE_UPDATE_AMOUNT", updatedFare.fare!!)
                            Preferences.save(this, "PENDING_FARE_UPDATE_CURRENCY", userStatus.currency ?: "SAR")
                        }

                        // Immediately join the engagement room to start listening for ETA
                        lastEngagement.engagementId?.let { id ->
                            MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.setupDriverEtaSocket(id.toInt())
                        }

                        if (isNavigating) return
                        isNavigating = true
                        navigateWhenReady {
                            logger.i("UI_DIAGNOSTIC: Navigating to HomeActivity with RestoreActiveRide=true")
                            val intent = Intent(this, HomeActivity::class.java).apply {
                                putExtra("RestoreActiveRide", true)
                            }
                            startActivity(intent)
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

                val rebookedAfterCancel = userStatus.rebooked_after_cancel ?: userStatus.lastEngagementInfo?.firstOrNull()?.rebooked_after_cancel ?: 0
                if (rebookedAfterCancel == 1) {
                    if (isNavigating) return
                    isNavigating = true
                    navigateWhenReady {
                        val intent = Intent(this, HomeActivity::class.java).apply {
                            putExtra("RestoreActiveRide", true)
                        }
                        startActivity(intent)
                        finishAffinity()
                    }
                } else if (userStatus.flag == 105 || userStatus.flag == 402) {
                    // Restore active bidding session (Requirement)
                    if (isNavigating) return
                    isNavigating = true
                    navigateWhenReady {
                        val intent = Intent(this, com.inride.client.presentation.startbid.StartBidActivity::class.java)
                        startActivity(intent)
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

                if (isNavigating) return
                isNavigating = true
                navigateWhenReady {
                    startActivity(Intent(this, RatingScreenActivity::class.java))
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

    /**
     * Called when the current base URL fails (API error / wrong server).
     * Advances to the next URL in [baseUrls] — the list is strictly bounded by
     * [maxUrlRetries] which comes from `url_iterator-value` in remote config.
     *
     * url_iterator-value = 1 → only prod_url_client is in baseUrls → immediate "try again" on fail
     * url_iterator-value = 2 → prod_url_client + prod_url_client1 → retry once then "try again"
     */
    private fun fetchCurrentUrl() {
        urlRetryIndex++
        logger.d("fetchCurrentUrl: urlRetryIndex=$urlRetryIndex / baseUrls.size=${baseUrls.size} (maxUrlRetries=$maxUrlRetries)")

        if (urlRetryIndex < baseUrls.size) {
            val nextUrl = baseUrls[urlRetryIndex]
            logger.d("fetchCurrentUrl: switching to URL[$urlRetryIndex] = $nextUrl")
            switchBaseUrl(nextUrl)
            // Small delay to prevent tight-looping if the API fails instantly
            handler.postDelayed({ callLoginViaViewModel() }, 1000)
        } else {
            // All URLs from remote config exhausted — show "something went wrong" + retry button
            logger.w("fetchCurrentUrl: all $maxUrlRetries URL(s) exhausted → showing try-again dialog")
            resetRetryState()
            tryAgainDialog()
        }
    }

    private fun switchBaseUrl(url: String) {
        // Use saveSync + updateBaseUrl for full consistency (normalize + persist)
        Constants.updateBaseUrl(this, url)
    }

    private fun resetRetryState() {
        urlRetryIndex = 0
    }

    private fun onLottieAnimationComplete() {
        handler.post {
            isAnimationComplete = true
            pendingNavigation?.let { nav ->
                pendingNavigation = null
                nav()
            }
        }
    }

    private fun navigateWhenReady(action: () -> Unit) {
        if (isAnimationComplete) {
            action()
        } else {
            pendingNavigation = action
        }
    }

    @Suppress("DEPRECATION")
    private fun redirectToHome(from: String) {
        if (isNavigating) return
        isNavigating = true

        navigateWhenReady {
            if (from == "1") {
                com.inride.client.data.cache.HomePrefetchManager.prefetch(this, homeRepository)
                val intent = Intent(this, HomeActivity::class.java)
                intent.putExtras(this@SplashScreenActivity.intent) // Pass all extras (including messageJson)
                startActivity(intent)
                finishAffinity()
                overridePendingTransition(0, 0)
            } else {
                val intent = Intent(this, ChooseLoginActivity::class.java)
                intent.putExtra("no_anim", "yes")
                startActivity(intent)
                finish()
            }
        }
    }

    private fun tryAgainDialog() {
        dialogState = SplashDialogState.TryAgain
    }

    private fun requiredPermissionDialog() {
        dialogState = SplashDialogState.LocationPermission
    }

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
                Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, task.result)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val languageToLoad = Preferences.get(this, Preferences.KEY_APP_LOCALE).ifEmpty {
            Preferences.get(this, Preferences.KEY_LANGUAGE)
        }.ifEmpty { "en" }
        val locale = Locale(languageToLoad)
        Locale.setDefault(locale)
        val config = Configuration()
        config.locale = locale
        @Suppress("DEPRECATION")
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    @Suppress("DEPRECATION")
    private fun logoutUser() {
        if (isNavigating) return
        isNavigating = true

        try {
            Preferences.clearAllPreferences(this)
            navigateWhenReady {
                val intent = Intent(this, SessionExpiredActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                intent.putExtra("no_anim", "yes")
                startActivity(intent)
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (_e: Exception) {
            _e.printStackTrace()
            isNavigating = false
        }
    }

}
