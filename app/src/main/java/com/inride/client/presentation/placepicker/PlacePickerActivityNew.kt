package com.inride.client.presentation.placepicker

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.RequiresPermission
import androidx.constraintlayout.widget.ConstraintLayout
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
import com.inride.client.core.util.LocaleHelper
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.placepicker.legacy.Constants
import com.inride.client.core.common.MapStateListener
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.TouchableMapFragment
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityPlacePickerBinding
import com.inride.client.presentation.placepicker.legacy.MapType
import com.inride.client.core.receiver.MyReceiver
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Arrays

/**
 * MVVM + Hilt replacement for PlacePickerActivity.
 * Old PlacePickerActivity remains UNTOUCHED.
 */
@AndroidEntryPoint
class PlacePickerActivityNew : BaseActivity(), OnMapReadyCallback {

    companion object {
        private const val TAG = "PlacePickerActivityNew"
    }

    private lateinit var binding: ActivityPlacePickerBinding
    private val viewModel: PlacePickerViewModel by viewModels()

    private lateinit var map: GoogleMap
    private var placeAutocomplete: AutocompleteSupportFragment? = null
    private var googleApiKey: String? = null
    private var searchBarEnable: Boolean = false

    private var shimmerViewLayout: ConstraintLayout? = null
    private var mapTouchFragment: TouchableMapFragment? = null
    private var mReceiver: BroadcastReceiver? = null

    private var latitude = Constants.DEFAULT_LATITUDE
    private var longitude = Constants.DEFAULT_LONGITUDE
    private var destinationLatitude = Constants.DEFAULT_LATITUDE
    private var destinationLongitude = Constants.DEFAULT_LONGITUDE
    private var initLatitude = Constants.DEFAULT_LATITUDE
    private var initLongitude = Constants.DEFAULT_LONGITUDE
    private var newLatitude = Constants.DEFAULT_LATITUDE
    private var newLongitude = Constants.DEFAULT_LONGITUDE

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
    private var isSource: Int = 0
    private var isEditDestination: Boolean = false
    private var newFullAddress: String = ""
    private var newShortAddress: String = ""

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        setStatusBarColor()
        super.onCreate(savedInstanceState)
        binding = ActivityPlacePickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getIntentData()

        mReceiver = MyReceiver(this)
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        if (searchBarEnable) {
            showSearchBar()
        }

        // shimmer_view_dialog is root id of included bottom_dialog_shimmer layout
        shimmerViewLayout = findViewById(R.id.shimmer_view_dialog)

        mapTouchFragment =
            supportFragmentManager.findFragmentById(R.id.map) as? TouchableMapFragment

        bindViews()

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        setupMyLocationButton()
        setIntentCustomization()
        observeViewModel()
    }

    // ─────────────────────────────────────────────────────────────
    // STATUS BAR
    // ─────────────────────────────────────────────────────────────

    private fun setStatusBarColor() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            window.statusBarColor = ContextCompat.getColor(this, R.color.white)
            window.navigationBarColor = Color.WHITE
        }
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
        isSource = intent.getIntExtra(Constants.IS_SOURCE, 0)
        isEditDestination = intent.getBooleanExtra(Constants.IS_EditDestination, false)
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
                val targetZoom = if (isSource == 1) sourceZoom else zoom
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), targetZoom))
            }

            override fun onError(error: Status) {
                Log.d(TAG, error.toString())
            }
        })
    }

    // ─────────────────────────────────────────────────────────────
    // BIND VIEWS
    // ─────────────────────────────────────────────────────────────

    private fun bindViews() {
        when {
            // Edit destination flow from arriving screen — show "Confirm DropOff Location"
            isEditDestination -> {
                binding.markerImageView.setImageResource(R.drawable.ic_destination_pin)
                binding.btnConfirmDestination.text = getString(R.string.cnf_drop)
            }
            isSource == 1 -> {
                binding.markerImageView.setImageResource(R.drawable.ic_source_pin)
                binding.btnConfirmDestination.text = getString(R.string.confirm_location)
            }
            isSource == 2 -> {
                binding.markerImageView.setImageResource(R.drawable.ic_destination_pin)
                binding.btnConfirmDestination.text = getString(R.string.confirm_destination)
            }
            else -> {
                binding.markerImageView.setImageResource(R.drawable.ic_destination_pin)
                binding.btnConfirmDestination.text = getString(R.string.saved_location)
            }
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnBackWhenNoInternet.setOnClickListener { finish() }
        binding.btnConfirmDestination.setOnClickListener { onConfirmDestination() }
    }

    private fun onConfirmDestination() {
        if (fullAddress.isNotEmpty()) {
            // Edit destination flow — always return result to the calling activity
            if (isEditDestination) {
                val returnIntent = Intent().apply {
                    putExtra("sourceLatitude", latitude)
                    putExtra("sourceLongitude", longitude)
                    putExtra("fullAddress", fullAddress)
                    putExtra("shortAddress", Utils.shorAddres(fullAddress))
                }
                setResult(RESULT_OK, returnIntent)
                finish()
                return
            }

            when (isSource) {
                1 -> {
                    val returnIntent = Intent().apply {
                        putExtra("sourceLatitude", latitude)
                        putExtra("sourceLongitude", longitude)
                        putExtra("fullAddress", fullAddress)
                        putExtra("shortAddress", Utils.shorAddres(fullAddress))
                    }
                    setResult(RESULT_OK, returnIntent)
                    finish()
                }
                2 -> {
                    // TODO: Replace with FindADriverActivityNew once migrated
                    try {
                        val findDriverClass = Class.forName("com.inride.client.presentation.activity.FindADriverActivity")
                        val navIntent = Intent(this, findDriverClass).apply {
                            putExtra("sourceLatitude", latitude)
                            putExtra("sourceLongitude", longitude)
                            putExtra("destinationLatitude", destinationLatitude)
                            putExtra("destinationLongitude", destinationLongitude)
                            putExtra("fullAddress", fullAddress)
                            putExtra("shortAddress", Utils.shorAddres(fullAddress))
                        }

                        Preferences.save(this, Preferences.KEY_SOURCE_LAT, latitude.toString())
                        Preferences.save(this, Preferences.KEY_SOURCE_LONG, longitude.toString())
                        Preferences.save(this, Preferences.KEY_DESTINATION_LAT, destinationLatitude.toString())
                        Preferences.save(this, Preferences.KEY_DESTINATION_LONG, destinationLongitude.toString())
                        Preferences.save(this, Preferences.KEY_DESTINATION_NAME, fullAddress)

                        startActivity(navIntent)
                    } catch (e: ClassNotFoundException) {
                        Log.e("PlacePickerActivityNew", "FindADriverActivity not available yet", e)
                        Toast.makeText(this, "Feature coming soon", Toast.LENGTH_SHORT).show()
                    }
                }
                else -> {
                    val returnIntent = Intent().apply {
                        putExtra("sourceLatitude", latitude)
                        putExtra("sourceLongitude", longitude)
                        putExtra("fullAddress", fullAddress)
                        putExtra("shortAddress", Utils.shorAddres(fullAddress))
                    }
                    setResult(RESULT_OK, returnIntent)
                    finish()
                }
            }
        } else {
            Toast.makeText(this, R.string.no_address, Toast.LENGTH_LONG).show()
            val returnIntent = Intent().apply {
                putExtra(Constants.ADDRESS_INTENT, "")
            }
            setResult(RESULT_CANCELED, returnIntent)
            finish()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MY LOCATION BUTTON
    // ─────────────────────────────────────────────────────────────

    private fun setupMyLocationButton() {
        binding.myLocationButton.setOnClickListener {
            val currentLatitude = Preferences.get(this, Preferences.KEY_LATITUDE).toDouble()
            val currentLongitude = Preferences.get(this, Preferences.KEY_LONGITUDE).toDouble()

            if (this::map.isInitialized) {
                val targetZoom = if (isSource == 1) sourceZoom else zoom
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(currentLatitude, currentLongitude),
                        targetZoom
                    ), 300, null
                )
            }
        }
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
            binding.textViewPlaceName.setTextColor(ContextCompat.getColor(this, primaryTextColorRes))
        }
        if (secondaryTextColorRes != -1) {
            binding.textViewPlaceAddress.setTextColor(ContextCompat.getColor(this, secondaryTextColorRes))
        }
        binding.myLocationButton.visibility = if (hideLocationButton) View.INVISIBLE else View.VISIBLE
    }

    // ─────────────────────────────────────────────────────────────
    // MAP READY
    // ─────────────────────────────────────────────────────────────

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.isMyLocationEnabled = false
        map.uiSettings.isMyLocationButtonEnabled = false

        map.setOnCameraMoveStartedListener {
            binding.markerShadowImageView.visibility = View.VISIBLE
            if (binding.markerImageView.translationY == 0f && !disableMarkerAnimation) {
                binding.markerImageView.animate()
                    .translationY(-25f)
                    .setInterpolator(OvershootInterpolator())
                    .setDuration(250)
                    .start()
            }
        }

        val currentLatitude = Preferences.get(this, Preferences.KEY_LATITUDE).toDouble()
        val currentLongitude = Preferences.get(this, Preferences.KEY_LONGITUDE).toDouble()

        object : MapStateListener(map, mapTouchFragment!!, this@PlacePickerActivityNew) {
            override fun onMapTouched() {}
            override fun onMapReleased() {}
            override fun onMapUnsettled() {}
            override fun onMapSettled() {
                val dis =  Utils.distanceFrom_in_Km(
                    currentLatitude, currentLongitude,
                    map.cameraPosition.target.latitude,
                    map.cameraPosition.target.longitude
                )
                Log.e("cameramoveeee", "testset$dis")
                binding.myLocationButton.visibility = View.VISIBLE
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
            setPlaceDetails(latitude, longitude, shortAddress, fullAddress)
        }

        when (isSource) {
            1 -> {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), Constants.DEFAULT_SOURCE_ZOOM))
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), Constants.SOURCE_ZOOM),
                    400, null
                )
            }
            2 -> {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), Constants.DEFAULT_ZOOM_ANIMATION))
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), zoom),
                    400, null
                )
            }
            else -> {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), sourceZoom))
            }
        }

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
        binding.textViewPlaceName.text = ""
        binding.textViewPlaceAddress.text = ""
        binding.progressBarPlace.visibility = View.VISIBLE
    }

    private fun setPlaceDetails(lat: Double, lng: Double, short: String, full: String) {
        shimmerViewLayout?.visibility = View.VISIBLE
        binding.infoLayoutView.visibility = View.GONE

        if (lat == -1.0 || lng == -1.0) {
            binding.textViewPlaceName.text = ""
            binding.textViewPlaceAddress.text = ""
            binding.progressBarPlace.visibility = View.VISIBLE
            return
        }
        binding.progressBarPlace.visibility = View.INVISIBLE

        binding.textViewPlaceName.text = if (short.isEmpty()) "Dropped Pin" else Utils.shorAddres(short)
        binding.textViewPlaceAddress.text = full
        callGetCurrentCity(lat, lng)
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
        binding.textViewPlaceName.text = ""
        binding.textViewPlaceAddress.visibility = View.VISIBLE
        binding.textViewPlaceAddress.text = ""
        binding.textViewPlaceAddress.setHint(R.string.getting_address)

        if (MyApplication.getInstance().isOnline()) {
            val locale = LocaleHelper.getLanguage(MyApplication.getInstance()) ?: ""
            viewModel.geoCode(lat.toString(), lng.toString(), locale)
        } else {
            Toast.makeText(this, getString(R.string.connection_lost_please_try_again), Toast.LENGTH_SHORT).show()
        }
    }

    private fun callGetCurrentCity(lat: Double, lng: Double) {
        if (!MyApplication.getInstance().isOnline()) return

        destinationLatitude = 0.0
        destinationLongitude = 0.0

        binding.progressBarPlace.visibility = View.VISIBLE

        val params = HashMap<String, String>().apply {
            put("access_token", Preferences.get(this@PlacePickerActivityNew, Preferences.ACCESS_TOKEN))
            when (isSource) {
                1 -> {
                    put("to_lat", lat.toString())
                    put("to_long", lng.toString())
                }
                2 -> {
                    newLatitude = lat
                    newLongitude = lng
                    put("from_lat", initLatitude.toString())
                    put("from_long", initLongitude.toString())
                    put("to_lat", lat.toString())
                    put("to_long", lng.toString())
                }
                else -> {
                    put("to_lat", lat.toString())
                    put("to_long", lng.toString())
                }
            }
        }
        viewModel.getCurrentCity(params)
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
                        setPlaceDetails(latitude, longitude, shortAddress, fullAddress)
                    } catch (e: Exception) {
                        e.printStackTrace()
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

        viewModel.cityState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> { /* loading handled inline */ }
                is BaseResult.Success -> handleCityResponse(result.data)
                is BaseResult.Error -> {
                    binding.progressBarPlace.visibility = View.GONE
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun handleCityResponse(data: com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel?) {
        shimmerViewLayout?.visibility = View.GONE
        binding.infoLayoutView.visibility = View.VISIBLE
        binding.progressBarPlace.visibility = View.GONE

        try {
            if (data == null) return

            when (data.flag) {
                143 -> {
                    destinationLatitude = latitude
                    destinationLongitude = longitude

                    binding.llShowLocationRegion.visibility = View.INVISIBLE
                    binding.llSuccess.visibility = View.VISIBLE
                    binding.textViewPlaceAddress.visibility = View.GONE

                    if (isSource == 2) {
                        val fromAddress = data.fromAddressName
                        newFullAddress = fromAddress ?: ""
                        newShortAddress = fromAddress ?: ""
                        try {
                            fullAddress = fromAddress ?: ""
                            binding.textViewPlaceName.text = fromAddress
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    if (isSource == 1) {
                        try {
                            val address = data.toAddressName
                            binding.textViewPlaceName.text = address
                            fullAddress = address ?: ""
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    } else {
                        try {
                            val address = data.toAddressName
                            binding.textViewPlaceName.text = address
                            fullAddress = address ?: ""
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                151 -> {
                    binding.llSuccess.visibility = View.INVISIBLE
                    binding.llShowLocationRegion.visibility = View.VISIBLE
                    binding.textMessage.text = getString(R.string.bee_not_available)
                    binding.txtSubtext.text = getString(R.string.bee_select_another_resion)
                    binding.btnConfirmRegiondestination.text = when (isSource) {
                        1 -> getString(R.string.confirm_location)
                        2 -> getString(R.string.confirm_destination)
                        else -> "Saved Location"
                    }
                }

                else -> {
                    // Fallback — show region unavailable
                    binding.llShowLocationRegion.visibility = View.VISIBLE
                    binding.llSuccess.visibility = View.INVISIBLE
                    binding.progressBarPlace.visibility = View.GONE
                    binding.textMessage.text = getString(R.string.bee_not_available)
                    binding.txtSubtext.text = getString(R.string.bee_select_another_resion)
                    binding.btnConfirmRegiondestination.text = when (isSource) {
                        1 -> getString(R.string.confirm_location)
                        2 -> getString(R.string.confirm_destination)
                        else -> getString(R.string.saved_location)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            binding.llShowLocationRegion.visibility = View.VISIBLE
            binding.llSuccess.visibility = View.INVISIBLE
            binding.progressBarPlace.visibility = View.GONE
            binding.textMessage.text = getString(R.string.bee_not_available)
            binding.txtSubtext.text = getString(R.string.bee_select_another_resion)
            binding.btnConfirmRegiondestination.text = when (isSource) {
                1 -> getString(R.string.confirm_location)
                2 -> getString(R.string.confirm_destination)
                else -> getString(R.string.saved_location)
            }
        }
    }
}
