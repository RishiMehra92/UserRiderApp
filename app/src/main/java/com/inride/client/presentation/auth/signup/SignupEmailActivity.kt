package com.inride.client.presentation.auth.signup

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.text.TextUtils
import com.inride.client.core.util.AppLogger
import android.util.Patterns
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.verifyOTP.Datum
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.R
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants

import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import com.inride.client.presentation.auth.signup.ui.SignupEmailScreen
import com.inride.client.presentation.auth.signup.ui.SignupEmailUiState
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class SignupEmailActivity : BaseComposeActivity() {

    private val viewModel: SignupEmailViewModel by viewModels()
    override val logger = AppLogger.create<SignupEmailActivity>()
    private lateinit var analytics: FirebaseAnalytics
    private var fullname = ""
    private var name = ""
    private var gender = ""
    private var phoneNumber = ""
    private var countryCode = ""

    // ── Compose State ────────────────────────────────────────
    private var uiState by mutableStateOf(SignupEmailUiState())

    companion object {
        private const val TAG = "SignupEmailNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        fullname = intent?.getStringExtra("fullname") ?: ""
        name = intent?.getStringExtra("fullname") ?: ""
        gender = intent?.getStringExtra("gender") ?: ""
        phoneNumber = intent?.getStringExtra("phoneNumber") ?: ""
        countryCode = intent?.getStringExtra("countryCode") ?: ""

        analytics = FirebaseAnalytics.getInstance(this)

        initState()
        fetchFirebaseToken()
        observeSignupState()
        observeLoginAccessTokenState()

        setThemedContent {
                SignupEmailScreen(
                    uiState = uiState,
                    onBackClick = { onBackPressedDispatcher.onBackPressed() },
                    onEmailChange = { onEmailChanged(it) },
                    onClearEmail = {
                        uiState = uiState.copy(email = "", isEmailError = false, emailErrorMessage = "")
                    },
                    onReferralChange = { onReferralChanged(it) },
                    onClearReferral = {
                        uiState = uiState.copy(referralCode = "", isReferralError = false, referralErrorMessage = "")
                    },
                    onContinueClick = { onContinueClicked() }
                )
            }
    }

    // ─────────────────────────────────────────────────────────
    // STATE INITIALIZATION
    // ─────────────────────────────────────────────────────────

    private fun initState() {
        // Pre-fill email from Google sign-in data (if available)
        val googleEmail = Preferences.get(this, ChooseLoginActivity.PREF_GOOGLE_EMAIL).orEmpty()
        if (googleEmail.isNotEmpty()) {
            // Clear Google data from preferences after use (one-time pre-fill)
            Preferences.save(this, ChooseLoginActivity.PREF_GOOGLE_NAME, "")
            Preferences.save(this, ChooseLoginActivity.PREF_GOOGLE_EMAIL, "")
        }
        uiState = uiState.copy(email = googleEmail)
    }

    // ─────────────────────────────────────────────────────────
    // INPUT HANDLING
    // ─────────────────────────────────────────────────────────

    private fun onEmailChanged(newValue: String) {
        val trimmed = if (newValue.length > 50) newValue.take(50) else newValue
        uiState = uiState.copy(
            email = trimmed,
            isEmailError = false,
            emailErrorMessage = ""
        )
    }

    private fun onReferralChanged(newValue: String) {
        uiState = uiState.copy(
            referralCode = newValue,
            isReferralError = false,
            referralErrorMessage = ""
        )
    }

    // ─────────────────────────────────────────────────────────
    // CONTINUE BUTTON
    // ─────────────────────────────────────────────────────────
    private fun isLocationEnabled(): Boolean {
        val locationManager = getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        return locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
               locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
    }

    @Suppress("DEPRECATION")
    private fun displayLocationSettingsRequest() {
        val googleApiClient = com.google.android.gms.common.api.GoogleApiClient.Builder(this)
            .addApi(com.google.android.gms.location.LocationServices.API).build()
        googleApiClient.connect()

        val locationRequest = com.google.android.gms.location.LocationRequest.create().apply {
            priority = com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 10000
            fastestInterval = 5000
        }

        val builder = com.google.android.gms.location.LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
            .setAlwaysShow(true)

        val result = com.google.android.gms.location.LocationServices.SettingsApi.checkLocationSettings(googleApiClient, builder.build())
        result.setResultCallback { settingsResult ->
            val status = settingsResult.status
            when (status.statusCode) {
                com.google.android.gms.location.LocationSettingsStatusCodes.SUCCESS -> {
                    logger.i("All location settings satisfied.")
                }
                com.google.android.gms.location.LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> {
                    try {
                        status.startResolutionForResult(this@SignupEmailActivity, 101)
                    } catch (e: android.content.IntentSender.SendIntentException) {
                        logger.i("PendingIntent unable to execute request.")
                    }
                }
                com.google.android.gms.location.LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> {
                    logger.i("Location settings inadequate, cannot be fixed here.")
                }
            }
        }
    }

    private fun onContinueClicked() {
        if (!isLocationEnabled()) {
            displayLocationSettingsRequest()
            return
        }
        try {
            val mailID = uiState.email.trim()
            val isMail = isValidEmail(mailID)

            when {
                TextUtils.isEmpty(mailID) -> {
                    uiState = uiState.copy(
                        isEmailError = true,
                        emailErrorMessage = "Incorrect email"
                    )
                }
                !isMail -> {
                    uiState = uiState.copy(
                        isEmailError = true,
                        emailErrorMessage = getString(R.string.please_enter_valid_email_id)
                    )
                }
                else -> {
                    callSignUp(name, mailID, uiState.referralCode.trim())
                }
            }

            Utils.hideSoftKeyboard(this, window.decorView)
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
                    Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, token)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    // SIGNUP API CALL VIA VIEWMODEL
    // ─────────────────────────────────────────────────────────

    private fun callSignUp(updatedName: String, updatedEmail: String, referralCode: String) {
        if (!MyApplication.getInstance().isOnline()) {
            Toast.makeText(this, getString(R.string.please_check_your_internet_connection_and_try_again), Toast.LENGTH_SHORT).show()
            return
        }

        uiState = uiState.copy(isLoading = true)
        viewModel.signUp(this, updatedName, updatedEmail, referralCode, gender, phoneNumber, countryCode)
    }

    private fun observeSignupState() {
        viewModel.signupState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                    logger.d("Signing up...")
                }

                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    handleSignupResponse(result.data)
                }

                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    showSomethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    // SIGNUP RESPONSE HANDLING
    // ─────────────────────────────────────────────────────────

    private fun handleSignupResponse(response: VerifyOTPResponse) {
        val gson = Gson()
        val successResponse = gson.toJson(response)
        logger.i("successResponse - $successResponse")

        try {
            when {
                ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.flag -> {
                    handleSignupSuccess(response, gson)
                }

                ApiResponseFlags.ACTION_FAILED_EMAIL.getOrdinal() == response.flag -> {
                    uiState = uiState.copy(
                        isEmailError = true,
                        emailErrorMessage = response.message ?: ""
                    )
                }

                ApiResponseFlags.REFERREL_INVALID.getOrdinal() == response.flag -> {
                    uiState = uiState.copy(
                        isReferralError = true,
                        referralErrorMessage = response.message ?: ""
                    )
                }

                ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() == response.flag -> {
                    showSomethingWentWrongDialog()
                }

                else -> {
                    showSomethingWentWrongDialog()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleSignupSuccess(response: VerifyOTPResponse, gson: Gson) {
        // Handle encryption
        val encryptionUrls = Preferences.get(this, Preferences.ENCRYPTION_URLS).orEmpty()
        if (encryptionUrls.contains("update_user_profile")) {
            val decryptedData = EncryptionUtils.decrypt(response.encryptedData ?: "")
            val mDataResponse = gson.fromJson(decryptedData, Datum::class.java)
            response.data = mDataResponse
        }

        val data = response.data ?: return

        // Session timer
        if (data.session_timer != null) {
            Preferences.save(this, Preferences.SESSION_TIMER, "${data.session_timer}")
        }

        // Map priority
        if (data.mapPriority != null) {
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, gson.toJson(data.mapPriority))
        } else {
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, "")
        }

        // APP_TEXT
        if (data.APP_TEXT != null) {
            Preferences.save(this, Preferences.KEY_SESSION_TEXT, gson.toJson(data.APP_TEXT?.session_text))
            Preferences.save(this, Preferences.KEY_MORE_OFFER, gson.toJson(data.APP_TEXT?.more_offer))
        } else {
            Preferences.save(this, Preferences.KEY_MORE_OFFER, "")
        }

        // Promo code setting
        if (data.promo_code_setting != null) {
            Preferences.save(this, Preferences.KEY_PROMO_SETTING, gson.toJson(data.promo_code_setting))
        } else {
            Preferences.save(this, Preferences.KEY_PROMO_SETTING, "")
        }
        // Chasing promotion tiers
        Preferences.save(
            this, Preferences.KEY_CHASING_PROMOTION,
            if (!data.chasingPromotion.isNullOrEmpty()) gson.toJson(data.chasingPromotion) else ""
        )
        com.inride.client.presentation.home.helper.ChasingPromotionManager.refresh(this)

        // Promo eligibility gate — required by PromoHelper.refreshBanners().
        // new_user_promo_eligible == 1 → new user, show promo strip.
        // Without this save the pref defaults to 0 and refreshBanners() hides
        // the strip for ALL new signups via the early-return guard.
        Preferences.saveInt(this, Preferences.KEY_NEW_USER_PROMO_ELIGIBLE, data.new_user_promo_eligible)

        // Wallet balance + currency — used by refreshBanners() to check outstanding
        // balance and by the currency display throughout the app.
        Preferences.save(this, Preferences.WALLET_BALANCE, data.money_in_wallet?.toString() ?: "0")
        Preferences.save(this, Preferences.CURRENCY, data.currency ?: "")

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

        // Google key, hourly ride, wallet, pay tab, payout, etc.
        Preferences.save(this, Preferences.KEY_GOOGLE_MAP_KEY, data.googleKey ?: "")
        Preferences.saveInt(this, Preferences.KEY_IS_HOURLY_RIDE, data.is_houry_ride_enabled ?: 0)
        Preferences.saveInt(this, Preferences.KEY_IS_WALLET_ENABLE, data.is_wallet_enabled ?: 0)
        Preferences.save(this, Preferences.KEY_PAY_TAB, data.pay_tab ?: "")
        Preferences.save(this, Preferences.KEY_PAYOUT_NOTE, data.payout_note ?: "")
        Preferences.save(this, Preferences.KEY_PAYOUT_ERROR, data.payout_error_message ?: "")
        Preferences.saveInt(this, Preferences.KEY_PAYOUT_MIN_AMT, data.min_payout_amount ?: 0)
        Preferences.save(this, Preferences.KEY_PAYOUT_ERROR_LOW_WALLET, data.payout_error_message_low_wallet ?: "")
        Preferences.save(this, Preferences.KEY_CUSTOMER_LOCATION_TIMER, data.update_customer_ride_location_timer ?: "")

        Preferences.saveInt(this, Preferences.IS_NEW_PROMO, data.is_new_promo ?: 0)

        // Blacklist API
        val blackListString = data.blackListAPI?.joinToString(",") ?: ""
        Preferences.save(this, Preferences.KEY_BLACKLIST_API, blackListString)

        Utils.hideKeyboard(this)

        // User data
        val emailVerify = data.emailVerificationStatus?.toString() ?: ""
        val userImage = data.userImage ?: ""

        Preferences.save(this, Constants.Is_login, "1")
        Preferences.save(this, Preferences.KEY_INVITE_MESSAGE, data.invite_message ?: "")
        Preferences.saveBool(this, Preferences.KEY_IS_SOCKET, data.is_socket ?: false)
        Preferences.save(this, Preferences.USER_IMAGE, userImage)
        Preferences.save(this, Preferences.USER_NAME, data.userName ?: "")
        Preferences.save(this, Preferences.USER_EMAIL, data.userEmail ?: "")
        Preferences.save(this, Preferences.ACCESS_TOKEN, data.accessToken ?: "")
        Preferences.save(this, Preferences.USER_PHONE, data.phoneNo ?: "")
        val ratingString = "%.1f".format(java.util.Locale.US, data.rating ?: 0.0)
        Preferences.save(this, Preferences.USER_RATING, ratingString)
        Preferences.save(this, Preferences.EmailVerify, emailVerify)
        Preferences.save(this, Preferences.KEY_USER_ID, data.userId ?: "")

        val json = gson.toJson(response)
        Preferences.save(this, Preferences.LOGIN_RESPONSE, json)

        // Popup data
        val popupData = data.popupData
        if (popupData != null) {
            Preferences.save(this, Preferences.POPUP_URL, popupData.popupUrl ?: "")
            Preferences.save(this, Preferences.GOTO_URL, popupData.gotoUrl ?: "")
        } else {
            Preferences.save(this, Preferences.GOTO_URL, "")
            Preferences.save(this, Preferences.POPUP_URL, "")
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
            Preferences.save(this, Preferences.KEY_INAPP_POPUP_DATA, gson.toJson(inAppPopupData))
        } else {
            Preferences.save(this, Preferences.KEY_INAPP_POPUP_DATA, "")
        }

        // Navigate based on user status
        val isNewUser = data.is_new_user
        if (isNewUser != null && isNewUser) {
            val intent = Intent(this, SignupNameActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            // Firebase analytics: final signup
            val bundle = Bundle().apply {
                putString("screen", "SignupEmail Screen")
                putString("event", "Final Signup Click")
            }
            analytics.logEvent("Customer_registration_step_final", bundle)

            handleReferralNavigation(data, gson)
        }
    }

    private fun handleReferralNavigation(data: Datum, gson: Gson) {
        try {
            val dataResponse = gson.toJson(data)
            val jObj = JSONObject(dataResponse)

            if (jObj.has("referral_code_used")) {
                val referralCode = data.referral_code_used ?: ""
                var referralTitle = ""
                var referralDescription = ""

                if (jObj.has("referral")) {
                    referralTitle = data.referral?.title ?: ""
                    referralDescription = data.referral?.description ?: ""
                }

                if (referralCode.isNotEmpty()) {
                    val intent = Intent(this, HomeActivity::class.java).apply {
                        putExtra("isFromSignup", true)
                        putExtra("referralCode", referralCode)
                        putExtra("referralTitle", referralTitle)
                        putExtra("referralDescription", referralDescription)
                    }
                    startActivity(intent)
                    finishAffinity()
                } else {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finishAffinity()
                }
            } else {
                startActivity(Intent(this, HomeActivity::class.java))
                finishAffinity()
            }
        } catch (e: Exception) {
            startActivity(Intent(this, HomeActivity::class.java))
            finishAffinity()
        }
    }

    // ─────────────────────────────────────────────────────────
    // LOGIN ACCESS TOKEN
    // ─────────────────────────────────────────────────────────

    private fun observeLoginAccessTokenState() {
        viewModel.loginAccessTokenState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    logger.d("Logging in with access token...")
                }

                is BaseResult.Success -> {
                    handleLoginAccessTokenResponse(result.data)
                }

                is BaseResult.Error -> {
                    navigateToChooseLogin()
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun handleLoginAccessTokenResponse(response: VerifyOTPResponse) {
        when {
            ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.flag -> {
                handleLoginAccessTokenSuccess(response)
            }

            ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() == response.flag -> {
                showSomethingWentWrongDialog()
            }

            else -> {
                navigateToChooseLogin()
            }
        }
    }

    private fun handleLoginAccessTokenSuccess(response: VerifyOTPResponse) {
        val data = response.data ?: return
        val gson = Gson()

        val emailVerify = data.emailVerificationStatus?.toString() ?: ""
        val userImage = data.userImage ?: ""

        Preferences.save(this, Constants.Is_login, "1")
        Preferences.save(this, Preferences.KEY_INVITE_MESSAGE, data.invite_message ?: "")
        Preferences.saveBool(this, Preferences.KEY_IS_SOCKET, data.is_socket ?: false)
        Preferences.save(this, Preferences.USER_IMAGE, userImage)
        Preferences.save(this, Preferences.USER_NAME, data.userName ?: "")
        Preferences.save(this, Preferences.USER_EMAIL, data.userEmail ?: "")
        Preferences.save(this, Preferences.ACCESS_TOKEN, data.accessToken ?: "")
        Preferences.save(this, Preferences.USER_PHONE, data.phoneNo ?: "")
        val ratingString2 = "%.1f".format(java.util.Locale.US, data.rating ?: 0.0)
        Preferences.save(this, Preferences.USER_RATING, ratingString2)
        Preferences.save(this, Preferences.EmailVerify, emailVerify)
        Preferences.save(this, Preferences.KEY_USER_ID, data.userId ?: "")

        Preferences.saveInt(this, Preferences.IS_NEW_PROMO, data.is_new_promo ?: 0)

        // Language
        val appLocaleBefore = Preferences.get(this, Preferences.KEY_APP_LOCALE).ifEmpty {
            Preferences.get(this, Preferences.KEY_LANGUAGE).ifEmpty {
                LocaleHelper.getLanguage(MyApplication.getInstance()) ?: "en"
            }
        }
        val apiLocale = data.locale
        if (!apiLocale.isNullOrEmpty()) {
            Preferences.save(this, "KEY_USER_PROFILE_LOCALE", apiLocale)
        }
        Preferences.save(this, Preferences.KEY_APP_LOCALE, appLocaleBefore)
        Preferences.save(this, Preferences.KEY_LANGUAGE, appLocaleBefore)

        android.util.Log.d(
            "LOCALE_FLOW",
            "event=login_response_received\n" +
            "api_locale=${apiLocale ?: "null"}\n" +
            "app_locale_before=$appLocaleBefore\n" +
            "api_locale_ignored_for_ui=true\n" +
            "app_locale_after=$appLocaleBefore"
        )

        ChangeLang()

        val json = gson.toJson(response)
        Preferences.save(this, Preferences.LOGIN_RESPONSE, json)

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
            Preferences.save(this, Preferences.KEY_INAPP_POPUP_DATA, gson.toJson(inAppPopupData))
        } else {
            Preferences.save(this, Preferences.KEY_INAPP_POPUP_DATA, "")
        }

        val isNewUser = data.is_new_user
        if (isNewUser != null && isNewUser) {
            Utils.hideKeyboard(this)
            startActivity(Intent(this, SignupNameActivity::class.java))
            finish()
        } else {
            startActivity(Intent(this, HomeActivity::class.java))
            finishAffinity()
        }
    }

    private fun navigateToChooseLogin() {
        val intent = Intent(this, ChooseLoginActivity::class.java).apply {
            putExtra("no_anim", "yes")
        }
        startActivity(intent)
        finish()
    }

    // ─────────────────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────────────────

    private fun isValidEmail(target: CharSequence): Boolean {
        return !TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches()
    }

    private fun showSomethingWentWrongDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle(getString(R.string.something_went_wrong))
            .setMessage(getString(R.string.please_check_your_internet_connection_and_try_again))
            .setPositiveButton("Close") { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val languageToLoad = Preferences.get(this, Preferences.KEY_APP_LOCALE).ifEmpty {
            Preferences.get(this, Preferences.KEY_LANGUAGE)
        }.ifEmpty { "en" }
        val locale = java.util.Locale(languageToLoad)
        java.util.Locale.setDefault(locale)
        val config = android.content.res.Configuration()
        config.locale = locale
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }
}
