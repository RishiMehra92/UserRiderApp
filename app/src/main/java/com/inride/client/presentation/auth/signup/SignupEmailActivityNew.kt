package com.inride.client.presentation.auth.signup

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.inride.client.LocaleHelper
import com.inride.client.Models.verifyOTP.Datum
import com.inride.client.Models.verifyOTP.VerifyOTPResponse
import com.inride.client.R
import com.inride.client.Utils.EncryptionUtils
import com.inride.client.databinding.LayoutSignupEmailBinding
import com.inride.client.Utils.MyApplication
import com.inride.client.Utils.Utils
import com.inride.client.activity.BaseActivity
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.activity.HomeActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.mydialog.DialogPopup
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import com.sip.app.EventManager
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject

/**
 * NEW Kotlin version of SignupEmailActivity (MVVM + Hilt migration).
 * Replaces the old SignupEmailActivity for migrated flow.
 * Old SignupEmailActivity.java is NOT modified or deleted.
 *
 * Two API calls:
 * 1. callSignUpApi (update_user_profile) — main signup
 * 2. callApiLoginAccessToken (login_using_access_token) — post-signup login
 *
 * Flow: SignupNameActivityNew → SignupEmailActivityNew → HomeActivity
 */
@AndroidEntryPoint
class SignupEmailActivityNew : BaseActivity() {

    private val viewModel: SignupEmailViewModel by viewModels()
    private lateinit var binding: LayoutSignupEmailBinding
    private lateinit var analytics: FirebaseAnalytics

    private var fullname = ""
    private var name = ""
    private var gender = ""
    private var phoneNumber = ""
    private var countryCode = ""

    companion object {
        private const val TAG = "SignupEmailNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LayoutSignupEmailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fullname = intent?.getStringExtra("fullname") ?: ""
        name = intent?.getStringExtra("fullname") ?: ""
        gender = intent?.getStringExtra("gender") ?: ""
        phoneNumber = intent?.getStringExtra("phoneNumber") ?: ""
        countryCode = intent?.getStringExtra("countryCode") ?: ""

        analytics = FirebaseAnalytics.getInstance(this)

        initViews()
        setupClickListeners()
        setupTextWatchers()
        fetchFirebaseToken()
        observeSignupState()
        observeLoginAccessTokenState()
    }

    // ─────────────────────────────────────────────────────────────
    // VIEW INITIALIZATION
    // ─────────────────────────────────────────────────────────────

    private fun initViews() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.enter_your_email)
        binding.etEmail.requestFocus()
    }

    // ─────────────────────────────────────────────────────────────
    // CLICK LISTENERS
    // ─────────────────────────────────────────────────────────────

    private fun setupClickListeners() {
        binding.toolBar.rrBackView.setOnClickListener { finish() }

        binding.imgCross.setOnClickListener {
            binding.etEmail.setText("")
            binding.tvWeSent.visibility = View.GONE
            binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
        }

        binding.imgCrossReferral.setOnClickListener {
            binding.etReferralCode.setText("")
            binding.tvReferrealError.visibility = View.GONE
            binding.relReferral.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
        }

        binding.btnContinue.setOnClickListener {
            try {
                val mailID = binding.etEmail.text.toString().trim()
                val isMail = isValidEmail(mailID)

                when {
                    TextUtils.isEmpty(mailID) -> {
                        binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                        binding.tvWeSent.visibility = View.VISIBLE
                    }
                    !isMail -> {
                        binding.tvWeSent.visibility = View.VISIBLE
                        binding.tvWeSent.setText(R.string.please_enter_valid_email_id)
                        binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                    }
                    else -> {
                        callSignUp(name, binding.etEmail.text.toString().trim(), binding.etReferralCode.text.toString().trim())
                    }
                }

                Utils.hideSoftKeyboard(this, binding.etEmail)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // TEXT WATCHERS (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun setupTextWatchers() {
        binding.etReferralCode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                if (s.toString().isEmpty()) {
                    binding.imgCrossReferral.visibility = View.GONE
                } else {
                    binding.tvReferrealError.visibility = View.GONE
                    binding.imgCrossReferral.visibility = View.VISIBLE
                    binding.relReferral.background = ContextCompat.getDrawable(this@SignupEmailActivityNew, R.drawable.bg_edittext_border_color)
                }
            }
        })

        binding.etEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                if (s.toString().isEmpty()) {
                    binding.imgCross.visibility = View.GONE
                } else {
                    binding.tvWeSent.visibility = View.GONE
                    binding.imgCross.visibility = View.VISIBLE
                    binding.relEmail.background = ContextCompat.getDrawable(this@SignupEmailActivityNew, R.drawable.bg_edittext_border_color)
                }
            }
        })

        binding.etEmail.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.imgCross.visibility = View.VISIBLE
                binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
                binding.relReferral.background = ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
            } else {
                binding.imgCross.visibility = View.GONE
                binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
            }
        }

        binding.relReferral.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.imgCrossReferral.visibility = View.VISIBLE
                binding.relReferral.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
                binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
            } else {
                binding.imgCrossReferral.visibility = View.GONE
                binding.relReferral.background = ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
            }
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
    // SIGNUP API CALL VIA VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun callSignUp(updatedName: String, updatedEmail: String, referralCode: String) {
        if (!MyApplication.getInstance().isOnline) return

        binding.pdLoading.visibility = View.VISIBLE
        binding.btnContinue.visibility = View.GONE

        viewModel.signUp(this, updatedName, updatedEmail, referralCode, gender, phoneNumber, countryCode)
    }

    private fun observeSignupState() {
        viewModel.signupState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Signing up...")
                }

                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    binding.btnContinue.visibility = View.VISIBLE
                    handleSignupResponse(result.data)
                }

                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    binding.btnContinue.visibility = View.VISIBLE
                    somethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SIGNUP RESPONSE HANDLING (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun handleSignupResponse(response: VerifyOTPResponse) {
        val gson = Gson()
        val successResponse = gson.toJson(response)
        Log.i("successResponse", successResponse)

        try {
            when {
                ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.flag -> {
                    handleSignupSuccess(response, gson)
                }

                ApiResponseFlags.ACTION_FAILED_EMAIL.getOrdinal() == response.flag -> {
                    binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                    binding.tvWeSent.visibility = View.VISIBLE
                    binding.tvWeSent.text = response.message
                }

                ApiResponseFlags.REFERREL_INVALID.getOrdinal() == response.flag -> {
                    binding.relReferral.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                    binding.tvReferrealError.visibility = View.VISIBLE
                    binding.tvReferrealError.text = response.message
                }

                ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() == response.flag -> {
                    somethingWentWrongDialog()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            DialogPopup.dismissLoadingDialog()
        }
    }

    /**
     * Handles successful signup response — saves all preferences and navigates.
     * Mirrors old code exactly.
     */
    private fun handleSignupSuccess(response: VerifyOTPResponse, gson: Gson) {
        // Handle encryption
        val encryptionUrls = Preferences.get(this, Preferences.ENCRYPTION_URLS) ?: ""
        if (encryptionUrls.contains("update_user_profile")) {
            val decryptedData = EncryptionUtils.decrypt(response.encryptedData)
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
            val mapPrioritiesJson = gson.toJson(ArrayList(data.mapPriority))
            Log.i("mapPrioritiesJson-", mapPrioritiesJson)
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, mapPrioritiesJson)
        } else {
            Preferences.save(this, Preferences.KEY_MAP_SEQUANCE, "")
        }

        // APP_TEXT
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

        // Google key
        Preferences.save(this, Preferences.KEY_GOOGLE_MAP_KEY, data.googleKey)

        // Hourly ride
        Preferences.saveInt(this, Preferences.KEY_IS_HOURLY_RIDE, data.is_houry_ride_enabled)

        // Wallet
        Preferences.saveInt(this, Preferences.KEY_IS_WALLET_ENABLE, data.is_wallet_enabled)

        // Pay tab
        Preferences.save(this, Preferences.KEY_PAY_TAB, data.pay_tab)

        // Payout
        Preferences.save(this, Preferences.KEY_PAYOUT_NOTE, data.payout_note)
        Preferences.save(this, Preferences.KEY_PAYOUT_ERROR, data.payout_error_message)
        Preferences.saveInt(this, Preferences.KEY_PAYOUT_MIN_AMT, data.min_payout_amount)
        Preferences.save(this, Preferences.KEY_PAYOUT_ERROR_LOW_WALLET, data.payout_error_message_low_wallet)

        // Customer location timer
        Preferences.save(this, Preferences.KEY_CUSTOMER_LOCATION_TIMER, data.update_customer_ride_location_timer)
        Preferences.save(this, Preferences.KEY_SIP_SERVER, data.sip_server)
        Preferences.saveInt(this, Preferences.IS_NEW_PROMO, data.is_new_promo)

        // Blacklist API
        val blackListString = data.blackListAPI?.joinToString(",") ?: ""
        Preferences.save(this, Preferences.KEY_BLACKLIST_API, blackListString)

        Utils.hideKeyboard(this)

        // User data
        val emailVerify = data.emailVerificationStatus?.toString() ?: ""
        val userImage = data.userImage ?: ""
        val userName = data.userName
        val userEmail = data.userEmail
        val accessToken = data.accessToken
        val userPhone = data.phoneNo

        Preferences.save(this, Constants.Is_login, "1")
        Preferences.save(this, Preferences.KEY_INVITE_MESSAGE, data.invite_message)
        Preferences.saveBool(this, Preferences.KEY_IS_SOCKET, data.is_socket)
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

        // Navigate based on user status
        if (data.is_new_user != null && data.is_new_user) {
            val intent = Intent(this, SignupNameActivityNew::class.java)
            startActivity(intent)
            finish()
        } else {
            // Firebase analytics: final signup
            val bundle = Bundle().apply {
                putString("screen", "SignupEmail Screen")
                putString("event", "Final Signup Click")
            }
            analytics.logEvent("Customer_registration_step_final", bundle)

            // Referral handling
            handleReferralNavigation(data, gson)
        }
    }

    /**
     * Handles referral code navigation after successful signup.
     * Mirrors old code exactly.
     */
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

    // ─────────────────────────────────────────────────────────────
    // LOGIN ACCESS TOKEN (mirrors old callApiLoginAccessToken)
    // ─────────────────────────────────────────────────────────────

    private fun observeLoginAccessTokenState() {
        viewModel.loginAccessTokenState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Logging in with access token...")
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

    /**
     * Handles login_using_access_token response.
     * Mirrors old code exactly.
     */
    private fun handleLoginAccessTokenResponse(response: VerifyOTPResponse) {
        when {
            ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.flag -> {
                handleLoginAccessTokenSuccess(response)
            }

            ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() == response.flag -> {
                somethingWentWrongDialog()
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
        val userName = data.userName
        val userEmail = data.userEmail
        val accessToken = data.accessToken
        val userPhone = data.phoneNo

        Preferences.save(this, Constants.Is_login, "1")
        Preferences.save(this, Preferences.KEY_INVITE_MESSAGE, data.invite_message)
        Preferences.saveBool(this, Preferences.KEY_IS_SOCKET, data.is_socket)
        Preferences.save(this, Preferences.USER_IMAGE, userImage)
        Preferences.save(this, Preferences.USER_NAME, userName)
        Preferences.save(this, Preferences.USER_EMAIL, userEmail)
        Preferences.save(this, Preferences.ACCESS_TOKEN, accessToken)
        Preferences.save(this, Preferences.USER_PHONE, userPhone)
        Preferences.save(this, Preferences.EmailVerify, emailVerify)
        Preferences.save(this, Preferences.USER_IMAGE, userImage)
        Preferences.save(this, Preferences.KEY_USER_ID, data.userId)
        Preferences.save(this, Preferences.KEY_SIP_SERVER, data.sip_server)
        Preferences.saveInt(this, Preferences.IS_NEW_PROMO, data.is_new_promo)

        // Language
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

        ChangeLang()

        val json = gson.toJson(response)
        Preferences.save(this, Preferences.LOGIN_RESPONSE, json)

        if (data.is_new_user != null && data.is_new_user) {
            Utils.hideKeyboard(this)
            val intent = Intent(this, SignupNameActivityNew::class.java)
            startActivity(intent)
            finish()
        } else {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finishAffinity()
        }
    }

    private fun navigateToChooseLogin() {
        val intent = Intent(this, ChooseLoginActivityNew::class.java).apply {
            putExtra("no_anim", "yes")
        }
        startActivity(intent)
        finish()
    }

    // ─────────────────────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────────────────────

    private fun isValidEmail(target: CharSequence): Boolean {
        return !TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches()
    }
}
