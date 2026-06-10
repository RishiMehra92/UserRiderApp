package com.inride.client.presentation.auth.login

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.location.LocationManager
import android.os.Bundle
import android.telephony.TelephonyManager
import android.text.TextUtils
import android.util.Base64
import com.inride.client.core.util.AppLogger
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationSettingsStatusCodes
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.presentation.activity.SelectCountryActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.location.SingleShotLocationProvider
import com.inride.client.presentation.auth.otp.OTPConfirmScreen
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.auth.login.ui.LoginMobileScreen
import com.inride.client.presentation.auth.login.ui.LoginMobileUiState
import com.inride.client.core.base.BaseComposeActivity
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.presentation.components.CountryState

@AndroidEntryPoint
class LoginMobileActivity : BaseComposeActivity() {

    private val viewModel: LoginMobileViewModel by viewModels()
    override val logger = AppLogger.create<LoginMobileActivity>()
    private lateinit var locationManager: LocationManager

    private val permissionsRejected = mutableListOf<String>()
    private var fromScreen: String? = null

    // ── Compose State ────────────────────────────────────────
    private var uiState by mutableStateOf(LoginMobileUiState())

    companion object {
        private const val TAG = "LoginMobileNew"
        private const val REQUEST_LOCATION_SETTINGS = 101
        private const val PREF_USER_PICKED_COUNTRY = "user_picked_country_code"
    }

    // ── Permission Launcher ──────────────────────────────────
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            fetchCurrentLatLong()
        } else {
            permissions.entries.forEach { (permission, granted) ->
                if (!granted) permissionsRejected.add(permission)
            }
            if (permissionsRejected.isNotEmpty()) {
                showPermissionRationaleDialog()
            }
        }
    }

    // ── Country Picker Launcher ──────────────────────────────
    private val countryPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.data != null) {
            val returnValue = result.data?.getStringExtra("countryCode")
            val flag = result.data?.getIntExtra("flag", 0) ?: 0

            val newCountryState = uiState.countryState.copy(
                flagResId = if (flag != 0) flag else uiState.countryState.flagResId,
                flagBitmap = null, // reset bitmap when using resource
                dialCode = returnValue ?: uiState.countryState.dialCode
            )
            uiState = uiState.copy(countryState = newCountryState)

            if (returnValue != null) {
                Preferences.save(this, PREF_USER_PICKED_COUNTRY, "true")
                Preferences.save(this, Preferences.COUNTRY_CODE, returnValue)
            }
        }
    }

    // ── Pending navigation data ──────────────────────────────
    private var pendingPhoneNumber = ""
    private var pendingCountryCode = ""
    private var pendingPhoneNumberOnly = ""
    private var pendingMobNumber = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MyApplication.getInstance().mActivity = this
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        com.inride.client.core.util.LogRepository.addLog("INFO", "LoginMobileActivity", "onCreate started")
        initState()
        observeOtpState()
        setupCountryFlag()
        val hasPermission = hasLocationPermission()
        com.inride.client.core.util.LogRepository.addLog("INFO", "LoginMobileActivity", "Location Permission Checked: $hasPermission")
        if (hasPermission) {
            fetchCurrentLatLong()
        } else {
            requestLocationPermissions()
        }

        setThemedContent {
            LoginMobileScreen(
                uiState = uiState,
                onBackClick = { onBackPressedDispatcher.onBackPressed() },
                onPhoneChange = { newValue -> onPhoneChanged(newValue) },
                onClearPhone = {
                    uiState = uiState.copy(phoneNumber = "", isError = false)
                },
                onCountryCodeClick = {
                    val intent = Intent(this, SelectCountryActivity::class.java)
                    countryPickerLauncher.launch(intent)
                },
                onContinueClick = { onLoginButtonClicked() },
                onTitleClick = { handleDeveloperTrigger() }
            )
        }
    }

    // ─────────────────────────────────────────────────────────
    // STATE INITIALIZATION
    // ─────────────────────────────────────────────────────────

    private fun initState() {
        // Restore saved phone number
        val savedMobile = Preferences.get(this, Preferences.USER_MOBILE) ?: ""

        // Setup toolbar title based on intent
        fromScreen = intent?.getStringExtra("From")
        print("fghjfdhghj ${fromScreen}")
        val title: String
        val smsText: String
        val phone: String

        when {
            fromScreen.equals(getString(R.string.send_credits), ignoreCase = true) -> {
                title = fromScreen ?: ""
                smsText = ""
                phone = ""
            }
            fromScreen.equals(getString(R.string.request_credits), ignoreCase = true) -> {
                title = fromScreen ?: ""
                smsText = ""
                phone = ""
            }
            else -> {
                title = getString(R.string.enter_your_number)
                smsText = getString(R.string.we_will_send_an_sms_code_to_verify_your_number)
                phone = savedMobile
            }
        }

        uiState = LoginMobileUiState(
            toolbarTitle = title,
            phoneNumber = phone,
            smsSubtitle = smsText
        )
    }

    // ─────────────────────────────────────────────────────────
    // COUNTRY FLAG SETUP (inline, no View references)
    // ─────────────────────────────────────────────────────────

    private fun setupCountryFlag() {
        val userPicked = Preferences.get(this, PREF_USER_PICKED_COUNTRY)
        if (userPicked == "true") {
            // User manually selected — restore from saved preferences
            val savedFlag = Preferences.get(this, Preferences.COUNTRY_FLAG)
            val savedCode = Preferences.get(this, Preferences.COUNTRY_CODE) ?: "+966"
            if (!savedFlag.isNullOrEmpty()) {
                try {
                    val imageBytes = Base64.decode(savedFlag.toByteArray(), Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    uiState = uiState.copy(
                        countryState = CountryState(
                            flagBitmap = bitmap,
                            dialCode = savedCode
                        )
                    )
                    return
                } catch (_: Exception) { }
            }
            uiState = uiState.copy(
                countryState = CountryState(
                    flagResId = com.mukesh.countrypicker.R.drawable.flag_sa,
                    dialCode = savedCode
                )
            )
        } else {
            // No manual selection — detect from region
            setupCountryFlagFromRegion()
        }
    }

    private fun setupCountryFlagFromRegion() {
        val regionIso = getDeviceRegionIso()
        if (!regionIso.isNullOrEmpty()) {
            val countries = com.mukesh.countrypicker.Country.getAllCountries()
            val matched = countries?.firstOrNull { it.code.equals(regionIso, ignoreCase = true) }
            if (matched != null) {
                uiState = uiState.copy(
                    countryState = CountryState(
                        flagResId = matched.flag,
                        dialCode = matched.dialCode
                    )
                )
                logger.d("Region detected: ${matched.name} (${matched.dialCode})")
                return
            }
        }

        // Fallback: Saudi Arabia, then try IP detection
        uiState = uiState.copy(
            countryState = CountryState(
                flagResId = com.mukesh.countrypicker.R.drawable.flag_sa,
                dialCode = "+966"
            )
        )
        checkCountryViaIp()
    }

    private fun getDeviceRegionIso(): String? {
        try {
            val tm = getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val simIso = tm?.simCountryIso
            if (!simIso.isNullOrEmpty()) return simIso.uppercase()
            val networkIso = tm?.networkCountryIso
            if (!networkIso.isNullOrEmpty()) return networkIso.uppercase()
        } catch (_: Exception) { }

        val localeIso = resources.configuration.locales[0].country
        return if (!localeIso.isNullOrEmpty()) localeIso.uppercase() else null
    }

    private fun checkCountryViaIp() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = com.inride.client.core.network.retrofit.ApiClient.client.create(ApiInterface::class.java)
            val resultCall = apiInterface.getCountry("http://ip-api.com/json")
            resultCall.enqueue(object : retrofit2.Callback<com.inride.client.domain.models.IPCountryCheckModel> {
                override fun onResponse(
                    call: retrofit2.Call<com.inride.client.domain.models.IPCountryCheckModel>,
                    response: retrofit2.Response<com.inride.client.domain.models.IPCountryCheckModel>
                ) {
                    if (response.body()?.status == "success") {
                        val countries = com.mukesh.countrypicker.Country.getAllCountries()
                        countries?.forEach { country ->
                            if (country.name.equals(response.body()!!.country, ignoreCase = true)) {
                                uiState = uiState.copy(
                                    countryState = CountryState(
                                        flagResId = country.flag,
                                        dialCode = country.dialCode
                                    )
                                )
                                return
                            }
                        }
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<com.inride.client.domain.models.IPCountryCheckModel>,
                    t: Throwable
                ) {
                    logger.d("IP country detection failed: ${t.message}")
                }
            })
        } catch (_: Exception) { }
    }

    // ─────────────────────────────────────────────────────────
    // PHONE NUMBER HANDLING
    // ─────────────────────────────────────────────────────────

    private fun onPhoneChanged(newValue: String) {
        // Accept only digits — no formatting to avoid Compose BasicTextField feedback loop
        var digitsOnly = newValue.replace("[^\\d]".toRegex(), "")

        // Auto-strip leading zero at index 0 (e.g. "0788846573" → "788846573")
        if (digitsOnly.isNotEmpty() && digitsOnly[0] == '0') {
            digitsOnly = digitsOnly.substring(1)
        }

        // Enforce maximum digits based on country
        val maxLength = com.inride.client.presentation.components.getMaxLengthForCountry(uiState.countryState.dialCode)
        if (digitsOnly.length > maxLength) {
            digitsOnly = digitsOnly.substring(0, maxLength)
        }

        // Clear error when typing
        val clearError = digitsOnly.length > 1

        uiState = uiState.copy(
            phoneNumber = digitsOnly,
            isError = if (clearError) false else uiState.isError
        )
    }

    // ─────────────────────────────────────────────────────────
    // LOGIN BUTTON / VALIDATION
    // ─────────────────────────────────────────────────────────

    private fun isLocationEnabled(): Boolean {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
               locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    private fun onLoginButtonClicked() {
        if (!isLocationEnabled()) {
            displayLocationSettingsRequest()
            return
        }
        Utils.hideSoftKeyboard(this, window.decorView)

        val mobNumber = uiState.phoneNumber
        val phoneNumber = mobNumber.replace("[^0-9]".toRegex(), "")
        val countryCode = uiState.countryState.dialCode
        com.inride.client.core.util.LogRepository.addLog("INFO", "LoginMobileActivity", "Continue clicked: phone=$phoneNumber code=$countryCode")

        if (TextUtils.isEmpty(countryCode)) {
            com.inride.client.core.util.LogRepository.addLog("WARN", "LoginMobileActivity", "Continue clicked but country code is empty")
            Toast.makeText(this, getString(R.string.please_select_country_code), Toast.LENGTH_SHORT).show()
            return
        }

        when {
            phoneNumber.isEmpty() -> {
                com.inride.client.core.util.LogRepository.addLog("WARN", "LoginMobileActivity", "Continue clicked but phone number is empty")
                showPhoneError()
            }
            !com.inride.client.presentation.components.isPhoneLengthValidForCountry(countryCode, phoneNumber.length) -> {
                com.inride.client.core.util.LogRepository.addLog("WARN", "LoginMobileActivity", "Continue clicked but phone number length is invalid for $countryCode (length: ${phoneNumber.length})")
                showPhoneError()
            }
            else -> {
                if (Utils.checkIfOnlyDigits(phoneNumber)) {
                    var validatedPhone = Utils.retrievePhoneNumberTenChars(phoneNumber, countryCode)
                    com.inride.client.core.util.LogRepository.addLog("INFO", "LoginMobileActivity", "Phone validation passed: validatedPhone=$validatedPhone")
                    if (!Utils.validPhoneNumber(validatedPhone)) {
                        com.inride.client.core.util.LogRepository.addLog("WARN", "LoginMobileActivity", "Phone validation failed: invalid format")
                        // Invalid phone — just keep focus
                    } else {
                        val phoneNumberOnly = validatedPhone
                        if (validatedPhone.isNotEmpty() && validatedPhone[0] == '0') {
                            validatedPhone = validatedPhone.substring(1)
                        }
                        val fullPhoneNumber = countryCode + validatedPhone
                        com.inride.client.core.util.LogRepository.addLog("INFO", "LoginMobileActivity", "Submitting phone: full=$fullPhoneNumber")
                        handlePhoneSubmit(fullPhoneNumber, countryCode, phoneNumberOnly, mobNumber)
                    }
                } else {
                    com.inride.client.core.util.LogRepository.addLog("WARN", "LoginMobileActivity", "Phone validation failed: contains non-digits")
                }
            }
        }
    }

    private fun handlePhoneSubmit(
        phoneNumber: String,
        countryCode: String,
        phoneNumberOnly: String,
        mobNumber: String
    ) {
        when {
            fromScreen.equals(getString(R.string.send_credits), ignoreCase = true) -> {
                Preferences.save(this, Preferences.CreditUserName, phoneNumber)
                Preferences.save(this, Preferences.CreditUserNumber, phoneNumber)
                val resultIntent = Intent().apply {
                    putExtra("phoneNumber", phoneNumber)
                    putExtra("name", "")
                }
                setResult(RESULT_OK, resultIntent)
                finish()
            }
            fromScreen.equals(getString(R.string.request_credits), ignoreCase = true) -> {
                Preferences.save(this, Preferences.CreditUserName, phoneNumber)
                Preferences.save(this, Preferences.CreditUserNumber, phoneNumber)
                val resultIntent = Intent().apply {
                    putExtra("phoneNumber", phoneNumber)
                    putExtra("name", "")
                }
                setResult(RESULT_OK, resultIntent)
                finish()
            }
            else -> {
                callGenerateOtp(phoneNumber, countryCode, phoneNumberOnly, mobNumber)
            }
        }
    }

    private fun showPhoneError() {
        uiState = uiState.copy(isError = true)
    }

    // ─────────────────────────────────────────────────────────
    // GENERATE OTP VIA VIEWMODEL
    // ─────────────────────────────────────────────────────────

    private fun callGenerateOtp(
        phoneNumber: String,
        countryCode: String,
        phoneNumberOnly: String,
        mobNumber: String
    ) {
        val isOnline = MyApplication.getInstance().isOnline()
        com.inride.client.core.util.LogRepository.addLog("INFO", "LoginMobileActivity", "callGenerateOtp: isOnline=$isOnline")
        if (!isOnline) return

        uiState = uiState.copy(isLoading = true)

        val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        com.inride.client.core.util.LogRepository.addLog("INFO", "LoginMobileActivity", "callGenerateOtp: phone=$phoneNumber lat=$lat lng=$lng")

        pendingPhoneNumber = phoneNumber
        pendingCountryCode = countryCode
        pendingPhoneNumberOnly = phoneNumberOnly
        pendingMobNumber = mobNumber

        viewModel.generateLoginOtp(phoneNumber, countryCode, lat, lng)
    }

    private fun observeOtpState() {
        viewModel.otpState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    com.inride.client.core.util.LogRepository.addLog("INFO", "LoginMobileActivity", "OTP response Loading...")
                    logger.d("Generating OTP...")
                }

                is BaseResult.Success -> {
                    com.inride.client.core.util.LogRepository.addLog("INFO", "LoginMobileActivity", "OTP response SUCCESS: flag=${result.data.flag}")
                    handleOtpSuccess(result.data)
                }

                is BaseResult.Error -> {
                    com.inride.client.core.util.LogRepository.addLog("ERROR", "LoginMobileActivity", "OTP response ERROR: message=${result.message}")
                    logger.e("OTP error: ${result.message}")
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun handleOtpSuccess(response: com.inride.client.domain.models.LoginResponse) {
        when {
            response.flag == ApiResponseFlags.ACTION_COMPLETE.getOrdinal() -> {
                val intent = Intent(this, OTPConfirmScreen::class.java).apply {
                    putExtra("signup_by", "email")
                    putExtra("email", pendingPhoneNumber)
                    putExtra("phoneOnly", pendingPhoneNumberOnly)
                    putExtra(Constants.KEY_COUNTRY_CODE, pendingCountryCode)
                    putExtra("show_timer", 1)
                    putExtra("otp_length", "4")
                    putExtra("mobNumber", pendingMobNumber)
                }
                startActivity(intent)
                Preferences.save(this, Preferences.USER_MOBILE, pendingMobNumber)
            }

            response.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                uiState = uiState.copy(isLoading = false)
                showSomethingWentWrongDialog()
            }

            else -> {
                uiState = uiState.copy(isLoading = false)
                Toast.makeText(this, getString(R.string.invalid_phone_error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Shows a "Something went wrong" dialog — replaces old BaseActivity.somethingWentWrongDialog().
     */
    private fun showSomethingWentWrongDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.something_went_wrong))
            .setMessage(getString(R.string.please_check_your_internet_connection_and_try_again))
            .setPositiveButton(R.string.close) { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    // ─────────────────────────────────────────────────────────
    // LOCATION
    // ─────────────────────────────────────────────────────────

    private fun requestLocationPermissions() {
        val requiredPermissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        val ungranted = requiredPermissions.filter {
            ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (ungranted.isNotEmpty()) {
            permissionLauncher.launch(ungranted.toTypedArray())
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fineGranted =
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted =
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    private fun fetchCurrentLatLong() {
        val fineGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (fineGranted && coarseGranted) {
            when {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> {
                    SingleShotLocationProvider.requestSingleUpdate(this, object : SingleShotLocationProvider.LocationCallback {
                        override fun onNewLocationAvailable(location: SingleShotLocationProvider.GPSCoordinates?) {
                            logger.d("Location: $location")
                            handleLocation(location)
                        }
                    })
                }
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> {
                    SingleShotLocationProvider.requestSingleUpdate(this, object : SingleShotLocationProvider.LocationCallback {
                        override fun onNewLocationAvailable(location: SingleShotLocationProvider.GPSCoordinates?) {
                            logger.d("Location: $location")
                            handleLocation(location)
                        }
                    })
                }
                else -> {
                    // Keep login flow fast; location can be resolved later when needed.
                    logger.d("No location provider enabled, skipping startup location prompt")
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun displayLocationSettingsRequest() {
        val googleApiClient = GoogleApiClient.Builder(this)
            .addApi(LocationServices.API).build()
        googleApiClient.connect()

        val locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 10000
            fastestInterval = 5000
        }

        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
            .setAlwaysShow(true)

        val result = LocationServices.SettingsApi.checkLocationSettings(googleApiClient, builder.build())
        result.setResultCallback { settingsResult ->
            val status = settingsResult.status
            when (status.statusCode) {
                LocationSettingsStatusCodes.SUCCESS -> {
                    logger.i("All location settings satisfied.")
                }
                LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> {
                    try {
                        status.startResolutionForResult(this@LoginMobileActivity, REQUEST_LOCATION_SETTINGS)
                    } catch (e: IntentSender.SendIntentException) {
                        logger.i("PendingIntent unable to execute request.")
                    }
                }
                LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> {
                    logger.i("Location settings inadequate, cannot be fixed here.")
                }
            }
        }
    }

    private fun handleLocation(location: SingleShotLocationProvider.GPSCoordinates?) {
        logger.e("lat: ${location?.latitude}")
        if (location != null) {
            Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
            Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
        } else {
            window.decorView.postDelayed({ fetchCurrentLatLong() }, 2000)
        }
    }

    private fun showPermissionRationaleDialog() {
        AlertDialog.Builder(this)
            .setMessage(R.string.permissions_mandatory)
            .setPositiveButton(R.string.ok) { _, _ ->
                permissionLauncher.launch(permissionsRejected.toTypedArray())
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
            .show()
    }

    // ─────────────────────────────────────────────────────────
    // ACTIVITY RESULT (for location settings dialog)
    // ─────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    @Deprecated("Use ActivityResultContracts")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_LOCATION_SETTINGS) {
            fetchCurrentLatLong()
        }
    }

    private var developerClickCount = 0
    private var lastDeveloperClickTime = 0L

    private fun handleDeveloperTrigger() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastDeveloperClickTime > 1500L) {
            developerClickCount = 0
        }
        developerClickCount++
        lastDeveloperClickTime = currentTime

        if (developerClickCount >= 7) {
            developerClickCount = 0
            Toast.makeText(this, "Developer Mode Activated", Toast.LENGTH_SHORT).show()
            try {
                val intent = Intent(this, LogViewerActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        uiState = uiState.copy(isLoading = false)
    }
}
