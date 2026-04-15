package com.inride.client.presentation.ridehistory

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentContainerView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.gson.Gson
import com.inride.client.domain.models.ridedetails.RideHistoryDetails
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.AddressUtil
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.support.SupportRideIssuesActivity
import com.inride.client.presentation.supportchat.SupportChatActivity
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.webview.WebViewInvoiceActivity
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.ridehistory.ui.RideDetailScreen
import com.inride.client.presentation.ridehistory.ui.RideDetailUiState
import com.inride.client.presentation.ridehistory.ui.PaymentItemUi


@AndroidEntryPoint
class RideDetailActivity : BaseActivity(), OnMapReadyCallback {

    private val viewModel: RideHistoryViewModel by viewModels()

    private var uiState by mutableStateOf(RideDetailUiState())
    private var mapLite: GoogleMap? = null
    private var engagementID = ""
    private var status = ""
    private var invoiceURL: String? = null
    private var ticketStatus = -1
    private var sourceLatitude: Double? = null
    private var sourceLongitude: Double? = null
    private var dropLatitude: Double? = null
    private var dropLongitude: Double? = null

    // Store pending map data to apply when map is ready
    private var pendingMapData: MapData? = null

    private data class MapData(
        val pickupLat: Double,
        val pickupLng: Double,
        val dropLat: Double,
        val dropLng: Double
    )

    companion object {
        private const val TAG = "RideDetailNew"
        private const val MAP_FRAGMENT_TAG = "ride_detail_map"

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

        engagementID = intent.getIntExtra("E_id", 0).toString()
        status = intent.getStringExtra("status") ?: ""

        uiState = uiState.copy(
            needHelpText = getString(R.string.need_help),
            showInvoice = status == "3"
        )

        setContent {
            InRideTheme {
                RideDetailScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onNeedHelpClick = { handleNeedHelp() },
                    onBookAgainClick = { handleBookAgain() },
                    onInvoiceClick = { handleInvoice() },
                    mapView = {
                        AndroidView(
                            factory = { ctx ->
                                FragmentContainerView(ctx).apply {
                                    id = android.view.View.generateViewId()
                                    post {
                                        val mapFragment = SupportMapFragment.newInstance()
                                        supportFragmentManager.beginTransaction()
                                            .replace(this.id, mapFragment, MAP_FRAGMENT_TAG)
                                            .commitAllowingStateLoss()
                                        mapFragment.getMapAsync(this@RideDetailActivity)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )
            }
        }

        observeRideDetailsState()
        observeRideDetailsRefreshState()
        fetchRideSummary()
    }

    override fun onResume() {
        super.onResume()
        refreshRideDetails()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mapLite = googleMap
        mapLite?.apply {
            uiSettings.setAllGesturesEnabled(false)
            uiSettings.isZoomControlsEnabled = false
            uiSettings.isTiltGesturesEnabled = false
            uiSettings.isMyLocationButtonEnabled = false
            mapType = GoogleMap.MAP_TYPE_NORMAL
            setOnMarkerClickListener { true }
        }
        // Apply pending map data if API response came before map was ready
        pendingMapData?.let { data ->
            setupMapMarkers(data.pickupLat, data.pickupLng, data.dropLat, data.dropLng)
            pendingMapData = null
        }
    }

    // ─────────────────────────────────────────────────────────────
    // API CALLS
    // ─────────────────────────────────────────────────────────────

    private fun buildBaseParams(): RequestTransactionHistoryModel {
        return RequestTransactionHistoryModel().apply {
            accessToken = Preferences.get(this@RideDetailActivity, Preferences.ACCESS_TOKEN)
            appVersion = MyApplication.getInstance().appVersion().toString()
            clientId = "EEBUOvQq7RRJBxJm"
            operatorToken = "249469694e7e17f335cf23e203dd64ba"
            loginType = "1"
            deviceType = "1"
            locale = Preferences.get(this@RideDetailActivity, Preferences.KEY_LANGUAGE)
            parPageLimit = 10
            latitude = Preferences.get(this@RideDetailActivity, Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
            longitude = Preferences.get(this@RideDetailActivity, Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
            ride_id = engagementID
        }
    }

    private fun fetchRideSummary() {
        if (!MyApplication.getInstance().isOnline()) return
        viewModel.getRideDetails(buildBaseParams())
    }

    private fun refreshRideDetails() {
        if (!MyApplication.getInstance().isOnline()) return
        viewModel.refreshRideDetails(buildBaseParams())
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeRideDetailsState() {
        viewModel.rideDetailsState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    handleRideSummaryResponse(result.data)
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    somethingWentWrongDialog()
                }
            }
        }
    }

    private fun observeRideDetailsRefreshState() {
        viewModel.rideDetailsRefreshState.observe(this) { result ->
            when (result) {
                is BaseResult.Success -> {
                    try {
                        val data = result.data.data
                        if (data?.last_message_on != null) {
                            ticketStatus = data.ticket_status ?: 0

                            uiState = uiState.copy(
                                needHelpText = if (ticketStatus == -1 || ticketStatus == 1)
                                    getString(R.string.need_help) else getString(R.string.chat_with_us)
                            )
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                else -> { /* ignore */ }
            }
        }
    }



    private fun handleRideSummaryResponse(response: RideHistoryDetails) {
        try {
            val data = response.data ?: return

            // Save ride detail to preferences
            val json = Gson().toJson(data)
            Preferences.save(this, Preferences.RIDE_DETAIL_RESPONSE, json)

            // Extract fields
            val driverImage = data.driver_image ?: ""
            val driverName = data.driver_name ?: ""
            val rideAmount = data.amount?.toString() ?: ""
            val pickupAdd = data.pickupAddress ?: ""
            val dropAdd = data.dropAddress ?: ""
            invoiceURL = data.invoice_url

            // Ticket status
            if (data.last_message_on != null) {
                ticketStatus = data.ticket_status ?: 0
            }

            // Determine if ride was cancelled
            val rideCancelled = data.dropLatitude == 0.0 && data.dropLongitude == 0.0

            val title = if (rideCancelled) {
                getString(R.string.ride_cancelled)
            } else {
                "${getString(R.string.ride_with)} $driverName"
            }

            // Payment items
            val paymentItems = data.paymentList?.map { payment ->
                PaymentItemUi(
                    label = payment.lable ?: "",
                    amount = payment.amount ?: ""
                )
            } ?: emptyList()

            // Coordinates
            sourceLatitude = data.pickupLatitude
            sourceLongitude = data.pickupLongitude
            dropLatitude = if (data.dropLatitude != 0.0) data.dropLatitude else data.op_drop_latitude
            dropLongitude = if (data.dropLongitude != 0.0) data.dropLongitude else data.op_drop_longitude

            Preferences.save(this, Preferences.KEY_DESTINATION_NAME, data.dropAddress ?: "")
            Preferences.save(this, Preferences.KEY_SOURCE_NAME, data.pickupAddress ?: "")

            uiState = uiState.copy(
                title = title,
                dateText = data.dateV2 ?: "",
                driverImage = driverImage,
                pickupAddress = pickupAdd,
                dropAddress = dropAdd,
                pickupTime = data.pickup_time ?: "",
                dropTime = data.drop_time ?: "",
                totalAmount = "${data.currency ?: ""}$rideAmount",
                isCancelled = rideCancelled,
                needHelpText = if (ticketStatus == -1 || ticketStatus == 1)
                    getString(R.string.need_help) else getString(R.string.chat_with_us),
                paymentItems = paymentItems,
                showInvoice = status == "3"
            )

            // Trigger reverse geocoding if addresses are placeholders
            if (AddressUtil.isServerPlaceholder(pickupAdd) && sourceLatitude != null && sourceLongitude != null) {
                AddressUtil.fetchAddress(sourceLatitude!!, sourceLongitude!!) { resolved ->
                    if (resolved.isNotBlank()) {
                        uiState = uiState.copy(pickupAddress = resolved)
                        Preferences.save(this, Preferences.KEY_SOURCE_NAME, resolved)
                    }
                }
            }

            if (AddressUtil.isServerPlaceholder(dropAdd) && dropLatitude != null && dropLongitude != null && dropLatitude != 0.0) {
                AddressUtil.fetchAddress(dropLatitude!!, dropLongitude!!) { resolved ->
                    if (resolved.isNotBlank()) {
                        uiState = uiState.copy(dropAddress = resolved)
                        Preferences.save(this, Preferences.KEY_DESTINATION_NAME, resolved)
                    }
                }
            }

            // Map markers
            val mapData = MapData(
                data.pickupLatitude ?: 0.0,
                data.pickupLongitude ?: 0.0,
                data.dropLatitude ?: 0.0,
                data.dropLongitude ?: 0.0
            )
            if (mapLite != null) {
                setupMapMarkers(mapData.pickupLat, mapData.pickupLng, mapData.dropLat, mapData.dropLng)
            } else {
                pendingMapData = mapData
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }





    private fun setupMapMarkers(
        pickupLat: Double,
        pickupLng: Double,
        dropLat: Double,
        dropLng: Double
    ) {
        val map = mapLite ?: return

        val pickupLatLng = LatLng(pickupLat, pickupLng)
        @Suppress("MISSING_PERMISSION")
        map.addMarker(
            MarkerOptions()
                .position(pickupLatLng)
                .icon(getBitmapFromVector(applicationContext, R.drawable.ic_ride_complete_source))
        )

        val builder = LatLngBounds.Builder()
        builder.include(pickupLatLng)

        if (dropLat > 0) {
            val dropLatLng = LatLng(dropLat, dropLng)
            @Suppress("MISSING_PERMISSION")
            map.addMarker(
                MarkerOptions()
                    .position(dropLatLng)
                    .icon(getBitmapFromVector(applicationContext, R.drawable.ic_ride_complete_destination))
            )
            builder.include(dropLatLng)
        }

        val bounds = builder.build()
        val cu = CameraUpdateFactory.newLatLngBounds(bounds, 100, 100, 5)
        map.moveCamera(cu)
    }


    private fun handleNeedHelp() {
        if (ticketStatus != -1 && ticketStatus != 1) {
            val intent = Intent(this, SupportChatActivity::class.java).apply {
                putExtra("engagementID", engagementID)
                putExtra("ticket_status", ticketStatus)
            }
            startActivity(intent)
        } else {
            val intent = Intent(this, SupportRideIssuesActivity::class.java).apply {
                putExtra("E_id", engagementID)
                putExtra("status", status)
                putExtra("ticket_status", ticketStatus)
            }
            startActivity(intent)
        }
    }

    private fun handleBookAgain() {
        // Save both names and coordinates to Preferences so DriverHelper can read them
        Preferences.save(this, Preferences.KEY_DESTINATION_NAME, uiState.dropAddress)
        Preferences.save(this, Preferences.KEY_SOURCE_NAME, uiState.pickupAddress)

        val pickupLat = sourceLatitude?.toString() ?: ""
        val pickupLong = sourceLongitude?.toString() ?: ""
        val dLat = dropLatitude ?: 0.0
        val dLong = dropLongitude ?: 0.0

        Preferences.save(this, Preferences.KEY_SOURCE_LAT, pickupLat)
        Preferences.save(this, Preferences.KEY_SOURCE_LONG, pickupLong)
        Preferences.save(this, Preferences.KEY_DESTINATION_LAT, dLat.toString())
        Preferences.save(this, Preferences.KEY_DESTINATION_LONG, dLong.toString())

        // Mark as custom source so HomeActivity doesn't overwrite it with current location
        Preferences.save(this, Preferences.KEY_SOURCE_IS_CUSTOM, "true")

        val intent = Intent(this, HomeActivity::class.java).apply {
            putExtra("isFromBookAgain", true)
            putExtra("dropLatitude", dLat)
            putExtra("dropLongitude", dLong)
            putExtra("pickupLatitude", sourceLatitude ?: 0.0)
            putExtra("pickupLongitude", sourceLongitude ?: 0.0)
            // Pass address strings directly so DriverHelper always shows a name
            // that is in sync with the coordinates (uiState.dropAddress is already
            // geocoded and correct at this point).
            putExtra("dropAddress", uiState.dropAddress)
            putExtra("pickupAddress", uiState.pickupAddress)
        }
        startActivity(intent)
    }

    private fun handleInvoice() {
        invoiceURL?.let { url ->
            val intent = Intent(this, WebViewInvoiceActivity::class.java).apply {
                putExtra("invoiceURL", url)
            }
            startActivity(intent)
        }
    }
}
