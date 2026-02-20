package com.inride.client.presentation.auth

import android.Manifest
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.TermaConditionActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of ChooseLoginActivity (MVVM + Hilt migration).
 * Replaces the old ChooseLoginActivity for migrated flow.
 * Old ChooseLoginActivity is NOT modified or deleted.
 *
 * Flow: LocationPermissionActivityNew → SplashScreenActivityNew → ChooseLoginActivityNew
 */
@AndroidEntryPoint
class ChooseLoginActivityNew : BaseActivity() {

    private val viewModel: ChooseLoginViewModel by viewModels()

    private lateinit var btnMobileNumber: TextView
    private lateinit var tvComfort: TextView
    private lateinit var tvSTerms: TextView
    private lateinit var tvSetUpProfile: TextView
    private lateinit var imageSetup: ImageView
    private lateinit var imageSample: ImageView
    private lateinit var shimmerImage: ShimmerFrameLayout

    private var baseUrls = mutableListOf<String>()
    private var defaultRetried = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_choose_login)

        MyApplication.getInstance().setmActivity(this)

        initViews()
        setupClickListeners()
        setupTermsText()
        loadDefaultImage()
        observeOperatorSettings()
        callDynamicImage()
    }

    // ─────────────────────────────────────────────────────────────
    // VIEW INITIALIZATION
    // ─────────────────────────────────────────────────────────────

    private fun initViews() {
        tvComfort = findViewById(R.id.tvComfort)
        tvSTerms = findViewById(R.id.tvSTerms)
        tvSetUpProfile = findViewById(R.id.tvSetUpProfile)
        btnMobileNumber = findViewById(R.id.btnMobileNumber)
        shimmerImage = findViewById(R.id.shimmerImage)
        imageSample = findViewById(R.id.image_sample)
        imageSetup = findViewById(R.id.image_setup)

        shimmerImage.startShimmer()

        val termsOfUse = findViewById<TextView>(R.id.terms_of_use)
        termsOfUse.paintFlags = termsOfUse.paintFlags or Paint.UNDERLINE_TEXT_FLAG
    }

    private fun setupClickListeners() {
        btnMobileNumber.setOnClickListener {
            val fineGranted = ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!fineGranted && !coarseGranted) {
                showRequiredPermissionDialog()
            } else {
                startActivity(Intent(this, LoginMobileActivityNew::class.java))
            }
        }

        tvSTerms.setOnClickListener {
            val intent = Intent(this, TermaConditionActivity::class.java)
            intent.putExtra("Heading", "Terms")
            startActivity(intent)
        }
    }

    private fun setupTermsText() {
        val fullText = getString(R.string.if_you_are_creating_a_)
        val spanText = getString(R.string.terms_conditions)
        tvSTerms.text = buildClickableTermsText(fullText, spanText)
        tvSTerms.isClickable = true
        tvSTerms.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun loadDefaultImage() {
        com.squareup.picasso.Picasso.get()
            .load(R.drawable.chooselogin)
            .error(R.drawable.chooselogin)
            .into(imageSetup)
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVE VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun observeOperatorSettings() {
        viewModel.operatorSettingsState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Fetching operator settings...")
                }

                is BaseResult.Success -> {
                    resetRetryState()
                    shimmerImage.visibility = View.GONE
                    handleOperatorSettingsSuccess(result.data)
                }

                is BaseResult.Error -> {
                    shimmerImage.visibility = View.GONE
                    Log.e(TAG, "Operator settings error: ${result.message}")
                    onImageApiFailure()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // API CALL (mirrors old callDynamicImage)
    // ─────────────────────────────────────────────────────────────

    private fun callDynamicImage() {
        if (!MyApplication.getInstance().isOnline) {
            loadDefaultImage()
            shimmerImage.visibility = View.GONE
            return
        }

        try {
            val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: ""
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
            val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
            viewModel.fetchOperatorSettings(lang, lat, lng)
        } catch (e: Exception) {
            loadDefaultImage()
            shimmerImage.visibility = View.GONE
            e.printStackTrace()
        }
    }

    private fun handleOperatorSettingsSuccess(jsonObject: com.google.gson.JsonObject) {
        try {
            val flag = jsonObject.get("flag")?.asInt ?: return

            when {
                flag == 143 -> {
                    val data = jsonObject.getAsJsonObject("data") ?: return
                    if (data.has("operatorParam")) {
                        val operatorParam = data.getAsJsonObject("operatorParam")
                        tvComfort.text = operatorParam.get("comments")?.asString ?: ""
                        tvSetUpProfile.text = operatorParam.get("label")?.asString ?: ""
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
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // URL FALLBACK (mirrors old onImageApiFailure)
    // ─────────────────────────────────────────────────────────────

    private fun onImageApiFailure() {
        val json = Preferences.get(this, Preferences.BASE_URL_LIST)
        if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<List<String>>() {}.type
            baseUrls = Gson().fromJson(json, type)
        }

        // CASE 1: No dynamic URLs
        if (baseUrls.isEmpty()) {
            if (!defaultRetried) {
                defaultRetried = true
                switchBaseUrl(Constants.BASE_URL_LAST)
                callDynamicImage()
                return
            }
            showDefaultImage()
            return
        }

        // CASE 2: Dynamic URLs available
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

        // CASE 3: All dynamic URLs failed — try hard-coded default ONCE
        if (!defaultRetried) {
            defaultRetried = true
            switchBaseUrl(Constants.BASE_URL_LAST)
            callDynamicImage()
            return
        }

        // CASE 4: Everything failed
        resetRetryState()
        showDefaultImage()
    }

    private fun switchBaseUrl(url: String) {
        Preferences.save(this, Preferences.REMOTE_BASE_URL, url)
        Constants.BASE_URL = url
    }

    private fun resetRetryState() {
        defaultRetried = false
    }

    private fun showDefaultImage() {
        try {
            com.squareup.picasso.Picasso.get()
                .load(R.drawable.chooselogin)
                .error(R.drawable.chooselogin)
                .into(imageSetup)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        tryAgainDialog()
    }

    // ─────────────────────────────────────────────────────────────
    // DIALOGS
    // ─────────────────────────────────────────────────────────────

    private fun showRequiredPermissionDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_user_logout)
        dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))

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
        dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))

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
            // Navigate to the new splash screen (old code went to SplashScreenActivity)
            startActivity(Intent(this, SplashScreenActivityNew::class.java))
            finish()
        }
        dialog.show()
    }

    // ─────────────────────────────────────────────────────────────
    // SPANNABLE TERMS TEXT
    // ─────────────────────────────────────────────────────────────

    private fun buildClickableTermsText(fullText: String, spanText: String): SpannableStringBuilder {
        val ssb = SpannableStringBuilder(fullText)

        if (fullText.contains(spanText)) {
            // Terms & Conditions clickable span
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

            // Privacy Policy clickable span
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

            // Accent color for the span text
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

    companion object {
        private const val TAG = "ChooseLoginNew"
    }
}
