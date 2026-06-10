package com.inride.client.presentation.auth.signup

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.analytics.FirebaseAnalytics
import com.inride.client.R
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.auth.signup.ui.SignupNameScreen
import com.inride.client.presentation.auth.signup.ui.SignupNameUiState
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of SignupNameActivity (Hilt + Compose).
 * Replaces the old SignupNameActivity for migrated flow.
 * Old SignupNameActivity.java is NOT modified or deleted.
 *
 * This is a pure UI screen — no API calls, so no Repository or ViewModel needed.
 * Collects user name + gender, then navigates to SignupEmailActivity.
 *
 * Flow: OTPConfirmScreen → SignupNameActivity → SignupEmailActivity
 */
@AndroidEntryPoint
class SignupNameActivity : BaseComposeActivity() {

    private lateinit var analytics: FirebaseAnalytics

    private var phoneNumber = ""
    private var countryCode = ""

    // ── Compose State ────────────────────────────────────────
    private var uiState by mutableStateOf(SignupNameUiState())

    // Gender type values matching old Gender.type: 1=Male, 2=Female, 3=Prefer not to say
    private val genderTypeValues = listOf(0, 1, 2, 3)

    companion object {
        private const val TAG = "SignupNameNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        analytics = FirebaseAnalytics.getInstance(this)

        phoneNumber = intent?.getStringExtra("phoneNumber") ?: ""
        countryCode = intent?.getStringExtra("countryCode") ?: ""

        initState()

        setThemedContent {
                SignupNameScreen(
                    uiState = uiState,
                    onBackClick = { onBackPressedDispatcher.onBackPressed() },
                    onNameChange = { newName -> onNameChanged(newName) },
                    onClearName = { uiState = uiState.copy(name = "", isNameError = false) },
                    onGenderSelected = { index -> onGenderSelected(index) },
                    onContinueClick = { onContinueClicked() }
                )
            }
    }

    // ─────────────────────────────────────────────────────────
    // STATE INITIALIZATION
    // ─────────────────────────────────────────────────────────

    private fun initState() {
        // Pre-fill name from Google sign-in data (if available)
        val googleName = Preferences.get(this, ChooseLoginActivity.PREF_GOOGLE_NAME).orEmpty()

        val genderOptions = listOf(
            getString(R.string.select_gender),
            getString(R.string.male),
            getString(R.string.female),
            getString(R.string.prefer_not_say)
        )

        uiState = SignupNameUiState(
            name = googleName,
            genderOptions = genderOptions
        )
    }

    // ─────────────────────────────────────────────────────────
    // INPUT HANDLING
    // ─────────────────────────────────────────────────────────

    private fun onNameChanged(newName: String) {
        // Limit to 50 chars matching XML maxLength
        val trimmed = if (newName.length > 50) newName.take(50) else newName
        uiState = uiState.copy(
            name = trimmed,
            isNameError = false
        )
    }

    private fun onGenderSelected(index: Int) {
        uiState = uiState.copy(
            selectedGenderIndex = index,
            isGenderError = false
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
                        status.startResolutionForResult(this@SignupNameActivity, 101)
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
            val firstName = uiState.name.trim()

            if (TextUtils.isEmpty(firstName)) {
                uiState = uiState.copy(isNameError = true)
                return
            }

            if (uiState.selectedGenderIndex == 0) {
                uiState = uiState.copy(isGenderError = true)
                return
            }

            Utils.hideSoftKeyboard(this, window.decorView)

            val genderType = genderTypeValues.getOrElse(uiState.selectedGenderIndex) { 0 }

            val intent = Intent(this, SignupEmailActivity::class.java).apply {
                putExtra("fullname", firstName)
                putExtra("phoneNumber", phoneNumber)
                putExtra("countryCode", countryCode)
                putExtra("gender", genderType.toString())
            }
            startActivity(intent)

            // Firebase analytics: registration step 2
            val bundle = Bundle().apply {
                putString("screen", "SignupName Screen")
                putString("event", "Next Click")
            }
            analytics.logEvent("Customer_registration_step2", bundle)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
