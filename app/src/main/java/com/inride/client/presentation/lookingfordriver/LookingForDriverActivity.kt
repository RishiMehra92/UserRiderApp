package com.inride.client.presentation.lookingfordriver

import android.content.Intent
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.gson.JsonObject
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.activity.SessionExpiredActivity
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.presentation.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.inride.client.presentation.lookingfordriver.ui.LookingForDriverEvent
import com.inride.client.presentation.lookingfordriver.ui.LookingForDriverBottomSheet
import com.inride.client.presentation.lookingfordriver.ui.CancelRideDialog

/**
 * Kotlin + Compose migration of [com.inride.client.presentation.activity.LookingForDriverActivity].
 *
 * Architecture:
 * - Extends [BaseActivity] to reuse location, dialog helpers
 * - Hilt [@AndroidEntryPoint] for DI
 * - XML layout hosts [SupportMapFragment] + [ComposeView] for the bottom sheet
 * - ViewModel holds all business logic; Activity is a thin UI shell
 */
@AndroidEntryPoint
class LookingForDriverActivity : BaseActivity(), OnMapReadyCallback {

    override val logger = AppLogger.create<LookingForDriverActivity>()

    private val viewModel: LookingForDriverViewModel by viewModels()

    private var mMap: GoogleMap? = null
    private var polyline: Polyline? = null

    /** session_id passed from ConfirmPickupPickerActivity */
    private var sessionId: String = ""

    // ────────────────────────────────────────────────────────────────────────
    // Lifecycle
    // ────────────────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_looking_driver_compose)

        sessionId = intent.getStringExtra("session_id") ?: ""
        viewModel.initialize(sessionId)

        // Attach map
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.googleMap) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        // Attach Compose bottom sheet
        val composeView = findViewById<ComposeView>(R.id.composeBottomSheet)
        composeView.setViewTreeLifecycleOwner(this)
        composeView.setViewTreeSavedStateRegistryOwner(this)
        composeView.setContent {
            InRideTheme {
                val uiState by viewModel.uiState.collectAsState()

                LookingForDriverBottomSheet(
                    uiState = uiState,
                    onCancelClick = { viewModel.showCancelDialog() }
                )

                if (uiState.showCancelDialog) {
                    CancelRideDialog(
                        onDismiss = { viewModel.dismissCancelDialog() },
                        onConfirm = { viewModel.cancelRide(sessionId) },
                        isLoading = uiState.isCancelLoading
                    )
                }
            }
        }

        // Collect one-time events
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collectLatest { event ->
                    handleEvent(event)
                }
            }
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Event handling
    // ────────────────────────────────────────────────────────────────────────

    private fun handleEvent(event: LookingForDriverEvent) {
        when (event) {
            is LookingForDriverEvent.NavigateToHome -> {
                navigateToHome()
            }
            is LookingForDriverEvent.SessionExpired -> {
                logoutUser()
            }
            is LookingForDriverEvent.ShowSomethingWentWrong -> {
                somethingWentWrongDialog()
            }
            is LookingForDriverEvent.ShowToast -> {
                Toast.makeText(this, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Map callbacks
    // ────────────────────────────────────────────────────────────────────────

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        try {
            mMap?.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))
        } catch (e: Exception) {
            logger.w("Map style not found, using default")
        }

        val state = viewModel.uiState.value
        if (state.sourceLatitude != 0.0 && state.sourceLongitude != 0.0) {
            val currentLocation = LatLng(state.sourceLatitude, state.sourceLongitude)
            mMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 9f))
        }

        callApiOpenStreetPolyline()
    }

    // ────────────────────────────────────────────────────────────────────────
    // Polyline (OpenStreetMap)
    // ────────────────────────────────────────────────────────────────────────

    private fun callApiOpenStreetPolyline() {
        if (!MyApplication.getInstance().isOnline()) return
        val state = viewModel.uiState.value
        val srcLat = state.sourceLatitude
        val srcLng = state.sourceLongitude
        val dstLat = state.destinationLatitude
        val dstLng = state.destinationLongitude

        try {
            val apiInterface = ApiClient.openStreetPolylineClient.create(ApiInterface::class.java)
            val call: Call<JsonObject> = apiInterface.createPolyLine(
                srcLng.toString(), srcLat.toString(),
                dstLng.toString(), dstLat.toString(),
                "false", "polyline", "true"
            )

            call.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    lifecycleScope.launch {
                        try {
                            when {
                                response.code() == 400 -> {
                                    val errBody = response.errorBody()?.string() ?: ""
                                    val errObj = JSONObject(errBody)
                                    val code = errObj.optString("code", "")
                                    if (code == "NoRoute") {
                                        Toast.makeText(
                                            this@LookingForDriverActivity,
                                            code, Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            this@LookingForDriverActivity,
                                            errBody, Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                response.body() != null -> {
                                    val bodyStr = response.body().toString()
                                    android.util.Log.d("ANR_TRACE", "polyline_parse_start")
                                    val parseStart = System.currentTimeMillis()
                                    val latLngList = withContext(Dispatchers.Default) {
                                        Utils.getLatLngListFromOSM(bodyStr)
                                    }
                                    val parseDuration = System.currentTimeMillis() - parseStart
                                    android.util.Log.d("ANR_TRACE", "polyline_parse_done durationMs=$parseDuration")
                                    if (latLngList.isNotEmpty()) {
                                        drawPolyline(latLngList)
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            logger.e("Polyline parse error", e)
                        } finally {
                            viewModel.onPolylineLoaded()
                        }
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    logger.e("Polyline API failure", t)
                    val msg = when {
                        t.message?.contains("Failed to connect") == true ->
                            getString(R.string.some_error_occured)
                        else -> getString(R.string.we_are_unable_to_process_your_request)
                    }
                    Toast.makeText(this@LookingForDriverActivity, msg, Toast.LENGTH_SHORT).show()
                    viewModel.onPolylineLoaded()
                }
            })
        } catch (e: Exception) {
            logger.e("callApiOpenStreetPolyline exception", e)
            viewModel.onPolylineLoaded()
        }
    }

    private fun drawPolyline(latLngList: List<LatLng>) {
        try {
            android.util.Log.d("ANR_TRACE", "polyline_ui_draw_start")
            val drawStart = System.currentTimeMillis()

            val polylineOptions = PolylineOptions()
                .color(ContextCompat.getColor(this, R.color.google_path_polyline_color))
                .geodesic(true)
                .zIndex(0f)
                .width(10f)

            val boundsBuilder = LatLngBounds.Builder()
            latLngList.forEach { point ->
                polylineOptions.add(point)
                boundsBuilder.include(point)
            }

            polyline?.remove()
            polyline = mMap?.addPolyline(polylineOptions)

            val bounds = boundsBuilder.build()
            mMap?.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 300))

            val drawDuration = System.currentTimeMillis() - drawStart
            android.util.Log.d("ANR_TRACE", "polyline_ui_draw_done durationMs=$drawDuration")
        } catch (e: Exception) {
            logger.e("drawPolyline error", e)
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // Navigation helpers
    // ────────────────────────────────────────────────────────────────────────

    private fun navigateToHome() {
        val intent = Intent(this,  HomeActivity::class.java)
        startActivity(intent)
        finishAffinity()
    }

    fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            runOnUiThread {
                val intent = Intent(this, SessionExpiredActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (e: Exception) {
            logger.e("logoutUser error", e)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        navigateToHome()
    }
}
