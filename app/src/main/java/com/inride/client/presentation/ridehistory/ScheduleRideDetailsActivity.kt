package com.inride.client.presentation.ridehistory

import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.Utils
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.ridehistory.ui.ScheduleRideDetailsScreen
import com.inride.client.presentation.ridehistory.ui.ScheduleRideDetailUiState

import com.inride.client.core.util.AppLogger
import com.inride.client.core.base.BaseActivity
import android.location.Location

/**
 * Compose version of ScheduleRideDetailsActivity.
 * Replaces XML layout with Compose UI, uses MapView instead of SupportMapFragment.
 */
@AndroidEntryPoint
class ScheduleRideDetailsActivity : BaseActivity() {

    override val logger = AppLogger.create<ScheduleRideDetailsActivity>()

    private val viewModel: RideHistoryViewModel by viewModels()

    private var uiState by mutableStateOf(ScheduleRideDetailUiState())
    private var pickupId = ""
    private var mReceiver: BroadcastReceiver? = null
    private var mapViewInstance: MapView? = null

    companion object {
        private const val TAG = "ScheduleRideDetailsNew"

        fun getBitmapFromVector(context: Context, @DrawableRes vectorResourceId: Int): BitmapDescriptor {
            val vectorDrawable = ContextCompat.getDrawable(context, vectorResourceId)
            val bitmap = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            vectorDrawable?.setBounds(0, 0, canvas.width, canvas.height)
            vectorDrawable?.draw(canvas)
            return BitmapDescriptorFactory.fromBitmap(bitmap)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Language configuration (matching BaseActivity)
        applyLanguage()

        // White status bar with dark icons (matching BaseActivity)
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        // Extract intent extras
        pickupId = intent.getStringExtra("pickup_id") ?: ""
        val latitude = intent.getDoubleExtra("latitude", 0.0)
        val longitude = intent.getDoubleExtra("longitude", 0.0)
        val opDropLatitude = intent.getDoubleExtra("op_drop_latitude", 0.0)
        val opDropLongitude = intent.getDoubleExtra("op_drop_longitude", 0.0)
        val pickupAddress = intent.getStringExtra("pickup_location_address") ?: ""
        val dropAddress = intent.getStringExtra("drop_location_address") ?: ""
        val pickupTime = intent.getStringExtra("pickup_time") ?: ""
        val vehicleType = intent.getStringExtra("vehical_type") ?: ""
        val status = intent.getStringExtra("status") ?: ""
        val fare = intent.getIntExtra("fare", 0).toString()
        val driverName = intent.getStringExtra("driverName") ?: ""
        val vehicleNo = intent.getStringExtra("vehicle_no") ?: ""
        val colorText = intent.getStringExtra("color_text") ?: ""
        val driverImage = intent.getStringExtra("dImage") ?: ""
        val brandName = intent.getStringExtra("brand") ?: ""
        val modelName = intent.getStringExtra("model") ?: ""
        val phoneNo = intent.getStringExtra("phone_no") ?: ""
        val currency = Preferences.get(this, Preferences.CURRENCY) ?: ""

        uiState = ScheduleRideDetailUiState(
            pickupTime = pickupTime,
            vehicleType = vehicleType,
            status = status,
            fare = fare,
            currency = currency,
            driverName = driverName,
            vehicleNo = vehicleNo,
            colorText = colorText,
            brandName = brandName,
            modelName = modelName,
            phoneNo = phoneNo,
            driverImage = driverImage,
            pickupAddress = pickupAddress,
            dropAddress = dropAddress,
            latitude = latitude,
            longitude = longitude,
            opDropLatitude = opDropLatitude,
            opDropLongitude = opDropLongitude
        )

        // Observe delete state
        observeDeleteScheduleState()

        val source = LatLng(latitude, longitude)
        val destination = LatLng(opDropLatitude, opDropLongitude)

        setContent {
            InRideTheme {
                ScheduleRideDetailsScreen(
                    uiState = uiState,
                    mapView = {
                        AndroidView(
                            factory = { context ->
                                MapView(context).also { mapView ->
                                    mapViewInstance = mapView
                                    mapView.onCreate(savedInstanceState)
                                    mapView.onResume()
                                    Handler(Looper.getMainLooper()).postDelayed({
                                        mapView.getMapAsync { googleMap ->
                                            setupMap(googleMap, source, destination)
                                        }
                                    }, 500)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    },
                    onBackClick = { finish() },
                    onCallSupportClick = {
                        val supportNumber = Preferences.get(
                            this, Preferences.CusetomerSupportNumber
                        )
                        Utils.openCallIntent(this, supportNumber)
                    },
                    onCancelRideClick = {
                        uiState = uiState.copy(showCancelDialog = true)
                    },
                    onCallDriverClick = {
                        Utils.openCallIntent(this, uiState.phoneNo)
                    },
                    onDismissCancelDialog = {
                        uiState = uiState.copy(showCancelDialog = false)
                    },
                    onConfirmCancel = {
                        deleteScheduleRide()
                    }
                )
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MAP SETUP
    // ─────────────────────────────────────────────────────────────

    private fun setupMap(googleMap: GoogleMap, source: LatLng, destination: LatLng) {
        googleMap.apply {
            uiSettings.setAllGesturesEnabled(false)
            uiSettings.isZoomControlsEnabled = false
            uiSettings.isTiltGesturesEnabled = false
            uiSettings.isMyLocationButtonEnabled = false
            mapType = GoogleMap.MAP_TYPE_NORMAL
            setOnMarkerClickListener { true }

            // Add markers
            @Suppress("MISSING_PERMISSION")
            addMarker(
                MarkerOptions()
                    .position(source)
                    .icon(getBitmapFromVector(applicationContext, R.drawable.ic_ride_complete_source))
            )
            @Suppress("MISSING_PERMISSION")
            addMarker(
                MarkerOptions()
                    .position(destination)
                    .icon(getBitmapFromVector(applicationContext, R.drawable.ic_ride_complete_destination))
            )

            // Camera bounds
            val builder = LatLngBounds.Builder()
            builder.include(source)
            builder.include(destination)
            val bounds = builder.build()
            val cu = CameraUpdateFactory.newLatLngBounds(bounds, 100, 100, 5)
            moveCamera(cu)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DELETE SCHEDULE RIDE
    // ─────────────────────────────────────────────────────────────

    private fun deleteScheduleRide() {
        if (!MyApplication.getInstance().isOnline()) return

        uiState = uiState.copy(isCancelling = true)

        val params = HashMap<String, String>().apply {
            put("access_token", Preferences.get(this@ScheduleRideDetailsActivity, Preferences.ACCESS_TOKEN) ?: "")
            put("pickup_id", pickupId)
        }
        viewModel.deleteScheduleRide(params)
    }

    private fun observeDeleteScheduleState() {
        viewModel.deleteScheduleState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {}
                is BaseResult.Success -> {
                    try {
                        val flag = result.data.flag
                        when {
                            flag == 143 -> {
                                uiState = uiState.copy(showCancelDialog = false, isCancelling = false)
                                setResult(RESULT_OK)
                                finish()
                            }
                            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                com.inride.client.core.util.Utils.logoutUser(this, this)
                            }
                            else -> {
                                uiState = uiState.copy(isCancelling = false)
                                Toast.makeText(
                                    this,
                                    getString(R.string.we_are_unable_to_process_your_request),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        uiState = uiState.copy(isCancelling = false)
                        Toast.makeText(
                            this,
                            getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isCancelling = false)
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // LANGUAGE (matching BaseActivity)
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun applyLanguage() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = java.util.Locale(lang)
        java.util.Locale.setDefault(locale)
        val config = Configuration()
        config.locale = locale
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onResume() {
        super.onResume()
        mapViewInstance?.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapViewInstance?.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mapViewInstance?.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {}
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapViewInstance?.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapViewInstance?.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        finish()
    }

    override fun onLocationChanged(location: Location) {
        super.onLocationChanged(location)
    }
}
