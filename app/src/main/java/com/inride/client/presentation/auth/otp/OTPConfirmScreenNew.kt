package com.inride.client.presentation.auth.otp

import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.airbnb.lottie.LottieAnimationView
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.inride.client.LocaleHelper
import com.inride.client.Models.EngagementStatus
import com.inride.client.Models.verifyOTP.Datum
import com.inride.client.Models.verifyOTP.VerifyOTPResponse
import com.inride.client.R
import com.inride.client.Utils.EncryptionUtils
import com.inride.client.databinding.ActivityOtpconfirmScreenBinding
import com.inride.client.Utils.MyApplication
import com.inride.client.Utils.UniqueIMEIID
import com.inride.client.Utils.Utils
import com.inride.client.activity.ArrvingDriverActivity
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.HomeActivity
import com.inride.client.activity.Login.PinEditTextLayout
import com.inride.client.activity.RatingScreenActivity
import com.inride.client.presentation.auth.signup.SignupNameActivityNew
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import com.sip.app.EventManager
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of OTPConfirmScreen (MVVM + Hilt migration).
 * Replaces the old OTPConfirmScreen for migrated flow.
 * Old OTPConfirmScreen.java is NOT modified or deleted.
 *
 * Flow: LoginMobileActivityNew → OTPConfirmScreenNew
 */
@AndroidEntryPoint
class OTPConfirmScreenNew : BaseActivity() {

    private val viewModel: OTPConfirmViewModel by viewModels()
    private lateinit var binding: ActivityOtpconfirmScreenBinding
    private lateinit var pinEditTextLayout: PinEditTextLayout

    private lateinit var analytics: FirebaseAnalytics

    private var email = ""
    private var phoneOnly = ""
    private var mobNumber = ""
    private var countryCode = ""

    private val handler = Handler(Looper.getMainLooper())
    private var runnableRetryBlock: Runnable? = null
    private var secondsLeftForRetry = 30

    companion object {
        private const val TAG = "OTPConfirmNew"
    }

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { retrieveOTPFromSMS(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpconfirmScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        MyApplication.getInstance().setmActivity(this)
        analytics = FirebaseAnalytics.getInstance(this)

        // Extract intent extras
        email = intent?.getStringExtra("email") ?: ""
        phoneOnly = intent?.getStringExtra("phoneOnly") ?: ""
        mobNumber = intent?.getStringExtra("mobNumber") ?: ""
        if (intent?.hasExtra(Constants.KEY_COUNTRY_CODE) == true) {
            countryCode = intent.getStringExtra(Constants.KEY_COUNTRY_CODE) ?: ""
        }

        initViews()
        setupClickListeners()
        handleDeepLinkOtp()
        fetchFirebaseToken()
        observeResendOtpState()
        observeVerifyOtpState()

        binding.textViewCounter.text = "0:60"
        startOTPTimer()
    }

    // ─────────────────────────────────────────────────────────────
    // VIEW INITIALIZATION
    // ─────────────────────────────────────────────────────────────

    private fun initViews() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.enter_code)
        startTimerForRetry()
    }

    private fun setupClickListeners() {
        pinEditTextLayout = PinEditTextLayout(binding.otpLayout.llEditText, object : PinEditTextLayout.Callback {
            override fun onOTPComplete(otp: String, editText: EditText) {
                verifyClick(otp, editText)
            }
        })

        binding.otpLayout.tvEditPhoneNumber.setOnClickListener { finish() }
        binding.toolBar.rrBackView.setOnClickListener { finish() }

        binding.otpLayout.tvResendCode.setOnClickListener {
            try {
                resendOtp()
                startTimerForRetry()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DEEP LINK / SMS OTP HANDLING (mirrors old code)
    // ─────────────────────────────────────────────────────────────

    private fun handleDeepLinkOtp() {
        try {
            val data: Uri? = intent?.data
            val host = "app"

            if (data != null && data.host.equals(host, ignoreCase = true)) {
                val otp = data.getQueryParameter("otp")
                binding.otpLayout.textViewOtpNumber.text = "$countryCode  $mobNumber"
                if (!otp.isNullOrEmpty()) {
                    pinEditTextLayout.setOTPDirectly(otp)
                }
            } else {
                binding.otpLayout.textViewOtpNumber.text = "$countryCode  $mobNumber"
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
            setOTPToEditText(otp)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setOTPToEditText(otp: String) {
        if (Utils.checkIfOnlyDigits(otp) && otp.isNotEmpty()) {
            pinEditTextLayout.setOTPDirectly(otp)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FIREBASE TOKEN
    // ─────────────────────────────────────────────────────────────

    private fun fetchFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isComplete) {
                try {
                    val token = task.result
                    Log.e("AppConstants", "onComplete: new Token got: $token")
                    Preferences.save(this, Preferences.KEY_DEVICE_TOKEN, token)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // RETRY TIMER (mirrors old 30s countdown)
    // ─────────────────────────────────────────────────────────────

    private fun startTimerForRetry() {
        if (runnableRetryBlock == null) {
            runnableRetryBlock = object : Runnable {
                override fun run() {
                    if (secondsLeftForRetry > 0) {
                        val pad = if (secondsLeftForRetry > 9) "" else "0"
                        val padCall = if (secondsLeftForRetry > 9) "0:" else "0:0"
                        binding.otpLayout.tvResendCode.text = getString(R.string.resend_code_in, "$pad$secondsLeftForRetry")
                        binding.otpLayout.tvCallMe.text = getString(R.string.call_me_in, "$padCall$secondsLeftForRetry")
                        binding.otpLayout.tvResendCode.isEnabled = false
                        binding.otpLayout.tvCallMe.isEnabled = false
                        secondsLeftForRetry--
                        handler.postDelayed(this, 1000)
                    } else {
                        binding.otpLayout.tvResendCode.setText(R.string.send)
                        binding.otpLayout.tvCallMe.setText(R.string.call_me)
                        binding.otpLayout.tvResendCode.isEnabled = true
                        binding.otpLayout.tvCallMe.isEnabled = true
                        handler.removeCallbacks(this)
                    }
                }
            }
        }
        secondsLeftForRetry = 30
        handler.post(runnableRetryBlock!!)
    }

    // ─────────────────────────────────────────────────────────────
    // OTP TIMER (mirrors old startOTPTimer)
    // ─────────────────────────────────────────────────────────────

    private fun startOTPTimer() {
        setRlOTPTimerVisibility(View.GONE)
    }

    private fun setRlOTPTimerVisibility(visibility: Int) {
        if (visibility == View.GONE) {
            pinEditTextLayout.tapOnEditText()
            binding.rlOTPTimer.visibility = View.GONE
        } else {
            binding.rlOTPTimer.visibility = View.VISIBLE
        }
    }

    // ─────────────────────────────────────────────────────────────
    // VERIFY CLICK
    // ─────────────────────────────────────────────────────────────

    private fun verifyClick(otpCode: String, editTextOTP: EditText) {
        if (otpCode.isNotEmpty()) {
            callVerifyOtp(otpCode)
        } else {
            editTextOTP.requestFocus()
            editTextOTP.error = getString(R.string.otp_cant_be_empty)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // RESEND OTP VIA VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun resendOtp() {
        if (!MyApplication.getInstance().isOnline) return

        binding.otpLayout.pdLoading.visibility = View.VISIBLE
        val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        viewModel.resendLoginOtp(email, countryCode, lat, lng)
    }

    private fun observeResendOtpState() {
        viewModel.resendOtpState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Resending OTP...")
                }

                is BaseResult.Success -> {
                    binding.otpLayout.pdLoading.visibility = View.GONE
                    val response = result.data
                    if (ApiResponseFlags.ACTION_COMPLETE.getOrdinal() == response.flag) {
                        startOTPTimer()
                    } else {
                        Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show()
                    }
                }

                is BaseResult.Error -> {
                    binding.otpLayout.pdLoading.visibility = View.GONE
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // VERIFY OTP VIA VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun callVerifyOtp(otp: String) {
        if (!MyApplication.getInstance().isOnline) return

        binding.otpLayout.pdLoading.visibility = View.VISIBLE
        val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        val deviceToken = Preferences.get(this, Preferences.KEY_DEVICE_TOKEN) ?: ""
        val uniqueDeviceId = UniqueIMEIID.getUniqueIMEIId(this)

        viewModel.verifyOtp(email, countryCode, otp, deviceToken, uniqueDeviceId, lat, lng)
    }

    private fun observeVerifyOtpState() {
        viewModel.verifyOtpState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Verifying OTP...")
                }

                is BaseResult.Success -> {
                    handleVerifyOtpResponse(result.data)
                }

                is BaseResult.Error -> {
                    binding.otpLayout.pdLoading.visibility = View.GONE
                    somethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // VERIFY OTP RESPONSE HANDLING (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun handleVerifyOtpResponse(response: VerifyOTPResponse) {
        if (response.flag == null) {
            binding.otpLayout.pdLoading.visibility = View.GONE
            somethingWentWrongDialog()
            return
        }

        when {
            ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.flag -> {
                val gson = Gson()
                val successResponse = gson.toJson(response)
                Log.i("ResponseLogin - ", successResponse)
                Utils.hideKeyboard(this)

                // Handle encryption (mirrors old code)
                handleEncryption(response, gson)

                // Save all preferences from response data
                saveVerifyOtpPreferences(response, gson)
            }

            ApiResponseFlags.DELETE_ACCOUNT.getOrdinal() == response.flag -> {
                binding.otpLayout.tvError.text = response.message
                binding.otpLayout.tvError.visibility = View.VISIBLE
                pinEditTextLayout.setError()
                binding.otpLayout.pdLoading.visibility = View.GONE
            }

            ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() == response.flag -> {
                binding.otpLayout.tvError.text = response.message
                binding.otpLayout.tvError.visibility = View.VISIBLE
                pinEditTextLayout.setError()
                binding.otpLayout.pdLoading.visibility = View.GONE
            }

            else -> {
                binding.otpLayout.tvError.text = response.message
                binding.otpLayout.tvError.visibility = View.VISIBLE
                pinEditTextLayout.setError()
                binding.otpLayout.pdLoading.visibility = View.GONE
            }
        }
    }

    /**
     * Handles encrypted response decryption (mirrors old code exactly).
     */
    private fun handleEncryption(response: VerifyOTPResponse, gson: Gson) {
        val encryptionUrls = Preferences.get(this, Preferences.ENCRYPTION_URLS) ?: ""
        if (encryptionUrls.contains("verify_otp")) {
            val decryptedData = EncryptionUtils.decrypt(response.encryptedData)
            val mDataResponse = gson.fromJson(decryptedData, Datum::class.java)
            response.data = mDataResponse
        } else if (response.data == null) {
            val decryptedData = EncryptionUtils.decrypt(response.encryptedData)
            val mDataResponse = gson.fromJson(decryptedData, Datum::class.java)
            response.data = mDataResponse
        }
    }

    /**
     * Saves all preferences from verify OTP response and handles navigation.
     * Mirrors the old code exactly — all preference keys and values preserved.
     */
    private fun saveVerifyOtpPreferences(response: VerifyOTPResponse, gson: Gson) {
        val data = response.data ?: return

        // Session timer
        if (data.session_timer != null) {
            Preferences.save(this, Preferences.SESSION_TIMER, "${data.session_timer}")
        }

        // Hourly ride
        val isHourlyRideEnabled = data.is_houry_ride_enabled
        Preferences.saveInt(this, Preferences.KEY_IS_HOURLY_RIDE, isHourlyRideEnabled)

        // Wallet
        val isWalletEnabled = data.is_wallet_enabled
        Preferences.saveInt(this, Preferences.KEY_IS_WALLET_ENABLE, isWalletEnabled)
        if (isWalletEnabled == 0) {
            Preferences.save(this, Preferences.KEY_PAYMENT_PREFERENCE, "1")
        }

        // Pay tab
        val payTab = data.pay_tab
        Preferences.save(this, Preferences.KEY_PAY_TAB, payTab)

        // Google key
        val googleKey = data.googleKey
        Preferences.save(this, Preferences.KEY_GOOGLE_MAP_KEY, googleKey)

        // Payout
        Preferences.save(this, Preferences.KEY_PAYOUT_NOTE, data.payout_note)
        Preferences.save(this, Preferences.KEY_PAYOUT_ERROR, data.payout_error_message)
        Preferences.saveInt(this, Preferences.KEY_PAYOUT_MIN_AMT, data.min_payout_amount)
        Preferences.save(this, Preferences.KEY_PAYOUT_ERROR_LOW_WALLET, data.payout_error_message_low_wallet)

        // Customer location timer
        val updateCustomerRideLocationTimer = data.update_customer_ride_location_timer
        Preferences.save(this, Preferences.KEY_CUSTOMER_LOCATION_TIMER, updateCustomerRideLocationTimer)

        // SIP server
        Preferences.save(this, Preferences.KEY_SIP_SERVER, data.sip_server)

        // User ID
        Preferences.save(this, Preferences.KEY_USER_ID, data.userId)

        // New promo
        Preferences.saveInt(this, Preferences.IS_NEW_PROMO, data.is_new_promo)

        // SIP/EventManager initialization
        val userid = Preferences.get(this, Preferences.KEY_USER_ID)
        val domain = Preferences.get(this, Preferences.KEY_SIP_SERVER)
        MyApplication.getInstance().setmActivity(this)

        LocalBroadcastManager.getInstance(this).registerReceiver(
            MyApplication.getInstance().mMessageReceiver,
            IntentFilter(EventManager.BROADCAST_EVENT)
        )
        try {
            MyApplication.eventManager = EventManager(this, userid, userid, domain)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Blacklist API
        val blackListString = data.blackListAPI?.joinToString(",") ?: ""
        Preferences.save(this, Preferences.KEY_BLACKLIST_API, blackListString)

        // Locale / Language
        if (!data.locale.isNullOrEmpty()) {
            Preferences.save(this, Preferences.KEY_LANGUAGE, data.locale)
        } else {
            val currentDeviceLanguage = if (Preferences.get(this, Preferences.KEY_LANGUAGE).isNullOrEmpty()) {
                LocaleHelper.getLanguage(MyApplication.getInstance())
            } else {
                Preferences.get(this, Preferences.KEY_LANGUAGE)
            }
            Preferences.save(this, Preferences.KEY_LANGUAGE, currentDeviceLanguage)
        }

        ChangeLang()

        // Map priority
        if (data.mapPriority != null) {
            val mapPrioritiesJson = gson.toJson(ArrayList(data.mapPriority))
            Log.i("mapPrioritiesJson-", mapPrioritiesJson)
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, mapPrioritiesJson)
        } else {
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, "")
        }

        // APP_TEXT (session text, more offer)
        if (data.apP_TEXT != null) {
            val sessionText = data.apP_TEXT.session_text
            val mSessionText = gson.toJson(sessionText)
            Log.i("mSessionText-", mSessionText)
            Preferences.save(this, Preferences.KEY_SESSION_TEXT, mSessionText)

            val moreOffer = data.apP_TEXT.more_offer
            val mMoreOffer = gson.toJson(moreOffer)
            Log.i("mMoreOffer-", mMoreOffer)
            Preferences.save(this, Preferences.KEY_MORE_OFFER, mMoreOffer)
        } else {
            Preferences.save(this, Preferences.KEY_MORE_OFFER, "")
        }

        // Promo code setting
        if (data.promo_code_setting != null) {
            val mPromoSetting = gson.toJson(data.promo_code_setting)
            Log.i("mPromoSetting-", mPromoSetting)
            Preferences.save(this, Preferences.KEY_PROMO_SETTING, mPromoSetting)
        } else {
            Preferences.save(this, Preferences.KEY_PROMO_SETTING, "")
        }

        // Reverse API priority
        if (data.reverseApiPriority != null) {
            val reverse = gson.toJson(ArrayList(data.reverseApiPriority))
            Log.i("reversePrioritiesJson-", reverse)
            Preferences.save(this, Preferences.KEY_Reverse_SEQUANCE, reverse)
        } else {
            Preferences.save(this, Preferences.KEY_Reverse_SEQUANCE, "")
        }

        // Search priority
        if (data.searchPriority != null) {
            val searchPriority = gson.toJson(ArrayList(data.searchPriority))
            Log.i("searchPriority-", searchPriority)
            Preferences.save(this, Preferences.KEY_SEARCH_SEQUANCE, searchPriority)
        } else {
            Preferences.save(this, Preferences.KEY_SEARCH_SEQUANCE, "")
        }

        // Navigate based on user status
        navigateBasedOnUserStatus(response, data, gson)
    }

    // ─────────────────────────────────────────────────────────────
    // NAVIGATION ROUTING (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun navigateBasedOnUserStatus(
        response: VerifyOTPResponse,
        data: Datum,
        gson: Gson
    ) {
        // CASE 1: New user → SignupNameActivityNew
        if (data.is_new_user != null && data.is_new_user) {
            val intent = Intent(this, SignupNameActivityNew::class.java).apply {
                putExtra("phoneNumber", data.phoneNo)
                putExtra("countryCode", "${data.countryCode}")
            }
            startActivity(intent)
            finish()

            // Firebase analytics: registration
            val bundle = Bundle().apply {
                putString("screen", "Registration Screen")
                putString("event", "Registration Click")
            }
            analytics.logEvent("Customer_registration_step1", bundle)
            return
        }

        // CASE 2: Existing user — save user preferences
        saveExistingUserPreferences(response, data, gson)

        // Engagement status routing
        when {
            // Flag 132: Active engagement
            data.userCurrentStatus != null && data.userCurrentStatus.flag == 132 -> {
                val lastEngagementInfo = data.userCurrentStatus.lastEngagementInfo[0]
                val mLastEngagementData = gson.toJson(lastEngagementInfo)

                val isActiveRide =
                    EngagementStatus.ACCEPTED.ordinal == lastEngagementInfo.status ||
                    EngagementStatus.STARTED.ordinal == lastEngagementInfo.status ||
                    EngagementStatus.RIDE_ON_RIDE.ordinal == lastEngagementInfo.status ||
                    EngagementStatus.ARRIVED.ordinal == lastEngagementInfo.status

                if (isActiveRide) {
                    Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagementData)
                    startActivity(Intent(this, ArrvingDriverActivity::class.java))
                    finishAffinity()
                } else {
                    logLoginAnalytics(data.userId?.toString() ?: "")
                    Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                    navigateToHomeWithDelay()
                }
            }

            // Flag 134: Rating pending
            data.userCurrentStatus != null && data.userCurrentStatus.flag == 134 -> {
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                val lastRide = data.userCurrentStatus.lastRide
                val mLastRideData = gson.toJson(lastRide)
                Preferences.save(this, Preferences.LAST_RIDE_DATA, mLastRideData)

                startActivity(Intent(this, RatingScreenActivity::class.java))
                finishAffinity()
            }

            // Default: Go to home
            else -> {
                logLoginAnalytics(data.userId?.toString() ?: "")
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                navigateToHomeWithDelay()
            }
        }
    }

    /**
     * Saves existing (non-new) user preferences from verify OTP response.
     * Mirrors the old code exactly.
     */
    private fun saveExistingUserPreferences(
        response: VerifyOTPResponse,
        data: Datum,
        gson: Gson
    ) {
        val emailVerify = data.emailVerificationStatus?.toString() ?: ""
        val userImage = data.userImage ?: ""
        val userName = data.userName
        val userEmail = data.userEmail
        val accessToken = data.accessToken
        val userPhone = data.phoneNo

        Preferences.save(this, Constants.Is_login, "1")
        Preferences.saveBool(this, Preferences.KEY_IS_SOCKET, data.is_socket)
        Preferences.save(this, Preferences.KEY_INVITE_MESSAGE, data.invite_message)
        Preferences.save(this, Preferences.USER_IMAGE, userImage)
        Preferences.save(this, Preferences.USER_NAME, userName)
        Preferences.save(this, Preferences.USER_EMAIL, userEmail)
        Preferences.save(this, Preferences.ACCESS_TOKEN, accessToken)
        Preferences.save(this, Preferences.USER_PHONE, userPhone)
        Preferences.save(this, Preferences.EmailVerify, emailVerify)
        Preferences.save(this, Preferences.USER_IMAGE, userImage)
        Preferences.save(this, Preferences.KEY_USER_ID, data.userId)

        val json = gson.toJson(response)
        Preferences.save(this, Preferences.LOGIN_RESPONSE, json)

        // Popup data
        if (data.popupData != null) {
            Preferences.save(this, Preferences.POPUP_URL, data.popupData.popupUrl)
            if (data.popupData.gotoUrl != null) {
                Preferences.save(this, Preferences.GOTO_URL, data.popupData.gotoUrl)
            } else {
                Preferences.save(this, Preferences.GOTO_URL, "")
            }
        } else {
            Preferences.save(this, Preferences.GOTO_URL, "")
            Preferences.save(this, Preferences.POPUP_URL, "")
        }

        Preferences.save(this, Preferences.LAST_RIDE_DATA, "")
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

    private fun navigateToHomeWithDelay() {
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finishAffinity()
            overridePendingTransition(R.anim.left_in, R.anim.left_out)
        }, 1000)
    }

    // ─────────────────────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────────────────────

    fun setErrorRemove() {
        binding.otpLayout.tvError.visibility = View.GONE
    }
}
