package com.inride.client.presentation.placepicker

import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.google.android.gms.common.api.Status
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.AutocompleteSupportFragment
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocaleHelper
import com.inride.client.core.util.setSafeOnClickListener
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.lookingfordriver.LookingForDriverActivity
import com.inride.client.presentation.activity.SessionExpiredActivity
import com.inride.client.presentation.placepicker.legacy.Constants
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityConfirmPickupPickerBinding
import com.inride.client.presentation.placepicker.legacy.MapType
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Arrays

/**
 * MVVM + Hilt replacement for ConfirmPickupPickerActivity.
 * Old ConfirmPickupPickerActivity remains UNTOUCHED.
 */
@AndroidEntryPoint
class ConfirmPickupPickerActivity : BaseActivity(), OnMapReadyCallback {

    override val logger = AppLogger.create<ConfirmPickupPickerActivity>()

    private lateinit var binding: ActivityConfirmPickupPickerBinding
    private val viewModel: ConfirmPickupViewModel by viewModels()

    private lateinit var map: GoogleMap
    private var placeAutocomplete: AutocompleteSupportFragment? = null
    private var googleApiKey: String? = null
    private var searchBarEnable: Boolean = false

    private var destinationLatitude = Constants.DEFAULT_LATITUDE
    private var destinationLongitude = Constants.DEFAULT_LONGITUDE
    private var destinationName = ""
    private var sourceName = ""
    private var latitude = Constants.DEFAULT_LATITUDE
    private var longitude = Constants.DEFAULT_LONGITUDE
    private var initLatitude = Constants.DEFAULT_LATITUDE
    private var initLongitude = Constants.DEFAULT_LONGITUDE
    private var showLatLong = true
    private var zoom = Constants.DEFAULT_ZOOM
    private var sourceZoom = Constants.SOURCE_ZOOM
    private var addressRequired: Boolean = true
    private var shortAddress = ""
    private var fullAddress = ""
    private var hideMarkerShadow = false
    private var markerDrawableRes: Int = -1
    private var markerColorRes: Int = -1
    private var fabColorRes: Int = -1
    private var primaryTextColorRes: Int = -1
    private var secondaryTextColorRes: Int = -1
    private var bottomViewColorRes: Int = -1
    private var mapRawResourceStyleRes: Int = -1
    private var mapType: MapType = MapType.NORMAL
    private var onlyCoordinates: Boolean = false
    private var hideLocationButton: Boolean = false
    private var disableMarkerAnimation: Boolean = false
    private var isSource: Boolean = false
    private var confirmETA: String = ""
    private var confirmPrice: String = ""
    private var sourcePlace: String = ""

    private var regionID: String = ""
    private var vehicleType: String = ""
    private var newFare: String = ""
    private var vehicleTax: String = ""
    private var regionFare: String = ""

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConfirmPickupPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getIntentData()

        if (searchBarEnable) {
            showSearchBar()
        }

        bindViews()

        latitude = Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDouble()
        longitude = Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDouble()
        destinationLatitude = Preferences.get(this, Preferences.KEY_DESTINATION_LAT).toDouble()
        destinationLongitude = Preferences.get(this, Preferences.KEY_DESTINATION_LONG).toDouble()
        destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME)
        sourceName = Preferences.get(this, Preferences.KEY_SOURCE_NAME)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.myLocationButton.setSafeOnClickListener {
            if (this::map.isInitialized) {
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(initLatitude, initLongitude), zoom
                    )
                )
            }
        }

        setIntentCustomization()
        observeViewModel()
    }

    // ─────────────────────────────────────────────────────────────
    // SEARCH BAR (Places Autocomplete)
    // ─────────────────────────────────────────────────────────────

    private fun showSearchBar() {
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, googleApiKey!!)
        }

        binding.searchBarCardView.visibility = View.VISIBLE
        placeAutocomplete = supportFragmentManager.findFragmentById(R.id.place_autocomplete)
                as AutocompleteSupportFragment

        placeAutocomplete?.setPlaceFields(
            Arrays.asList(
                Place.Field.ID,
                Place.Field.NAME,
                Place.Field.LAT_LNG,
                Place.Field.ADDRESS,
                Place.Field.ADDRESS_COMPONENTS
            )
        )
        placeAutocomplete?.setOnPlaceSelectedListener(object : PlaceSelectionListener {
            override fun onPlaceSelected(place: Place) {
                latitude = place.latLng!!.latitude
                longitude = place.latLng!!.longitude
                callGeoCode(latitude, longitude)

                map.clear()
                map.setOnMapLoadedCallback {
                    setPlaceDetails(latitude, longitude, Utils.shorAddres(shortAddress), fullAddress)
                    val targetZoom = if (isSource) sourceZoom else zoom
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), targetZoom))
                }
            }

            override fun onError(error: Status) {
                logger.d("Place selection error: $error")
            }
        })
    }

    // ─────────────────────────────────────────────────────────────
    // BIND VIEWS
    // ─────────────────────────────────────────────────────────────

    private fun bindViews() {
        binding.tvConfirmEta.text = "$confirmETA ${resources.getString(R.string.min)}"
        binding.tvConfirmPrice.text = confirmPrice
        binding.tvPickupLocation.text = sourcePlace
        binding.btnConfirmDestination.text =
            if (isSource) getString(R.string.confirm_location) else getString(R.string.confirm_destination)

        binding.btnBack.setSafeOnClickListener { finish() }
        binding.btnConfirmDestination.setSafeOnClickListener { callRideRequest() }
    }

    // ─────────────────────────────────────────────────────────────
    // INTENT DATA
    // ─────────────────────────────────────────────────────────────

    private fun getIntentData() {
        latitude = intent.getDoubleExtra(Constants.INITIAL_LATITUDE_INTENT, Constants.DEFAULT_LATITUDE)
        longitude = intent.getDoubleExtra(Constants.INITIAL_LONGITUDE_INTENT, Constants.DEFAULT_LONGITUDE)
        initLatitude = latitude
        initLongitude = longitude
        showLatLong = intent.getBooleanExtra(Constants.SHOW_LAT_LONG_INTENT, false)
        addressRequired = intent.getBooleanExtra(Constants.ADDRESS_REQUIRED_INTENT, true)
        hideMarkerShadow = intent.getBooleanExtra(Constants.HIDE_MARKER_SHADOW_INTENT, false)
        zoom = intent.getFloatExtra(Constants.INITIAL_ZOOM_INTENT, Constants.DEFAULT_ZOOM)
        markerDrawableRes = intent.getIntExtra(Constants.MARKER_DRAWABLE_RES_INTENT, -1)
        markerColorRes = intent.getIntExtra(Constants.MARKER_COLOR_RES_INTENT, -1)
        fabColorRes = intent.getIntExtra(Constants.FAB_COLOR_RES_INTENT, -1)
        primaryTextColorRes = intent.getIntExtra(Constants.PRIMARY_TEXT_COLOR_RES_INTENT, -1)
        secondaryTextColorRes = intent.getIntExtra(Constants.SECONDARY_TEXT_COLOR_RES_INTENT, -1)
        bottomViewColorRes = intent.getIntExtra(Constants.BOTTOM_VIEW_COLOR_RES_INTENT, -1)
        mapRawResourceStyleRes = intent.getIntExtra(Constants.MAP_RAW_STYLE_RES_INTENT, -1)
        mapType = intent.getSerializableExtra(Constants.MAP_TYPE_INTENT) as MapType
        onlyCoordinates = intent.getBooleanExtra(Constants.ONLY_COORDINATES_INTENT, false)
        googleApiKey = intent.getStringExtra(Constants.GOOGLE_API_KEY)
        searchBarEnable = intent.getBooleanExtra(Constants.SEARCH_BAR_ENABLE, false)
        hideLocationButton = intent.getBooleanExtra(Constants.HIDE_LOCATION_BUTTON, false)
        disableMarkerAnimation = intent.getBooleanExtra(Constants.DISABLE_MARKER_ANIMATION, false)
        isSource = intent.getBooleanExtra(Constants.IS_SOURCE, false)
        confirmETA = intent.getStringExtra(Constants.CONFIRM_ETA) ?: ""
        confirmPrice = intent.getStringExtra(Constants.CONFIRM_PRICE) ?: ""
        sourcePlace = intent.getStringExtra(Constants.SOURCE_PLACE) ?: ""

        regionID = intent.getStringExtra("regionID") ?: ""
        vehicleType = intent.getStringExtra("vehicleType") ?: ""
        newFare = intent.getStringExtra("newFare") ?: ""
        vehicleTax = intent.getStringExtra("vehicleTax") ?: ""
        regionFare = intent.getStringExtra("regionFare") ?: ""
    }

    // ─────────────────────────────────────────────────────────────
    // CUSTOMIZATION
    // ─────────────────────────────────────────────────────────────

    private fun setIntentCustomization() {
        binding.markerShadowImageView.visibility = if (hideMarkerShadow) View.GONE else View.VISIBLE
        if (markerColorRes != -1) {
            binding.markerImageView.setColorFilter(ContextCompat.getColor(this, markerColorRes))
        }
        if (markerDrawableRes != -1) {
            binding.markerImageView.setImageDrawable(ContextCompat.getDrawable(this, markerDrawableRes))
        }
        if (fabColorRes != -1) {
            binding.myLocationButton.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(this, fabColorRes))
        }
        if (primaryTextColorRes != -1) {
            binding.tvPickupLocation.setTextColor(ContextCompat.getColor(this, primaryTextColorRes))
        }
        if (secondaryTextColorRes != -1) {
            binding.tvPickupLocation.setTextColor(ContextCompat.getColor(this, secondaryTextColorRes))
        }
        if (bottomViewColorRes != -1) {
            binding.infoLayout.setBackgroundColor(ContextCompat.getColor(this, bottomViewColorRes))
        }
        binding.myLocationButton.visibility = if (hideLocationButton) View.INVISIBLE else View.VISIBLE
    }

    // ─────────────────────────────────────────────────────────────
    // MAP READY
    // ─────────────────────────────────────────────────────────────

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.isMyLocationEnabled = false
        map.uiSettings.isMyLocationButtonEnabled = false

        map.setOnCameraMoveStartedListener {
            binding.markerShadowImageView.visibility = View.VISIBLE
            if (binding.markerImageView.translationY == 0f && !disableMarkerAnimation) {
                binding.markerImageView.animate()
                    .translationY(-75f)
                    .setInterpolator(OvershootInterpolator())
                    .setDuration(250)
                    .start()
            }
        }

        map.setOnCameraIdleListener {
            binding.markerShadowImageView.visibility = View.GONE
            if (!disableMarkerAnimation) {
                binding.markerImageView.animate()
                    .translationY(0f)
                    .setInterpolator(OvershootInterpolator())
                    .setDuration(250)
                    .start()
            }

            showLoadingBottomDetails()
            val latLng = map.cameraPosition.target
            latitude = latLng.latitude
            longitude = latLng.longitude
            callGeoCode(latitude, longitude)
        }

        val targetZoom = if (isSource) sourceZoom else zoom
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), targetZoom))

        if (mapRawResourceStyleRes != -1) {
            map.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, mapRawResourceStyleRes))
        }

        map.mapType = when (mapType) {
            MapType.NORMAL -> GoogleMap.MAP_TYPE_NORMAL
            MapType.SATELLITE -> GoogleMap.MAP_TYPE_SATELLITE
            MapType.HYBRID -> GoogleMap.MAP_TYPE_HYBRID
            MapType.TERRAIN -> GoogleMap.MAP_TYPE_TERRAIN
            MapType.NONE -> GoogleMap.MAP_TYPE_NONE
            else -> GoogleMap.MAP_TYPE_NORMAL
        }
    }

    // ─────────────────────────────────────────────────────────────
    // UI HELPERS
    // ─────────────────────────────────────────────────────────────

    private fun showLoadingBottomDetails() {
        binding.tvPickupLocation.text = ""
        binding.progressBarPlace.visibility = View.VISIBLE
    }

    private fun setPlaceDetails(lat: Double, lng: Double, short: String, full: String) {
        if (lat == -1.0 || lng == -1.0) {
            binding.tvPickupLocation.text = ""
            binding.progressBarPlace.visibility = View.VISIBLE
            return
        }

        Preferences.save(this, Preferences.KEY_SOURCE_LAT, lat.toString())
        Preferences.save(this, Preferences.KEY_SOURCE_LONG, lng.toString())

        binding.progressBarPlace.visibility = View.INVISIBLE
        binding.tvPickupLocation.text = Utils.shorAddres(short)
    }

    private fun generateFinalAddress(address: String): String {
        val s = address.split(",")
        return when {
            s.size >= 3 -> s[1] + "," + s[2]
            s.size == 2 -> s[1]
            else -> s[0]
        }
    }

    // ─────────────────────────────────────────────────────────────
    // API CALLS (via ViewModel)
    // ─────────────────────────────────────────────────────────────

    private fun callGeoCode(lat: Double, lng: Double) {
        binding.tvPickupLocation.text = ""
        binding.tvPickupLocation.setHint(R.string.getting_address)

        if (MyApplication.getInstance().isOnline()) {
            val locale = LocaleHelper.getLanguage(MyApplication.getInstance()) ?: ""
            viewModel.geoCode(lat.toString(), lng.toString(), locale)
        }
    }

    private fun callRideRequest() {
        if (!MyApplication.getInstance().isOnline()) return

        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(this@ConfirmPickupPickerActivity, Preferences.ACCESS_TOKEN))
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("preferred_gender", "0")
            put("request_level", "0")
            put("reverse_bid", "0")
            put("duplicate_flag", "0")
            put("preferred_payment_mode", "1")
            put("is_driver_preference_enabled", "1")
            put("drop_location_address", fullAddress)
            put("current_latitude", Preferences.get(this@ConfirmPickupPickerActivity, Preferences.KEY_SOURCE_LAT))
            put("current_longitude", Preferences.get(this@ConfirmPickupPickerActivity, Preferences.KEY_SOURCE_LONG))
            put("latitude", Preferences.get(this@ConfirmPickupPickerActivity, Preferences.KEY_SOURCE_LAT))
            put("longitude", Preferences.get(this@ConfirmPickupPickerActivity, Preferences.KEY_SOURCE_LONG))
            put("op_drop_latitude", Preferences.get(this@ConfirmPickupPickerActivity, Preferences.KEY_DESTINATION_LAT))
            put("op_drop_longitude", Preferences.get(this@ConfirmPickupPickerActivity, Preferences.KEY_DESTINATION_LONG))
            put("drop_location_address", Preferences.get(this@ConfirmPickupPickerActivity, Preferences.KEY_DESTINATION_NAME))
            put("customer_app_fare_with_vat", newFare)
            put("customer_app_fare", regionFare)
            put("coupon_to_apply", Preferences.get(this@ConfirmPickupPickerActivity, Preferences.PROMOTION_ID))
            put("customer_vat", vehicleTax)
            put("region_id", regionID)
            put("vehicle_type", vehicleType)
            put("driver_fare_factor", "1.0")
            put("customer_fare_factor", "1.0")
            HomeUtil().putDefaultParams(this)
        }
        logger.i("FindADriver-Prams: ${JSONObject(params as Map<*, *>)}")
        viewModel.requestARide(params)
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.geoCodeState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> { /* loading handled inline */ }
                is BaseResult.Success -> {
                    try {
                        val mObj = JSONObject(result.data.toString())
                        fullAddress = mObj.getString("display_name")
                        shortAddress = generateFinalAddress(fullAddress).trim()

                        Preferences.save(this, Preferences.KEY_SOURCE_NAME, fullAddress)
                        binding.tvPickupLocation.text = fullAddress
                        setPlaceDetails(latitude, longitude, shortAddress, fullAddress)
                    } catch (e: Exception) {
                        logger.e("geoCodeState parse error", e)
                    }
                }
                is BaseResult.Error -> {
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        viewModel.rideState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> { /* could show progress */ }
                is BaseResult.Success -> handleRideResponse(result.data)
                is BaseResult.Error -> {
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun handleRideResponse(data: com.inride.client.domain.models.RequestRideModel?) {
        if (data == null) return
        try {
            when (data.flag) {
                105 -> {
                    val intent = Intent(this, LookingForDriverActivity::class.java).apply {
                        putExtra("session_id", data.sessionId.toString())
                    }
                    startActivity(intent)
                }
                101, 401 -> logoutUser()
                103 -> errorDialog(data.error ?: "")
                755 -> outstandingDialog(data.message ?: "")
                408 -> somethingWentWrongDialog()
            }
        } catch (e: Exception) {
            logger.e("Exception occurred", e)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DIALOGS (mirrors old activity)
    // ─────────────────────────────────────────────────────────────

    private fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            runOnUiThread {
                val intent = Intent(this, SessionExpiredActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            }
        } catch (e: Exception) {
            logger.e("Exception occurred", e)
        }
    }

    private fun errorDialog(message: String) {
        try {
            runOnUiThread {
                AlertDialog.Builder(this)
                    .setMessage(message)
                    .setTitle(getString(R.string.alert))
                    .setCancelable(false)
                    .setPositiveButton(getString(R.string.ok)) { dialog, _ ->
                        dialog.dismiss()
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    }
                    .create()
                    .show()
            }
        } catch (e: Exception) {
            logger.e("Exception occurred", e)
        }
    }

    private fun outstandingDialog(message: String) {
        try {
            runOnUiThread {
                AlertDialog.Builder(this)
                    .setMessage(message)
                    .setTitle(getString(R.string.alert))
                    .setCancelable(false)
                    .setPositiveButton(getString(R.string.ok)) { dialog, _ ->
                        dialog.dismiss()
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    }
                    .create()
                    .show()
            }
        } catch (e: Exception) {
            logger.e("Exception occurred", e)
        }
    }
}
