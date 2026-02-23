package com.inride.client.presentation.auth.splash

import android.Manifest
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.Gson
import com.inride.client.BuildConfig
import com.inride.client.HomeUtil
import com.inride.client.LocaleHelper
import com.inride.client.Models.verifyOTP.Datum
import com.inride.client.Models.verifyOTP.MapPriority
import com.inride.client.Models.verifyOTP.ReverseApiPriority
import com.inride.client.R
import com.inride.client.Utils.EncryptionUtils
import com.inride.client.databinding.ActivitySplashScreenBinding
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.ArrvingDriverActivity
import com.inride.client.activity.HomeActivity
import com.inride.client.activity.NoInternetActivity
import com.inride.client.activity.RatingScreenActivity
import com.inride.client.activity.SessionExpiredActivity
import com.inride.client.presentation.auth.signup.SignupNameActivityNew
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.common.Preferences
import com.inride.client.Models.EngagementStatus
import com.inride.client.Models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.base.BaseResult
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import com.inride.client.socketcode.SocketConstant
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Locale

@AndroidEntryPoint
class SplashScreenActivityNew : AppCompatActivity() {

    private val viewModel: SplashViewModel by viewModels()
    private lateinit var binding: ActivitySplashScreenBinding

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationManager: LocationManager

    private var mFirebaseRemoteConfig: FirebaseRemoteConfig? = null
    private var isDialogShow = true
    private var letsAttemptAgain = 0
    private var defaultRetried = false
    private var urlCount = 0
    private val baseUrls = mutableListOf<String>()

    private val handler = Handler(Looper.getMainLooper())

    // Remote Config — app_update > customer_android
    private var rcLatestVersion = 0
    private var rcMinVersion = 0
    private var rcForceUpdate = 0
    private var rcPlayStoreUrl = ""
    private var rcUpdateTitle = ""
    private var rcUpdateText = ""

    companion object {
        private const val TAG = "SplashNew"
        private const val ALL_PERMISSIONS_RESULT = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupStatusBar()
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

        binding.imgSplash.setOnClickListener { showLocation() }

        if (!MyApplication.getInstance().isOnline) {
            handler.postDelayed({
                startActivity(Intent(this, NoInternetActivity::class.java))
            }, 1500)
            return
        }

        // Observe login state from ViewModel
        observeLoginState()

        // Start remote config fetch
        fetchRemoteConfig()
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVE VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun observeLoginState() {
        viewModel.loginState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Login loading...")
                    // Splash screen itself is the loader
                }

                is BaseResult.Success -> {
                    resetRetryState()
                    handleLoginSuccess(result.data)
                }

                is BaseResult.Error -> {
                    Log.e(TAG, "Login error: ${result.message}")
                    fetchCurrentUrl()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FIREBASE REMOTE CONFIG (same logic as old splash)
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
            Log.e("url_config_test", jsonString)

            val jsonConfig = JSONObject(jsonString)
            urlCount = jsonConfig.getString("url_iterator-value").toInt()

            Preferences.save(this, Preferences.REMOTE_BASE_URL, jsonConfig.getString("prod_url_client"))
            Constants.BASE_URL = Preferences.get(this, Preferences.REMOTE_BASE_URL)

            for (i in 0 until urlCount) {
                val key = if (i == 0) "prod_url_client" else "prod_url_client$i"
                if (jsonConfig.has(key)) {
                    baseUrls.add(jsonConfig.getString(key))
                }
            }
            if (baseUrls.isNotEmpty()) {
                Preferences.save(this, Preferences.BASE_URL_LIST, Gson().toJson(baseUrls))
            }

            val wssPUD = jsonConfig.getString("prod_url_driver3")
            Preferences.save(this, Preferences.WEBSOCKET_URL, wssPUD)

            val encryptArray = jsonConfig.getJSONArray("encryptURLCustomer")
            Log.e("ENCRYPTION_URLS", encryptArray.toString())
            Preferences.save(this, Preferences.ENCRYPTION_URLS, encryptArray.toString())

            SocketConstant.SERVER_URL = jsonConfig.getString("socket_url")
            SocketConstant.SERVER_URL_REQUEST = jsonConfig.getString("socket_5013")
            Preferences.save(this, Preferences.PAYOUT_BASE_URL, jsonConfig.getString("payout_url"))

            MyApplication.REF_SMART_APPLICATION.socketRequestManager.connectSocket(this)
            getIpAddress(false)

            // Parse app_update from url_config
            parseAppUpdateConfig(jsonConfig)

            // Check force update BEFORE proceeding with login flow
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
            // Try 1: app_update nested inside url_config
            var appUpdateObj = jsonConfig.optJSONObject("app_update")

            // Try 2: app_update as a separate Remote Config parameter
            if (appUpdateObj == null) {
                val raw = mFirebaseRemoteConfig?.getString("app_update") ?: ""
                Log.d(TAG, "app_update separate key raw: $raw")
                if (raw.isNotEmpty()) {
                    appUpdateObj = JSONObject(raw)
                }
            }

            // Try 3: app_update stored via getValue() (non-string type)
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
            // force_update can be boolean (true/false) or int (0/1) from Remote Config
            rcForceUpdate = try {
                customerAndroid.optInt("force_update", 0)
            } catch (_: Exception) {
                0
            }
            // If optInt returned 0, check if value is actually boolean true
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

    /**
     * Checks Remote Config force update BEFORE login flow.
     * Returns true if update dialog was shown (caller should return early).
     */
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
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setContentView(R.layout.update_popup)

        val textMessage = dialog.findViewById<TextView>(R.id.textMessage)
        val textHead = dialog.findViewById<TextView>(R.id.textHead)
        textMessage.text = rcUpdateText
        textHead.text = rcUpdateTitle

        val btnUpdate = dialog.findViewById<TextView>(R.id.btnUpdate)
        val btnCancel = dialog.findViewById<TextView>(R.id.btnCancel)

        if (isForce) {
            btnCancel.visibility = View.GONE
        } else {
            btnCancel.visibility = View.VISIBLE
            btnCancel.setText(R.string.cancel)
        }

        btnUpdate.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rcPlayStoreUrl))
            startActivity(intent)
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
            // User skipped optional update — continue normal flow
            requestLocationAndProceed()
        }
        dialog.show()
    }

    // ─────────────────────────────────────────────────────────────
    // LOCATION & PERMISSIONS (mirrors old splash)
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
            handler.postDelayed({
                startActivity(Intent(this, ChooseLoginActivityNew::class.java))
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }, 3000)
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener(this) { location ->
            if (location != null) {
                Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
                Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())

                val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
                if (accessToken.isNullOrEmpty()) {
                    if (location.longitude != 0.0) {
                        handler.postDelayed({
                            if (Preferences.get(this, Preferences.KEY_IP_ADDRESS).isNullOrEmpty()) {
                                getIpAddress(true)
                            } else {
                                startActivity(Intent(this, ChooseLoginActivityNew::class.java))
                                finish()
                                overridePendingTransition(R.anim.left_in, R.anim.left_out)
                            }
                        }, 3000)
                    } else {
                        Toast.makeText(this, "Unable to fetch your location", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    callLoginViaViewModel()
                }
            } else {
                // Fallback: request single location update
                Toast.makeText(this, "Please enable GPS", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // CALL LOGIN VIA VIEWMODEL (replaces old callApiLoginAccessToken)
    // ─────────────────────────────────────────────────────────────

    private fun callLoginViaViewModel() {
        if (!MyApplication.getInstance().isOnline) return

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: return
        val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        val deviceToken = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN) ?: ""

        viewModel.loginWithAccessToken(accessToken, lat, lng, deviceToken)
    }

    // ─────────────────────────────────────────────────────────────
    // HANDLE LOGIN SUCCESS (same logic as old splash onResponse)
    // ─────────────────────────────────────────────────────────────

    private fun handleLoginSuccess(response: VerifyOTPResponse) {
        val flag = response.flag ?: run {
            if (isDialogShow) tryAgainDialog()
            return
        }

        when {
            flag == 401 -> logoutUser()
            flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal() -> processSuccessResponse(response)
            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                if (isDialogShow) tryAgainDialog()
            }
            else -> handleNonSuccessFlag(response)
        }
    }

    private fun processSuccessResponse(response: VerifyOTPResponse) {
        val gson = Gson()

        // Handle encryption
        if (Preferences.get(this, Preferences.ENCRYPTION_URLS)?.contains("login_using_access_token") == true) {
            val decryptedData = EncryptionUtils.decrypt(response.encryptedData)
            val datum = gson.fromJson(decryptedData, Datum::class.java)
            response.data = datum
        }

        val data = response.data ?: return

        // Language setup
        if (!data.locale.isNullOrEmpty()) {
            Preferences.save(this, Preferences.KEY_LANGUAGE, data.locale)
        } else {
            val currentLang = Preferences.get(this, Preferences.KEY_LANGUAGE).let {
                if (it.isNullOrEmpty()) LocaleHelper.getLanguage(MyApplication.getInstance()) else it
            }
            Preferences.save(this, Preferences.KEY_LANGUAGE, currentLang)
        }
        changeLang()

        // Map priorities
        if (data.mapPriority != null) {
            val mapJson = gson.toJson(data.mapPriority)
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, mapJson)
        } else {
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, "")
        }

        // Session text
        if (data.apP_TEXT != null) {
            val sessionText = data.apP_TEXT.session_text
            Preferences.save(this, Preferences.KEY_SESSION_TEXT, gson.toJson(sessionText))
            val moreOffer = data.apP_TEXT.more_offer
            Preferences.save(this, Preferences.KEY_MORE_OFFER, gson.toJson(moreOffer))
        } else {
            Preferences.save(this, Preferences.KEY_MORE_OFFER, "")
        }

        // Promo settings
        if (data.promo_code_setting != null) {
            Preferences.save(this, Preferences.KEY_PROMO_SETTING, gson.toJson(data.promo_code_setting))
        } else {
            Preferences.save(this, Preferences.KEY_PROMO_SETTING, "")
        }

        // Reverse API priority
        if (data.reverseApiPriority != null) {
            Preferences.save(this, Preferences.KEY_Reverse_SEQUANCE, gson.toJson(data.reverseApiPriority))
        } else {
            Preferences.save(this, Preferences.KEY_Reverse_SEQUANCE, "")
        }

        // Search priority
        if (data.searchPriority != null) {
            Preferences.save(this, Preferences.KEY_SEARCH_SEQUANCE, gson.toJson(data.searchPriority))
        } else {
            Preferences.save(this, Preferences.KEY_SEARCH_SEQUANCE, "")
        }

        // Min recharge
        Preferences.saveInt(this, Preferences.MIN_RECHARGE, data.min_recharge_amount)

        // New user check
        if (data.is_new_user != null && data.is_new_user) {
            val intent = Intent(this, SignupNameActivityNew::class.java)
            intent.putExtra("phoneNumber", data.phoneNo)
            startActivity(intent)
            finish()
            return
        }

        // Save user data
        saveUserDataToPreferences(data, response, gson)

        // Handle engagement status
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
        Preferences.save(this, Preferences.EmailVerify, data.emailVerificationStatus.toString())

        // Full login response
        Preferences.save(this, Preferences.LOGIN_RESPONSE, gson.toJson(response))

        // Session timer
        if (data.session_timer != null) {
            Preferences.save(this, Preferences.SESSION_TIMER, data.session_timer.toString())
        }

        // Popup data
        if (data.popupData != null) {
            Preferences.save(this, Preferences.POPUP_URL, data.popupData.popupUrl)
            Preferences.save(this, Preferences.GOTO_URL, data.popupData.gotoUrl ?: "")
        } else {
            Preferences.save(this, Preferences.GOTO_URL, "")
            Preferences.save(this, Preferences.POPUP_URL, "")
        }

        Preferences.save(this, Preferences.LAST_RIDE_DATA, "")
        Preferences.save(this, Preferences.LAST_SESSION_DATA, "")

        // Blacklist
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
                        startActivity(Intent(this, ArrvingDriverActivity::class.java))
                        finishAffinity()
                    } else {
                        Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                        handler.postDelayed({ redirectToHome("1") }, 1000)
                    }
                }
            }

            userStatus != null && (userStatus.flag == 402 || userStatus.flag == 105) -> {
                Preferences.save(this, Preferences.LAST_SESSION_DATA, gson.toJson(userStatus))

                if (userStatus.rebooked_after_cancel == 1) {
                    startActivity(Intent(this, ArrvingDriverActivity::class.java))
                    finishAffinity()
                } else {
                    redirectToHome("1")
                }
            }

            userStatus != null && userStatus.flag == 134 -> {
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                val lastRide = userStatus.lastRide
                Preferences.save(this, Preferences.LAST_RIDE_DATA, gson.toJson(lastRide))
                ArrvingDriverActivity.cancelETATime()
                startActivity(Intent(this, RatingScreenActivity::class.java))
                finishAffinity()
            }

            else -> {
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                handler.postDelayed({ redirectToHome("1") }, 1000)
            }
        }
    }

    private fun handleNonSuccessFlag(response: VerifyOTPResponse) {
        redirectToHome("2")
    }

    // ─────────────────────────────────────────────────────────────
    // URL FALLBACK (mirrors old splash fetchCurrentUrl)
    // ─────────────────────────────────────────────────────────────

    private fun fetchCurrentUrl() {
        if (baseUrls.isEmpty()) {
            if (!defaultRetried) {
                defaultRetried = true
                switchBaseUrl(Constants.BASE_URL_LAST)
                callLoginViaViewModel()
                return
            }
            resetRetryState()
            if (isDialogShow) tryAgainDialog()
            return
        }

        if (!defaultRetried) {
            val currentUrl = Constants.BASE_URL
            val currentIndex = baseUrls.indexOf(currentUrl)
            val isFreshRetry = currentIndex == -1 || currentUrl == Constants.BASE_URL_LAST
            val nextIndex = if (isFreshRetry) 0 else currentIndex + 1

            if (nextIndex < baseUrls.size) {
                switchBaseUrl(baseUrls[nextIndex])
                callLoginViaViewModel()
                return
            }
        }

        if (!defaultRetried) {
            defaultRetried = true
            switchBaseUrl(Constants.BASE_URL_LAST)
            callLoginViaViewModel()
            return
        }

        resetRetryState()
        if (isDialogShow) tryAgainDialog()
    }

    private fun switchBaseUrl(url: String) {
        Preferences.save(this, Preferences.REMOTE_BASE_URL, url)
        Constants.BASE_URL = url
    }

    private fun resetRetryState() {
        defaultRetried = false
    }

    // ─────────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────────

    private fun redirectToHome(from: String) {
        if (from == "1") {
            handler.postDelayed({
                startActivity(Intent(this, HomeActivity::class.java))
                finishAffinity()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }, 2000)
        } else {
            val intent = Intent(this, ChooseLoginActivityNew::class.java)
            intent.putExtra("no_anim", "yes")
            startActivity(intent)
            finish()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DIALOGS (mirrors old splash)
    // ─────────────────────────────────────────────────────────────

    private fun tryAgainDialog() {
        isDialogShow = false
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_user_account_delete)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val btnBack = dialog.findViewById<TextView>(R.id.btnBack)
        btnBack.visibility = View.GONE

        val lblCancel = dialog.findViewById<TextView>(R.id.lblCancelRequest)
        val tvMessage = dialog.findViewById<TextView>(R.id.tvCancelRequestMessage)
        lblCancel.setText(R.string.something_went_wrong)
        tvMessage.setText(R.string.unable_to_connect_server)

        val btnCancel = dialog.findViewById<TextView>(R.id.brnCancel)
        btnCancel.setText(R.string.try_again)
        btnCancel.setOnClickListener {
            isDialogShow = true
            fetchRemoteConfig()
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun requiredPermissionDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_user_logout)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val btnBack = dialog.findViewById<TextView>(R.id.btnBack)
        val lblCancel = dialog.findViewById<TextView>(R.id.lblCancelRequest)
        val tvMessage = dialog.findViewById<TextView>(R.id.tvCancelRequestMessage)
        lblCancel.setText(R.string.use_your_location)
        tvMessage.setText(R.string.location_desc)

        btnBack.setText(R.string.cancel)
        btnBack.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, ChooseLoginActivityNew::class.java))
            finish()
            overridePendingTransition(R.anim.left_in, R.anim.left_out)
        }

        val btnSettings = dialog.findViewById<TextView>(R.id.brnCancel)
        btnSettings.setText(R.string.settings)
        btnSettings.setOnClickListener {
            dialog.dismiss()
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            intent.data = Uri.fromParts("package", packageName, null)
            startActivity(intent)
        }
        dialog.show()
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
            runOnUiThread {
                val intent = Intent(this, SessionExpiredActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getIpAddress(isMoveToNextScreen: Boolean) {
        // Reuse old IP fetch via old ApiClient (not touching it)
        if (!MyApplication.getInstance().isOnline) return
        try {
            val apiInterface = com.inride.client.retrofit.ApiClient.getClient()
                .create(com.inride.client.retrofit.ApiInterface::class.java)
            val resultCall = apiInterface.getCountry("http://ip-api.com/json")
            resultCall.enqueue(object : retrofit2.Callback<com.inride.client.Models.IPCountryCheckModel> {
                override fun onResponse(
                    call: retrofit2.Call<com.inride.client.Models.IPCountryCheckModel>,
                    response: retrofit2.Response<com.inride.client.Models.IPCountryCheckModel>
                ) {
                    if (response.body()?.status == "success") {
                        Preferences.save(this@SplashScreenActivityNew, Preferences.KEY_IP_ADDRESS, response.body()!!.query)
                        if (isMoveToNextScreen) {
                            handler.postDelayed({
                                startActivity(Intent(this@SplashScreenActivityNew, ChooseLoginActivityNew::class.java))
                                finish()
                                overridePendingTransition(R.anim.left_in, R.anim.left_out)
                            }, 3000)
                        }
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<com.inride.client.Models.IPCountryCheckModel>,
                    t: Throwable
                ) {
                    if (isMoveToNextScreen) {
                        handler.postDelayed({
                            startActivity(Intent(this@SplashScreenActivityNew, ChooseLoginActivityNew::class.java))
                            finish()
                            overridePendingTransition(R.anim.left_in, R.anim.left_out)
                        }, 3000)
                    }
                    t.printStackTrace()
                }
            })
        } catch (e: Exception) {
            if (isMoveToNextScreen) {
                handler.postDelayed({
                    startActivity(Intent(this@SplashScreenActivityNew, ChooseLoginActivityNew::class.java))
                    finish()
                    overridePendingTransition(R.anim.left_in, R.anim.left_out)
                }, 3000)
            }
            e.printStackTrace()
        }
    }
}
