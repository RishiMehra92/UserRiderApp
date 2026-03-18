package com.inride.client.presentation.schedule

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.animation.TranslateAnimation
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocaleHelper
// Using VehiclesScheduleRegionAdapterNew (Kotlin) instead of old Java adapter
import com.inride.client.R
 import com.inride.client.core.util.DateOperations
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityScheduleConfirmRequestBinding
import com.inride.client.presentation.dialog.BottomSheetNoRegionDialog
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew
import com.inride.client.data.remote.response.finddriver.FareStructure
import com.inride.client.data.remote.response.finddriver.FindADriverResponse
import com.inride.client.data.remote.response.finddriver.Region
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Calendar

/**
 * NEW Kotlin version of ScheduleConfirmRequestActivity (MVVM + Hilt).
 * Old ScheduleConfirmRequestActivity.java is NOT modified or deleted.
 *
 * Uses ViewBinding, ViewModel, and Google Maps.
 */
@AndroidEntryPoint
class ScheduleConfirmRequestActivityNew : BaseActivity(), OnMapReadyCallback {

    companion object {
        private const val TAG = "ScheduleConfirmNew"
    }

    private lateinit var binding: ActivityScheduleConfirmRequestBinding
    private val viewModel: ScheduleViewModel by viewModels()

    private var mMap: GoogleMap? = null
    private var sourceLatitude = 0.0
    private var sourceLongitude = 0.0
    private var destinationLatitude = 0.0
    private var destinationLongitude = 0.0
    private var screenHeight = 0
    private var destinationName = ""
    private var sourceName = ""
    private var distanceValue = ""
    private var timeValue = ""
    private var mScheduleTime = ""

    private var pathToDropLocationPolyline: Polyline? = null
    private var homePlaceAdapter: VehiclesScheduleRegionAdapterNew? = null

    private lateinit var behaviorConfirm: BottomSheetBehavior<*>

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val displayMetrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        screenHeight = displayMetrics.heightPixels

        binding = ActivityScheduleConfirmRequestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViews()
        loadIntentData()
        setupMap()
        setupListeners()
        observeViewModel()
    }

    // ─────────────────────────────────────────────────────────────
    // SETUP
    // ─────────────────────────────────────────────────────────────

    private fun setupViews() {
        binding.recyclerViewVehicle.layoutManager = LinearLayoutManager(this)
        behaviorConfirm = BottomSheetBehavior.from(binding.slidingLayoutConfirm)
    }

    private fun loadIntentData() {
        mScheduleTime = intent.getStringExtra("mScheduleTime") ?: ""

        sourceLatitude = Preferences.get(this, Preferences.KEY_SOURCE_LAT).toDoubleOrNull() ?: 0.0
        sourceLongitude = Preferences.get(this, Preferences.KEY_SOURCE_LONG).toDoubleOrNull() ?: 0.0
        destinationLatitude = Preferences.get(this, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0
        destinationLongitude = Preferences.get(this, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0
        destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME) ?: ""
        sourceName = Preferences.get(this, Preferences.KEY_SOURCE_NAME) ?: ""

        binding.textViewDestSearchNew.text = destinationName
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager.findFragmentById(R.id.googleMap) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    private fun setupListeners() {
        binding.imgDestinationBack.setOnClickListener { finish() }

        binding.buttonConfirmRequest.setOnClickListener {
            callScheduleRide()
        }

        behaviorConfirm.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    slidingAnimation()
                } else if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    slidingUpAnimation()
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                binding.relativeLayoutSearchContainerNew.visibility =
                    if (slideOffset > 0.5f) View.GONE else View.VISIBLE
            }
        })
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVE VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.polylineState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> handlePolylineResponse(result.data)
                is BaseResult.Error -> {
                    Log.e(TAG, "Polyline error: ${result.message}")
                    if (result.message?.lowercase()?.contains("failed to connect") == true) {
                        Toast.makeText(this, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    }
                }
                is BaseResult.Loading -> { /* no-op */ }
            }
        }

        viewModel.findDriverState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> handleFindDriverResponse(result.data)
                is BaseResult.Error -> {
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
                is BaseResult.Loading -> { /* no-op */ }
            }
        }

        viewModel.scheduleRideState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> handleScheduleRideResponse(result.data)
                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
                is BaseResult.Loading -> { /* no-op */ }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MAP
    // ─────────────────────────────────────────────────────────────

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap?.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))

        val currentLat = Preferences.get(this, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: 0.0
        val currentLng = Preferences.get(this, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: 0.0
        val currentLocation = LatLng(currentLat, currentLng)
        mMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12f))

        callPolyline()
        callFindDriver()
    }

    // ─────────────────────────────────────────────────────────────
    // API CALLS
    // ─────────────────────────────────────────────────────────────

    private fun callPolyline() {
        if (!MyApplication.getInstance().isOnline()) return
        viewModel.createPolyLine(
            srcLng = sourceLongitude.toString(),
            srcLat = sourceLatitude.toString(),
            destLng = destinationLongitude.toString(),
            destLat = destinationLatitude.toString()
        )
    }

    private fun callFindDriver() {
        if (!MyApplication.getInstance().isOnline()) return

        val params = hashMapOf(
            "client_id" to "EEBUOvQq7RRJBxJm",
            "access_token" to Preferences.get(this, Preferences.ACCESS_TOKEN),
            "operator_token" to "249469694e7e17f335cf23e203dd64ba",
            "drop_location_address" to destinationName,
            "ride_distance" to distanceValue,
            "latitude" to sourceLatitude.toString(),
            "op_drop_latitude" to destinationLatitude.toString(),
            "pickup_location_address" to sourceName,
            "promo_to_apply" to "-1",
            "ride_time" to timeValue,
            "op_drop_longitude" to destinationLongitude.toString(),
            "longitude" to sourceLongitude.toString()
        )
        HomeUtil().putDefaultParams(params)
        Log.i("FindADriver-Prams", JSONObject(params as Map<*, *>).toString())

        viewModel.getFindADriver(params)
    }

    private fun callScheduleRide() {
        if (!MyApplication.getInstance().isOnline()) return
        val selectedRegion = homePlaceAdapter?.selectedRegion ?: return

        binding.pdLoading.visibility = View.VISIBLE
        val locale = LocaleHelper.getLanguage(MyApplication.getInstance())

        val params = hashMapOf(
            Constants.KEY_ACCESS_TOKEN to Preferences.get(this, Preferences.ACCESS_TOKEN),
            Constants.KEY_REGION_ID to (selectedRegion.regionId?.toString() ?: ""),
            "vehicle_type" to selectedRegion.vehicleType.toString(),
            Constants.KEY_PICKUP_TIME to DateOperations.localToUTC(getFormattedDateTime()),
            Constants.KEY_CUSTOMER_NOTE to "",
            Constants.KEY_LATITUDE to sourceLatitude.toString(),
            Constants.KEY_LONGITUDE to sourceLongitude.toString(),
            Constants.KEY_PICKUP_LOCATION_ADDRESS to sourceName,
            Constants.KEY_PREFERRED_PAYMENT_MODE to "1",
            Constants.KEY_DROP_LOCATION_ADDRESS to destinationName,
            "op_drop_latitude" to destinationLatitude.toString(),
            "op_drop_longitude" to destinationLongitude.toString(),
            "locale" to locale
        )
        Log.i("ScheduleRide-Prams", JSONObject(params as Map<*, *>).toString())

        viewModel.scheduleRide(params)
    }

    // ─────────────────────────────────────────────────────────────
    // RESPONSE HANDLERS
    // ─────────────────────────────────────────────────────────────

    private fun handlePolylineResponse(data: JsonObject?) {
        if (data == null) return
        try {
            val mObj = JSONObject(data.toString())

            if (mObj.optString("code") == "NoRoute") {
                // Check if it was an error response
                val dialog = BottomSheetNoRegionDialog(this, this)
                dialog.isCancelable = false
                dialog.show(supportFragmentManager, "ModalBottomSheet")
                return
            }

            val mArray = mObj.getJSONArray("routes")
            val routes = mArray.getJSONObject(0)

            val mLatLongList = Utils.getLatLngListFromOSM(data.toString())
            distanceValue = routes.getDouble("distance").toString()
            timeValue = routes.getDouble("duration").toString()

            if (mLatLongList.isNotEmpty()) {
                runOnUiThread {
                    try {
                        val polylineOptions = PolylineOptions().apply {
                            color(ContextCompat.getColor(this@ScheduleConfirmRequestActivityNew, R.color.google_path_polyline_color))
                            geodesic(true)
                            zIndex(0f)
                            width(10f)
                        }

                        val boundsBuilder = LatLngBounds.Builder()
                        mLatLongList.forEach { latLng ->
                            polylineOptions.add(latLng)
                            boundsBuilder.include(latLng)
                        }

                        pathToDropLocationPolyline?.remove()
                        pathToDropLocationPolyline = mMap?.addPolyline(polylineOptions)

                        Handler(Looper.getMainLooper()).postDelayed({
                            try {
                                val bounds = boundsBuilder.build()
                                mMap?.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 220))
                            } catch (e: Exception) {
                                Log.e(TAG, "Camera bounds error: ${e.message}")
                            }
                        }, 500)
                    } catch (e: Exception) {
                        Log.e(TAG, "Polyline draw error: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Polyline parse error: ${e.message}")
        }
    }

    private fun handleFindDriverResponse(response: FindADriverResponse?) {
        if (response == null) return
        try {
            when (response.flag) {
                175 -> {
                    binding.llShimmer.visibility = View.GONE
                    binding.recyclerViewVehicle.visibility = View.VISIBLE
                    Preferences.save(this, Preferences.CURRENCY, response.currency)

                    homePlaceAdapter = VehiclesScheduleRegionAdapterNew(
                        context = this,
                        regions = response.regions as? ArrayList<Region> ?: arrayListOf(),
                        fareStructures = response.fareStructure as? ArrayList<FareStructure> ?: arrayListOf(),
                        onRegionSelected = { regionName -> changeConfirmButtonName(regionName) },
                        onRegionNotBusy = { regionName, isVisible -> checkRegionAndShowMessage(regionName, isVisible) }
                    )
                    binding.recyclerViewVehicle.adapter = homePlaceAdapter
                }
                101 -> {
                    // Session expired — handled silently (matches old behavior)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "FindDriver response error: ${e.message}")
        }
    }

    private fun handleScheduleRideResponse(response: com.inride.client.presentation.schedule.ScheduleNewModel?) {
        if (response == null) return
        try {
            binding.pdLoading.visibility = View.GONE
            if (response.flag == 143) {
                binding.slidingLayoutConfirm.visibility = View.GONE
                binding.relBottomConfirm.visibility = View.GONE
                showConfirmRideDialog(mScheduleTime)
            } else {
                Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Schedule ride response error: ${e.message}")
        }
    }

    // ─────────────────────────────────────────────────────────────
    // CONFIRM DIALOG
    // ─────────────────────────────────────────────────────────────

    private fun showConfirmRideDialog(scheduleTime: String) {
        val dialog = Dialog(this, R.style.DialogTheme).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            window?.setGravity(Gravity.BOTTOM)
            setCancelable(false)
            setContentView(R.layout.dialog_conf_schedule_ride)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }

        val textViewPickupTime = dialog.findViewById<TextView>(R.id.textViewPickupTIme)
        textViewPickupTime.text = scheduleTime

        dialog.findViewById<TextView>(R.id.btnBack).setOnClickListener {
            val intent = Intent(this, RideTransactionsActivityNew::class.java)
            intent.putExtra("Type", "2")
            startActivity(intent)
            finish()
        }

        dialog.findViewById<Button>(R.id.btnOk).setOnClickListener {
            val intent = Intent(this, HomeActivityNew::class.java)
            startActivity(intent)
            finish()
        }

        dialog.show()
    }

    // ─────────────────────────────────────────────────────────────
    // PUBLIC METHODS (called by VehiclesScheduleRegionAdapter)
    // ─────────────────────────────────────────────────────────────

    fun changeConfirmButtonName(name: String) {
        binding.buttonConfirmRequest.text = "${getString(R.string.select)} $name"
    }

    fun checkRegionAndShowMessage(name: String, isVisible: Boolean) {
        if (isVisible) {
            binding.llNoRegionFound.visibility = View.VISIBLE
            binding.tvNoRegionTitle.text = "$name ${getString(R.string.cars_busy)}"
            binding.tvNoRegionSubTitle.text = "Lets try to select another options."
            binding.llNoRegionFound.postDelayed({
                binding.llNoRegionFound.visibility = View.GONE
            }, 5000)
        } else {
            binding.llNoRegionFound.visibility = View.GONE
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ANIMATIONS
    // ─────────────────────────────────────────────────────────────

    private fun slidingUpAnimation() {
        binding.relBottomConfirm.visibility = View.VISIBLE
        val animate = TranslateAnimation(
            0f, 0f,
            binding.relBottomConfirm.height.toFloat(), 0f
        ).apply {
            duration = 500
            fillAfter = true
        }
        binding.relBottomConfirm.startAnimation(animate)
    }

    private fun slidingAnimation() {
        val animate = TranslateAnimation(
            0f, 0f, 0f,
            binding.relBottomConfirm.height.toFloat()
        ).apply {
            duration = 500
            fillAfter = true
        }
        binding.relBottomConfirm.startAnimation(animate)
    }

    // ─────────────────────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────────────────────

    private fun getFormattedDateTime(): String {
        val date = DateOperations.parseDateChange(mScheduleTime)
        return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
    }
}
