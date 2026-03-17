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
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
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
import com.inride.client.BuildConfig
import com.inride.client.LocaleHelper
import com.inride.client.Models.EngagementStatus
import com.inride.client.Models.verifyOTP.Datum
import com.inride.client.Models.verifyOTP.VerifyOTPResponse
import com.inride.client.R
import com.inride.client.Utils.EncryptionUtils
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.ArrvingDriverActivity
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.activity.NoInternetActivity
 import com.inride.client.activity.SessionExpiredActivity
import com.inride.client.common.Preferences
import com.inride.client.data.cache.ApiCacheManager
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.auth.signup.SignupNameActivityNew
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import com.inride.client.socketcode.SocketConstant
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Locale

// ─── Dialog State ───────────────────────────────────────────────
sealed class SplashDialogState {
    object None : SplashDialogState()
    data class Update(val title: String, val message: String, val isForce: Boolean, val url: String) : SplashDialogState()
    object TryAgain : SplashDialogState()
    object LocationPermission : SplashDialogState()
}

@AndroidEntryPoint
class SplashScreenActivityNew : ComponentActivity() {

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
    private var maxUrlRetries = 3          // max retries (overwritten by urlCount from remote config)
    private val baseUrls = mutableListOf<String>()
    private var isLoginObserverAttached = false

    private val handler = Handler(Looper.getMainLooper())

    // Navigation coordination: wait for BOTH animation + business logic
    private var isAnimationComplete = false
    private var pendingNavigation: (() -> Unit)? = null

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
        // Dismiss the Android 12+ system splash screen immediately
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setupStatusBar()

        // ── Compose UI ──────────────────────────────────────────
        setContent {
            InRideTheme {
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
                                requestLocationAndProceed()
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
                                startActivity(Intent(this@SplashScreenActivityNew, ChooseLoginActivityNew::class.java))
                                finish()
                                overridePendingTransition(R.anim.left_in, R.anim.left_out)
                            }
                        )
                    }

                    SplashDialogState.None -> { /* No dialog */ }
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

        MyApplication.getInstance().setmActivity(this)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        if (!MyApplication.getInstance().isOnline) {
            handler.postDelayed({
                startActivity(Intent(this, NoInternetActivity::class.java))
            }, 500)
            return
        }

        // NOTE: observeLoginState() is deferred until base URL is set
        // from Remote Config (inside applyConfig). Accessing viewModel
        // before the URL is available triggers Hilt Retrofit creation
        // which crashes on empty BASE_URL.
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
                    Log.d(TAG, "Login loading...")
                }

                is BaseResult.Success -> {
                    resetRetryState()
                    handleLoginSuccess(result.data)
                }

                is BaseResult.Error -> {
                    Log.e(TAG, "Login error: code=${result.code} ${result.message}")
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
        mFirebaseRemoteConfig?.fetchAndActivate()
            ?.addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    applyConfig()
                } else {
                    tryAgainDialog()
                }
            }
    }

    private fun applyConfig() {
        try {
             val jsonString = mFirebaseRemoteConfig?.getString("url_config") ?: return
           //val jsonString = mFirebaseRemoteConfig?.getString("url_config_test") ?: return
            Log.e("url_config_test", jsonString)

            val jsonConfig = JSONObject(jsonString)
            val urlCountFromConfig = jsonConfig.getString("url_iterator-value").toInt()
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
                Log.e(TAG, "No base URLs found in remote config")
                tryAgainDialog()
                return
            }

            // Reset retry state for fresh config
            urlRetryIndex = 0
            urlRetryCount = 0
            Log.d(TAG, "Base URL set: ${Constants.BASE_URL}, total URLs: ${baseUrls.size}")

            val wssPUD = jsonConfig.getString("prod_url_driver3")
            Preferences.save(this, Preferences.WEBSOCKET_URL, wssPUD)

            val encryptArray = jsonConfig.getJSONArray("encryptURLCustomer")
            Log.e("ENCRYPTION_URLS", encryptArray.toString())
            Preferences.save(this, Preferences.ENCRYPTION_URLS, encryptArray.toString())

            SocketConstant.SERVER_URL = jsonConfig.getString("socket_url")
            SocketConstant.SERVER_URL_REQUEST = jsonConfig.getString("socket_5013")
            Preferences.save(this, Preferences.PAYOUT_BASE_URL, jsonConfig.getString("payout_url"))

            MyApplication.REF_SMART_APPLICATION.socketRequestManager.connectSocket(this)
            // getIpAddress(false) // Commented out — ip-api.com is not needed

            parseAppUpdateConfig(jsonConfig)

            if (checkRemoteConfigForceUpdate()) return

            requestLocationAndProceed()
        } catch (e: Exception) {
            if (letsAttemptAgain == 0) {
                letsAttemptAgain = 1
                fetchRemoteConfig()
            } else {
                tryAgainDialog()
                e.printStackTrace()
            }
        }
    }

    private fun parseAppUpdateConfig(jsonConfig: JSONObject) {
        try {
            var appUpdateObj = jsonConfig.optJSONObject("app_update")

            if (appUpdateObj == null) {
                val raw = mFirebaseRemoteConfig?.getString("app_update") ?: ""
                Log.d(TAG, "app_update separate key raw: $raw")
                if (raw.isNotEmpty()) {
                    appUpdateObj = JSONObject(raw)
                }
            }

            if (appUpdateObj == null) {
                val rcValue = mFirebaseRemoteConfig?.getValue("app_update")?.asString() ?: ""
                Log.d(TAG, "app_update getValue raw: $rcValue")
                if (rcValue.isNotEmpty()) {
                    appUpdateObj = JSONObject(rcValue)
                }
            }

            if (appUpdateObj == null) {
                Log.w(TAG, "app_update not found in url_config or as separate key")
                return
            }

            Log.d(TAG, "app_update JSON: $appUpdateObj")

            val customerAndroid = appUpdateObj.optJSONObject("customer_android")
            if (customerAndroid == null) {
                Log.w(TAG, "customer_android not found inside app_update")
                return
            }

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
                } catch (_: Exception) { }
            }
            rcPlayStoreUrl = customerAndroid.optString("play_store_url", "")
            rcUpdateTitle = customerAndroid.optString("title", "")
            rcUpdateText = customerAndroid.optString("text", "")

            Log.d(TAG, "app_update parsed: latest=$rcLatestVersion, min=$rcMinVersion, force=$rcForceUpdate, url=$rcPlayStoreUrl")
            Log.d("APP_VERSION_CODE", BuildConfig.VERSION_CODE.toString())
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing app_update config", e)
        }
    }

    private fun checkRemoteConfigForceUpdate(): Boolean {
        val currentVersion = MyApplication.getInstance().appVersion()
        Log.d(TAG, "checkRemoteConfigForceUpdate: currentVersion=$currentVersion, rcLatest=$rcLatestVersion, rcMin=$rcMinVersion, rcForce=$rcForceUpdate")

        if (rcLatestVersion > 0 && currentVersion < rcLatestVersion) {
            val isForce = rcForceUpdate == 1 || currentVersion < rcMinVersion
            Log.d(TAG, "checkRemoteConfigForceUpdate: update needed, isForce=$isForce")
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
    // LOCATION & PERMISSIONS
    // ─────────────────────────────────────────────────────────────

    private fun requestLocationAndProceed() {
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
                showLocation()
            }
        } else {
            showLocation()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == ALL_PERMISSIONS_RESULT) {
            val fineGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

            if (!fineGranted && !coarseGranted) {
                requiredPermissionDialog()
            } else {
                showLocation()
            }
        }
    }

    private fun showLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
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
                    Log.w(TAG, "lastLocation is null, proceeding without location")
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
            .addOnFailureListener { e ->
                Log.e(TAG, "FusedLocation failed: ${e.message}")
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
        if (!MyApplication.getInstance().isOnline) return

        // Ensure BASE_URL is set before triggering ViewModel/Retrofit
        if (Constants.BASE_URL.isNullOrEmpty()) {
            Log.e(TAG, "BASE_URL is still empty, cannot call login")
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

        if (Preferences.get(this, Preferences.ENCRYPTION_URLS)?.contains("login_using_access_token") == true) {
            val decryptedData = EncryptionUtils.decrypt(response.encryptedData)
            val datum = gson.fromJson(decryptedData, Datum::class.java)
            response.data = datum
        }

        val data = response.data ?: return

        if (!data.locale.isNullOrEmpty()) {
            Preferences.save(this, Preferences.KEY_LANGUAGE, data.locale)
        } else {
            val currentLang = Preferences.get(this, Preferences.KEY_LANGUAGE).let {
                if (it.isNullOrEmpty()) LocaleHelper.getLanguage(MyApplication.getInstance()) else it
            }
            Preferences.save(this, Preferences.KEY_LANGUAGE, currentLang)
        }
        changeLang()

        if (data.mapPriority != null) {
            val mapJson = gson.toJson(data.mapPriority)
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, mapJson)
        } else {
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, "")
        }

        if (data.apP_TEXT != null) {
            val sessionText = data.apP_TEXT.session_text
            Preferences.save(this, Preferences.KEY_SESSION_TEXT, gson.toJson(sessionText))
            val moreOffer = data.apP_TEXT.more_offer
            Preferences.save(this, Preferences.KEY_MORE_OFFER, gson.toJson(moreOffer))
        } else {
            Preferences.save(this, Preferences.KEY_MORE_OFFER, "")
        }

        if (data.promo_code_setting != null) {
            Preferences.save(this, Preferences.KEY_PROMO_SETTING, gson.toJson(data.promo_code_setting))
        } else {
            Preferences.save(this, Preferences.KEY_PROMO_SETTING, "")
        }

        if (data.reverseApiPriority != null) {
            Preferences.save(this, Preferences.KEY_Reverse_SEQUANCE, gson.toJson(data.reverseApiPriority))
        } else {
            Preferences.save(this, Preferences.KEY_Reverse_SEQUANCE, "")
        }

        if (data.searchPriority != null) {
            Preferences.save(this, Preferences.KEY_SEARCH_SEQUANCE, gson.toJson(data.searchPriority))
        } else {
            Preferences.save(this, Preferences.KEY_SEARCH_SEQUANCE, "")
        }

        Preferences.saveInt(this, Preferences.MIN_RECHARGE, data.min_recharge_amount)

        if (data.is_new_user != null && data.is_new_user) {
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
        Preferences.save(this, ApiCacheManager.KEY_LOGIN_DATA_TIMESTAMP,
            System.currentTimeMillis().toString())

        handleEngagementStatus(data, response, gson)
    }

    private fun saveUserDataToPreferences(data: Datum, response: VerifyOTPResponse, gson: Gson) {
        val userImage = data.userImage ?: ""
        Preferences.saveBool(this, Preferences.KEY_IS_SOCKET, data.is_socket)
        Preferences.save(this, Preferences.KEY_INVITE_MESSAGE, data.invite_message)
        Preferences.save(this, Preferences.KEY_GOOGLE_MAP_KEY, data.googleKey)
        Preferences.saveInt(this, Preferences.KEY_IS_HOURLY_RIDE, data.is_houry_ride_enabled)
        Preferences.saveInt(this, Preferences.KEY_IS_WALLET_ENABLE, data.is_wallet_enabled)

        if (data.is_wallet_enabled == 0) {
            Preferences.save(this, Preferences.KEY_PAYMENT_PREFERENCE, "1")
        }

        Preferences.save(this, Preferences.KEY_PAY_TAB, data.pay_tab)
        Preferences.save(this, Preferences.KEY_PAYOUT_NOTE, data.payout_note)
        Preferences.save(this, Preferences.KEY_PAYOUT_ERROR, data.payout_error_message)
        Preferences.saveInt(this, Preferences.KEY_PAYOUT_MIN_AMT, data.min_payout_amount)
        Preferences.save(this, Preferences.KEY_PAYOUT_ERROR_LOW_WALLET, data.payout_error_message_low_wallet)
        Preferences.save(this, Preferences.KEY_CUSTOMER_LOCATION_TIMER, data.update_customer_ride_location_timer)
        Preferences.save(this, Preferences.KEY_SIP_SERVER, data.sip_server)
        Preferences.save(this, Preferences.KEY_USER_ID, data.userId)
        Preferences.saveInt(this, Preferences.IS_NEW_PROMO, data.is_new_promo)

        Preferences.save(this, Constants.Is_login, "1")
        Preferences.save(this, Preferences.USER_IMAGE, userImage)
        Preferences.save(this, Preferences.USER_NAME, data.userName)
        Preferences.save(this, Preferences.USER_EMAIL, data.userEmail)
        Preferences.save(this, Preferences.ACCESS_TOKEN, data.accessToken)
        Preferences.save(this, Preferences.USER_PHONE, data.phoneNo)
        Preferences.save(this, Preferences.USER_RATING, (data.userRatings ?: 0.0).toString())
        Preferences.save(this, Preferences.EmailVerify, data.emailVerificationStatus.toString())

        Preferences.save(this, Preferences.LOGIN_RESPONSE, gson.toJson(response))

        if (data.session_timer != null) {
            Preferences.save(this, Preferences.SESSION_TIMER, data.session_timer.toString())
        }

        if (data.popupData != null) {
            Preferences.save(this, Preferences.POPUP_URL, data.popupData.popupUrl)
            Preferences.save(this, Preferences.GOTO_URL, data.popupData.gotoUrl ?: "")
        } else {
            Preferences.save(this, Preferences.GOTO_URL, "")
            Preferences.save(this, Preferences.POPUP_URL, "")
        }

        // Save inApp_popup_data for story-type popups on home screen
        if (data.inAppPopupData != null) {
            Preferences.save(this, Preferences.KEY_INAPP_POPUP_DATA, gson.toJson(data.inAppPopupData))
        } else {
            Preferences.save(this, Preferences.KEY_INAPP_POPUP_DATA, "")
        }

        Preferences.save(this, Preferences.LAST_RIDE_DATA, "")
        Preferences.save(this, Preferences.LAST_SESSION_DATA, "")

        val blackListString = data.blackListAPI?.joinToString(",") ?: ""
        Preferences.save(this, Preferences.KEY_BLACKLIST_API, blackListString)
    }

    private fun handleEngagementStatus(data: Datum, response: VerifyOTPResponse, gson: Gson) {
        val userStatus = data.userCurrentStatus

        when {
            userStatus != null && userStatus.flag == 132 -> {
                val lastEngagement = userStatus.lastEngagementInfo?.firstOrNull()
                if (lastEngagement != null) {
                    val engagementJson = gson.toJson(lastEngagement)
                    val status = lastEngagement.status

                    if (status == EngagementStatus.ACCEPTED.ordinal ||
                        status == EngagementStatus.STARTED.ordinal ||
                        status == EngagementStatus.RIDE_ON_RIDE.ordinal ||
                        status == EngagementStatus.ARRIVED.ordinal
                    ) {
                        Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, engagementJson)
                        navigateWhenReady {
                            startActivity(Intent(this, ArrvingDriverActivity::class.java))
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

                if (userStatus.rebooked_after_cancel == 1) {
                    navigateWhenReady {
                        startActivity(Intent(this, ArrvingDriverActivity::class.java))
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
                ArrvingDriverActivity.cancelETATime()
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

    private fun handleNonSuccessFlag(response: VerifyOTPResponse) {
        redirectToHome("2")
    }

    // ─────────────────────────────────────────────────────────────
    // URL FALLBACK
    // ─────────────────────────────────────────────────────────────

    /**
     * Cycles through [baseUrls] one-by-one. Each URL gets one login attempt.
     * After trying all URLs (up to [maxUrlRetries]), shows "Something went wrong" dialog.
     */
    private fun fetchCurrentUrl() {
        urlRetryCount++

        // Move to the next URL in the list
        urlRetryIndex++

        if (urlRetryIndex < baseUrls.size && urlRetryCount < maxUrlRetries) {
            val nextUrl = baseUrls[urlRetryIndex]
            Log.d(TAG, "Retry $urlRetryCount/$maxUrlRetries — switching to URL[$urlRetryIndex]: $nextUrl")
            switchBaseUrl(nextUrl)
            callLoginViaViewModel()
        } else {
            // All retries exhausted — show "Something went wrong" dialog
            Log.w(TAG, "All $urlRetryCount URL retries exhausted (max=$maxUrlRetries, urls=${baseUrls.size})")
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
        // Ensure we run on main thread (Compose callback may come from recomposition)
        handler.post {
            isAnimationComplete = true
            pendingNavigation?.let { nav ->
                pendingNavigation = null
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
            action()
        } else {
            pendingNavigation = action
        }
    }

    // ─────────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────────

    private fun redirectToHome(from: String) {
        navigateWhenReady {
            if (from == "1") {
                // Phase 1C: Start prefetching Home APIs in background BEFORE navigation
                com.inride.client.data.cache.HomePrefetchManager.prefetch(this, homeRepository)

                startActivity(Intent(this, HomeActivityNew::class.java))
                finishAffinity()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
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

    private fun setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            window.statusBarColor = Color.TRANSPARENT
            window.navigationBarColor = Color.WHITE
        }
    }

    private fun fetchDeviceToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful && task.isComplete) {
                Log.e("DeviceToken==", "onComplete: new Token got: ${task.result}")
                Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, task.result)
            }
        }
    }

    private fun changeLang() {
        val languageToLoad = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: return
        val locale = Locale(languageToLoad)
        Locale.setDefault(locale)
        val config = Configuration()
        config.locale = locale
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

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
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Commented out — ip-api.com is not needed and can cause issues
    // private fun getIpAddress(isMoveToNextScreen: Boolean) {
    //     if (!MyApplication.getInstance().isOnline) return
    //     try {
    //         val apiInterface = com.inride.client.retrofit.ApiClient.getClient()
    //             .create(com.inride.client.retrofit.ApiInterface::class.java)
    //         val resultCall = apiInterface.getCountry("http://ip-api.com/json")
    //         resultCall.enqueue(object : retrofit2.Callback<com.inride.client.Models.IPCountryCheckModel> {
    //             override fun onResponse(
    //                 call: retrofit2.Call<com.inride.client.Models.IPCountryCheckModel>,
    //                 response: retrofit2.Response<com.inride.client.Models.IPCountryCheckModel>
    //             ) {
    //                 if (response.body()?.status == "success") {
    //                     Preferences.save(this@SplashScreenActivityNew, Preferences.KEY_IP_ADDRESS, response.body()!!.query)
    //                     if (isMoveToNextScreen) {
    //                         startActivity(Intent(this@SplashScreenActivityNew, ChooseLoginActivityNew::class.java))
    //                         finish()
    //                         overridePendingTransition(R.anim.left_in, R.anim.left_out)
    //                     }
    //                 }
    //             }
    //
    //             override fun onFailure(
    //                 call: retrofit2.Call<com.inride.client.Models.IPCountryCheckModel>,
    //                 t: Throwable
    //             ) {
    //                 if (isMoveToNextScreen) {
    //                     startActivity(Intent(this@SplashScreenActivityNew, ChooseLoginActivityNew::class.java))
    //                     finish()
    //                     overridePendingTransition(R.anim.left_in, R.anim.left_out)
    //                 }
    //                 t.printStackTrace()
    //             }
    //         })
    //     } catch (e: Exception) {
    //         if (isMoveToNextScreen) {
    //             startActivity(Intent(this@SplashScreenActivityNew, ChooseLoginActivityNew::class.java))
    //             finish()
    //             overridePendingTransition(R.anim.left_in, R.anim.left_out)
    //         }
    //         e.printStackTrace()
    //     }
    // }
}
