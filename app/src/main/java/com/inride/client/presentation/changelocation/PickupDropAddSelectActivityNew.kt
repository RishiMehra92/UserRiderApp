package com.inride.client.presentation.changelocation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.AutocompleteSupportFragment
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.MapStateListener
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.TouchableMapFragment
import com.inride.client.databinding.LayoutPlacePickerSecondBinding
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.util.Utils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Arrays
import kotlin.math.absoluteValue


@AndroidEntryPoint
    class PickupDropAddSelectActivityNew :
    BaseActivity(),
    OnMapReadyCallback,
    GoogleMap.OnMarkerClickListener {

    // View Binding
    private lateinit var binding: LayoutPlacePickerSecondBinding

    // ViewModel
    private val viewModel: ChangeLocationViewModel by viewModels()

    // Map
    private lateinit var mMap: GoogleMap
    private var mapTouchFragment: TouchableMapFragment? = null

    // Location data
    private var selectedLatSetOnMap: Double = 0.0
    private var selectedLongSetOnMap: Double = 0.0
    private var currentLatitude: Double = 0.0
    private var currentLongitude: Double = 0.0
    private var selectedPlaceSetOnMap: String = ""

    // UI state
    private var isPickUp: Boolean = false
    private lateinit var lastEngagementInfo: LastEngagementInfo

    // Fragments
    private var placeAutocomplete: AutocompleteSupportFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Setup ViewBinding
        binding = LayoutPlacePickerSecondBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Extract intent extras
        isPickUp = intent.getBooleanExtra("isPickUp", false)

        // Load LastEngagementInfo from preferences
        val geoCodeSequenceData = Preferences.get(this, Preferences.LAST_ENGAGEMENT_DATA)
        if (geoCodeSequenceData.isNotEmpty()) {
            val gson = GsonBuilder().create()
            lastEngagementInfo = gson.fromJson(
                geoCodeSequenceData,
                object : TypeToken<LastEngagementInfo>() {}.type
            )
        }

        // Show main container
        binding.llPlacePickerMain.visibility = View.VISIBLE

        // Setup back button
        binding.btnBackSetOnMap.setOnClickListener {
            finish()
        }

        // Setup confirm button — use selectedPlaceSetOnMap (geocoded address), not the label text
        binding.btnConfirmDestinationOnSetOnMap.setOnClickListener {
            val resultIntent = Intent().apply {
                putExtra("loc", selectedPlaceSetOnMap)
                putExtra("drop_lat", selectedLatSetOnMap.toString())
                putExtra("drop_long", selectedLongSetOnMap.toString())
            }
            setResult(106, resultIntent)
            finish()
        }

        // Setup map fragment
        val mapFragment = supportFragmentManager.findFragmentById(R.id.googleMap)
        if (mapFragment != null) {
            mapTouchFragment = mapFragment as? TouchableMapFragment
            (mapFragment as? com.google.android.gms.maps.SupportMapFragment)?.getMapAsync(this)
        }

        // Setup place autocomplete
        placeAutocomplete = supportFragmentManager.findFragmentById(R.id.place_autocomplete)
            as? AutocompleteSupportFragment
        setupPlaceAutocomplete()

        // Setup my location button
        binding.btnMyLocationOnSetOnMap.setOnClickListener {
            animateCameraToCurrentLocation()
        }

        // Hide keyboard after a delay
        Handler(Looper.getMainLooper()).postDelayed({
            Utils.hideKeyboard(this)
        }, 1000)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.setOnMarkerClickListener(this)

        // Configure map UI
        mMap.uiSettings.apply {
            isMapToolbarEnabled = false
            isMyLocationButtonEnabled = false
            isCompassEnabled = false
        }

        // Set map style
        try {
            mMap.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style)
            )
        } catch (e: Exception) {
            Log.e("MapStyle", "Error loading map style", e)
        }

        // Initialize current location from LastEngagementInfo
        if (Preferences.get(this, Preferences.KEY_LATITUDE).isNotEmpty()) {
            currentLatitude = lastEngagementInfo.opDropLatitude ?: 0.0
            currentLongitude = lastEngagementInfo.opDropLongitude ?: 0.0
            selectedLatSetOnMap = currentLatitude
            selectedLongSetOnMap = currentLongitude
        }

        // Animate camera to initial position
        val initialLocation = LatLng(currentLatitude, currentLongitude)
        mMap.animateCamera(
            CameraUpdateFactory.newLatLngZoom(initialLocation, 14.0f),
            1000,
            null
        )

        // Enable my location layer if permission granted
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            mMap.isMyLocationEnabled = true
        }

        // Setup map state listener
        setupMapStateListener()

        // Setup camera move listeners
        setupCameraMoveListeners()
    }

    private fun setupMapStateListener() {
        if (mapTouchFragment == null) return

        object : MapStateListener(mMap, mapTouchFragment!!, this@PickupDropAddSelectActivityNew) {
            override fun onMapTouched() {
                // Map touched - can be used for future enhancements
            }

            override fun onMapReleased() {
                // Map released
            }

            override fun onMapUnsettled() {
                // Map unsettled
            }

            override fun onMapSettled() {
                // Map settled - can check distance changes
                if (::lastEngagementInfo.isInitialized) {
                    val distance = Utils.distanceFrom_in_Km(
                        currentLatitude,
                        currentLongitude,
                        mMap.cameraPosition.target.latitude,
                        mMap.cameraPosition.target.longitude
                    )
                    Log.e("cameramove", "distance=$distance")
                }
            }
        }
    }

    private fun setupCameraMoveListeners() {
        mMap.setOnCameraMoveListener {
            if (binding.llPlacePickerMain.visibility == View.VISIBLE) {
                binding.markerSadowImageView.visibility = View.VISIBLE
            }
        }

        mMap.setOnCameraIdleListener {
            if (binding.llPlacePickerMain.visibility == View.VISIBLE) {
                binding.markerSadowImageView.visibility = View.GONE
                val latLng = mMap.cameraPosition.target
                callGetCityApiOnSetOnMap(latLng.latitude, latLng.longitude)
                Utils.vibration(this)
            }
        }
    }

    private fun setupPlaceAutocomplete() {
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
                val latitude = place.latLng?.latitude ?: return
                val longitude = place.latLng?.longitude ?: return

                mMap.clear()
                mMap.setOnMapLoadedCallback {
                    callGetCityApiOnSetOnMap(latitude, longitude)
                    mMap.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(latitude, longitude),
                            15f
                        )
                    )
                }
            }

            override fun onError(status: com.google.android.gms.common.api.Status) {
                Log.e("PlaceAutocomplete", "Error: ${status.statusMessage}")
            }
        })
    }

    private fun callGetCityApiOnSetOnMap(selectedLat: Double, selectLong: Double) {
        selectedLatSetOnMap = selectedLat
        selectedLongSetOnMap = selectLong
        filterReverseGeoCodeData(fromOnResume = false, isFromSetOnMap = true)
    }

    private fun filterReverseGeoCodeData(fromOnResume: Boolean, isFromSetOnMap: Boolean) {
        if (isFromSetOnMap) {
            binding.ishimmer.visibility = View.VISIBLE
        }

        if (!MyApplication.getInstance().isOnline()) {
            hideShimmer()
            return
        }

        // Always use REVERSE_GEOCODE_URL — no Google or OpenStreet fallback
        callReverseGeoCode(fromOnResume, isFromSetOnMap)
    }

    /**
     * Single reverse geocode call using REVERSE_GEOCODE_URL (Nominatim-compatible).
     * Includes a fallback to public Nominatim if the primary server fails.
     */
    private fun callReverseGeoCode(isFromResume: Boolean, isFromSetOnMap: Boolean) {
        val lat = if (isFromSetOnMap) selectedLatSetOnMap.toString()
        else Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""

        val longt = if (isFromSetOnMap) selectedLongSetOnMap.toString()
        else Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""

        val local = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"

        // 1. Try primary REVERSE_GEOCODE_URL
        performGeocodeRequest(
            baseUrl = Constants.REVERSE_GEOCODE_URL,
            lat = lat,
            longt = longt,
            local = local,
            isFromResume = isFromResume,
            isFromSetOnMap = isFromSetOnMap,
            onFailure = {
                // 2. Fallback to public Nominatim
                Log.w("GeoCodeAPI", "Primary geocode failed, attempting fallback to public Nominatim")
                performGeocodeRequest(
                    baseUrl = "https://nominatim.openstreetmap.org/reverse",
                    lat = lat,
                    longt = longt,
                    local = local,
                    isFromResume = isFromResume,
                    isFromSetOnMap = isFromSetOnMap,
                    onFailure = {
                        hideShimmer()
                    }
                )
            }
        )
    }

    private fun performGeocodeRequest(
        baseUrl: String,
        lat: String,
        longt: String,
        local: String,
        isFromResume: Boolean,
        isFromSetOnMap: Boolean,
        onFailure: () -> Unit
    ) {
        try {
            val apiInterface = ApiClient.openStreetClient.create(ApiInterface::class.java)

            val separator = if (baseUrl.contains("?")) "&" else "?"
            val finalUrl = "${baseUrl}${separator}lat=$lat&lon=$longt&zoom=18&format=jsonv2&accept-language=$local"
            
            Log.d("GeoCodeAPI", "Requesting URL: $finalUrl")

            val resultCall = apiInterface.getGoogleDirection(finalUrl)
            resultCall.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val body = response.body()
                        if (!response.isSuccessful || body == null) {
                            onFailure()
                            return
                        }

                        val mObj = JSONObject(body.toString())
                        if (mObj.has("error")) {
                            Log.e("GeoCodeAPI", "Server returned error: ${mObj.optString("error")}")
                            onFailure()
                            return
                        }

                        val splitName = mObj.getString("display_name")

                        when {
                            isFromResume -> {
                                Preferences.save(this@PickupDropAddSelectActivityNew, Preferences.KEY_CURRENT_LOCATION, splitName)
                                Preferences.save(this@PickupDropAddSelectActivityNew, Preferences.KEY_SOURCE_NAME, splitName)
                            }
                            isFromSetOnMap -> {
                                hideShimmer()
                                binding.llDataFounOnSetOnMap.visibility = View.VISIBLE
                                binding.llNoLocationOnSetOnMap.visibility = View.GONE
                                binding.markerImage.setImageDrawable(getDrawable(R.drawable.ic_setmap_destination))
                                // Show "Confirm Pickup/Drop-Off Location" label — not the address
                                binding.tvPlaceAddressOnSetOnMap.text = getString(R.string.cnf_drop)
                                // Store actual address internally
                                selectedPlaceSetOnMap = splitName
                                Preferences.save(this@PickupDropAddSelectActivityNew, Preferences.KEY_DESTINATION_NAME, splitName)
                            }
                            else -> {
                                Preferences.save(this@PickupDropAddSelectActivityNew, Preferences.KEY_CURRENT_LOCATION, splitName)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("GeoCodeAPI", "Parse error", e)
                        onFailure()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    Log.e("GeoCodeAPI", "Request failure", t)
                    onFailure()
                }
            })
        } catch (e: Exception) {
            Log.e("GeoCodeAPI", "Exception", e)
            onFailure()
        }
    }

    private fun hideShimmer() {
        binding.ishimmer.visibility = View.GONE
    }

    private fun animateCameraToCurrentLocation() {
        val currentLocation = LatLng(currentLatitude, currentLongitude)
        mMap.animateCamera(
            CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f),
            800,
            null
        )
    }

    override fun onMarkerClick(marker: Marker): Boolean {
        return false
    }
}
