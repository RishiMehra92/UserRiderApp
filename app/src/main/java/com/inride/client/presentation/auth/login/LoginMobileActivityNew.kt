package com.inride.client.presentation.auth.login

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.location.LocationManager
import android.os.Bundle
import android.telephony.PhoneNumberFormattingTextWatcher
import android.text.Editable
import android.text.TextUtils
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.airbnb.lottie.LottieAnimationView
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationSettingsStatusCodes
import com.inride.client.HomeUtil
import com.inride.client.Models.IPCountryCheckModel
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.databinding.ActivityLogin2Binding
import com.inride.client.Utils.Utils
import com.inride.client.activity.BaseActivity
import com.inride.client.presentation.auth.otp.OTPConfirmScreenNew
import com.inride.client.activity.SelectCountryActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.location.SingleShotLocationProvider
import com.inride.client.picker.Country
import com.inride.client.picker.OnCountryPickerListener
import com.inride.client.retrofit.ApiClient
import com.inride.client.retrofit.ApiInterface
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import java.io.ByteArrayOutputStream

/**
 * NEW Kotlin version of LoginMobileActivity (MVVM + Hilt migration).
 * Replaces the old LoginMobileActivity for migrated flow.
 * Old LoginMobileActivity is NOT modified or deleted.
 *
 * Flow: ChooseLoginActivityNew → LoginMobileActivityNew → OTPConfirmScreenNew
 */
@AndroidEntryPoint
class LoginMobileActivityNew : BaseActivity(), OnCountryPickerListener {

    private val viewModel: LoginMobileViewModel by viewModels()
    private lateinit var binding: ActivityLogin2Binding
    private lateinit var locationManager: LocationManager

    private val permissionsRejected = mutableListOf<String>()
    private var fromScreen: String? = null

    companion object {
        private const val TAG = "LoginMobileNew"
        private const val REQUEST_LOCATION_SETTINGS = 101
    }

    /**
     * Modern permission launcher for location permissions.
     */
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

    /**
     * Modern activity result launcher for SelectCountryActivity.
     */
    private val countryPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.data != null) {
            val returnValue = result.data?.getStringExtra("countryCode")
            val flag = result.data?.getIntExtra("flag", 0) ?: 0
            if (flag != 0) binding.ivFlag.setImageResource(flag)
            if (returnValue != null) binding.tvCountryCode.text = returnValue
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogin2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        MyApplication.getInstance().setmActivity(this)

        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        initViews()
        setupClickListeners()
        setupPhoneNumberWatcher()
        setupCountryFlag()
        observeOtpState()
        requestLocationPermissions()
        fetchCurrentLatLong()
    }

    // ─────────────────────────────────────────────────────────────
    // VIEW INITIALIZATION
    // ─────────────────────────────────────────────────────────────

    private fun initViews() {
        binding.editTextPhoneNumberNew.requestFocus()

        // Restore saved phone number
        val savedMobile = Preferences.get(this, Preferences.USER_MOBILE)
        if (!savedMobile.isNullOrEmpty()) {
            binding.editTextPhoneNumberNew.setText(savedMobile)
            binding.editTextPhoneNumberNew.setSelection(binding.editTextPhoneNumberNew.text.length)
        }

        // Setup toolbar title based on intent
        fromScreen = intent?.getStringExtra("From")
        when {
            fromScreen.equals(getString(R.string.send_credits), ignoreCase = true) -> {
                binding.toolBar.tvToolbarTitle.text = fromScreen
                binding.tvWeWillSendSms.text = ""
                binding.editTextPhoneNumberNew.setText("")
            }
            fromScreen.equals(getString(R.string.request_credits), ignoreCase = true) -> {
                binding.toolBar.tvToolbarTitle.text = fromScreen
                binding.tvWeWillSendSms.text = ""
                binding.editTextPhoneNumberNew.setText("")
            }
            else -> binding.toolBar.tvToolbarTitle.text = getString(R.string.enter_your_number)
        }
    }

    private fun setupClickListeners() {
        binding.toolBar.rrBackView.setOnClickListener { onBackPressed() }

        binding.ivCancel.setOnClickListener {
            binding.editTextPhoneNumberNew.text.clear()
            binding.ivCancel.visibility = View.GONE
        }

        binding.rlCountryCode.setOnClickListener {
            val intent = Intent(this, SelectCountryActivity::class.java)
            countryPickerLauncher.launch(intent)
        }

        binding.btnPhoneLogin.setOnClickListener { onLoginButtonClicked() }
    }

    // ─────────────────────────────────────────────────────────────
    // COUNTRY FLAG SETUP (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun setupCountryFlag() {
        val savedFlag = Preferences.get(this, Preferences.COUNTRY_FLAG)
        if (!savedFlag.isNullOrEmpty()) {
            val imageBytes = Base64.decode(savedFlag.toByteArray(), Base64.DEFAULT)
            binding.ivFlag.setImageBitmap(BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size))
            binding.tvCountryCode.text = Preferences.get(this, Preferences.COUNTRY_CODE)
        } else {
            binding.ivFlag.setImageDrawable(getDrawable(com.mukesh.countrypicker.R.drawable.flag_sa))
            binding.tvCountryCode.text = "+966"

            try {
                val bm = (binding.ivFlag.drawable as BitmapDrawable).bitmap
                val baos = ByteArrayOutputStream()
                bm.compress(Bitmap.CompressFormat.PNG, 100, baos)
                val imgFlag = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)
                Preferences.save(this, Preferences.COUNTRY_FLAG, imgFlag)
                Preferences.save(this, Preferences.COUNTRY_CODE, "+966")
            } catch (e: Exception) {
                e.printStackTrace()
            }

            checkCountryViaIp()
        }
    }

    /**
     * IP-based country detection.
     * Uses old ApiClient since this calls a third-party service (ip-api.com),
     * not the app's backend. Old ApiClient remains UNTOUCHED.
     */
    private fun checkCountryViaIp() {
        if (!MyApplication.getInstance().isOnline) return

        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val resultCall = apiInterface.getCountry("http://ip-api.com/json")
            resultCall.enqueue(object : retrofit2.Callback<IPCountryCheckModel> {
                override fun onResponse(
                    call: retrofit2.Call<IPCountryCheckModel>,
                    response: retrofit2.Response<IPCountryCheckModel>
                ) {
                    if (response.body()?.status == "success") {
                        val countries = com.mukesh.countrypicker.Country.getAllCountries()
                        countries?.forEach { country ->
                            if (country.name.equals(response.body()!!.country, ignoreCase = true)) {
                                binding.ivFlag.setImageDrawable(getDrawable(country.flag))
                                binding.tvCountryCode.text = country.dialCode

                                try {
                                    val bm = (binding.ivFlag.drawable as BitmapDrawable).bitmap
                                    val baos = ByteArrayOutputStream()
                                    bm.compress(Bitmap.CompressFormat.PNG, 100, baos)
                                    val imgFlag = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)
                                    Preferences.save(this@LoginMobileActivityNew, Preferences.COUNTRY_FLAG, imgFlag)
                                    Preferences.save(this@LoginMobileActivityNew, Preferences.COUNTRY_CODE, country.dialCode)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                                return
                            }
                        }
                    }
                }

                override fun onFailure(call: retrofit2.Call<IPCountryCheckModel>, t: Throwable) {
                    // Silently fail — default country code already set
                }
            })
        } catch (_: Exception) { }
    }

    // ─────────────────────────────────────────────────────────────
    // PHONE NUMBER FORMATTING WATCHER (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun setupPhoneNumberWatcher() {
        binding.editTextPhoneNumberNew.addTextChangedListener(object : PhoneNumberFormattingTextWatcher() {
            private var backspacingFlag = false
            private var editedFlag = false
            private var cursorComplement = 0

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
                cursorComplement = s.length - binding.editTextPhoneNumberNew.selectionStart
                backspacingFlag = count > after
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable) {
                val phone = s.toString().replace("[^\\d]".toRegex(), "")

                if (!editedFlag) {
                    when {
                        phone.length >= 6 && !backspacingFlag -> {
                            editedFlag = true
                            val ans = "(${phone.substring(0, 3)}) ${phone.substring(3, 6)}-${phone.substring(6)}"
                            binding.editTextPhoneNumberNew.setText(ans)
                            binding.editTextPhoneNumberNew.setSelection(binding.editTextPhoneNumberNew.text.length - cursorComplement)
                        }
                        phone.length >= 3 && !backspacingFlag -> {
                            editedFlag = true
                            val ans = "(${phone.substring(0, 3)}) ${phone.substring(3)}"
                            binding.editTextPhoneNumberNew.setText(ans)
                            binding.editTextPhoneNumberNew.setSelection(binding.editTextPhoneNumberNew.text.length - cursorComplement)
                        }
                    }
                } else {
                    editedFlag = false
                }

                if (s.length > 1) {
                    binding.tvError.visibility = View.GONE
                    binding.rlPhone.background = ContextCompat.getDrawable(this@LoginMobileActivityNew, R.drawable.bg_edittext_border_color)
                }

                binding.ivCancel.visibility = if (s.isNotEmpty()) View.VISIBLE else View.GONE
            }
        })
    }

    // ─────────────────────────────────────────────────────────────
    // LOGIN BUTTON / VALIDATION (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun onLoginButtonClicked() {
        Utils.hideSoftKeyboard(this, binding.editTextPhoneNumberNew)

        val mobNumber = binding.editTextPhoneNumberNew.text.toString()
        val phoneNumber = mobNumber.replace("[^0-9]".toRegex(), "")
        val countryCode = getCountryCodeSelected()

        if (TextUtils.isEmpty(countryCode)) {
            Toast.makeText(this, getString(R.string.please_select_country_code), Toast.LENGTH_SHORT).show()
            return
        }

        when {
            phoneNumber.isEmpty() -> showPhoneError()
            phoneNumber.length > 10 -> showPhoneError()
            phoneNumber.length < 9 -> showPhoneError()
            else -> {
                if (Utils.checkIfOnlyDigits(phoneNumber)) {
                    var validatedPhone = Utils.retrievePhoneNumberTenChars(phoneNumber, countryCode)
                    if (!Utils.validPhoneNumber(validatedPhone)) {
                        binding.editTextPhoneNumberNew.requestFocus()
                    } else {
                        val phoneNumberOnly = validatedPhone
                        if (validatedPhone.isNotEmpty() && validatedPhone[0] == '0') {
                            validatedPhone = validatedPhone.substring(1)
                        }
                        val fullPhoneNumber = countryCode + validatedPhone

                        handlePhoneSubmit(fullPhoneNumber, countryCode, phoneNumberOnly, mobNumber)
                    }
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
                finish()
            }
            fromScreen.equals(getString(R.string.request_credits), ignoreCase = true) -> {
                Preferences.save(this, Preferences.CreditUserName, phoneNumber)
                Preferences.save(this, Preferences.CreditUserNumber, phoneNumber)
                finish()
            }
            else -> {
                callGenerateOtp(phoneNumber, countryCode, phoneNumberOnly, mobNumber)
            }
        }
    }

    private fun showPhoneError() {
        binding.editTextPhoneNumberNew.requestFocus()
        binding.tvError.visibility = View.VISIBLE
        binding.rlPhone.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
    }

    private fun getCountryCodeSelected(): String {
        return binding.tvCountryCode.text.toString()
    }

    // ─────────────────────────────────────────────────────────────
    // GENERATE OTP VIA VIEWMODEL (replaces old apiGenerateLoginOtp)
    // ─────────────────────────────────────────────────────────────

    private fun callGenerateOtp(
        phoneNumber: String,
        countryCode: String,
        phoneNumberOnly: String,
        mobNumber: String
    ) {
        if (!MyApplication.getInstance().isOnline) return

        binding.pdLoadingView.visibility = View.VISIBLE
        binding.txtContinue.visibility = View.GONE
        binding.btnPhoneLogin.isClickable = false

        val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""

        // Store extras for navigation on success
        pendingPhoneNumber = phoneNumber
        pendingCountryCode = countryCode
        pendingPhoneNumberOnly = phoneNumberOnly
        pendingMobNumber = mobNumber

        viewModel.generateLoginOtp(phoneNumber, countryCode, lat, lng)
    }

    // Temporary fields for storing navigation data between API call and response
    private var pendingPhoneNumber = ""
    private var pendingCountryCode = ""
    private var pendingPhoneNumberOnly = ""
    private var pendingMobNumber = ""

    private fun observeOtpState() {
        viewModel.otpState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Generating OTP...")
                }

                is BaseResult.Success -> {
                    handleOtpSuccess(result.data)
                }

                is BaseResult.Error -> {
                    Log.e(TAG, "OTP error: ${result.message}")
                    resetLoadingState()
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun handleOtpSuccess(response: com.inride.client.Models.LoginResponse) {
        when {
            response.flag == ApiResponseFlags.ACTION_COMPLETE.getOrdinal() -> {
                val intent = Intent(this, OTPConfirmScreenNew::class.java).apply {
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
                somethingWentWrongDialog()
            }

            else -> {
                binding.editTextPhoneNumberNew.requestFocus()
                binding.editTextPhoneNumberNew.error = getString(R.string.invalid_phone_error)
                resetLoadingState()
            }
        }
    }

    private fun resetLoadingState() {
        binding.pdLoadingView.visibility = View.GONE
        binding.txtContinue.visibility = View.VISIBLE
        binding.btnPhoneLogin.isClickable = true
    }

    // ─────────────────────────────────────────────────────────────
    // LOCATION (mirrors old code)
    // ─────────────────────────────────────────────────────────────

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

    fun fetchCurrentLatLong() {
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            displayLocationSettingsRequest()
        }

        val fineGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (fineGranted && coarseGranted) {
            when {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> {
                    SingleShotLocationProvider.requestSingleUpdate(this) { location ->
                        Log.d(TAG, "Location: $location")
                        handleLocation(location)
                    }
                }
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> {
                    SingleShotLocationProvider.requestSingleUpdate(this) { location ->
                        Log.d(TAG, "Location: $location")
                        handleLocation(location)
                    }
                }
                else -> {
                    Toast.makeText(this, "Please enable GPS for better result", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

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
                    Log.i(TAG, "All location settings satisfied.")
                }
                LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> {
                    try {
                        status.startResolutionForResult(this@LoginMobileActivityNew, REQUEST_LOCATION_SETTINGS)
                    } catch (e: IntentSender.SendIntentException) {
                        Log.i(TAG, "PendingIntent unable to execute request.")
                    }
                }
                LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> {
                    Log.i(TAG, "Location settings inadequate, cannot be fixed here.")
                }
            }
        }
    }

    private fun handleLocation(location: SingleShotLocationProvider.GPSCoordinates?) {
        Log.e(TAG, "lat: ${location?.latitude}")
        if (location != null) {
            Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
            Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
        } else {
            // Retry after delay (mirrors old Thread.sleep behavior but non-blocking)
            binding.editTextPhoneNumberNew.postDelayed({ fetchCurrentLatLong() }, 2000)
        }
    }

    private fun showPermissionRationaleDialog() {
        AlertDialog.Builder(this)
            .setMessage("These permissions are mandatory for the application. Please allow access.")
            .setPositiveButton("OK") { _, _ ->
                permissionLauncher.launch(
                    permissionsRejected.toTypedArray()
                )
            }
            .setNegativeButton("Cancel", null)
            .create()
            .show()
    }

    // ─────────────────────────────────────────────────────────────
    // COUNTRY PICKER CALLBACK
    // ─────────────────────────────────────────────────────────────

    override fun onSelectCountry(country: Country) {
        binding.tvCountryCode.text = country.dialCode
        binding.ivFlag.setImageResource(country.flag)
    }

    // ─────────────────────────────────────────────────────────────
    // ACTIVITY RESULT (for location settings dialog)
    // ─────────────────────────────────────────────────────────────

    @Deprecated("Use ActivityResultContracts")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_LOCATION_SETTINGS) {
            fetchCurrentLatLong()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.pdLoadingView.visibility = View.GONE
        binding.txtContinue.visibility = View.VISIBLE
        binding.btnPhoneLogin.isClickable = true
    }
}
