package com.inride.client.presentation.auth.login

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.TermaConditionActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityChooseLoginBinding
import com.inride.client.presentation.auth.splash.SplashScreenActivityNew
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import com.inride.client.core.util.CountryPickerHelper
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint

// Note: Country code on this screen is display-only (not changeable).
// User can change it on LoginMobileActivityNew. Coming back here shows the initial code.

/**
 * NEW Kotlin version of ChooseLoginActivity (MVVM + Hilt migration).
 * Replaces the old ChooseLoginActivity for migrated flow.
 * Old ChooseLoginActivity is NOT modified or deleted.
 *
 * Flow: LocationPermissionActivityNew -> SplashScreenActivityNew -> ChooseLoginActivityNew
 */
@AndroidEntryPoint
class ChooseLoginActivityNew : BaseActivity() {

    private val viewModel: ChooseLoginViewModel by viewModels()
    private lateinit var binding: ActivityChooseLoginBinding

    private var baseUrls = mutableListOf<String>()
    private var defaultRetried = false

    // Google Sign-In
    private lateinit var googleSignInClient: GoogleSignInClient

    // Banner auto-scroll
    private var bannerUrls = listOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChooseLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        MyApplication.getInstance().setmActivity(this)

        initViews()
        setupGoogleSignIn()
        setupCountryFlag()
        setupClickListeners()
        setupTermsText()
        observeOperatorSettings()
        callDynamicImage()
    }

    // -----------------------------------------------------------
    // VIEW INITIALIZATION
    // -----------------------------------------------------------

    private fun initViews() {
        binding.shimmerImage.startShimmer()
        binding.termsOfUse.paintFlags = binding.termsOfUse.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        // Make phone EditText non-editable — it only navigates to LoginMobile
        binding.editTextPhoneNumberNew.isFocusable = false
        binding.editTextPhoneNumberNew.isFocusableInTouchMode = false
        binding.editTextPhoneNumberNew.isClickable = true
    }

    private fun setupGoogleSignIn() {
        val webClientId = getString(R.string.default_web_client_id)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupCountryFlag() {
        // Use region-based detection (SIM/network/locale) instead of saved preferences.
        // This ensures the country code always matches the user's current mobile region,
        // regardless of what was saved by LoginMobileActivityNew in a previous session.
        CountryPickerHelper.setupCountryFlagFromRegion(this, binding.ivFlag, binding.tvCountryCode)
    }

    private fun setupClickListeners() {
        // Country code is display-only on this screen — no picker click
        // User can change country code on LoginMobileActivityNew

        // Phone field click — navigate to LoginMobile
        binding.editTextPhoneNumberNew.setOnClickListener {
            if (hasLocationPermission()) {
                startActivity(Intent(this, LoginMobileActivityNew::class.java))
            } else {
                showRequiredPermissionDialog()
            }
        }

        // Also handle tap on the entire phone row
        binding.rlPhone.setOnClickListener {
            if (hasLocationPermission()) {
                startActivity(Intent(this, LoginMobileActivityNew::class.java))
            } else {
                showRequiredPermissionDialog()
            }
        }

        binding.btnGoogleSignIn.setOnClickListener {
            if (hasLocationPermission()) {
                launchGoogleSignIn()
            } else {
                showRequiredPermissionDialog()
            }
        }

        binding.tvSTerms.setOnClickListener {
            val intent = Intent(this, TermaConditionActivity::class.java)
            intent.putExtra("Heading", "Terms")
            startActivity(intent)
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private fun setupTermsText() {
        val fullText = getString(R.string.if_you_are_creating_a_)
        val spanText = getString(R.string.terms_conditions)
        binding.tvSTerms.text = buildClickableTermsText(fullText, spanText)
        binding.tvSTerms.isClickable = true
        binding.tvSTerms.movementMethod = LinkMovementMethod.getInstance()
    }

    // -----------------------------------------------------------
    // GOOGLE SIGN-IN
    // -----------------------------------------------------------

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = task.getResult(ApiException::class.java)
            Log.d(TAG, "Google sign-in success: ${account.email}")

            // Save Google data to Preferences so SignupName/SignupEmail can pre-fill
            Preferences.save(this, PREF_GOOGLE_NAME, account.displayName ?: "")
            Preferences.save(this, PREF_GOOGLE_EMAIL, account.email ?: "")

            // Sign out Google account immediately — we only needed the profile data
            googleSignInClient.signOut().addOnCompleteListener {
                Log.d(TAG, "Google account signed out after capturing data")
            }

            // Navigate to LoginMobile with Google login indicator
            val intent = Intent(this, LoginMobileActivityNew::class.java)
            intent.putExtra("google_email", account.email ?: "")
            intent.putExtra("google_name", account.displayName ?: "")
            intent.putExtra("google_id", account.id ?: "")
            intent.putExtra("login_via", "google")
            startActivity(intent)
        } catch (e: ApiException) {
            Log.e(TAG, "Google sign-in failed: ${e.statusCode}", e)
        }
    }

    private fun launchGoogleSignIn() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    // -----------------------------------------------------------
    // OBSERVE VIEWMODEL
    // -----------------------------------------------------------

    private fun observeOperatorSettings() {
        viewModel.operatorSettingsState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Fetching operator settings...")
                }

                is BaseResult.Success -> {
                    resetRetryState()
                    binding.shimmerImage.visibility = View.GONE
                    handleOperatorSettingsSuccess(result.data)
                }

                is BaseResult.Error -> {
                    binding.shimmerImage.visibility = View.GONE
                    Log.e(TAG, "Operator settings error: ${result.message}")
                    onImageApiFailure()
                }
            }
        }
    }

    // -----------------------------------------------------------
    // API CALL (mirrors old callDynamicImage)
    // -----------------------------------------------------------

    private fun callDynamicImage() {
        if (!MyApplication.getInstance().isOnline) {
            showFallbackImage()
            binding.shimmerImage.visibility = View.GONE
            return
        }

        try {
            val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: ""
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
            val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
            viewModel.fetchOperatorSettings(lang, lat, lng)
        } catch (e: Exception) {
            showFallbackImage()
            binding.shimmerImage.visibility = View.GONE
            e.printStackTrace()
        }
    }

    private fun handleOperatorSettingsSuccess(jsonObject: com.google.gson.JsonObject) {
        try {
            val flag = jsonObject.get("flag")?.asInt ?: return
            Log.d(TAG, "API response flag: $flag")
            Log.d(TAG, "Full API response keys: ${jsonObject.keySet()}")

            when {
                flag == 143 -> {
                    val data = jsonObject.getAsJsonObject("data") ?: return
                    Log.d(TAG, "Data keys: ${data.keySet()}")

                    // Operator label & comments
                    if (data.has("operatorParam")) {
                        val operatorParam = data.getAsJsonObject("operatorParam")
                        binding.tvComfort.text = operatorParam.get("comments")?.asString ?: ""
                        binding.tvSetUpProfile.text = operatorParam.get("label")?.asString ?: ""
                        Log.d(TAG, "operatorParam keys: ${operatorParam.keySet()}")
                    }

                    // Home banners — check multiple possible locations
                    val bannersArray = when {
                        data.has("home_banners") -> {
                            Log.d(TAG, "Found home_banners in data")
                            data.getAsJsonArray("home_banners")
                        }
                        data.has("operatorParam") && data.getAsJsonObject("operatorParam").has("home_banners") -> {
                            Log.d(TAG, "Found home_banners in operatorParam")
                            data.getAsJsonObject("operatorParam").getAsJsonArray("home_banners")
                        }
                        data.has("banners") -> {
                            Log.d(TAG, "Found banners in data")
                            data.getAsJsonArray("banners")
                        }
                        else -> {
                            Log.w(TAG, "home_banners NOT found in data or operatorParam")
                            null
                        }
                    }

                    if (bannersArray != null && bannersArray.size() > 0) {
                        Log.d(TAG, "Banners array size: ${bannersArray.size()}, first: ${bannersArray[0]}")
                        setupBanners(bannersArray)
                    } else {
                        showFallbackImage()
                    }
                }

                flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                        flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    com.inride.client.Utils.Utils.logoutUser(this, this)
                }

                flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    if (!isDialodShow) {
                        somethingWentWrongDialog()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "handleOperatorSettingsSuccess error", e)
            showFallbackImage()
        }
    }

    // -----------------------------------------------------------
    // BANNER SETUP
    // -----------------------------------------------------------

    private fun setupBanners(bannersArray: JsonArray) {
        try {
            if (bannersArray.size() == 0) {
                Log.w(TAG, "Banners array is empty")
                showFallbackImage()
                return
            }

            val urls = mutableListOf<String>()
            for (i in 0 until bannersArray.size()) {
                val bannerObj = bannersArray[i]
                Log.d(TAG, "Banner[$i] raw: $bannerObj")

                val url = when {
                    bannerObj.isJsonObject -> {
                        val obj = bannerObj.asJsonObject
                        Log.d(TAG, "Banner[$i] keys: ${obj.keySet()}")
                        // Try all common keys for image URL
                        obj.get("bannerLink")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("banner_link")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("image")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("url")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("banner_url")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("image_url")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("banner_image")?.takeIf { !it.isJsonNull }?.asString
                            ?: ""
                    }
                    bannerObj.isJsonPrimitive -> bannerObj.asString
                    else -> ""
                }
                Log.d(TAG, "Banner[$i] URL: $url")
                if (url.isNotEmpty()) urls.add(url)
            }

            if (urls.isEmpty()) {
                Log.w(TAG, "No valid banner URLs found")
                showFallbackImage()
                return
            }

            bannerUrls = urls
            Log.d(TAG, "Final banner URLs count: ${bannerUrls.size}")

            // Hide shimmer and fallback, show banner card
            binding.shimmerImage.visibility = View.GONE
            binding.rrImageSetup.visibility = View.GONE
            binding.bannerCard.visibility = View.VISIBLE
            binding.bannerFlipper.removeAllViews()

            for (url in bannerUrls) {
                val imageView = ImageView(this).apply {
                    layoutParams = android.view.ViewGroup.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = ImageView.ScaleType.FIT_XY
                }
                Picasso.get()
                    .load(url)
                   // .placeholder(R.drawable.chooselogin)
                    .error(R.drawable.chooselogin)
                    .into(imageView, object : com.squareup.picasso.Callback {
                        override fun onSuccess() {
                            Log.d(TAG, "Banner image loaded: $url")
                        }
                        override fun onError(e: Exception?) {
                            Log.e(TAG, "Banner image failed: $url", e)
                        }
                    })
                binding.bannerFlipper.addView(imageView)
            }

            // Auto-flip with fade in/fade out transition
            if (bannerUrls.size > 1) {
                binding.bannerFlipper.flipInterval = 3000
                binding.bannerFlipper.setInAnimation(this, android.R.anim.fade_in)
                binding.bannerFlipper.setOutAnimation(this, android.R.anim.fade_out)
                binding.bannerFlipper.startFlipping()
            }

        } catch (e: Exception) {
            Log.e(TAG, "setupBanners error", e)
            showFallbackImage()
        }
    }

    private fun showFallbackImage() {
        binding.bannerCard.visibility = View.GONE
        binding.rrImageSetup.visibility = View.VISIBLE
        try {
            Picasso.get()
                .load(R.drawable.chooselogin)
                .error(R.drawable.chooselogin)
                .into(binding.imageSetup)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // -----------------------------------------------------------
    // URL FALLBACK (mirrors old onImageApiFailure)
    // -----------------------------------------------------------

    private fun onImageApiFailure() {
        val json = Preferences.get(this, Preferences.BASE_URL_LIST)
        if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<List<String>>() {}.type
            baseUrls = Gson().fromJson(json, type)
        }

        if (baseUrls.isEmpty()) {
            if (!defaultRetried) {
                defaultRetried = true
                switchBaseUrl(Constants.BASE_URL_LAST)
                callDynamicImage()
                return
            }
            showDefaultImageWithRetry()
            return
        }

        if (!defaultRetried) {
            val currentUrl = Constants.BASE_URL
            val currentIndex = baseUrls.indexOf(currentUrl)
            val isFreshRetry = currentIndex == -1 || currentUrl == Constants.BASE_URL_LAST
            val nextIndex = if (isFreshRetry) 0 else currentIndex + 1

            if (nextIndex < baseUrls.size) {
                switchBaseUrl(baseUrls[nextIndex])
                callDynamicImage()
                return
            }
        }

        if (!defaultRetried) {
            defaultRetried = true
            switchBaseUrl(Constants.BASE_URL_LAST)
            callDynamicImage()
            return
        }

        resetRetryState()
        showDefaultImageWithRetry()
    }

    private fun switchBaseUrl(url: String) {
        Preferences.save(this, Preferences.REMOTE_BASE_URL, url)
        Constants.BASE_URL = url
    }

    private fun resetRetryState() {
        defaultRetried = false
    }

    private fun showDefaultImageWithRetry() {
        showFallbackImage()
        tryAgainDialog()
    }

    // -----------------------------------------------------------
    // DIALOGS
    // -----------------------------------------------------------

    private fun showRequiredPermissionDialog() {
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
            finish()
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

    private fun tryAgainDialog() {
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

        btnBack.setOnClickListener { dialog.dismiss() }

        val btnRetry = dialog.findViewById<TextView>(R.id.brnCancel)
        btnRetry.setText(R.string.try_again)
        btnRetry.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, SplashScreenActivityNew::class.java))
            finish()
        }
        dialog.show()
    }

    // -----------------------------------------------------------
    // SPANNABLE TERMS TEXT
    // -----------------------------------------------------------

    private fun buildClickableTermsText(fullText: String, spanText: String): SpannableStringBuilder {
        val ssb = SpannableStringBuilder(fullText)

        if (fullText.contains(spanText)) {
            ssb.setSpan(
                object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        val intent = Intent(this@ChooseLoginActivityNew, TermaConditionActivity::class.java)
                        intent.putExtra("Heading", "Terms")
                        startActivity(intent)
                    }
                },
                42, 60, 0
            )

            ssb.setSpan(
                object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        val intent = Intent(this@ChooseLoginActivityNew, TermaConditionActivity::class.java)
                        intent.putExtra("Heading", "Policy")
                        startActivity(intent)
                    }
                },
                66, 80, 0
            )

            val startIndex = fullText.indexOf(spanText)
            if (startIndex >= 0) {
                ssb.setSpan(
                    ForegroundColorSpan(ContextCompat.getColor(this, R.color.colorAccent)),
                    startIndex, startIndex + spanText.length,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
        return ssb
    }

    // -----------------------------------------------------------
    // LIFECYCLE
    // -----------------------------------------------------------

    override fun onResume() {
        super.onResume()
        // Country flag is NOT refreshed here intentionally.
        // The flag set in onCreate() remains unchanged even if the user
        // changes the country code on LoginMobileActivityNew and comes back.
    }

    override fun onDestroy() {
        binding.bannerFlipper.stopFlipping()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "ChooseLoginNew"

        /** Preference keys for Google sign-in data (used by SignupName/SignupEmail to pre-fill) */
        const val PREF_GOOGLE_NAME = "google_signup_name"
        const val PREF_GOOGLE_EMAIL = "google_signup_email"
    }
}
