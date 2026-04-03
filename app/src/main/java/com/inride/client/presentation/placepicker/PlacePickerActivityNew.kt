package com.inride.client.presentation.placepicker

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import android.os.Handler
import android.os.Looper
import androidx.activity.viewModels
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.core.content.ContextCompat
import com.google.android.gms.common.api.Status
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.Circle
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import android.location.Location
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.AutocompleteSupportFragment
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener
import com.inride.client.core.util.LocaleHelper
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.placepicker.legacy.Constants
import com.inride.client.core.common.MapStateListener
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.TouchableMapFragment
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.placepicker.legacy.MapType
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.home.ui.PlacePickerOverlay
import com.inride.client.presentation.home.ui.PlacePickerState
import com.inride.client.presentation.placepicker.ui.PlacePickerOverlayScreen
import com.inride.client.presentation.placepicker.ui.PlacePickerUiState
import com.inride.client.presentation.theme.InRideTheme
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Arrays


@AndroidEntryPoint
class PlacePickerActivityNew : BaseActivity(), OnMapReadyCallback {

    companion object {
        private const val TAG = "PlacePickerActivityNew"
        private const val REQUEST_SAVE_LOCATION = 2023
    }

    private val viewModel: PlacePickerViewModel by viewModels()

    private lateinit var map: GoogleMap
    private var mapTouchFragment: TouchableMapFragment? = null
    private var mReceiver: BroadcastReceiver? = null

    private var googleApiKey: String? = null
    private var searchBarEnable: Boolean = false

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
    private var isSavedLocation: Boolean = false
    private var newFullAddress: String = ""
    private var newShortAddress: String = ""
    private var customTitle: String? = null
    private var addressId: Int = 0
    private var addressType: String = ""
    private var initLat: Double = 0.0
    private var initLng: Double = 0.0
    private var radiusCircle: Circle? = null
    private val RADIUS_LIMIT = 120.0

    // ── Animation ───────────────────────────────────────────
    private var mapPlaceholder: ImageView? = null
    private var placeholderStartTime = 0L
    private val PLACEHOLDER_MIN_DISPLAY_MS = 1500L // minimum 1.5 seconds visible

    // ── Compose UI State ────────────────────────────────────
    private var uiState by mutableStateOf(PlacePickerUiState())

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────
    val placePickerState = PlacePickerState()

    override fun onCreate(savedInstanceState: Bundle?) {
        setStatusBarColor()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_place_picker_compose)

        getIntentData()

        mapPlaceholder = findViewById(R.id.mapPlaceholder)
        if (isSavedLocation) {
            startMapPlaceholderZoomOut()
        } else {
            mapPlaceholder?.visibility = View.GONE
        }

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        // Determine button text and panel title based on intent config
        val btnText = when {
            !customTitle.isNullOrBlank() -> customTitle!!
            isEditDestination -> getString(R.string.cnf_drop)
            isSource == 1 -> getString(R.string.confirm_location)
            isSource == 2 -> getString(R.string.confirm_destination)
            isSavedLocation -> getString(R.string.saved_location)
            else -> getString(R.string.confirm_location)
        }
        val panelTitle = when {
            !customTitle.isNullOrBlank() -> customTitle!!
            isSavedLocation -> getString(R.string.saved_location)
            else -> getString(R.string.confirm_location)
        }
        uiState = uiState.copy(buttonText = btnText, panelTitle = panelTitle)

        // Setup Compose overlay
        findViewById<ComposeView>(R.id.composeOverlay).apply {
            setViewTreeLifecycleOwner(this@PlacePickerActivityNew)
            setViewTreeSavedStateRegistryOwner(this@PlacePickerActivityNew)
        }.setContent {
//            placePickerState.isVisible = true
//            placePickerState.isLoading=false
//            InRideTheme {
//                PlacePickerOverlay(
//                    state = placePickerState,
//                    onBackClick = { finish() },
//                    onMyLocationClick = {moveToCurrentLocation() },
//                    onConfirmClick = { onConfirmDestination()  },
//                    onNoRegionConfirmClick = {  }
//                )
                PlacePickerOverlayScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onMyLocationClick = { moveToCurrentLocation() },
                    onConfirmClick = {
                        onConfirmDestination()
                    }
                )
          //  }
        }

        // Map
        mapTouchFragment =
            supportFragmentManager.findFragmentById(R.id.map) as? TouchableMapFragment
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        observeViewModel()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SAVE_LOCATION && resultCode == RESULT_OK) {
            // AddPlaceActivityNew saved successfully → propagate result back
            setResult(RESULT_OK)
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {}
    }

    // ─────────────────────────────────────────────────────────────
    // STATUS BAR
    // ─────────────────────────────────────────────────────────────

    private fun setStatusBarColor() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = ContextCompat.getColor(this, R.color.white)
        window.navigationBarColor = Color.WHITE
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
        isSavedLocation = intent.getBooleanExtra("isSavedLocation", false)
        addressId = intent.getIntExtra("address_id", 0)
        addressType = intent.getStringExtra("address_type") ?: ""
        customTitle = intent.getStringExtra("title")
        initLat = latitude
        initLng = longitude
        Log.d(TAG, "getIntentData: isSavedLocation=$isSavedLocation, isSource=$isSource, addressId=$addressId, addressType=$addressType, customTitle=$customTitle")
    }

    // ─────────────────────────────────────────────────────────────
    // MY LOCATION
    // ─────────────────────────────────────────────────────────────

    private fun moveToCurrentLocation() {
        val currentLatitude = Preferences.get(this, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: return
        val currentLongitude = Preferences.get(this, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: return

        if (this::map.isInitialized) {
            val targetZoom = if (isSource == 1) 17.0f else zoom
            map.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(currentLatitude, currentLongitude),
                    targetZoom
                ), 300, null
            )
        }
    }


    private fun onConfirmDestination() {
        Log.d(TAG, "onConfirmDestination: lat=$latitude, lng=$longitude, fullAddress='$fullAddress', isSavedLocation=$isSavedLocation, isSource=$isSource")
        // TODO: Remove debug toast after fixing flow
    //    Toast.makeText(this, "DEBUG: saved=$isSavedLocation src=$isSource addr=${fullAddress.take(20)}", Toast.LENGTH_LONG).show()

        if (isSource == 1 && uiState.isOutOfRange) {
            Toast.makeText(this, uiState.outOfRangeMessage, Toast.LENGTH_SHORT).show()
            return
        }

        // Fallback: if fullAddress is still empty but UI has an address, use that
        if (fullAddress.isEmpty() && uiState.placeAddress.isNotEmpty()) {
            Log.d(TAG, "onConfirmDestination: fullAddress was empty, using uiState.placeAddress='${uiState.placeAddress}'")
            fullAddress = uiState.placeAddress
        }

        if (fullAddress.isNotEmpty()) {
            // ── Saved-location flow: open AddPlaceScreen directly ──
            if (isSavedLocation) {
                Log.d(TAG, "onConfirmDestination: isSavedLocation=true → opening AddPlaceActivityNew")
                val saveIntent = Intent(this, AddPlaceActivityNew::class.java).apply {
                    putExtra("latitude", latitude)
                    putExtra("longitude", longitude)
                    putExtra("fulladdress", fullAddress)
                    putExtra("address_id", addressId)
                    putExtra("address_type", addressType)
                    putExtra("isSavedLocation", true)
                }
                @Suppress("DEPRECATION")
                startActivityForResult(saveIntent, REQUEST_SAVE_LOCATION)
                return
            }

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
                        Log.e(TAG, "FindADriverActivity not available yet", e)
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
            Log.w(TAG, "onConfirmDestination: fullAddress is EMPTY, isSavedLocation=$isSavedLocation — returning CANCELED")
            val returnIntent = Intent().apply {
                putExtra(Constants.ADDRESS_INTENT, "")
            }
            setResult(RESULT_CANCELED, returnIntent)
            finish()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MAP READY
    // ─────────────────────────────────────────────────────────────

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap

        // ── Match HomeActivityNew map UI settings ──────────────
        map.isMyLocationEnabled = false
        map.uiSettings.isMyLocationButtonEnabled = false
        map.uiSettings.isMapToolbarEnabled = false
        map.uiSettings.isCompassEnabled = false
        map.uiSettings.isRotateGesturesEnabled = false

        // Bottom padding — same 42% of screen height as HomeActivityNew
        val screenHeight = resources.displayMetrics.heightPixels
        val padding = (screenHeight / 100.0f).toInt() * 42
        map.setPadding(0, 0, 0, padding)

        // ── Map style — same as HomeActivityNew (R.raw.map_style) ──
        if (mapRawResourceStyleRes != -1) {
            map.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, mapRawResourceStyleRes))
        } else {
            // Fallback: always apply default map style like HomeActivityNew
            map.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))
        }

        map.mapType = when (mapType) {
            MapType.NORMAL -> GoogleMap.MAP_TYPE_NORMAL
            MapType.SATELLITE -> GoogleMap.MAP_TYPE_SATELLITE
            MapType.HYBRID -> GoogleMap.MAP_TYPE_HYBRID
            MapType.TERRAIN -> GoogleMap.MAP_TYPE_TERRAIN
            MapType.NONE -> GoogleMap.MAP_TYPE_NONE
            else -> GoogleMap.MAP_TYPE_NORMAL
        }

        if (isSource == 1) {
            radiusCircle = map.addCircle(
                CircleOptions()
                    .center(LatLng(initLat, initLng))
                    .radius(120.0) // Exactly 120 meters
                    .strokeWidth(5f) // Thicker stroke for visibility
                    .strokeColor(Color.parseColor("#3297F2")) // Blue stroke
                    .fillColor(Color.parseColor("#1A3297F2")) // Very transparent blue fill
                    .zIndex(1f)
            )
        }

        map.setOnCameraMoveStartedListener {
            // Camera started moving
        }

        val currentLatitude = Preferences.get(this, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: 0.0
        val currentLongitude = Preferences.get(this, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: 0.0

        object : MapStateListener(map, mapTouchFragment!!, this@PlacePickerActivityNew) {
            override fun onMapTouched() {}
            override fun onMapReleased() {}
            override fun onMapUnsettled() {}
            override fun onMapSettled() {
                Log.d(TAG, "Map settled")
            }
        }

        map.setOnCameraIdleListener {
            val latLng = map.cameraPosition.target
            latitude = latLng.latitude
            longitude = latLng.longitude

            // Show loading while fetching address
            val isOutOfRange = if (isSource == 1) {
                val results = FloatArray(1)
                Location.distanceBetween(initLat, initLng, latitude, longitude, results)
                results[0] > RADIUS_LIMIT
            } else {
                false
            }

            uiState = uiState.copy(
                isShimmerLoading = false,
                isLoading = true,
                placeName = "",
                placeAddress = "",
                isRegionUnavailable = false,
                isOutOfRange = isOutOfRange
            )
            callGetCurrentCity(latitude, longitude)
        }

        // ── Initial camera — animate like HomeActivityNew ──────
        when (isSource) {
            1 -> {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), 15.0f))
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), 17.0f),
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
                // Saved location / default — animate smoothly like HomeActivityNew
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), 16.0f),
                    900, null
                )
            }
        }

        // Wait for map tiles to fully render before fading out placeholder
        map.setOnMapLoadedCallback {
            Log.d(TAG, "onMapLoaded — tiles rendered")
            fadeOutMapPlaceholderSafe()
        }

        // Safety fallback: if tiles take too long, fade out after 4 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            if (mapPlaceholder?.visibility == View.VISIBLE) {
                Log.d(TAG, "fallback fade-out triggered")
                fadeOutMapPlaceholder()
            }
        }, 4000)
    }

    // ─────────────────────────────────────────────────────────────
    // ANIMATIONS
    // ─────────────────────────────────────────────────────────────

    private fun startMapPlaceholderZoomOut() {
        mapPlaceholder?.let { placeholder ->
            placeholderStartTime = System.currentTimeMillis()
            placeholder.scaleX = 3.0f
            placeholder.scaleY = 3.0f
            placeholder.alpha = 1f
            placeholder.visibility = View.VISIBLE
            // Single fast zoom-out from 3.0x → 1.0x over 3 seconds.
            placeholder.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(3000)
                .setInterpolator(android.view.animation.LinearInterpolator())
                .start()
        }
    }

    private fun fadeOutMapPlaceholderSafe() {
        val elapsed = System.currentTimeMillis() - placeholderStartTime
        val remaining = PLACEHOLDER_MIN_DISPLAY_MS - elapsed
        if (remaining > 0) {
            Handler(Looper.getMainLooper()).postDelayed({
                fadeOutMapPlaceholder()
            }, remaining)
        } else {
            fadeOutMapPlaceholder()
        }
    }

    private fun fadeOutMapPlaceholder() {
        mapPlaceholder?.animate()
            ?.alpha(0f)
            ?.setDuration(500)
            ?.withEndAction { mapPlaceholder?.visibility = View.GONE }
            ?.start()
    }

    // ─────────────────────────────────────────────────────────────
    // API CALLS
    // ─────────────────────────────────────────────────────────────

    private fun callGeoCode(lat: Double, lng: Double) {
        if (MyApplication.getInstance().isOnline()) {
            val locale = LocaleHelper.getLanguage(MyApplication.getInstance()) ?: ""
            viewModel.geoCode(lat.toString(), lng.toString(), locale)
        }
    }

    private fun callGetCurrentCity(lat: Double, lng: Double) {
        if (!MyApplication.getInstance().isOnline()) return

        destinationLatitude = 0.0
        destinationLongitude = 0.0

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
                is BaseResult.Loading -> {}
                is BaseResult.Success -> {
                    try {
                        val mObj = JSONObject(result.data.toString())
                        fullAddress = mObj.getString("display_name")
                        shortAddress = generateFinalAddress(fullAddress).trim()
                        uiState = uiState.copy(
                            placeName = Utils.shorAddres(shortAddress).ifEmpty { "Dropped Pin" },
                            placeAddress = fullAddress,
                            isLoading = false,
                            isShimmerLoading = false
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false, isShimmerLoading = false)
                }
            }
        }

        viewModel.cityState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {}
                is BaseResult.Success -> handleCityResponse(result.data)
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false, isShimmerLoading = false)
                }
            }
        }
    }

    private fun handleCityResponse(data: com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel?) {
        try {
            if (data == null) return

            when (data.flag) {
                143 -> {
                    destinationLatitude = latitude
                    destinationLongitude = longitude

                    val address = when {
                        isSource == 2 -> {
                            val fromAddress = data.fromAddressName ?: ""
                            newFullAddress = fromAddress
                            newShortAddress = fromAddress
                            fullAddress = fromAddress
                            fromAddress
                        }
                        else -> {
                            val toAddress = data.toAddressName ?: ""
                            fullAddress = toAddress
                            toAddress
                        }
                    }

                    // If city API returned empty address, fallback to reverse geocode
                    if (address.isEmpty()) {
                        Log.d(TAG, "City API returned empty address, using AddressUtil fallback")
                        AddressUtil.fetchAddress(latitude, longitude) { resolvedAddress ->
                            fullAddress = resolvedAddress
                            val short = generateFinalAddress(resolvedAddress).trim()
                            shortAddress = short
                            uiState = uiState.copy(
                                placeName = Utils.shorAddres(short).ifEmpty { "Dropped Pin" },
                                placeAddress = resolvedAddress,
                                isLoading = false,
                                isShimmerLoading = false,
                                isRegionUnavailable = false
                            )
                        }
                        return
                    }

                    uiState = uiState.copy(
                        placeName = Utils.shorAddres(address).ifEmpty { "Dropped Pin" },
                        placeAddress = fullAddress,
                        isLoading = false,
                        isShimmerLoading = false,
                        isRegionUnavailable = false
                    )
                }

                151 -> {
                    val regionBtnText = when (isSource) {
                        1 -> getString(R.string.confirm_location)
                        2 -> getString(R.string.confirm_destination)
                        else -> getString(R.string.saved_location)
                    }
                    uiState = uiState.copy(
                        isLoading = false,
                        isShimmerLoading = false,
                        isRegionUnavailable = true,
                        regionMessage = getString(R.string.bee_not_available),
                        regionSubtext = getString(R.string.bee_select_another_resion),
                        regionButtonText = regionBtnText
                    )
                }

                else -> {
                    val regionBtnText = when (isSource) {
                        1 -> getString(R.string.confirm_location)
                        2 -> getString(R.string.confirm_destination)
                        else -> getString(R.string.saved_location)
                    }
                    uiState = uiState.copy(
                        isLoading = false,
                        isShimmerLoading = false,
                        isRegionUnavailable = true,
                        regionMessage = getString(R.string.bee_not_available),
                        regionSubtext = getString(R.string.bee_select_another_resion),
                        regionButtonText = regionBtnText
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            uiState = uiState.copy(isLoading = false, isShimmerLoading = false)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────

    private fun generateFinalAddress(address: String): String {
        val s = address.split(",")
        return when {
            s.size >= 3 -> s[1] + "," + s[2]
            s.size == 2 -> s[1]
            else -> s[0]
        }
    }
}
