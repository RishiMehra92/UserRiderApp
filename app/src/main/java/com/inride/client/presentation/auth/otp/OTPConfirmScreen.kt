package com.inride.client.presentation.auth.otp

import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.inride.client.core.util.AppLogger
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.verifyOTP.Datum
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.R
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.UniqueIMEIID
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseComposeActivity
  import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.auth.signup.SignupNameActivity
import com.inride.client.presentation.rating.RatingScreenActivity
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants



import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.inride.client.presentation.auth.otp.ui.OTPConfirmScreen
import com.inride.client.presentation.auth.otp.ui.OTPConfirmUiState
import com.inride.client.presentation.home.HomeActivity


@AndroidEntryPoint
class OTPConfirmScreen : BaseComposeActivity() {

    private val viewModel: OTPConfirmViewModel by viewModels()

    private lateinit var analytics: FirebaseAnalytics

    private var email = ""
    private var phoneOnly = ""
    private var mobNumber = ""
    private var countryCode = ""

    private val handler = Handler(Looper.getMainLooper())
    private var runnableRetryBlock: Runnable? = null
    private var secondsLeftForRetry = 30

    // Pre-cached values
    private var cachedDeviceToken = ""
    private var cachedUniqueDeviceId = ""
    private var cachedLat = ""
    private var cachedLng = ""

    // ── Compose State ────────────────────────────────────────
    private var uiState by mutableStateOf(OTPConfirmUiState())

    companion object {
        private const val TAG = "OTPConfirmNew"
        private const val PREF_NAME = "iMobilityPreference"
    }


    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { retrieveOTPFromSMS(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MyApplication.getInstance().mActivity = this
        analytics = FirebaseAnalytics.getInstance(this)

        // Extract intent extras
        email = intent?.getStringExtra("email") ?: ""
        phoneOnly = intent?.getStringExtra("phoneOnly") ?: ""
        mobNumber = intent?.getStringExtra("mobNumber") ?: ""
        if (intent?.hasExtra(Constants.KEY_COUNTRY_CODE) == true) {
            countryCode = intent.getStringExtra(Constants.KEY_COUNTRY_CODE) ?: ""
        }

        // Pre-cache values
        cachedLat = Preferences.get(this, Preferences.KEY_LATITUDE).orEmpty()
        cachedLng = Preferences.get(this, Preferences.KEY_LONGITUDE).orEmpty()
        cachedUniqueDeviceId = UniqueIMEIID.getUniqueIMEIId(this).orEmpty()

        // Initialize UI state with formatted phone: (512) 346-789
        uiState = uiState.copy(
            phoneDisplay = "$countryCode  ${formatPhoneNumber(mobNumber)}",
            resendText = getString(R.string.send),
            callMeText = getString(R.string.call_me)
        )

        handleDeepLinkOtp()
        fetchFirebaseToken()
        observeResendOtpState()
        observeVerifyOtpState()
        startTimerForRetry()

        setThemedContent {
                OTPConfirmScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onEditPhoneClick = { finish() },
                    onOtpChange = { newOtp -> onOtpChanged(newOtp) },
                    onResendClick = { resendOtp() }
                )
            }
    }

    // ─────────────────────────────────────────────────────────
    // OTP INPUT HANDLING
    // ─────────────────────────────────────────────────────────

    private fun onOtpChanged(newOtp: String) {
        // Clear error when typing
        uiState = uiState.copy(
            otpDigits = newOtp,
            isError = false,
            errorMessage = ""
        )

        // Auto-verify when 4 digits entered
        if (newOtp.length == 4) {
            verifyOtp(newOtp)
        }
    }

    // ─────────────────────────────────────────────────────────
    // DEEP LINK / SMS OTP HANDLING
    // ─────────────────────────────────────────────────────────

    private fun handleDeepLinkOtp() {
        try {
            val data: Uri? = intent?.data
            val host = "app"

            if (data != null && data.host.equals(host, ignoreCase = true)) {
                val otp = data.getQueryParameter("otp")
                if (!otp.isNullOrEmpty()) {
                    uiState = uiState.copy(otpDigits = otp.take(4))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun retrieveOTPFromSMS(intent: Intent) {
        try {
            val otp = when {
                intent.hasExtra("message") -> {
                    val message = intent.getStringExtra("message") ?: ""
                    Utils.retrieveOTPFromSMS(message)
                }
                intent.hasExtra(Constants.KEY_OTP) -> {
                    intent.getStringExtra(Constants.KEY_OTP) ?: ""
                }
                else -> ""
            }
            if (Utils.checkIfOnlyDigits(otp) && otp.isNotEmpty()) {
                uiState = uiState.copy(otpDigits = otp.take(4))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────
    // FIREBASE TOKEN
    // ─────────────────────────────────────────────────────────

    private fun fetchFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isComplete) {
                try {
                    val token = task.result
                    logger.e("onComplete: new Token got: $token")
                    cachedDeviceToken = token ?: ""
                    Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, token)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    // RETRY TIMER (30s countdown)
    // ─────────────────────────────────────────────────────────

    private fun startTimerForRetry() {
        if (runnableRetryBlock == null) {
            runnableRetryBlock = object : Runnable {
                override fun run() {
                    if (secondsLeftForRetry > 0) {
                        val pad = if (secondsLeftForRetry > 9) "" else "0"
                        val padCall = if (secondsLeftForRetry > 9) "0:" else "0:0"
                        uiState = uiState.copy(
                            resendText = getString(R.string.resend_code_in, "$pad$secondsLeftForRetry"),
                            callMeText = getString(R.string.call_me_in, "$padCall$secondsLeftForRetry"),
                            isResendEnabled = false,
                            isCallMeEnabled = false
                        )
                        secondsLeftForRetry--
                        handler.postDelayed(this, 1000)
                    } else {
                        uiState = uiState.copy(
                            resendText = getString(R.string.send),
                            callMeText = getString(R.string.call_me),
                            isResendEnabled = true,
                            isCallMeEnabled = true
                        )
                        handler.removeCallbacks(this)
                    }
                }
            }
        }
        secondsLeftForRetry = 30
        handler.post(runnableRetryBlock!!)
    }

    // ─────────────────────────────────────────────────────────
    // VERIFY OTP
    // ─────────────────────────────────────────────────────────

    private fun verifyOtp(otp: String) {
        if (otp.isEmpty()) return
        callVerifyOtp(otp)
    }

    private fun callVerifyOtp(otp: String) {
        if (!MyApplication.getInstance().isOnline() || uiState.isLoading) return

        uiState = uiState.copy(isLoading = true)

        val deviceToken = cachedDeviceToken.ifEmpty {
            Preferences.get(this, Preferences.KEY_DEVICE_TOKEN).orEmpty()
        }

        val lat = Preferences.get(this, Preferences.KEY_LATITUDE).orEmpty().ifEmpty { "0.0" }
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE).orEmpty().ifEmpty { "0.0" }

        viewModel.verifyOtp(email, countryCode, otp, deviceToken, cachedUniqueDeviceId, lat, lng)
    }

    private fun observeVerifyOtpState() {
        viewModel.verifyOtpState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    logger.d("Verifying OTP...")
                }

                is BaseResult.Success -> {
                    handleVerifyOtpResponse(result.data)
                }

                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    showSomethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    // RESEND OTP
    // ─────────────────────────────────────────────────────────

    private fun resendOtp() {
        if (!MyApplication.getInstance().isOnline()) return

        uiState = uiState.copy(isLoading = true)
        val lat = Preferences.get(this, Preferences.KEY_LATITUDE).orEmpty().ifEmpty { "0.0" }
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE).orEmpty().ifEmpty { "0.0" }
        viewModel.resendLoginOtp(email, countryCode, lat, lng)
        startTimerForRetry()
    }

    private fun observeResendOtpState() {
        viewModel.resendOtpState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    logger.d("Resending OTP...")
                }

                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    val response = result.data
                    if (ApiResponseFlags.ACTION_COMPLETE.getOrdinal() != response.flag) {
                        Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                    }
                }

                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    // VERIFY OTP RESPONSE HANDLING
    // ─────────────────────────────────────────────────────────

    private fun handleVerifyOtpResponse(response: VerifyOTPResponse) {
        if (response.flag == null) {
            uiState = uiState.copy(isLoading = false)
            showSomethingWentWrongDialog()
            return
        }

        when {
            ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.flag -> {
                Utils.hideKeyboard(this)
                processSuccessResponseAsync(response)
            }

            ApiResponseFlags.DELETE_ACCOUNT.getOrdinal() == response.flag -> {
                uiState = uiState.copy(
                    isLoading = false,
                    isError = true,
                    errorMessage = response.message ?: "",
                    otpDigits = "" // clear for re-entry
                )
            }

            ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() == response.flag -> {
                uiState = uiState.copy(
                    isLoading = false,
                    isError = true,
                    errorMessage = response.message ?: "",
                    otpDigits = ""
                )
            }

            else -> {
                uiState = uiState.copy(
                    isLoading = false,
                    isError = true,
                    errorMessage = response.message ?: "",
                    otpDigits = ""
                )
            }
        }
    }

    /**
     * Processes success response on IO dispatcher.
     * Batches ALL SharedPreferences writes (common + user-specific) into a single apply() call.
     */
    private fun processSuccessResponseAsync(response: VerifyOTPResponse) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val gson = Gson()
                // Only serialize the full response in debug builds — on production this
                // can serialize 50-100KB of JSON and stall the IO thread 300-500ms.
                if (com.inride.client.BuildConfig.DEBUG) {
                    logger.i(gson.toJson(response))
                }

                handleEncryption(response, gson)

                val data = response.data ?: run {
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(isLoading = false)
                        showSomethingWentWrongDialog()
                    }
                    return@launch
                }

                // ── Single batch for ALL preference writes (common + user-specific) ──
                val editor = getSharedPreferences(PREF_NAME, 0).edit()

                // --- Common settings ---
                if (data.session_timer != null) {
                    editor.putString(Preferences.SESSION_TIMER, "${data.session_timer}")
                }
                editor.putInt(Preferences.KEY_IS_HOURLY_RIDE, data.is_houry_ride_enabled)

                val isWalletEnabled = data.is_wallet_enabled
                editor.putInt(Preferences.KEY_IS_WALLET_ENABLE, isWalletEnabled)
                if (isWalletEnabled == 0) {
                    editor.putString(Preferences.KEY_PAYMENT_PREFERENCE, "1")
                }

                editor.putString(Preferences.KEY_PAY_TAB, data.pay_tab)
                editor.putString(Preferences.KEY_GOOGLE_MAP_KEY, data.googleKey)
                editor.putString(Preferences.KEY_PAYOUT_NOTE, data.payout_note)
                editor.putString(Preferences.KEY_PAYOUT_ERROR, data.payout_error_message)
                editor.putInt(Preferences.KEY_PAYOUT_MIN_AMT, data.min_payout_amount)
                editor.putString(Preferences.KEY_PAYOUT_ERROR_LOW_WALLET, data.payout_error_message_low_wallet)
                editor.putString(Preferences.KEY_CUSTOMER_LOCATION_TIMER, data.update_customer_ride_location_timer)

                editor.putString(Preferences.KEY_USER_ID, data.userId)
                editor.putInt(Preferences.IS_NEW_PROMO, data.is_new_promo ?: 0)
                editor.putInt(Preferences.KEY_NEW_USER_PROMO_ELIGIBLE, data.new_user_promo_eligible)

                val blackListString = data.blackListAPI?.joinToString(",") ?: ""
                editor.putString(Preferences.KEY_BLACKLIST_API, blackListString)

                val appLocaleBefore = Preferences.get(this@OTPConfirmScreen, Preferences.KEY_APP_LOCALE).ifEmpty {
                    Preferences.get(this@OTPConfirmScreen, Preferences.KEY_LANGUAGE).ifEmpty {
                        LocaleHelper.getLanguage(MyApplication.getInstance()) ?: "en"
                    }
                }
                if (!data.locale.isNullOrEmpty()) {
                    editor.putString("KEY_USER_PROFILE_LOCALE", data.locale)
                }
                editor.putString(Preferences.KEY_APP_LOCALE, appLocaleBefore)
                editor.putString(Preferences.KEY_LANGUAGE, appLocaleBefore)

                android.util.Log.d(
                    "LOCALE_FLOW",
                    "event=login_response_received\n" +
                    "api_locale=${data.locale ?: "null"}\n" +
                    "app_locale_before=$appLocaleBefore\n" +
                    "api_locale_ignored_for_ui=true\n" +
                    "app_locale_after=$appLocaleBefore"
                )

                val mapPrioritiesJson = if (data.mapPriority != null) {
                    gson.toJson(data.mapPriority)
                } else ""
                editor.putString(Preferences.KEY_MAP_SEQUANCE, mapPrioritiesJson)

                if (data.APP_TEXT != null) {
                    editor.putString(Preferences.KEY_SESSION_TEXT, gson.toJson(data.APP_TEXT?.session_text))
                    editor.putString(Preferences.KEY_MORE_OFFER, gson.toJson(data.APP_TEXT?.more_offer))
                } else {
                    editor.putString(Preferences.KEY_MORE_OFFER, "")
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
                editor.putString(Preferences.KEY_PROMO_SETTING, promoToSave)

                // Chasing promotion tiers
                editor.putString(
                    Preferences.KEY_CHASING_PROMOTION,
                    if (!data.chasingPromotion.isNullOrEmpty()) gson.toJson(data.chasingPromotion) else ""
                )

                val reverseJson = if (data.reverseApiPriority != null) {
                    gson.toJson(data.reverseApiPriority)
                } else ""
                editor.putString(Preferences.KEY_Reverse_SEQUANCE, reverseJson)

                val searchJson = if (data.searchPriority != null) {
                    gson.toJson(data.searchPriority)
                } else ""
                editor.putString(Preferences.KEY_SEARCH_SEQUANCE, searchJson)

                // --- User-specific data (previously in saveExistingUserPreferencesBatched) ---
                val emailVerify = data.emailVerificationStatus?.toString() ?: ""
                val userImage = data.userImage ?: ""

                editor.putString(Constants.Is_login, "1")
                editor.putBoolean(Preferences.KEY_IS_SOCKET, data.is_socket ?: false)
                editor.putString(Preferences.KEY_INVITE_MESSAGE, data.invite_message)
                editor.putString(Preferences.USER_IMAGE, userImage)
                editor.putString(Preferences.USER_NAME, data.userName)
                editor.putString(Preferences.USER_EMAIL, data.userEmail)
                editor.putString(Preferences.ACCESS_TOKEN, data.accessToken)
                editor.putString(Preferences.USER_PHONE, data.phoneNo)
                val ratingString = "%.1f".format(java.util.Locale.US, data.rating ?: 0.0)
                editor.putString(Preferences.USER_RATING, ratingString)
                editor.putString(Preferences.EmailVerify, emailVerify)
                editor.putString(Preferences.LOGIN_RESPONSE, gson.toJson(response))
                editor.putInt(Preferences.MIN_RECHARGE, data.min_recharge_amount)

                if (data.popupData != null) {
                    editor.putString(Preferences.POPUP_URL, data.popupData?.popupUrl)
                    editor.putString(Preferences.GOTO_URL, data.popupData?.gotoUrl ?: "")
                } else {
                    editor.putString(Preferences.GOTO_URL, "")
                    editor.putString(Preferences.POPUP_URL, "")
                }
                
                val inAppPopupData = data.inAppPopupData
                if (inAppPopupData != null) {
                    val newSize = inAppPopupData.popupData?.size ?: 0
                    val rawPrevious = Preferences.get(this@OTPConfirmScreen, Preferences.KEY_INAPP_POPUP_DATA)
                    val previousSize = try {
                        val prevObj = gson.fromJson(rawPrevious, com.inride.client.domain.models.verifyOTP.InAppPopupData::class.java)
                        prevObj?.popupData?.size ?: 0
                    } catch (e: Exception) { 0 }

                    if (newSize > previousSize) {
                        editor.putString("KEY_VIEWED_STORY_COUNT", "0")
                    }
                    editor.putString(Preferences.KEY_INAPP_POPUP_DATA, gson.toJson(inAppPopupData))
                } else {
                    editor.putString(Preferences.KEY_INAPP_POPUP_DATA, "")
                }
                
                editor.putString(Preferences.LAST_RIDE_DATA, "")

                // apply() is non-blocking: all values are available in-memory immediately
                // (same process), so HomeActivity reads the fresh token without waiting
                // for the disk flush that commit() forces synchronously.
                editor.apply()
                com.inride.client.presentation.home.helper.ChasingPromotionManager.refresh(this@OTPConfirmScreen)

                // Cache values needed on Main thread
                val userid = data.userId
                val domain = data.sip_server

                // Pre-serialize engagement data on IO thread
                val navigationInfo = prepareNavigationInfo(data, gson)



                withContext(Dispatchers.Main) {
                    // Locale is already saved to SharedPreferences via apply() above.
                    // HomeActivity.attachBaseContext → LocaleHelper.onAttach() applies it
                    // automatically with zero Main-thread cost — no need to call ChangeLang() here.
                    navigateByInfo(response, data, navigationInfo, gson)
                }

            } catch (e: Exception) {
                logger.e("Error processing OTP response", e)
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(isLoading = false)
                    showSomethingWentWrongDialog()
                }
            }
        }
    }

    /**
     * Pre-computes navigation data on IO thread to minimize Main thread work.
     */
    private fun prepareNavigationInfo(data: Datum, gson: Gson): NavigationInfo {
        val userStatus = data.userCurrentStatus

        return when {
            userStatus != null && userStatus.flag == 132 -> {
                val lastEngagement = userStatus.lastEngagementInfo?.firstOrNull()
                if (lastEngagement != null) {
                    val engagementJson = gson.toJson(lastEngagement)
                    val isActiveRide =
                        EngagementStatus.ACCEPTED.getOrdinal() == lastEngagement.status ||
                        EngagementStatus.STARTED.getOrdinal() == lastEngagement.status ||
                        EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagement.status ||
                        EngagementStatus.ARRIVED.getOrdinal() == lastEngagement.status

                    if (isActiveRide) {
                        NavigationInfo.ActiveRide(engagementJson)
                    } else {
                        NavigationInfo.Home(data.userId?.toString() ?: "")
                    }
                } else {
                    NavigationInfo.Home(data.userId?.toString() ?: "")
                }
            }

            userStatus != null && userStatus.flag == 134 -> {
                val lastRideJson = gson.toJson(userStatus.lastRide)
                NavigationInfo.Rating(lastRideJson)
            }

            else -> NavigationInfo.Home(data.userId?.toString() ?: "")
        }
    }

    /**
     * Lightweight sealed class for navigation decisions (computed on IO).
     */
    private sealed class NavigationInfo {
        data class ActiveRide(val engagementJson: String) : NavigationInfo()
        data class Rating(val lastRideJson: String) : NavigationInfo()
        data class Home(val userId: String) : NavigationInfo()
    }

    private fun handleEncryption(response: VerifyOTPResponse, gson: Gson) {
        val encryptedData = response.encryptedData
        if (encryptedData.isNullOrEmpty()) return

        try {
            val encryptionUrls = Preferences.get(this, Preferences.ENCRYPTION_URLS) ?: ""
            // Only attempt decryption if the URL is flagged for encryption OR if data is missing but encryptedData exists
            if (encryptionUrls.contains("verify_otp") || response.data == null) {
                val decryptedData = EncryptionUtils.decrypt(encryptedData)
                if (!decryptedData.isNullOrEmpty()) {
                    val mDataResponse = gson.fromJson(decryptedData, Datum::class.java)
                    if (mDataResponse != null) {
                        response.data = mDataResponse
                    }
                }
            }
        } catch (e: Exception) {
            logger.e("handleEncryption failed", e)
        }
    }

 
    private fun navigateByInfo(
        _response: VerifyOTPResponse,
        data: Datum,
        navInfo: NavigationInfo,
        _gson: Gson
    ) {
        // CASE 1: New user → SignupNameActivity
        val isNewUser = data.is_new_user
        if (isNewUser != null && isNewUser) {
            val intent = Intent(this, SignupNameActivity::class.java).apply {
                putExtra("phoneNumber", data.phoneNo)
                putExtra("countryCode", "${data.countryCode}")
            }
            startActivity(intent)
            finish()

            val bundle = Bundle().apply {
                putString("screen", "Registration Screen")
                putString("event", "Registration Click")
            }
            analytics.logEvent("Customer_registration_step1", bundle)
            return
        }

        // CASE 2: Existing user — navigate based on pre-computed info
        when (navInfo) {
            is NavigationInfo.ActiveRide -> {
                Preferences.saveSync(this, Preferences.LAST_ENGAGEMENT_DATA, navInfo.engagementJson)
                val intent = Intent(this, HomeActivity::class.java).apply {
                    putExtra("RestoreActiveRide", true)
                }
                startActivity(intent)
                finishAffinity()
            }

            is NavigationInfo.Rating -> {
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                Preferences.save(this, Preferences.LAST_RIDE_DATA, navInfo.lastRideJson)

                startActivity(Intent(this, RatingScreenActivity::class.java))
                finishAffinity()
            }

            is NavigationInfo.Home -> {
                logLoginAnalytics(navInfo.userId)
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                navigateToHome()
            }
        }
    }

    private fun logLoginAnalytics(userId: String) {
        val bundle = Bundle().apply {
            putString("driverId", userId)
            putString("screen", "Login Screen")
            putString("event", "Login Click")
            putString("status", "Successful Login")
        }
        analytics.logEvent("Customer_login", bundle)
    }

    @Suppress("DEPRECATION")
    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finishAffinity()
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    /**
     * Replaces BaseActivity.somethingWentWrongDialog() since we now extend ComponentActivity.
     */
    private fun showSomethingWentWrongDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle(getString(R.string.something_went_wrong))
            .setMessage(getString(R.string.please_check_your_internet_connection_and_try_again))
            .setPositiveButton("Close") { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    /**
     * Mirrors old BaseActivity.ChangeLang() for locale setup after login.
     */
    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val languageToLoad = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: return
        val locale = java.util.Locale(languageToLoad)
        java.util.Locale.setDefault(locale)
        val config = android.content.res.Configuration()
        config.locale = locale
        @Suppress("DEPRECATION")
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    /**
     * Called by PinEditTextLayout when user starts typing again after an error.
     * Clears error state in Compose UI.
     */
    fun setErrorRemove() {
        uiState = uiState.copy(isError = false, errorMessage = "")
    }

    /**
     * Formats a phone number into (XXX) XXX-XXX pattern.
     * E.g. "512346789" → "(512) 346-789"
     */
    private fun formatPhoneNumber(phone: String): String {
        val digits = phone.replace(Regex("[^0-9]"), "")
        return when {
            digits.length >= 9 -> "(${digits.substring(0, 3)}) ${digits.substring(3, 6)}-${digits.substring(6)}"
            digits.length >= 6 -> "(${digits.substring(0, 3)}) ${digits.substring(3)}"
            digits.length >= 3 -> "(${digits.substring(0, 3)}) ${digits.substring(3)}"
            else -> digits
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
